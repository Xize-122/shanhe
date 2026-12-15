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

final class BatchCAssetsAndHeavenAuditTest {
    private static final Path ASSETS = Path.of("src/main/resources/assets/shanhe");

    @Test
    void allTwentyEightBatchCSpritesAre16x16AndStateVariantsDiffer() throws Exception {
        List<String> blockTex = List.of(
                "guardian_eye", "guardian_eye_top", "guardian_eye_active",
                "formation_hub", "formation_hub_top_normal", "formation_hub_top_economy", "formation_hub_top_wartime",
                "spirit_root_stone", "spirit_root_stone_powered",
                "starlight_lens", "starlight_lens_crystal", "starlight_lens_crystal_lit",
                "observatory_armillary", "observatory_armillary_lit",
                "spirit_beast_nest", "spirit_beast_nest_bed", "spirit_beast_nest_feeding", "spirit_beast_nest_rested",
                "lightning_pillar", "lightning_pillar_charge_1", "lightning_pillar_charge_2", "lightning_pillar_charge_3",
                "teleport_pad", "teleport_pad_linked"
        );
        List<String> itemTex = List.of(
                "frost_jade_chip", "twin_tone_bell", "grain_cake", "beast_repellent_incense"
        );
        assertEquals(28, blockTex.size() + itemTex.size());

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

        // Verify key visual state tiers differ pixel-wise
        assertImagesDiffer("textures/block/guardian_eye.png", "textures/block/guardian_eye_active.png");
        assertImagesDiffer("textures/block/formation_hub_top_economy.png", "textures/block/formation_hub_top_normal.png");
        assertImagesDiffer("textures/block/formation_hub_top_normal.png", "textures/block/formation_hub_top_wartime.png");
        assertImagesDiffer("textures/block/spirit_root_stone.png", "textures/block/spirit_root_stone_powered.png");
        assertImagesDiffer("textures/block/starlight_lens_crystal.png", "textures/block/starlight_lens_crystal_lit.png");
        assertImagesDiffer("textures/block/observatory_armillary.png", "textures/block/observatory_armillary_lit.png");
        assertImagesDiffer("textures/block/spirit_beast_nest_bed.png", "textures/block/spirit_beast_nest_feeding.png");
        assertImagesDiffer("textures/block/spirit_beast_nest_feeding.png", "textures/block/spirit_beast_nest_rested.png");
        assertImagesDiffer("textures/block/lightning_pillar.png", "textures/block/lightning_pillar_charge_1.png");
        assertImagesDiffer("textures/block/lightning_pillar_charge_1.png", "textures/block/lightning_pillar_charge_2.png");
        assertImagesDiffer("textures/block/lightning_pillar_charge_2.png", "textures/block/lightning_pillar_charge_3.png");
        assertImagesDiffer("textures/block/teleport_pad.png", "textures/block/teleport_pad_linked.png");
    }

