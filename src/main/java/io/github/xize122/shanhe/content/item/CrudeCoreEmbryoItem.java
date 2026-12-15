package io.github.xize122.shanhe.content.item;

import io.github.xize122.shanhe.content.capability.CultivationProvider;
import io.github.xize122.shanhe.platform.network.ShanheNetwork;
import io.github.xize122.shanhe.platform.network.SyncCultivationPacket;
import io.github.xize122.shanhe.rules.qi.GoldenCoreBreakthroughRule;
import io.github.xize122.shanhe.rules.qi.Realm;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

/**
 * Crude Core Embryo (素丹胎):
 * Crafted in Forging Furnace (9 temp, 10 rounds -> 20 qi, 10 heat).
 * Supports nurturing (20 x 2 = 40 personal qi if damaged) and initiating Golden Core challenge when intact.
 */
public final class CrudeCoreEmbryoItem extends Item {
    public static final String TAG_DAMAGED = "damaged";
    public static final String TAG_NURTURE = "nurture_rounds";

    public CrudeCoreEmbryoItem(Properties properties) {
        super(properties);
    }

    public static boolean isDamagedEmbryo(ItemStack stack) {
        return stack.hasTag() && stack.getTag().getBoolean(TAG_DAMAGED);
    }

    public static void setDamaged(ItemStack stack, boolean damaged) {
        if (!damaged) {
            stack.removeTagKey(TAG_DAMAGED);
            stack.removeTagKey(TAG_NURTURE);
        } else {
            stack.getOrCreateTag().putBoolean(TAG_DAMAGED, true);
            stack.getOrCreateTag().putInt(TAG_NURTURE, 0);
        }
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide || !(player instanceof ServerPlayer sp)) {
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }
        sp.getCapability(CultivationProvider.CAPABILITY).ifPresent(cap -> {
            if (isDamagedEmbryo(stack)) {
                int qi = cap.ledger().personalQi();
                if (qi < 2) {
                    sp.displayClientMessage(Component.translatable("message.shanhe.crude_core.low_nurture_qi"), true);
                    return;
                }
                cap.ledger().setPersonalQi(qi - 2);
                int progress = stack.getOrCreateTag().getInt(TAG_NURTURE) + 1;
                if (progress >= 20) {
                    setDamaged(stack, false);
                    sp.displayClientMessage(Component.translatable("message.shanhe.crude_core.nurtured_ready"), true);
                } else {
                    stack.getOrCreateTag().putInt(TAG_NURTURE, progress);
                    sp.displayClientMessage(Component.translatable("message.shanhe.crude_core.nurturing", progress), true);
                }
                ShanheNetwork.sendToPlayer(sp, new SyncCultivationPacket(cap.ledger().toSnapshot()));
                return;
            }
            if (cap.ledger().realm() != Realm.FOUNDATION || !cap.ledger().isAtSegmentBottleneck()) {
                sp.displayClientMessage(Component.translatable("message.shanhe.crude_core.need_foundation_peak"), true);
                return;
            }
            if (!cap.ledger().meditating() || cap.meditationAnchor() == null) {
                sp.displayClientMessage(Component.translatable("message.shanhe.crude_core.need_mat"), true);
                return;
            }
            if (cap.goldenCoreChallenge().status() == GoldenCoreBreakthroughRule.Status.IN_PROGRESS) {
                sp.displayClientMessage(Component.translatable("message.shanhe.crude_core.in_progress",
                        cap.goldenCoreChallenge().completedRounds(), cap.goldenCoreChallenge().currentRoundDemand()), true);
                return;
            }
            cap.resetGoldenCoreChallenge();
            if (cap.goldenCoreChallenge().startChallenge(cap.ledger(), true)) {
                level.updateNeighbourForOutputSignal(cap.meditationAnchor(), level.getBlockState(cap.meditationAnchor()).getBlock());
                int cost = cap.goldenCoreChallenge().currentRoundDemand();
                sp.displayClientMessage(Component.translatable("message.shanhe.crude_core.challenge_started", cost), true);
            } else {
                int cost = GoldenCoreBreakthroughRule.costForRound(1);
                sp.displayClientMessage(Component.translatable("message.shanhe.crude_core.ready_challenge", cost), true);
            }
        });
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        if (isDamagedEmbryo(stack)) {
            int p = stack.hasTag() ? stack.getTag().getInt(TAG_NURTURE) : 0;
            tooltip.add(Component.translatable("tooltip.shanhe.crude_core.damaged", p));
        } else {
            tooltip.add(Component.translatable("tooltip.shanhe.crude_core.intact"));
        }
    }
}
