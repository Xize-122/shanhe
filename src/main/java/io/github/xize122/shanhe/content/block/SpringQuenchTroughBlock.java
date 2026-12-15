package io.github.xize122.shanhe.content.block;

import io.github.xize122.shanhe.content.item.HotIronSwordBlankItem;
import io.github.xize122.shanhe.content.worlddata.UniqueArtifactSavedData;
import io.github.xize122.shanhe.platform.registry.ShanheItems;
import io.github.xize122.shanhe.content.item.PlainIronSwordItem;
import io.github.xize122.shanhe.rules.sword.UniqueArtifactLedger;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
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

public final class SpringQuenchTroughBlock extends Block {
    private static final VoxelShape SHAPE = Block.box(1.0, 0.0, 1.0, 15.0, 12.0, 15.0);

    public SpringQuenchTroughBlock() {
        super(BlockBehaviour.Properties.of()
                .mapColor(MapColor.STONE)
                .requiresCorrectToolForDrops()
                .strength(2.5f, 4.0f)
                .sound(SoundType.STONE)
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
        if (level instanceof ServerLevel sl && player instanceof ServerPlayer sp && held.getItem() instanceof HotIronSwordBlankItem) {
            int springSlot = sp.getInventory().findSlotMatchingItem(new ItemStack(ShanheItems.SPIRIT_SPRING_WATER_BOTTLE.get()));
            if (springSlot < 0 && !sp.getAbilities().instabuild) {
                sp.displayClientMessage(Component.translatable("message.shanhe.quench_trough.need_spring_water"), true);
                return InteractionResult.CONSUME;
            }
            if (!sp.getAbilities().instabuild) {
                sp.getInventory().getItem(springSlot).shrink(1);
                ItemStack emptyBottle = new ItemStack(net.minecraft.world.item.Items.GLASS_BOTTLE, 1);
                if (!sp.getInventory().add(emptyBottle)) sp.drop(emptyBottle, false);
                held.shrink(1);
            }
            ItemStack sword = new ItemStack(ShanheItems.PLAIN_IRON_SWORD.get(), 1);
            UniqueArtifactLedger.ArtifactEntry entry = UniqueArtifactSavedData.get(sl).registerNew(sp.getUUID().toString());
            if (entry != null) {
                PlainIronSwordItem.initUniqueTag(sword, entry.uid(), entry.generation());
            }
            if (!sp.getInventory().add(sword)) sp.drop(sword, false);
            sp.displayClientMessage(Component.translatable("message.shanhe.quench_trough.quenched"), true);
            return InteractionResult.CONSUME;
        }
        return InteractionResult.CONSUME;
    }
}
