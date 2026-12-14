package io.github.xize122.shanhe.content.blockentity;

import io.github.xize122.shanhe.content.worlddata.EarthQiSavedData;
import io.github.xize122.shanhe.platform.registry.ShanheBlockEntities;
import io.github.xize122.shanhe.rules.qi.QiPillarRule;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public final class QiPillarBlockEntity extends BlockEntity {
    private QiPillarRule rule = new QiPillarRule();

    public QiPillarBlockEntity(BlockPos pos, BlockState state) {
        super(ShanheBlockEntities.QI_PILLAR.get(), pos, state);
    }

    public QiPillarRule rule() { return rule; }

    @Override
    public void onLoad() {
        super.onLoad();
        if (level instanceof ServerLevel sl) {
            EarthQiSavedData.get(sl).registerQiPillar(worldPosition);
        }
    }

    @Override
    public void setRemoved() {
        if (level instanceof ServerLevel sl) {
            EarthQiSavedData.get(sl).unregisterQiPillar(worldPosition);
        }
        super.setRemoved();
    }

    public void interact(ServerPlayer player) {
        player.displayClientMessage(Component.translatable("message.shanhe.qi_pillar.status",
                rule.storage(), rule.comparatorOutput()), true);
    }

    public void syncSignal() {
        if (level != null && !level.isClientSide) {
            level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
            setChanged();
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("storage", rule.toSnapshot().storage());
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        rule = QiPillarRule.fromSnapshot(new QiPillarRule.Snapshot(tag.getInt("storage")));
    }
}
