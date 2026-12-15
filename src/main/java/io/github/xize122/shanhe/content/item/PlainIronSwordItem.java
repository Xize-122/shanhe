package io.github.xize122.shanhe.content.item;

import io.github.xize122.shanhe.api.ShanheConstants;
import io.github.xize122.shanhe.content.capability.CultivationProvider;
import io.github.xize122.shanhe.content.spell.ShanheSpellCaster;
import io.github.xize122.shanhe.content.worlddata.UniqueArtifactSavedData;
import io.github.xize122.shanhe.platform.network.ShanheNetwork;
import io.github.xize122.shanhe.platform.network.SyncCultivationPacket;
import io.github.xize122.shanhe.rules.qi.GoldenCoreBreakthroughRule;
import io.github.xize122.shanhe.rules.qi.Realm;
import io.github.xize122.shanhe.rules.spell.RobeUpkeepRule;
import io.github.xize122.shanhe.rules.spell.SpellCastRule;
import io.github.xize122.shanhe.rules.spell.SpellCostRule;
import io.github.xize122.shanhe.rules.sword.UniqueArtifactLedger;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

public final class PlainIronSwordItem extends SwordItem {
    public static final String TAG_UID = "artifact_uid";
    public static final String TAG_GEN = "generation";
    public static final String TAG_GRADE = "grade";
    public static final String TAG_QI_LEVEL = "qi_level";
    public static final String TAG_STATE = "state";
    public static final String TAG_DAMAGED = "damaged";
    public static final String TAG_HISTORY = "history_marks";

    public PlainIronSwordItem(Properties properties) {
        super(Tiers.IRON, 3, -2.4F, properties);
    }

    public static void initUniqueTag(ItemStack stack, String uid, int generation) {
        CompoundTag tag = stack.getOrCreateTag();
        tag.putString(TAG_UID, uid);
        tag.putInt(TAG_GEN, generation);
        tag.putInt(TAG_GRADE, 1); // 法器
        tag.putInt(TAG_QI_LEVEL, 0);
        tag.putInt(TAG_STATE, UniqueArtifactLedger.State.IN_HAND.code());
        tag.putInt(TAG_DAMAGED, 0);
        tag.putInt(TAG_HISTORY, 0);
    }

    public static boolean isDamagedEmbryo(ItemStack stack) {
        return stack.hasTag() && stack.getTag().getInt(TAG_DAMAGED) != 0;
    }

    @Override
    public int getMaxDamage(ItemStack stack) {
        int grade = stack.hasTag() ? stack.getTag().getInt(TAG_GRADE) : 1;
        if (grade >= 3) return 1400;
        if (grade == 2) return 900;
        return 450;
    }

    @Override
    public void setDamage(ItemStack stack, int damage) {
        int max = getMaxDamage(stack);
        if (isDamagedEmbryo(stack) && damage < stack.getDamageValue()) {
            return; // Mending / exp cannot heal a blunt damaged embryo
        }
        if (damage >= max) {
            super.setDamage(stack, max - 1);
            stack.getOrCreateTag().putInt(TAG_DAMAGED, 1);
        } else {
            super.setDamage(stack, Math.max(0, damage));
        }
    }

    @Override
    public boolean isRepairable(ItemStack stack) {
        return !isDamagedEmbryo(stack);
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return slotChanged || !ItemStack.isSameItem(oldStack, newStack);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!player.isShiftKeyDown()) {
            return InteractionResultHolder.pass(stack);
        }
        if (level.isClientSide || !(player instanceof ServerPlayer sp) || !(level instanceof ServerLevel sl)) {
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }

        // Ensure creative-spawned swords also get tracked in the global unique ledger
        CompoundTag tag = stack.getOrCreateTag();
        if (!tag.contains(TAG_UID)) {
            UniqueArtifactLedger.ArtifactEntry entry = UniqueArtifactSavedData.get(sl).registerNew(sp.getUUID().toString());
            if (entry != null) {
                initUniqueTag(stack, entry.uid(), entry.generation());
            }
        }

        sp.getCapability(CultivationProvider.CAPABILITY).ifPresent(cap -> {
            Realm realm = cap.ledger().realm();
            int qiBefore = cap.ledger().personalQi();
            boolean inBreakthrough = cap.goldenCoreChallenge().status() == GoldenCoreBreakthroughRule.Status.IN_PROGRESS;
            RobeUpkeepRule.RobeTier robeTier = ShanheSpellCaster.detectRobeTier(sp);

            SpellCastRule.CastOutcome cast = SpellCastRule.attemptCast(
                    cap.ledger(),
                    SpellCostRule.CoreSpell.SWORD_JIANQIU,
                    robeTier,
                    inBreakthrough,
                    false,
                    new SpellCostRule.ChargeContext()
            );
            if (!cast.succeeded()) {
                switch (cast.failure()) {
                    case MORTAL_OR_REALM_TOO_LOW ->
                            sp.displayClientMessage(Component.translatable("message.shanhe.jianqiu.need_realm"), true);
                    case ACTIVE_BREAKTHROUGH_LOCKED ->
                            sp.displayClientMessage(Component.translatable("message.shanhe.spell.blocked_breakthrough"), true);
                    default ->
                            sp.displayClientMessage(Component.translatable("message.shanhe.jianqiu.low_qi", qiBefore, cast.totalCost()), true);
                }
                return;
            }

            ShanheNetwork.sendToPlayer(sp, new SyncCultivationPacket(cap.ledger().toSnapshot()));
            ShanheSpellCaster.runJianqiuSweep(
                    sp, sl, stack, realm, Math.max(ShanheConstants.JIANQIU_QI_COST, qiBefore), cast.totalCost()
            );
        });

        return InteractionResultHolder.sidedSuccess(stack, false);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        if (stack.hasTag() && stack.getTag().contains(TAG_UID)) {
            String uid = stack.getTag().getString(TAG_UID);
            String shortUid = uid.length() > 8 ? uid.substring(0, 8) : uid;
            tooltip.add(Component.translatable("tooltip.shanhe.artifact_uid", shortUid, stack.getTag().getInt(TAG_GEN)));
        }
    }
}
