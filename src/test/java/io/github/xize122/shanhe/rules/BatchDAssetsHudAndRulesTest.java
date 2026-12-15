package io.github.xize122.shanhe.rules;

import io.github.xize122.shanhe.rules.creature.ZhaoxiDeerDeliveryRule;
import io.github.xize122.shanhe.rules.tribulation.HeavenlyTribulationRule;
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

final class BatchDAssetsHudAndRulesTest {
    private static final Path ASSETS = Path.of("src/main/resources/assets/shanhe");

    @Test
    void allSeventyOneBatchDSpritesAre16x16AndStateVariantsDiffer() throws Exception {
        List<String> blockTex = List.of(
                "small_flag_pole", "small_flag_cloth", "small_flag_cloth_fault",
                "gathering_eye_base", "gathering_eye_top_off", "gathering_eye_top_on",
                "forging_furnace_body", "forging_furnace_front_off", "forging_furnace_front_on",
                "spirit_ore", "deepslate_spirit_ore", "refractory_brick", "spirit_flue",
                "stone_pedestal_base", "copper_heat_boot",
                "release_pedestal_single", "release_pedestal_single_charged", "spirit_spring_stone",
                "release_pedestal_double", "flow_valve", "vein_tap_stone",
                "artificial_crystallizer", "spirit_gold_base", "spirit_copper_wire",
                "forging_anvil", "spring_quench_trough",
                "spirit_flag", "spirit_flag_fault", "treasure_flag", "treasure_flag_fault",
                "talisman_desk", "puppet_workbench", "scripture_shelf",
                "budding_spirit_rock", "vein_core", "spirit_cluster", "spirit_gold_ore", "star_iron_ore"
        );
        List<String> itemTex = List.of(
                "copper_sheet", "nuanxi_powder", "waste_pill_dregs", "interrupted_embryo",
                "natural_crystal_shard", "inert_crystal_core", "basic_spirit_ink", "engraved_stone_slab",
                "spirit_paper", "basic_formation_rune", "formation_disk", "raw_spirit_copper_billet",
                "spirit_copper_ingot", "hot_iron_sword_blank",
                "low_spirit_stone", "low_spirit_stone_partial", "low_spirit_stone_full",
                "spirit_spring_water_bottle", "huiling_powder", "foundation_aux_pill",
                "blank_jade_slip", "crude_core_embryo", "qi_probe_needle",
                "spirit_gold_ingot", "star_iron_ingot", "ningying_dew", "quench_body_elixir",
                "raw_spirit_gold_ore", "raw_star_iron_ore", "spirit_charcoal",
                "coarse_spirit_ink", "practice_talisman", "plain_wood_pouch"
        );
        assertEquals(71, blockTex.size() + itemTex.size());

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

        assertImagesDiffer("textures/block/small_flag_cloth.png", "textures/block/small_flag_cloth_fault.png");
        assertImagesDiffer("textures/block/spirit_flag.png", "textures/block/spirit_flag_fault.png");
        assertImagesDiffer("textures/block/treasure_flag.png", "textures/block/treasure_flag_fault.png");
        assertImagesDiffer("textures/block/gathering_eye_top_off.png", "textures/block/gathering_eye_top_on.png");
        assertImagesDiffer("textures/block/forging_furnace_front_off.png", "textures/block/forging_furnace_front_on.png");
        assertImagesDiffer("textures/block/release_pedestal_single.png", "textures/block/release_pedestal_single_charged.png");
        assertImagesDiffer("textures/item/low_spirit_stone.png", "textures/item/low_spirit_stone_partial.png");
        assertImagesDiffer("textures/item/low_spirit_stone_partial.png", "textures/item/low_spirit_stone_full.png");
    }

