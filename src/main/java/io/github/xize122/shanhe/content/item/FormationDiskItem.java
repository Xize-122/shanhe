package io.github.xize122.shanhe.content.item;

import io.github.xize122.shanhe.content.block.SancaiStoveValidator;
import io.github.xize122.shanhe.content.block.XuanhuoForgeValidator;
import io.github.xize122.shanhe.content.blockentity.AlchemyFurnaceBlockEntity;
import io.github.xize122.shanhe.content.blockentity.ForgingFurnaceBlockEntity;
import io.github.xize122.shanhe.content.blockentity.GatheringEyeBlockEntity;
import io.github.xize122.shanhe.content.blockentity.SmallFlagBlockEntity;
import io.github.xize122.shanhe.rules.formation.FormationNetworkRule;
import io.github.xize122.shanhe.rules.formation.SancaiStoveRule;
import io.github.xize122.shanhe.rules.formation.XuanhuoForgeRule;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.util.Locale;
import java.util.UUID;

public final class FormationDiskItem extends Item {
    public FormationDiskItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        if (!(context.getPlayer() instanceof ServerPlayer player)) {
            return InteractionResult.PASS;
        }
        BlockPos pos = context.getClickedPos();
        ItemStack disk = context.getItemInHand();
        BlockEntity be = level.getBlockEntity(pos);

        if (be instanceof AlchemyFurnaceBlockEntity furnace && level instanceof ServerLevel sl) {
            if (player.isShiftKeyDown()) {
                if (!furnace.accessPolicy().canExtractOutput(player.getUUID().toString())) {
                    player.displayClientMessage(Component.translatable("message.shanhe.alchemy_furnace.no_permission"), true);
                    return InteractionResult.CONSUME;
                }
                boolean enabled = furnace.toggleBottomHopperAuthorized();
                player.displayClientMessage(
                        Component.translatable(enabled
                                ? "message.shanhe.alchemy_furnace.bottom_auth_on"
                                : "message.shanhe.alchemy_furnace.bottom_auth_off"),
                        true
                );
                return InteractionResult.CONSUME;
            }
            SancaiStoveRule.ValidationResult res = SancaiStoveValidator.validateAndApply(sl, pos, furnace);
            if (res.valid()) {
                player.displayClientMessage(Component.translatable("message.shanhe.sancai_stove.formed", res.resultingTier()), true);
            } else {
                player.displayClientMessage(
                        Component.translatable("message.shanhe.sancai_stove.failed." + res.reason().name().toLowerCase(Locale.ROOT)),
                        true
                );
            }
            return InteractionResult.CONSUME;
        }

        if (be instanceof ForgingFurnaceBlockEntity forging && level instanceof ServerLevel sl) {
            XuanhuoForgeRule.ValidationResult res = XuanhuoForgeValidator.validateAndApply(sl, pos, forging);
            if (res.sharedBlockConflict()) {
                player.displayClientMessage(Component.translatable("message.shanhe.sancai_stove.failed.shared_block_conflict"), true);
            } else {
                player.displayClientMessage(Component.translatable("message.shanhe.xuanhuo_forge.tier", res.resultingTier(), forging.rule().maxSupportedTemp()), true);
            }
            return InteractionResult.CONSUME;
        }

        if (be instanceof GatheringEyeBlockEntity eye) {
            CompoundTag tag = disk.getOrCreateTag();
            if (tag.contains("selected_flag_pos") && tag.hasUUID("selected_flag_uid")) {
                BlockPos flagPos = BlockPos.of(tag.getLong("selected_flag_pos"));
                UUID flagUid = tag.getUUID("selected_flag_uid");
                int maxDist = (level.getBlockEntity(flagPos) instanceof SmallFlagBlockEntity fbe)
                        ? fbe.tier().maxDistance()
                        : FormationNetworkRule.FlagTier.SMALL.maxDistance();
                if (Math.sqrt(pos.distSqr(flagPos)) <= maxDist + 1e-6) {
                    eye.bindFirstFlag(flagPos, flagUid);
                    eye.evaluateNetwork();
                    tag.remove("selected_flag_pos");
                    tag.remove("selected_flag_uid");
                    player.displayClientMessage(Component.translatable("message.shanhe.formation_disk.linked_eye"), true);
                } else {
                    player.displayClientMessage(Component.translatable("message.shanhe.formation_disk.too_far"), true);
                }
                return InteractionResult.CONSUME;
            }
            eye.evaluateNetwork();
            player.displayClientMessage(Component.translatable("message.shanhe.gathering_eye.status", eye.statusCode()), true);
            return InteractionResult.CONSUME;
        }

        if (be instanceof SmallFlagBlockEntity flag) {
            CompoundTag tag = disk.getOrCreateTag();
            if (!tag.contains("selected_flag_pos") || !tag.hasUUID("selected_flag_uid")) {
                tag.putLong("selected_flag_pos", pos.asLong());
                tag.putUUID("selected_flag_uid", flag.instanceUid());
                player.displayClientMessage(Component.translatable("message.shanhe.formation_disk.selected_flag"), true);
            } else {
                BlockPos srcPos = BlockPos.of(tag.getLong("selected_flag_pos"));
                UUID srcUid = tag.getUUID("selected_flag_uid");
                if (srcPos.equals(pos)) {
                    tag.remove("selected_flag_pos");
                    tag.remove("selected_flag_uid");
                    player.displayClientMessage(Component.translatable("message.shanhe.formation_disk.cleared"), true);
                } else if (level.getBlockEntity(srcPos) instanceof SmallFlagBlockEntity srcFlag
                        && srcUid.equals(srcFlag.instanceUid())
                        && Math.sqrt(srcPos.distSqr(pos)) <= Math.min(srcFlag.tier().maxDistance(), flag.tier().maxDistance()) + 1e-6) {
                    srcFlag.linkTo(pos, flag.instanceUid());
                    tag.remove("selected_flag_pos");
                    tag.remove("selected_flag_uid");
                    player.displayClientMessage(Component.translatable("message.shanhe.formation_disk.linked_flags"), true);
                } else {
                    player.displayClientMessage(Component.translatable("message.shanhe.formation_disk.too_far"), true);
                }
            }
            return InteractionResult.CONSUME;
        }

        return InteractionResult.PASS;
    }
}
