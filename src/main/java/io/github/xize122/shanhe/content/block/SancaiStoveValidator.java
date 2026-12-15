package io.github.xize122.shanhe.content.block;

import io.github.xize122.shanhe.content.blockentity.AlchemyFurnaceBlockEntity;
import io.github.xize122.shanhe.content.worlddata.EarthQiSavedData;
import io.github.xize122.shanhe.platform.registry.ShanheBlocks;
import io.github.xize122.shanhe.rules.formation.BaguaAltarRule;
import io.github.xize122.shanhe.rules.formation.SancaiStoveRule;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;

import java.util.EnumSet;
import java.util.HashSet;
import java.util.Set;

/**
 * World-level validator and binder for the 3x3x2 Sancai Alchemy Furnace (三才炼丹炉).
 * Supports both MANUAL and AUTO horizontal 4-way layouts, prevents block sharing across stoves,
 * and smoothly upgrades/downgrades AlchemyFurnaceBlockEntity without losing experienceCount or valid batches.
 */
public final class SancaiStoveValidator {
    private static final int[][] CORNERS = { {-1, -1}, {1, -1}, {-1, 1}, {1, 1} };
    private static final Direction[] CARDINALS = { Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST };

    private SancaiStoveValidator() {}

    public static SancaiStoveRule.ValidationResult validateAndApply(
            ServerLevel level,
            BlockPos furnacePos,
            AlchemyFurnaceBlockEntity furnace
    ) {
        return validateAndApply(level, furnacePos, furnace, null);
    }

