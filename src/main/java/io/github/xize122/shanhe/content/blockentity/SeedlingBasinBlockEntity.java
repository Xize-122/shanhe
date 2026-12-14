package io.github.xize122.shanhe.content.blockentity;

import io.github.xize122.shanhe.content.block.SeedlingBasinBlock;
import io.github.xize122.shanhe.content.worlddata.EarthQiSavedData;
import io.github.xize122.shanhe.platform.registry.ShanheBlockEntities;
import io.github.xize122.shanhe.platform.registry.ShanheItems;
import io.github.xize122.shanhe.rules.herb.HerbType;
import io.github.xize122.shanhe.rules.herb.SeedlingBasinRule;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Containers;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.registries.ForgeRegistries;

public final class SeedlingBasinBlockEntity extends BlockEntity {
    private SeedlingBasinRule rule = new SeedlingBasinRule();

    public SeedlingBasinBlockEntity(BlockPos pos, BlockState state) {
        super(ShanheBlockEntities.SEEDLING_BASIN.get(), pos, state);
    }

    public SeedlingBasinRule rule() {
        return rule;
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (level instanceof ServerLevel sl) {
            EarthQiSavedData.get(sl).registerSeedlingBasin(worldPosition);
        }
    }

    @Override
    public void setRemoved() {
        if (level instanceof ServerLevel sl) {
            EarthQiSavedData.get(sl).unregisterSeedlingBasin(worldPosition);
        }
        super.setRemoved();
    }

    /**
     * Called ONLY from {@link SeedlingBasinBlock#onRemove} when broken. Disperses unfinished qi.
     */
    public void onTrueBlockRemoved() {
        if (level != null && !level.isClientSide) {
            if (rule.outputReady() && rule.activeHerb() != null) {
                Containers.dropItemStack(level, worldPosition.getX() + 0.5, worldPosition.getY() + 0.5, worldPosition.getZ() + 0.5,
                        seedStackFor(rule.activeHerb()));
            } else if (rule.activeHerb() != null) {
                Containers.dropItemStack(level, worldPosition.getX() + 0.5, worldPosition.getY() + 0.5, worldPosition.getZ() + 0.5,
                        substrateStackFor(rule.activeHerb()));
            }
        }
        rule.disperseOnBreak();
        setChanged();
        if (level instanceof ServerLevel sl) {
            EarthQiSavedData.get(sl).unregisterSeedlingBasin(worldPosition);
        }
    }

    public boolean isOnMoistFarmland() {
        if (level == null) {
            return false;
        }
        BlockState below = level.getBlockState(worldPosition.below());
        return below.hasProperty(FarmBlock.MOISTURE) && below.getValue(FarmBlock.MOISTURE) > 0;
    }

    public void interact(ServerPlayer player, ItemStack held) {
        if (rule.outputReady()) {
            HerbType ready = rule.takeCompletedSeed();
            if (ready != null) {
                ItemStack seed = seedStackFor(ready);
                if (!player.getInventory().add(seed)) {
                    player.drop(seed, false);
                }
                syncBlockState();
                setChanged();
                player.displayClientMessage(Component.translatable("message.shanhe.seedling_basin.harvested"), true);
            }
            return;
        }

        if (rule.activeHerb() == null) {
            ResourceLocation key = ForgeRegistries.ITEMS.getKey(held.getItem());
            HerbType type = key == null ? null : HerbType.fromSubstrateId(key.toString());
            if (type != null && rule.insertSubstrate(type)) {
                if (!player.getAbilities().instabuild) {
                    held.shrink(1);
                }
                syncBlockState();
                setChanged();
                player.displayClientMessage(Component.translatable("message.shanhe.seedling_basin.inserted"), true);
            } else {
                player.displayClientMessage(Component.translatable("message.shanhe.seedling_basin.hint"), true);
            }
            return;
        }

        player.displayClientMessage(
                Component.translatable("message.shanhe.seedling_basin.progress", rule.accumulatedQi()),
                true
        );
    }

    public void syncBlockState() {
        if (level == null || level.isClientSide) {
            return;
        }
        BlockState current = getBlockState();
        if (!(current.getBlock() instanceof SeedlingBasinBlock)) {
            return;
        }
        int stage = rule.outputReady() ? 2 : (rule.activeHerb() != null ? 1 : 0);
        BlockState updated = current.setValue(SeedlingBasinBlock.STAGE, stage);
        if (!updated.equals(current)) {
            level.setBlock(worldPosition, updated, 3);
        } else {
            level.updateNeighbourForOutputSignal(worldPosition, current.getBlock());
        }
    }

    private static ItemStack seedStackFor(HerbType type) {
        Item item = switch (type) {
            case XISUI_HERB -> ShanheItems.XISUI_HERB_SEEDS.get();
            case NINGLU_FLOWER -> ShanheItems.NINGLU_FLOWER_SEEDS.get();
            case SPIRIT_GRAIN -> ShanheItems.SPIRIT_GRAIN_SEEDS.get();
        };
        return new ItemStack(item, 1);
    }

    private static ItemStack substrateStackFor(HerbType type) {
        Item item = switch (type) {
            case XISUI_HERB -> Items.WHEAT_SEEDS;
            case NINGLU_FLOWER -> Items.DANDELION;
            case SPIRIT_GRAIN -> Items.WHEAT;
        };
        return new ItemStack(item, 1);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        SeedlingBasinRule.Snapshot snap = rule.toSnapshot();
        tag.putString("active_herb", snap.activeHerbId());
        tag.putInt("accumulated_qi", snap.accumulatedQi());
        tag.putBoolean("output_ready", snap.outputReady());
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        this.rule = SeedlingBasinRule.fromSnapshot(new SeedlingBasinRule.Snapshot(
                tag.getString("active_herb"),
                tag.getInt("accumulated_qi"),
                tag.getBoolean("output_ready")
        ));
    }
}
