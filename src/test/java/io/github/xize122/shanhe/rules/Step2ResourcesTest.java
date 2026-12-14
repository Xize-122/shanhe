package io.github.xize122.shanhe.rules;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class Step2ResourcesTest {
    private static final Path RES_ROOT = Path.of("src", "main", "resources");

    @Test
    void basinLootTableHasNoCopyNbtAndStep2RecipesMatchSpec() throws IOException {
        String basinLoot = Files.readString(RES_ROOT.resolve("data/shanhe/loot_tables/blocks/seedling_basin.json"));
        assertFalse(basinLoot.contains("copy_nbt"));

        String basinRecipe = Files.readString(RES_ROOT.resolve("data/shanhe/recipes/seedling_basin.json"));
        assertTrue(basinRecipe.contains("minecraft:brick"));
        assertTrue(basinRecipe.contains("shanhe:basin_catalyst"));

        String rackRecipe = Files.readString(RES_ROOT.resolve("data/shanhe/recipes/herb_drying_rack.json"));
        assertTrue(rackRecipe.contains("minecraft:stick"));
        assertTrue(rackRecipe.contains("shanhe:rack_mesh"));
        assertTrue(rackRecipe.contains("shanhe:rack_board"));
    }

    @Test
    void spiritFarmlandHasNoBlockEntityClassReference() throws IOException {
        Path farmland = Path.of("src", "main", "java", "io", "github", "xize122", "shanhe",
                "content", "block", "SpiritFarmlandBlock.java");
        String code = Files.readString(farmland);
        assertFalse(code.contains("EntityBlock"));
        assertFalse(code.contains("newBlockEntity"));
    }
}
