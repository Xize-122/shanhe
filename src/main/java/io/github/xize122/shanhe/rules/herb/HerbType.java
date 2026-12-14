package io.github.xize122.shanhe.rules.herb;

public enum HerbType {
    XISUI_HERB("xisui_herb", "minecraft:wheat_seeds"),
    NINGLU_FLOWER("ninglu_flower", "minecraft:dandelion"),
    SPIRIT_GRAIN("spirit_grain", "minecraft:wheat");

    private final String id;
    private final String baseSubstrateId;

    HerbType(String id, String baseSubstrateId) {
        this.id = id;
        this.baseSubstrateId = baseSubstrateId;
    }

    public String id() {
        return id;
    }

    public String baseSubstrateId() {
        return baseSubstrateId;
    }

    public static HerbType fromId(String id) {
        for (HerbType t : values()) {
            if (t.id.equals(id)) {
                return t;
            }
        }
        return null;
    }

    public static HerbType fromSubstrateId(String itemId) {
        for (HerbType t : values()) {
            if (t.baseSubstrateId.equals(itemId)) {
                return t;
            }
        }
        return null;
    }
}
