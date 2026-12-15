package io.github.xize122.shanhe.content.blockentity;

import io.github.xize122.shanhe.content.block.FormationHubBlock;
import io.github.xize122.shanhe.content.worlddata.EarthQiSavedData;
import io.github.xize122.shanhe.platform.registry.ShanheBlockEntities;
import io.github.xize122.shanhe.rules.formation.FormationHubRule;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.HashSet;
import java.util.Set;

public final class FormationHubBlockEntity extends BlockEntity {
    private FormationHubRule rule = new FormationHubRule();
    private final Set<BlockPos> linkedGuardians = new HashSet<>();

    public FormationHubBlockEntity(BlockPos pos, BlockState state) {
        super(ShanheBlockEntities.FORMATION_HUB.get(), pos, state);
    }

    public FormationHubRule rule() { return rule; }

    public void linkGuardianEye(BlockPos eyePos) {
        linkedGuardians.add(eyePos.immutable());
        setChanged();
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (level instanceof ServerLevel sl) {
            EarthQiSavedData.get(sl).registerFormationHub(worldPosition);
            syncVisualState();
        }
    }

    @Override
    public void setRemoved() {
        if (level instanceof ServerLevel sl) {
            EarthQiSavedData.get(sl).unregisterFormationHub(worldPosition);
        }
        super.setRemoved();
    }

    public void syncVisualState() {
        if (level == null || level.isClientSide) return;
        int modeIdx = FormationHubBlock.modeIndex(rule.mode());
        BlockState state = getBlockState();
        if (state.hasProperty(FormationHubBlock.MODE) && state.getValue(FormationHubBlock.MODE) != modeIdx) {
            level.setBlock(worldPosition, state.setValue(FormationHubBlock.MODE, modeIdx), 3);
        }
    }

    public void interact(ServerPlayer player) {
        FormationHubRule.Mode[] modes = FormationHubRule.Mode.values();
        FormationHubRule.Mode next = modes[(rule.mode().ordinal() + 1) % modes.length];
        rule.setMode(next);
        setChanged();
        syncVisualState();
        player.displayClientMessage(Component.translatable("message.shanhe.formation_hub.mode", next.name()), true);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putString("mode", rule.toSnapshot().mode().name());
        long[] eyes = linkedGuardians.stream().mapToLong(BlockPos::asLong).toArray();
        tag.putLongArray("linked_guardians", eyes);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        FormationHubRule.Mode m = FormationHubRule.Mode.NORMAL;
        if (tag.contains("mode")) {
            try { m = FormationHubRule.Mode.valueOf(tag.getString("mode")); } catch (IllegalArgumentException ignored) {}
        }
        rule = FormationHubRule.fromSnapshot(new FormationHubRule.Snapshot(m));
        linkedGuardians.clear();
        for (long l : tag.getLongArray("linked_guardians")) {
            linkedGuardians.add(BlockPos.of(l).immutable());
        }
    }
}
