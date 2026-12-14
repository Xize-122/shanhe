package io.github.xize122.shanhe.content.worlddata;

import io.github.xize122.shanhe.api.ShanheConstants;
import io.github.xize122.shanhe.rules.sword.UniqueArtifactLedger;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.UUID;

public final class UniqueArtifactSavedData extends SavedData {
    private static final String DATA_NAME = ShanheConstants.MOD_ID + "_unique_artifacts";

    private final UniqueArtifactLedger ledger = new UniqueArtifactLedger();

    public static UniqueArtifactSavedData get(ServerLevel level) {
        MinecraftServer server = level.getServer();
        ServerLevel overworld = server.getLevel(Level.OVERWORLD);
        ServerLevel target = overworld != null ? overworld : level;
        return target.getDataStorage().computeIfAbsent(UniqueArtifactSavedData::load, UniqueArtifactSavedData::new, DATA_NAME);
    }

    public UniqueArtifactLedger.ArtifactEntry registerNew(String holderId) {
        String uid = UUID.randomUUID().toString();
        UniqueArtifactLedger.ArtifactEntry entry = ledger.registerNew(uid, holderId);
        if (entry != null) {
            setDirty();
        }
        return entry;
    }

    public UniqueArtifactLedger ledger() {
        return ledger;
    }

    public void markModified() {
        setDirty();
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        ListTag list = new ListTag();
        for (UniqueArtifactLedger.ArtifactEntry e : ledger.allEntries().values()) {
            CompoundTag item = new CompoundTag();
            item.putString("uid", e.uid());
            item.putInt("gen", e.generation());
            item.putString("state", e.state().name());
            item.putString("holder", e.holderId());
            list.add(item);
        }
        tag.put("entries", list);
        return tag;
    }

    public static UniqueArtifactSavedData load(CompoundTag tag) {
        UniqueArtifactSavedData data = new UniqueArtifactSavedData();
        ListTag list = tag.getList("entries", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag item = list.getCompound(i);
            UniqueArtifactLedger.State st = UniqueArtifactLedger.State.IN_HAND;
            try {
                st = UniqueArtifactLedger.State.valueOf(item.getString("state"));
            } catch (IllegalArgumentException ignored) {}
            data.ledger.restoreEntry(new UniqueArtifactLedger.ArtifactEntry(
                    item.getString("uid"),
                    Math.max(1, item.getInt("gen")),
                    st,
                    item.getString("holder")
            ));
        }
        return data;
    }
}
