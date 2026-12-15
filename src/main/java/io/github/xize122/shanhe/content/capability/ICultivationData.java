package io.github.xize122.shanhe.content.capability;

import io.github.xize122.shanhe.rules.qi.CultivationLedger;
import io.github.xize122.shanhe.rules.qi.GoldenCoreBreakthroughRule;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;

import javax.annotation.Nullable;

public interface ICultivationData {
    CultivationLedger ledger();

    GoldenCoreBreakthroughRule goldenCoreChallenge();

    void resetGoldenCoreChallenge();

    @Nullable
    BlockPos meditationAnchor();

    void setMeditationAnchor(@Nullable BlockPos anchor);

    CompoundTag serializeNBT();

    void deserializeNBT(CompoundTag tag);

    void copyFrom(ICultivationData other, boolean isWasDeath);
}
