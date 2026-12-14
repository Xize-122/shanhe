package io.github.xize122.shanhe.rules;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class Step1ResourcesTest {
    private static final Path RES_ROOT = Path.of("src", "main", "resources");

    @Test
    void qiLampLootTableDoesNotCopyNbtAndRecipesMatchSpec() throws IOException {
        Path qiLampLoot = RES_ROOT.resolve("data/shanhe/loot_tables/blocks/qi_lamp.json");
        assertTrue(Files.exists(qiLampLoot));
        String lootText = Files.readString(qiLampLoot);
        assertFalse(lootText.contains("copy_nbt"), "qi_lamp drop must NEVER preserve teaching qi via copy_nbt");

        Path matRecipe = RES_ROOT.resolve("data/shanhe/recipes/meditation_mat.json");
        String matText = Files.readString(matRecipe);
        assertTrue(matText.contains("minecraft:wheat"));
        assertTrue(matText.contains("minecraft:wooden_slabs"));

        Path lampRecipe = RES_ROOT.resolve("data/shanhe/recipes/qi_lamp.json");
        String lampText = Files.readString(lampRecipe);
        assertTrue(lampText.contains("minecraft:saplings"));
        assertTrue(lampText.contains("minecraft:charcoal"));
        assertTrue(lampText.contains("minecraft:bowl"));
    }

    @Test
    void texturesAndLangFilesExistForStep1() throws IOException {
        String[] pngs = {
                "meditation_mat_top.png",
                "meditation_mat_side.png",
                "meditation_mat_occupied.png",
                "qi_lamp_wood.png",
                "qi_lamp_charcoal.png",
                "qi_lamp_core_off.png",
                "qi_lamp_core_low.png",
                "qi_lamp_core_high.png",
                "qi_lamp_core_full.png"
        };
        for (String png : pngs) {
            Path p = RES_ROOT.resolve("assets/shanhe/textures/block/" + png);
            assertTrue(Files.exists(p), "Missing texture: " + p);
        }
        String zh = Files.readString(RES_ROOT.resolve("assets/shanhe/lang/zh_cn.json"));
        String en = Files.readString(RES_ROOT.resolve("assets/shanhe/lang/en_us.json"));
        assertTrue(zh.contains("subtitles.shanhe.qi_lamp_hum"));
        assertTrue(en.contains("subtitles.shanhe.qi_lamp_hum"));
    }
}
