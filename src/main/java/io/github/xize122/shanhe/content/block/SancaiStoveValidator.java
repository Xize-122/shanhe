package io.github.xize122.shanhe.content.block;

import io.github.xize122.shanhe.content.blockentity.AlchemyFurnaceBlockEntity;
import io.github.xize122.shanhe.content.worlddata.EarthQiSavedData;
import io.github.xize122.shanhe.platform.registry.ShanheBlocks;
import io.github.xize122.shanhe.rules.formation.SancaiStoveRule;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;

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
        EarthQiSavedData data = EarthQiSavedData.get(level);
        BlockPos baseCenter = furnacePos.below();

        boolean[] corners = new boolean[4];
        Set<BlockPos> candidateKeys = new HashSet<>();
        for (int i = 0; i < 4; i++) {
            BlockPos p = baseCenter.offset(CORNERS[i][0], 0, CORNERS[i][1]);
            corners[i] = level.getBlockState(p).is(ShanheBlocks.REFRACTORY_BRICK.get());
            candidateKeys.add(p.immutable());
        }

        boolean centerCampfire = isCampfire(level.getBlockState(baseCenter));
        boolean[] cardinalsValid = new boolean[4];
        int bootCount = 0;
        int bootWithOuterCampfireCount = 0;
        for (int i = 0; i < 4; i++) {
            Direction dir = CARDINALS[i];
            BlockPos p = baseCenter.relative(dir);
            BlockState st = level.getBlockState(p);
            if (isCopperHeatBoot(st)) {
                bootCount++;
                cardinalsValid[i] = true;
                candidateKeys.add(p.immutable());
                if (isCampfire(level.getBlockState(p.relative(dir)))) {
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
        boolean nsFlues = isFlue(level.getBlockState(flueN)) && isFlue(level.getBlockState(flueS));
        boolean ewFlues = isFlue(level.getBlockState(flueE)) && isFlue(level.getBlockState(flueW));

        BlockPos flueNW = furnacePos.offset(-1, 0, -1);
        BlockPos flueSE = furnacePos.offset(1, 0, 1);
        BlockPos flueNE = furnacePos.offset(1, 0, -1);
        BlockPos flueSW = furnacePos.offset(-1, 0, 1);
        boolean nwSeFlues = isFlue(level.getBlockState(flueNW)) && isFlue(level.getBlockState(flueSE));
        boolean neSwFlues = isFlue(level.getBlockState(flueNE)) && isFlue(level.getBlockState(flueSW));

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
            data.bindSancaiStove(furnacePos, candidateKeys);
            furnace.rule().setFurnaceTier(result.resultingTier());
        } else {
            data.unbindSancaiStove(furnacePos);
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
        data.unbindSancaiStove(furnacePos);
        if (furnace.rule().furnaceTier() > 1) {
            furnace.rule().setFurnaceTier(1);
            furnace.syncBlockState();
            furnace.setChanged();
        }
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
