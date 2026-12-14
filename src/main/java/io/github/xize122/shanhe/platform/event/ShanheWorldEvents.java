package io.github.xize122.shanhe.platform.event;

import io.github.xize122.shanhe.content.block.MeditationMatBlock;
import io.github.xize122.shanhe.content.blockentity.QiLampBlockEntity;
import io.github.xize122.shanhe.content.capability.CultivationProvider;
import io.github.xize122.shanhe.content.capability.ICultivationData;
import io.github.xize122.shanhe.content.worlddata.EarthQiSavedData;
import io.github.xize122.shanhe.platform.network.ShanheNetwork;
import io.github.xize122.shanhe.platform.network.SyncCultivationPacket;
import io.github.xize122.shanhe.rules.qi.CultivationLedger;
import io.github.xize122.shanhe.rules.qi.EarthQiColumnRule;
import io.github.xize122.shanhe.rules.qi.EarthQiDistributor;
import io.github.xize122.shanhe.rules.qi.QiLampRule;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.RegisterCapabilitiesEvent;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class ShanheWorldEvents {
    private ShanheWorldEvents() {}

    public static void onRegisterCapabilities(RegisterCapabilitiesEvent event) {
        event.register(ICultivationData.class);
    }

    @SubscribeEvent
    public static void onAttachEntityCapabilities(AttachCapabilitiesEvent<Entity> event) {
        if (event.getObject() instanceof Player) {
            CultivationProvider provider = new CultivationProvider();
            event.addCapability(CultivationProvider.KEY, provider);
        }
    }

    @SubscribeEvent
    public static void onPlayerClone(PlayerEvent.Clone event) {
        event.getOriginal().reviveCaps();
        try {
            event.getOriginal().getCapability(CultivationProvider.CAPABILITY).ifPresent(oldCap ->
                    event.getEntity().getCapability(CultivationProvider.CAPABILITY).ifPresent(newCap ->
                            newCap.copyFrom(oldCap, event.isWasDeath())));
        } finally {
            event.getOriginal().invalidateCaps();
        }
    }

    @SubscribeEvent
    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            syncPlayer(player);
        }
    }

    @SubscribeEvent
    public static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            syncPlayer(player);
        }
    }

    @SubscribeEvent
    public static void onPlayerChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            player.getCapability(CultivationProvider.CAPABILITY).ifPresent(cap -> {
                cap.ledger().setMeditating(false);
                cap.setMeditationAnchor(null);
            });
            syncPlayer(player);
        }
    }

    @SubscribeEvent
    public static void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            player.getCapability(CultivationProvider.CAPABILITY).ifPresent(cap -> {
                BlockPos anchor = cap.meditationAnchor();
                if (anchor != null && player.level() instanceof ServerLevel sl && sl.shouldTickBlocksAt(anchor)) {
                    BlockState state = sl.getBlockState(anchor);
                    if (state.getBlock() instanceof MeditationMatBlock && state.getValue(MeditationMatBlock.OCCUPIED)) {
                        sl.setBlock(anchor, state.setValue(MeditationMatBlock.OCCUPIED, false), 3);
                    }
                }
                cap.ledger().setMeditating(false);
                cap.setMeditationAnchor(null);
            });
        }
    }

    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel serverLevel)) {
            return;
        }
        EarthQiSavedData data = EarthQiSavedData.get(serverLevel);
        if (!data.tickClock()) {
            return;
        }

        long roundIndex = data.currentRound();
        Map<Long, List<QiLampBlockEntity>> lampsByChunk = new HashMap<>();
        for (BlockPos pos : data.activeQiLampsSnapshot()) {
            if (!serverLevel.shouldTickBlocksAt(pos)) {
                continue;
            }
            if (serverLevel.getBlockEntity(pos) instanceof QiLampBlockEntity be && !be.isRemoved()) {
                long chunkKey = ChunkPos.asLong(pos.getX() >> 4, pos.getZ() >> 4);
                lampsByChunk.computeIfAbsent(chunkKey, k -> new ArrayList<>()).add(be);
            }
        }

        Map<Long, List<ServerPlayer>> playersByChunk = new HashMap<>();
        for (ServerPlayer player : serverLevel.players()) {
            player.getCapability(CultivationProvider.CAPABILITY).ifPresent(cap -> {
                if (!cap.ledger().meditating()) {
                    return;
                }
                BlockPos anchor = cap.meditationAnchor();
                if (anchor == null || !serverLevel.shouldTickBlocksAt(anchor)
                        || !(serverLevel.getBlockState(anchor).getBlock() instanceof MeditationMatBlock)
                        || player.blockPosition().distSqr(anchor) > 6.25) {
                    if (anchor != null && serverLevel.shouldTickBlocksAt(anchor)) {
                        BlockState anchorState = serverLevel.getBlockState(anchor);
                        if (anchorState.getBlock() instanceof MeditationMatBlock && anchorState.getValue(MeditationMatBlock.OCCUPIED)) {
                            serverLevel.setBlock(anchor, anchorState.setValue(MeditationMatBlock.OCCUPIED, false), 3);
                        }
                    }
                    cap.ledger().setMeditating(false);
                    cap.setMeditationAnchor(null);
                    ShanheNetwork.sendToPlayer(player, new SyncCultivationPacket(cap.ledger().toSnapshot()));
                    return;
                }
                long chunkKey = player.chunkPosition().toLong();
                playersByChunk.computeIfAbsent(chunkKey, k -> new ArrayList<>()).add(player);
            });
        }

        // Collect all chunks that have either active lamps or meditating players
        Map<Long, Boolean> activeChunks = new HashMap<>();
        for (Long key : lampsByChunk.keySet()) {
            activeChunks.put(key, Boolean.TRUE);
        }
        for (Long key : playersByChunk.keySet()) {
            activeChunks.put(key, Boolean.TRUE);
        }

        for (Long chunkKey : activeChunks.keySet()) {
            ChunkPos chunkPos = new ChunkPos(chunkKey);
            EarthQiColumnRule column = data.getOrCreateColumn(chunkPos);
            column.beginRound(roundIndex);

            List<EarthQiDistributor.ConsumerDemand> demands = new ArrayList<>();
            List<QiLampBlockEntity> lamps = lampsByChunk.getOrDefault(chunkKey, List.of());
            for (QiLampBlockEntity lamp : lamps) {
                int need = lamp.rule().neededThisRound();
                if (need > 0) {
                    demands.add(new EarthQiDistributor.ConsumerDemand("L:" + lamp.getBlockPos().asLong(), need));
                }
            }

            List<ServerPlayer> players = playersByChunk.getOrDefault(chunkKey, List.of());
            for (ServerPlayer player : players) {
                int need = player.getCapability(CultivationProvider.CAPABILITY)
                        .map(cap -> cap.ledger().requestedExternalQiForMeditation())
                        .orElse(0);
                if (need > 0) {
                    demands.add(new EarthQiDistributor.ConsumerDemand("P:" + player.getUUID(), need));
                }
            }

            Map<String, Integer> grants = EarthQiDistributor.distribute(column, demands, roundIndex);

            for (QiLampBlockEntity lamp : lamps) {
                int grant = grants.getOrDefault("L:" + lamp.getBlockPos().asLong(), 0);
                boolean eligible = lamp.isOwnerEligibleForFirstInduction();
                int before = lamp.rule().accumulatedTeachingQi();
                QiLampRule.StepResult res = lamp.rule().stepRound(grant, eligible);
                if (res.newProgress() != before || res.readyToComplete()) {
                    lamp.syncBlockState();
                    lamp.setChanged();
                }
            }

            for (ServerPlayer player : players) {
                int grant = grants.getOrDefault("P:" + player.getUUID(), 0);
                player.getCapability(CultivationProvider.CAPABILITY).ifPresent(cap -> {
                    CultivationLedger.RoundOutcome outcome = cap.ledger().advanceRound(grant, true, true);
                    if (outcome.settledCycleNow()) {
                        player.displayClientMessage(
                                Component.translatable("message.shanhe.cultivation.cycle_settled",
                                        outcome.yuanSettledThisCycle(),
                                        cap.ledger().trueYuan(),
                                        cap.ledger().personalQi()),
                                true
                        );
                    }
                    ShanheNetwork.sendToPlayer(player, new SyncCultivationPacket(cap.ledger().toSnapshot()));
                });
            }

            data.markModified();
        }
    }

    private static void syncPlayer(ServerPlayer player) {
        player.getCapability(CultivationProvider.CAPABILITY).ifPresent(cap ->
                ShanheNetwork.sendToPlayer(player, new SyncCultivationPacket(cap.ledger().toSnapshot())));
    }
}
