package io.github.xize122.shanhe.content.block;

import io.github.xize122.shanhe.content.capability.CultivationProvider;
import io.github.xize122.shanhe.platform.event.ShanheWorldEvents;
import io.github.xize122.shanhe.platform.network.ShanheNetwork;
import io.github.xize122.shanhe.platform.network.SyncCultivationPacket;
import io.github.xize122.shanhe.platform.registry.ShanheSounds;
import io.github.xize122.shanhe.rules.qi.FoundationBreakthroughRule;
import io.github.xize122.shanhe.rules.qi.GoldenCoreBreakthroughRule;
import io.github.xize122.shanhe.rules.qi.Realm;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class MeditationMatBlock extends HorizontalDirectionalBlock {
    public static final BooleanProperty OCCUPIED = BlockStateProperties.OCCUPIED;
    private static final VoxelShape SHAPE = Block.box(2.0, 0.0, 2.0, 14.0, 2.0, 14.0);

    public MeditationMatBlock() {
        super(BlockBehaviour.Properties.of()
                .mapColor(MapColor.COLOR_BROWN)
                .strength(0.6f)
                .sound(SoundType.WOOL)
                .noOcclusion());
        registerDefaultState(stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(OCCUPIED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, OCCUPIED);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        if (!(player instanceof ServerPlayer serverPlayer)) {
            return InteractionResult.PASS;
        }
        serverPlayer.getCapability(CultivationProvider.CAPABILITY).ifPresent(cap -> {
            if (cap.ledger().realm() == Realm.MORTAL) {
                serverPlayer.displayClientMessage(Component.translatable("message.shanhe.meditation_mat.need_induction"), true);
                return;
            }
            if (serverPlayer.isShiftKeyDown() && player.getItemInHand(hand).isEmpty()
                    && cap.ledger().realm() == Realm.QI_CONDENSATION && cap.ledger().isAtSegmentBottleneck()) {
                boolean seatedOnThisMat = cap.ledger().meditating() && pos.equals(cap.meditationAnchor());
                FoundationBreakthroughRule.Outcome outcome = FoundationBreakthroughRule.attempt(
                        cap.ledger(), seatedOnThisMat, seatedOnThisMat);
                if (outcome.status() == FoundationBreakthroughRule.Status.SUCCEEDED) {
                    cap.ledger().setMeditating(false);
                    cap.setMeditationAnchor(null);
                    level.setBlock(pos, state.setValue(OCCUPIED, false), 3);
                    ShanheWorldEvents.applyRealmHealthModifier(serverPlayer, cap.ledger().realm());
                    serverPlayer.displayClientMessage(Component.translatable("message.shanhe.breakthrough.foundation_success"), true);
                } else {
                    serverPlayer.displayClientMessage(
                            Component.translatable("message.shanhe.breakthrough.foundation_fail." + outcome.status().name().toLowerCase(java.util.Locale.ROOT)),
                            true
                    );
                }
                ShanheNetwork.sendToPlayer(serverPlayer, new SyncCultivationPacket(cap.ledger().toSnapshot()));
                return;
            }
            boolean currentlyOnThisMat = cap.ledger().meditating() && pos.equals(cap.meditationAnchor());
            if (currentlyOnThisMat) {
                cap.ledger().setMeditating(false);
                cap.setMeditationAnchor(null);
                cap.resetGoldenCoreChallenge();
                level.setBlock(pos, state.setValue(OCCUPIED, false), 3);
                serverPlayer.displayClientMessage(Component.translatable("message.shanhe.meditation_mat.stand"), true);
            } else {
                BlockPos oldAnchor = cap.meditationAnchor();
                if (oldAnchor != null && !oldAnchor.equals(pos) && level.getBlockState(oldAnchor).getBlock() instanceof MeditationMatBlock) {
                    BlockState oldState = level.getBlockState(oldAnchor);
                    if (oldState.getValue(OCCUPIED)) {
                        level.setBlock(oldAnchor, oldState.setValue(OCCUPIED, false), 3);
                    }
                }
                cap.ledger().setMeditating(true);
                cap.setMeditationAnchor(pos);
                level.setBlock(pos, state.setValue(OCCUPIED, true), 3);
                level.playSound(null, pos, ShanheSounds.MEDITATION_MAT_SIT.get(), SoundSource.BLOCKS, 0.5f, 1.0f);
                serverPlayer.displayClientMessage(
                        Component.translatable("message.shanhe.meditation_mat.sit",
                                cap.ledger().trueYuan(), cap.ledger().personalQi()),
                        true
                );
            }
            ShanheNetwork.sendToPlayer(serverPlayer, new SyncCultivationPacket(cap.ledger().toSnapshot()));
        });
        return InteractionResult.CONSUME;
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (!state.is(newState.getBlock()) && !level.isClientSide && level.getServer() != null) {
            for (ServerPlayer player : level.getServer().getPlayerList().getPlayers()) {
                player.getCapability(CultivationProvider.CAPABILITY).ifPresent(cap -> {
                    if (pos.equals(cap.meditationAnchor())) {
                        cap.ledger().setMeditating(false);
                        cap.setMeditationAnchor(null);
                        cap.resetGoldenCoreChallenge();
                        ShanheNetwork.sendToPlayer(player, new SyncCultivationPacket(cap.ledger().toSnapshot()));
                    }
                });
            }
        }
        super.onRemove(state, level, pos, newState, isMoving);
    }

    @Override
    public boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    public int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        if (!state.getValue(OCCUPIED)) {
            return 0;
        }
        if (!level.isClientSide && level.getServer() != null) {
            for (ServerPlayer sp : level.getServer().getPlayerList().getPlayers()) {
                boolean breaking = sp.getCapability(CultivationProvider.CAPABILITY)
                        .map(cap -> pos.equals(cap.meditationAnchor())
                                && cap.goldenCoreChallenge().status() == GoldenCoreBreakthroughRule.Status.IN_PROGRESS)
                        .orElse(false);
                if (breaking) {
                    return 15;
                }
            }
        }
        return 8;
    }
}
