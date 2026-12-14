package io.github.xize122.shanhe.content.blockentity;

import io.github.xize122.shanhe.content.block.SwordRackBlock;
import io.github.xize122.shanhe.content.item.PlainIronSwordItem;
import io.github.xize122.shanhe.content.worlddata.UniqueArtifactSavedData;
import io.github.xize122.shanhe.platform.registry.ShanheBlockEntities;
import io.github.xize122.shanhe.platform.registry.ShanheItems;
import io.github.xize122.shanhe.rules.sword.SwordRackRule;
import io.github.xize122.shanhe.rules.sword.UniqueArtifactLedger;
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

public final class SwordRackBlockEntity extends BlockEntity {
    private SwordRackRule rule = new SwordRackRule();
    private ItemStack storedSword = ItemStack.EMPTY;

    private final LazyOptional<IItemHandler> viewOnlyHandler = LazyOptional.of(ViewOnlyHandler::new);
    private final LazyOptional<IItemHandler> emptyBottomHandler = LazyOptional.of(EmptyBottomHandler::new);

    public SwordRackBlockEntity(BlockPos pos, BlockState state) {
        super(ShanheBlockEntities.SWORD_RACK.get(), pos, state);
    }

    public SwordRackRule rule() { return rule; }

    public void interact(ServerPlayer player, ItemStack held) {
        if (!(level instanceof ServerLevel sl)) {
            return;
        }
        UniqueArtifactSavedData artifactData = UniqueArtifactSavedData.get(sl);

        if (!rule.hasSword() && held.getItem() instanceof PlainIronSwordItem) {
            CompoundTag tag = held.getOrCreateTag();
            if (!tag.contains(PlainIronSwordItem.TAG_UID)) {
                UniqueArtifactLedger.ArtifactEntry created = artifactData.registerNew(player.getUUID().toString());
                if (created != null) {
                    PlainIronSwordItem.initUniqueTag(held, created.uid(), created.generation());
                }
            }
            String uid = tag.getString(PlainIronSwordItem.TAG_UID);
            int gen = tag.getInt(PlainIronSwordItem.TAG_GEN);
            UniqueArtifactLedger.ArtifactEntry next = artifactData.ledger().transition(
                    uid, gen, UniqueArtifactLedger.State.ON_RACK, "rack:" + worldPosition.asLong()
            );
            if (next == null) {
                player.displayClientMessage(Component.translatable("message.shanhe.sword_rack.stale_artifact"), true);
                return;
            }
            artifactData.markModified();
            tag.putInt(PlainIronSwordItem.TAG_GEN, next.generation());
            tag.putInt(PlainIronSwordItem.TAG_STATE, next.state().code());

            storedSword = held.copyWithCount(1);
            rule.placeSword(uid, next.generation(), player.getUUID().toString());
            if (!player.getAbilities().instabuild) {
                held.shrink(1);
            }
            syncBlockState();
            setChanged();
            player.displayClientMessage(Component.translatable("message.shanhe.sword_rack.placed", next.generation()), true);
            return;
        }

        if (rule.hasSword() && !rule.outOnPatrol() && held.isEmpty()) {
            String uid = rule.artifactUid();
            int gen = rule.generation();
            UniqueArtifactLedger.ArtifactEntry next = artifactData.ledger().transition(
                    uid, gen, UniqueArtifactLedger.State.IN_HAND, player.getUUID().toString()
            );
            if (next != null && !storedSword.isEmpty()) {
                artifactData.markModified();
                CompoundTag sTag = storedSword.getOrCreateTag();
                sTag.putInt(PlainIronSwordItem.TAG_GEN, next.generation());
                sTag.putInt(PlainIronSwordItem.TAG_STATE, next.state().code());
                ItemStack out = storedSword.copy();
                storedSword = ItemStack.EMPTY;
                rule.removeSword();
                if (!player.getInventory().add(out)) {
                    player.drop(out, false);
                }
                syncBlockState();
                setChanged();
                player.displayClientMessage(Component.translatable("message.shanhe.sword_rack.taken", next.generation()), true);
            }
            return;
        }

        player.displayClientMessage(
                Component.translatable("message.shanhe.sword_rack.status",
                        rule.comparatorOutput(), rule.qiBuffer()),
                true
        );
    }

