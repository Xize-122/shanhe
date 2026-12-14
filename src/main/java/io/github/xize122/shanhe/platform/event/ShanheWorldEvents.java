package io.github.xize122.shanhe.platform.event;

import io.github.xize122.shanhe.content.block.MeditationMatBlock;
import io.github.xize122.shanhe.content.block.SancaiStoveValidator;
import io.github.xize122.shanhe.content.blockentity.AlchemyFurnaceBlockEntity;
import io.github.xize122.shanhe.content.blockentity.ForgingFurnaceBlockEntity;
import io.github.xize122.shanhe.content.blockentity.GatheringEyeBlockEntity;
import io.github.xize122.shanhe.content.blockentity.HerbDryingRackBlockEntity;
import io.github.xize122.shanhe.content.blockentity.QiLampBlockEntity;
import io.github.xize122.shanhe.content.blockentity.ReleasePedestalBlockEntity;
import io.github.xize122.shanhe.content.blockentity.SeedlingBasinBlockEntity;
import io.github.xize122.shanhe.content.capability.CultivationProvider;
import io.github.xize122.shanhe.content.capability.ICultivationData;
import io.github.xize122.shanhe.content.item.FreshHerbItem;
import io.github.xize122.shanhe.content.worlddata.EarthQiSavedData;
import io.github.xize122.shanhe.platform.network.ShanheNetwork;
import io.github.xize122.shanhe.platform.network.SyncCultivationPacket;
import io.github.xize122.shanhe.platform.registry.ShanheItems;
import io.github.xize122.shanhe.rules.herb.FreshnessRule;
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
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.RegisterCapabilitiesEvent;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.event.level.ExplosionEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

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
    public static void onBlockBreak(BlockEvent.BreakEvent event) {
        if (event.getLevel() instanceof ServerLevel sl) {
            handleSancaiStructureBreak(sl, event.getPos());
        }
    }

    @SubscribeEvent
    public static void onExplosionDetonate(ExplosionEvent.Detonate event) {
        if (event.getLevel() instanceof ServerLevel sl) {
            for (BlockPos pos : event.getAffectedBlocks()) {
                handleSancaiStructureBreak(sl, pos);
            }
        }
    }

    private static void handleSancaiStructureBreak(ServerLevel level, BlockPos brokenPos) {
        EarthQiSavedData data = EarthQiSavedData.get(level);
        Set<BlockPos> furnacesToCheck = new HashSet<>();
        BlockPos directOwner = data.ownerOfKeyBlock(brokenPos);
        if (directOwner != null) {
            furnacesToCheck.add(directOwner);
        }
        for (BlockPos furnacePos : data.activeAlchemyFurnacesSnapshot()) {
            int dx = Math.abs(furnacePos.getX() - brokenPos.getX());
            int dz = Math.abs(furnacePos.getZ() - brokenPos.getZ());
            int dy = furnacePos.getY() - brokenPos.getY();
            if (dx <= 2 && dz <= 2 && dy >= 0 && dy <= 1) {
                furnacesToCheck.add(furnacePos);
            }
        }
        for (BlockPos furnacePos : furnacesToCheck) {
            if (level.shouldTickBlocksAt(furnacePos)
                    && level.getBlockEntity(furnacePos) instanceof AlchemyFurnaceBlockEntity furnace
                    && !furnace.isRemoved()
                    && furnace.rule().furnaceTier() > 1) {
                SancaiStoveValidator.revalidateAfterStructureChange(level, brokenPos, furnace);
            }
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
                if (cap.ledger().breakthroughCooldownRounds() > 0) {
                    cap.ledger().tickBreakthroughCooldown();
                }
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

        Map<Long, List<SeedlingBasinBlockEntity>> basinsByChunk = new HashMap<>();
        for (BlockPos pos : data.activeSeedlingBasinsSnapshot()) {
            if (!serverLevel.shouldTickBlocksAt(pos)) {
                continue;
            }
            if (serverLevel.getBlockEntity(pos) instanceof SeedlingBasinBlockEntity be && !be.isRemoved()) {
                long chunkKey = ChunkPos.asLong(pos.getX() >> 4, pos.getZ() >> 4);
                basinsByChunk.computeIfAbsent(chunkKey, k -> new ArrayList<>()).add(be);
            }
        }

        Map<Long, List<AlchemyFurnaceBlockEntity>> alchemyByChunk = new HashMap<>();
        for (BlockPos pos : data.activeAlchemyFurnacesSnapshot()) {
            if (!serverLevel.shouldTickBlocksAt(pos)) {
                continue;
            }
            if (serverLevel.getBlockEntity(pos) instanceof AlchemyFurnaceBlockEntity be && !be.isRemoved()) {
                long chunkKey = ChunkPos.asLong(pos.getX() >> 4, pos.getZ() >> 4);
                alchemyByChunk.computeIfAbsent(chunkKey, k -> new ArrayList<>()).add(be);
            }
        }

        Map<Long, List<ForgingFurnaceBlockEntity>> forgingByChunk = new HashMap<>();
        for (BlockPos pos : data.activeForgingFurnacesSnapshot()) {
            if (!serverLevel.shouldTickBlocksAt(pos)) {
                continue;
            }
            if (serverLevel.getBlockEntity(pos) instanceof ForgingFurnaceBlockEntity be && !be.isRemoved()) {
                long chunkKey = ChunkPos.asLong(pos.getX() >> 4, pos.getZ() >> 4);
                forgingByChunk.computeIfAbsent(chunkKey, k -> new ArrayList<>()).add(be);
            }
        }

        List<ReleasePedestalBlockEntity> activePedestals = new ArrayList<>();
        for (BlockPos pos : data.activeReleasePedestalsSnapshot()) {
            if (!serverLevel.shouldTickBlocksAt(pos)) {
                continue;
            }
            if (serverLevel.getBlockEntity(pos) instanceof ReleasePedestalBlockEntity be && !be.isRemoved()) {
                activePedestals.add(be);
            }
        }

        // Collect all chunks that have either active lamps, basins, furnaces, or meditating players
        Map<Long, Boolean> activeChunks = new HashMap<>();
        for (Long key : lampsByChunk.keySet()) {
            activeChunks.put(key, Boolean.TRUE);
        }
        for (Long key : basinsByChunk.keySet()) {
            activeChunks.put(key, Boolean.TRUE);
        }
        for (Long key : alchemyByChunk.keySet()) {
            activeChunks.put(key, Boolean.TRUE);
        }
        for (Long key : forgingByChunk.keySet()) {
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

            List<SeedlingBasinBlockEntity> basins = basinsByChunk.getOrDefault(chunkKey, List.of());
            for (SeedlingBasinBlockEntity basin : basins) {
                int need = basin.rule().neededThisRound(basin.isOnMoistFarmland());
                if (need > 0) {
                    demands.add(new EarthQiDistributor.ConsumerDemand("B:" + basin.getBlockPos().asLong(), need));
                }
            }

            List<AlchemyFurnaceBlockEntity> furnaces = alchemyByChunk.getOrDefault(chunkKey, List.of());
            for (AlchemyFurnaceBlockEntity furnace : furnaces) {
                furnace.consumeQueuedFuelIfNeeded();
                int need = furnace.rule().qiNeededThisRound(furnace.isSideWarmHoldSignaled());
                if (need > 0) {
                    demands.add(new EarthQiDistributor.ConsumerDemand("AF:" + furnace.getBlockPos().asLong(), need));
                }
            }

            List<ForgingFurnaceBlockEntity> forgings = forgingByChunk.getOrDefault(chunkKey, List.of());
            for (ForgingFurnaceBlockEntity forging : forgings) {
                forging.consumeQueuedFuelIfNeeded();
                int need = forging.rule().qiNeededThisRound();
                if (need > 0) {
                    demands.add(new EarthQiDistributor.ConsumerDemand("FF:" + forging.getBlockPos().asLong(), need));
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

            Map<String, Integer> grants = new HashMap<>(EarthQiDistributor.distribute(column, demands, roundIndex));

            // Supplement unmet chunk demands (e.g. 3 qi/round Huiling Powder or depleted column) via nearby Release Pedestals
            if (!activePedestals.isEmpty()) {
                for (EarthQiDistributor.ConsumerDemand demand : demands) {
                    int current = grants.getOrDefault(demand.key(), 0);
                    int deficit = demand.requested() - current;
                    if (deficit <= 0) {
                        continue;
                    }
                    BlockPos targetPos = parseConsumerBlockPos(demand.key());
                    for (ReleasePedestalBlockEntity pedestal : activePedestals) {
                        if (deficit <= 0) {
                            break;
                        }
                        if (!pedestal.rule().hasStone() || pedestal.rule().stoneQi() <= 0) {
                            continue;
                        }
                        BlockPos pPos = pedestal.getBlockPos();
                        boolean sameChunk = new ChunkPos(pPos).equals(chunkPos);
                        boolean nearBlock = targetPos != null
                                && Math.abs(pPos.getX() - targetPos.getX()) + Math.abs(pPos.getZ() - targetPos.getZ()) <= 8
                                && Math.abs(pPos.getY() - targetPos.getY()) <= 3;
                        if (!sameChunk && !nearBlock) {
                            continue;
                        }
                        int released = pedestal.rule().stepRelease(deficit);
                        if (released > 0) {
                            grants.merge(demand.key(), released, Integer::sum);
                            deficit -= released;
                            pedestal.syncBlockState();
                            pedestal.setChanged();
                        }
                    }
                }
            }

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

            for (SeedlingBasinBlockEntity basin : basins) {
                int grant = grants.getOrDefault("B:" + basin.getBlockPos().asLong(), 0);
                if (grant > 0 && basin.rule().stepRound(grant, basin.isOnMoistFarmland())) {
                    basin.syncBlockState();
                    basin.setChanged();
                } else if (grant > 0) {
                    basin.setChanged();
                }
            }

            for (AlchemyFurnaceBlockEntity furnace : furnaces) {
                int grant = grants.getOrDefault("AF:" + furnace.getBlockPos().asLong(), 0);
                furnace.rule().stepRound(grant, furnace.hasCampfireBottomHeat(), furnace.isSideWarmHoldSignaled());
                furnace.syncBlockState();
                furnace.setChanged();
            }

            for (ForgingFurnaceBlockEntity forging : forgings) {
                int grant = grants.getOrDefault("FF:" + forging.getBlockPos().asLong(), 0);
                forging.rule().stepRound(grant);
                forging.syncBlockState();
                forging.setChanged();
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

        // Evaluate active Gathering Eyes for broken/missing flag detection
        for (BlockPos pos : data.activeGatheringEyesSnapshot()) {
            if (!serverLevel.shouldTickBlocksAt(pos)) {
                continue;
            }
            if (serverLevel.getBlockEntity(pos) instanceof GatheringEyeBlockEntity eye && !eye.isRemoved()) {
                eye.evaluateNetwork();
            }
        }

        // Advance active Herb Drying Racks (no earth qi needed)
        for (BlockPos pos : data.activeDryingRacksSnapshot()) {
            if (!serverLevel.shouldTickBlocksAt(pos)) {
                continue;
            }
            if (serverLevel.getBlockEntity(pos) instanceof HerbDryingRackBlockEntity rack && !rack.isRemoved()) {
                int beforeDried = rack.rule().outputDriedCount();
                int beforeDregs = rack.rule().outputDregsCount();
                rack.rule().stepRound(rack.isVentilatedAndLit());
                if (rack.rule().outputDriedCount() != beforeDried || rack.rule().outputDregsCount() != beforeDregs) {
                    rack.syncBlockState();
                }
                rack.setChanged();
            }
        }

        // Coarse-grained freshness decay every 4 rounds (80 ticks) to prevent handheld NBT jitter
        if (roundIndex % 4 == 0) {
            for (ServerPlayer player : serverLevel.players()) {
                var inv = player.getInventory();
                for (int i = 0; i < inv.getContainerSize(); i++) {
                    ItemStack stack = inv.getItem(i);
                    if (stack.getItem() instanceof FreshHerbItem) {
                        int remaining = FreshnessRule.decay(FreshHerbItem.getFreshness(stack), 4);
                        if (remaining <= 0) {
                            inv.setItem(i, new ItemStack(ShanheItems.WITHERED_HERB_DREGS.get(), stack.getCount()));
                        } else {
                            FreshHerbItem.setFreshness(stack, remaining);
                        }
                    }
                }
            }
        }
    }

    private static BlockPos parseConsumerBlockPos(String consumerId) {
        int colon = consumerId.indexOf(':');
        if (colon <= 0 || consumerId.startsWith("P:")) {
            return null;
        }
        try {
            return BlockPos.of(Long.parseLong(consumerId.substring(colon + 1)));
        } catch (NumberFormatException ignored) {
            return null;
        }
    }

    private static void syncPlayer(ServerPlayer player) {
        player.getCapability(CultivationProvider.CAPABILITY).ifPresent(cap ->
                ShanheNetwork.sendToPlayer(player, new SyncCultivationPacket(cap.ledger().toSnapshot())));
    }
}
