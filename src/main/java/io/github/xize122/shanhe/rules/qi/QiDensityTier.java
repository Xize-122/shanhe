package io.github.xize122.shanhe.rules.qi;

public enum QiDensityTier {
    LOW("low"),
    MEDIUM("medium"),
    HIGH("high");

    private final String id;

    QiDensityTier(String id) {
        this.id = id;
    }

    public String id() {
        return id;
    }

    public static QiDensityTier fromStorage(int storage) {
        if (storage <= 40) {
            return LOW;
        }
        if (storage <= 89) {
            return MEDIUM;
        }
        return HIGH;
    }
}
