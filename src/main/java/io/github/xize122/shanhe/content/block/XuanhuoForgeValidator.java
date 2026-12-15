package io.github.xize122.shanhe.content.block;

import io.github.xize122.shanhe.content.blockentity.ForgingFurnaceBlockEntity;
import io.github.xize122.shanhe.content.worlddata.EarthQiSavedData;
import io.github.xize122.shanhe.platform.registry.ShanheBlocks;
import io.github.xize122.shanhe.rules.formation.XuanhuoForgeRule;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;

import java.util.HashSet;
import java.util.Set;

/**
 * World-level validator and binder for Tier-2 Blast Forge (3x3x2) and Tier-3 Xuanhuo Forge (5x5x3).
 * Prevents cross-multiblock key sharing and smoothly downgrades 3 -> 2 -> 1 when blocks break.
 */
public final class XuanhuoForgeValidator {
    private static final int[][] CORNERS = { {-1, -1}, {1, -1}, {-1, 1}, {1, 1} };
    private static final int[][] OUTER_CARDINALS = { {-2, 0}, {2, 0}, {0, -2}, {0, 2} };

    private XuanhuoForgeValidator() {}

    public static XuanhuoForgeRule.ValidationResult validateAndApply(
            ServerLevel level,
            BlockPos furnacePos,
            ForgingFurnaceBlockEntity furnace
    ) {
        return validateAndApply(level, furnacePos, furnace, null);
    }

