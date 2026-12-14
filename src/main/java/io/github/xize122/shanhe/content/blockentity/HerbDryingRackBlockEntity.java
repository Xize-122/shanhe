package io.github.xize122.shanhe.content.blockentity;

import io.github.xize122.shanhe.content.block.HerbDryingRackBlock;
import io.github.xize122.shanhe.content.item.FreshHerbItem;
import io.github.xize122.shanhe.content.worlddata.EarthQiSavedData;
import io.github.xize122.shanhe.platform.registry.ShanheBlockEntities;
import io.github.xize122.shanhe.platform.registry.ShanheItems;
import io.github.xize122.shanhe.rules.herb.HerbDryingRackRule;
import io.github.xize122.shanhe.rules.herb.HerbType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Containers;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public final class HerbDryingRackBlockEntity extends BlockEntity {
    private HerbDryingRackRule rule = new HerbDryingRackRule();
    private final LazyOptional<IItemHandler> inputHandler = LazyOptional.of(() -> new RackInputHandler());
    private final LazyOptional<IItemHandler> outputHandler = LazyOptional.of(() -> new RackOutputHandler());

    public HerbDryingRackBlockEntity(BlockPos pos, BlockState state) {
        super(ShanheBlockEntities.HERB_DRYING_RACK.get(), pos, state);
    }

    public HerbDryingRackRule rule() {
        return rule;
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (level instanceof ServerLevel sl) {
            EarthQiSavedData.get(sl).registerDryingRack(worldPosition);
        }
    }

    @Override
    public void setRemoved() {
        if (level instanceof ServerLevel sl) {
            EarthQiSavedData.get(sl).unregisterDryingRack(worldPosition);
        }
        inputHandler.invalidate();
        outputHandler.invalidate();
        super.setRemoved();
    }

    public void dropContentsOnBreak() {
        if (level == null || level.isClientSide) {
            return;
        }
        if (rule.inputCount() > 0 && rule.herbType() != null) {
            ItemStack fresh = freshStack(rule.herbType(), rule.inputCount(), rule.minFreshnessRounds());
            Containers.dropItemStack(level, worldPosition.getX() + 0.5, worldPosition.getY() + 0.5, worldPosition.getZ() + 0.5, fresh);
        }
        if (rule.outputDriedCount() > 0 && rule.herbType() != null) {
            ItemStack dried = driedStack(rule.herbType(), rule.outputDriedCount());
            Containers.dropItemStack(level, worldPosition.getX() + 0.5, worldPosition.getY() + 0.5, worldPosition.getZ() + 0.5, dried);
        }
        if (rule.outputDregsCount() > 0) {
            Containers.dropItemStack(level, worldPosition.getX() + 0.5, worldPosition.getY() + 0.5, worldPosition.getZ() + 0.5,
                    new ItemStack(ShanheItems.WITHERED_HERB_DREGS.get(), rule.outputDregsCount()));
        }
    }

    public boolean isVentilatedAndLit() {
        if (level == null) {
            return false;
        }
        return level.getRawBrightness(worldPosition, 0) >= 7 && !level.isRainingAt(worldPosition.above());
    }

    public void interact(ServerPlayer player, ItemStack held) {
        if (rule.outputDriedCount() > 0 && rule.herbType() != null) {
            ItemStack out = driedStack(rule.herbType(), rule.outputDriedCount());
            rule.extractDried(rule.outputDriedCount());
            if (!player.getInventory().add(out)) {
                player.drop(out, false);
            }
            syncBlockState();
            setChanged();
            return;
        }
        if (rule.outputDregsCount() > 0) {
            ItemStack dregs = new ItemStack(ShanheItems.WITHERED_HERB_DREGS.get(), rule.outputDregsCount());
            rule.extractDregs(rule.outputDregsCount());
            if (!player.getInventory().add(dregs)) {
                player.drop(dregs, false);
            }
            syncBlockState();
            setChanged();
            return;
        }
        if (held.getItem() instanceof FreshHerbItem freshItem) {
            int room = HerbDryingRackRule.MAX_BATCH - rule.inputCount();
            int insertCount = Math.min(room, held.getCount());
            if (insertCount > 0 && rule.insertFresh(freshItem.herbType(), insertCount, FreshHerbItem.getFreshness(held))) {
                if (!player.getAbilities().instabuild) {
                    held.shrink(insertCount);
                }
                syncBlockState();
                setChanged();
                player.displayClientMessage(Component.translatable("message.shanhe.herb_drying_rack.inserted", rule.inputCount()), true);
                return;
            }
        }
        player.displayClientMessage(
                Component.translatable("message.shanhe.herb_drying_rack.status", rule.inputCount(), rule.dryingProgressRounds()),
                true
        );
    }

    public void syncBlockState() {
        if (level == null || level.isClientSide) {
            return;
        }
        BlockState current = getBlockState();
        if (!(current.getBlock() instanceof HerbDryingRackBlock)) {
            return;
        }
        int stage = (rule.outputDriedCount() > 0 || rule.outputDregsCount() > 0) ? 2 : (rule.inputCount() > 0 ? 1 : 0);
        BlockState updated = current.setValue(HerbDryingRackBlock.STAGE, stage);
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
            if (side == Direction.DOWN) {
                return outputHandler.cast();
            }
            return inputHandler.cast();
        }
        return super.getCapability(cap, side);
    }

    private static ItemStack freshStack(HerbType type, int count, int freshness) {
        Item item = type == HerbType.XISUI_HERB ? ShanheItems.FRESH_XISUI_HERB.get() : ShanheItems.FRESH_NINGLU_FLOWER.get();
        ItemStack stack = new ItemStack(item, count);
        FreshHerbItem.setFreshness(stack, freshness);
        return stack;
    }

    private static ItemStack driedStack(HerbType type, int count) {
        Item item = type == HerbType.XISUI_HERB ? ShanheItems.DRIED_XISUI_HERB.get() : ShanheItems.DRIED_NINGLU_FLOWER.get();
        return new ItemStack(item, count);
    }

    private final class RackInputHandler implements IItemHandler {
        @Override
        public int getSlots() { return 1; }

        @Nonnull
        @Override
        public ItemStack getStackInSlot(int slot) {
            if (rule.inputCount() <= 0 || rule.herbType() == null) {
                return ItemStack.EMPTY;
            }
            return freshStack(rule.herbType(), rule.inputCount(), rule.minFreshnessRounds());
        }

        @Nonnull
        @Override
        public ItemStack insertItem(int slot, @Nonnull ItemStack stack, boolean simulate) {
            if (stack.isEmpty() || !(stack.getItem() instanceof FreshHerbItem fresh)) {
                return stack;
            }
            if (rule.outputDriedCount() > 0 || rule.outputDregsCount() > 0) {
                return stack;
            }
            if (rule.herbType() != null && rule.herbType() != fresh.herbType()) {
                return stack;
            }
            int room = HerbDryingRackRule.MAX_BATCH - rule.inputCount();
            int accept = Math.min(room, stack.getCount());
            if (accept <= 0) {
                return stack;
            }
            if (!simulate) {
                if (rule.insertFresh(fresh.herbType(), accept, FreshHerbItem.getFreshness(stack))) {
                    syncBlockState();
                    setChanged();
                } else {
                    return stack;
                }
            }
            if (accept >= stack.getCount()) {
                return ItemStack.EMPTY;
            }
            ItemStack rem = stack.copy();
            rem.shrink(accept);
            return rem;
        }

        @Nonnull
        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return ItemStack.EMPTY; // Top/sides NEVER extract
        }

        @Override
        public int getSlotLimit(int slot) { return HerbDryingRackRule.MAX_BATCH; }

        @Override
        public boolean isItemValid(int slot, @Nonnull ItemStack stack) {
            return stack.getItem() instanceof FreshHerbItem;
        }
    }

    private final class RackOutputHandler implements IItemHandler {
        @Override
        public int getSlots() { return 1; }

        @Nonnull
        @Override
        public ItemStack getStackInSlot(int slot) {
            if (rule.outputDriedCount() > 0 && rule.herbType() != null) {
                return driedStack(rule.herbType(), rule.outputDriedCount());
            }
            if (rule.outputDregsCount() > 0) {
                return new ItemStack(ShanheItems.WITHERED_HERB_DREGS.get(), rule.outputDregsCount());
            }
            return ItemStack.EMPTY;
        }

        @Nonnull
        @Override
        public ItemStack insertItem(int slot, @Nonnull ItemStack stack, boolean simulate) {
            return stack; // Bottom NEVER accepts inserts
        }

        @Nonnull
        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            if (amount <= 0) {
                return ItemStack.EMPTY;
            }
            if (rule.outputDriedCount() > 0 && rule.herbType() != null) {
                HerbType type = rule.herbType();
                int count = Math.min(amount, rule.outputDriedCount());
                if (!simulate) {
                    rule.extractDried(count);
                    syncBlockState();
                    setChanged();
                }
                return driedStack(type, count);
            }
            if (rule.outputDregsCount() > 0) {
                int count = Math.min(amount, rule.outputDregsCount());
                if (!simulate) {
                    rule.extractDregs(count);
                    syncBlockState();
                    setChanged();
                }
                return new ItemStack(ShanheItems.WITHERED_HERB_DREGS.get(), count);
            }
            return ItemStack.EMPTY;
        }

        @Override
        public int getSlotLimit(int slot) { return HerbDryingRackRule.MAX_BATCH; }

        @Override
        public boolean isItemValid(int slot, @Nonnull ItemStack stack) { return false; }
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        HerbDryingRackRule.Snapshot snap = rule.toSnapshot();
        tag.putString("herb_id", snap.herbId());
        tag.putInt("input_count", snap.inputCount());
        tag.putInt("min_fresh", snap.minFreshnessRounds());
        tag.putInt("drying_progress", snap.dryingProgressRounds());
        tag.putInt("output_dried", snap.outputDriedCount());
        tag.putInt("output_dregs", snap.outputDregsCount());
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        this.rule = HerbDryingRackRule.fromSnapshot(new HerbDryingRackRule.Snapshot(
                tag.getString("herb_id"),
                tag.getInt("input_count"),
                tag.getInt("min_fresh"),
                tag.getInt("drying_progress"),
                tag.getInt("output_dried"),
                tag.getInt("output_dregs")
        ));
    }
}
