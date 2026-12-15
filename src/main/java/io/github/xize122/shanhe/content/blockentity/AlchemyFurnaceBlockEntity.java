package io.github.xize122.shanhe.content.blockentity;

import io.github.xize122.shanhe.content.block.AlchemyFurnaceBlock;
import io.github.xize122.shanhe.content.item.LowSpiritStoneItem;
import io.github.xize122.shanhe.content.worlddata.EarthQiSavedData;
import io.github.xize122.shanhe.platform.registry.ShanheBlockEntities;
import io.github.xize122.shanhe.platform.registry.ShanheItems;
import io.github.xize122.shanhe.rules.furnace.AlchemyFurnaceRule;
import io.github.xize122.shanhe.rules.furnace.AlchemyRecipeDef;
import io.github.xize122.shanhe.rules.furnace.FuelHeatValues;
import io.github.xize122.shanhe.rules.furnace.FurnaceAccessPolicy;
import io.github.xize122.shanhe.rules.qi.SpiritStoneRule;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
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
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public final class AlchemyFurnaceBlockEntity extends BlockEntity {
    public static final int SLOT_MAIN_HERB = 0;   // dried_xisui_herb
    public static final int SLOT_AUX_FLOWER = 1;  // dried_ninglu_flower
    public static final int SLOT_LIQUID = 2;      // water bottle / spirit spring water bottle
    public static final int SLOT_FUEL = 3;        // fuel item
    public static final int SLOT_EXTRA_GRAIN = 4; // spirit_grain (for foundation pill)
    public static final int SLOT_EXTRA_HONEY = 5; // honey_bottle
    public static final int SLOT_STONE_1 = 6;     // low_spirit_stone #1 (full 80)
    public static final int SLOT_STONE_2 = 7;     // low_spirit_stone #2 (full 80)

    private AlchemyFurnaceRule rule = new AlchemyFurnaceRule();
    private FurnaceAccessPolicy accessPolicy = new FurnaceAccessPolicy();
    private final ItemStackHandler inputs = new ItemStackHandler(8);
    private int comparatorMode = 0;
    private String lastOutputRecipeId = "";
    private boolean bottomHopperAuthorized = false;

    private final LazyOptional<IItemHandler> topHandler = LazyOptional.of(() -> new TopHandler());
    private final LazyOptional<IItemHandler> sideHandler = LazyOptional.of(() -> new SideHandler());
    private final LazyOptional<IItemHandler> bottomHandler = LazyOptional.of(() -> new BottomHandler());

    public AlchemyFurnaceBlockEntity(BlockPos pos, BlockState state) {
        super(ShanheBlockEntities.ALCHEMY_FURNACE.get(), pos, state);
    }

    public AlchemyFurnaceRule rule() { return rule; }
    public FurnaceAccessPolicy accessPolicy() { return accessPolicy; }
    public int comparatorMode() { return comparatorMode; }
    public boolean bottomHopperAuthorized() { return bottomHopperAuthorized; }
    public boolean toggleBottomHopperAuthorized() {
        this.bottomHopperAuthorized = !this.bottomHopperAuthorized;
        setChanged();
        return this.bottomHopperAuthorized;
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (level instanceof ServerLevel sl) {
            EarthQiSavedData.get(sl).registerAlchemyFurnace(worldPosition);
        }
    }

    @Override
    public void setRemoved() {
        if (level instanceof ServerLevel sl) {
            EarthQiSavedData.get(sl).unregisterAlchemyFurnace(worldPosition);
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
            if (rule.onTrueBlockRemovedHasEmbryo()) {
                Containers.dropItemStack(level, worldPosition.getX() + 0.5, worldPosition.getY() + 0.5, worldPosition.getZ() + 0.5,
                        new ItemStack(ShanheItems.INTERRUPTED_EMBRYO.get(), 1));
            }
            int prodCount = rule.takeAllProducts();
            if (prodCount > 0 && !lastOutputRecipeId.isEmpty()) {
                Containers.dropItemStack(level, worldPosition.getX() + 0.5, worldPosition.getY() + 0.5, worldPosition.getZ() + 0.5,
                        createProductStack(lastOutputRecipeId, prodCount));
            }
            int bottleCount = rule.takeAllBottles();
            if (bottleCount > 0) {
                Containers.dropItemStack(level, worldPosition.getX() + 0.5, worldPosition.getY() + 0.5, worldPosition.getZ() + 0.5,
                        new ItemStack(Items.GLASS_BOTTLE, bottleCount));
            }
            int shellCount = rule.takeAllEmptyShells();
            if (shellCount > 0) {
                Containers.dropItemStack(level, worldPosition.getX() + 0.5, worldPosition.getY() + 0.5, worldPosition.getZ() + 0.5,
                        new ItemStack(ShanheItems.LOW_SPIRIT_STONE.get(), shellCount));
            }
            if (rule.takeDregs()) {
                Containers.dropItemStack(level, worldPosition.getX() + 0.5, worldPosition.getY() + 0.5, worldPosition.getZ() + 0.5,
                        new ItemStack(ShanheItems.WASTE_PILL_DREGS.get(), 1));
            }
        }
        if (level instanceof ServerLevel sl) {
            EarthQiSavedData data = EarthQiSavedData.get(sl);
            data.unbindSancaiStove(worldPosition);
            data.unregisterAlchemyFurnace(worldPosition);
        }
    }

    public AlchemyFurnaceRule.BottomHeatSource detectBottomHeatSource() {
        if (level == null) {
            return AlchemyFurnaceRule.BottomHeatSource.NONE;
        }
        AlchemyFurnaceRule.BottomHeatSource direct = classifyHeatBlock(level.getBlockState(worldPosition.below()));
        if (direct != AlchemyFurnaceRule.BottomHeatSource.NONE) {
            return direct;
        }
        // Check horizontal neighbors at same level or Y-1 layer for copper_heat_boot feeding campfire/soul campfire/lava heat
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            BlockPos sideBoot = worldPosition.relative(dir);
            if (isCopperHeatBootKey(level.getBlockState(sideBoot))) {
                AlchemyFurnaceRule.BottomHeatSource sideHeat = classifyHeatBlock(level.getBlockState(sideBoot.below()));
                if (sideHeat != AlchemyFurnaceRule.BottomHeatSource.NONE) {
                    return sideHeat;
                }
            }
            BlockPos lowerBoot = worldPosition.below().relative(dir);
            if (isCopperHeatBootKey(level.getBlockState(lowerBoot))) {
                AlchemyFurnaceRule.BottomHeatSource outerHeat = classifyHeatBlock(level.getBlockState(lowerBoot.relative(dir)));
                if (outerHeat != AlchemyFurnaceRule.BottomHeatSource.NONE) {
                    return outerHeat;
                }
            }
        }
        return AlchemyFurnaceRule.BottomHeatSource.NONE;
    }

    public boolean hasCampfireBottomHeat() {
        return detectBottomHeatSource() != AlchemyFurnaceRule.BottomHeatSource.NONE;
    }

    private static AlchemyFurnaceRule.BottomHeatSource classifyHeatBlock(BlockState state) {
        if (state.is(Blocks.CAMPFIRE) && state.hasProperty(CampfireBlock.LIT) && state.getValue(CampfireBlock.LIT)) {
            return AlchemyFurnaceRule.BottomHeatSource.CAMPFIRE;
        }
        if (state.is(Blocks.SOUL_CAMPFIRE) && state.hasProperty(CampfireBlock.LIT) && state.getValue(CampfireBlock.LIT)) {
            return AlchemyFurnaceRule.BottomHeatSource.SOUL_CAMPFIRE;
        }
        if (state.is(Blocks.LAVA)) {
            return AlchemyFurnaceRule.BottomHeatSource.LAVA;
        }
        return AlchemyFurnaceRule.BottomHeatSource.NONE;
    }

    private static boolean isCopperHeatBootKey(BlockState state) {
        ResourceLocation key = ForgeRegistries.BLOCKS.getKey(state.getBlock());
        return key != null && "shanhe:copper_heat_boot".equals(key.toString());
    }

    public boolean isBackRedstoneLocked() {
        if (level == null) {
            return false;
        }
        Direction facing = getBlockState().getValue(AlchemyFurnaceBlock.FACING);
        Direction back = facing.getOpposite();
        return level.getSignal(worldPosition.relative(back), back) > 0;
    }

    public boolean isSideWarmHoldSignaled() {
        if (level == null) {
            return false;
        }
        Direction facing = getBlockState().getValue(AlchemyFurnaceBlock.FACING);
        Direction left = facing.getClockWise();
        Direction right = facing.getCounterClockWise();
        return level.getSignal(worldPosition.relative(left), left) > 0
                || level.getSignal(worldPosition.relative(right), right) > 0;
    }

    /**
     * Pulls 1 unit of fuel from SLOT_FUEL into remainingHeat if needed (supports resuming from WARM_HOLD).
     */
    public void consumeQueuedFuelIfNeeded() {
        if ((rule.state() != AlchemyFurnaceRule.State.BREWING && rule.state() != AlchemyFurnaceRule.State.WARM_HOLD)
                || rule.activeRecipe() == null
                || isSideWarmHoldSignaled()) {
            return;
        }
        int need = rule.activeRecipe().heatPerRound() + (rule.needRewarmFee() ? 2 : 0);
        if (rule.remainingHeat() >= need) {
            return;
        }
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
    private long outputBatchSeq = 0L;

    public void tryHopperAutoStart() {
        if (rule.state() != AlchemyFurnaceRule.State.IDLE || isBackRedstoneLocked() || !hopperFed) {
            return;
        }
        if (tryAutoStart(null)) {
            hopperFed = false;
            syncBlockState();
            setChanged();
        }
    }

    public void interact(ServerPlayer player, ItemStack held) {
        String actorId = player.getUUID().toString();
        // Sneak + empty hand: early-open when brewing/warm-hold (>=70%), or cycle comparator mode when idle
        if (player.isShiftKeyDown() && held.isEmpty()) {
            if (!accessPolicy.hasPermission(actorId, FurnaceAccessPolicy.Permission.ADJUST_TEMP)) {
                player.displayClientMessage(Component.translatable("message.shanhe.alchemy_furnace.no_permission"), true);
                return;
            }
            if (rule.state() == AlchemyFurnaceRule.State.BREWING || rule.state() == AlchemyFurnaceRule.State.WARM_HOLD) {
                AlchemyFurnaceRule.EarlyOpenResult res = rule.forceFinishEarly();
                syncBlockState();
                setChanged();
                player.displayClientMessage(Component.translatable(
                        "message.shanhe.alchemy_furnace.early_open_" + res.name().toLowerCase(java.util.Locale.ROOT)), true);
                return;
            }
            comparatorMode = (comparatorMode + 1) % 4;
            setChanged();
            if (level != null) {
                level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
            }
            player.displayClientMessage(Component.translatable("message.shanhe.alchemy_furnace.comp_mode_" + comparatorMode), true);
            return;
        }

        // Collect outputs if any
        if (rule.hasAnyOutputs()) {
            if (!accessPolicy.canExtractOutput(actorId)) {
                player.displayClientMessage(Component.translatable("message.shanhe.alchemy_furnace.no_permission"), true);
                return;
            }
            String receiptKey = worldPosition.asLong() + ":" + (++outputBatchSeq);
            if (!accessPolicy.commitOutputOnce(receiptKey, "player:" + actorId)) {
                return;
            }
            boolean wasDegraded = rule.outputDegraded();
            int prodCount = rule.takeAllProducts();
            if (prodCount > 0 && !lastOutputRecipeId.isEmpty()) {
                ItemStack prod = createProductStack(lastOutputRecipeId, prodCount);
                if (wasDegraded && !prod.isEmpty()) {
                    prod.getOrCreateTag().putBoolean("degraded", true);
                }
                giveOrDrop(player, prod);
            }
            int bottleCount = rule.takeAllBottles();
            if (bottleCount > 0) {
                giveOrDrop(player, new ItemStack(Items.GLASS_BOTTLE, bottleCount));
            }
            int shellCount = rule.takeAllEmptyShells();
            if (shellCount > 0) {
                giveOrDrop(player, new ItemStack(ShanheItems.LOW_SPIRIT_STONE.get(), shellCount));
            }
            if (rule.takeDregs()) {
                giveOrDrop(player, new ItemStack(ShanheItems.WASTE_PILL_DREGS.get(), 1));
            }
            syncBlockState();
            setChanged();
            return;
        }

        // Try inserting held item into appropriate slot without prematurely hijacking multi-ingredient recipes
        if (!held.isEmpty()) {
            if (!accessPolicy.hasPermission(actorId, FurnaceAccessPolicy.Permission.INSERT_MATERIALS)) {
                player.displayClientMessage(Component.translatable("message.shanhe.alchemy_furnace.no_permission"), true);
                return;
            }
            if (tryInsertFromHand(player, held)) {
                syncBlockState();
                setChanged();
                player.displayClientMessage(Component.translatable("message.shanhe.alchemy_furnace.inserted"), true);
                return;
            }
        }

        // Empty hand: if idle and recipe materials complete, try starting; otherwise adjust damper target temp
        if (held.isEmpty()) {
            if (!accessPolicy.hasPermission(actorId, FurnaceAccessPolicy.Permission.ADJUST_TEMP)) {
                player.displayClientMessage(Component.translatable("message.shanhe.alchemy_furnace.no_permission"), true);
                return;
            }
            if (rule.state() == AlchemyFurnaceRule.State.IDLE && tryAutoStart(player)) {
                syncBlockState();
                setChanged();
                return;
            }
            int nextTemp = rule.damperTargetTemp() + 1;
            if (nextTemp > rule.maxSupportedTemp()) {
                nextTemp = 0;
            }
            rule.adjustDamper(nextTemp);
            syncBlockState();
            setChanged();
            player.displayClientMessage(
                    Component.translatable("message.shanhe.alchemy_furnace.damper",
                            rule.damperTargetTemp(), rule.maxSupportedTemp(), rule.remainingHeat()),
                    true
            );
        }
    }

    private boolean tryInsertFromHand(ServerPlayer player, ItemStack held) {
        int targetSlot = classifyInputSlot(held);
        if (targetSlot < 0) {
            return false;
        }
        if (targetSlot == SLOT_STONE_1 && !inputs.getStackInSlot(SLOT_STONE_1).isEmpty()) {
            targetSlot = SLOT_STONE_2;
        }
        ItemStack rem = inputs.insertItem(targetSlot, held.copyWithCount(1), false);
        if (rem.isEmpty()) {
            if (!player.getAbilities().instabuild) {
                held.shrink(1);
            }
            return true;
        }
        return false;
    }

    private boolean tryAutoStart(@Nullable ServerPlayer player) {
        AlchemyRecipeDef candidate = detectReadyRecipe();
        if (candidate == null) {
            return false;
        }
        boolean usedHoneyBottle = candidate.spiritGrainCost() > 0 && inputs.getStackInSlot(SLOT_EXTRA_HONEY).is(Items.HONEY_BOTTLE);
        AlchemyFurnaceRule.StartResult res = rule.startBatch(candidate, isBackRedstoneLocked(), true, usedHoneyBottle);
        if (res == AlchemyFurnaceRule.StartResult.STARTED) {
            consumeInputsForRecipe(candidate);
            lastOutputRecipeId = candidate.id();
            consumeQueuedFuelIfNeeded();
            if (player != null) {
                player.displayClientMessage(Component.translatable("message.shanhe.alchemy_furnace.started", candidate.requiredTemp()), true);
            }
            return true;
        }
        if (player != null) {
            if (res == AlchemyFurnaceRule.StartResult.REFUSED_TEMP_LIMIT) {
                player.displayClientMessage(
                        Component.translatable("message.shanhe.alchemy_furnace.refused_temp",
                                candidate.requiredTemp(), rule.maxSupportedTemp()),
                        true
                );
            } else if (res == AlchemyFurnaceRule.StartResult.REFUSED_BACK_REDSTONE) {
                player.displayClientMessage(Component.translatable("message.shanhe.alchemy_furnace.refused_locked"), true);
            }
        }
        return false;
    }

    @Nullable
    public AlchemyRecipeDef detectReadyRecipe() {
        // Check from highest recipe down so specific recipes match first
        for (AlchemyRecipeDef def : new AlchemyRecipeDef[]{
                AlchemyRecipeDef.NINGYING_DEW,
                AlchemyRecipeDef.QUENCH_BODY_ELIXIR,
                AlchemyRecipeDef.FOUNDATION_AUX_PILL,
                AlchemyRecipeDef.HUILING_POWDER,
                AlchemyRecipeDef.NUANXI_POWDER
        }) {
            if (hasInputsFor(def)) {
                return def;
            }
        }
        return null;
    }

    private boolean hasInputsFor(AlchemyRecipeDef def) {
        ItemStack herb = inputs.getStackInSlot(SLOT_MAIN_HERB);
        ItemStack flower = inputs.getStackInSlot(SLOT_AUX_FLOWER);
        ItemStack liquid = inputs.getStackInSlot(SLOT_LIQUID);
        if (def.driedXisuiCost() > 0 && (!herb.is(ShanheItems.DRIED_XISUI_HERB.get()) || herb.getCount() < def.driedXisuiCost())) {
            return false;
        }
        if (def.driedNingluCost() > 0 && (!flower.is(ShanheItems.DRIED_NINGLU_FLOWER.get()) || flower.getCount() < def.driedNingluCost())) {
            return false;
        }
        if (def.requiresLiquid()) {
            if (def.requiresSpiritSpringWater()) {
                if (!isItemId(liquid, "shanhe:spirit_spring_water_bottle")) {
                    return false;
                }
            } else {
                if (!isWaterBottle(liquid)) {
                    return false;
                }
            }
        }
        if (def.spiritGrainCost() > 0) {
            ItemStack grain = inputs.getStackInSlot(SLOT_EXTRA_GRAIN);
            if (!grain.is(ShanheItems.SPIRIT_GRAIN.get()) || grain.getCount() < def.spiritGrainCost()) {
                return false;
            }
            boolean needsSweet = def.requiresTwoFullStones() || def == AlchemyRecipeDef.QUENCH_BODY_ELIXIR;
            if (needsSweet) {
                ItemStack honeyOrBerries = inputs.getStackInSlot(SLOT_EXTRA_HONEY);
                boolean hasHoney = honeyOrBerries.is(Items.HONEY_BOTTLE) && honeyOrBerries.getCount() >= 1;
                boolean hasBerries = honeyOrBerries.is(Items.SWEET_BERRIES) && honeyOrBerries.getCount() >= 2;
                if (!hasHoney && !hasBerries) {
                    return false;
                }
            }
            if (def.requiresTwoFullStones()) {
                if (!isFullLowSpiritStone(inputs.getStackInSlot(SLOT_STONE_1))
                        || !isFullLowSpiritStone(inputs.getStackInSlot(SLOT_STONE_2))) {
                    return false;
                }
            }
        }
        return true;
    }

    private void consumeInputsForRecipe(AlchemyRecipeDef def) {
        if (def.driedXisuiCost() > 0) {
            inputs.extractItem(SLOT_MAIN_HERB, def.driedXisuiCost(), false);
        }
        if (def.driedNingluCost() > 0) {
            inputs.extractItem(SLOT_AUX_FLOWER, def.driedNingluCost(), false);
        }
        if (def.requiresLiquid()) {
            inputs.extractItem(SLOT_LIQUID, 1, false);
        }
        if (def.spiritGrainCost() > 0) {
            inputs.extractItem(SLOT_EXTRA_GRAIN, def.spiritGrainCost(), false);
            boolean needsSweet = def.requiresTwoFullStones() || def == AlchemyRecipeDef.QUENCH_BODY_ELIXIR;
            if (needsSweet) {
                ItemStack honeyOrBerries = inputs.getStackInSlot(SLOT_EXTRA_HONEY);
                int sweetCost = honeyOrBerries.is(Items.SWEET_BERRIES) ? 2 : 1;
                inputs.extractItem(SLOT_EXTRA_HONEY, sweetCost, false);
            }
            if (def.requiresTwoFullStones()) {
                inputs.extractItem(SLOT_STONE_1, 1, false);
                inputs.extractItem(SLOT_STONE_2, 1, false);
            }
        }
    }

    private static int classifyInputSlot(ItemStack stack) {
        if (stack.is(ShanheItems.DRIED_XISUI_HERB.get())) return SLOT_MAIN_HERB;
        if (stack.is(ShanheItems.DRIED_NINGLU_FLOWER.get())) return SLOT_AUX_FLOWER;
        if (isWaterBottle(stack) || isItemId(stack, "shanhe:spirit_spring_water_bottle")) return SLOT_LIQUID;
        if (stack.is(ShanheItems.SPIRIT_GRAIN.get())) return SLOT_EXTRA_GRAIN;
        if (stack.is(Items.HONEY_BOTTLE) || stack.is(Items.SWEET_BERRIES)) return SLOT_EXTRA_HONEY;
        if (isFullLowSpiritStone(stack)) {
            return SLOT_STONE_1;
        }
        ResourceLocation key = ForgeRegistries.ITEMS.getKey(stack.getItem());
        if (key != null && FuelHeatValues.lookup(key.toString()) != null) {
            return SLOT_FUEL;
        }
        return -1;
    }

    private static boolean isWaterBottle(ItemStack stack) {
        return stack.is(Items.POTION) && PotionUtils.getPotion(stack) == Potions.WATER;
    }

    private static boolean isItemId(ItemStack stack, String id) {
        if (stack.isEmpty()) return false;
        ResourceLocation key = ForgeRegistries.ITEMS.getKey(stack.getItem());
        return key != null && id.equals(key.toString());
    }

    private static boolean isFullLowSpiritStone(ItemStack stack) {
        if (!isItemId(stack, "shanhe:low_spirit_stone")) return false;
        return SpiritStoneRule.isFull(LowSpiritStoneItem.getQi(stack));
    }

    private static ItemStack createProductStack(String recipeId, int count) {
        if (AlchemyRecipeDef.NUANXI_POWDER.id().equals(recipeId)) {
            return new ItemStack(ShanheItems.NUANXI_POWDER.get(), count);
        }
        ResourceLocation loc = new ResourceLocation("shanhe", recipeId);
        var item = ForgeRegistries.ITEMS.getValue(loc);
        return item == null ? ItemStack.EMPTY : new ItemStack(item, count);
    }

    public void syncBlockState() {
        if (level == null || level.isClientSide) {
            return;
        }
        BlockState current = getBlockState();
        if (!(current.getBlock() instanceof AlchemyFurnaceBlock)) {
            return;
        }
        int temp = rule.currentTemp();
        int heatBand = temp <= 0 ? 0 : (temp <= 3 ? 1 : (temp <= 7 ? 2 : (temp <= 11 ? 3 : (temp <= 14 ? 4 : 5))));
        BlockState updated = current
                .setValue(AlchemyFurnaceBlock.TIER, rule.furnaceTier())
                .setValue(AlchemyFurnaceBlock.HEAT_BAND, heatBand);
        if (!updated.equals(current)) {
            level.setBlock(worldPosition, updated, 3);
        } else {
            level.updateNeighbourForOutputSignal(worldPosition, current.getBlock());
        }
    }

    private void giveOrDrop(ServerPlayer player, ItemStack stack) {
        if (stack.isEmpty()) return;
        if (!player.getInventory().add(stack)) {
            player.drop(stack, false);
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
        @Override public int getSlots() { return 2; }
        @Nonnull @Override public ItemStack getStackInSlot(int slot) {
            return slot == 0 ? inputs.getStackInSlot(SLOT_MAIN_HERB) : inputs.getStackInSlot(SLOT_EXTRA_GRAIN);
        }
        @Nonnull @Override public ItemStack insertItem(int slot, @Nonnull ItemStack stack, boolean simulate) {
            if (stack.is(ShanheItems.DRIED_XISUI_HERB.get())) {
                ItemStack res = inputs.insertItem(SLOT_MAIN_HERB, stack, simulate);
                if (!simulate) { hopperFed = true; setChanged(); }
                return res;
            }
            if (stack.is(ShanheItems.SPIRIT_GRAIN.get())) {
                ItemStack res = inputs.insertItem(SLOT_EXTRA_GRAIN, stack, simulate);
                if (!simulate) { hopperFed = true; setChanged(); }
                return res;
            }
            return stack;
        }
        @Nonnull @Override public ItemStack extractItem(int slot, int amount, boolean simulate) { return ItemStack.EMPTY; }
        @Override public int getSlotLimit(int slot) { return 64; }
        @Override public boolean isItemValid(int slot, @Nonnull ItemStack stack) {
            return stack.is(ShanheItems.DRIED_XISUI_HERB.get()) || stack.is(ShanheItems.SPIRIT_GRAIN.get());
        }
    }

    private final class SideHandler implements IItemHandler {
        @Override public int getSlots() { return 5; }
        @Nonnull @Override public ItemStack getStackInSlot(int slot) {
            int mapped = switch (slot) {
                case 0 -> SLOT_AUX_FLOWER;
                case 1 -> SLOT_LIQUID;
                case 2 -> SLOT_FUEL;
                case 3 -> SLOT_EXTRA_HONEY;
                default -> SLOT_STONE_1;
            };
            return inputs.getStackInSlot(mapped);
        }
        @Nonnull @Override public ItemStack insertItem(int slot, @Nonnull ItemStack stack, boolean simulate) {
            int target = classifyInputSlot(stack);
            if (target == SLOT_AUX_FLOWER || target == SLOT_LIQUID || target == SLOT_FUEL || target == SLOT_EXTRA_HONEY) {
                ItemStack res = inputs.insertItem(target, stack, simulate);
                if (!simulate) { hopperFed = true; setChanged(); }
                return res;
            }
            if (target == SLOT_STONE_1) {
                ItemStack r1 = inputs.insertItem(SLOT_STONE_1, stack, simulate);
                if (r1.isEmpty()) { if (!simulate) { hopperFed = true; setChanged(); } return ItemStack.EMPTY; }
                ItemStack r2 = inputs.insertItem(SLOT_STONE_2, r1, simulate);
                if (!simulate) { hopperFed = true; setChanged(); }
                return r2;
            }
            return stack;
        }
        @Nonnull @Override public ItemStack extractItem(int slot, int amount, boolean simulate) { return ItemStack.EMPTY; }
        @Override public int getSlotLimit(int slot) { return 64; }
        @Override public boolean isItemValid(int slot, @Nonnull ItemStack stack) {
            int t = classifyInputSlot(stack);
            return t >= 0 && t != SLOT_MAIN_HERB && t != SLOT_EXTRA_GRAIN;
        }
    }

    private final class BottomHandler implements IItemHandler {
        @Override public int getSlots() { return 4; }
        @Nonnull @Override public ItemStack getStackInSlot(int slot) {
            if (!bottomHopperAuthorized) return ItemStack.EMPTY;
            return switch (slot) {
                case 0 -> rule.outputProductCount() > 0 && !lastOutputRecipeId.isEmpty()
                        ? createProductStack(lastOutputRecipeId, rule.outputProductCount()) : ItemStack.EMPTY;
                case 1 -> rule.outputBottleCount() > 0 ? new ItemStack(Items.GLASS_BOTTLE, rule.outputBottleCount()) : ItemStack.EMPTY;
                case 2 -> rule.outputReadyDregs() ? new ItemStack(ShanheItems.WASTE_PILL_DREGS.get(), 1) : ItemStack.EMPTY;
                default -> rule.outputEmptyShellCount() > 0 ? new ItemStack(ShanheItems.LOW_SPIRIT_STONE.get(), rule.outputEmptyShellCount()) : ItemStack.EMPTY;
            };
        }
        @Nonnull @Override public ItemStack insertItem(int slot, @Nonnull ItemStack stack, boolean simulate) { return stack; }
        @Nonnull @Override public ItemStack extractItem(int slot, int amount, boolean simulate) {
            if (!bottomHopperAuthorized || amount <= 0) return ItemStack.EMPTY;
            if (slot == 0 && rule.outputProductCount() > 0 && !lastOutputRecipeId.isEmpty()) {
                boolean wasDegraded = rule.outputDegraded();
                ItemStack out = createProductStack(lastOutputRecipeId, 1);
                if (wasDegraded && !out.isEmpty()) {
                    out.getOrCreateTag().putBoolean("degraded", true);
                }
                if (!simulate) {
                    accessPolicy.commitOutputOnce(worldPosition.asLong() + ":h:" + (++outputBatchSeq), "hopper:down");
                    rule.takeProduct();
                    syncBlockState();
                    setChanged();
                }
                return out;
            }
            if (slot == 1 && rule.outputBottleCount() > 0) {
                if (!simulate) { rule.takeBottle(); syncBlockState(); setChanged(); }
                return new ItemStack(Items.GLASS_BOTTLE, 1);
            }
            if (slot == 2 && rule.outputReadyDregs()) {
                if (!simulate) { rule.takeDregs(); syncBlockState(); setChanged(); }
                return new ItemStack(ShanheItems.WASTE_PILL_DREGS.get(), 1);
            }
            if (slot == 3 && rule.outputEmptyShellCount() > 0) {
                if (!simulate) { rule.takeEmptyShell(); syncBlockState(); setChanged(); }
                return new ItemStack(ShanheItems.LOW_SPIRIT_STONE.get(), 1);
            }
            return ItemStack.EMPTY;
        }
        @Override public int getSlotLimit(int slot) { return 4; }
        @Override public boolean isItemValid(int slot, @Nonnull ItemStack stack) { return false; }
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.put("inputs", inputs.serializeNBT());
        tag.putInt("comp_mode", comparatorMode);
        tag.putString("last_output_recipe", lastOutputRecipeId);
        tag.putBoolean("bottom_auth", bottomHopperAuthorized);

        AlchemyFurnaceRule.Snapshot s = rule.toSnapshot();
        tag.putString("state", s.state().name());
        tag.putString("active_recipe", s.activeRecipeId());
        tag.putInt("tier", s.furnaceTier());
        tag.putInt("damper", s.damperTargetTemp());
        tag.putInt("temp", s.currentTemp());
        tag.putInt("heat", s.remainingHeat());
        tag.putInt("progress", s.roundProgress());
        tag.putInt("warm_hold", s.warmHoldUsedRounds());
        tag.putInt("overheat", s.overheatRounds());
        tag.putBoolean("rewarm", s.needRewarmFee());
        tag.putInt("exp", s.experienceCount());
        tag.putBoolean("out_prod", s.outputReadyProduct());
        tag.putBoolean("out_bottle", s.outputReadyBottle());
        tag.putBoolean("out_dregs", s.outputReadyDregs());
        tag.putInt("out_prod_cnt", s.outputProductCount());
        tag.putInt("out_bottle_cnt", s.outputBottleCount());
        tag.putInt("out_shell_cnt", s.outputEmptyShellCount());
        tag.putBoolean("active_honey", s.activeUsedHoneyBottle());
        tag.putBoolean("out_degraded", rule.outputDegraded());
        tag.putInt("extra_grace", rule.extraOverheatGrace());
        tag.putInt("cold_loss", rule.coldLossRounds());
        tag.putInt("idle_cool", rule.idleCoolCounter());
        tag.putLong("output_batch_seq", outputBatchSeq);

        FurnaceAccessPolicy.Snapshot ps = accessPolicy.toSnapshot();
        tag.putString("owner_id", ps.ownerId());
        tag.putString("designated_owner", ps.designatedOutputOwnerId());
        ListTag grantsList = new ListTag();
        for (var entry : ps.visitorGrants().entrySet()) {
            CompoundTag gTag = new CompoundTag();
            gTag.putString("visitor", entry.getKey());
            int mask = 0;
            for (FurnaceAccessPolicy.Permission perm : entry.getValue()) {
                mask |= (1 << perm.ordinal());
            }
            gTag.putInt("mask", mask);
            grantsList.add(gTag);
        }
        tag.put("visitor_grants", grantsList);
        ListTag recList = new ListTag();
        for (String r : ps.committedReceipts()) {
            recList.add(StringTag.valueOf(r));
        }
        tag.put("committed_receipts", recList);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        if (tag.contains("inputs")) inputs.deserializeNBT(tag.getCompound("inputs"));
        comparatorMode = tag.getInt("comp_mode");
        lastOutputRecipeId = tag.getString("last_output_recipe");
        bottomHopperAuthorized = tag.getBoolean("bottom_auth");

        AlchemyFurnaceRule.State st = AlchemyFurnaceRule.State.IDLE;
        if (tag.contains("state")) {
            try { st = AlchemyFurnaceRule.State.valueOf(tag.getString("state")); } catch (IllegalArgumentException ignored) {}
        }
        int prodCnt = tag.contains("out_prod_cnt") ? tag.getInt("out_prod_cnt") : (tag.getBoolean("out_prod") ? 1 : 0);
        int bottleCnt = tag.contains("out_bottle_cnt") ? tag.getInt("out_bottle_cnt") : (tag.getBoolean("out_bottle") ? 1 : 0);
        int shellCnt = tag.getInt("out_shell_cnt");
        this.rule = AlchemyFurnaceRule.fromSnapshot(new AlchemyFurnaceRule.Snapshot(
                st,
                tag.getString("active_recipe"),
                tag.getInt("tier"),
                tag.getInt("damper"),
                tag.getInt("temp"),
                tag.getInt("heat"),
                tag.getInt("progress"),
                tag.getInt("warm_hold"),
                tag.getInt("overheat"),
                tag.getBoolean("rewarm"),
                tag.getInt("exp"),
                prodCnt > 0,
                bottleCnt > 0,
                tag.getBoolean("out_dregs"),
                prodCnt,
                bottleCnt,
                shellCnt,
                tag.getBoolean("active_honey")
        ));
        this.rule.restoreDegradedFlag(tag.getBoolean("out_degraded"));
        this.rule.setExtraOverheatGrace(tag.getInt("extra_grace"));
        this.rule.restoreThermalCounters(tag.getInt("cold_loss"), tag.getInt("idle_cool"));
        this.outputBatchSeq = tag.getLong("output_batch_seq");

        Map<String, EnumSet<FurnaceAccessPolicy.Permission>> grants = new HashMap<>();
        ListTag grantsList = tag.getList("visitor_grants", Tag.TAG_COMPOUND);
        for (int i = 0; i < grantsList.size(); i++) {
            CompoundTag gTag = grantsList.getCompound(i);
            int mask = gTag.getInt("mask");
            EnumSet<FurnaceAccessPolicy.Permission> set = EnumSet.noneOf(FurnaceAccessPolicy.Permission.class);
            for (FurnaceAccessPolicy.Permission p : FurnaceAccessPolicy.Permission.values()) {
                if ((mask & (1 << p.ordinal())) != 0) set.add(p);
            }
            if (!set.isEmpty()) grants.put(gTag.getString("visitor"), set);
        }
        Set<String> receipts = new HashSet<>();
        ListTag recList = tag.getList("committed_receipts", Tag.TAG_STRING);
        for (int i = 0; i < recList.size(); i++) {
            receipts.add(recList.getString(i));
        }
        this.accessPolicy = FurnaceAccessPolicy.fromSnapshot(new FurnaceAccessPolicy.Snapshot(
                tag.getString("owner_id"),
                tag.getString("designated_owner"),
                grants,
                receipts
        ));
    }
}
