package io.github.xize122.shanhe.rules.furnace;

public enum AlchemyRecipeDef {
    NUANXI_POWDER("nuanxi_powder", 6, 30, 2, 1, 3, 2, 0, false, false),
    HUILING_POWDER("huiling_powder", 9, 54, 3, 1, 4, 4, 0, true, false),
    FOUNDATION_AUX_PILL("foundation_aux_pill", 10, 40, 3, 1, 3, 2, 4, true, true);

    private final String id;
    private final int requiredTemp;
    private final int totalRounds;
    private final int qiPerRound;
    private final int heatPerRound;
    private final int driedXisuiCost;
    private final int driedNingluCost;
    private final int spiritGrainCost;
    private final boolean requiresSpiritSpringWater;
    private final boolean requiresTwoFullStones;

    AlchemyRecipeDef(
            String id,
            int requiredTemp,
            int totalRounds,
            int qiPerRound,
            int heatPerRound,
            int driedXisuiCost,
            int driedNingluCost,
            int spiritGrainCost,
            boolean requiresSpiritSpringWater,
            boolean requiresTwoFullStones
    ) {
        this.id = id;
        this.requiredTemp = requiredTemp;
        this.totalRounds = totalRounds;
        this.qiPerRound = qiPerRound;
        this.heatPerRound = heatPerRound;
        this.driedXisuiCost = driedXisuiCost;
        this.driedNingluCost = driedNingluCost;
        this.spiritGrainCost = spiritGrainCost;
        this.requiresSpiritSpringWater = requiresSpiritSpringWater;
        this.requiresTwoFullStones = requiresTwoFullStones;
    }

    public String id() { return id; }
    public int requiredTemp() { return requiredTemp; }
    public int totalRounds() { return totalRounds; }
    public int qiPerRound() { return qiPerRound; }
    public int heatPerRound() { return heatPerRound; }
    public int driedXisuiCost() { return driedXisuiCost; }
    public int driedNingluCost() { return driedNingluCost; }
    public int spiritGrainCost() { return spiritGrainCost; }
    public boolean requiresSpiritSpringWater() { return requiresSpiritSpringWater; }
    public boolean requiresTwoFullStones() { return requiresTwoFullStones; }

    public static AlchemyRecipeDef fromId(String id) {
        for (AlchemyRecipeDef def : values()) {
            if (def.id.equals(id)) {
                return def;
            }
        }
        return null;
    }
}
