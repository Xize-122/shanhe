package io.github.xize122.shanhe.rules;

import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.*;

final class BatchBAssetsAndStoryboardTest {
    private static final Path ASSETS = Path.of("src/main/resources/assets/shanhe");

    @Test
    void allFortyTwoBatchBSpritesAre16x16AndDistinctWithZeroGreenDregs() throws Exception {
        List<String> blockTex = List.of(
                "seedling_basin_pot", "seedling_basin_soil", "seedling_basin_soil_active",
                "seedling_basin_soil_ready", "seedling_basin_sprout_1", "seedling_basin_sprout_2",
                "herb_drying_rack_wood", "herb_drying_rack_tray_0", "herb_drying_rack_tray_1",
                "herb_drying_rack_tray_2", "herb_drying_rack_bundle_fresh", "herb_drying_rack_bundle_dried",
                "spirit_farmland_dry", "spirit_farmland_moist", "spirit_farmland_infused",
                "xisui_herb_crop_0", "xisui_herb_crop_1", "xisui_herb_crop_2", "xisui_herb_crop_3",
                "ninglu_flower_crop_0", "ninglu_flower_crop_1", "ninglu_flower_crop_2", "ninglu_flower_crop_3",
                "spirit_grain_crop_0", "spirit_grain_crop_1", "spirit_grain_crop_2", "spirit_grain_crop_3",
                "sword_rack", "sword_rack_detail"
        );
        List<String> itemTex = List.of(
                "xisui_herb_seeds", "ninglu_flower_seeds", "spirit_grain_seeds",
                "fresh_xisui_herb", "fresh_xisui_herb_mid", "fresh_xisui_herb_low",
                "fresh_ninglu_flower", "fresh_ninglu_flower_mid", "fresh_ninglu_flower_low",
                "dried_xisui_herb", "dried_ninglu_flower", "spirit_grain", "withered_herb_dregs"
        );
        assertEquals(42, blockTex.size() + itemTex.size());

        for (String name : blockTex) {
            BufferedImage img = readPng(ASSETS.resolve("textures/block/" + name + ".png"));
            assertEquals(16, img.getWidth(), name);
            assertEquals(16, img.getHeight(), name);
        }
        for (String name : itemTex) {
            BufferedImage img = readPng(ASSETS.resolve("textures/item/" + name + ".png"));
            assertEquals(16, img.getWidth(), name);
            assertEquals(16, img.getHeight(), name);
        }

        // Verify withered_herb_dregs contains ZERO green pixels
        BufferedImage dregs = readPng(ASSETS.resolve("textures/item/withered_herb_dregs.png"));
        for (int y = 0; y < 16; y++) {
            for (int x = 0; x < 16; x++) {
                int argb = dregs.getRGB(x, y);
                int a = (argb >>> 24) & 0xFF;
                if (a > 0) {
                    int r = (argb >>> 16) & 0xFF;
                    int g = (argb >>> 8) & 0xFF;
                    int b = argb & 0xFF;
                    assertFalse(g > r && g > b, "withered_herb_dregs must have ZERO green sprout pixels");
                }
            }
        }

        // Verify distinct sprites across farmland tiers, herb freshness tiers, and crop growth stages
        assertImagesDiffer("textures/block/spirit_farmland_dry.png", "textures/block/spirit_farmland_moist.png");
        assertImagesDiffer("textures/block/spirit_farmland_moist.png", "textures/block/spirit_farmland_infused.png");
        assertImagesDiffer("textures/item/fresh_xisui_herb.png", "textures/item/fresh_xisui_herb_mid.png");
        assertImagesDiffer("textures/item/fresh_xisui_herb_mid.png", "textures/item/fresh_xisui_herb_low.png");
        assertImagesDiffer("textures/item/fresh_ninglu_flower.png", "textures/item/fresh_ninglu_flower_mid.png");
        assertImagesDiffer("textures/item/fresh_ninglu_flower_mid.png", "textures/item/fresh_ninglu_flower_low.png");
        assertImagesDiffer("textures/block/xisui_herb_crop_2.png", "textures/block/xisui_herb_crop_3.png");
        assertImagesDiffer("textures/block/ninglu_flower_crop_2.png", "textures/block/ninglu_flower_crop_3.png");
        assertImagesDiffer("textures/block/spirit_grain_crop_2.png", "textures/block/spirit_grain_crop_3.png");
    }