    @Test
    void batchDModelsBlockstatesAssetsCompletionAndHandoffExist() throws Exception {
        String spiritFlagBs = Files.readString(ASSETS.resolve("blockstates/spirit_flag.json"), StandardCharsets.UTF_8);
        assertTrue(spiritFlagBs.contains("shanhe:block/spirit_flag_fault"));
        String treasureFlagBs = Files.readString(ASSETS.resolve("blockstates/treasure_flag.json"), StandardCharsets.UTF_8);
        assertTrue(treasureFlagBs.contains("shanhe:block/treasure_flag_fault"));

        List<String> models = List.of(
                "models/block/small_flag.json", "models/block/small_flag_fault.json",
                "models/block/spirit_flag.json", "models/block/spirit_flag_fault.json",
                "models/block/treasure_flag.json", "models/block/treasure_flag_fault.json",
                "models/block/gathering_eye_off.json", "models/block/gathering_eye_on.json",
                "models/block/forging_furnace_off.json", "models/block/forging_furnace_on.json",
                "models/block/release_pedestal_single.json", "models/block/release_pedestal_single_charged.json",
                "models/block/release_pedestal_double.json", "models/block/flow_valve.json",
                "models/block/artificial_crystallizer.json", "models/block/spirit_copper_wire.json",
                "models/block/forging_anvil.json", "models/block/spring_quench_trough.json",
                "models/block/talisman_desk.json", "models/block/puppet_workbench.json",
                "models/block/scripture_shelf.json",
                "models/block/spirit_cluster.json", "models/block/spirit_cluster_0.json",
                "models/block/spirit_cluster_1.json", "models/block/spirit_cluster_2.json",
                "models/block/spirit_cluster_3.json",
                "models/block/copper_heat_boot.json", "models/block/spirit_flue.json"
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

        // Batch D plates, audit, report, final handoff, and ZERO "待重制" in ASSETS.md
        assertTrue(Files.exists(Path.of("code-handoff/art/batch-d/batch_d_facilities_orthographic.png")));
        assertTrue(Files.exists(Path.of("code-handoff/art/batch-d/batch_d_pixel_audit.png")));
        assertTrue(Files.exists(Path.of("code-handoff/art/BATCH_D_REPORT.md")));
        assertTrue(Files.exists(Path.of("code-handoff/FINAL_HANDOFF.md")));
        String assetsMd = Files.readString(Path.of("code-handoff/art/ASSETS.md"), StandardCharsets.UTF_8);
        assertFalse(assetsMd.contains("| 待重制 |"), "All 48 blocks and 46 items in ASSETS.md must be upgraded");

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
            assertEquals(0, leaked, "Large master/audit PNGs must NEVER leak into src/main/resources/assets/shanhe/");
        }
    }

    @Test
    void heavenlyTribulationRuleEnforcesWarningBeforeStrikeSupplyCutAndDisconnectFreeze() {
        HeavenlyTribulationRule trib = new HeavenlyTribulationRule();
        assertFalse(trib.advanceTelegraph(90));
        assertFalse(trib.strikeReleased(), "Zero strike before telegraph reaches 100%");
        assertTrue(trib.advanceTelegraph(10));
        assertTrue(trib.strikeReleased());
        assertTrue(trib.completeCurrentTier(true));
        assertEquals(HeavenlyTribulationRule.Tier.TIER_2_CHAIN_BOLTS, trib.currentTier());

        // Disconnect freeze + invalid rejoin aborts while preserving passed tiers (never replays)
        trib.freezeOnDisconnect();
        assertEquals(
                HeavenlyTribulationRule.ResumeOutcome.ABORTED_PRESERVING_PASSED_TIERS,
                trib.resumeAfterRejoin(true, true, false, true, true)
        );
        assertEquals(1, trib.passedTiers().size());

        // Valid rejoin after Tier 8 transition activates supply cut and resumes at next tier only
        trib.beginTier(HeavenlyTribulationRule.Tier.TIER_8_SUPPLY_CUT);
        assertTrue(trib.supplyCutActive());
        assertTrue(trib.restoreSupplyLine());
        assertFalse(trib.supplyCutActive());
        assertTrue(trib.advanceTelegraph(100));
        assertTrue(trib.completeCurrentTier(true));
        assertEquals(HeavenlyTribulationRule.Tier.TIER_9_CLOUD_DRAGON, trib.currentTier());
        trib.freezeOnDisconnect();
        assertEquals(
                HeavenlyTribulationRule.ResumeOutcome.RESUMED_AT_NEXT_TIER,
                trib.resumeAfterRejoin(true, true, true, true, true)
        );
    }

    @Test
    void zhaoxiDeerDeliveryRuleModels85BlockDeliveryBrokenBridgeHaltAndSingleDeflation() {
        ZhaoxiDeerDeliveryRule deer = new ZhaoxiDeerDeliveryRule();
        assertEquals(4, deer.staminaEyesRemaining());
        assertTrue(deer.bagLoaded());

        assertEquals(ZhaoxiDeerDeliveryRule.SegmentOutcome.ADVANCED, deer.advanceSegment(30, true, false));
        assertEquals(3, deer.staminaEyesRemaining());
        assertEquals(ZhaoxiDeerDeliveryRule.SegmentOutcome.HALTED_BROKEN_BRIDGE, deer.advanceSegment(30, false, false));
        assertTrue(deer.haltedAtBrokenBridge());
        assertEquals(3, deer.staminaEyesRemaining(), "Broken bridge halt must not deduct extra stamina");

        assertEquals(ZhaoxiDeerDeliveryRule.SegmentOutcome.ADVANCED, deer.advanceSegment(30, true, false));
        assertEquals(2, deer.staminaEyesRemaining());
        assertEquals(ZhaoxiDeerDeliveryRule.SegmentOutcome.DELIVERED_ONCE, deer.advanceSegment(25, true, false));
        assertFalse(deer.bagLoaded());
        assertEquals(1, deer.staminaEyesRemaining());
        assertEquals(1, deer.bellChimeCount());
        assertTrue(deer.deliveredOnce());

        // Subsequent attempts never replay delivery animation or chime twice
        assertEquals(ZhaoxiDeerDeliveryRule.SegmentOutcome.WAITING_FULL_CABINET, deer.advanceSegment(5, true, false));
        assertEquals(1, deer.bellChimeCount());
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
