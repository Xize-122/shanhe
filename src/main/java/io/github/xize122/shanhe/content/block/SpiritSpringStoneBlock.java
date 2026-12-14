package io.github.xize122.shanhe.content.block;

import io.github.xize122.shanhe.api.ShanheConstants;
import io.github.xize122.shanhe.content.worlddata.EarthQiSavedData;
import io.github.xize122.shanhe.platform.registry.ShanheItems;
import io.github.xize122.shanhe.rules.qi.EarthQiColumnRule;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Spirit Spring Stone (灵泉石):
 * Placed adjacent to a water source block; draws 4 earth qi from the chunk column
 * to refine a Glass Bottle or Water Bottle into a Spirit Spring Water Bottle.
 */
public final class SpiritSpringStoneBlock extends Block {
    public SpiritSpringStoneBlock() {
        super(BlockBehaviour.Properties.of()
                .mapColor(MapColor.STONE)
                .requiresCorrectToolForDrops()
                .strength(2.5f, 4.0f)
                .sound(SoundType.STONE));
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        ItemStack held = player.getItemInHand(hand);
        boolean isWaterBottle = held.is(Items.POTION) && PotionUtils.getPotion(held) == Potions.WATER;
        boolean isGlassBottle = held.is(Items.GLASS_BOTTLE);
        if (!isWaterBottle && !isGlassBottle) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        if (!(level instanceof ServerLevel sl) || !(player instanceof ServerPlayer sp)) {
            return InteractionResult.PASS;
        }
        if (!hasAdjacentWaterSource(sl, pos)) {
            sp.displayClientMessage(Component.translatable("message.shanhe.spirit_spring_stone.no_water"), true);
            return InteractionResult.CONSUME;
        }

        EarthQiSavedData data = EarthQiSavedData.get(sl);
        EarthQiColumnRule column = data.getOrCreateColumn(new ChunkPos(pos));
        int drawn = column.drawExactFromStorage(ShanheConstants.SPIRIT_SPRING_WATER_QI_COST);
        if (drawn < ShanheConstants.SPIRIT_SPRING_WATER_QI_COST) {
            sp.displayClientMessage(Component.translatable("message.shanhe.spirit_spring_stone.low_qi"), true);
            return InteractionResult.CONSUME;
        }
        data.markModified();

        if (!sp.getAbilities().instabuild) {
            held.shrink(1);
        }
        ItemStack out = new ItemStack(ShanheItems.SPIRIT_SPRING_WATER_BOTTLE.get(), 1);
        if (!sp.getInventory().add(out)) {
            sp.drop(out, false);
        }
        sp.displayClientMessage(Component.translatable("message.shanhe.spirit_spring_stone.filled"), true);
        return InteractionResult.CONSUME;
    }

    public static boolean hasAdjacentWaterSource(Level level, BlockPos pos) {
        for (Direction dir : Direction.values()) {
            FluidState fs = level.getFluidState(pos.relative(dir));
            if (fs.is(FluidTags.WATER) && fs.isSource()) {
                return true;
            }
        }
        return false;
    }
}
