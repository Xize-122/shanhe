package io.github.xize122.shanhe.content.blockentity;

import io.github.xize122.shanhe.content.block.ObservatoryArmillaryBlock;
import io.github.xize122.shanhe.content.worlddata.EarthQiSavedData;
import io.github.xize122.shanhe.platform.registry.ShanheBlockEntities;
import io.github.xize122.shanhe.rules.profession.StarlightObservatoryRule;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class ObservatoryArmillaryBlockEntity extends BlockEntity {
    private int starlightCharge = 0;
    @Nullable
    private BlockPos firstLensPos;

    public ObservatoryArmillaryBlockEntity(BlockPos pos, BlockState state) {
        super(ShanheBlockEntities.OBSERVATORY_ARMILLARY.get(), pos, state);
    }

    public int starlightCharge() { return starlightCharge; }
    @Nullable public BlockPos firstLensPos() { return firstLensPos; }

    public void setFirstLensPos(@Nullable BlockPos pos) {
        this.firstLensPos = pos == null ? null : pos.immutable();
        setChanged();
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (level instanceof ServerLevel sl) {
            EarthQiSavedData.get(sl).registerObservatory(worldPosition);
            syncVisualState(starlightCharge > 0);
        }
    }

    public void syncVisualState(boolean lit) {
        if (level == null || level.isClientSide) return;
        BlockState state = getBlockState();
        if (state.hasProperty(ObservatoryArmillaryBlock.LIT) && state.getValue(ObservatoryArmillaryBlock.LIT) != lit) {
            level.setBlock(worldPosition, state.setValue(ObservatoryArmillaryBlock.LIT, lit), 3);
        }
    }

    @Override
    public void setRemoved() {
        if (level instanceof ServerLevel sl) {
            EarthQiSavedData.get(sl).unregisterObservatory(worldPosition);
        }
        super.setRemoved();
    }

    public int evaluateStarlightChain(ServerLevel sl) {
        int sky = sl.getBrightness(LightLayer.SKY, worldPosition.above());
        boolean night = sl.isNight();
        if (firstLensPos == null) {
            int direct = StarlightObservatoryRule.observeTick(sky, night, 100);
            if (direct > 0) {
                starlightCharge = Math.min(100, starlightCharge + 5);
                setChanged();
            }
            syncVisualState(direct > 0);
            return direct;
        }
        List<StarlightObservatoryRule.HopSegment> segments = new ArrayList<>();
        List<StarlightLensBlockEntity> lenses = new ArrayList<>();
        Set<BlockPos> visited = new HashSet<>();
        BlockPos from = worldPosition;
        BlockPos next = firstLensPos;
        while (next != null && segments.size() < StarlightObservatoryRule.MAX_HOPS && visited.add(next)) {
            int dist = (int) Math.round(Math.sqrt(from.distSqr(next)));
            boolean blocked = isSegmentOpaqueBlocked(sl, from, next);
            segments.add(new StarlightObservatoryRule.HopSegment(dist, blocked));
            if (sl.shouldTickBlocksAt(next) && sl.getBlockEntity(next) instanceof StarlightLensBlockEntity lens) {
                lenses.add(lens);
                from = next;
                next = lens.nextTargetPos();
            } else {
                segments.add(new StarlightObservatoryRule.HopSegment(dist, true));
                break;
            }
        }
        StarlightObservatoryRule.BeamResult beam = StarlightObservatoryRule.traceLensBeam(100, segments);
        int effective = StarlightObservatoryRule.observeTick(sky, night, beam.finalStrength());
        for (StarlightLensBlockEntity lens : lenses) {
            lens.setLastOutputStrength(effective);
        }
        if (effective > 0) {
            starlightCharge = Math.min(100, starlightCharge + Math.max(1, effective / 10));
            setChanged();
        }
        syncVisualState(effective > 0);
        return effective;
    }

    private static boolean isSegmentOpaqueBlocked(ServerLevel sl, BlockPos from, BlockPos to) {
        double dx = to.getX() - from.getX();
        double dy = to.getY() - from.getY();
        double dz = to.getZ() - from.getZ();
        int steps = Math.max(2, (int) Math.ceil(Math.sqrt(dx * dx + dy * dy + dz * dz) * 2.0));
        for (int i = 1; i < steps; i++) {
            double t = i / (double) steps;
            BlockPos sample = BlockPos.containing(
                    from.getX() + 0.5 + dx * t,
                    from.getY() + 0.5 + dy * t,
                    from.getZ() + 0.5 + dz * t);
            if (!sample.equals(from) && !sample.equals(to) && sl.shouldTickBlocksAt(sample)) {
                if (sl.getBlockState(sample).isSolidRender(sl, sample)) {
                    return true;
                }
            }
        }
        return false;
    }

    public void interact(ServerPlayer player) {
        if (level instanceof ServerLevel sl) {
            int sky = sl.getBrightness(LightLayer.SKY, worldPosition.above());
            int effective = evaluateStarlightChain(sl);
            player.displayClientMessage(
                    Component.translatable("message.shanhe.observatory_armillary.status",
                            effective > 0 ? 1 : 0, sky, starlightCharge),
                    true);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("starlightCharge", starlightCharge);
        if (firstLensPos != null) {
            tag.putLong("first_lens", firstLensPos.asLong());
        }
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        starlightCharge = tag.getInt("starlightCharge");
        firstLensPos = tag.contains("first_lens") ? BlockPos.of(tag.getLong("first_lens")) : null;
    }
}
