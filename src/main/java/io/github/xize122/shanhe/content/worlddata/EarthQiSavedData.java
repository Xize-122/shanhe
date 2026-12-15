package io.github.xize122.shanhe.content.worlddata;

import io.github.xize122.shanhe.api.ShanheConstants;
import io.github.xize122.shanhe.rules.qi.EarthQiColumnRule;
import io.github.xize122.shanhe.rules.qi.VeinAndValveRule;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Per-dimension SavedData holding 16x16 horizontal column earth qi balances and the global 20-tick round clock.
 */
public final class EarthQiSavedData extends SavedData {
    private static final String DATA_NAME = ShanheConstants.MOD_ID + "_earth_qi";

    private final Long2ObjectMap<EarthQiColumnRule> columns = new Long2ObjectOpenHashMap<>();
    private final Long2ObjectMap<VeinAndValveRule> veinPools = new Long2ObjectOpenHashMap<>();
    private final Set<BlockPos> activeQiLamps = new HashSet<>();
    private final Set<BlockPos> activeSeedlingBasins = new HashSet<>();
    private final Set<BlockPos> activeDryingRacks = new HashSet<>();
    private final Set<BlockPos> activeAlchemyFurnaces = new HashSet<>();
    private final Set<BlockPos> activeForgingFurnaces = new HashSet<>();
    private final Set<BlockPos> activeGatheringEyes = new HashSet<>();
    private final Set<BlockPos> activeReleasePedestals = new HashSet<>();
    private final Set<BlockPos> activeDualReleasePedestals = new HashSet<>();
    private final Set<BlockPos> activeQiPillars = new HashSet<>();
    private final Set<BlockPos> activeFlowValves = new HashSet<>();
    private final Set<BlockPos> activeCrystallizers = new HashSet<>();
    private final Set<BlockPos> activeGuardianEyes = new HashSet<>();
    private final Set<BlockPos> activeFormationHubs = new HashSet<>();
    private final Set<BlockPos> activeObservatories = new HashSet<>();
    private final Set<BlockPos> activePuppetBenches = new HashSet<>();
    private final Set<BlockPos> activeSwordRacks = new HashSet<>();
    private final Map<BlockPos, BlockPos> sancaiKeyBlockOwners = new HashMap<>();
    private final Map<BlockPos, Set<BlockPos>> sancaiOwnedByFurnace = new HashMap<>();
    private long currentRound = 0L;
    private int subRoundTicks = 0;