    public static SancaiStoveRule.ValidationResult validateAndApply(
            ServerLevel level,
            BlockPos furnacePos,
            AlchemyFurnaceBlockEntity furnace,
            @javax.annotation.Nullable BlockPos ignoredBrokenPos
    ) {
        EarthQiSavedData data = EarthQiSavedData.get(level);
        BlockPos baseCenter = furnacePos.below();

        boolean[] corners = new boolean[4];
        Set<BlockPos> candidateKeys = new HashSet<>();
        for (int i = 0; i < 4; i++) {
            BlockPos p = baseCenter.offset(CORNERS[i][0], 0, CORNERS[i][1]);
            corners[i] = !p.equals(ignoredBrokenPos) && level.getBlockState(p).is(ShanheBlocks.REFRACTORY_BRICK.get());
            candidateKeys.add(p.immutable());
        }

        boolean centerCampfire = !baseCenter.equals(ignoredBrokenPos) && isCampfire(level.getBlockState(baseCenter));
        boolean[] cardinalsValid = new boolean[4];
        int bootCount = 0;
        int bootWithOuterCampfireCount = 0;
        for (int i = 0; i < 4; i++) {
            Direction dir = CARDINALS[i];
            BlockPos p = baseCenter.relative(dir);
            BlockState st = p.equals(ignoredBrokenPos) ? Blocks.AIR.defaultBlockState() : level.getBlockState(p);
            if (isCopperHeatBoot(st)) {
                bootCount++;
                cardinalsValid[i] = true;
                candidateKeys.add(p.immutable());
                BlockPos outerCamp = p.relative(dir);
                if (!outerCamp.equals(ignoredBrokenPos) && isCampfire(level.getBlockState(outerCamp))) {
                    bootWithOuterCampfireCount++;
                }
            } else if (isCardinalSupport(st)) {
                cardinalsValid[i] = true;
                candidateKeys.add(p.immutable());
            } else {
                cardinalsValid[i] = false;
            }
        }

        // Strict integrity: autoHeatBoot requires exactly 1 boot with outer campfire, and manual forbids loose boots
        boolean autoHeatBootValid = (bootCount == 1 && bootWithOuterCampfireCount == 1);
        if (bootCount > 1) {
            cardinalsValid = new boolean[] { false, false, false, false };
        }

        BlockPos flueN = furnacePos.north();
        BlockPos flueS = furnacePos.south();
        BlockPos flueE = furnacePos.east();
        BlockPos flueW = furnacePos.west();
        boolean nsFlues = !flueN.equals(ignoredBrokenPos) && !flueS.equals(ignoredBrokenPos)
                && isFlue(level.getBlockState(flueN)) && isFlue(level.getBlockState(flueS));
        boolean ewFlues = !flueE.equals(ignoredBrokenPos) && !flueW.equals(ignoredBrokenPos)
                && isFlue(level.getBlockState(flueE)) && isFlue(level.getBlockState(flueW));

        BlockPos flueNW = furnacePos.offset(-1, 0, -1);
        BlockPos flueSE = furnacePos.offset(1, 0, 1);
        BlockPos flueNE = furnacePos.offset(1, 0, -1);
        BlockPos flueSW = furnacePos.offset(-1, 0, 1);
        boolean nwSeFlues = !flueNW.equals(ignoredBrokenPos) && !flueSE.equals(ignoredBrokenPos)
                && isFlue(level.getBlockState(flueNW)) && isFlue(level.getBlockState(flueSE));
        boolean neSwFlues = !flueNE.equals(ignoredBrokenPos) && !flueSW.equals(ignoredBrokenPos)
                && isFlue(level.getBlockState(flueNE)) && isFlue(level.getBlockState(flueSW));

        if (autoHeatBootValid) {
            if (nwSeFlues) {
                candidateKeys.add(flueNW.immutable());
                candidateKeys.add(flueSE.immutable());
            } else if (neSwFlues) {
                candidateKeys.add(flueNE.immutable());
                candidateKeys.add(flueSW.immutable());
            }
        } else {
            if (nsFlues) {
                candidateKeys.add(flueN.immutable());
                candidateKeys.add(flueS.immutable());
            } else if (ewFlues) {
                candidateKeys.add(flueE.immutable());
                candidateKeys.add(flueW.immutable());
            }
        }

        boolean ownedByOther = false;
        for (BlockPos keyPos : candidateKeys) {
            if (data.isKeyBlockOwnedByOther(keyPos, furnacePos)) {
                ownedByOther = true;
                break;
            }
        }

        SancaiStoveRule.ValidationResult result = SancaiStoveRule.evaluateFull(
                centerCampfire,
                autoHeatBootValid,
                corners,
                cardinalsValid,
                nsFlues,
                ewFlues,
                nwSeFlues,
                neSwFlues,
                ownedByOther
        );

        if (result.valid()) {
            // Also check outer 5x5x3 Bagua Alchemy Altar upgrade
            Set<BlockPos> baguaKeys = new HashSet<>(candidateKeys);
            int goldBases = 0;
            for (int[] c : new int[][]{{-2, -2}, {2, -2}, {-2, 2}, {2, 2}}) {
                BlockPos gp = baseCenter.offset(c[0], 0, c[1]);
                if (!gp.equals(ignoredBrokenPos) && level.getBlockState(gp).is(ShanheBlocks.SPIRIT_GOLD_BASE.get())) {
                    goldBases++;
                    baguaKeys.add(gp.immutable());
                }
            }
            int outerBricks = 0;
            for (int[] c : new int[][]{{-2, -1}, {-2, 1}, {2, -1}, {2, 1}, {-1, -2}, {1, -2}, {-1, 2}, {1, 2}}) {
                BlockPos ep = baseCenter.offset(c[0], 0, c[1]);
                BlockState st = ep.equals(ignoredBrokenPos) ? Blocks.AIR.defaultBlockState() : level.getBlockState(ep);
                if (st.is(BlockTags.STONE_BRICKS) || st.is(Blocks.DEEPSLATE_BRICKS) || st.is(Blocks.POLISHED_BLACKSTONE_BRICKS)) {
                    outerBricks++;
                    baguaKeys.add(ep.immutable());
                }
            }
            int wires = 0;
            for (int[] c : new int[][]{{-2, -1}, {-2, 1}, {2, -1}, {2, 1}, {-1, -2}, {1, -2}, {-1, 2}, {1, 2}}) {
                BlockPos wp = furnacePos.offset(c[0], 0, c[1]);
                if (!wp.equals(ignoredBrokenPos) && level.getBlockState(wp).is(ShanheBlocks.SPIRIT_COPPER_WIRE.get())) {
                    wires++;
                    baguaKeys.add(wp.immutable());
                }
            }
            int upperBricks = 0;
            for (int[] c : CORNERS) {
                BlockPos ub = furnacePos.offset(c[0], 1, c[1]);
                if (!ub.equals(ignoredBrokenPos) && level.getBlockState(ub).is(ShanheBlocks.REFRACTORY_BRICK.get())) {
                    upperBricks++;
                    baguaKeys.add(ub.immutable());
                }
            }
            int upperFlues = 0;
            for (Direction d : CARDINALS) {
                BlockPos uf = furnacePos.above().relative(d);
                if (!uf.equals(ignoredBrokenPos) && isFlue(level.getBlockState(uf))) {
                    upperFlues++;
                    baguaKeys.add(uf.immutable());
                }
            }

            boolean outerOwnedByOther = false;
            for (BlockPos k : baguaKeys) {
                if (data.isKeyBlockOwnedByOther(k, furnacePos)) {
                    outerOwnedByOther = true;
                    break;
                }
            }

            Set<BaguaAltarRule.WingType> wings = EnumSet.noneOf(BaguaAltarRule.WingType.class);
            int[][] wingOffsets = {
                    {-2, 1, -2}, {2, 1, -2}, {-2, 1, 2}, {2, 1, 2},
                    {-2, 0, 0}, {2, 0, 0}, {0, 0, -2}, {0, 0, 2}
            };
            for (int[] wc : wingOffsets) {
                BlockPos wPos = furnacePos.offset(wc[0], wc[1], wc[2]);
                if (wPos.equals(ignoredBrokenPos)) continue;
                BlockState wst = level.getBlockState(wPos);
                if (wst.is(ShanheBlocks.COPPER_HEAT_BOOT.get()) || wst.is(ShanheBlocks.SPIRIT_FLUE.get())) {
                    wings.add(BaguaAltarRule.WingType.REHEAT_WING);
                    baguaKeys.add(wPos.immutable());
                } else if (wst.is(ShanheBlocks.SPRING_QUENCH_TROUGH.get())) {
                    wings.add(BaguaAltarRule.WingType.FROST_DEW_WING);
                    baguaKeys.add(wPos.immutable());
                } else if (wst.is(ShanheBlocks.FLOW_VALVE.get())) {
                    wings.add(BaguaAltarRule.WingType.REDSTONE_VALVE_WING);
                    baguaKeys.add(wPos.immutable());
                } else if (wst.is(ShanheBlocks.STARLIGHT_LENS.get())) {
                    wings.add(BaguaAltarRule.WingType.STARLIGHT_CROWN);
                    baguaKeys.add(wPos.immutable());
                }
            }

            BaguaAltarRule.ValidationResult bagua = BaguaAltarRule.evaluate(
                    result, goldBases, outerBricks, wires, upperBricks, upperFlues, outerOwnedByOther, wings
            );
            if (bagua.validTier3()) {
                data.bindSancaiStove(furnacePos, baguaKeys);
                data.markModified();
                furnace.rule().setFurnaceTier(3);
                furnace.rule().setExtraOverheatGrace(bagua.overheatGraceBonus());
                furnace.syncBlockState();
                furnace.setChanged();
                return new SancaiStoveRule.ValidationResult(true, SancaiStoveRule.FailureReason.NONE, result.layoutMode(), result.fluePattern(), 3);
            }
            data.bindSancaiStove(furnacePos, candidateKeys);
            data.markModified();
            furnace.rule().setFurnaceTier(result.resultingTier());
        } else {
            data.unbindSancaiStove(furnacePos);
            data.markModified();
            if (furnace.rule().furnaceTier() > 1) {
                furnace.rule().setFurnaceTier(1);
            }
        }
        furnace.syncBlockState();
        furnace.setChanged();
        return result;
    }

