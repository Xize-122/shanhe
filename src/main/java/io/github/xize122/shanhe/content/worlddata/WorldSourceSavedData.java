package io.github.xize122.shanhe.content.worlddata;

import io.github.xize122.shanhe.api.ShanheConstants;
import io.github.xize122.shanhe.rules.world.WorldSourceLedger;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;

public final class WorldSourceSavedData extends SavedData {
    private static final String DATA_NAME = ShanheConstants.MOD_ID + "_world_sources";

    private final WorldSourceLedger ledger = new WorldSourceLedger();

    public static WorldSourceSavedData get(ServerLevel level) {
        MinecraftServer server = level.getServer();
        ServerLevel overworld = server.getLevel(Level.OVERWORLD);
        ServerLevel target = overworld != null ? overworld : level;
        return target.getDataStorage().computeIfAbsent(WorldSourceSavedData::load, WorldSourceSavedData::new, DATA_NAME);
    }

    public WorldSourceLedger ledger() {
        return ledger;
    }

    public void markModified() {
        setDirty();
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        ListTag list = new ListTag();
        for (WorldSourceLedger.SourceEntry e : ledger.allEntries().values()) {
            CompoundTag item = new CompoundTag();
            item.putString("id", e.sourceId());
            item.putString("dim", e.dimensionId());
            item.putString("state", e.state().name());
            item.putInt("units", e.remainingUnits());
            list.add(item);
        }
        tag.put("sources", list);
        return tag;
    }

    public static WorldSourceSavedData load(CompoundTag tag) {
        WorldSourceSavedData data = new WorldSourceSavedData();
        ListTag list = tag.getList("sources", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag item = list.getCompound(i);
            WorldSourceLedger.SourceState st = WorldSourceLedger.SourceState.DEPLETED;
            try {
                st = WorldSourceLedger.SourceState.valueOf(item.getString("state"));
            } catch (IllegalArgumentException ignored) {}
            data.ledger.restoreEntry(new WorldSourceLedger.SourceEntry(
                    item.getString("id"),
                    item.getString("dim"),
                    st,
                    Math.max(0, item.getInt("units"))
            ));
        }
        return data;
    }
}
