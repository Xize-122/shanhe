package io.github.xize122.shanhe.content.blockentity;

import io.github.xize122.shanhe.content.block.SpiritCropBlock;
import io.github.xize122.shanhe.content.worlddata.EarthQiSavedData;
import io.github.xize122.shanhe.platform.registry.ShanheBlockEntities;
import io.github.xize122.shanhe.rules.profession.PuppetWorkbenchRule;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Containers;
import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShearsItem;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public final class PuppetWorkbenchBlockEntity extends BlockEntity {
    private final PuppetWorkbenchRule rule = new PuppetWorkbenchRule(0);
    private ItemStack loadedTool = ItemStack.EMPTY;
    private boolean armed = false;

    public PuppetWorkbenchBlockEntity(BlockPos pos, BlockState state) {
        super(ShanheBlockEntities.PUPPET_WORKBENCH.get(), pos, state);
    }

    public PuppetWorkbenchRule rule() { return rule; }
    public ItemStack loadedTool() { return loadedTool; }

    @Override
    public void onLoad() {
        super.onLoad();
        if (level instanceof ServerLevel sl) {
            EarthQiSavedData.get(sl).registerPuppetBench(worldPosition);
        }
    }

    @Override
    public void setRemoved() {
        if (level instanceof ServerLevel sl) {
            EarthQiSavedData.get(sl).unregisterPuppetBench(worldPosition);
        }
        super.setRemoved();
    }

    public void interact(ServerPlayer player, ItemStack held) {
        if (loadedTool.isEmpty() && (held.getItem() instanceof DiggerItem || held.getItem() instanceof ShearsItem)) {
            loadedTool = held.copyWithCount(1);
            rule.setToolDurability(Math.max(0, loadedTool.getMaxDamage() - loadedTool.getDamageValue()));
            armed = true;
            if (!player.getAbilities().instabuild) {
                held.shrink(1);
            }
            setChanged();
            player.displayClientMessage(Component.translatable("message.shanhe.puppet_workbench.tool_loaded",
                    rule.toolDurability()), true);
            return;
        }
        if (player.isShiftKeyDown() && !loadedTool.isEmpty()) {
            armed = !armed;
            setChanged();
            player.displayClientMessage(Component.translatable("message.shanhe.puppet_workbench.armed",
                    armed ? 1 : 0), true);
            return;
        }
        if (held.isEmpty() && !loadedTool.isEmpty()) {
            ItemStack out = loadedTool.copy();
            loadedTool = ItemStack.EMPTY;
            armed = false;
            rule.setToolDurability(0);
            if (!player.getInventory().add(out)) player.drop(out, false);
            setChanged();
            player.displayClientMessage(Component.translatable("message.shanhe.puppet_workbench.tool_removed"), true);
            return;
        }
        player.displayClientMessage(Component.translatable("message.shanhe.puppet_workbench.status",
                rule.toolDurability(), rule.completedOps(), rule.isHalted() ? 1 : 0), true);
    }

    public void stepAutomatedHarvest(ServerLevel sl) {
        if (!armed || loadedTool.isEmpty()) return;
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                for (int dy = -1; dy <= 1; dy++) {
                    BlockPos target = worldPosition.offset(dx, dy, dz);
                    if (!sl.shouldTickBlocksAt(target)) continue;
                    BlockState st = sl.getBlockState(target);
                    if (st.getBlock() instanceof CropBlock crop && crop.isMaxAge(st)) {
                        boolean pathClear = sl.getBlockState(worldPosition.above()).isAir()
                                || !sl.getBlockState(worldPosition.above()).blocksMotion();
                        PuppetWorkbenchRule.WorkStatus status = rule.stepWork(
                                sl.shouldTickBlocksAt(worldPosition), true, pathClear);
                        if (status == PuppetWorkbenchRule.WorkStatus.EXECUTED) {
                            loadedTool.setDamageValue(loadedTool.getDamageValue() + 1);
                            if (loadedTool.getDamageValue() >= loadedTool.getMaxDamage()) {
                                loadedTool = ItemStack.EMPTY;
                                armed = false;
                                rule.setToolDurability(0);
                            }
                            if (crop instanceof SpiritCropBlock sc) {
                                sl.setBlock(target, sc.getStateForAge(0), 3);
                                Containers.dropItemStack(sl, worldPosition.getX() + 0.5, worldPosition.getY() + 1.0, worldPosition.getZ() + 0.5, sc.createHarvestDrop());
                            } else {
                                sl.setBlock(target, crop.getStateForAge(0), 3);
                                for (ItemStack drop : net.minecraft.world.level.block.Block.getDrops(st, sl, target, null)) {
                                    Containers.dropItemStack(sl, worldPosition.getX() + 0.5, worldPosition.getY() + 1.0, worldPosition.getZ() + 0.5, drop);
                                }
                            }
                            setChanged();
                        }
                        return;
                    }
                }
            }
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("toolDurability", rule.toolDurability());
        tag.putInt("completedOps", rule.completedOps());
        tag.putBoolean("halted", rule.isHalted());
        tag.putBoolean("armed", armed);
        if (!loadedTool.isEmpty()) {
            tag.put("loaded_tool", loadedTool.save(new CompoundTag()));
        }
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        rule.load(tag.getInt("toolDurability"), tag.getInt("completedOps"), tag.getBoolean("halted"));
        armed = tag.getBoolean("armed");
        loadedTool = tag.contains("loaded_tool") ? ItemStack.of(tag.getCompound("loaded_tool")) : ItemStack.EMPTY;
    }
}