    public static EarthQiSavedData get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(EarthQiSavedData::load, EarthQiSavedData::new, DATA_NAME);
    }

    public EarthQiColumnRule getOrCreateColumn(ChunkPos chunkPos) {
        long key = chunkPos.toLong();
        EarthQiColumnRule rule = columns.get(key);
        if (rule == null) {
            rule = new EarthQiColumnRule();
            columns.put(key, rule);
            setDirty();
        }
        return rule;
    }

    public VeinAndValveRule getOrCreateVeinPool(BlockPos sourcePos) {
        long key = sourcePos.asLong();
        VeinAndValveRule rule = veinPools.get(key);
        if (rule == null) {
            rule = new VeinAndValveRule();
            veinPools.put(key, rule);
            setDirty();
        }
        return rule;
    }

    /**
     * Advances the dimension clock by 1 tick. Returns true whenever a full 20-tick round completes.
     */
    public boolean tickClock() {
        subRoundTicks++;
        if (subRoundTicks >= ShanheConstants.TICKS_PER_ROUND) {
            subRoundTicks = 0;
            currentRound++;
            setDirty();
            return true;
        }
        return false;
    }

    public long currentRound() {
        return currentRound;
    }

    public void registerQiLamp(BlockPos pos) {
        activeQiLamps.add(pos.immutable());
    }

    public void unregisterQiLamp(BlockPos pos) {
        activeQiLamps.remove(pos);
    }

    public Set<BlockPos> activeQiLampsSnapshot() {
        return Collections.unmodifiableSet(new HashSet<>(activeQiLamps));
    }

    public void registerSeedlingBasin(BlockPos pos) {
        activeSeedlingBasins.add(pos.immutable());
    }

    public void unregisterSeedlingBasin(BlockPos pos) {
        activeSeedlingBasins.remove(pos);
    }

    public Set<BlockPos> activeSeedlingBasinsSnapshot() {
        return Collections.unmodifiableSet(new HashSet<>(activeSeedlingBasins));
    }

    public void registerDryingRack(BlockPos pos) {
        activeDryingRacks.add(pos.immutable());
    }

    public void unregisterDryingRack(BlockPos pos) {
        activeDryingRacks.remove(pos);
    }

    public Set<BlockPos> activeDryingRacksSnapshot() {
        return Collections.unmodifiableSet(new HashSet<>(activeDryingRacks));
    }

    public void registerAlchemyFurnace(BlockPos pos) {
        activeAlchemyFurnaces.add(pos.immutable());
    }

    public void unregisterAlchemyFurnace(BlockPos pos) {
        activeAlchemyFurnaces.remove(pos);
    }

    public Set<BlockPos> activeAlchemyFurnacesSnapshot() {
        return Collections.unmodifiableSet(new HashSet<>(activeAlchemyFurnaces));
    }

    public void registerForgingFurnace(BlockPos pos) {
        activeForgingFurnaces.add(pos.immutable());
    }

    public void unregisterForgingFurnace(BlockPos pos) {
        activeForgingFurnaces.remove(pos);
    }

    public Set<BlockPos> activeForgingFurnacesSnapshot() {
        return Collections.unmodifiableSet(new HashSet<>(activeForgingFurnaces));
    }

    public void registerGatheringEye(BlockPos pos) {
        activeGatheringEyes.add(pos.immutable());
    }

    public void unregisterGatheringEye(BlockPos pos) {
        activeGatheringEyes.remove(pos);
    }

    public Set<BlockPos> activeGatheringEyesSnapshot() {
        return Collections.unmodifiableSet(new HashSet<>(activeGatheringEyes));
    }

    public void registerReleasePedestal(BlockPos pos) {
        activeReleasePedestals.add(pos.immutable());
    }

    public void unregisterReleasePedestal(BlockPos pos) {
        activeReleasePedestals.remove(pos);
    }

    public Set<BlockPos> activeReleasePedestalsSnapshot() {
        return Collections.unmodifiableSet(new HashSet<>(activeReleasePedestals));
    }

    public void registerDualReleasePedestal(BlockPos pos) { activeDualReleasePedestals.add(pos.immutable()); }
    public void unregisterDualReleasePedestal(BlockPos pos) { activeDualReleasePedestals.remove(pos); }
    public Set<BlockPos> activeDualReleasePedestalsSnapshot() { return Collections.unmodifiableSet(new HashSet<>(activeDualReleasePedestals)); }

    public void registerQiPillar(BlockPos pos) { activeQiPillars.add(pos.immutable()); }
    public void unregisterQiPillar(BlockPos pos) { activeQiPillars.remove(pos); }
    public Set<BlockPos> activeQiPillarsSnapshot() { return Collections.unmodifiableSet(new HashSet<>(activeQiPillars)); }

    public void registerFlowValve(BlockPos pos) { activeFlowValves.add(pos.immutable()); }
    public void unregisterFlowValve(BlockPos pos) { activeFlowValves.remove(pos); }
    public Set<BlockPos> activeFlowValvesSnapshot() { return Collections.unmodifiableSet(new HashSet<>(activeFlowValves)); }

    public void registerCrystallizer(BlockPos pos) { activeCrystallizers.add(pos.immutable()); }
    public void unregisterCrystallizer(BlockPos pos) { activeCrystallizers.remove(pos); }
    public Set<BlockPos> activeCrystallizersSnapshot() { return Collections.unmodifiableSet(new HashSet<>(activeCrystallizers)); }

    public void registerGuardianEye(BlockPos pos) { activeGuardianEyes.add(pos.immutable()); }
    public void unregisterGuardianEye(BlockPos pos) { activeGuardianEyes.remove(pos); }
    public Set<BlockPos> activeGuardianEyesSnapshot() { return Collections.unmodifiableSet(new HashSet<>(activeGuardianEyes)); }

    public void registerFormationHub(BlockPos pos) { activeFormationHubs.add(pos.immutable()); }
    public void unregisterFormationHub(BlockPos pos) { activeFormationHubs.remove(pos); }
    public Set<BlockPos> activeFormationHubsSnapshot() { return Collections.unmodifiableSet(new HashSet<>(activeFormationHubs)); }

    public void registerObservatory(BlockPos pos) { activeObservatories.add(pos.immutable()); }
    public void unregisterObservatory(BlockPos pos) { activeObservatories.remove(pos); }
    public Set<BlockPos> activeObservatoriesSnapshot() { return Collections.unmodifiableSet(new HashSet<>(activeObservatories)); }

    public void registerPuppetBench(BlockPos pos) { activePuppetBenches.add(pos.immutable()); }
    public void unregisterPuppetBench(BlockPos pos) { activePuppetBenches.remove(pos); }
    public Set<BlockPos> activePuppetBenchesSnapshot() { return Collections.unmodifiableSet(new HashSet<>(activePuppetBenches)); }

    public void registerSwordRack(BlockPos pos) { activeSwordRacks.add(pos.immutable()); }
    public void unregisterSwordRack(BlockPos pos) { activeSwordRacks.remove(pos); }
    public Set<BlockPos> activeSwordRacksSnapshot() { return Collections.unmodifiableSet(new HashSet<>(activeSwordRacks)); }

    public boolean isKeyBlockOwnedByOther(BlockPos keyBlock, BlockPos requesterFurnace) {
        BlockPos owner = sancaiKeyBlockOwners.get(keyBlock);
        return owner != null && !owner.equals(requesterFurnace);
    }

    public BlockPos ownerOfKeyBlock(BlockPos keyBlock) {
        return sancaiKeyBlockOwners.get(keyBlock);
    }

    public void bindSancaiStove(BlockPos furnacePos, Set<BlockPos> keyBlocks) {
        unbindSancaiStove(furnacePos);
        BlockPos immutableFurnace = furnacePos.immutable();
        Set<BlockPos> owned = new HashSet<>();
        for (BlockPos pos : keyBlocks) {
            BlockPos imm = pos.immutable();
            sancaiKeyBlockOwners.put(imm, immutableFurnace);
            owned.add(imm);
        }
        sancaiOwnedByFurnace.put(immutableFurnace, owned);
    }

    public void unbindSancaiStove(BlockPos furnacePos) {
        Set<BlockPos> prev = sancaiOwnedByFurnace.remove(furnacePos);
        if (prev != null) {
            for (BlockPos pos : prev) {
                if (furnacePos.equals(sancaiKeyBlockOwners.get(pos))) {
                    sancaiKeyBlockOwners.remove(pos);
                }
            }
        }
    }

    public void markModified() {
        setDirty();
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        tag.putLong("current_round", currentRound);
        tag.putInt("sub_round_ticks", subRoundTicks);

        ListTag colList = new ListTag();
        for (Long2ObjectMap.Entry<EarthQiColumnRule> entry : columns.long2ObjectEntrySet()) {
            EarthQiColumnRule.Snapshot snap = entry.getValue().toSnapshot();
            CompoundTag cTag = new CompoundTag();
            cTag.putLong("chunk", entry.getLongKey());
            cTag.putInt("storage", snap.storage());
            cTag.putInt("issued", snap.issuedThisRound());
            cTag.putLong("last_round", snap.lastProcessedRound());
            colList.add(cTag);
        }
        tag.put("columns", colList);

        ListTag stoveList = new ListTag();
        for (Map.Entry<BlockPos, Set<BlockPos>> entry : sancaiOwnedByFurnace.entrySet()) {
            CompoundTag sTag = new CompoundTag();
            sTag.putLong("furnace", entry.getKey().asLong());
            long[] keys = entry.getValue().stream().mapToLong(BlockPos::asLong).toArray();
            sTag.putLongArray("keys", keys);
            stoveList.add(sTag);
        }
        tag.put("multiblock_owners", stoveList);

        ListTag veinList = new ListTag();
        for (Long2ObjectMap.Entry<VeinAndValveRule> entry : veinPools.long2ObjectEntrySet()) {
            VeinAndValveRule.Snapshot vSnap = entry.getValue().toSnapshot();
            CompoundTag vTag = new CompoundTag();
            vTag.putLong("source_pos", entry.getLongKey());
            vTag.putInt("storage", vSnap.storage());
            vTag.putBoolean("lockout", vSnap.forcedLockout());
            veinList.add(vTag);
        }
        tag.put("vein_pools", veinList);
        return tag;
    }

    public static EarthQiSavedData load(CompoundTag tag) {
        EarthQiSavedData data = new EarthQiSavedData();
        data.currentRound = tag.getLong("current_round");
        data.subRoundTicks = Math.max(0, Math.min(ShanheConstants.TICKS_PER_ROUND - 1, tag.getInt("sub_round_ticks")));

        ListTag colList = tag.getList("columns", Tag.TAG_COMPOUND);
        for (int i = 0; i < colList.size(); i++) {
            CompoundTag cTag = colList.getCompound(i);
            long chunkKey = cTag.getLong("chunk");
            EarthQiColumnRule.Snapshot snap = new EarthQiColumnRule.Snapshot(
                    cTag.getInt("storage"),
                    cTag.getInt("issued"),
                    cTag.getLong("last_round")
            );
            data.columns.put(chunkKey, EarthQiColumnRule.fromSnapshot(snap));
        }

        ListTag stoveList = tag.getList("multiblock_owners", Tag.TAG_COMPOUND);
        for (int i = 0; i < stoveList.size(); i++) {
            CompoundTag sTag = stoveList.getCompound(i);
            BlockPos furnacePos = BlockPos.of(sTag.getLong("furnace")).immutable();
            Set<BlockPos> owned = new HashSet<>();
            for (long keyLong : sTag.getLongArray("keys")) {
                BlockPos kp = BlockPos.of(keyLong).immutable();
                owned.add(kp);
                data.sancaiKeyBlockOwners.put(kp, furnacePos);
            }
            if (!owned.isEmpty()) {
                data.sancaiOwnedByFurnace.put(furnacePos, owned);
            }
        }

        ListTag veinList = tag.getList("vein_pools", Tag.TAG_COMPOUND);
        for (int i = 0; i < veinList.size(); i++) {
            CompoundTag vTag = veinList.getCompound(i);
            long srcKey = vTag.getLong("source_pos");
            VeinAndValveRule.Snapshot vSnap = new VeinAndValveRule.Snapshot(
                    vTag.getInt("storage"),
                    vTag.getBoolean("lockout")
            );
            data.veinPools.put(srcKey, VeinAndValveRule.fromSnapshot(vSnap));
        }
        return data;
    }
}
