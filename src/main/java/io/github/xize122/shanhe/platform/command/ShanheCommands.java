package io.github.xize122.shanhe.platform.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import io.github.xize122.shanhe.content.blockentity.AlchemyFurnaceBlockEntity;
import io.github.xize122.shanhe.content.blockentity.PuppetWorkbenchBlockEntity;
import io.github.xize122.shanhe.content.blockentity.SwordRackBlockEntity;
import io.github.xize122.shanhe.content.blockentity.TeleportPadBlockEntity;
import io.github.xize122.shanhe.content.capability.CultivationProvider;
import io.github.xize122.shanhe.content.spell.ShanheSpellCaster;
import io.github.xize122.shanhe.platform.network.ShanheNetwork;
import io.github.xize122.shanhe.platform.network.SyncCultivationPacket;
import io.github.xize122.shanhe.rules.furnace.FurnaceAccessPolicy;
import io.github.xize122.shanhe.rules.qi.CultivationLedger;
import io.github.xize122.shanhe.rules.spell.SpellCostRule;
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
                .then(Commands.literal("focus")
                        .then(Commands.argument("mode", StringArgumentType.word())
                                .executes(ctx -> {
                                    ServerPlayer sp = ctx.getSource().getPlayerOrException();
                                    String raw = StringArgumentType.getString(ctx, "mode").toLowerCase(Locale.ROOT);
                                    CultivationLedger.FocusMode mode = switch (raw) {
                                        case "qi", "qi_first" -> CultivationLedger.FocusMode.QI_FIRST;
                                        case "yuan", "yuan_first" -> CultivationLedger.FocusMode.YUAN_FIRST;
                                        default -> null;
                                    };
                                    if (mode == null) {
                                        sp.sendSystemMessage(Component.translatable("message.shanhe.command.bad_focus"));
                                        return 0;
                                    }
                                    sp.getCapability(CultivationProvider.CAPABILITY).ifPresent(cap -> {
                                        cap.ledger().setFocusMode(mode);
                                        ShanheNetwork.sendToPlayer(sp, new SyncCultivationPacket(cap.ledger().toSnapshot()));
                                        sp.sendSystemMessage(Component.translatable("message.shanhe.command.focus_set", mode.name()));
                                    });
                                    return 1;
                                })))
                .then(Commands.literal("cast")
                        .then(Commands.argument("spell", StringArgumentType.word())
                                .executes(ctx -> executeCast(ctx.getSource().getPlayerOrException(),
                                        StringArgumentType.getString(ctx, "spell"), false))
                                .then(Commands.literal("overdraft")
                                        .executes(ctx -> executeCast(ctx.getSource().getPlayerOrException(),
                                                StringArgumentType.getString(ctx, "spell"), true)))))
                .then(Commands.literal("sword_rack")
                        .then(Commands.literal("grant")
                                .then(Commands.argument("pos", BlockPosArgument.blockPos())
                                        .then(Commands.argument("delegate", EntityArgument.player())
                                                .executes(ctx -> {
                                                    ServerPlayer actor = ctx.getSource().getPlayerOrException();
                                                    BlockPos pos = BlockPosArgument.getLoadedBlockPos(ctx, "pos");
                                                    ServerPlayer delegate = EntityArgument.getPlayer(ctx, "delegate");
                                                    if (!(actor.serverLevel().getBlockEntity(pos) instanceof SwordRackBlockEntity rack)) {
                                                        actor.sendSystemMessage(Component.translatable("message.shanhe.command.not_sword_rack"));
                                                        return 0;
                                                    }
                                                    if (!rack.session().canManage(actor.getUUID().toString())) {
                                                        actor.sendSystemMessage(Component.translatable("message.shanhe.sword_rack.no_permission"));
                                                        return 0;
                                                    }
                                                    rack.session().grantDelegate(actor.getUUID().toString(), delegate.getUUID().toString());
                                                    rack.setChanged();
                                                    actor.sendSystemMessage(Component.translatable("message.shanhe.sword_rack.delegate_granted", delegate.getName()));
                                                    return 1;
                                                }))))
                        .then(Commands.literal("revoke")
                                .then(Commands.argument("pos", BlockPosArgument.blockPos())
                                        .then(Commands.argument("delegate", EntityArgument.player())
                                                .executes(ctx -> {
                                                    ServerPlayer actor = ctx.getSource().getPlayerOrException();
                                                    BlockPos pos = BlockPosArgument.getLoadedBlockPos(ctx, "pos");
                                                    ServerPlayer delegate = EntityArgument.getPlayer(ctx, "delegate");
                                                    if (!(actor.serverLevel().getBlockEntity(pos) instanceof SwordRackBlockEntity rack)) {
                                                        actor.sendSystemMessage(Component.translatable("message.shanhe.command.not_sword_rack"));
                                                        return 0;
                                                    }
                                                    if (!rack.session().canManage(actor.getUUID().toString())) {
                                                        actor.sendSystemMessage(Component.translatable("message.shanhe.sword_rack.no_permission"));
                                                        return 0;
                                                    }
                                                    rack.session().revokeDelegate(actor.getUUID().toString(), delegate.getUUID().toString());
                                                    rack.setChanged();
                                                    actor.sendSystemMessage(Component.translatable("message.shanhe.sword_rack.delegate_revoked", delegate.getName()));
                                                    return 1;
                                                }))))
                        .then(Commands.literal("dispatch")
                                .then(Commands.argument("pos", BlockPosArgument.blockPos())
                                        .executes(ctx -> {
                                            ServerPlayer actor = ctx.getSource().getPlayerOrException();
                                            BlockPos pos = BlockPosArgument.getLoadedBlockPos(ctx, "pos");
                                            if (!(actor.serverLevel().getBlockEntity(pos) instanceof SwordRackBlockEntity rack)) {
                                                actor.sendSystemMessage(Component.translatable("message.shanhe.command.not_sword_rack"));
                                                return 0;
                                            }
                                            return rack.dispatchPatrol(actor, 5) ? 1 : 0;
                                        })))
                        .then(Commands.literal("recover")
                                .then(Commands.argument("pos", BlockPosArgument.blockPos())
                                        .executes(ctx -> {
                                            ServerPlayer actor = ctx.getSource().getPlayerOrException();
                                            BlockPos pos = BlockPosArgument.getLoadedBlockPos(ctx, "pos");
                                            if (!(actor.serverLevel().getBlockEntity(pos) instanceof SwordRackBlockEntity rack)) {
                                                actor.sendSystemMessage(Component.translatable("message.shanhe.command.not_sword_rack"));
                                                return 0;
                                            }
                                            return rack.recoverPatrolSword(actor) ? 1 : 0;
                                        }))))
                .then(Commands.literal("pad")
                        .then(Commands.literal("grant")
                                .then(Commands.argument("pos", BlockPosArgument.blockPos())
                                        .then(Commands.argument("player", EntityArgument.player())
                                                .executes(ctx -> {
                                                    ServerPlayer actor = ctx.getSource().getPlayerOrException();
                                                    BlockPos pos = BlockPosArgument.getLoadedBlockPos(ctx, "pos");
                                                    ServerPlayer target = EntityArgument.getPlayer(ctx, "player");
                                                    if (!(actor.serverLevel().getBlockEntity(pos) instanceof TeleportPadBlockEntity pad)) {
                                                        actor.sendSystemMessage(Component.translatable("message.shanhe.command.not_pad"));
                                                        return 0;
                                                    }
                                                    if (!pad.access().grant(actor.getUUID().toString(), target.getUUID().toString())) {
                                                        actor.sendSystemMessage(Component.translatable("message.shanhe.teleport_pad.no_permission"));
                                                        return 0;
                                                    }
                                                    pad.setChanged();
                                                    actor.sendSystemMessage(Component.translatable("message.shanhe.teleport_pad.granted", target.getName()));
                                                    return 1;
                                                }))))
                        .then(Commands.literal("revoke")
                                .then(Commands.argument("pos", BlockPosArgument.blockPos())
                                        .then(Commands.argument("player", EntityArgument.player())
                                                .executes(ctx -> {
                                                    ServerPlayer actor = ctx.getSource().getPlayerOrException();
                                                    BlockPos pos = BlockPosArgument.getLoadedBlockPos(ctx, "pos");
                                                    ServerPlayer target = EntityArgument.getPlayer(ctx, "player");
                                                    if (!(actor.serverLevel().getBlockEntity(pos) instanceof TeleportPadBlockEntity pad)) {
                                                        actor.sendSystemMessage(Component.translatable("message.shanhe.command.not_pad"));
                                                        return 0;
                                                    }
                                                    if (!pad.access().revoke(actor.getUUID().toString(), target.getUUID().toString())) {
                                                        actor.sendSystemMessage(Component.translatable("message.shanhe.teleport_pad.no_permission"));
                                                        return 0;
                                                    }
                                                    pad.setChanged();
                                                    actor.sendSystemMessage(Component.translatable("message.shanhe.teleport_pad.revoked", target.getName()));
                                                    return 1;
                                                }))))
                        .then(Commands.literal("public")
                                .then(Commands.argument("pos", BlockPosArgument.blockPos())
                                        .then(Commands.argument("enabled", BoolArgumentType.bool())
                                                .executes(ctx -> {
                                                    ServerPlayer actor = ctx.getSource().getPlayerOrException();
                                                    BlockPos pos = BlockPosArgument.getLoadedBlockPos(ctx, "pos");
                                                    boolean enabled = BoolArgumentType.getBool(ctx, "enabled");
                                                    if (!(actor.serverLevel().getBlockEntity(pos) instanceof TeleportPadBlockEntity pad)) {
                                                        actor.sendSystemMessage(Component.translatable("message.shanhe.command.not_pad"));
                                                        return 0;
                                                    }
                                                    if (!pad.access().setPublicAccess(actor.getUUID().toString(), enabled)) {
                                                        actor.sendSystemMessage(Component.translatable("message.shanhe.teleport_pad.no_permission"));
                                                        return 0;
                                                    }
                                                    pad.setChanged();
                                                    actor.sendSystemMessage(Component.translatable(
                                                            enabled ? "message.shanhe.teleport_pad.public_on" : "message.shanhe.teleport_pad.public_off"));
                                                    return 1;
                                                })))))
                .then(Commands.literal("puppet")
                        .then(Commands.literal("authorize")
                                .then(Commands.argument("pos", BlockPosArgument.blockPos())
                                        .then(Commands.argument("enabled", BoolArgumentType.bool())
                                                .executes(ctx -> {
                                                    ServerPlayer actor = ctx.getSource().getPlayerOrException();
                                                    BlockPos pos = BlockPosArgument.getLoadedBlockPos(ctx, "pos");
                                                    boolean enabled = BoolArgumentType.getBool(ctx, "enabled");
                                                    if (!(actor.serverLevel().getBlockEntity(pos) instanceof PuppetWorkbenchBlockEntity bench)) {
                                                        actor.sendSystemMessage(Component.translatable("message.shanhe.command.not_puppet"));
                                                        return 0;
                                                    }
                                                    if (!bench.access().setAuthorityEnabled(actor.getUUID().toString(), enabled)) {
                                                        actor.sendSystemMessage(Component.translatable("message.shanhe.puppet_workbench.no_permission"));
                                                        return 0;
                                                    }
                                                    bench.syncSignal();
                                                    actor.sendSystemMessage(Component.translatable(
                                                            enabled ? "message.shanhe.puppet_workbench.auth_on" : "message.shanhe.puppet_workbench.auth_off"));
                                                    return 1;
                                                }))))
                        .then(Commands.literal("grant")
                                .then(Commands.argument("pos", BlockPosArgument.blockPos())
                                        .then(Commands.argument("player", EntityArgument.player())
                                                .executes(ctx -> {
                                                    ServerPlayer actor = ctx.getSource().getPlayerOrException();
                                                    BlockPos pos = BlockPosArgument.getLoadedBlockPos(ctx, "pos");
                                                    ServerPlayer target = EntityArgument.getPlayer(ctx, "player");
                                                    if (!(actor.serverLevel().getBlockEntity(pos) instanceof PuppetWorkbenchBlockEntity bench)) {
                                                        actor.sendSystemMessage(Component.translatable("message.shanhe.command.not_puppet"));
                                                        return 0;
                                                    }
                                                    if (!bench.access().grant(actor.getUUID().toString(), target.getUUID().toString())) {
                                                        actor.sendSystemMessage(Component.translatable("message.shanhe.puppet_workbench.no_permission"));
                                                        return 0;
                                                    }
                                                    bench.setChanged();
                                                    actor.sendSystemMessage(Component.translatable("message.shanhe.puppet_workbench.granted", target.getName()));
                                                    return 1;
                                                }))))
                        .then(Commands.literal("revoke")
                                .then(Commands.argument("pos", BlockPosArgument.blockPos())
                                        .then(Commands.argument("player", EntityArgument.player())
                                                .executes(ctx -> {
                                                    ServerPlayer actor = ctx.getSource().getPlayerOrException();
                                                    BlockPos pos = BlockPosArgument.getLoadedBlockPos(ctx, "pos");
                                                    ServerPlayer target = EntityArgument.getPlayer(ctx, "player");
                                                    if (!(actor.serverLevel().getBlockEntity(pos) instanceof PuppetWorkbenchBlockEntity bench)) {
                                                        actor.sendSystemMessage(Component.translatable("message.shanhe.command.not_puppet"));
                                                        return 0;
                                                    }
                                                    if (!bench.access().revoke(actor.getUUID().toString(), target.getUUID().toString())) {
                                                        actor.sendSystemMessage(Component.translatable("message.shanhe.puppet_workbench.no_permission"));
                                                        return 0;
                                                    }
                                                    bench.setChanged();
                                                    actor.sendSystemMessage(Component.translatable("message.shanhe.puppet_workbench.revoked", target.getName()));
                                                    return 1;
                                                })))))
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

    private static int executeCast(ServerPlayer player, String rawSpell, boolean allowOverdraft) {
        SpellCostRule.CoreSpell spell;
        try {
            spell = SpellCostRule.CoreSpell.valueOf(rawSpell.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            player.sendSystemMessage(Component.translatable("message.shanhe.command.bad_spell"));
            return 0;
        }
        return ShanheSpellCaster.castCoreSpell(player, spell, allowOverdraft) ? 1 : 0;
    }
}
