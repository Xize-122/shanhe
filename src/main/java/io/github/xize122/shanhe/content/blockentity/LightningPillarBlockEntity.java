package io.github.xize122.shanhe.content.blockentity;

import io.github.xize122.shanhe.api.ShanheConstants;
import io.github.xize122.shanhe.content.block.LightningPillarBlock;
import io.github.xize122.shanhe.content.item.LowSpiritStoneItem;
import io.github.xize122.shanhe.platform.registry.ShanheBlockEntities;
import io.github.xize122.shanhe.rules.profession.LightningPillarRule;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public final class LightningPillarBlockEntity extends BlockEntity {
    private final LightningPillarRule rule = new LightningPillarRule();

    public LightningPillarBlockEntity(BlockPos pos, BlockState state) {
        super(ShanheBlockEntities.LIGHTNING_PILLAR.get(), pos, state);
    }

    public LightningPillarRule rule() { return rule; }

    @Override
    public void onLoad() {
        super.onLoad();
        syncVisualState();
    }

    public void syncVisualState() {
        if (level == null || level.isClientSide) return;
        int chargeLevel = LightningPillarBlock.chargeLevelFor(rule.storedCharge());
        BlockState state = getBlockState();
        if (state.hasProperty(LightningPillarBlock.CHARGE_LEVEL)
                && state.getValue(LightningPillarBlock.CHARGE_LEVEL) != chargeLevel) {
            level.setBlock(worldPosition, state.setValue(LightningPillarBlock.CHARGE_LEVEL, chargeLevel), 3);
        }
    }

    public void syncSignal() {
        setChanged();
        syncVisualState();
        if (level != null && !level.isClientSide) {
            level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
        }
    }

    public void interact(ServerPlayer player, ItemStack held) {
        if (held.getItem() instanceof LowSpiritStoneItem && rule.storedCharge() >= 16) {
            int qi = LowSpiritStoneItem.getQi(held);
            int room = ShanheConstants.SPIRIT_STONE_CAPACITY - qi;
            if (room > 0) {
                int used = rule.consumeCharge(16);
                if (used > 0) {
                    int gained = Math.min(12, room);
                    int nextQi = qi + gained;
                    if (!player.getAbilities().instabuild) {
                        if (held.getCount() == 1) {
                            LowSpiritStoneItem.setQi(held, nextQi);
                        } else {
                            held.shrink(1);
                            ItemStack charged = LowSpiritStoneItem.createWithQi(held.getItem(), nextQi);
                            if (!player.getInventory().add(charged)) {
                                player.drop(charged, false);
                            }
                        }
                    }
                    syncSignal();
                    player.displayClientMessage(Component.translatable("message.shanhe.lightning_pillar.discharged",
                            gained, nextQi, rule.storedCharge()), true);
                    return;
                }
            }
        }
        player.displayClientMessage(Component.translatable("message.shanhe.lightning_pillar.status",
                rule.storedCharge(), LightningPillarRule.MAX_CHARGE), true);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("storedCharge", rule.storedCharge());
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        rule.load(tag.getInt("storedCharge"));
    }
}
