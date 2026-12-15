package io.github.xize122.shanhe.content.spell;

import io.github.xize122.shanhe.api.ShanheConstants;
import io.github.xize122.shanhe.content.block.SpiritCropBlock;
import io.github.xize122.shanhe.content.blockentity.AlchemyFurnaceBlockEntity;
import io.github.xize122.shanhe.content.blockentity.GatheringEyeBlockEntity;
import io.github.xize122.shanhe.content.blockentity.GuardianEyeBlockEntity;
import io.github.xize122.shanhe.content.blockentity.LightningPillarBlockEntity;
import io.github.xize122.shanhe.content.blockentity.ObservatoryArmillaryBlockEntity;
import io.github.xize122.shanhe.content.blockentity.SpiritBeastNestBlockEntity;
import io.github.xize122.shanhe.content.capability.CultivationProvider;
import io.github.xize122.shanhe.content.item.HotIronSwordBlankItem;
import io.github.xize122.shanhe.content.item.PlainIronSwordItem;
import io.github.xize122.shanhe.content.worlddata.UniqueArtifactSavedData;
import io.github.xize122.shanhe.platform.network.ShanheNetwork;
import io.github.xize122.shanhe.platform.network.SyncCultivationPacket;
import io.github.xize122.shanhe.platform.registry.ShanheBlocks;
import io.github.xize122.shanhe.platform.registry.ShanheItems;
import io.github.xize122.shanhe.platform.registry.ShanheSounds;
import io.github.xize122.shanhe.rules.furnace.AlchemyFurnaceRule;
import io.github.xize122.shanhe.rules.profession.LightningPillarRule;
import io.github.xize122.shanhe.rules.qi.GoldenCoreBreakthroughRule;
import io.github.xize122.shanhe.rules.qi.Realm;
import io.github.xize122.shanhe.rules.spell.RobeUpkeepRule;
import io.github.xize122.shanhe.rules.spell.SpellCastRule;
import io.github.xize122.shanhe.rules.spell.SpellCostRule;
import io.github.xize122.shanhe.rules.sword.JianqiuCutRule;
import io.github.xize122.shanhe.rules.sword.UniqueArtifactLedger;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Live server-side execution router for the 8 core spells in {@link SpellCostRule.CoreSpell}.
 * Enforces RobeUpkeepRule, ChargeContext anti-double-charge, Golden Core breakthrough lock,
 * demonic debt overdraft, and real world effects (including PAID_THUNDER_SPELL on LightningPillar).
 */
public final class ShanheSpellCaster {
    public static final String TAG_ROBE_TIER = "shanhe_robe_tier";

    private ShanheSpellCaster() {}

    public static RobeUpkeepRule.RobeTier detectRobeTier(ServerPlayer player) {
        if (player == null) {
            return RobeUpkeepRule.RobeTier.NONE;
        }
        ItemStack chest = player.getItemBySlot(EquipmentSlot.CHEST);
        if (chest.isEmpty() || !chest.hasTag()) {
            return RobeUpkeepRule.RobeTier.NONE;
        }
        int tier = chest.getTag().getInt(TAG_ROBE_TIER);
        if (tier >= 2) {
            return RobeUpkeepRule.RobeTier.CLOUD_SILK;
        }
        if (tier == 1) {
            return RobeUpkeepRule.RobeTier.PLAIN_LINEN;
        }
        return RobeUpkeepRule.RobeTier.NONE;
    }

    public static boolean castCoreSpell(ServerPlayer player, SpellCostRule.CoreSpell spell, boolean allowOverdraft) {
        if (!(player.level() instanceof ServerLevel sl)) {
            return false;
        }
        boolean[] success = {false};
        player.getCapability(CultivationProvider.CAPABILITY).ifPresent(cap -> {
            Realm realm = cap.ledger().realm();
            int qiBefore = cap.ledger().personalQi();
            boolean inBreakthrough = cap.goldenCoreChallenge().status() == GoldenCoreBreakthroughRule.Status.IN_PROGRESS;
            RobeUpkeepRule.RobeTier robeTier = detectRobeTier(player);

            if (!checkSpellPrerequisite(player, sl, spell)) {
                return;
            }

            SpellCastRule.CastOutcome outcome = SpellCastRule.attemptCast(
                    cap.ledger(),
                    spell,
                    robeTier,
                    inBreakthrough,
                    allowOverdraft,
                    new SpellCostRule.ChargeContext()
            );

            if (!outcome.succeeded()) {
                String failKey = switch (outcome.failure()) {
                    case MORTAL_OR_REALM_TOO_LOW -> "message.shanhe.spell.realm_too_low";
                    case ACTIVE_BREAKTHROUGH_LOCKED -> "message.shanhe.spell.blocked_breakthrough";
                    case INSUFFICIENT_QI -> "message.shanhe.spell.low_qi";
                    default -> "message.shanhe.spell.failed";
                };
                player.displayClientMessage(Component.translatable(failKey, outcome.totalCost(), qiBefore), true);
                return;
            }

            executeWorldEffect(player, sl, spell, realm, qiBefore, outcome);
            ShanheNetwork.sendToPlayer(player, new SyncCultivationPacket(cap.ledger().toSnapshot()));
            player.sendSystemMessage(Component.translatable(
                    "message.shanhe.spell.cast_ok",
                    spell.name().toLowerCase(Locale.ROOT),
                    outcome.totalCost(),
                    outcome.debtIncurred()
            ));
            success[0] = true;
        });
        return success[0];
    }

