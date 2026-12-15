package io.github.xize122.shanhe.content.block;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

public final class BuddingSpiritRockBlock extends Block {
    public BuddingSpiritRockBlock() {
        super(BlockBehaviour.Properties.of()
                .mapColor(MapColor.COLOR_PURPLE)
                .requiresCorrectToolForDrops()
                .strength(3.5f, 4.0f)
                .sound(SoundType.AMETHYST)
                .pushReaction(PushReaction.DESTROY));
    }
}