    @Test
    void batchBModelsAndBlockstatesSatisfyMc1201ConstraintsAndZeroMasterLeak() throws Exception {
        // spirit_farmland covers all 32 moisture x qi_infused variants
        String farmlandBs = Files.readString(ASSETS.resolve("blockstates/spirit_farmland.json"), StandardCharsets.UTF_8);
        for (int m = 0; m <= 7; m++) {
            for (int q = 0; q <= 3; q++) {
                assertTrue(farmlandBs.contains("\"moisture=" + m + ",qi_infused=" + q + "\""),
                        "Missing variant moisture=" + m + ",qi_infused=" + q);
            }
        }
        assertTrue(farmlandBs.contains("shanhe:block/spirit_farmland_infused"));

        // Verify legal rotation angles and cutout render_type on transparent models
        List<String> cutoutModels = List.of(
                "models/block/seedling_basin_0.json", "models/block/seedling_basin_1.json", "models/block/seedling_basin_2.json",
                "models/block/herb_drying_rack_0.json", "models/block/herb_drying_rack_1.json", "models/block/herb_drying_rack_2.json",
                "models/block/xisui_herb_crop_0.json", "models/block/xisui_herb_crop_3.json",
                "models/block/ninglu_flower_crop_0.json", "models/block/ninglu_flower_crop_3.json",
                "models/block/spirit_grain_crop_0.json", "models/block/spirit_grain_crop_3.json",
                "models/block/sword_rack.json", "models/block/sword_rack_occupied.json"
        );
        Pattern anglePat = Pattern.compile("\"angle\"\\s*:\\s*([-0-9.]+)");
        for (String rel : cutoutModels) {
            String content = Files.readString(ASSETS.resolve(rel), StandardCharsets.UTF_8);
            assertTrue(content.contains("\"render_type\": \"minecraft:cutout\""), "Missing cutout render_type in " + rel);
            Matcher m = anglePat.matcher(content);
            while (m.find()) {
                double ang = Double.parseDouble(m.group(1));
                assertTrue(ang == -45.0 || ang == -22.5 || ang == 0.0 || ang == 22.5 || ang == 45.0,
                        "Illegal MC 1.20.1 angle " + ang + " in " + rel);
            }
        }

        // Large reference sheets must exist in code-handoff/art/batch-b/ and NEVER inside src/main/resources/
        assertTrue(Files.exists(Path.of("code-handoff/art/batch-b/batch_b_orthographic_sheet.png")));
        assertTrue(Files.exists(Path.of("code-handoff/art/batch-b/batch_b_jianqiu_storyboard.png")));
        assertTrue(Files.exists(Path.of("code-handoff/art/batch-b/batch_b_pixel_audit.png")));
        assertTrue(Files.exists(Path.of("code-handoff/art/BATCH_B_REPORT.md")));
        try (var walk = Files.walk(ASSETS)) {
            long leaked = walk.filter(p -> p.toString().endsWith(".png"))
                    .filter(p -> {
                        try {
                            BufferedImage img = ImageIO.read(p.toFile());
                            return img != null && (img.getWidth() > 32 || img.getHeight() > 32);
                        } catch (IOException e) {
                            return true;
                        }
                    }).count();
            assertEquals(0, leaked, "No oversized master/concept image may reside under assets/shanhe");
        }
    }

    private static BufferedImage readPng(Path path) throws Exception {
        assertTrue(Files.exists(path), "Missing PNG: " + path);
        BufferedImage img = ImageIO.read(path.toFile());
        assertNotNull(img, "Unreadable PNG: " + path);
        return img;
    }

    private static void assertImagesDiffer(String relA, String relB) throws Exception {
        BufferedImage a = readPng(ASSETS.resolve(relA));
        BufferedImage b = readPng(ASSETS.resolve(relB));
        boolean diff = false;
        for (int y = 0; y < 16 && !diff; y++) {
            for (int x = 0; x < 16; x++) {
                if (a.getRGB(x, y) != b.getRGB(x, y)) {
                    diff = true;
                    break;
                }
            }
        }
        assertTrue(diff, relA + " must visually differ from " + relB);
    }
}
