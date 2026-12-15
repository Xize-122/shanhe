package io.github.xize122.shanhe.platform.event;

import io.github.xize122.shanhe.api.ShanheConstants;
import io.github.xize122.shanhe.content.block.AlchemyFurnaceBlock;
import io.github.xize122.shanhe.content.block.BuddingSpiritRockBlock;
import io.github.xize122.shanhe.content.block.MeditationMatBlock;
import io.github.xize122.shanhe.content.block.SancaiStoveValidator;
import io.github.xize122.shanhe.content.block.VeinCoreBlock;
import io.github.xize122.shanhe.content.block.XuanhuoForgeValidator;
import io.github.xize122.shanhe.content.blockentity.AlchemyFurnaceBlockEntity;
import io.github.xize122.shanhe.content.blockentity.ArtificialCrystallizerBlockEntity;
import io.github.xize122.shanhe.content.blockentity.DualReleasePedestalBlockEntity;
import io.github.xize122.shanhe.content.blockentity.FlowValveBlockEntity;
import io.github.xize122.shanhe.content.blockentity.ForgingFurnaceBlockEntity;
import io.github.xize122.shanhe.content.blockentity.GatheringEyeBlockEntity;
import io.github.xize122.shanhe.content.blockentity.GuardianEyeBlockEntity;
import io.github.xize122.shanhe.content.blockentity.HerbDryingRackBlockEntity;
import io.github.xize122.shanhe.content.blockentity.LightningPillarBlockEntity;
import io.github.xize122.shanhe.content.blockentity.ObservatoryArmillaryBlockEntity;
import io.github.xize122.shanhe.content.blockentity.PuppetWorkbenchBlockEntity;
import io.github.xize122.shanhe.content.blockentity.QiLampBlockEntity;
import io.github.xize122.shanhe.content.blockentity.QiPillarBlockEntity;
import io.github.xize122.shanhe.content.blockentity.ReleasePedestalBlockEntity;
import io.github.xize122.shanhe.content.blockentity.SeedlingBasinBlockEntity;
import io.github.xize122.shanhe.content.blockentity.SwordRackBlockEntity;
import io.github.xize122.shanhe.content.capability.CultivationProvider;
import io.github.xize122.shanhe.content.capability.ICultivationData;
import io.github.xize122.shanhe.content.item.CrudeCoreEmbryoItem;
import io.github.xize122.shanhe.content.item.FreshHerbItem;
import io.github.xize122.shanhe.content.worlddata.EarthQiSavedData;
import io.github.xize122.shanhe.content.worlddata.WorldSourceSavedData;
import io.github.xize122.shanhe.platform.command.ShanheCommands;
import io.github.xize122.shanhe.platform.network.ShanheNetwork;
import io.github.xize122.shanhe.platform.network.SyncCultivationPacket;
import io.github.xize122.shanhe.platform.registry.ShanheBlocks;
import io.github.xize122.shanhe.platform.registry.ShanheItems;
import io.github.xize122.shanhe.rules.formation.FormationHubRule;
import io.github.xize122.shanhe.rules.herb.FreshnessRule;
import io.github.xize122.shanhe.rules.profession.LightningPillarRule;
import io.github.xize122.shanhe.rules.qi.CultivationLedger;
import io.github.xize122.shanhe.rules.qi.EarthQiColumnRule;
import io.github.xize122.shanhe.rules.qi.EarthQiDistributor;
import io.github.xize122.shanhe.rules.qi.GoldenCoreBreakthroughRule;
import io.github.xize122.shanhe.rules.qi.QiLampRule;
import io.github.xize122.shanhe.rules.qi.QiPillarRule;
import io.github.xize122.shanhe.rules.qi.Realm;
import io.github.xize122.shanhe.rules.qi.RoundQiSettlementRule;
import io.github.xize122.shanhe.rules.qi.VeinAndValveRule;
import io.github.xize122.shanhe.rules.spell.DemonicDebtRule;
import io.github.xize122.shanhe.rules.sword.SwordPatrolSessionRule;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.RegisterCapabilitiesEvent;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.event.level.ExplosionEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class ShanheWorldEvents {
    private static final UUID REALM_HEALTH_MODIFIER_UUID = UUID.fromString("7f1e88a4-6a12-4c9b-9b4a-55d1c0a90101");

    private ShanheWorldEvents() {}

    public static void applyRealmHealthModifier(ServerPlayer player, Realm realm) {
        AttributeInstance attr = player.getAttribute(Attributes.MAX_HEALTH);
        if (attr == null) return;
        attr.removeModifier(REALM_HEALTH_MODIFIER_UUID);
        double bonus = Math.max(0.0, realm.maxHealth() - 20.0);
        if (bonus > 0.0) {
            attr.addPermanentModifier(new AttributeModifier(
                    REALM_HEALTH_MODIFIER_UUID,
                    "shanhe_realm_max_health",
                    bonus,
                    AttributeModifier.Operation.ADDITION
            ));
        }
        if (player.getHealth() > player.getMaxHealth()) {
            player.setHealth(player.getMaxHealth());
        }
    }

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        ShanheCommands.register(event.getDispatcher());
    }

    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (event.getLevel().isClientSide) return;
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (!player.isShiftKeyDown()) return;
        ItemStack held = event.getItemStack();
        if (!held.is(ShanheItems.NATURAL_CRYSTAL_SHARD.get())) return;
        BlockPos pos = event.getPos();
        BlockState state = event.getLevel().getBlockState(pos);
        if (state.is(Blocks.FARMLAND)) {
            int moisture = state.getValue(FarmBlock.MOISTURE);
            event.getLevel().setBlock(pos, ShanheBlocks.SPIRIT_FARMLAND.get().defaultBlockState()
                    .setValue(FarmBlock.MOISTURE, moisture), 3);
            if (!player.getAbilities().instabuild) {
                held.shrink(1);
            }
            player.displayClientMessage(Component.translatable("message.shanhe.spirit_farmland.infused"), true);
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.SUCCESS);
        }
    }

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
            player.getCapability(CultivationProvider.CAPABILITY).ifPresent(cap -> {
                if (!cap.ledger().spiritRootInitialized()) {
                    int roots = 1 + Math.floorMod(player.getUUID().hashCode(), 5);
                    cap.ledger().setSpiritRootCount(roots);
                    cap.ledger().setFocusMode(CultivationLedger.FocusMode.QI_FIRST);
                }
                applyRealmHealthModifier(player, cap.ledger().realm());
            });
            syncPlayer(player);
        }
    }

    @SubscribeEvent
    public static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            player.getCapability(CultivationProvider.CAPABILITY).ifPresent(cap ->
                    applyRealmHealthModifier(player, cap.ledger().realm()));
            syncPlayer(player);
        }
    }

    @SubscribeEvent
    public static void onPlayerChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            player.getCapability(CultivationProvider.CAPABILITY).ifPresent(cap -> {
                cap.ledger().setMeditating(false);
                cap.setMeditationAnchor(null);
                cap.resetGoldenCoreChallenge();
                applyRealmHealthModifier(player, cap.ledger().realm());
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
                cap.resetGoldenCoreChallenge();
            });
        }
    }

    @SubscribeEvent
    public static void onLivingHurt(LivingHurtEvent event) {
        if (!event.getEntity().level().isClientSide
                && event.getEntity() instanceof ServerPlayer player
                && event.getAmount() > 0.0f) {
            player.getCapability(CultivationProvider.CAPABILITY).ifPresent(cap -> cap.ledger().interruptQiRecovery());
            syncPlayer(player);
        }
    }

    @SubscribeEvent
    public static void onItemUseFinish(LivingEntityUseItemEvent.Finish event) {
        if (!event.getEntity().level().isClientSide
                && event.getEntity() instanceof ServerPlayer player
                && event.getItem().is(Items.MILK_BUCKET)) {
            player.getCapability(CultivationProvider.CAPABILITY).ifPresent(cap -> {
                if (cap.ledger().demonicDebt() > 0 && !DemonicDebtRule.tryClearWithMilk()) {
                    player.displayClientMessage(
                            Component.translatable("message.shanhe.demonic_debt.milk_ineffective", cap.ledger().demonicDebt()),
                            true
                    );
                }
            });
        }
    }

    @SubscribeEvent
    public static void onEntityJoinLevel(EntityJoinLevelEvent event) {
        if (event.getLevel() instanceof ServerLevel sl && event.getEntity() instanceof LightningBolt bolt) {
            BlockPos center = bolt.blockPosition();
            for (int dx = -12; dx <= 12; dx++) {
                for (int dz = -12; dz <= 12; dz++) {
                    for (int dy = -6; dy <= 6; dy++) {
                        BlockPos check = center.offset(dx, dy, dz);
                        if (sl.shouldTickBlocksAt(check)
                                && sl.getBlockEntity(check) instanceof LightningPillarBlockEntity pillar) {
                            if (pillar.rule().addChargeAttempt(LightningPillarRule.TriggerSource.NATURAL_LIGHTNING) > 0) {
                                pillar.setChanged();
                                sl.updateNeighbourForOutputSignal(check, pillar.getBlockState().getBlock());
                            }
                        }
                    }
                }
            }
        }
    }

    @SubscribeEvent
    public static void onBlockBreak(BlockEvent.BreakEvent event) {
        if (event.getLevel() instanceof ServerLevel sl) {
            BlockPos pos = event.getPos();
            BlockState broken = sl.getBlockState(pos);
            if (broken.getBlock() instanceof BuddingSpiritRockBlock || broken.getBlock() instanceof VeinCoreBlock) {
                WorldSourceSavedData srcData = WorldSourceSavedData.get(sl);
                String key = (broken.getBlock() instanceof BuddingSpiritRockBlock ? "budding:" : "vein:") + pos.asLong();
                if (srcData.ledger().get(key) == null) {
                    srcData.ledger().registerSource(key, sl.dimension().location().toString(), 1);
                }
                srcData.ledger().markRemoved(key);
                srcData.markModified();
            }
            handleSancaiStructureBreak(sl, pos);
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
            int dy = Math.abs(furnacePos.getY() - brokenPos.getY());
            if (dx <= 2 && dz <= 2 && dy <= 1) {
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
        for (BlockPos forgePos : data.activeForgingFurnacesSnapshot()) {
            int dx = Math.abs(forgePos.getX() - brokenPos.getX());
            int dz = Math.abs(forgePos.getZ() - brokenPos.getZ());
            int dy = Math.abs(forgePos.getY() - brokenPos.getY());
            if (dx <= 2 && dz <= 2 && dy <= 1
                    && level.shouldTickBlocksAt(forgePos)
                    && level.getBlockEntity(forgePos) instanceof ForgingFurnaceBlockEntity forge
                    && !forge.isRemoved()
                    && forge.rule().furnaceTier() > 1) {
                XuanhuoForgeValidator.revalidateAfterChange(level, brokenPos, forge);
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
        Map<Long, List<ServerPlayer>> standingPlayersByChunk = new HashMap<>();
        for (ServerPlayer player : serverLevel.players()) {
            player.getCapability(CultivationProvider.CAPABILITY).ifPresent(cap -> {
                if (cap.ledger().breakthroughCooldownRounds() > 0) {
                    cap.ledger().tickBreakthroughCooldown();
                }
                boolean inBreakthrough = cap.goldenCoreChallenge().status() == GoldenCoreBreakthroughRule.Status.IN_PROGRESS;
                boolean sprintingOrFlying = player.isSprinting() || player.isFallFlying() || player.getAbilities().flying;
                if (cap.ledger().realm() != Realm.MORTAL && (inBreakthrough || sprintingOrFlying)) {
                    cap.ledger().interruptQiRecovery();
                }
                if (!cap.ledger().meditating()) {
                    if (cap.ledger().realm() != Realm.MORTAL && !inBreakthrough && !sprintingOrFlying) {
                        if (cap.ledger().recoveryQuietWaitRounds() > 0) {
                            cap.ledger().stepStandingRecoveryRound(0);
                            ShanheNetwork.sendToPlayer(player, new SyncCultivationPacket(cap.ledger().toSnapshot()));
                        } else if (cap.ledger().needsPersonalRecovery()) {
                            long chunkKey = player.chunkPosition().toLong();
                            standingPlayersByChunk.computeIfAbsent(chunkKey, k -> new ArrayList<>()).add(player);
                        }
                    }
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
            if (!serverLevel.shouldTickBlocksAt(pos)) continue;
            if (serverLevel.getBlockEntity(pos) instanceof ReleasePedestalBlockEntity be && !be.isRemoved()) activePedestals.add(be);
        }
        List<DualReleasePedestalBlockEntity> activeDualPedestals = new ArrayList<>();
        for (BlockPos pos : data.activeDualReleasePedestalsSnapshot()) {
            if (!serverLevel.shouldTickBlocksAt(pos)) continue;
            if (serverLevel.getBlockEntity(pos) instanceof DualReleasePedestalBlockEntity be && !be.isRemoved()) activeDualPedestals.add(be);
        }
        List<QiPillarBlockEntity> activePillars = new ArrayList<>();
        Map<Long, List<QiPillarBlockEntity>> pillarsByChunk = new HashMap<>();
        for (BlockPos pos : data.activeQiPillarsSnapshot()) {
            if (!serverLevel.shouldTickBlocksAt(pos)) continue;
            if (serverLevel.getBlockEntity(pos) instanceof QiPillarBlockEntity be && !be.isRemoved()) {
                activePillars.add(be);
                long ck = ChunkPos.asLong(pos.getX() >> 4, pos.getZ() >> 4);
                pillarsByChunk.computeIfAbsent(ck, k -> new ArrayList<>()).add(be);
            }
        }
        List<FlowValveBlockEntity> activeValves = new ArrayList<>();
        for (BlockPos pos : data.activeFlowValvesSnapshot()) {
            if (!serverLevel.shouldTickBlocksAt(pos)) continue;
            if (serverLevel.getBlockEntity(pos) instanceof FlowValveBlockEntity be && !be.isRemoved()) activeValves.add(be);
        }

        // Per-round provider output budgets (prevents multiplying per-round caps across N demands)
        Set<Long> steppedVeinSources = new HashSet<>();
        Map<BlockPos, Integer> dualBudget = new HashMap<>();
        Map<BlockPos, Integer> pedestalBudget = new HashMap<>();

        // Collect all chunks that have either active lamps, basins, furnaces, pillars, or meditating players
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
        for (Long key : standingPlayersByChunk.keySet()) {
            activeChunks.put(key, Boolean.TRUE);
        }
        for (Long key : pillarsByChunk.keySet()) {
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
                furnace.tryHopperAutoStart();
                furnace.consumeQueuedFuelIfNeeded();
                int need = furnace.rule().qiNeededThisRound(furnace.isSideWarmHoldSignaled());
                if (need > 0) {
                    demands.add(new EarthQiDistributor.ConsumerDemand("AF:" + furnace.getBlockPos().asLong(), need));
                }
            }

            List<ForgingFurnaceBlockEntity> forgings = forgingByChunk.getOrDefault(chunkKey, List.of());
            for (ForgingFurnaceBlockEntity forging : forgings) {
                forging.tryHopperAutoStart();
                forging.consumeQueuedFuelIfNeeded();
                int need = forging.rule().qiNeededThisRound();
                if (need > 0) {
                    demands.add(new EarthQiDistributor.ConsumerDemand("FF:" + forging.getBlockPos().asLong(), need));
                }
            }

            List<ServerPlayer> players = playersByChunk.getOrDefault(chunkKey, List.of());
            for (ServerPlayer player : players) {
                player.getCapability(CultivationProvider.CAPABILITY).ifPresent(cap -> {
                    if (cap.goldenCoreChallenge().status() == GoldenCoreBreakthroughRule.Status.IN_PROGRESS) {
                        int gcNeed = cap.goldenCoreChallenge().currentRoundDemand();
                        if (gcNeed > 0) {
                            demands.add(new EarthQiDistributor.ConsumerDemand("GC:" + player.getUUID(), gcNeed));
                        }
                    } else {
                        int need = cap.ledger().requestedExternalQiForMeditation();
                        if (need > 0) {
                            demands.add(new EarthQiDistributor.ConsumerDemand("P:" + player.getUUID(), need));
                        }
                    }
                });
            }

            List<ServerPlayer> standingPlayers = standingPlayersByChunk.getOrDefault(chunkKey, List.of());
            for (ServerPlayer player : standingPlayers) {
                player.getCapability(CultivationProvider.CAPABILITY).ifPresent(cap -> {
                    int need = cap.ledger().requestedExternalQiForStanding();
                    if (need > 0) {
                        demands.add(new EarthQiDistributor.ConsumerDemand("PR:" + player.getUUID(), need));
                    }
                });
            }

            Map<String, Integer> grants = new HashMap<>(EarthQiDistributor.distribute(column, demands, roundIndex));

            // Supplement unmet chunk demands and passively charge local QiPillars via unified RoundQiSettlementRule
            List<QiPillarBlockEntity> localPillarBes = pillarsByChunk.getOrDefault(chunkKey, List.of());
            if (!demands.isEmpty() || !localPillarBes.isEmpty()) {
                List<FlowValveBlockEntity> matchedValveBes = new ArrayList<>();
                List<RoundQiSettlementRule.VeinHandle> veinHandles = new ArrayList<>();
                Map<Long, Integer> srcIndexMap = new HashMap<>();
                for (FlowValveBlockEntity valve : activeValves) {
                    BlockPos srcPos = valve.findAttachedVeinSourcePos();
                    if (srcPos == null) continue;
                    long srcKey = srcPos.asLong();
                    if (steppedVeinSources.contains(srcKey)) continue;
                    BlockPos vPos = valve.getBlockPos();
                    boolean matches = ChunkPos.asLong(vPos.getX() >> 4, vPos.getZ() >> 4) == chunkKey
                            || isNearOrSameChunk(vPos, chunkPos, null);
                    if (!matches) {
                        for (EarthQiDistributor.ConsumerDemand d : demands) {
                            if (isNearOrSameChunk(vPos, chunkPos, parseConsumerBlockPos(d.key()))) {
                                matches = true;
                                break;
                            }
                        }
                    }
                    if (!matches) continue;
                    Integer existingIdx = srcIndexMap.get(srcKey);
                    if (existingIdx == null) {
                        srcIndexMap.put(srcKey, veinHandles.size());
                        veinHandles.add(new RoundQiSettlementRule.VeinHandle(srcKey, valve.resolveRule(), valve.forcedAuthorized()));
                    } else if (valve.forcedAuthorized() && !veinHandles.get(existingIdx).forcedAuthorized) {
                        veinHandles.set(existingIdx, new RoundQiSettlementRule.VeinHandle(srcKey, valve.resolveRule(), true));
                    }
                    matchedValveBes.add(valve);
                }

                List<DualReleasePedestalBlockEntity> matchedDualBes = new ArrayList<>();
                List<RoundQiSettlementRule.DualPedestalHandle> dualHandles = new ArrayList<>();
                for (DualReleasePedestalBlockEntity dual : activeDualPedestals) {
                    BlockPos pPos = dual.getBlockPos();
                    boolean matches = isNearOrSameChunk(pPos, chunkPos, null);
                    if (!matches) {
                        for (EarthQiDistributor.ConsumerDemand d : demands) {
                            if (isNearOrSameChunk(pPos, chunkPos, parseConsumerBlockPos(d.key()))) {
                                matches = true;
                                break;
                            }
                        }
                    }
                    if (!matches) continue;
                    int remCap = dualBudget.getOrDefault(pPos, ShanheConstants.DUAL_PEDESTAL_OUTPUT_PER_ROUND);
                    matchedDualBes.add(dual);
                    dualHandles.add(new RoundQiSettlementRule.DualPedestalHandle(dual.rule(), remCap));
                }

                List<ReleasePedestalBlockEntity> matchedSingleBes = new ArrayList<>();
                List<RoundQiSettlementRule.SinglePedestalHandle> singleHandles = new ArrayList<>();
                for (ReleasePedestalBlockEntity pedestal : activePedestals) {
                    BlockPos pPos = pedestal.getBlockPos();
                    boolean matches = isNearOrSameChunk(pPos, chunkPos, null);
                    if (!matches) {
                        for (EarthQiDistributor.ConsumerDemand d : demands) {
                            if (isNearOrSameChunk(pPos, chunkPos, parseConsumerBlockPos(d.key()))) {
                                matches = true;
                                break;
                            }
                        }
                    }
                    if (!matches) continue;
                    int remCap = pedestalBudget.getOrDefault(pPos, ShanheConstants.RELEASE_PEDESTAL_OUTPUT_PER_ROUND);
                    matchedSingleBes.add(pedestal);
                    singleHandles.add(new RoundQiSettlementRule.SinglePedestalHandle(pedestal.rule(), remCap));
                }

                List<QiPillarBlockEntity> matchedPillarBes = new ArrayList<>();
                List<QiPillarRule> matchedPillarRules = new ArrayList<>();
                for (QiPillarBlockEntity pillar : activePillars) {
                    BlockPos pPos = pillar.getBlockPos();
                    boolean matches = isNearOrSameChunk(pPos, chunkPos, null);
                    if (!matches) {
                        for (EarthQiDistributor.ConsumerDemand d : demands) {
                            if (isNearOrSameChunk(pPos, chunkPos, parseConsumerBlockPos(d.key()))) {
                                matches = true;
                                break;
                            }
                        }
                    }
                    if (!matches) continue;
                    matchedPillarBes.add(pillar);
                    matchedPillarRules.add(pillar.rule());
                }

                List<QiPillarRule> localPillarRules = new ArrayList<>(localPillarBes.size());
                for (QiPillarBlockEntity p : localPillarBes) {
                    localPillarRules.add(p.rule());
                }

                int[] prevPillarStorage = new int[matchedPillarBes.size()];
                for (int i = 0; i < matchedPillarBes.size(); i++) {
                    prevPillarStorage[i] = matchedPillarBes.get(i).rule().storage();
                }
                int[] prevLocalStorage = new int[localPillarBes.size()];
                for (int i = 0; i < localPillarBes.size(); i++) {
                    prevLocalStorage[i] = localPillarBes.get(i).rule().storage();
                }

                RoundQiSettlementRule.settleLocalProviders(
                        column, demands, grants, veinHandles, dualHandles, singleHandles,
                        matchedPillarRules, localPillarRules, roundIndex
                );

                for (RoundQiSettlementRule.VeinHandle vh : veinHandles) {
                    if (vh.stepped) {
                        steppedVeinSources.add(vh.sourceKey);
                    }
                }
                for (FlowValveBlockEntity valve : matchedValveBes) {
                    BlockPos sPos = valve.findAttachedVeinSourcePos();
                    if (sPos != null && steppedVeinSources.contains(sPos.asLong())) {
                        valve.setChanged();
                    }
                }
                for (int i = 0; i < matchedDualBes.size(); i++) {
                    DualReleasePedestalBlockEntity dual = matchedDualBes.get(i);
                    RoundQiSettlementRule.DualPedestalHandle h = dualHandles.get(i);
                    BlockPos pPos = dual.getBlockPos();
                    int prev = dualBudget.getOrDefault(pPos, ShanheConstants.DUAL_PEDESTAL_OUTPUT_PER_ROUND);
                    if (h.remainingBudget != prev) {
                        dualBudget.put(pPos, h.remainingBudget);
                        dual.syncSignal();
                    }
                }
                for (int i = 0; i < matchedSingleBes.size(); i++) {
                    ReleasePedestalBlockEntity pedestal = matchedSingleBes.get(i);
                    RoundQiSettlementRule.SinglePedestalHandle h = singleHandles.get(i);
                    BlockPos pPos = pedestal.getBlockPos();
                    int prev = pedestalBudget.getOrDefault(pPos, ShanheConstants.RELEASE_PEDESTAL_OUTPUT_PER_ROUND);
                    if (h.remainingBudget != prev) {
                        pedestalBudget.put(pPos, h.remainingBudget);
                        pedestal.syncBlockState();
                        pedestal.setChanged();
                    }
                }
                for (int i = 0; i < matchedPillarBes.size(); i++) {
                    QiPillarBlockEntity p = matchedPillarBes.get(i);
                    if (p.rule().storage() != prevPillarStorage[i]) {
                        p.syncSignal();
                    }
                }
                for (int i = 0; i < localPillarBes.size(); i++) {
                    QiPillarBlockEntity p = localPillarBes.get(i);
                    if (p.rule().storage() != prevLocalStorage[i]) {
                        p.syncSignal();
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
                furnace.rule().stepRound(grant, furnace.detectBottomHeatSource(), furnace.isSideWarmHoldSignaled());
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
                player.getCapability(CultivationProvider.CAPABILITY).ifPresent(cap -> {
                    if (cap.goldenCoreChallenge().status() == GoldenCoreBreakthroughRule.Status.IN_PROGRESS) {
                        int gcGrant = grants.getOrDefault("GC:" + player.getUUID(), 0);
                        int roundNum = cap.goldenCoreChallenge().completedRounds() + 1;
                        cap.goldenCoreChallenge().stepRound(gcGrant, cap.ledger());
                        GoldenCoreBreakthroughRule.Status st = cap.goldenCoreChallenge().status();
                        if (st == GoldenCoreBreakthroughRule.Status.SUCCEEDED) {
                            consumeIntactCoreEmbryo(player);
                            applyRealmHealthModifier(player, cap.ledger().realm());
                            BlockPos anchor = cap.meditationAnchor();
                            if (anchor != null) {
                                serverLevel.updateNeighbourForOutputSignal(anchor, serverLevel.getBlockState(anchor).getBlock());
                            }
                            player.displayClientMessage(Component.translatable("message.shanhe.crude_core.succeeded"), false);
                        } else if (st == GoldenCoreBreakthroughRule.Status.FAILED_SHORTFALL) {
                            damageIntactCoreEmbryo(player);
                            BlockPos anchor = cap.meditationAnchor();
                            if (anchor != null) {
                                serverLevel.updateNeighbourForOutputSignal(anchor, serverLevel.getBlockState(anchor).getBlock());
                            }
                            player.displayClientMessage(Component.translatable("message.shanhe.crude_core.failed_shortfall", roundNum), false);
                        }
                        ShanheNetwork.sendToPlayer(player, new SyncCultivationPacket(cap.ledger().toSnapshot()));
                        return;
                    }
                    int grant = grants.getOrDefault("P:" + player.getUUID(), 0);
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

            for (ServerPlayer player : standingPlayers) {
                player.getCapability(CultivationProvider.CAPABILITY).ifPresent(cap -> {
                    int grant = grants.getOrDefault("PR:" + player.getUUID(), 0);
                    CultivationLedger.DirectRecoveryResult rec = cap.ledger().stepStandingRecoveryRound(grant);
                    if (rec.debtRepaid() > 0 || rec.personalQiGained() > 0) {
                        ShanheNetwork.sendToPlayer(player, new SyncCultivationPacket(cap.ledger().toSnapshot()));
                    }
                });
            }

            data.markModified();
        }

        // Evaluate active Gathering Eyes and relay qi from far-end flag chunk/valve/pillar (minus 1 transit upkeep)
        for (BlockPos pos : data.activeGatheringEyesSnapshot()) {
            if (!serverLevel.shouldTickBlocksAt(pos)) {
                continue;
            }
            if (serverLevel.getBlockEntity(pos) instanceof GatheringEyeBlockEntity eye && !eye.isRemoved()) {
                eye.evaluateNetwork();
                if (eye.isStableRelay() && eye.farEndPos() != null) {
                    int maxRelay = Math.min(ShanheConstants.GATHERING_EYE_MAX_INTAKE, eye.chainThroughput());
                    if (maxRelay >= 2) {
                        BlockPos farPos = eye.farEndPos();
                        QiPillarBlockEntity destPillar = null;
                        GuardianEyeBlockEntity destGuardian = null;
                        for (QiPillarBlockEntity p : activePillars) {
                            if (p.getBlockPos().distManhattan(pos) <= 6 && p.rule().storage() < ShanheConstants.QI_PILLAR_CAPACITY) {
                                destPillar = p;
                                break;
                            }
                        }
                        if (destPillar == null) {
                            for (BlockPos gPos : data.activeGuardianEyesSnapshot()) {
                                if (gPos.distManhattan(pos) <= 6 && serverLevel.shouldTickBlocksAt(gPos)
                                        && serverLevel.getBlockEntity(gPos) instanceof GuardianEyeBlockEntity ge
                                        && ge.rule().emergencyPool() < 48) {
                                    destGuardian = ge;
                                    break;
                                }
                            }
                        }
                        if (destPillar != null || destGuardian != null) {
                            int pulled = 0;
                            EarthQiColumnRule farCol = data.getOrCreateColumn(new ChunkPos(farPos));
                            farCol.beginRound(roundIndex);
                            pulled += farCol.drawNormal(maxRelay);
                            if (pulled < maxRelay) {
                                for (FlowValveBlockEntity valve : activeValves) {
                                    BlockPos srcPos = valve.findAttachedVeinSourcePos();
                                    BlockPos vPos = valve.getBlockPos();
                                    if (srcPos != null && !steppedVeinSources.contains(srcPos.asLong()) && vPos.distManhattan(farPos) <= 6) {
                                        int vDrawn = valve.resolveRule().stepRound(maxRelay - pulled, valve.forcedAuthorized());
                                        steppedVeinSources.add(srcPos.asLong());
                                        valve.setChanged();
                                        pulled += vDrawn;
                                        break;
                                    }
                                }
                            }
                            if (pulled >= 2) {
                                int net = pulled - 1; // 1 qi/round transit upkeep
                                if (destPillar != null) {
                                    int charged = destPillar.rule().charge(net, roundIndex);
                                    if (charged > 0) destPillar.syncSignal();
                                } else if (destGuardian != null) {
                                    int charged = destGuardian.rule().chargeEmergencyPool(net);
                                    if (charged > 0) destGuardian.syncSignal();
                                }
                                data.markModified();
                            }
                        }
                    }
                }
            }
        }

        // Tick Guardian Eyes with linked Formation Hub strategy & physical barrier protection
        for (BlockPos gPos : data.activeGuardianEyesSnapshot()) {
            if (!serverLevel.shouldTickBlocksAt(gPos)) continue;
            if (serverLevel.getBlockEntity(gPos) instanceof GuardianEyeBlockEntity guardian && !guardian.isRemoved()) {
                FormationHubRule.Mode mode = guardian.effectiveHubMode(serverLevel);
                if (mode == FormationHubRule.Mode.ECONOMY && !guardian.hasHostilesNearby(serverLevel, 16)) {
                    continue;
                }
                int want = guardian.rule().maintenanceCost() + (mode == FormationHubRule.Mode.WARTIME ? 4 : 0);
                int incoming = 0;
                if (guardian.rule().active() || mode == FormationHubRule.Mode.WARTIME) {
                    EarthQiColumnRule gCol = data.getOrCreateColumn(new ChunkPos(gPos));
                    gCol.beginRound(roundIndex);
                    incoming += gCol.drawNormal(want);
                    for (QiPillarBlockEntity p : activePillars) {
                        if (incoming >= want) break;
                        if (p.getBlockPos().distManhattan(gPos) <= 6 && p.rule().storage() > 0) {
                            int d = p.rule().discharge(want - incoming, roundIndex);
                            if (d > 0) {
                                p.syncSignal();
                                incoming += d;
                            }
                        }
                    }
                }
                if (guardian.rule().active()) {
                    guardian.rule().stepRound(incoming);
                    guardian.syncSignal();
                    if (guardian.rule().active()) {
                        guardian.protectArea(serverLevel);
                    }
                }
            }
        }

        // Tick Observatory Armillaries at night and grant +1 starlight meditation bonus nearby
        for (BlockPos oPos : data.activeObservatoriesSnapshot()) {
            if (!serverLevel.shouldTickBlocksAt(oPos)) continue;
            if (serverLevel.getBlockEntity(oPos) instanceof ObservatoryArmillaryBlockEntity arm && !arm.isRemoved()) {
                int strength = arm.evaluateStarlightChain(serverLevel);
                if (strength > 0) {
                    for (ServerPlayer player : serverLevel.players()) {
                        if (player.blockPosition().distSqr(oPos) <= 64.0) {
                            player.getCapability(CultivationProvider.CAPABILITY).ifPresent(cap -> {
                                if (cap.ledger().meditating() && cap.ledger().personalQi() < cap.ledger().realm().maxPersonalQi()) {
                                    cap.ledger().setPersonalQi(cap.ledger().personalQi() + 1);
                                    ShanheNetwork.sendToPlayer(player, new SyncCultivationPacket(cap.ledger().toSnapshot()));
                                }
                            });
                        }
                    }
                }
            }
        }

        // Tick Puppet Workbenches for automated crop harvesting
        for (BlockPos pbPos : data.activePuppetBenchesSnapshot()) {
            if (!serverLevel.shouldTickBlocksAt(pbPos)) continue;
            if (serverLevel.getBlockEntity(pbPos) instanceof PuppetWorkbenchBlockEntity bench && !bench.isRemoved()) {
                bench.stepAutomatedHarvest(serverLevel);
            }
        }

        // Tick Sword Racks: step patrolling swords or passively charge resting sword buffers (max 64)
        for (BlockPos srPos : data.activeSwordRacksSnapshot()) {
            if (!serverLevel.shouldTickBlocksAt(srPos)) continue;
            if (serverLevel.getBlockEntity(srPos) instanceof SwordRackBlockEntity rack && !rack.isRemoved()) {
                if (rack.session().sessionState() == SwordPatrolSessionRule.SessionState.PATROLLING) {
                    rack.stepPatrolRound(serverLevel);
                } else if (rack.rule().hasSword() && !rack.rule().outOnPatrol()
                        && rack.rule().qiBuffer() < ShanheConstants.SWORD_RACK_QI_BUFFER_CAP) {
                    int added = 0;
                    for (QiPillarBlockEntity p : activePillars) {
                        if (p.getBlockPos().distManhattan(srPos) <= 4 && p.rule().storage() > 0) {
                            int room = ShanheConstants.SWORD_RACK_QI_BUFFER_CAP - rack.rule().qiBuffer();
                            int d = p.rule().discharge(Math.min(4, room), roundIndex);
                            if (d > 0) {
                                added = rack.rule().chargeExternalQi(d);
                                p.syncSignal();
                                break;
                            }
                        }
                    }
                    if (added == 0) {
                        EarthQiColumnRule srCol = data.getOrCreateColumn(new ChunkPos(srPos));
                        srCol.beginRound(roundIndex);
                        int room = ShanheConstants.SWORD_RACK_QI_BUFFER_CAP - rack.rule().qiBuffer();
                        int pulled = srCol.drawNormal(Math.min(2, room));
                        if (pulled > 0) {
                            added = rack.rule().chargeExternalQi(pulled);
                        }
                    }
                    if (added > 0) {
                        rack.setChanged();
                    }
                }
            }
        }

        // Step active Artificial Crystallizers (draws 5/round ONLY from adjacent QiPillar or attached unstepped FlowValve)
        for (BlockPos cPos : data.activeCrystallizersSnapshot()) {
            if (!serverLevel.shouldTickBlocksAt(cPos)) continue;
            if (serverLevel.getBlockEntity(cPos) instanceof ArtificialCrystallizerBlockEntity cryst
                    && !cryst.isRemoved() && cryst.rule().hasShell() && !cryst.rule().outputFullStone()) {
                int supplied = 0;
                for (QiPillarBlockEntity pillar : activePillars) {
                    if (pillar.getBlockPos().distManhattan(cPos) <= 2 && pillar.rule().storage() >= 5) {
                        supplied = pillar.rule().discharge(5, roundIndex);
                        if (supplied >= 5) { pillar.syncSignal(); break; }
                    }
                }
                if (supplied < 5) {
                    for (FlowValveBlockEntity valve : activeValves) {
                        BlockPos srcPos = valve.findAttachedVeinSourcePos();
                        BlockPos vPos = valve.getBlockPos();
                        if (srcPos != null && !steppedVeinSources.contains(srcPos.asLong()) && vPos.distManhattan(cPos) <= 2) {
                            supplied = valve.resolveRule().stepRound(5, valve.forcedAuthorized());
                            steppedVeinSources.add(srcPos.asLong());
                            valve.setChanged();
                            if (supplied > 0) break;
                        }
                    }
                }
                cryst.rule().stepRound(supplied);
                cryst.setChanged();
            }
        }

        // Charge adjacent QiPillars from unstepped attached FlowValves (and run single idle recovery on unused attached vein sources)
        for (FlowValveBlockEntity valve : activeValves) {
            BlockPos srcPos = valve.findAttachedVeinSourcePos();
            if (srcPos == null) continue;
            long srcKey = srcPos.asLong();
            if (steppedVeinSources.contains(srcKey)) continue;
            BlockPos vPos = valve.getBlockPos();
            int chargedTotal = 0;
            for (QiPillarBlockEntity pillar : activePillars) {
                if (vPos.distManhattan(pillar.getBlockPos()) <= 2 && pillar.rule().storage() < ShanheConstants.QI_PILLAR_CAPACITY) {
                    int want = Math.min(ShanheConstants.SMALL_VEIN_NORMAL_OUTPUT, ShanheConstants.QI_PILLAR_CAPACITY - pillar.rule().storage());
                    int pulled = valve.resolveRule().stepRound(want, false);
                    steppedVeinSources.add(srcKey);
                    valve.setChanged();
                    if (pulled > 0) {
                        chargedTotal = pillar.rule().charge(pulled, roundIndex);
                        if (chargedTotal > 0) pillar.syncSignal();
                    }
                    break;
                }
            }
            if (!steppedVeinSources.contains(srcKey)) {
                valve.resolveRule().stepRound(0, false);
                steppedVeinSources.add(srcKey);
                valve.setChanged();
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

    private static boolean isNearOrSameChunk(BlockPos sourcePos, ChunkPos targetChunk, BlockPos targetBlock) {
        if (new ChunkPos(sourcePos).equals(targetChunk)) return true;
        return targetBlock != null
                && Math.abs(sourcePos.getX() - targetBlock.getX()) + Math.abs(sourcePos.getZ() - targetBlock.getZ()) <= 8
                && Math.abs(sourcePos.getY() - targetBlock.getY()) <= 3;
    }

    private static BlockPos parseConsumerBlockPos(String consumerId) {
        int colon = consumerId.indexOf(':');
        if (colon <= 0 || consumerId.startsWith("P:") || consumerId.startsWith("PR:") || consumerId.startsWith("GC:")) {
            return null;
        }
        try {
            return BlockPos.of(Long.parseLong(consumerId.substring(colon + 1)));
        } catch (NumberFormatException ignored) {
            return null;
        }
    }

    private static void consumeIntactCoreEmbryo(ServerPlayer player) {
        if (player.getAbilities().instabuild) return;
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack st = player.getInventory().getItem(i);
            if (st.getItem() instanceof CrudeCoreEmbryoItem && !CrudeCoreEmbryoItem.isDamagedEmbryo(st)) {
                st.shrink(1);
                return;
            }
        }
    }

    private static void damageIntactCoreEmbryo(ServerPlayer player) {
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack st = player.getInventory().getItem(i);
            if (st.getItem() instanceof CrudeCoreEmbryoItem && !CrudeCoreEmbryoItem.isDamagedEmbryo(st)) {
                CrudeCoreEmbryoItem.setDamaged(st, true);
                return;
            }
        }
    }

    private static void syncPlayer(ServerPlayer player) {
        player.getCapability(CultivationProvider.CAPABILITY).ifPresent(cap ->
                ShanheNetwork.sendToPlayer(player, new SyncCultivationPacket(cap.ledger().toSnapshot())));
    }
}
