package io.github.xize122.shanhe.content.item;

import io.github.xize122.shanhe.content.worlddata.UniqueArtifactSavedData;
import io.github.xize122.shanhe.platform.registry.ShanheItems;
import io.github.xize122.shanhe.rules.sword.UniqueArtifactLedger;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.state.BlockState;

public final class HotIronSwordBlankItem extends Item {
    public HotIronSwordBlankItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockState state = level.getBlockState(pos);
        if (!state.is(Blocks.WATER_CAULDRON) || state.getValue(LayeredCauldronBlock.LEVEL) <= 0) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        if (level instanceof ServerLevel sl && context.getPlayer() instanceof ServerPlayer player) {
            LayeredCauldronBlock.lowerFillLevel(state, level, pos);
            level.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.PLAYERS, 0.8f, 1.1f);

            UniqueArtifactLedger.ArtifactEntry entry = UniqueArtifactSavedData.get(sl)
                    .registerNew(player.getUUID().toString());

            ItemStack sword = new ItemStack(ShanheItems.PLAIN_IRON_SWORD.get());
            if (entry != null) {
                PlainIronSwordItem.initUniqueTag(sword, entry.uid(), entry.generation());
            }
            context.getItemInHand().shrink(1);
            if (!player.getInventory().add(sword)) {
                player.drop(sword, false);
            }
            player.displayClientMessage(Component.translatable("message.shanhe.sword.quenched"), true);
        }
        return InteractionResult.CONSUME;
    }
}
