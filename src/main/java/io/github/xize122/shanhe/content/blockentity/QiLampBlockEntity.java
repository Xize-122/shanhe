package io.github.xize122.shanhe.content.blockentity;

import io.github.xize122.shanhe.content.block.QiLampBlock;
import io.github.xize122.shanhe.content.capability.CultivationProvider;
import io.github.xize122.shanhe.content.worlddata.EarthQiSavedData;
import io.github.xize122.shanhe.platform.network.ShanheNetwork;
import io.github.xize122.shanhe.platform.network.SyncCultivationPacket;
import io.github.xize122.shanhe.platform.registry.ShanheBlockEntities;
import io.github.xize122.shanhe.platform.registry.ShanheSounds;
import io.github.xize122.shanhe.rules.qi.QiLampRule;
import io.github.xize122.shanhe.rules.qi.Realm;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.Nullable;
import java.util.UUID;

public final class QiLampBlockEntity extends BlockEntity {
    private QiLampRule rule = new QiLampRule();
    @Nullable
    private UUID ownerUuid;

    public QiLampBlockEntity(BlockPos pos, BlockState state) {
        super(ShanheBlockEntities.QI_LAMP.get(), pos, state);
    }

    public QiLampRule rule() {
        return rule;
    }

    @Nullable
    public UUID ownerUuid() {
        return ownerUuid;
    }

    public void setOwnerUuid(@Nullable UUID ownerUuid) {
        this.ownerUuid = ownerUuid;
        setChanged();
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (level instanceof ServerLevel serverLevel) {
            EarthQiSavedData.get(serverLevel).registerQiLamp(worldPosition);
        }
    }

    /**
     * Called both on chunk unload and block break. MUST NEVER disperse unfinished qi here,
     * otherwise chunk unloading would wipe the player's progress!
     */
    @Override
    public void setRemoved() {
        if (level instanceof ServerLevel serverLevel) {
            EarthQiSavedData.get(serverLevel).unregisterQiLamp(worldPosition);
        }
        super.setRemoved();
    }

    /**
     * Called ONLY from {@link QiLampBlock#onRemove} when the block is truly broken/replaced.
     * Disperses unfinished teaching qi so it cannot be duplicated or saved in item drops.
     */
    public void onTrueBlockRemoved() {
        rule.disperseOnBreak();
        setChanged();
        if (level instanceof ServerLevel serverLevel) {
            EarthQiSavedData.get(serverLevel).unregisterQiLamp(worldPosition);
        }
    }

    public void interact(ServerPlayer player) {
        if (ownerUuid == null) {
            ownerUuid = player.getUUID();
        }
        if (rule.isReadyToComplete()) {
            player.getCapability(CultivationProvider.CAPABILITY).ifPresent(cap -> {
                if (cap.ledger().realm() != Realm.MORTAL || cap.ledger().hasCompletedInduction()) {
                    rule.disperseOnBreak();
                    syncBlockState();
                    setChanged();
                    player.displayClientMessage(Component.translatable("message.shanhe.qi_lamp.already_inducted"), true);
                    return;
                }
                QiLampRule.InductionResult result = rule.tryCompleteInduction();
                if (result.grantedPersonalResidual() > 0) {
                    if (level instanceof ServerLevel sl && result.returnedToWorld() > 0) {
                        EarthQiSavedData data = EarthQiSavedData.get(sl);
                        data.getOrCreateColumn(new net.minecraft.world.level.ChunkPos(worldPosition))
                                .returnQiToWorld(result.returnedToWorld());
                        data.markModified();
                    }
                    cap.ledger().completeFirstInduction(result.grantedPersonalResidual());
                    syncBlockState();
                    setChanged();
                    ShanheNetwork.sendToPlayer(player, new SyncCultivationPacket(cap.ledger().toSnapshot()));
                    if (level != null) {
                        level.playSound(null, worldPosition, ShanheSounds.QI_LAMP_INDUCT.get(), SoundSource.BLOCKS, 0.8f, 1.0f);
                    }
                    player.displayClientMessage(
                            Component.translatable("message.shanhe.qi_lamp.induction_complete",
                                    result.returnedToWorld(), result.grantedPersonalResidual()),
                            false
                    );
                }
            });
            return;
        }

        if (rule.completedOnce()) {
            player.displayClientMessage(Component.translatable("message.shanhe.qi_lamp.completed_shell"), true);
            return;
        }

        boolean gathering = rule.toggleGathering();
        syncBlockState();
        setChanged();
        if (gathering && level != null) {
            level.playSound(null, worldPosition, ShanheSounds.QI_LAMP_HUM.get(), SoundSource.BLOCKS, 0.5f, 1.0f);
        }
        player.displayClientMessage(
                Component.translatable(
                        gathering ? "message.shanhe.qi_lamp.started" : "message.shanhe.qi_lamp.paused",
                        rule.accumulatedTeachingQi()
                ),
                true
        );
    }

    public boolean isOwnerEligibleForFirstInduction() {
        if (!(level instanceof ServerLevel serverLevel) || ownerUuid == null) {
            return false;
        }
        Player player = serverLevel.getServer().getPlayerList().getPlayer(ownerUuid);
        if (player == null) {
            return false;
        }
        return player.getCapability(CultivationProvider.CAPABILITY)
                .map(cap -> cap.ledger().realm() == Realm.MORTAL && !cap.ledger().hasCompletedInduction())
                .orElse(false);
    }

    public void syncBlockState() {
        if (level == null || level.isClientSide) {
            return;
        }
        BlockState current = getBlockState();
        if (!(current.getBlock() instanceof QiLampBlock)) {
            return;
        }
        BlockState updated = current
                .setValue(QiLampBlock.GATHERING, rule.gathering())
                .setValue(QiLampBlock.FILL_LEVEL, rule.fillLevel());
        if (!updated.equals(current)) {
            level.setBlock(worldPosition, updated, 3);
        } else {
            level.updateNeighbourForOutputSignal(worldPosition, current.getBlock());
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        QiLampRule.Snapshot snap = rule.toSnapshot();
        tag.putInt("teaching_qi", snap.accumulatedTeachingQi());
        tag.putInt("public_contributed_qi", snap.publicContributedQi());
        tag.putBoolean("completed_once", snap.completedOnce());
        tag.putBoolean("gathering", snap.gathering());
        if (ownerUuid != null) {
            tag.putUUID("owner_uuid", ownerUuid);
        }
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        int teachingQi = tag.getInt("teaching_qi");
        int pubQi = tag.contains("public_contributed_qi") ? tag.getInt("public_contributed_qi") : teachingQi;
        this.rule = QiLampRule.fromSnapshot(new QiLampRule.Snapshot(
                teachingQi,
                tag.getBoolean("completed_once"),
                tag.getBoolean("gathering"),
                pubQi
        ));
        this.ownerUuid = tag.hasUUID("owner_uuid") ? tag.getUUID("owner_uuid") : null;
    }
}
