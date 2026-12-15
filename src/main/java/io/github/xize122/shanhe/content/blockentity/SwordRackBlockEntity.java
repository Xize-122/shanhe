package io.github.xize122.shanhe.content.blockentity;

import io.github.xize122.shanhe.api.ShanheConstants;
import io.github.xize122.shanhe.content.block.SpiritCropBlock;
import io.github.xize122.shanhe.content.block.SwordRackBlock;
import io.github.xize122.shanhe.content.capability.CultivationProvider;
import io.github.xize122.shanhe.content.item.BlankJadeSlipItem;
import io.github.xize122.shanhe.content.item.LowSpiritStoneItem;
import io.github.xize122.shanhe.content.item.PlainIronSwordItem;
import io.github.xize122.shanhe.content.worlddata.EarthQiSavedData;
import io.github.xize122.shanhe.content.worlddata.UniqueArtifactSavedData;
import io.github.xize122.shanhe.platform.registry.ShanheBlockEntities;
import io.github.xize122.shanhe.rules.qi.Realm;
import io.github.xize122.shanhe.rules.sword.SwordPathRule;
import io.github.xize122.shanhe.rules.sword.SwordPatrolSessionRule;
import io.github.xize122.shanhe.rules.sword.SwordRackRule;
import io.github.xize122.shanhe.rules.sword.UniqueArtifactLedger;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public final class SwordRackBlockEntity extends BlockEntity {
    private SwordRackRule rule = new SwordRackRule();
    private SwordPatrolSessionRule session = new SwordPatrolSessionRule();
    private ItemStack storedSword = ItemStack.EMPTY;

    private final LazyOptional<IItemHandler> viewOnlyHandler = LazyOptional.of(ViewOnlyHandler::new);
    private final LazyOptional<IItemHandler> emptyBottomHandler = LazyOptional.of(EmptyBottomHandler::new);

    public SwordRackBlockEntity(BlockPos pos, BlockState state) {
        super(ShanheBlockEntities.SWORD_RACK.get(), pos, state);
    }

    public SwordRackRule rule() { return rule; }
    public SwordPatrolSessionRule session() { return session; }

    @Override
    public void onLoad() {
        super.onLoad();
        if (level instanceof ServerLevel sl) {
            EarthQiSavedData.get(sl).registerSwordRack(worldPosition);
        }
    }

    @Override
    public void setRemoved() {
        if (level instanceof ServerLevel sl) {
            EarthQiSavedData.get(sl).unregisterSwordRack(worldPosition);
        }
        viewOnlyHandler.invalidate();
        emptyBottomHandler.invalidate();
        super.setRemoved();
    }

    public void bindOwnerFromPlayer(ServerPlayer player) {
        Realm realm = player.getCapability(CultivationProvider.CAPABILITY)
                .map(cap -> cap.ledger().realm())
                .orElse(Realm.MORTAL);
        session.bindOwner(player.getUUID().toString(), realm);
        setChanged();
    }

    public void interact(ServerPlayer player, ItemStack held) {
        if (!(level instanceof ServerLevel sl)) {
            return;
        }
        String actorId = player.getUUID().toString();
        Realm actorRealm = player.getCapability(CultivationProvider.CAPABILITY)
                .map(cap -> cap.ledger().realm())
                .orElse(Realm.MORTAL);
        session.updateOwnerRealmIfOwner(actorId, actorRealm);

        UniqueArtifactSavedData artifactData = UniqueArtifactSavedData.get(sl);

        if (!rule.hasSword() && held.getItem() instanceof PlainIronSwordItem) {
            if (!session.canManage(actorId)) {
                player.displayClientMessage(Component.translatable("message.shanhe.sword_rack.no_permission"), true);
                return;
            }
            CompoundTag tag = held.getOrCreateTag();
            if (!tag.contains(PlainIronSwordItem.TAG_UID)) {
                UniqueArtifactLedger.ArtifactEntry created = artifactData.registerNew(actorId);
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

            session.bindOwner(actorId, actorRealm);
            storedSword = held.copyWithCount(1);
            rule.placeSword(uid, next.generation(), session.ownerId().isEmpty() ? actorId : session.ownerId());
            if (!player.getAbilities().instabuild) {
                held.shrink(1);
            }
            syncBlockState();
            setChanged();
            player.displayClientMessage(Component.translatable("message.shanhe.sword_rack.placed", next.generation()), true);
            return;
        }

        if (held.getItem() instanceof BlankJadeSlipItem) {
            List<SwordPathRule.Waypoint> route = BlankJadeSlipItem.readRoute(held);
            if (route.isEmpty()) {
                player.displayClientMessage(Component.translatable("message.shanhe.sword_rack.need_route"), true);
                return;
            }
            session.bindOwner(actorId, actorRealm);
            if (!session.bindRoute(actorId, route)) {
                player.displayClientMessage(Component.translatable("message.shanhe.sword_rack.no_permission"), true);
                return;
            }
            setChanged();
            player.displayClientMessage(Component.translatable("message.shanhe.sword_rack.route_bound", route.size()), true);
            return;
        }

        if (held.getItem() instanceof LowSpiritStoneItem) {
            if (!session.canDispatch(actorId)) {
                player.displayClientMessage(Component.translatable("message.shanhe.sword_rack.no_permission"), true);
                return;
            }
            int stoneQi = LowSpiritStoneItem.getQi(held);
            if (stoneQi > 0 && rule.qiBuffer() < ShanheConstants.SWORD_RACK_QI_BUFFER_CAP) {
                int added = rule.chargeExternalQi(stoneQi);
                if (added > 0) {
                    if (!player.getAbilities().instabuild) {
                        int remQi = stoneQi - added;
                        if (held.getCount() == 1) {
                            LowSpiritStoneItem.setQi(held, remQi);
                        } else {
                            held.shrink(1);
                            ItemStack updated = LowSpiritStoneItem.createWithQi(held.getItem(), remQi);
                            if (!player.getInventory().add(updated)) {
                                player.drop(updated, false);
                            }
                        }
                    }
                    setChanged();
                    player.displayClientMessage(Component.translatable("message.shanhe.sword_rack.charged", added, rule.qiBuffer()), true);
                    return;
                }
            }
        }

        if (player.isShiftKeyDown() && held.isEmpty()) {
            if (rule.hasSword() && !rule.outOnPatrol()) {
                dispatchPatrol(player, 5);
                return;
            }
            if (rule.hasSword() && rule.outOnPatrol()) {
                if (session.sessionState() == SwordPatrolSessionRule.SessionState.PATROLLING) {
                    if (session.requestRecall(actorId)) {
                        setChanged();
                        player.displayClientMessage(Component.translatable("message.shanhe.sword_rack.patrol_halted"), true);
                    } else {
                        player.displayClientMessage(Component.translatable("message.shanhe.sword_rack.no_permission"), true);
                    }
                } else {
                    recoverPatrolSword(player);
                }
                return;
            }
        }

        if (rule.hasSword() && !rule.outOnPatrol() && held.isEmpty()) {
            if (!session.canTakeSword(actorId)) {
                player.displayClientMessage(Component.translatable("message.shanhe.sword_rack.no_permission"), true);
                return;
            }
            String uid = rule.artifactUid();
            int gen = rule.generation();
            UniqueArtifactLedger.ArtifactEntry next = artifactData.ledger().transition(
                    uid, gen, UniqueArtifactLedger.State.IN_HAND, actorId
            );
            if (next != null && !storedSword.isEmpty()) {
                artifactData.markModified();
                CompoundTag sTag = storedSword.getOrCreateTag();
                sTag.putInt(PlainIronSwordItem.TAG_GEN, next.generation());
                sTag.putInt(PlainIronSwordItem.TAG_STATE, next.state().code());
                ItemStack out = storedSword.copy();
                storedSword = ItemStack.EMPTY;
                rule.removeSword();
                session.clearOwnerAndRouteOnTake();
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

    public boolean dispatchPatrol(ServerPlayer actor, int requestedRounds) {
        if (!(level instanceof ServerLevel sl)) {
            return false;
        }
        String actorId = actor.getUUID().toString();
        Realm actorRealm = actor.getCapability(CultivationProvider.CAPABILITY)
                .map(cap -> cap.ledger().realm())
                .orElse(Realm.MORTAL);
        if (!session.canDispatch(actorId)) {
            actor.displayClientMessage(Component.translatable("message.shanhe.sword_rack.no_permission"), true);
            return false;
        }
        if (session.boundRoute().isEmpty()) {
            actor.displayClientMessage(Component.translatable("message.shanhe.sword_rack.need_route"), true);
            return false;
        }
        UniqueArtifactSavedData artifactData = UniqueArtifactSavedData.get(sl);
        SwordPatrolSessionRule.DispatchResult res = session.startPatrol(
                actorId, actorRealm, rule, artifactData.ledger(), requestedRounds
        );
        if (!res.started()) {
            actor.displayClientMessage(Component.translatable("message.shanhe.sword_rack.dispatch_failed", rule.qiBuffer()), true);
            return false;
        }
        artifactData.markModified();
        syncBlockState();
        setChanged();
        actor.displayClientMessage(Component.translatable("message.shanhe.sword_rack.dispatched", res.remainingBufferQi()), true);
        return true;
    }

    public boolean recoverPatrolSword(ServerPlayer actor) {
        if (!(level instanceof ServerLevel sl)) {
            return false;
        }
        String actorId = actor.getUUID().toString();
        UniqueArtifactSavedData artifactData = UniqueArtifactSavedData.get(sl);
        SwordPatrolSessionRule.RecoverResult res = session.recoverToRack(actorId, rule, artifactData.ledger());
        if (!res.recovered()) {
            actor.displayClientMessage(Component.translatable("message.shanhe.sword_rack.no_permission"), true);
            return false;
        }
        artifactData.markModified();
        if (!storedSword.isEmpty()) {
            CompoundTag sTag = storedSword.getOrCreateTag();
            sTag.putInt(PlainIronSwordItem.TAG_GEN, res.newGeneration());
            sTag.putInt(PlainIronSwordItem.TAG_STATE, UniqueArtifactLedger.State.ON_RACK.code());
        }
        syncBlockState();
        setChanged();
        actor.displayClientMessage(Component.translatable("message.shanhe.sword_rack.recovered", res.newGeneration()), true);
        return true;
    }

    public void stepPatrolRound(ServerLevel sl) {
        if (session.sessionState() != SwordPatrolSessionRule.SessionState.PATROLLING
                || session.boundRoute().isEmpty()) {
            return;
        }
        int nextIdx = session.completedRounds() % session.boundRoute().size();
        SwordPathRule.Waypoint wp = session.boundRoute().get(nextIdx);
        BlockPos wpPos = worldPosition.offset(wp.dx(), wp.dy(), wp.dz());
        boolean loaded = sl.shouldTickBlocksAt(wpPos);
        boolean blocked = false;
        if (loaded) {
            BlockState st = sl.getBlockState(wpPos);
            blocked = !(st.getBlock() instanceof CropBlock) && !st.getCollisionShape(sl, wpPos).isEmpty();
        }
        UniqueArtifactSavedData artifactData = UniqueArtifactSavedData.get(sl);
        SwordPatrolSessionRule.StepResult step = session.stepRound(rule, artifactData.ledger(), loaded, blocked);
        if (step.harvestAllowed() && loaded) {
            BlockState cropState = sl.getBlockState(wpPos);
            if (cropState.getBlock() instanceof SpiritCropBlock sc && sc.isMaxAge(cropState)) {
                Block.popResource(sl, wpPos, sc.createHarvestDrop());
                sl.setBlock(wpPos, sc.getStateForAge(0), 3);
            } else if (cropState.getBlock() instanceof CropBlock vc && vc.isMaxAge(cropState)) {
                for (ItemStack drop : Block.getDrops(cropState, sl, wpPos, null)) {
                    Containers.dropItemStack(sl, wpPos.getX() + 0.5, wpPos.getY() + 0.5, wpPos.getZ() + 0.5, drop);
                }
                sl.setBlock(wpPos, vc.getStateForAge(0), 3);
            }
        }
        if (step.completedNow()) {
            artifactData.markModified();
            if (!storedSword.isEmpty()) {
                CompoundTag sTag = storedSword.getOrCreateTag();
                sTag.putInt(PlainIronSwordItem.TAG_GEN, step.newGeneration());
                sTag.putInt(PlainIronSwordItem.TAG_STATE, UniqueArtifactLedger.State.ON_RACK.code());
            }
            syncBlockState();
            setChanged();
        } else if (step.haltedNow()) {
            syncBlockState();
            setChanged();
        } else {
            setChanged();
        }
    }

    public void onTrueBlockRemoved() {
        if (level instanceof ServerLevel sl && rule.hasSword() && !storedSword.isEmpty()) {
            UniqueArtifactSavedData artifactData = UniqueArtifactSavedData.get(sl);
            if (!rule.outOnPatrol()) {
                UniqueArtifactLedger.ArtifactEntry next = artifactData.ledger().transition(
                        rule.artifactUid(), rule.generation(), UniqueArtifactLedger.State.IN_HAND, "dropped"
                );
                if (next != null) {
                    artifactData.markModified();
                    storedSword.getOrCreateTag().putInt(PlainIronSwordItem.TAG_GEN, next.generation());
                    storedSword.getOrCreateTag().putInt(PlainIronSwordItem.TAG_STATE, next.state().code());
                    Containers.dropItemStack(sl, worldPosition.getX() + 0.5, worldPosition.getY() + 0.5, worldPosition.getZ() + 0.5, storedSword);
                }
            } else {
                SwordPathRule.Waypoint haltedWp = session.lastHaltedWaypoint();
                BlockPos fieldPos = worldPosition.offset(haltedWp.dx(), haltedWp.dy(), haltedWp.dz());
                boolean fieldLoaded = sl.shouldTickBlocksAt(fieldPos);
                SwordPatrolSessionRule.BreakOutcome out = session.resolveBreakWhileOut(rule, artifactData.ledger(), fieldLoaded);
                artifactData.markModified();
                if (out.resolution() == SwordPatrolSessionRule.BreakResolution.DROP_SINGLE_AT_FIELD) {
                    storedSword.getOrCreateTag().putInt(PlainIronSwordItem.TAG_GEN, out.newGeneration());
                    storedSword.getOrCreateTag().putInt(PlainIronSwordItem.TAG_STATE, UniqueArtifactLedger.State.TOMB.code());
                    Containers.dropItemStack(sl, fieldPos.getX() + 0.5, fieldPos.getY() + 0.5, fieldPos.getZ() + 0.5, storedSword);
                }
            }
            storedSword = ItemStack.EMPTY;
            rule = new SwordRackRule();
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

        SwordPatrolSessionRule.Snapshot ss = session.toSnapshot();
        tag.putString("session_owner", ss.ownerId());
        tag.putInt("owner_realm", ss.ownerRealmIndex());
        tag.putString("patrol_state", ss.sessionState().name());
        tag.putString("patrol_actor", ss.activeDelegateId());
        tag.putInt("patrol_done", ss.completedRounds());
        tag.putInt("patrol_target", ss.targetRounds());
        tag.putInt("patrol_wp_idx", ss.lastWaypointIndex());
        tag.putInt("flight_gen", ss.activeFlightGen());
        tag.putInt("halted_dx", ss.haltedDx());
        tag.putInt("halted_dy", ss.haltedDy());
        tag.putInt("halted_dz", ss.haltedDz());

        ListTag delList = new ListTag();
        for (String d : ss.delegates()) {
            delList.add(StringTag.valueOf(d));
        }
        tag.put("delegates", delList);

        ListTag routeList = new ListTag();
        for (SwordPathRule.Waypoint wp : ss.boundRoute()) {
            CompoundTag wTag = new CompoundTag();
            wTag.putInt("dx", wp.dx());
            wTag.putInt("dy", wp.dy());
            wTag.putInt("dz", wp.dz());
            routeList.add(wTag);
        }
        tag.put("bound_route", routeList);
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

        String sessOwner = tag.contains("session_owner") ? tag.getString("session_owner") : tag.getString("owner");
        SwordPatrolSessionRule.SessionState pState = SwordPatrolSessionRule.SessionState.IDLE;
        if (tag.contains("patrol_state")) {
            try {
                pState = SwordPatrolSessionRule.SessionState.valueOf(tag.getString("patrol_state"));
            } catch (IllegalArgumentException ignored) {}
        }
        Set<String> delSet = new LinkedHashSet<>();
        ListTag delList = tag.getList("delegates", Tag.TAG_STRING);
        for (int i = 0; i < delList.size(); i++) {
            delSet.add(delList.getString(i));
        }
        List<SwordPathRule.Waypoint> routeList = new ArrayList<>();
        ListTag rList = tag.getList("bound_route", Tag.TAG_COMPOUND);
        for (int i = 0; i < rList.size(); i++) {
            CompoundTag wt = rList.getCompound(i);
            routeList.add(new SwordPathRule.Waypoint(wt.getInt("dx"), wt.getInt("dy"), wt.getInt("dz")));
        }
        session = SwordPatrolSessionRule.fromSnapshot(new SwordPatrolSessionRule.Snapshot(
                sessOwner,
                tag.getInt("owner_realm"),
                delSet,
                routeList,
                pState,
                tag.getString("patrol_actor"),
                tag.getInt("patrol_done"),
                tag.getInt("patrol_target"),
                tag.getInt("patrol_wp_idx"),
                tag.getInt("flight_gen"),
                tag.getInt("halted_dx"),
                tag.getInt("halted_dy"),
                tag.getInt("halted_dz")
        ));
    }
}
