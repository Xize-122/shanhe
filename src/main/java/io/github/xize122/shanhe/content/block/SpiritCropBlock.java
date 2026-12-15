package io.github.xize122.shanhe.content.block;

import io.github.xize122.shanhe.api.ShanheConstants;
import io.github.xize122.shanhe.content.item.FreshHerbItem;
import io.github.xize122.shanhe.content.worlddata.EarthQiSavedData;
import io.github.xize122.shanhe.platform.registry.ShanheBlocks;
import io.github.xize122.shanhe.platform.registry.ShanheItems;
import io.github.xize122.shanhe.rules.herb.HerbType;
import io.github.xize122.shanhe.rules.qi.EarthQiColumnRule;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class SpiritCropBlock extends CropBlock {
    public static final IntegerProperty AGE = BlockStateProperties.AGE_3;
    private static final VoxelShape[] SHAPES = new VoxelShape[]{
            Block.box(2, 0, 2, 14, 4, 14),
            Block.box(2, 0, 2, 14, 8, 14),
            Block.box(2, 0, 2, 14, 11, 14),
            Block.box(1, 0, 1, 15, 14, 15)
    };

    private final HerbType herbType;

    public SpiritCropBlock(HerbType herbType) {
        super(BlockBehaviour.Properties.of()
                .mapColor(MapColor.PLANT)
                .noCollission()
                .randomTicks()
                .instabreak()
                .sound(SoundType.CROP));
        this.herbType = herbType;
    }

    @Override
    protected IntegerProperty getAgeProperty() {
        return AGE;
    }

    @Override
    public int getMaxAge() {
        return 3;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(AGE);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES[Math.min(3, getAge(state))];
    }

    @Override
    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        return state.is(Blocks.FARMLAND) || state.is(ShanheBlocks.SPIRIT_FARMLAND.get());
    }

    @Override
    protected ItemLike getBaseSeedId() {
        return switch (herbType) {
            case XISUI_HERB -> ShanheItems.XISUI_HERB_SEEDS.get();
            case NINGLU_FLOWER -> ShanheItems.NINGLU_FLOWER_SEEDS.get();
            case SPIRIT_GRAIN -> ShanheItems.SPIRIT_GRAIN_SEEDS.get();
        };
    }

    public ItemStack createHarvestDrop() {
        return switch (herbType) {
            case XISUI_HERB -> FreshHerbItem.createFresh(ShanheItems.FRESH_XISUI_HERB.get());
            case NINGLU_FLOWER -> FreshHerbItem.createFresh(ShanheItems.FRESH_NINGLU_FLOWER.get());
            case SPIRIT_GRAIN -> new ItemStack(ShanheItems.SPIRIT_GRAIN.get(), 1);
        };
    }

    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!level.isAreaLoaded(pos, 1)) {
            return;
        }
        int age = getAge(state);
        if (age >= getMaxAge()) {
            return;
        }
        if (level.getRawBrightness(pos, 0) < 9) {
            return;
        }
        BlockState below = level.getBlockState(pos.below());
        if (!below.hasProperty(FarmBlock.MOISTURE) || below.getValue(FarmBlock.MOISTURE) <= 0) {
            return;
        }
        if (below.is(ShanheBlocks.SPIRIT_FARMLAND.get()) && below.getValue(SpiritFarmlandBlock.QI_INFUSED) > 0) {
            level.setBlock(pos.below(), below.setValue(SpiritFarmlandBlock.QI_INFUSED, below.getValue(SpiritFarmlandBlock.QI_INFUSED) - 1), 2);
            level.setBlock(pos, getStateForAge(age + 1), 2);
            return;
        }
        EarthQiSavedData data = EarthQiSavedData.get(level);
        EarthQiColumnRule column = data.getOrCreateColumn(new ChunkPos(pos));
        column.beginRound(data.currentRound());
        if (column.drawNormal(ShanheConstants.CROP_QI_PER_STAGE) == ShanheConstants.CROP_QI_PER_STAGE) {
            level.setBlock(pos, getStateForAge(age + 1), 2);
            data.markModified();
        }
    }

    @Override
    public boolean isValidBonemealTarget(net.minecraft.world.level.LevelReader level, BlockPos pos, BlockState state, boolean isClient) {
        return false;
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!isMaxAge(state)) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide) {
            ItemStack drop = player.isShiftKeyDown()
                    ? new ItemStack(getBaseSeedId(), 2)
                    : createHarvestDrop();
            popResource(level, pos, drop);
            level.setBlock(pos, getStateForAge(0), 2);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
