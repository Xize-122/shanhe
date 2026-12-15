package io.github.xize122.shanhe.content.blockentity;

import io.github.xize122.shanhe.content.capability.CultivationProvider;
import io.github.xize122.shanhe.platform.network.ShanheNetwork;
import io.github.xize122.shanhe.platform.network.SyncCultivationPacket;
import io.github.xize122.shanhe.platform.registry.ShanheBlockEntities;
import io.github.xize122.shanhe.platform.registry.ShanheItems;
import io.github.xize122.shanhe.rules.profession.TalismanDeskRule;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public final class TalismanDeskBlockEntity extends BlockEntity {
    private final TalismanDeskRule rule = new TalismanDeskRule();
    private int tickAccum = 0;

    public TalismanDeskBlockEntity(BlockPos pos, BlockState state) {
        super(ShanheBlockEntities.TALISMAN_DESK.get(), pos, state);
    }

    public TalismanDeskRule rule() { return rule; }

    public static void serverTick(Level level, BlockPos pos, BlockState state, TalismanDeskBlockEntity be) {
        if (!be.rule.isActive()) return;
        be.tickAccum++;
        if (be.tickAccum >= 20) {
            be.tickAccum = 0;
            be.rule.advanceRound();
            be.setChanged();
        }
    }

    public void interact(ServerPlayer player, ItemStack held) {
        if (rule.isCompletedItemReady()) {
            TalismanDeskRule.ProductType out = rule.collect();
            ItemStack reward = out == TalismanDeskRule.ProductType.PRACTICE_TALISMAN
                    ? new ItemStack(ShanheItems.PRACTICE_TALISMAN.get())
                    : new ItemStack(ShanheItems.BASIC_FORMATION_RUNE.get());
            if (!player.getInventory().add(reward)) player.drop(reward, false);
            setChanged();
            return;
        }
        if (held.is(ShanheItems.SPIRIT_PAPER.get())) {
            TalismanDeskRule.InkQuality ink = findInkQuality(player);
            if (ink == null) {
                player.displayClientMessage(Component.translatable("message.shanhe.talisman_desk.need_ink"), true);
                return;
            }
            player.getCapability(CultivationProvider.CAPABILITY).ifPresent(cap -> {
                TalismanDeskRule.StartOutcome out = rule.startCraft(
                        true,
                        ink,
                        TalismanDeskRule.ProductType.PRACTICE_TALISMAN,
                        cap.ledger().personalQi());
                if (out == TalismanDeskRule.StartOutcome.STARTED) {
                    cap.ledger().setPersonalQi(cap.ledger().personalQi() - TalismanDeskRule.QI_COST);
                    if (!player.getAbilities().instabuild) {
                        held.shrink(1);
                        consumeInk(player, ink);
                    }
                    ShanheNetwork.sendToPlayer(player, new SyncCultivationPacket(cap.ledger().toSnapshot()));
                    setChanged();
                }
            });
        }
        player.displayClientMessage(Component.translatable("message.shanhe.talisman_desk.status",
                rule.progressRounds(), rule.isActive() ? 1 : 0), true);
    }

    private static TalismanDeskRule.InkQuality findInkQuality(ServerPlayer player) {
        if (player.getOffhandItem().is(ShanheItems.BASIC_SPIRIT_INK.get())
                || hasItem(player, ShanheItems.BASIC_SPIRIT_INK.get())) {
            return TalismanDeskRule.InkQuality.BASIC;
        }
        if (player.getOffhandItem().is(ShanheItems.COARSE_SPIRIT_INK.get())
                || hasItem(player, ShanheItems.COARSE_SPIRIT_INK.get())) {
            return TalismanDeskRule.InkQuality.COARSE;
        }
        return player.getAbilities().instabuild ? TalismanDeskRule.InkQuality.BASIC : null;
    }

    private static boolean hasItem(ServerPlayer player, net.minecraft.world.item.Item item) {
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            if (player.getInventory().getItem(i).is(item)) return true;
        }
        return false;
    }

    private static void consumeInk(ServerPlayer player, TalismanDeskRule.InkQuality ink) {
        net.minecraft.world.item.Item target = ink == TalismanDeskRule.InkQuality.BASIC
                ? ShanheItems.BASIC_SPIRIT_INK.get()
                : ShanheItems.COARSE_SPIRIT_INK.get();
        if (player.getOffhandItem().is(target)) {
            player.getOffhandItem().shrink(1);
            return;
        }
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack st = player.getInventory().getItem(i);
            if (st.is(target)) {
                st.shrink(1);
                return;
            }
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("tickAccum", tickAccum);
        tag.putInt("progress", rule.progressRounds());
        tag.putBoolean("active", rule.isActive());
        tag.putString("product", rule.activeProduct() != null ? rule.activeProduct().name() : "");
        tag.putBoolean("completedReady", rule.isCompletedItemReady());
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        tickAccum = tag.getInt("tickAccum");
        TalismanDeskRule.ProductType prod = null;
        String prodName = tag.getString("product");
        if (!prodName.isEmpty()) {
            try {
                prod = TalismanDeskRule.ProductType.valueOf(prodName);
            } catch (IllegalArgumentException ignored) {}
        }
        rule.load(tag.getBoolean("active"), tag.getInt("progress"), prod, tag.getBoolean("completedReady"));
    }
}