    public static void revalidateAfterStructureChange(ServerLevel level, BlockPos brokenPos, AlchemyFurnaceBlockEntity furnace) {
        EarthQiSavedData data = EarthQiSavedData.get(level);
        BlockPos furnacePos = furnace.getBlockPos();
        BlockPos owner = data.ownerOfKeyBlock(brokenPos);
        boolean isOwnedKey = furnacePos.equals(owner);
        boolean isRelevantCampfire = isCampfire(level.getBlockState(brokenPos));
        if (!isOwnedKey && !isRelevantCampfire) {
            return;
        }
        validateAndApply(level, furnacePos, furnace, brokenPos);
    }

    private static boolean isCampfire(BlockState state) {
        return state.getBlock() instanceof CampfireBlock;
    }

    private static boolean isCopperHeatBoot(BlockState state) {
        return state.is(ShanheBlocks.COPPER_HEAT_BOOT.get());
    }

    private static boolean isFlue(BlockState state) {
        return state.is(ShanheBlocks.SPIRIT_FLUE.get());
    }

    private static boolean isCardinalSupport(BlockState state) {
        return state.is(Blocks.COPPER_BLOCK)
                || state.is(Blocks.CUT_COPPER)
                || state.is(ShanheBlocks.STONE_PEDESTAL_BASE.get());
    }
}
