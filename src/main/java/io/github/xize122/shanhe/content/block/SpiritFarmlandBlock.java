package io.github.xize122.shanhe.content.block;

import io.github.xize122.shanhe.content.blockentity.SeedlingBasinBlockEntity;
import io.github.xize122.shanhe.content.worlddata.EarthQiSavedData;
import io.github.xize122.shanhe.rules.herb.HerbType;
import io.github.xize122.shanhe.rules.qi.EarthQiColumnRule;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.IPlantable;

/**
 * Spirit Farmland (灵田) — STRICTLY ZERO BlockEntity per 1.20.1 performance constraint.
 */
public final class SpiritFarmlandBlock extends FarmBlock {
    public static final IntegerProperty QI_INFUSED = IntegerProperty.create("qi_infused", 0, 3);

    public SpiritFarmlandBlock() {
        super(BlockBehaviour.Properties.of()
                .mapColor(MapColor.DIRT)
                .randomTicks()
                .strength(0.6f)
                .sound(SoundType.GRAVEL));
        registerDefaultState(stateDefinition.any()
                .setValue(MOISTURE, 0)
                .setValue(QI_INFUSED, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(QI_INFUSED);
    }

    @Override
    public boolean canSustainPlant(BlockState state, BlockGetter world, BlockPos pos, net.minecraft.core.Direction facing, IPlantable plantable) {
        return true;
    }

    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        super.randomTick(state, level, pos, random);
        BlockState current = level.getBlockState(pos);
        if (current.getBlock() instanceof SpiritFarmlandBlock && current.getValue(MOISTURE) > 0 && current.getValue(QI_INFUSED) < 3) {
            EarthQiSavedData data = EarthQiSavedData.get(level);
            EarthQiColumnRule column = data.getOrCreateColumn(new ChunkPos(pos));
            column.beginRound(data.currentRound());
            if (column.drawNormal(1) > 0) {
                level.setBlock(pos, current.setValue(QI_INFUSED, current.getValue(QI_INFUSED) + 1), 2);
                data.markModified();
            }
        }
    }

    @Override
    public void fallOn(Level level, BlockState state, BlockPos pos, Entity entity, float fallDistance) {
        if (!level.isClientSide && level.random.nextFloat() < fallDistance - 0.5F
                && entity instanceof net.minecraft.world.entity.LivingEntity
                && level.getGameRules().getBoolean(net.minecraft.world.level.GameRules.RULE_MOBGRIEFING)) {
            level.setBlockAndUpdate(pos, Blocks.DIRT.defaultBlockState());
        }
    }
}
