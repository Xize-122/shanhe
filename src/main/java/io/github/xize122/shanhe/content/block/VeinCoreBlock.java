package io.github.xize122.shanhe.content.block;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

public final class VeinCoreBlock extends Block {
    public VeinCoreBlock() {
        super(BlockBehaviour.Properties.of()
                .mapColor(MapColor.DEEPSLATE)
                .requiresCorrectToolForDrops()
                .strength(5.0f, 10.0f)
                .sound(SoundType.DEEPSLATE));
    }
}
