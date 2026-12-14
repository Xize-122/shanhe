package io.github.xize122.shanhe.content.item;

import io.github.xize122.shanhe.content.blockentity.FlowValveBlockEntity;
import io.github.xize122.shanhe.content.blockentity.QiPillarBlockEntity;
import io.github.xize122.shanhe.content.worlddata.EarthQiSavedData;
import io.github.xize122.shanhe.rules.qi.EarthQiColumnRule;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

public final class QiProbeNeedleItem extends Item {
    public QiProbeNeedleItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        if (level.isClientSide) return InteractionResult.SUCCESS;
        if (!(level instanceof ServerLevel sl) || !(context.getPlayer() instanceof ServerPlayer sp)) {
            return InteractionResult.PASS;
        }
        BlockPos pos = context.getClickedPos();
        BlockEntity be = sl.getBlockEntity(pos);
        if (be instanceof QiPillarBlockEntity pillar) {
            sp.displayClientMessage(Component.translatable("message.shanhe.probe.pillar",
                    pillar.rule().storage(), pillar.rule().comparatorOutput()), true);
            return InteractionResult.CONSUME;
        }
        if (be instanceof FlowValveBlockEntity valve) {
            sp.displayClientMessage(Component.translatable("message.shanhe.probe.vein",
                    valve.rule().storage(), valve.rule().isForcedLockout() ? 1 : 0), true);
            return InteractionResult.CONSUME;
        }
        EarthQiColumnRule col = EarthQiSavedData.get(sl).getOrCreateColumn(new ChunkPos(pos));
        sp.displayClientMessage(Component.translatable("message.shanhe.probe.column",
                col.storage(), col.remainingNormalAllowance()), true);
        return InteractionResult.CONSUME;
    }
}
