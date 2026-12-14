package io.github.xize122.shanhe.content.blockentity;

import io.github.xize122.shanhe.api.ShanheConstants;
import io.github.xize122.shanhe.content.item.LowSpiritStoneItem;
import io.github.xize122.shanhe.content.worlddata.EarthQiSavedData;
import io.github.xize122.shanhe.platform.registry.ShanheBlockEntities;
import io.github.xize122.shanhe.platform.registry.ShanheItems;
import io.github.xize122.shanhe.rules.qi.ArtificialCrystallizerRule;
import io.github.xize122.shanhe.rules.qi.SpiritStoneRule;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public final class ArtificialCrystallizerBlockEntity extends BlockEntity {
    private ArtificialCrystallizerRule rule = new ArtificialCrystallizerRule();

    public ArtificialCrystallizerBlockEntity(BlockPos pos, BlockState state) {
        super(ShanheBlockEntities.ARTIFICIAL_CRYSTALLIZER.get(), pos, state);
    }

    public ArtificialCrystallizerRule rule() { return rule; }

    @Override
    public void onLoad() {
        super.onLoad();
        if (level instanceof ServerLevel sl) {
            EarthQiSavedData.get(sl).registerCrystallizer(worldPosition);
        }
    }

    @Override
    public void setRemoved() {
        if (level instanceof ServerLevel sl) {
            EarthQiSavedData.get(sl).unregisterCrystallizer(worldPosition);
        }
        super.setRemoved();
    }

    public void onTrueBlockRemoved() {
        if (level != null && !level.isClientSide) {
            if (rule.outputFullStone() && rule.takeFullStone()) {
                Containers.dropItemStack(level, worldPosition.getX() + 0.5, worldPosition.getY() + 0.5, worldPosition.getZ() + 0.5,
                        LowSpiritStoneItem.createWithQi(ShanheItems.LOW_SPIRIT_STONE.get(), ShanheConstants.SPIRIT_STONE_CAPACITY));
            } else if (rule.hasShell()) {
                Containers.dropItemStack(level, worldPosition.getX() + 0.5, worldPosition.getY() + 0.5, worldPosition.getZ() + 0.5,
                        new ItemStack(ShanheItems.LOW_SPIRIT_STONE.get(), 1));
            }
        }
        if (level instanceof ServerLevel sl) {
            EarthQiSavedData.get(sl).unregisterCrystallizer(worldPosition);
        }
    }

    public void interact(ServerPlayer player, ItemStack held) {
        if (rule.outputFullStone() && rule.takeFullStone()) {
            ItemStack out = LowSpiritStoneItem.createWithQi(ShanheItems.LOW_SPIRIT_STONE.get(), ShanheConstants.SPIRIT_STONE_CAPACITY);
            if (!player.getInventory().add(out)) player.drop(out, false);
            setChanged();
            player.displayClientMessage(Component.translatable("message.shanhe.crystallizer.collected"), true);
            return;
        }
        if (!rule.hasShell() && held.is(ShanheItems.LOW_SPIRIT_STONE.get())) {
            int qi = LowSpiritStoneItem.getQi(held);
            if (!SpiritStoneRule.isEmptyShell(qi)) {
                player.displayClientMessage(Component.translatable("message.shanhe.crystallizer.need_empty_shell"), true);
                return;
            }
            if (rule.insertEmptyShell(qi)) {
                if (!player.getAbilities().instabuild) held.shrink(1);
                setChanged();
                player.displayClientMessage(Component.translatable("message.shanhe.crystallizer.started"), true);
                return;
            }
        }
        player.displayClientMessage(Component.translatable("message.shanhe.crystallizer.status",
                rule.progressRounds(), ShanheConstants.CRYSTALLIZER_ROUNDS), true);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        ArtificialCrystallizerRule.Snapshot s = rule.toSnapshot();
        tag.putBoolean("has_shell", s.hasShell());
        tag.putInt("progress", s.progressRounds());
        tag.putInt("paid", s.totalPaidQi());
        tag.putBoolean("out_full", s.outputFullStone());
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        rule = ArtificialCrystallizerRule.fromSnapshot(new ArtificialCrystallizerRule.Snapshot(
                tag.getBoolean("has_shell"), tag.getInt("progress"), tag.getInt("paid"), tag.getBoolean("out_full")
        ));
    }
}