    public static XuanhuoForgeRule.ValidationResult validateAndApply(
            ServerLevel level,
            BlockPos furnacePos,
            ForgingFurnaceBlockEntity furnace,
            @javax.annotation.Nullable BlockPos ignoredBrokenPos
    ) {
        EarthQiSavedData data = EarthQiSavedData.get(level);
        BlockPos baseCenter = furnacePos.below();
        Set<BlockPos> keys = new HashSet<>();

        BlockState below = baseCenter.equals(ignoredBrokenPos) ? Blocks.AIR.defaultBlockState() : level.getBlockState(baseCenter);
        boolean hasBottomHeat = below.getBlock() instanceof CampfireBlock || below.is(Blocks.LAVA) || below.is(Blocks.MAGMA_BLOCK);

        int innerRef = 0;
        for (Direction d : Direction.Plane.HORIZONTAL) {
            BlockPos p = baseCenter.relative(d);
            if (!p.equals(ignoredBrokenPos) && level.getBlockState(p).is(ShanheBlocks.REFRACTORY_BRICK.get())) {
                innerRef++;
                keys.add(p.immutable());
            }
        }
        int innerHeavy = 0;
        for (int[] c : CORNERS) {
            BlockPos p = baseCenter.offset(c[0], 0, c[1]);
            BlockState st = p.equals(ignoredBrokenPos) ? Blocks.AIR.defaultBlockState() : level.getBlockState(p);
            if (st.is(BlockTags.STONE_BRICKS) || st.is(Blocks.DEEPSLATE_BRICKS)
                    || st.is(Blocks.POLISHED_BLACKSTONE_BRICKS) || st.is(Blocks.NETHER_BRICKS)) {
                innerHeavy++;
                keys.add(p.immutable());
            }
        }
        boolean hasAnvil = false;
        boolean hasQuench = false;
        int flues = 0;
        int wires = 0;
        for (Direction d : Direction.Plane.HORIZONTAL) {
            BlockPos adj = furnacePos.relative(d);
            BlockState st = adj.equals(ignoredBrokenPos) ? Blocks.AIR.defaultBlockState() : level.getBlockState(adj);
            if (st.is(ShanheBlocks.FORGING_ANVIL.get())) { hasAnvil = true; keys.add(adj.immutable()); }
            if (st.is(ShanheBlocks.SPRING_QUENCH_TROUGH.get()) || st.is(Blocks.POWDER_SNOW_CAULDRON) || st.is(Blocks.WATER_CAULDRON)) {
                hasQuench = true;
            }
            if (st.is(ShanheBlocks.SPIRIT_FLUE.get())) { flues++; keys.add(adj.immutable()); }
        }
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                if (Math.abs(dx) == 2 || Math.abs(dz) == 2) {
                    BlockPos wireCheck = furnacePos.offset(dx, 0, dz);
                    if (!wireCheck.equals(ignoredBrokenPos) && level.getBlockState(wireCheck).is(ShanheBlocks.SPIRIT_COPPER_WIRE.get())) {
                        wires++;
                        keys.add(wireCheck.immutable());
                    }
                    BlockPos aboveFlue = furnacePos.offset(dx / 2, 1, dz / 2);
                    if (!aboveFlue.equals(ignoredBrokenPos) && level.getBlockState(aboveFlue).is(ShanheBlocks.SPIRIT_FLUE.get())) {
                        if (keys.add(aboveFlue.immutable())) flues++;
                    }
                }
            }
        }
        BlockPos aboveCenter = furnacePos.above();
        if (!aboveCenter.equals(ignoredBrokenPos) && level.getBlockState(aboveCenter).is(ShanheBlocks.SPIRIT_FLUE.get())) {
            flues++;
            keys.add(aboveCenter.immutable());
        }

        // Per docs/17-multiblocks-sanctuary.md §3.2: 4 spirit_gold_base at cardinal midpoints (+-2, 0) & (0, +-2)
        int goldBases = 0;
        for (int[] c : OUTER_CARDINALS) {
            BlockPos p = baseCenter.offset(c[0], 0, c[1]);
            if (!p.equals(ignoredBrokenPos) && level.getBlockState(p).is(ShanheBlocks.SPIRIT_GOLD_BASE.get())) {
                goldBases++;
                keys.add(p.immutable());
            }
        }
        int outerBricks = 0;
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                boolean isOuter = (Math.abs(dx) == 2 || Math.abs(dz) == 2);
                boolean isCardinalMid = (dx == 0 && Math.abs(dz) == 2) || (dz == 0 && Math.abs(dx) == 2);
                if (isOuter && !isCardinalMid) {
                    BlockPos p = baseCenter.offset(dx, 0, dz);
                    BlockState st = p.equals(ignoredBrokenPos) ? Blocks.AIR.defaultBlockState() : level.getBlockState(p);
                    if (st.is(BlockTags.STONE_BRICKS) || st.is(Blocks.DEEPSLATE_BRICKS)
                            || st.is(Blocks.POLISHED_BLACKSTONE_BRICKS) || st.is(Blocks.NETHER_BRICKS)) {
                        outerBricks++;
                        keys.add(p.immutable());
                    }
                }
            }
        }
        int upperRef = 0;
        for (int[] c : CORNERS) {
            BlockPos up = furnacePos.offset(c[0], 1, c[1]);
            if (!up.equals(ignoredBrokenPos) && level.getBlockState(up).is(ShanheBlocks.REFRACTORY_BRICK.get())) {
                upperRef++;
                keys.add(up.immutable());
            }
        }

        boolean ownedByOther = false;
        for (BlockPos k : keys) {
            if (data.isKeyBlockOwnedByOther(k, furnacePos)) {
                ownedByOther = true;
                break;
            }
        }

        XuanhuoForgeRule.ValidationResult res = XuanhuoForgeRule.evaluate(
                hasBottomHeat, innerRef, innerHeavy, hasAnvil, flues,
                goldBases, outerBricks, innerRef + upperRef, wires, hasQuench, ownedByOther
        );
        if (res.resultingTier() >= 2) {
            data.bindSancaiStove(furnacePos, keys);
        } else {
            data.unbindSancaiStove(furnacePos);
        }
        data.markModified();
        furnace.rule().setFurnaceTier(res.resultingTier());
        furnace.syncBlockState();
        furnace.setChanged();
        return res;
    }

    public static void revalidateAfterChange(ServerLevel level, BlockPos brokenPos, ForgingFurnaceBlockEntity furnace) {
        EarthQiSavedData data = EarthQiSavedData.get(level);
        BlockPos furnacePos = furnace.getBlockPos();
        BlockPos owner = data.ownerOfKeyBlock(brokenPos);
        boolean isOwned = furnacePos.equals(owner);
        boolean isBottomHeat = brokenPos.equals(furnacePos.below());
        if (!isOwned && !isBottomHeat) {
            return;
        }
        validateAndApply(level, furnacePos, furnace, brokenPos);
    }
}
