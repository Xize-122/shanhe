package io.github.xize122.shanhe.api;

public final class ShanheConstants {
    public static final String MOD_ID = "shanhe";

    public static final int TICKS_PER_ROUND = 20;
    public static final int CULTIVATION_SETTLE_TICKS = 1200;

    public static final int EARTH_QI_MAX_STORAGE = 120;
    public static final int EARTH_QI_RECOVERY_PER_ROUND = 2;
    public static final int EARTH_QI_NORMAL_OUTPUT_PER_ROUND = 2;

    public static final int QI_LAMP_TEACHING_TARGET = 12;
    public static final int QI_LAMP_TEACHING_RETURN = 4;
    public static final int QI_LAMP_TEACHING_KEPT = 8;
    public static final int PERSONAL_GUARANTEE_PER_ROUND = 1;

    // Step 2: Herb garden & drying
    public static final int SEEDLING_BASIN_QI_COST = 6;
    public static final int SEEDLING_BASIN_ROUNDS = 3;
    public static final int CROP_QI_PER_STAGE = 2;
    public static final int FRESH_HERB_MAX_ROUNDS = 600; // 12,000 ticks
    public static final int RACK_DRYING_ROUNDS = 120; // 2,400 ticks
    public static final int HAND_DRYING_ROUNDS = 20; // 400 ticks

    // Step 3: Alchemy furnace
    public static final int FURNACE_TEMP_MAX = 15;
    public static final int ALCHEMY_TIER1_MAX_TEMP = 7;
    public static final int ALCHEMY_TIER2_MAX_TEMP = 11;
    public static final int ALCHEMY_TIER3_MAX_TEMP = 15;
    public static final int WARM_HOLD_MAX_ROUNDS = 30;
    public static final int REWARM_HEAT_COST = 2;
    public static final int OVERHEAT_RUIN_ROUNDS = 3;

    // Step 4: Formations & Forging
    public static final int SMALL_FLAG_DISTANCE = 8;
    public static final int SMALL_FLAG_THROUGHPUT = 4;
    public static final int GATHERING_EYE_MAX_INTAKE = 16;
    public static final int FORGING_TIER1_MAX_TEMP = 11;

    // Step 5: Sword & Jianqiu
    public static final int JIANQIU_QI_COST = 6;
    public static final int JIANQIU_RANGE_QI_CONDENSATION = 3;

    // Step 6: Sancai Stove, Spirit Stone & Step 6 Pills
    public static final int SPIRIT_STONE_CAPACITY = 80;
    public static final int RELEASE_PEDESTAL_OUTPUT_PER_ROUND = 4;
    public static final int SPIRIT_SPRING_WATER_QI_COST = 4;
    public static final int HUILING_POWDER_QI_GAIN = 24;
    public static final int FOUNDATION_AUX_PILL_QI_GAIN = 40;

    // Step 7: Foundation Breakthrough, Sword Rack & Jade Slip
    public static final int FOUNDATION_BREAKTHROUGH_QI = 60;
    public static final int FOUNDATION_BREAKTHROUGH_COOLDOWN_ROUNDS = 30;
    public static final int RECORD_PATH_COST_FOUNDATION = 21;
    public static final int RECORD_PATH_COST_GOLDEN_CORE = 42;
    public static final int SWORD_RACK_QI_BUFFER_CAP = 64;

    // Step 9: Golden Core, Qi Pillar, Dual Pedestal, Valve & Crystallizer
    public static final int QI_PILLAR_CAPACITY = 320;
    public static final int QI_PILLAR_MAX_RATE_PER_ROUND = 8;
    public static final int DUAL_PEDESTAL_OUTPUT_PER_ROUND = 8;
    public static final int SMALL_VEIN_MAX_STORAGE = 360;
    public static final int SMALL_VEIN_INITIAL_STORAGE = 180;
    public static final int SMALL_VEIN_NORMAL_OUTPUT = 6;
    public static final int SMALL_VEIN_FORCED_OUTPUT = 12;
    public static final int SMALL_VEIN_LOCK_FLOOR_PERCENT = 25;
    public static final int SMALL_VEIN_REARM_PERCENT = 50;
    public static final int CRYSTALLIZER_INPUT_PER_ROUND = 5;
    public static final int CRYSTALLIZER_ROUNDS = 20;
    public static final int GOLDEN_CORE_STAGE_ROUNDS = 20;

    private ShanheConstants() {}
}
