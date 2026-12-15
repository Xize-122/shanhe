package io.github.xize122.shanhe.rules.furnace;

public enum AlchemyRecipeDef {
    NUANXI_POWDER("nuanxi_powder", 6, 30, 2, 1, 3, 2, 0, true, false, false, 1),
    HUILING_POWDER("huiling_powder", 9, 54, 3, 1, 0, 1, 2, false, false, false, 2),
    FOUNDATION_AUX_PILL("foundation_aux_pill", 9, 40, 3, 1, 3, 2, 4, true, true, true, 1),
    NINGYING_DEW("ningying_dew", 12, 60, 4, 1, 2, 4, 4, true, true, false, 1),
    QUENCH_BODY_ELIXIR("quench_body_elixir", 12, 48, 4, 1, 4, 0, 4, true, true, false, 1);

    private final String id;
    private final int requiredTemp;
    private final int totalRounds;
    private final int qiPerRound;
    private final int heatPerRound;
    private final int driedXisuiCost;
    private final int driedNingluCost;
    private final int spiritGrainCost;
    private final boolean requiresLiquid;
    private final boolean requiresSpiritSpringWater;
    private final boolean requiresTwoFullStones;
    private final int outputCount;

    AlchemyRecipeDef(
            String id,
            int requiredTemp,
            int totalRounds,
            int qiPerRound,
            int heatPerRound,
            int driedXisuiCost,
            int driedNingluCost,
            int spiritGrainCost,
            boolean requiresLiquid,
            boolean requiresSpiritSpringWater,
            boolean requiresTwoFullStones,
            int outputCount
    ) {
        this.id = id;
        this.requiredTemp = requiredTemp;
        this.totalRounds = totalRounds;
        this.qiPerRound = qiPerRound;
        this.heatPerRound = heatPerRound;
        this.driedXisuiCost = driedXisuiCost;
        this.driedNingluCost = driedNingluCost;
        this.spiritGrainCost = spiritGrainCost;
        this.requiresLiquid = requiresLiquid;
        this.requiresSpiritSpringWater = requiresSpiritSpringWater;
        this.requiresTwoFullStones = requiresTwoFullStones;
        this.outputCount = outputCount;
    }

    public String id() { return id; }
    public int requiredTemp() { return requiredTemp; }
    public int totalRounds() { return totalRounds; }
    public int qiPerRound() { return qiPerRound; }
    public int heatPerRound() { return heatPerRound; }
    public int driedXisuiCost() { return driedXisuiCost; }
    public int driedNingluCost() { return driedNingluCost; }
    public int spiritGrainCost() { return spiritGrainCost; }
    public boolean requiresLiquid() { return requiresLiquid; }
    public boolean requiresSpiritSpringWater() { return requiresSpiritSpringWater; }
    public boolean requiresTwoFullStones() { return requiresTwoFullStones; }
    public int outputCount() { return outputCount; }

    public int stageTargetTemp(int roundProgress) {
        return switch (this) {
            case NUANXI_POWDER -> 6;
            case HUILING_POWDER -> roundProgress < 20 ? 6 : (roundProgress < 40 ? 9 : 6);
            case FOUNDATION_AUX_PILL -> roundProgress < 15 ? 6 : (roundProgress < 30 ? 9 : 6);
            case NINGYING_DEW -> roundProgress < 20 ? 9 : (roundProgress < 45 ? 12 : 9);
            case QUENCH_BODY_ELIXIR -> roundProgress < 16 ? 9 : (roundProgress < 36 ? 12 : 9);
        };
    }

    public static AlchemyRecipeDef fromId(String id) {
        for (AlchemyRecipeDef def : values()) {
            if (def.id.equals(id)) {
                return def;
            }
        }
        return null;
    }
}
