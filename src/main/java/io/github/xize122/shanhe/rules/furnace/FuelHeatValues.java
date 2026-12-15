package io.github.xize122.shanhe.rules.furnace;

public final class FuelHeatValues {
    public record FuelSpec(int heatUnits, int maxTempSupported) {}

    private FuelHeatValues() {}

    public static FuelSpec lookup(String itemId) {
        if (itemId == null) {
            return null;
        }
        return switch (itemId) {
            case "minecraft:stick" -> new FuelSpec(1, 6);
            case "minecraft:oak_planks", "minecraft:spruce_planks", "minecraft:birch_planks",
                 "minecraft:jungle_planks", "minecraft:acacia_planks", "minecraft:dark_oak_planks",
                 "minecraft:mangrove_planks", "minecraft:cherry_planks", "minecraft:bamboo_planks" -> new FuelSpec(3, 6);
            case "minecraft:charcoal" -> new FuelSpec(18, 11);
            case "minecraft:coal" -> new FuelSpec(24, 11);
            case "shanhe:spirit_charcoal" -> new FuelSpec(28, 11);
            case "minecraft:blaze_powder" -> new FuelSpec(12, 13);
            case "minecraft:blaze_rod" -> new FuelSpec(36, 13);
            default -> null;
        };
    }
}
