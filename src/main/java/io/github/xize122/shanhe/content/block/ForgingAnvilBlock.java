package io.github.xize122.shanhe.content.block;

import io.github.xize122.shanhe.content.item.PlainIronSwordItem;
import io.github.xize122.shanhe.platform.registry.ShanheItems;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Forging Anvil (锻灵台): repairs blunt damaged artifact embryos with Spirit Copper Ingots
 * or reinforces cooled blades while preserving enchantments and anvil RepairCost.
 */
public final class ForgingAnvilBlock extends Block {
    private static final VoxelShape SHAPE = Block.box(2.0, 0.0, 2.0, 14.0, 14.0, 14.0);

    public ForgingAnvilBlock() {
        super(BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(4.0f, 10.0f)
                .sound(SoundType.ANVIL)
                .noOcclusion());
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        ItemStack held = player.getItemInHand(hand);
        if (level.isClientSide) return InteractionResult.SUCCESS;
        if (!(player instanceof ServerPlayer sp)) return InteractionResult.PASS;
        if (held.getItem() instanceof PlainIronSwordItem && PlainIronSwordItem.isDamagedEmbryo(held)) {
            int copperSlot = sp.getInventory().findSlotMatchingItem(new ItemStack(ShanheItems.SPIRIT_COPPER_INGOT.get()));
            if (copperSlot < 0) {
                sp.displayClientMessage(Component.translatable("message.shanhe.forging_anvil.need_copper"), true);
                return InteractionResult.CONSUME;
            }
            if (!sp.getAbilities().instabuild) {
                sp.getInventory().getItem(copperSlot).shrink(1);
            }
            held.getOrCreateTag().putInt(PlainIronSwordItem.TAG_DAMAGED, 0);
            held.setDamageValue(0);
            int hist = held.getOrCreateTag().getInt(PlainIronSwordItem.TAG_HISTORY);
            held.getOrCreateTag().putInt(PlainIronSwordItem.TAG_HISTORY, hist + 1);
            sp.displayClientMessage(Component.translatable("message.shanhe.forging_anvil.repaired"), true);
            return InteractionResult.CONSUME;
        }
        sp.displayClientMessage(Component.translatable("message.shanhe.forging_anvil.hint"), true);
        return InteractionResult.CONSUME;
    }
}
