package io.github.xize122.shanhe.content.block;

import io.github.xize122.shanhe.content.worlddata.WorldSourceSavedData;
import io.github.xize122.shanhe.platform.registry.ShanheBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

public final class BuddingSpiritRockBlock extends Block {
    public static final int NATURAL_BUD_QUOTA = 10;

    public BuddingSpiritRockBlock() {
        super(BlockBehaviour.Properties.of()
                .mapColor(MapColor.COLOR_PURPLE)
                .requiresCorrectToolForDrops()
                .strength(3.5f, 4.0f)
                .sound(SoundType.AMETHYST)
                .randomTicks()
                .pushReaction(PushReaction.DESTROY));
    }

    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!level.isAreaLoaded(pos, 1)) return;
        Direction dir = Direction.getRandom(random);
        BlockPos target = pos.relative(dir);
        if (!level.getBlockState(target).isAir()) return;

        WorldSourceSavedData data = WorldSourceSavedData.get(level);
        String sourceId = "budding:" + pos.asLong();
        if (data.ledger().get(sourceId) == null) {
            data.ledger().registerSource(sourceId, level.dimension().location().toString(), NATURAL_BUD_QUOTA);
        }
        if (data.ledger().draw(sourceId, 1) > 0) {
            level.setBlock(target, ShanheBlocks.SPIRIT_CLUSTER.get().defaultBlockState(), 3);
            data.markModified();
        }
    }
}
