package io.github.xize122.shanhe.content.blockentity;

import io.github.xize122.shanhe.content.block.SmallFlagBlock;
import io.github.xize122.shanhe.platform.registry.ShanheBlockEntities;
import io.github.xize122.shanhe.rules.formation.FormationNetworkRule;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.Nullable;
import java.util.UUID;

public final class SmallFlagBlockEntity extends BlockEntity {
    private UUID instanceUid = UUID.randomUUID();
    @Nullable
    private UUID ownerUid;
    @Nullable
    private BlockPos linkedTargetPos;
    @Nullable
    private UUID expectedTargetUid;
    private int statusCode = FormationNetworkRule.STATUS_READY;

    public SmallFlagBlockEntity(BlockPos pos, BlockState state) {
        super(ShanheBlockEntities.SMALL_FLAG.get(), pos, state);
    }

    public UUID instanceUid() { return instanceUid; }
    @Nullable public UUID ownerUid() { return ownerUid; }
    public void setOwnerUid(@Nullable UUID ownerUid) { this.ownerUid = ownerUid; setChanged(); }
    @Nullable public BlockPos linkedTargetPos() { return linkedTargetPos; }
    @Nullable public UUID expectedTargetUid() { return expectedTargetUid; }
    public int statusCode() { return statusCode; }

    public void linkTo(BlockPos targetPos, UUID targetUid) {
        this.linkedTargetPos = targetPos.immutable();
        this.expectedTargetUid = targetUid;
        this.statusCode = FormationNetworkRule.STATUS_STABLE;
        syncFaultState();
        setChanged();
    }

    public void updateStatus(int code) {
        if (this.statusCode != code) {
            this.statusCode = code;
            syncFaultState();
            setChanged();
        }
    }

    public void syncFaultState() {
        if (level == null || level.isClientSide) return;
        BlockState current = getBlockState();
        if (current.getBlock() instanceof SmallFlagBlock) {
            boolean fault = statusCode == FormationNetworkRule.STATUS_LINK_BROKEN;
            if (current.getValue(SmallFlagBlock.FAULT) != fault) {
                level.setBlock(worldPosition, current.setValue(SmallFlagBlock.FAULT, fault), 3);
            }
        }
    }

    public FormationNetworkRule.FlagTier tier() {
        if (getBlockState().getBlock() instanceof SmallFlagBlock fb) {
            return fb.tier();
        }
        return FormationNetworkRule.FlagTier.SMALL;
    }

    public FormationNetworkRule.FlagNode toNode() {
        return new FormationNetworkRule.FlagNode(
                worldPosition.asLong(),
                instanceUid.toString(),
                ownerUid == null ? "" : ownerUid.toString(),
                tier(),
                linkedTargetPos != null && expectedTargetUid != null,
                linkedTargetPos == null ? 0L : linkedTargetPos.asLong(),
                expectedTargetUid == null ? "" : expectedTargetUid.toString()
        );
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putUUID("instance_uid", instanceUid);
        if (ownerUid != null) tag.putUUID("owner_uid", ownerUid);
        if (linkedTargetPos != null) tag.putLong("target_pos", linkedTargetPos.asLong());
        if (expectedTargetUid != null) tag.putUUID("target_uid", expectedTargetUid);
        tag.putInt("status_code", statusCode);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        instanceUid = tag.hasUUID("instance_uid") ? tag.getUUID("instance_uid") : UUID.randomUUID();
        ownerUid = tag.hasUUID("owner_uid") ? tag.getUUID("owner_uid") : null;
        linkedTargetPos = tag.contains("target_pos") ? BlockPos.of(tag.getLong("target_pos")) : null;
        expectedTargetUid = tag.hasUUID("target_uid") ? tag.getUUID("target_uid") : null;
        statusCode = tag.contains("status_code") ? tag.getInt("status_code") : FormationNetworkRule.STATUS_READY;
    }
}
