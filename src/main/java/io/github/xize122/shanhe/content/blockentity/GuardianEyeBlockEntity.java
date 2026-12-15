package io.github.xize122.shanhe.content.blockentity;

import io.github.xize122.shanhe.content.block.GuardianEyeBlock;
import io.github.xize122.shanhe.content.item.LowSpiritStoneItem;
import io.github.xize122.shanhe.content.worlddata.EarthQiSavedData;
import io.github.xize122.shanhe.platform.registry.ShanheBlockEntities;
import io.github.xize122.shanhe.rules.formation.FormationHubRule;
import io.github.xize122.shanhe.rules.formation.GuardianBarrierRule;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;

public final class GuardianEyeBlockEntity extends BlockEntity {
    public static final int BARRIER_RADIUS = 8;

    private GuardianBarrierRule rule = new GuardianBarrierRule();
    @Nullable
    private BlockPos linkedHubPos;

    public GuardianEyeBlockEntity(BlockPos pos, BlockState state) {
        super(ShanheBlockEntities.GUARDIAN_EYE.get(), pos, state);
    }

    public GuardianBarrierRule rule() { return rule; }
    @Nullable public BlockPos linkedHubPos() { return linkedHubPos; }

    public void bindHub(@Nullable BlockPos hubPos) {
        this.linkedHubPos = hubPos == null ? null : hubPos.immutable();
        setChanged();
    }

    public FormationHubRule.Mode effectiveHubMode(ServerLevel sl) {
        if (linkedHubPos == null) return FormationHubRule.Mode.NORMAL;
        boolean loaded = sl.shouldTickBlocksAt(linkedHubPos);
        if (loaded && sl.getBlockEntity(linkedHubPos) instanceof FormationHubBlockEntity hub) {
            return hub.rule().effectiveLocalStrategy(true);
        }
        return FormationHubRule.Mode.ECONOMY;
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (level instanceof ServerLevel sl) {
            EarthQiSavedData.get(sl).registerGuardianEye(worldPosition);
            syncVisualState();
        }
    }

    @Override
    public void setRemoved() {
        if (level instanceof ServerLevel sl) {
            EarthQiSavedData.get(sl).unregisterGuardianEye(worldPosition);
        }
        super.setRemoved();
    }

    public void interact(ServerPlayer player, ItemStack held) {
        if (held.getItem() instanceof LowSpiritStoneItem) {
            int stoneQi = LowSpiritStoneItem.getQi(held);
            if (stoneQi > 0) {
                int added = rule.chargeEmergencyPool(stoneQi);
                if (added > 0) {
                    if (!player.getAbilities().instabuild) {
                        LowSpiritStoneItem.setQi(held, stoneQi - added);
                    }
                    syncSignal();
                    player.displayClientMessage(Component.translatable("message.shanhe.guardian_eye.charged",
                            added, rule.emergencyPool()), true);
                    return;
                }
            }
        }
        if (player.isShiftKeyDown()) {
            if (!rule.active()) {
                rule.activate(0);
            } else {
                rule = GuardianBarrierRule.fromSnapshot(new GuardianBarrierRule.Snapshot(
                        rule.emergencyPool(), false, rule.area(), rule.surface()));
            }
            syncSignal();
        }
        player.displayClientMessage(Component.translatable("message.shanhe.guardian_eye.status",
                rule.active() ? 1 : 0, rule.maintenanceCost(), rule.emergencyPool()), true);
    }

    public boolean hasHostilesNearby(ServerLevel sl, int radius) {
        AABB box = new AABB(worldPosition).inflate(radius);
        return !sl.getEntitiesOfClass(Monster.class, box).isEmpty();
    }

    public void protectArea(ServerLevel sl) {
        if (!rule.active()) return;
        AABB box = new AABB(worldPosition).inflate(BARRIER_RADIUS);
        Vec3 center = Vec3.atCenterOf(worldPosition);
        for (Monster monster : sl.getEntitiesOfClass(Monster.class, box)) {
            Vec3 away = monster.position().subtract(center);
            double len = away.horizontalDistance();
            if (len < 0.01) away = new Vec3(1, 0, 0);
            else away = new Vec3(away.x / len, 0.15, away.z / len);
            monster.setDeltaMovement(away.scale(0.65));
            monster.hurtMarked = true;
        }
        for (Projectile proj : sl.getEntitiesOfClass(Projectile.class, box)) {
            if (!(proj.getOwner() instanceof Player) && !proj.isRemoved() && rule.emergencyPool() > 0) {
                proj.discard();
                rule = GuardianBarrierRule.fromSnapshot(new GuardianBarrierRule.Snapshot(
                        Math.max(0, rule.emergencyPool() - 1), rule.active(), rule.area(), rule.surface()));
                syncSignal();
            }
        }
    }

    public void syncVisualState() {
        if (level == null || level.isClientSide) return;
        BlockState state = getBlockState();
        if (state.hasProperty(GuardianEyeBlock.ACTIVE) && state.getValue(GuardianEyeBlock.ACTIVE) != rule.active()) {
            level.setBlock(worldPosition, state.setValue(GuardianEyeBlock.ACTIVE, rule.active()), 3);
        }
    }

    public void syncSignal() {
        setChanged();
        syncVisualState();
        if (level != null && !level.isClientSide) {
            level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        GuardianBarrierRule.Snapshot s = rule.toSnapshot();
        tag.putInt("pool", s.emergencyPool());
        tag.putBoolean("active", s.active());
        tag.putInt("area", s.area());
        tag.putInt("surface", s.surface());
        if (linkedHubPos != null) {
            tag.putLong("hub_pos", linkedHubPos.asLong());
        }
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        int a = tag.contains("area") ? tag.getInt("area") : 16;
        int surf = tag.contains("surface") ? tag.getInt("surface") : 80;
        rule = GuardianBarrierRule.fromSnapshot(new GuardianBarrierRule.Snapshot(
                tag.getInt("pool"), tag.getBoolean("active"), a, surf));
        linkedHubPos = tag.contains("hub_pos") ? BlockPos.of(tag.getLong("hub_pos")) : null;
    }
}
