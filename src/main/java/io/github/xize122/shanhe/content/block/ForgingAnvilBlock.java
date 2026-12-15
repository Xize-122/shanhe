package io.github.xize122.shanhe.content.block;

import io.github.xize122.shanhe.content.capability.CultivationProvider;
import io.github.xize122.shanhe.content.item.PlainIronSwordItem;
import io.github.xize122.shanhe.platform.network.ShanheNetwork;
import io.github.xize122.shanhe.platform.network.SyncCultivationPacket;
import io.github.xize122.shanhe.platform.registry.ShanheItems;
import io.github.xize122.shanhe.rules.qi.Realm;
import io.github.xize122.shanhe.rules.sword.ArtifactReforgeRule;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Forging Anvil (锻灵台): repairs blunt damaged artifact embryos with Spirit Copper Ingots
 * or reinforces cooled blades while preserving enchantments and anvil RepairCost.
 */
public final class ForgingAnvilBlock extends Block {
    private static final VoxelShape SHAPE = Block.box(2.0, 0.0, 2.0, 14.0, 14.0, 14.0);

    public ForgingAnvilBlock() {
        super(BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(4.0f, 10.0f)
                .sound(SoundType.ANVIL)
                .noOcclusion());
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        ItemStack held = player.getItemInHand(hand);
        if (level.isClientSide) return InteractionResult.SUCCESS;
        if (!(player instanceof ServerPlayer sp)) return InteractionResult.PASS;
        if (held.getItem() instanceof PlainIronSwordItem) {
            CompoundTag tag = held.getOrCreateTag();
            int curGrade = Math.max(1, tag.getInt(PlainIronSwordItem.TAG_GRADE));
            int curMax = held.getMaxDamage();
            int curDur = PlainIronSwordItem.isDamagedEmbryo(held) ? 0 : Math.max(0, curMax - held.getDamageValue());
            ArtifactReforgeRule.ArtifactState artState = new ArtifactReforgeRule.ArtifactState(
                    tag.getString(PlainIronSwordItem.TAG_UID),
                    curGrade, curMax, curDur, PlainIronSwordItem.isDamagedEmbryo(held),
                    curGrade, tag.getInt("RepairCost"),
                    tag.contains("Enchantments") ? tag.get("Enchantments").getAsString() : "",
                    tag.getInt(PlainIronSwordItem.TAG_HISTORY)
            );

            if (artState.damagedEmbryo()) {
                int copperCount = countItem(sp, ShanheItems.SPIRIT_COPPER_INGOT.get());
                if (copperCount < 1 && !sp.getAbilities().instabuild) {
                    sp.displayClientMessage(Component.translatable("message.shanhe.forging_anvil.need_copper"), true);
                    return InteractionResult.CONSUME;
                }
                sp.getCapability(CultivationProvider.CAPABILITY).ifPresent(cap -> {
                    int qiAvail = sp.getAbilities().instabuild ? 20 : cap.ledger().personalQi();
                    ArtifactReforgeRule.ArtifactState repaired = ArtifactReforgeRule.repairDamagedArtifactEmbryo(artState, Math.max(1, copperCount), qiAvail, 9);
                    if (repaired == null) {
                        sp.displayClientMessage(Component.translatable("message.shanhe.forging_anvil.need_qi", 20), true);
                        return;
                    }
                    if (!sp.getAbilities().instabuild) {
                        consumeItem(sp, ShanheItems.SPIRIT_COPPER_INGOT.get(), 1);
                        cap.ledger().setPersonalQi(cap.ledger().personalQi() - 20);
                        ShanheNetwork.sendToPlayer(sp, new SyncCultivationPacket(cap.ledger().toSnapshot()));
                    }
                    tag.putInt(PlainIronSwordItem.TAG_DAMAGED, 0);
                    held.setDamageValue(0);
                    tag.putInt(PlainIronSwordItem.TAG_HISTORY, repaired.historyMarks());
                    sp.displayClientMessage(Component.translatable("message.shanhe.forging_anvil.repaired"), true);
                });
                return InteractionResult.CONSUME;
            }

            if (curGrade == 1 && countItem(sp, ShanheItems.STAR_IRON_INGOT.get()) >= 2) {
                sp.getCapability(CultivationProvider.CAPABILITY).ifPresent(cap -> {
                    int qiAvail = sp.getAbilities().instabuild ? 90 : cap.ledger().personalQi();
                    ArtifactReforgeRule.ArtifactState upgraded = ArtifactReforgeRule.upgradeToSpiritTier(artState, 2, qiAvail, 12, true);
                    if (upgraded == null) {
                        sp.displayClientMessage(Component.translatable("message.shanhe.forging_anvil.need_qi", 90), true);
                        return;
                    }
                    if (!sp.getAbilities().instabuild) {
                        consumeItem(sp, ShanheItems.STAR_IRON_INGOT.get(), 2);
                        cap.ledger().setPersonalQi(cap.ledger().personalQi() - 90);
                        ShanheNetwork.sendToPlayer(sp, new SyncCultivationPacket(cap.ledger().toSnapshot()));
                    }
                    tag.putInt(PlainIronSwordItem.TAG_GRADE, upgraded.grade());
                    tag.putInt(PlainIronSwordItem.TAG_HISTORY, upgraded.historyMarks());
                    held.setDamageValue(0);
                    sp.displayClientMessage(Component.translatable("message.shanhe.forging_anvil.upgraded_spirit"), true);
                });
                return InteractionResult.CONSUME;
            }

            if (curGrade == 2 && countItem(sp, ShanheItems.STAR_IRON_INGOT.get()) >= 3
                    && countItem(sp, ShanheItems.SPIRIT_SPRING_WATER_BOTTLE.get()) >= 1) {
                sp.getCapability(CultivationProvider.CAPABILITY).ifPresent(cap -> {
                    if (cap.ledger().realm().index() < Realm.GOLDEN_CORE.index() && !sp.getAbilities().instabuild) {
                        sp.displayClientMessage(Component.translatable("message.shanhe.forging_anvil.need_golden_core"), true);
                        return;
                    }
                    int qiAvail = sp.getAbilities().instabuild ? 240 : cap.ledger().personalQi();
                    ArtifactReforgeRule.ArtifactState consecrated = ArtifactReforgeRule.consecrateGoldenCore(artState, 3, 1, qiAvail);
                    if (consecrated == null) {
                        sp.displayClientMessage(Component.translatable("message.shanhe.forging_anvil.need_qi", 240), true);
                        return;
                    }
                    if (!sp.getAbilities().instabuild) {
                        consumeItem(sp, ShanheItems.STAR_IRON_INGOT.get(), 3);
                        consumeItem(sp, ShanheItems.SPIRIT_SPRING_WATER_BOTTLE.get(), 1);
                        ItemStack bottle = new ItemStack(Items.GLASS_BOTTLE, 1);
                        if (!sp.getInventory().add(bottle)) sp.drop(bottle, false);
                        cap.ledger().setPersonalQi(cap.ledger().personalQi() - 240);
                        ShanheNetwork.sendToPlayer(sp, new SyncCultivationPacket(cap.ledger().toSnapshot()));
                    }
                    tag.putInt(PlainIronSwordItem.TAG_GRADE, consecrated.grade());
                    tag.putInt(PlainIronSwordItem.TAG_HISTORY, consecrated.historyMarks());
                    held.setDamageValue(0);
                    sp.displayClientMessage(Component.translatable("message.shanhe.forging_anvil.consecrated_fabao"), true);
                });
                return InteractionResult.CONSUME;
            }
        }
        sp.displayClientMessage(Component.translatable("message.shanhe.forging_anvil.hint"), true);
        return InteractionResult.CONSUME;
    }

    private static int countItem(ServerPlayer sp, Item item) {
        int total = 0;
        for (int i = 0; i < sp.getInventory().getContainerSize(); i++) {
            ItemStack st = sp.getInventory().getItem(i);
            if (st.is(item)) total += st.getCount();
        }
        return total;
    }

    private static void consumeItem(ServerPlayer sp, Item item, int count) {
        int left = count;
        for (int i = 0; i < sp.getInventory().getContainerSize() && left > 0; i++) {
            ItemStack st = sp.getInventory().getItem(i);
            if (st.is(item)) {
                int take = Math.min(left, st.getCount());
                st.shrink(take);
                left -= take;
            }
        }
    }
}
