package io.github.xize122.shanhe.rules.furnace;

public enum ForgingRecipeDef {
    SPIRIT_COPPER_INGOT("spirit_copper_ingot", 9, 4, 2, 1),
    HOT_IRON_SWORD_BLANK("hot_iron_sword_blank", 9, 12, 2, 1),
    CRUDE_CORE_EMBRYO("crude_core_embryo", 9, 10, 2, 1);

    private final String id;
    private final int requiredTemp;
    private final int totalRounds;
    private final int qiPerRound;
    private final int heatPerRound;

    ForgingRecipeDef(String id, int requiredTemp, int totalRounds, int qiPerRound, int heatPerRound) {
        this.id = id;
        this.requiredTemp = requiredTemp;
        this.totalRounds = totalRounds;
        this.qiPerRound = qiPerRound;
        this.heatPerRound = heatPerRound;
    }

    public String id() { return id; }
    public int requiredTemp() { return requiredTemp; }
    public int totalRounds() { return totalRounds; }
    public int qiPerRound() { return qiPerRound; }
    public int heatPerRound() { return heatPerRound; }

    public static ForgingRecipeDef fromId(String id) {
        for (ForgingRecipeDef d : values()) {
            if (d.id.equals(id)) return d;
        }
        return null;
    }
}