    private static boolean checkSpellPrerequisite(ServerPlayer player, ServerLevel sl, SpellCostRule.CoreSpell spell) {
        return switch (spell) {
            case SWORD_JIANQIU -> {
                if (!(player.getMainHandItem().getItem() instanceof PlainIronSwordItem)
                        && !(player.getOffhandItem().getItem() instanceof PlainIronSwordItem)) {
                    player.displayClientMessage(Component.translatable("message.shanhe.spell.need_sword"), true);
                    yield false;
                }
                yield true;
            }
            case FORGING_QUENCH_SURGE -> {
                boolean hasBlank = player.getMainHandItem().getItem() instanceof HotIronSwordBlankItem
                        || player.getOffhandItem().getItem() instanceof HotIronSwordBlankItem;
                boolean nearWater = findNearbyQuenchWater(sl, player.blockPosition(), 4) != null;
                if (!hasBlank || !nearWater) {
                    player.displayClientMessage(Component.translatable("message.shanhe.spell.need_blank_and_water"), true);
                    yield false;
                }
                yield true;
            }
            case TALISMAN_SEAL -> {
                if (findInventorySlot(player.getInventory(), ShanheItems.SPIRIT_PAPER.get()) < 0
                        || (findInventorySlot(player.getInventory(), ShanheItems.BASIC_SPIRIT_INK.get()) < 0
                        && findInventorySlot(player.getInventory(), ShanheItems.COARSE_SPIRIT_INK.get()) < 0)) {
                    player.displayClientMessage(Component.translatable("message.shanhe.spell.need_paper_and_ink"), true);
                    yield false;
                }
                yield true;
            }
            case THUNDER_STRIKE -> {
                if (findNearestBlockEntity(sl, player.blockPosition(), 8, LightningPillarBlockEntity.class) == null) {
                    player.displayClientMessage(Component.translatable("message.shanhe.spell.no_target_facility"), true);
                    yield false;
                }
                yield true;
            }
            default -> true;
        };
    }

