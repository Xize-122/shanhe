package io.github.xize122.shanhe.content.item;

import io.github.xize122.shanhe.content.capability.CultivationProvider;
import io.github.xize122.shanhe.platform.network.ShanheNetwork;
import io.github.xize122.shanhe.platform.network.SyncCultivationPacket;
import io.github.xize122.shanhe.rules.sword.SwordPathRule;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

/**
 * Blank Jade Slip (空白玉简): records a demonstrated sword patrol route at Foundation+ realm,
 * validating clear path ahead and preserving any existing saved route if blocked.
 */
public final class BlankJadeSlipItem extends Item {
    public static final String TAG_ROUTE = "recorded_route";

    public BlankJadeSlipItem(Properties properties) {
        super(properties);
    }

    public static List<SwordPathRule.Waypoint> readRoute(ItemStack stack) {
        List<SwordPathRule.Waypoint> out = new ArrayList<>();
        if (!stack.hasTag() || !stack.getTag().contains(TAG_ROUTE, Tag.TAG_LIST)) {
            return out;
        }
        ListTag list = stack.getTag().getList(TAG_ROUTE, Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag c = list.getCompound(i);
            out.add(new SwordPathRule.Waypoint(c.getInt("dx"), c.getInt("dy"), c.getInt("dz")));
        }
        return out;
    }

    public static void writeRoute(ItemStack stack, List<SwordPathRule.Waypoint> route) {
        ListTag list = new ListTag();
        for (SwordPathRule.Waypoint wp : route) {
            CompoundTag c = new CompoundTag();
            c.putInt("dx", wp.dx());
            c.putInt("dy", wp.dy());
            c.putInt("dz", wp.dz());
            list.add(c);
        }
        stack.getOrCreateTag().put(TAG_ROUTE, list);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide || !(player instanceof ServerPlayer sp) || !(level instanceof ServerLevel sl)) {
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }
        sp.getCapability(CultivationProvider.CAPABILITY).ifPresent(cap -> {
            Direction facing = sp.getDirection();
            Direction turn = facing.getClockWise();
            List<SwordPathRule.Waypoint> candidate = List.of(
                    new SwordPathRule.Waypoint(facing.getStepX(), 0, facing.getStepZ()),
                    new SwordPathRule.Waypoint(facing.getStepX() * 2, 0, facing.getStepZ() * 2),
                    new SwordPathRule.Waypoint(facing.getStepX() * 2 + turn.getStepX(), 0, facing.getStepZ() * 2 + turn.getStepZ())
            );
            BlockPos origin = sp.blockPosition();
            boolean clear = true;
            for (SwordPathRule.Waypoint wp : candidate) {
                BlockState st = sl.getBlockState(origin.offset(wp.dx(), wp.dy(), wp.dz()));
                if (!st.getCollisionShape(sl, origin.offset(wp.dx(), wp.dy(), wp.dz())).isEmpty()) {
                    clear = false;
                    break;
                }
            }
            List<SwordPathRule.Waypoint> existing = readRoute(stack);
            SwordPathRule.RecordOutcome outcome = SwordPathRule.tryRecord(
                    cap.ledger().realm(),
                    cap.ledger().personalQi(),
                    candidate,
                    clear,
                    existing
            );
            if (outcome.qiSpent() > 0) {
                cap.ledger().setPersonalQi(cap.ledger().personalQi() - outcome.qiSpent());
                ShanheNetwork.sendToPlayer(sp, new SyncCultivationPacket(cap.ledger().toSnapshot()));
            }
            if (outcome.succeeded()) {
                writeRoute(stack, outcome.activeRoute());
                sp.displayClientMessage(Component.translatable("message.shanhe.jade_slip.recorded", outcome.qiSpent()), true);
            } else if (outcome.qiSpent() == 0) {
                sp.displayClientMessage(Component.translatable("message.shanhe.jade_slip.need_foundation"), true);
            } else {
                sp.displayClientMessage(Component.translatable("message.shanhe.jade_slip.blocked", outcome.qiSpent()), true);
            }
        });
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        List<SwordPathRule.Waypoint> route = readRoute(stack);
        if (route.isEmpty()) {
            tooltip.add(Component.translatable("tooltip.shanhe.jade_slip.empty"));
        } else {
            tooltip.add(Component.translatable("tooltip.shanhe.jade_slip.recorded", route.size()));
        }
    }
}
