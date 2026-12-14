package io.github.xize122.shanhe.content.blockentity;

import io.github.xize122.shanhe.content.item.LowSpiritStoneItem;
import io.github.xize122.shanhe.content.worlddata.EarthQiSavedData;
import io.github.xize122.shanhe.platform.registry.ShanheBlockEntities;
import io.github.xize122.shanhe.platform.registry.ShanheItems;
import io.github.xize122.shanhe.rules.formation.DualReleasePedestalRule;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public final class DualReleasePedestalBlockEntity extends BlockEntity {
    private DualReleasePedestalRule rule = new DualReleasePedestalRule();
    private final LazyOptional<IItemHandler> insertHandler = LazyOptional.of(InsertHandler::new);
    private final LazyOptional<IItemHandler> bottomHandler = LazyOptional.of(BottomHandler::new);

    public DualReleasePedestalBlockEntity(BlockPos pos, BlockState state) {
        super(ShanheBlockEntities.RELEASE_PEDESTAL_DOUBLE.get(), pos, state);
    }

    public DualReleasePedestalRule rule() { return rule; }

    @Override
    public void onLoad() {
        super.onLoad();
        if (level instanceof ServerLevel sl) {
            EarthQiSavedData.get(sl).registerDualReleasePedestal(worldPosition);
        }
    }

    @Override
    public void setRemoved() {
        if (level instanceof ServerLevel sl) {
            EarthQiSavedData.get(sl).unregisterDualReleasePedestal(worldPosition);
        }
        insertHandler.invalidate();
        bottomHandler.invalidate();
        super.setRemoved();
    }

    public void onTrueBlockRemoved() {
        if (level != null && !level.isClientSide) {
            for (int i = 0; i < 2; i++) {
                if (rule.slot(i).hasStone()) {
                    ItemStack drop = LowSpiritStoneItem.createWithQi(ShanheItems.LOW_SPIRIT_STONE.get(), rule.slot(i).takeStoneOrShell());
                    Containers.dropItemStack(level, worldPosition.getX() + 0.5, worldPosition.getY() + 0.5, worldPosition.getZ() + 0.5, drop);
                }
            }
        }
        if (level instanceof ServerLevel sl) {
            EarthQiSavedData.get(sl).unregisterDualReleasePedestal(worldPosition);
        }
    }

    public void interact(ServerPlayer player, ItemStack held) {
        if (held.is(ShanheItems.LOW_SPIRIT_STONE.get())) {
            int qi = LowSpiritStoneItem.getQi(held);
            if (qi > 0 && rule.insertStone(qi)) {
                if (!player.getAbilities().instabuild) held.shrink(1);
                syncSignal();
                player.displayClientMessage(Component.translatable("message.shanhe.dual_pedestal.inserted", qi, rule.totalStoneQi()), true);
                return;
            }
        }
        if (held.isEmpty()) {
            for (int i = 0; i < 2; i++) {
                if (rule.slot(i).hasStone()) {
                    int rem = rule.slot(i).takeStoneOrShell();
                    ItemStack out = LowSpiritStoneItem.createWithQi(ShanheItems.LOW_SPIRIT_STONE.get(), rem);
                    if (!player.getInventory().add(out)) player.drop(out, false);
                    syncSignal();
                    player.displayClientMessage(Component.translatable("message.shanhe.dual_pedestal.removed", rem), true);
                    return;
                }
            }
        }
        player.displayClientMessage(Component.translatable("message.shanhe.dual_pedestal.status",
                rule.slot(0).stoneQi(), rule.slot(1).stoneQi()), true);
    }

    public void syncSignal() {
        if (level != null && !level.isClientSide) {
            level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
            setChanged();
        }
    }

    public int comparatorOutput() {
        int total = rule.totalStoneQi();
        if (total <= 0) {
            return (rule.canExtractBottomShell(0) || rule.canExtractBottomShell(1)) ? 1 : 0;
        }
        return Math.max(2, Math.min(15, 2 + (total * 13 / 160)));
    }

    @Nonnull
    @Override
    public <T> LazyOptional<T> getCapability(@Nonnull Capability<T> cap, @Nullable Direction side) {
        if (cap == ForgeCapabilities.ITEM_HANDLER && side != null) {
            return side == Direction.DOWN ? bottomHandler.cast() : insertHandler.cast();
        }
        return super.getCapability(cap, side);
    }

    private final class InsertHandler implements IItemHandler {
        @Override public int getSlots() { return 2; }
        @Nonnull @Override public ItemStack getStackInSlot(int slot) {
            var s = rule.slot(slot);
            return s.hasStone() ? LowSpiritStoneItem.createWithQi(ShanheItems.LOW_SPIRIT_STONE.get(), s.stoneQi()) : ItemStack.EMPTY;
        }
        @Nonnull @Override public ItemStack insertItem(int slot, @Nonnull ItemStack stack, boolean simulate) {
            if (stack.isEmpty() || !stack.is(ShanheItems.LOW_SPIRIT_STONE.get())) return stack;
            int qi = LowSpiritStoneItem.getQi(stack);
            if (qi <= 0) return stack;
            var target = rule.slot(slot);
            if (target.hasStone()) return stack;
            if (!simulate) {
                target.insertStone(qi);
                syncSignal();
            }
            if (stack.getCount() <= 1) return ItemStack.EMPTY;
            ItemStack rem = stack.copy();
            rem.shrink(1);
            return rem;
        }
        @Nonnull @Override public ItemStack extractItem(int slot, int amount, boolean simulate) { return ItemStack.EMPTY; }
        @Override public int getSlotLimit(int slot) { return 1; }
        @Override public boolean isItemValid(int slot, @Nonnull ItemStack stack) {
            return stack.is(ShanheItems.LOW_SPIRIT_STONE.get()) && LowSpiritStoneItem.getQi(stack) > 0;
        }
    }

    private final class BottomHandler implements IItemHandler {
        @Override public int getSlots() { return 2; }
        @Nonnull @Override public ItemStack getStackInSlot(int slot) {
            return rule.canExtractBottomShell(slot) ? new ItemStack(ShanheItems.LOW_SPIRIT_STONE.get(), 1) : ItemStack.EMPTY;
        }
        @Nonnull @Override public ItemStack insertItem(int slot, @Nonnull ItemStack stack, boolean simulate) { return stack; }
        @Nonnull @Override public ItemStack extractItem(int slot, int amount, boolean simulate) {
            if (amount <= 0 || !rule.canExtractBottomShell(slot)) return ItemStack.EMPTY;
            if (!simulate) {
                rule.extractBottomEmptyShell(slot);
                syncSignal();
            }
            return new ItemStack(ShanheItems.LOW_SPIRIT_STONE.get(), 1);
        }
        @Override public int getSlotLimit(int slot) { return 1; }
        @Override public boolean isItemValid(int slot, @Nonnull ItemStack stack) { return false; }
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        DualReleasePedestalRule.Snapshot s = rule.toSnapshot();
        tag.putBoolean("h0", s.hasSlot0());
        tag.putInt("q0", s.qi0());
        tag.putBoolean("h1", s.hasSlot1());
        tag.putInt("q1", s.qi1());
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        rule = DualReleasePedestalRule.fromSnapshot(new DualReleasePedestalRule.Snapshot(
                tag.getBoolean("h0"), tag.getInt("q0"),
                tag.getBoolean("h1"), tag.getInt("q1")
        ));
    }
}
