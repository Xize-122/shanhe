package io.github.xize122.shanhe.content.blockentity;

import io.github.xize122.shanhe.content.block.ForgingFurnaceBlock;
import io.github.xize122.shanhe.content.worlddata.EarthQiSavedData;
import io.github.xize122.shanhe.platform.registry.ShanheBlockEntities;
import io.github.xize122.shanhe.platform.registry.ShanheItems;
import io.github.xize122.shanhe.rules.furnace.ForgingFurnaceRule;
import io.github.xize122.shanhe.rules.furnace.ForgingRecipeDef;
import io.github.xize122.shanhe.rules.furnace.FuelHeatValues;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Containers;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import net.minecraftforge.registries.ForgeRegistries;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public final class ForgingFurnaceBlockEntity extends BlockEntity {
    public static final int SLOT_MAIN = 0;   // billet, iron_ingot, copper_ingot
    public static final int SLOT_AUX = 1;    // spirit_copper_ingot or natural_crystal_shard
    public static final int SLOT_FUEL = 2;   // fuel
    public static final int SLOT_CATALYST = 3; // amethyst_shard
    public static final int SLOT_WOOD = 4;     // oak_log

    private ForgingFurnaceRule rule = new ForgingFurnaceRule();
    private final ItemStackHandler inputs = new ItemStackHandler(5);

    private final LazyOptional<IItemHandler> topHandler = LazyOptional.of(() -> new TopHandler());
    private final LazyOptional<IItemHandler> sideHandler = LazyOptional.of(() -> new SideHandler());
    private final LazyOptional<IItemHandler> bottomHandler = LazyOptional.of(() -> new BottomHandler());

    public ForgingFurnaceBlockEntity(BlockPos pos, BlockState state) {
        super(ShanheBlockEntities.FORGING_FURNACE.get(), pos, state);
    }

    public ForgingFurnaceRule rule() { return rule; }

    @Override
    public void onLoad() {
        super.onLoad();
        if (level instanceof ServerLevel sl) {
            EarthQiSavedData.get(sl).registerForgingFurnace(worldPosition);
        }
    }

    @Override
    public void setRemoved() {
        if (level instanceof ServerLevel sl) {
            EarthQiSavedData.get(sl).unregisterForgingFurnace(worldPosition);
        }
        topHandler.invalidate();
        sideHandler.invalidate();
        bottomHandler.invalidate();
        super.setRemoved();
    }

    public void onTrueBlockRemoved() {
        if (level != null && !level.isClientSide) {
            for (int i = 0; i < inputs.getSlots(); i++) {
                ItemStack s = inputs.getStackInSlot(i);
                if (!s.isEmpty()) {
                    Containers.dropItemStack(level, worldPosition.getX() + 0.5, worldPosition.getY() + 0.5, worldPosition.getZ() + 0.5, s);
                    inputs.setStackInSlot(i, ItemStack.EMPTY);
                }
            }
            if (rule.outputReady()) {
                String outId = rule.takeOutputRecipeId();
                if (outId != null) {
                    Containers.dropItemStack(level, worldPosition.getX() + 0.5, worldPosition.getY() + 0.5, worldPosition.getZ() + 0.5,
                            createOutputStack(outId));
                }
            } else if (rule.onTrueBlockRemovedHasEmbryo()) {
                Containers.dropItemStack(level, worldPosition.getX() + 0.5, worldPosition.getY() + 0.5, worldPosition.getZ() + 0.5,
                        new ItemStack(ShanheItems.INTERRUPTED_EMBRYO.get(), 1));
            }
        }
        if (level instanceof ServerLevel sl) {
            EarthQiSavedData data = EarthQiSavedData.get(sl);
            data.unbindSancaiStove(worldPosition);
            data.unregisterForgingFurnace(worldPosition);
        }
    }

    public boolean isBackRedstoneLocked() {
        if (level == null) return false;
        Direction facing = getBlockState().getValue(ForgingFurnaceBlock.FACING);
        Direction back = facing.getOpposite();
        return level.getSignal(worldPosition.relative(back), back) > 0;
    }

    public void consumeQueuedFuelIfNeeded() {
        if (rule.activeRecipe() == null) return;
        if (rule.remainingHeat() >= rule.activeRecipe().heatPerRound()) return;
        ItemStack fuel = inputs.getStackInSlot(SLOT_FUEL);
        if (!fuel.isEmpty()) {
            ResourceLocation key = ForgeRegistries.ITEMS.getKey(fuel.getItem());
            FuelHeatValues.FuelSpec spec = key == null ? null : FuelHeatValues.lookup(key.toString());
            if (spec != null && spec.maxTempSupported() >= rule.activeRecipe().requiredTemp()) {
                rule.addFuel(spec.heatUnits());
                fuel.shrink(1);
                inputs.setStackInSlot(SLOT_FUEL, fuel);
                setChanged();
            }
        }
    }

    private boolean hopperFed = false;

    public void tryHopperAutoStart() {
        if (rule.state() != ForgingFurnaceRule.State.IDLE || isBackRedstoneLocked() || !hopperFed) {
            return;
        }
        if (tryStart(null)) {
            hopperFed = false;
            syncBlockState();
            setChanged();
        }
    }

    public void interact(ServerPlayer player, ItemStack held) {
        if (rule.outputReady()) {
            String outId = rule.takeOutputRecipeId();
            if (outId != null) {
                ItemStack out = createOutputStack(outId);
                if (!player.getInventory().add(out)) {
                    player.drop(out, false);
                }
                syncBlockState();
                setChanged();
            }
            return;
        }

        if (!held.isEmpty() && tryInsert(player, held)) {
            syncBlockState();
            setChanged();
            player.displayClientMessage(Component.translatable("message.shanhe.forging_furnace.inserted"), true);
            return;
        }

        if (held.isEmpty()) {
            if (rule.state() == ForgingFurnaceRule.State.IDLE && tryStart(player)) {
                syncBlockState();
                setChanged();
                return;
            }
            int next = (rule.targetTemp() + 1) % (rule.maxSupportedTemp() + 1);
            rule.adjustTemp(next);
            syncBlockState();
            setChanged();
            player.displayClientMessage(
                    Component.translatable("message.shanhe.forging_furnace.temp",
                            rule.targetTemp(), rule.maxSupportedTemp(), rule.remainingHeat()),
                    true
            );
        }
    }

    private boolean tryInsert(ServerPlayer player, ItemStack held) {
        int slot = classifySlot(held);
        if (slot < 0) return false;
        ItemStack rem = inputs.insertItem(slot, held.copyWithCount(1), false);
        if (rem.isEmpty()) {
            if (!player.getAbilities().instabuild) held.shrink(1);
            return true;
        }
        return false;
    }

    private boolean tryStart(@Nullable ServerPlayer player) {
        ItemStack main = inputs.getStackInSlot(SLOT_MAIN);
        ItemStack aux = inputs.getStackInSlot(SLOT_AUX);
        ItemStack catalyst = inputs.getStackInSlot(SLOT_CATALYST);
        ItemStack wood = inputs.getStackInSlot(SLOT_WOOD);

        if (main.is(Items.GOLD_INGOT) && aux.is(ShanheItems.SPIRIT_COPPER_INGOT.get()) && catalyst.is(Items.BLAZE_POWDER) && catalyst.getCount() >= 2) {
            if (rule.startBatch(ForgingRecipeDef.SPIRIT_GOLD_ALLOY, isBackRedstoneLocked())) {
                inputs.extractItem(SLOT_MAIN, 1, false);
                inputs.extractItem(SLOT_AUX, 1, false);
                inputs.extractItem(SLOT_CATALYST, 2, false);
                consumeQueuedFuelIfNeeded();
                if (player != null) player.displayClientMessage(Component.translatable("message.shanhe.forging_furnace.started_gold_alloy"), true);
                return true;
            }
        } else if (main.is(ShanheItems.RAW_STAR_IRON_ORE.get())) {
            if (rule.startBatch(ForgingRecipeDef.STAR_IRON_INGOT, isBackRedstoneLocked())) {
                inputs.extractItem(SLOT_MAIN, 1, false);
                consumeQueuedFuelIfNeeded();
                if (player != null) player.displayClientMessage(Component.translatable("message.shanhe.forging_furnace.started_star_iron"), true);
                return true;
            }
        } else if (main.is(ShanheItems.RAW_SPIRIT_GOLD_ORE.get())) {
            if (rule.startBatch(ForgingRecipeDef.SPIRIT_GOLD_INGOT, isBackRedstoneLocked())) {
                inputs.extractItem(SLOT_MAIN, 1, false);
                consumeQueuedFuelIfNeeded();
                if (player != null) player.displayClientMessage(Component.translatable("message.shanhe.forging_furnace.started_spirit_gold"), true);
                return true;
            }
        } else if (main.is(Items.COPPER_INGOT) && main.getCount() >= 2
                && aux.is(ShanheItems.SPIRIT_COPPER_INGOT.get())
                && catalyst.is(Items.AMETHYST_SHARD)
                && wood.is(Items.OAK_LOG)) {
            if (rule.startBatch(ForgingRecipeDef.CRUDE_CORE_EMBRYO, isBackRedstoneLocked())) {
                inputs.extractItem(SLOT_MAIN, 2, false);
                inputs.extractItem(SLOT_AUX, 1, false);
                inputs.extractItem(SLOT_CATALYST, 1, false);
                inputs.extractItem(SLOT_WOOD, 1, false);
                consumeQueuedFuelIfNeeded();
                if (player != null) player.displayClientMessage(Component.translatable("message.shanhe.forging_furnace.started_core_embryo"), true);
                return true;
            }
        } else if (main.is(ShanheItems.RAW_SPIRIT_COPPER_BILLET.get())) {
            if (rule.startBatch(ForgingRecipeDef.SPIRIT_COPPER_INGOT, isBackRedstoneLocked())) {
                inputs.extractItem(SLOT_MAIN, 1, false);
                consumeQueuedFuelIfNeeded();
                if (player != null) player.displayClientMessage(Component.translatable("message.shanhe.forging_furnace.started_copper"), true);
                return true;
            }
        } else if (main.is(Items.IRON_INGOT) && main.getCount() >= 2
                && (aux.is(ShanheItems.SPIRIT_COPPER_INGOT.get())
                    || (aux.is(ShanheItems.NATURAL_CRYSTAL_SHARD.get()) && aux.getCount() >= 2))) {
            if (rule.startBatch(ForgingRecipeDef.HOT_IRON_SWORD_BLANK, isBackRedstoneLocked())) {
                inputs.extractItem(SLOT_MAIN, 2, false);
                inputs.extractItem(SLOT_AUX, aux.is(ShanheItems.SPIRIT_COPPER_INGOT.get()) ? 1 : 2, false);
                consumeQueuedFuelIfNeeded();
                if (player != null) player.displayClientMessage(Component.translatable("message.shanhe.forging_furnace.started_sword"), true);
                return true;
            }
        }
        return false;
    }

    private static int classifySlot(ItemStack stack) {
        if (stack.is(ShanheItems.RAW_SPIRIT_COPPER_BILLET.get()) || stack.is(Items.IRON_INGOT)
                || stack.is(Items.COPPER_INGOT) || stack.is(Items.GOLD_INGOT)
                || stack.is(ShanheItems.RAW_SPIRIT_GOLD_ORE.get()) || stack.is(ShanheItems.RAW_STAR_IRON_ORE.get())) return SLOT_MAIN;
        if (stack.is(ShanheItems.SPIRIT_COPPER_INGOT.get()) || stack.is(ShanheItems.NATURAL_CRYSTAL_SHARD.get())) return SLOT_AUX;
        if (stack.is(Items.AMETHYST_SHARD) || stack.is(Items.BLAZE_POWDER)) return SLOT_CATALYST;
        if (stack.is(Items.OAK_LOG)) return SLOT_WOOD;
        ResourceLocation key = ForgeRegistries.ITEMS.getKey(stack.getItem());
        if (key != null && FuelHeatValues.lookup(key.toString()) != null) return SLOT_FUEL;
        return -1;
    }

    private static ItemStack createOutputStack(String recipeId) {
        if (ForgingRecipeDef.SPIRIT_COPPER_INGOT.id().equals(recipeId)) {
            return new ItemStack(ShanheItems.SPIRIT_COPPER_INGOT.get(), 1);
        }
        if (ForgingRecipeDef.SPIRIT_GOLD_ALLOY.id().equals(recipeId)) {
            return new ItemStack(ShanheItems.SPIRIT_GOLD_INGOT.get(), 1);
        }
        Item item = ForgeRegistries.ITEMS.getValue(new ResourceLocation("shanhe", recipeId));
        return item == null ? ItemStack.EMPTY : new ItemStack(item, 1);
    }

    public void syncBlockState() {
        if (level == null || level.isClientSide) return;
        BlockState current = getBlockState();
        if (current.getBlock() instanceof ForgingFurnaceBlock) {
            boolean lit = rule.currentTemp() > 0;
            if (current.getValue(ForgingFurnaceBlock.LIT) != lit) {
                level.setBlock(worldPosition, current.setValue(ForgingFurnaceBlock.LIT, lit), 3);
            } else {
                level.updateNeighbourForOutputSignal(worldPosition, current.getBlock());
            }
        }
    }

    @Nonnull
    @Override
    public <T> LazyOptional<T> getCapability(@Nonnull Capability<T> cap, @Nullable Direction side) {
        if (cap == ForgeCapabilities.ITEM_HANDLER && side != null) {
            if (side == Direction.UP) return topHandler.cast();
            if (side == Direction.DOWN) return bottomHandler.cast();
            return sideHandler.cast();
        }
        return super.getCapability(cap, side);
    }

    private final class TopHandler implements IItemHandler {
        @Override public int getSlots() { return 1; }
        @Nonnull @Override public ItemStack getStackInSlot(int slot) { return inputs.getStackInSlot(SLOT_MAIN); }
        @Nonnull @Override public ItemStack insertItem(int slot, @Nonnull ItemStack stack, boolean simulate) {
            if (classifySlot(stack) == SLOT_MAIN) {
                ItemStack res = inputs.insertItem(SLOT_MAIN, stack, simulate);
                if (!simulate) { hopperFed = true; setChanged(); }
                return res;
            }
            return stack;
        }
        @Nonnull @Override public ItemStack extractItem(int slot, int amount, boolean simulate) { return ItemStack.EMPTY; }
        @Override public int getSlotLimit(int slot) { return 64; }
        @Override public boolean isItemValid(int slot, @Nonnull ItemStack stack) { return classifySlot(stack) == SLOT_MAIN; }
    }

    private final class SideHandler implements IItemHandler {
        @Override public int getSlots() { return 4; }
        @Nonnull @Override public ItemStack getStackInSlot(int slot) {
            return switch (slot) {
                case 0 -> inputs.getStackInSlot(SLOT_AUX);
                case 1 -> inputs.getStackInSlot(SLOT_FUEL);
                case 2 -> inputs.getStackInSlot(SLOT_CATALYST);
                default -> inputs.getStackInSlot(SLOT_WOOD);
            };
        }
        @Nonnull @Override public ItemStack insertItem(int slot, @Nonnull ItemStack stack, boolean simulate) {
            int t = classifySlot(stack);
            if (t == SLOT_AUX || t == SLOT_FUEL || t == SLOT_CATALYST || t == SLOT_WOOD) {
                ItemStack res = inputs.insertItem(t, stack, simulate);
                if (!simulate) { hopperFed = true; setChanged(); }
                return res;
            }
            return stack;
        }
        @Nonnull @Override public ItemStack extractItem(int slot, int amount, boolean simulate) { return ItemStack.EMPTY; }
        @Override public int getSlotLimit(int slot) { return 64; }
        @Override public boolean isItemValid(int slot, @Nonnull ItemStack stack) {
            int t = classifySlot(stack);
            return t == SLOT_AUX || t == SLOT_FUEL || t == SLOT_CATALYST || t == SLOT_WOOD;
        }
    }

    private final class BottomHandler implements IItemHandler {
        @Override public int getSlots() { return 1; }
        @Nonnull @Override public ItemStack getStackInSlot(int slot) {
            if (rule.outputReady() && rule.activeRecipe() != null) {
                return createOutputStack(rule.activeRecipe().id());
            }
            return ItemStack.EMPTY;
        }
        @Nonnull @Override public ItemStack insertItem(int slot, @Nonnull ItemStack stack, boolean simulate) { return stack; }
        @Nonnull @Override public ItemStack extractItem(int slot, int amount, boolean simulate) {
            if (!rule.outputReady() || rule.activeRecipe() == null || amount <= 0) return ItemStack.EMPTY;
            ItemStack out = createOutputStack(rule.activeRecipe().id());
            if (!simulate) {
                rule.takeOutputRecipeId();
                syncBlockState();
                setChanged();
            }
            return out;
        }
        @Override public int getSlotLimit(int slot) { return 1; }
        @Override public boolean isItemValid(int slot, @Nonnull ItemStack stack) { return false; }
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.put("inputs", inputs.serializeNBT());
        ForgingFurnaceRule.Snapshot s = rule.toSnapshot();
        tag.putString("state", s.state().name());
        tag.putString("active_recipe", s.activeRecipeId());
        tag.putInt("tier", s.furnaceTier());
        tag.putInt("target_temp", s.targetTemp());
        tag.putInt("current_temp", s.currentTemp());
        tag.putInt("heat", s.remainingHeat());
        tag.putInt("progress", s.roundProgress());
        tag.putInt("exp", s.experienceCount());
        tag.putBoolean("out_ready", s.outputReady());
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        if (tag.contains("inputs")) inputs.deserializeNBT(tag.getCompound("inputs"));
        if (inputs.getSlots() < 5) inputs.setSize(5);
        ForgingFurnaceRule.State st = ForgingFurnaceRule.State.IDLE;
        if (tag.contains("state")) {
            try { st = ForgingFurnaceRule.State.valueOf(tag.getString("state")); } catch (IllegalArgumentException ignored) {}
        }
        this.rule = ForgingFurnaceRule.fromSnapshot(new ForgingFurnaceRule.Snapshot(
                st,
                tag.getString("active_recipe"),
                tag.getInt("tier"),
                tag.getInt("target_temp"),
                tag.getInt("current_temp"),
                tag.getInt("heat"),
                tag.getInt("progress"),
                tag.getInt("exp"),
                tag.getBoolean("out_ready")
        ));
    }
}
