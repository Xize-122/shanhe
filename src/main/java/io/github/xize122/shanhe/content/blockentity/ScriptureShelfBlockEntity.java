package io.github.xize122.shanhe.content.blockentity;

import io.github.xize122.shanhe.content.capability.CultivationProvider;
import io.github.xize122.shanhe.content.item.BlankJadeSlipItem;
import io.github.xize122.shanhe.platform.network.ShanheNetwork;
import io.github.xize122.shanhe.platform.network.SyncCultivationPacket;
import io.github.xize122.shanhe.platform.registry.ShanheBlockEntities;
import io.github.xize122.shanhe.rules.profession.ScriptureShelfRule;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public final class ScriptureShelfBlockEntity extends BlockEntity {
    private final ScriptureShelfRule rule = new ScriptureShelfRule();
    private final ItemStack[] slipStacks = new ItemStack[ScriptureShelfRule.MAX_SLOTS];

    public ScriptureShelfBlockEntity(BlockPos pos, BlockState state) {
        super(ShanheBlockEntities.SCRIPTURE_SHELF.get(), pos, state);
        for (int i = 0; i < slipStacks.length; i++) {
            slipStacks[i] = ItemStack.EMPTY;
        }
    }

    public ScriptureShelfRule rule() { return rule; }

    public void interact(ServerPlayer player, ItemStack held) {
        String actorId = player.getUUID().toString();
        if (rule.ownerId().isEmpty()) {
            rule.setOwnerId(actorId);
            setChanged();
        }
        // Holding jade slip: recorded slip -> insert (owner); blank slip -> READ_COPY for 10 personal qi (any visitor!)
        if (held.getItem() instanceof BlankJadeSlipItem) {
            boolean isRecorded = !BlankJadeSlipItem.readRoute(held).isEmpty();
            if (isRecorded) {
                if (!rule.ownerId().equals(actorId)) {
                    player.displayClientMessage(Component.translatable("message.shanhe.scripture_shelf.owner_only"), true);
                    return;
                }
                for (int i = 0; i < ScriptureShelfRule.MAX_SLOTS; i++) {
                    if (slipStacks[i].isEmpty()) {
                        slipStacks[i] = held.copyWithCount(1);
                        rule.placeSlip(i, "Slip#" + (i + 1));
                        if (!player.getAbilities().instabuild) held.shrink(1);
                        syncSignal();
                        player.displayClientMessage(Component.translatable("message.shanhe.scripture_shelf.placed",
                                rule.occupiedCount(), ScriptureShelfRule.MAX_SLOTS), true);
                        return;
                    }
                }
                player.displayClientMessage(Component.translatable("message.shanhe.scripture_shelf.full"), true);
                return;
            } else {
                int srcSlot = findLastOccupiedSlot();
                if (srcSlot >= 0) {
                    player.getCapability(CultivationProvider.CAPABILITY).ifPresent(cap -> {
                        ScriptureShelfRule.AccessResult res = rule.requestAccess(
                                actorId, false, srcSlot, ScriptureShelfRule.ShelfAction.READ_COPY, cap.ledger().personalQi());
                        if (res == ScriptureShelfRule.AccessResult.GRANTED_READ_COPY) {
                            cap.ledger().setPersonalQi(cap.ledger().personalQi() - ScriptureShelfRule.READ_COPY_QI);
                            CompoundTag srcTag = slipStacks[srcSlot].getTag();
                            if (srcTag != null) {
                                CompoundTag copyTag = srcTag.copy();
                                copyTag.putBoolean("copied_no_owner_perm", true);
                                held.setTag(copyTag);
                            }
                            ShanheNetwork.sendToPlayer(player, new SyncCultivationPacket(cap.ledger().toSnapshot()));
                            player.displayClientMessage(Component.translatable("message.shanhe.scripture_shelf.copied",
                                    ScriptureShelfRule.READ_COPY_QI), true);
                        } else {
                            player.displayClientMessage(Component.translatable("message.shanhe.scripture_shelf.copy_failed", res.name()), true);
                        }
                    });
                    return;
                }
            }
        }
        // Empty hand: attempt TAKE_ORIGINAL (owner only)
        if (held.isEmpty()) {
            int last = findLastOccupiedSlot();
            if (last >= 0) {
                ScriptureShelfRule.AccessResult res = rule.requestAccess(actorId, false, last, ScriptureShelfRule.ShelfAction.TAKE_ORIGINAL, ScriptureShelfRule.READ_COPY_QI);
                if (res == ScriptureShelfRule.AccessResult.GRANTED_TAKE_ORIGINAL) {
                    rule.takeOriginal(actorId, false, last);
                    ItemStack out = slipStacks[last];
                    slipStacks[last] = ItemStack.EMPTY;
                    if (!out.isEmpty() && !player.getInventory().add(out)) {
                        player.drop(out, false);
                    }
                    syncSignal();
                    player.displayClientMessage(Component.translatable("message.shanhe.scripture_shelf.taken",
                            rule.occupiedCount(), ScriptureShelfRule.MAX_SLOTS), true);
                } else {
                    player.displayClientMessage(Component.translatable("message.shanhe.scripture_shelf.owner_only"), true);
                }
                return;
            }
        }
        player.displayClientMessage(Component.translatable("message.shanhe.scripture_shelf.status",
                rule.occupiedCount(), ScriptureShelfRule.MAX_SLOTS), true);
    }

    private int findLastOccupiedSlot() {
        for (int i = ScriptureShelfRule.MAX_SLOTS - 1; i >= 0; i--) {
            if (!slipStacks[i].isEmpty()) return i;
        }
        return -1;
    }

    public void dropAllSlips() {
        if (level == null || level.isClientSide) return;
        for (int i = 0; i < slipStacks.length; i++) {
            if (!slipStacks[i].isEmpty()) {
                Containers.dropItemStack(level, worldPosition.getX() + 0.5, worldPosition.getY() + 0.5, worldPosition.getZ() + 0.5, slipStacks[i]);
                slipStacks[i] = ItemStack.EMPTY;
            }
        }
    }

    private void syncSignal() {
        setChanged();
        if (level != null && !level.isClientSide) {
            level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putString("ownerId", rule.ownerId());
        String[] slots = rule.snapshotSlots();
        for (int i = 0; i < slots.length; i++) {
            if (slots[i] != null) tag.putString("slot_" + i, slots[i]);
            if (!slipStacks[i].isEmpty()) tag.put("stack_" + i, slipStacks[i].save(new CompoundTag()));
        }
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        String[] loaded = new String[ScriptureShelfRule.MAX_SLOTS];
        for (int i = 0; i < loaded.length; i++) {
            if (tag.contains("slot_" + i)) loaded[i] = tag.getString("slot_" + i);
            slipStacks[i] = tag.contains("stack_" + i) ? ItemStack.of(tag.getCompound("stack_" + i)) : ItemStack.EMPTY;
        }
        rule.load(tag.getString("ownerId"), loaded);
    }
}
