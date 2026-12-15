package io.github.xize122.shanhe.platform.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import io.github.xize122.shanhe.content.blockentity.AlchemyFurnaceBlockEntity;
import io.github.xize122.shanhe.content.capability.CultivationProvider;
import io.github.xize122.shanhe.rules.furnace.FurnaceAccessPolicy;
import io.github.xize122.shanhe.rules.spell.SpiritRootAffinityRule;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import java.util.EnumSet;
import java.util.Locale;

public final class ShanheCommands {
    private ShanheCommands() {}

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("shanhe")
                .then(Commands.literal("status").executes(ctx -> {
                    ServerPlayer sp = ctx.getSource().getPlayerOrException();
                    sp.getCapability(CultivationProvider.CAPABILITY).ifPresent(cap -> {
                        var l = cap.ledger();
                        int eff = SpiritRootAffinityRule.efficiencyPercent(l.spiritRootCount());
                        sp.sendSystemMessage(Component.translatable(
                                "message.shanhe.command.status",
                                l.realm().name(), l.trueYuan(), l.maxYuanInCurrentSegment(),
                                l.personalQi(), l.realm().maxPersonalQi(),
                                l.spiritRootCount(), eff, l.demonicDebt()
                        ));
                    });
                    return 1;
                }))
                .then(Commands.literal("furnace")
                        .then(Commands.literal("grant")
                                .then(Commands.argument("pos", BlockPosArgument.blockPos())
                                        .then(Commands.argument("visitor", EntityArgument.player())
                                                .then(Commands.argument("permission", StringArgumentType.word())
                                                        .executes(ctx -> {
                                                            ServerPlayer actor = ctx.getSource().getPlayerOrException();
                                                            BlockPos pos = BlockPosArgument.getLoadedBlockPos(ctx, "pos");
                                                            ServerPlayer visitor = EntityArgument.getPlayer(ctx, "visitor");
                                                            String permRaw = StringArgumentType.getString(ctx, "permission").toUpperCase(Locale.ROOT);
                                                            FurnaceAccessPolicy.Permission perm;
                                                            try {
                                                                perm = FurnaceAccessPolicy.Permission.valueOf(permRaw);
                                                            } catch (IllegalArgumentException e) {
                                                                actor.sendSystemMessage(Component.translatable("message.shanhe.command.bad_perm"));
                                                                return 0;
                                                            }
                                                            if (!(actor.serverLevel().getBlockEntity(pos) instanceof AlchemyFurnaceBlockEntity be)) {
                                                                actor.sendSystemMessage(Component.translatable("message.shanhe.command.not_furnace"));
                                                                return 0;
                                                            }
                                                            String actorId = actor.getUUID().toString();
                                                            String ownerId = be.accessPolicy().ownerId();
                                                            if (!ownerId.isEmpty() && !ownerId.equals(actorId)) {
                                                                actor.sendSystemMessage(Component.translatable("message.shanhe.alchemy_furnace.no_permission"));
                                                                return 0;
                                                            }
                                                            be.accessPolicy().bindOwner(actorId);
                                                            String visitorId = visitor.getUUID().toString();
                                                            EnumSet<FurnaceAccessPolicy.Permission> merged = EnumSet.of(perm);
                                                            EnumSet<FurnaceAccessPolicy.Permission> existing = be.accessPolicy().visitorGrants().get(visitorId);
                                                            if (existing != null) merged.addAll(existing);
                                                            be.accessPolicy().grantVisitor(visitorId, merged);
                                                            be.setChanged();
                                                            actor.sendSystemMessage(Component.translatable("message.shanhe.command.granted", visitor.getName(), perm.name()));
                                                            return 1;
                                                        })))))
                        .then(Commands.literal("revoke")
                                .then(Commands.argument("pos", BlockPosArgument.blockPos())
                                        .then(Commands.argument("visitor", EntityArgument.player())
                                                .executes(ctx -> {
                                                    ServerPlayer actor = ctx.getSource().getPlayerOrException();
                                                    BlockPos pos = BlockPosArgument.getLoadedBlockPos(ctx, "pos");
                                                    ServerPlayer visitor = EntityArgument.getPlayer(ctx, "visitor");
                                                    if (!(actor.serverLevel().getBlockEntity(pos) instanceof AlchemyFurnaceBlockEntity be)) {
                                                        actor.sendSystemMessage(Component.translatable("message.shanhe.command.not_furnace"));
                                                        return 0;
                                                    }
                                                    String actorId = actor.getUUID().toString();
                                                    String ownerId = be.accessPolicy().ownerId();
                                                    if (!ownerId.isEmpty() && !ownerId.equals(actorId)) {
                                                        actor.sendSystemMessage(Component.translatable("message.shanhe.alchemy_furnace.no_permission"));
                                                        return 0;
                                                    }
                                                    be.accessPolicy().revokeVisitor(visitor.getUUID().toString());
                                                    be.setChanged();
                                                    actor.sendSystemMessage(Component.translatable("message.shanhe.command.revoked", visitor.getName()));
                                                    return 1;
                                                }))))
                        .then(Commands.literal("designate")
                                .then(Commands.argument("pos", BlockPosArgument.blockPos())
                                        .then(Commands.argument("owner", EntityArgument.player())
                                                .executes(ctx -> {
                                                    ServerPlayer actor = ctx.getSource().getPlayerOrException();
                                                    BlockPos pos = BlockPosArgument.getLoadedBlockPos(ctx, "pos");
                                                    ServerPlayer target = EntityArgument.getPlayer(ctx, "owner");
                                                    if (!(actor.serverLevel().getBlockEntity(pos) instanceof AlchemyFurnaceBlockEntity be)) {
                                                        actor.sendSystemMessage(Component.translatable("message.shanhe.command.not_furnace"));
                                                        return 0;
                                                    }
                                                    String actorId = actor.getUUID().toString();
                                                    String ownerId = be.accessPolicy().ownerId();
                                                    if (!ownerId.isEmpty() && !ownerId.equals(actorId)) {
                                                        actor.sendSystemMessage(Component.translatable("message.shanhe.alchemy_furnace.no_permission"));
                                                        return 0;
                                                    }
                                                    be.accessPolicy().bindOwner(actorId);
                                                    be.accessPolicy().setDesignatedOutputOwner(target.getUUID().toString());
                                                    be.setChanged();
                                                    actor.sendSystemMessage(Component.translatable("message.shanhe.command.designated", target.getName()));
                                                    return 1;
                                                }))))));
    }
}
