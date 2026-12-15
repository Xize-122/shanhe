package io.github.xize122.shanhe.client;

import io.github.xize122.shanhe.rules.qi.CultivationSnapshot;
import io.github.xize122.shanhe.rules.qi.Realm;
import io.github.xize122.shanhe.rules.spell.SpiritRootAffinityRule;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraftforge.client.gui.overlay.ForgeGui;

public final class ShanheHudOverlay {
    private ShanheHudOverlay() {}

    public static void render(ForgeGui gui, GuiGraphics graphics, float partialTick, int screenWidth, int screenHeight) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui || mc.options.renderDebug) {
            return;
        }
        CultivationSnapshot snap = ClientCultivationCache.latest();
        if (snap == null) {
            return;
        }
        Realm realm = Realm.fromIndex(snap.realmIndex());
        Font font = mc.font;

        int x = 8;
        int y = 8;
        int boxW = 152;
        int boxH = snap.demonicDebt() > 0 ? 48 : 38;
        graphics.fill(x - 3, y - 3, x + boxW, y + boxH, 0x8810141A);

        String realmLabel = Component.translatable("hud.shanhe.realm." + realm.name().toLowerCase(java.util.Locale.ROOT)).getString();
        String badge = snap.meditating() ? " [" + Component.translatable("hud.shanhe.meditating").getString() + "]" : "";
        graphics.drawString(font, realmLabel + badge, x, y, 0xFFE6D59C, true);

        int maxQi = Math.max(1, realm.maxPersonalQi());
        int eff = SpiritRootAffinityRule.efficiencyPercent(snap.spiritRootCount());
        String qiLine = Component.translatable("hud.shanhe.qi_line", snap.personalQi(), maxQi, eff).getString();
        graphics.drawString(font, qiLine, x, y + 11, 0xFF8BE2F0, true);

        String yuanLine = Component.translatable("hud.shanhe.yuan_line", snap.trueYuan(), realm.yuanTarget()).getString();
        graphics.drawString(font, yuanLine, x, y + 22, 0xFFB8E89A, true);

        if (snap.demonicDebt() > 0) {
            String debtLine = Component.translatable("hud.shanhe.debt_line", snap.demonicDebt()).getString();
            graphics.drawString(font, debtLine, x, y + 33, 0xFFFF7A7A, true);
        }
    }
}
