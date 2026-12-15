package io.github.xize122.shanhe.content.blockentity;

import io.github.xize122.shanhe.content.block.SpiritCropBlock;
import io.github.xize122.shanhe.content.worlddata.EarthQiSavedData;
import io.github.xize122.shanhe.platform.registry.ShanheBlockEntities;
import io.github.xize122.shanhe.rules.profession.FacilityAccessRule;
import io.github.xize122.shanhe.rules.profession.PuppetWorkbenchRule;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShearsItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.LinkedHashSet;
import java.util.Set;

public final class PuppetWorkbenchBlockEntity extends BlockEntity {
    private final PuppetWorkbenchRule rule = new PuppetWorkbenchRule(0);
    private FacilityAccessRule access = new FacilityAccessRule();
    private ItemStack loadedTool = ItemStack.EMPTY;
    private boolean armed = false;

    public PuppetWorkbenchBlockEntity(BlockPos pos, BlockState state) {
        super(ShanheBlockEntities.PUPPET_WORKBENCH.get(), pos, state);
    }

    public PuppetWorkbenchRule rule() { return rule; }
    public FacilityAccessRule access() { return access; }
    public ItemStack loadedTool() { return loadedTool; }
    public boolean armed() { return armed; }

    public int comparatorOutput() {
        if (rule.isHalted()) {
            return 15;
        }
        return (armed && !loadedTool.isEmpty()) ? 12 : 0;
    }

    public void syncSignal() {
        setChanged();
        if (level != null && !level.isClientSide) {
            level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
        }
    }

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
        String actorId = player.getUUID().toString();
        access.bindOwner(actorId);
        if (!access.canUse(actorId)) {
            player.displayClientMessage(Component.translatable("message.shanhe.puppet_workbench.no_permission"), true);
            return;
        }
        if (loadedTool.isEmpty() && (held.getItem() instanceof DiggerItem || held.getItem() instanceof ShearsItem)) {
            loadedTool = held.copyWithCount(1);
            rule.setToolDurability(Math.max(0, loadedTool.getMaxDamage() - loadedTool.getDamageValue()));
            armed = true;
            if (!player.getAbilities().instabuild) {
                held.shrink(1);
            }
            syncSignal();
            player.displayClientMessage(Component.translatable("message.shanhe.puppet_workbench.tool_loaded",
                    rule.toolDurability()), true);
            return;
        }
        if (player.isShiftKeyDown() && !loadedTool.isEmpty()) {
            armed = !armed;
            if (!armed) {
                rule.setToolDurability(rule.toolDurability());
            }
            syncSignal();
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
            syncSignal();
            player.displayClientMessage(Component.translatable("message.shanhe.puppet_workbench.tool_removed"), true);
            return;
        }
        player.displayClientMessage(Component.translatable("message.shanhe.puppet_workbench.status",
                rule.toolDurability(), rule.completedOps(), rule.isHalted() ? 1 : 0), true);
    }

    public void stepAutomatedHarvest(ServerLevel sl) {
        if (!armed) return;
        boolean wasHalted = rule.isHalted();
        boolean chunkLoaded = sl.shouldTickBlocksAt(worldPosition);
        if (loadedTool.isEmpty()) {
            rule.stepWork(chunkLoaded, access.isWorkAuthorized(), true);
            notifyHaltIfChanged(sl, wasHalted);
            return;
        }
        if (!access.isWorkAuthorized()) {
            rule.stepWork(chunkLoaded, false, true);
            notifyHaltIfChanged(sl, wasHalted);
            return;
        }
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                for (int dy = -1; dy <= 1; dy++) {
                    BlockPos target = worldPosition.offset(dx, dy, dz);
                    if (!sl.shouldTickBlocksAt(target)) continue;
                    BlockState st = sl.getBlockState(target);
                    if (st.getBlock() instanceof CropBlock crop && crop.isMaxAge(st)) {
                        boolean pathClear = isPathClearTo(sl, target);
                        PuppetWorkbenchRule.WorkStatus status = rule.stepWork(
                                chunkLoaded, access.isWorkAuthorized(), pathClear);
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
                                for (ItemStack drop : Block.getDrops(st, sl, target, null)) {
                                    Containers.dropItemStack(sl, worldPosition.getX() + 0.5, worldPosition.getY() + 1.0, worldPosition.getZ() + 0.5, drop);
                                }
                            }
                            syncSignal();
                        } else {
                            notifyHaltIfChanged(sl, wasHalted);
                        }
                        return;
                    }
                }
            }
        }
    }

    private void notifyHaltIfChanged(ServerLevel sl, boolean wasHalted) {
        if (rule.isHalted() != wasHalted) {
            if (rule.isHalted()) {
                sl.playSound(null, worldPosition, SoundEvents.NOTE_BLOCK_BELL.get(), SoundSource.BLOCKS, 0.4f, 0.9f);
            }
            syncSignal();
        }
    }

    private boolean isPathClearTo(ServerLevel sl, BlockPos target) {
        BlockPos above = worldPosition.above();
        if (!sl.getBlockState(above).isAir() && sl.getBlockState(above).blocksMotion()) {
            return false;
        }
        double dx = target.getX() - worldPosition.getX();
        double dy = target.getY() - worldPosition.getY();
        double dz = target.getZ() - worldPosition.getZ();
        int steps = Math.max(2, (int) Math.ceil(Math.sqrt(dx * dx + dy * dy + dz * dz) * 2.0));
        for (int i = 1; i < steps; i++) {
            double t = i / (double) steps;
            BlockPos sample = BlockPos.containing(
                    worldPosition.getX() + 0.5 + dx * t,
                    worldPosition.getY() + 1.0 + dy * t,
                    worldPosition.getZ() + 0.5 + dz * t);
            if (sample.equals(worldPosition) || sample.equals(above) || sample.equals(target)) {
                continue;
            }
            if (!sl.shouldTickBlocksAt(sample)) {
                return false;
            }
            BlockState st = sl.getBlockState(sample);
            if (!(st.getBlock() instanceof CropBlock) && !st.getCollisionShape(sl, sample).isEmpty()) {
                return false;
            }
        }
        return true;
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

        FacilityAccessRule.Snapshot s = access.toSnapshot();
        tag.putString("owner_id", s.ownerId());
        tag.putBoolean("public_access", s.publicAccess());
        tag.putBoolean("authority_enabled", s.authorityEnabled());
        ListTag allowed = new ListTag();
        for (String p : s.allowedPlayers()) {
            allowed.add(StringTag.valueOf(p));
        }
        tag.put("allowed_operators", allowed);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        rule.load(tag.getInt("toolDurability"), tag.getInt("completedOps"), tag.getBoolean("halted"));
        armed = tag.getBoolean("armed");
        loadedTool = tag.contains("loaded_tool") ? ItemStack.of(tag.getCompound("loaded_tool")) : ItemStack.EMPTY;

        Set<String> allowed = new LinkedHashSet<>();
        ListTag list = tag.getList("allowed_operators", Tag.TAG_STRING);
        for (int i = 0; i < list.size(); i++) {
            allowed.add(list.getString(i));
        }
        boolean auth = !tag.contains("authority_enabled") || tag.getBoolean("authority_enabled");
        access = FacilityAccessRule.fromSnapshot(new FacilityAccessRule.Snapshot(
                tag.getString("owner_id"),
                tag.getBoolean("public_access"),
                auth,
                allowed
        ));
    }
}
