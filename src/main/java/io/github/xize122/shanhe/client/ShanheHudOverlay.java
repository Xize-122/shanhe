package io.github.xize122.shanhe.client;

import io.github.xize122.shanhe.rules.qi.CultivationSnapshot;
import io.github.xize122.shanhe.rules.qi.Realm;
import io.github.xize122.shanhe.rules.spell.SpiritRootAffinityRule;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraftforge.client.gui.overlay.ForgeGui;

import java.util.Locale;

/**
 * Folded Jade-Bookmark cultivation HUD anchored cleanly in the top-left corner,
 * avoiding health, hunger, armor, hotbar, boss bar, and center crosshair.
 */
public final class ShanheHudOverlay {
    private static final int BG_INK = 0xCC101828;
    private static final int BORDER_BRONZE = 0xFFBD8140;
    private static final int SPINE_AZURITE = 0xFF176972;
    private static final int SPINE_DEBT = 0xFFCD3B30;
    private static final int CORNER_JADE = 0xFF52BE96;
    private static final int TRACK_QI = 0xFF185648;
    private static final int FILL_QI = 0xFF52BE96;
    private static final int FILL_QI_BRIGHT = 0xFFD8FFDD;
    private static final int TRACK_YUAN = 0xFF573623;
    private static final int FILL_YUAN = 0xFFFFDB88;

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
        int boxW = 164;
        boolean hasDebt = snap.demonicDebt() > 0;
        int boxH = hasDebt ? 56 : 44;

        // Outer folded jade-bookmark frame & bronze hairline
        graphics.fill(x - 1, y - 1, x + boxW + 1, y + boxH + 1, BORDER_BRONZE);
        graphics.fill(x, y, x + boxW, y + boxH, BG_INK);

        // Left bookmark spine (switches to vermilion alert on demonic debt) & notched jade corner tick
        int spineColor = hasDebt ? SPINE_DEBT : SPINE_AZURITE;
        graphics.fill(x, y, x + 3, y + boxH, spineColor);
        graphics.fill(x + boxW - 5, y, x + boxW, y + 3, CORNER_JADE);
        graphics.fill(x + boxW - 3, y + 3, x + boxW, y + 5, CORNER_JADE);

        int contentX = x + 7;
        int rowY = y + 4;

        // 1. Realm seal & meditating indicator
        String realmLabel = Component.translatable("hud.shanhe.realm." + realm.name().toLowerCase(Locale.ROOT)).getString();
        String badge = snap.meditating() ? " [" + Component.translatable("hud.shanhe.meditating").getString() + "]" : "";
        int realmColor = snap.meditating() ? FILL_QI_BRIGHT : 0xFFFFDB88;
        graphics.drawString(font, realmLabel + badge, contentX, rowY, realmColor, true);

        // 2. Horizontal notched Personal Qi gauge + numbers
        int maxQi = Math.max(1, realm.maxPersonalQi());
        int eff = SpiritRootAffinityRule.efficiencyPercent(snap.spiritRootCount());
        int barX = contentX;
        int barW = boxW - 12;
        int qiBarY = rowY + 11;
        drawNotchedBar(graphics, barX, qiBarY, barW, 3, snap.personalQi(), maxQi, TRACK_QI, FILL_QI, FILL_QI_BRIGHT);
        String qiLine = Component.translatable("hud.shanhe.qi_line", snap.personalQi(), maxQi, eff).getString();
        graphics.drawString(font, qiLine, contentX, qiBarY + 4, 0xFFAADAE2, true);

        // 3. Horizontal True Yuan gauge + numbers
        int maxYuan = Math.max(1, realm.yuanTarget());
        int yuanBarY = qiBarY + 14;
        drawNotchedBar(graphics, barX, yuanBarY, barW, 3, snap.trueYuan(), maxYuan, TRACK_YUAN, BORDER_BRONZE, FILL_YUAN);
        String yuanLine = Component.translatable("hud.shanhe.yuan_line", snap.trueYuan(), realm.yuanTarget()).getString();
        graphics.drawString(font, yuanLine, contentX, yuanBarY + 4, 0xFFFFDB88, true);

        // 4. Demonic debt locked-notch alert row (monochrome-readable [!] notch + vermilion accent)
        if (hasDebt) {
            int debtY = yuanBarY + 14;
            graphics.fill(contentX, debtY + 1, contentX + 3, debtY + 8, SPINE_DEBT);
            String debtLine = "[!] " + Component.translatable("hud.shanhe.debt_line", snap.demonicDebt()).getString();
            graphics.drawString(font, debtLine, contentX + 5, debtY, 0xFFFF887A, true);
        }
    }

    private static void drawNotchedBar(
            GuiGraphics graphics,
            int x,
            int y,
            int width,
            int height,
            int value,
            int max,
            int trackColor,
            int fillColor,
            int tipColor
    ) {
        graphics.fill(x, y, x + width, y + height, trackColor);
        int clamped = Math.max(0, Math.min(max, value));
        int fillW = max > 0 ? Math.round((clamped / (float) max) * width) : 0;
        if (fillW > 0) {
            graphics.fill(x, y, x + fillW, y + height, fillColor);
            if (fillW >= 2) {
                graphics.fill(x + fillW - 1, y, x + fillW, y + height, tipColor);
            }
        }
        // Leave 1px notch tick at midpoint to distinguish segmented meter in grayscale
        int midX = x + width / 2;
        graphics.fill(midX, y, midX + 1, y + height, BG_INK);
    }
}
