package io.github.xize122.shanhe.rules.qi;

public enum Realm {
    MORTAL(0, "mortal", 0, 0, 20, 0, 0, 0, 0),
    QI_CONDENSATION(1, "qi_condensation", 81, 6, 22, 100, 1, 1, 2),
    FOUNDATION(2, "foundation", 162, 12, 26, 400, 3, 1, 3),
    GOLDEN_CORE(3, "golden_core", 270, 24, 32, 1200, 5, 2, 4),
    NASCENT_SOUL(4, "nascent_soul", 360, 36, 40, 2400, 8, 2, 6),
    DEITY_TRANSFORMATION(5, "deity_transformation", 480, 48, 50, 4000, 12, 3, 8),
    VOID_REFINEMENT(6, "void_refinement", 600, 64, 60, 6400, 16, 4, 10),
    BODY_INTEGRATION(7, "body_integration", 720, 96, 80, 9600, 24, 5, 12),
    MAHAYANA(8, "mahayana", 960, 120, 100, 14400, 32, 6, 16),
    TRIBULATION(9, "tribulation", 0, 0, 120, 21600, 48, 8, 20),
    ASCENSION(10, "ascension", 0, 0, 120, 21600, 48, 8, 20);

    private final int index;
    private final String id;
    private final int yuanTarget;
    private final int qiPerYuan;
    private final int maxHealth;
    private final int maxPersonalQi;
    private final int spiritSenseGroups;
    private final int standingQiRecoveryPerRound;
    private final int meditationQiRecoveryPerRound;

    Realm(
            int index,
            String id,
            int yuanTarget,
            int qiPerYuan,
            int maxHealth,
            int maxPersonalQi,
            int spiritSenseGroups,
            int standingQiRecoveryPerRound,
            int meditationQiRecoveryPerRound
    ) {
        this.index = index;
        this.id = id;
        this.yuanTarget = yuanTarget;
        this.qiPerYuan = qiPerYuan;
        this.maxHealth = maxHealth;
        this.maxPersonalQi = maxPersonalQi;
        this.spiritSenseGroups = spiritSenseGroups;
        this.standingQiRecoveryPerRound = standingQiRecoveryPerRound;
        this.meditationQiRecoveryPerRound = meditationQiRecoveryPerRound;
    }

    public int index() {
        return index;
    }

    public String id() {
        return id;
    }

    public int yuanTarget() {
        return yuanTarget;
    }

    public int qiPerYuan() {
        return qiPerYuan;
    }

    public int maxHealth() {
        return maxHealth;
    }

    public int maxPersonalQi() {
        return maxPersonalQi;
    }

    public int spiritSenseGroups() {
        return spiritSenseGroups;
    }

    public int standingQiRecoveryPerRound() {
        return standingQiRecoveryPerRound;
    }

    public int meditationQiRecoveryPerRound() {
        return meditationQiRecoveryPerRound;
    }

    public static Realm fromIndex(int index) {
        Realm[] values = values();
        if (index < 0 || index >= values.length) {
            return MORTAL;
        }
        return values[index];
    }
}
