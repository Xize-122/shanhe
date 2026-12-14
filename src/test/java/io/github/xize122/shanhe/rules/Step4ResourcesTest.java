package io.github.xize122.shanhe.rules;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertTrue;

class Step4ResourcesTest {
    private static final Path RES_ROOT = Path.of("src", "main", "resources");

    @Test
    void step4RecipesMatchFirstReleaseAnd12RecipesSpec() throws IOException {
        String smelting = Files.readString(RES_ROOT.resolve("data/shanhe/recipes/spirit_copper_ingot_smelting.json"));
        assertTrue(smelting.contains("minecraft:smelting"));
        assertTrue(smelting.contains("shanhe:raw_spirit_copper_billet"));
        assertTrue(smelting.contains("shanhe:spirit_copper_ingot"));

        String amethyst = Files.readString(RES_ROOT.resolve("data/shanhe/recipes/natural_crystal_shard_from_amethyst.json"));
        assertTrue(amethyst.contains("minecraft:amethyst_shard"));
        assertTrue(amethyst.contains("minecraft:charcoal"));
        assertTrue(amethyst.contains("minecraft:stone"));

        String flag = Files.readString(RES_ROOT.resolve("data/shanhe/recipes/small_flag.json"));
        assertTrue(flag.contains("shanhe:basic_spirit_ink"));
        assertTrue(flag.contains("\"count\": 2"));
    }
}