    private static void executeWorldEffect(
            ServerPlayer player,
            ServerLevel sl,
            SpellCostRule.CoreSpell spell,
            Realm realm,
            int qiBefore,
            SpellCastRule.CastOutcome outcome
    ) {
        BlockPos origin = player.blockPosition();
        switch (spell) {
            case SWORD_JIANQIU -> {
                ItemStack sword = player.getMainHandItem().getItem() instanceof PlainIronSwordItem
                        ? player.getMainHandItem()
                        : player.getOffhandItem();
                runJianqiuSweep(player, sl, sword, realm, Math.max(ShanheConstants.JIANQIU_QI_COST, qiBefore), outcome.totalCost());
            }
            case FORMATION_PULSE -> {
                int updated = 0;
                for (BlockPos p : BlockPos.betweenClosed(origin.offset(-8, -4, -8), origin.offset(8, 4, 8))) {
                    if (sl.getBlockEntity(p) instanceof GatheringEyeBlockEntity eye) {
                        eye.evaluateNetwork();
                        updated++;
                    } else if (sl.getBlockEntity(p) instanceof GuardianEyeBlockEntity ge) {
                        ge.syncSignal();
                        updated++;
                    }
                }
                player.displayClientMessage(Component.translatable("message.shanhe.spell.formation_pulse", updated), true);
            }
            case ALCHEMY_FIRE_CONTROL -> {
                AlchemyFurnaceBlockEntity furnace = findNearestBlockEntity(sl, origin, 4, AlchemyFurnaceBlockEntity.class);
                if (furnace != null && furnace.rule().activeRecipe() != null
                        && furnace.accessPolicy().hasPermission(player.getUUID().toString(),
                        io.github.xize122.shanhe.rules.furnace.FurnaceAccessPolicy.Permission.ADJUST_TEMP)) {
                    int stageTemp = furnace.rule().activeRecipe().stageTargetTemp(furnace.rule().roundProgress());
                    furnace.rule().adjustDamper(stageTemp);
                    furnace.syncBlockState();
                    furnace.setChanged();
                    player.displayClientMessage(Component.translatable("message.shanhe.spell.alchemy_fire_control", stageTemp), true);
                } else {
                    player.displayClientMessage(Component.translatable("message.shanhe.spell.no_target_facility"), true);
                }
            }
            case FORGING_QUENCH_SURGE -> {
                InteractionHand hand = player.getMainHandItem().getItem() instanceof HotIronSwordBlankItem
                        ? InteractionHand.MAIN_HAND
                        : InteractionHand.OFF_HAND;
                ItemStack blank = player.getItemInHand(hand);
                if (blank.getItem() instanceof HotIronSwordBlankItem) {
                    UniqueArtifactLedger.ArtifactEntry entry = UniqueArtifactSavedData.get(sl)
                            .registerNew(player.getUUID().toString());
                    ItemStack sword = new ItemStack(ShanheItems.PLAIN_IRON_SWORD.get());
                    if (entry != null) {
                        PlainIronSwordItem.initUniqueTag(sword, entry.uid(), entry.generation());
                    }
                    if (!player.getAbilities().instabuild) {
                        blank.shrink(1);
                    }
                    if (!player.getInventory().add(sword)) {
                        player.drop(sword, false);
                    }
                    sl.playSound(null, origin, SoundEvents.FIRE_EXTINGUISH, SoundSource.PLAYERS, 0.8f, 1.1f);
                }
            }
            case TALISMAN_SEAL -> {
                int paperSlot = findInventorySlot(player.getInventory(), ShanheItems.SPIRIT_PAPER.get());
                int inkSlot = findInventorySlot(player.getInventory(), ShanheItems.BASIC_SPIRIT_INK.get());
                if (inkSlot < 0) {
                    inkSlot = findInventorySlot(player.getInventory(), ShanheItems.COARSE_SPIRIT_INK.get());
                }
                if (!player.getAbilities().instabuild && paperSlot >= 0 && inkSlot >= 0) {
                    player.getInventory().getItem(paperSlot).shrink(1);
                    player.getInventory().getItem(inkSlot).shrink(1);
                }
                ItemStack talisman = new ItemStack(ShanheItems.PRACTICE_TALISMAN.get());
                if (!player.getInventory().add(talisman)) {
                    player.drop(talisman, false);
                }
            }
            case STARLIGHT_FOCUS -> {
                ObservatoryArmillaryBlockEntity arm = findNearestBlockEntity(sl, origin, 8, ObservatoryArmillaryBlockEntity.class);
                if (arm != null) {
                    int strength = arm.evaluateStarlightChain(sl);
                    player.displayClientMessage(Component.translatable("message.shanhe.observatory_armillary.beam", strength), true);
                } else {
                    player.displayClientMessage(Component.translatable("message.shanhe.spell.no_target_facility"), true);
                }
            }
            case BEAST_CALL -> {
                SpiritBeastNestBlockEntity nest = findNearestBlockEntity(sl, origin, 12, SpiritBeastNestBlockEntity.class);
                if (nest != null) {
                    player.displayClientMessage(Component.translatable("message.shanhe.spirit_beast_nest.status",
                            nest.rule().stamina(), nest.rule().maxStamina(), nest.rule().feedProgress()), true);
                } else {
                    player.displayClientMessage(Component.translatable("message.shanhe.spell.no_target_facility"), true);
                }
            }
            case THUNDER_STRIKE -> {
                LightningPillarBlockEntity pillar = findNearestBlockEntity(sl, origin, 8, LightningPillarBlockEntity.class);
                if (pillar != null) {
                    int added = pillar.rule().addChargeAttempt(LightningPillarRule.TriggerSource.PAID_THUNDER_SPELL);
                    if (added > 0) {
                        pillar.setChanged();
                        sl.updateNeighbourForOutputSignal(pillar.getBlockPos(), pillar.getBlockState().getBlock());
                    }
                    sl.playSound(null, pillar.getBlockPos(), SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.PLAYERS, 0.7f, 1.2f);
                    player.displayClientMessage(Component.translatable("message.shanhe.lightning_pillar.status",
                            pillar.rule().storedCharge(), LightningPillarRule.MAX_CHARGE), true);
                }
            }
        }
    }