    public void onTrueBlockRemoved() {
        if (level instanceof ServerLevel sl && rule.hasSword() && !rule.outOnPatrol() && !storedSword.isEmpty()) {
            UniqueArtifactSavedData artifactData = UniqueArtifactSavedData.get(sl);
            UniqueArtifactLedger.ArtifactEntry next = artifactData.ledger().transition(
                    rule.artifactUid(), rule.generation(), UniqueArtifactLedger.State.IN_HAND, "dropped"
            );
            if (next != null) {
                artifactData.markModified();
                storedSword.getOrCreateTag().putInt(PlainIronSwordItem.TAG_GEN, next.generation());
                storedSword.getOrCreateTag().putInt(PlainIronSwordItem.TAG_STATE, next.state().code());
                Containers.dropItemStack(sl, worldPosition.getX() + 0.5, worldPosition.getY() + 0.5, worldPosition.getZ() + 0.5, storedSword);
            }
            storedSword = ItemStack.EMPTY;
            rule.removeSword();
        }
    }

    public void syncBlockState() {
        if (level == null || level.isClientSide) return;
        BlockState current = getBlockState();
        if (!(current.getBlock() instanceof SwordRackBlock)) return;
        BlockState updated = current.setValue(SwordRackBlock.HAS_SWORD, rule.hasSword() && !rule.outOnPatrol());
        if (!updated.equals(current)) {
            level.setBlock(worldPosition, updated, 3);
        } else {
            level.updateNeighbourForOutputSignal(worldPosition, current.getBlock());
        }
    }

    @Override
    public void setRemoved() {
        viewOnlyHandler.invalidate();
        emptyBottomHandler.invalidate();
        super.setRemoved();
    }

    @Nonnull
    @Override
    public <T> LazyOptional<T> getCapability(@Nonnull Capability<T> cap, @Nullable Direction side) {
        if (cap == ForgeCapabilities.ITEM_HANDLER && side != null) {
            return side == Direction.DOWN ? emptyBottomHandler.cast() : viewOnlyHandler.cast();
        }
        return super.getCapability(cap, side);
    }

    private final class ViewOnlyHandler implements IItemHandler {
        @Override public int getSlots() { return 1; }
        @Nonnull @Override public ItemStack getStackInSlot(int slot) { return storedSword.copy(); }
        @Nonnull @Override public ItemStack insertItem(int slot, @Nonnull ItemStack stack, boolean simulate) { return stack; }
        @Nonnull @Override public ItemStack extractItem(int slot, int amount, boolean simulate) { return ItemStack.EMPTY; }
        @Override public int getSlotLimit(int slot) { return 1; }
        @Override public boolean isItemValid(int slot, @Nonnull ItemStack stack) { return false; }
    }

    private final class EmptyBottomHandler implements IItemHandler {
        @Override public int getSlots() { return 1; }
        @Nonnull @Override public ItemStack getStackInSlot(int slot) { return ItemStack.EMPTY; }
        @Nonnull @Override public ItemStack insertItem(int slot, @Nonnull ItemStack stack, boolean simulate) { return stack; }
        @Nonnull @Override public ItemStack extractItem(int slot, int amount, boolean simulate) { return ItemStack.EMPTY; }
        @Override public int getSlotLimit(int slot) { return 1; }
        @Override public boolean isItemValid(int slot, @Nonnull ItemStack stack) { return false; }
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        SwordRackRule.Snapshot s = rule.toSnapshot();
        tag.putBoolean("has_sword", s.hasSword());
        tag.putString("uid", s.artifactUid());
        tag.putInt("gen", s.generation());
        tag.putString("owner", s.ownerId());
        tag.putBoolean("patrol", s.outOnPatrol());
        tag.putInt("qi_buffer", s.qiBuffer());
        if (!storedSword.isEmpty()) {
            tag.put("sword_stack", storedSword.save(new CompoundTag()));
        }
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        rule = SwordRackRule.fromSnapshot(new SwordRackRule.Snapshot(
                tag.getBoolean("has_sword"),
                tag.getString("uid"),
                tag.getInt("gen"),
                tag.getString("owner"),
                tag.getBoolean("patrol"),
                tag.getInt("qi_buffer")
        ));
        storedSword = tag.contains("sword_stack") ? ItemStack.of(tag.getCompound("sword_stack")) : ItemStack.EMPTY;
        if (storedSword.isEmpty() && !rule.hasSword()) {
            storedSword = new ItemStack(ShanheItems.PLAIN_IRON_SWORD.get());
            storedSword.shrink(1);
        }
    }
}