    @Test
    void batchCBlockstatesModelsConstraintsAndZeroMasterLeak() throws Exception {
        String guardianBs = Files.readString(ASSETS.resolve("blockstates/guardian_eye.json"), StandardCharsets.UTF_8);
        assertTrue(guardianBs.contains("\"active=false\""));
        assertTrue(guardianBs.contains("\"active=true\""));

        String hubBs = Files.readString(ASSETS.resolve("blockstates/formation_hub.json"), StandardCharsets.UTF_8);
        for (int m = 0; m <= 2; m++) {
            assertTrue(hubBs.contains("\"mode=" + m + "\""));
        }

        String rootBs = Files.readString(ASSETS.resolve("blockstates/spirit_root_stone.json"), StandardCharsets.UTF_8);
        assertTrue(rootBs.contains("\"powered=false\""));
        assertTrue(rootBs.contains("\"powered=true\""));

        String lensBs = Files.readString(ASSETS.resolve("blockstates/starlight_lens.json"), StandardCharsets.UTF_8);
        assertTrue(lensBs.contains("\"lit=false\""));
        assertTrue(lensBs.contains("\"lit=true\""));

        String armillaryBs = Files.readString(ASSETS.resolve("blockstates/observatory_armillary.json"), StandardCharsets.UTF_8);
        assertTrue(armillaryBs.contains("\"lit=false\""));
        assertTrue(armillaryBs.contains("\"lit=true\""));

        String nestBs = Files.readString(ASSETS.resolve("blockstates/spirit_beast_nest.json"), StandardCharsets.UTF_8);
        for (int s = 0; s <= 2; s++) {
            assertTrue(nestBs.contains("\"stage=" + s + "\""));
        }

        String pillarBs = Files.readString(ASSETS.resolve("blockstates/lightning_pillar.json"), StandardCharsets.UTF_8);
        for (int c = 0; c <= 3; c++) {
            assertTrue(pillarBs.contains("\"charge_level=" + c + "\""));
        }

        String padBs = Files.readString(ASSETS.resolve("blockstates/teleport_pad.json"), StandardCharsets.UTF_8);
        assertTrue(padBs.contains("\"linked=false\""));
        assertTrue(padBs.contains("\"linked=true\""));

        List<String> models = List.of(
                "models/block/guardian_eye.json", "models/block/guardian_eye_active.json",
                "models/block/formation_hub.json", "models/block/formation_hub_economy.json", "models/block/formation_hub_wartime.json",
                "models/block/spirit_root_stone.json", "models/block/spirit_root_stone_powered.json",
                "models/block/starlight_lens.json", "models/block/starlight_lens_lit.json",
                "models/block/observatory_armillary.json", "models/block/observatory_armillary_lit.json",
                "models/block/spirit_beast_nest.json", "models/block/spirit_beast_nest_feeding.json", "models/block/spirit_beast_nest_rested.json",
                "models/block/lightning_pillar.json", "models/block/lightning_pillar_1.json",
                "models/block/lightning_pillar_2.json", "models/block/lightning_pillar_3.json",
                "models/block/teleport_pad.json", "models/block/teleport_pad_linked.json"
        );
        Pattern anglePat = Pattern.compile("\"angle\"\\s*:\\s*([-0-9.]+)");
        for (String rel : models) {
            String content = Files.readString(ASSETS.resolve(rel), StandardCharsets.UTF_8);
            assertTrue(content.contains("\"elements\""), "Missing elements in " + rel);
            assertTrue(content.contains("\"render_type\": \"minecraft:cutout\""), "Missing cutout render_type in " + rel);
            Matcher m = anglePat.matcher(content);
            while (m.find()) {
                double ang = Double.parseDouble(m.group(1));
                assertTrue(ang == -45.0 || ang == -22.5 || ang == 0.0 || ang == 22.5 || ang == 45.0,
                        "Illegal MC 1.20.1 angle " + ang + " in " + rel);
            }
        }

        // Large reference sheets must exist in code-handoff/art/batch-c/ and NEVER inside src/main/resources/
        assertTrue(Files.exists(Path.of("code-handoff/art/batch-c/batch_c_zhaoxi_deer_sheet.png")));
        assertTrue(Files.exists(Path.of("code-handoff/art/batch-c/batch_c_ninth_thunder_quad.png")));
        assertTrue(Files.exists(Path.of("code-handoff/art/batch-c/batch_c_three_tribulations_storyboard.png")));
        assertTrue(Files.exists(Path.of("code-handoff/art/batch-c/batch_c_pixel_audit.png")));
        assertTrue(Files.exists(Path.of("code-handoff/art/BATCH_C_REPORT.md")));
        try (var walk = Files.walk(ASSETS)) {
            long leaked = walk.filter(p -> p.toString().endsWith(".png"))
                    .filter(p -> {
                        try {
                            BufferedImage img = ImageIO.read(p.toFile());
                            return img != null && (img.getWidth() > 64 || img.getHeight() > 64);
                        } catch (IOException e) {
                            return false;
                        }
                    })
                    .count();
            assertEquals(0, leaked, "Large master/storyboard PNGs must NEVER be placed inside src/main/resources/assets/shanhe/");
        }
    }

    private static BufferedImage readPng(Path path) throws IOException {
        assertTrue(Files.exists(path), "Missing PNG: " + path);
        BufferedImage img = ImageIO.read(path.toFile());
        assertNotNull(img, "Unreadable PNG: " + path);
        return img;
    }

    private static void assertImagesDiffer(String relA, String relB) throws IOException {
        BufferedImage a = readPng(ASSETS.resolve(relA));
        BufferedImage b = readPng(ASSETS.resolve(relB));
        boolean differs = false;
        outer:
        for (int y = 0; y < a.getHeight(); y++) {
            for (int x = 0; x < a.getWidth(); x++) {
                if (a.getRGB(x, y) != b.getRGB(x, y)) {
                    differs = true;
                    break outer;
                }
            }
        }
        assertTrue(differs, relA + " and " + relB + " must be visually distinct");
    }
}