    public static void runJianqiuSweep(
            ServerPlayer player,
            ServerLevel sl,
            ItemStack sword,
            Realm realm,
            int qiForRule,
            int paidCost
    ) {
        Direction facing = player.getDirection();
        BlockPos origin = player.blockPosition();
        int scanRange = realm.index() >= Realm.GOLDEN_CORE.index()
                ? 4
                : ShanheConstants.JIANQIU_RANGE_QI_CONDENSATION;
        List<BlockPos> targets = new ArrayList<>();
        List<JianqiuCutRule.StepCell> cells = new ArrayList<>();
        for (int step = 1; step <= scanRange; step++) {
            BlockPos p = origin.relative(facing, step);
            targets.add(p);
            BlockState st = sl.getBlockState(p);
            boolean isCrop = st.getBlock() instanceof CropBlock;
            boolean blocked = !isCrop && !st.getCollisionShape(sl, p).isEmpty();
            boolean mature = (st.getBlock() instanceof SpiritCropBlock sc && sc.isMaxAge(st))
                    || (st.getBlock() instanceof CropBlock vc && vc.isMaxAge(st));
            cells.add(new JianqiuCutRule.StepCell(blocked, mature, false));
        }

        JianqiuCutRule.MultiCutOutcome outcome = JianqiuCutRule.evaluateMulti(realm, qiForRule, cells);
        if (!outcome.executed()) {
            return;
        }
        sl.playSound(null, origin, ShanheSounds.SWORD_JIANQIU.get(), SoundSource.PLAYERS, 0.8f, 1.1f);

        int harvestedCount = 0;
        for (int idx : outcome.harvestedIndices()) {
            BlockPos cropPos = targets.get(idx);
            BlockState cropState = sl.getBlockState(cropPos);
            if (cropState.getBlock() instanceof SpiritCropBlock sc && sc.isMaxAge(cropState)) {
                Block.popResource(sl, cropPos, sc.createHarvestDrop());
                sl.setBlock(cropPos, sc.getStateForAge(0), 2);
                harvestedCount++;
            } else if (cropState.getBlock() instanceof CropBlock vc && vc.isMaxAge(cropState)) {
                Block.dropResources(cropState, sl, cropPos, null, player, sword);
                sl.setBlock(cropPos, vc.getStateForAge(0), 2);
                harvestedCount++;
            }
        }

        if (harvestedCount > 1) {
            player.displayClientMessage(Component.translatable("message.shanhe.jianqiu.harvested_multi", harvestedCount, paidCost), true);
        } else if (harvestedCount == 1) {
            player.displayClientMessage(Component.translatable("message.shanhe.jianqiu.harvested", paidCost), true);
        } else if (outcome.stoppedByObstacle()) {
            player.displayClientMessage(Component.translatable("message.shanhe.jianqiu.blocked", paidCost), true);
        } else {
            player.displayClientMessage(Component.translatable("message.shanhe.jianqiu.empty", paidCost), true);
        }
    }

    private static BlockPos findNearbyQuenchWater(ServerLevel sl, BlockPos center, int radius) {
        for (BlockPos p : BlockPos.betweenClosed(center.offset(-radius, -2, -radius), center.offset(radius, 2, radius))) {
            BlockState st = sl.getBlockState(p);
            if (st.is(ShanheBlocks.SPRING_QUENCH_TROUGH.get())
                    || (st.is(Blocks.WATER_CAULDRON) && st.getValue(LayeredCauldronBlock.LEVEL) > 0)
                    || st.is(Blocks.WATER)) {
                return p.immutable();
            }
        }
        return null;
    }

    private static int findInventorySlot(Inventory inv, Item target) {
        for (int i = 0; i < inv.getContainerSize(); i++) {
            if (inv.getItem(i).is(target)) {
                return i;
            }
        }
        return -1;
    }

    private static <T> T findNearestBlockEntity(ServerLevel sl, BlockPos origin, int radius, Class<T> type) {
        T best = null;
        double bestDist = Double.MAX_VALUE;
        for (BlockPos p : BlockPos.betweenClosed(origin.offset(-radius, -3, -radius), origin.offset(radius, 3, radius))) {
            if (!sl.shouldTickBlocksAt(p)) continue;
            var be = sl.getBlockEntity(p);
            if (type.isInstance(be)) {
                double d = p.distSqr(origin);
                if (d < bestDist) {
                    bestDist = d;
                    best = type.cast(be);
                }
            }
        }
        return best;
    }
}
