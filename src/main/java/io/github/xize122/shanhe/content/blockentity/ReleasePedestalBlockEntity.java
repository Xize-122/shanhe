package io.github.xize122.shanhe.content.blockentity;

import io.github.xize122.shanhe.content.block.ReleasePedestalBlock;
import io.github.xize122.shanhe.content.item.LowSpiritStoneItem;
import io.github.xize122.shanhe.content.worlddata.EarthQiSavedData;
import io.github.xize122.shanhe.platform.registry.ShanheBlockEntities;
import io.github.xize122.shanhe.platform.registry.ShanheItems;
import io.github.xize122.shanhe.rules.formation.ReleasePedestalRule;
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

public final class ReleasePedestalBlockEntity extends BlockEntity {
    private ReleasePedestalRule rule = new ReleasePedestalRule();
    private final LazyOptional<IItemHandler> insertHandler = LazyOptional.of(InsertHandler::new);
    private final LazyOptional<IItemHandler> bottomHandler = LazyOptional.of(BottomHandler::new);

    public ReleasePedestalBlockEntity(BlockPos pos, BlockState state) {
        super(ShanheBlockEntities.RELEASE_PEDESTAL_SINGLE.get(), pos, state);
    }

    public ReleasePedestalRule rule() {
        return rule;
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (level instanceof ServerLevel sl) {
            EarthQiSavedData.get(sl).registerReleasePedestal(worldPosition);
        }
    }

    @Override
    public void setRemoved() {
        if (level instanceof ServerLevel sl) {
            EarthQiSavedData.get(sl).unregisterReleasePedestal(worldPosition);
        }
        insertHandler.invalidate();
        bottomHandler.invalidate();
        super.setRemoved();
    }

    public void onTrueBlockRemoved() {
        if (level != null && !level.isClientSide && rule.hasStone()) {
            ItemStack drop = LowSpiritStoneItem.createWithQi(ShanheItems.LOW_SPIRIT_STONE.get(), rule.takeStoneOrShell());
            Containers.dropItemStack(level, worldPosition.getX() + 0.5, worldPosition.getY() + 0.5, worldPosition.getZ() + 0.5, drop);
        }
        if (level instanceof ServerLevel sl) {
            EarthQiSavedData.get(sl).unregisterReleasePedestal(worldPosition);
        }
    }

    public void interact(ServerPlayer player, ItemStack held) {
        if (!rule.hasStone() && held.is(ShanheItems.LOW_SPIRIT_STONE.get())) {
            int qi = LowSpiritStoneItem.getQi(held);
            if (qi <= 0) {
                player.displayClientMessage(Component.translatable("message.shanhe.release_pedestal.empty_refused"), true);
                return;
            }
            if (rule.insertStone(qi)) {
                if (!player.getAbilities().instabuild) {
                    held.shrink(1);
                }
                syncBlockState();
                setChanged();
                player.displayClientMessage(Component.translatable("message.shanhe.release_pedestal.inserted", qi), true);
            }
            return;
        }

        if (rule.hasStone() && held.isEmpty()) {
            int remainingQi = rule.takeStoneOrShell();
            ItemStack out = LowSpiritStoneItem.createWithQi(ShanheItems.LOW_SPIRIT_STONE.get(), remainingQi);
            if (!player.getInventory().add(out)) {
                player.drop(out, false);
            }
            syncBlockState();
            setChanged();
            player.displayClientMessage(Component.translatable("message.shanhe.release_pedestal.removed", remainingQi), true);
            return;
        }

        player.displayClientMessage(
                Component.translatable("message.shanhe.release_pedestal.status", rule.hasStone() ? rule.stoneQi() : 0),
                true
        );
    }

    public int comparatorOutput() {
        if (!rule.hasStone()) {
            return 0;
        }
        if (rule.canExtractBottomShell()) {
            return 1;
        }
        return Math.max(2, Math.min(15, 2 + (rule.stoneQi() * 13 / 80)));
    }

    public void syncBlockState() {
        if (level == null || level.isClientSide) {
            return;
        }
        BlockState current = getBlockState();
        if (!(current.getBlock() instanceof ReleasePedestalBlock)) {
            return;
        }
        BlockState updated = current
                .setValue(ReleasePedestalBlock.HAS_STONE, rule.hasStone())
                .setValue(ReleasePedestalBlock.CHARGED, rule.hasStone() && rule.stoneQi() > 0);
        if (!updated.equals(current)) {
            level.setBlock(worldPosition, updated, 3);
        } else {
            level.updateNeighbourForOutputSignal(worldPosition, current.getBlock());
        }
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
        @Override public int getSlots() { return 1; }
        @Nonnull @Override public ItemStack getStackInSlot(int slot) {
            return rule.hasStone() ? LowSpiritStoneItem.createWithQi(ShanheItems.LOW_SPIRIT_STONE.get(), rule.stoneQi()) : ItemStack.EMPTY;
        }
        @Nonnull @Override public ItemStack insertItem(int slot, @Nonnull ItemStack stack, boolean simulate) {
            if (stack.isEmpty() || !stack.is(ShanheItems.LOW_SPIRIT_STONE.get()) || rule.hasStone()) {
                return stack;
            }
            int qi = LowSpiritStoneItem.getQi(stack);
            if (qi <= 0) {
                return stack;
            }
            if (!simulate) {
                rule.insertStone(qi);
                syncBlockState();
                setChanged();
            }
            if (stack.getCount() <= 1) {
                return ItemStack.EMPTY;
            }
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
        @Override public int getSlots() { return 1; }
        @Nonnull @Override public ItemStack getStackInSlot(int slot) {
            return rule.canExtractBottomShell() ? new ItemStack(ShanheItems.LOW_SPIRIT_STONE.get(), 1) : ItemStack.EMPTY;
        }
        @Nonnull @Override public ItemStack insertItem(int slot, @Nonnull ItemStack stack, boolean simulate) { return stack; }
        @Nonnull @Override public ItemStack extractItem(int slot, int amount, boolean simulate) {
            if (amount <= 0 || !rule.canExtractBottomShell()) {
                return ItemStack.EMPTY;
            }
            if (!simulate) {
                rule.extractBottomEmptyShell();
                syncBlockState();
                setChanged();
            }
            return new ItemStack(ShanheItems.LOW_SPIRIT_STONE.get(), 1);
        }
        @Override public int getSlotLimit(int slot) { return 1; }
        @Override public boolean isItemValid(int slot, @Nonnull ItemStack stack) { return false; }
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        ReleasePedestalRule.Snapshot s = rule.toSnapshot();
        tag.putBoolean("has_stone", s.hasStone());
        tag.putInt("stone_qi", s.stoneQi());
        tag.putLong("total_released", s.totalReleasedQi());
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        rule = ReleasePedestalRule.fromSnapshot(new ReleasePedestalRule.Snapshot(
                tag.getBoolean("has_stone"),
                tag.getInt("stone_qi"),
                tag.getLong("total_released")
        ));
    }
}
