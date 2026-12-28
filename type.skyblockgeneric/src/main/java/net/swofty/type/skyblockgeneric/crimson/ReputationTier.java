package net.swofty.type.skyblockgeneric.crimson;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.List;

@Getter
@RequiredArgsConstructor
public enum ReputationTier {
    NEUTRAL("Neutral", 0, 0, 0, List.of(FactionQuestRank.D, FactionQuestRank.D, FactionQuestRank.D, FactionQuestRank.D, FactionQuestRank.D)),
    FRIENDLY("Friendly", 1_000, 5, 5, List.of(FactionQuestRank.C, FactionQuestRank.C, FactionQuestRank.D, FactionQuestRank.D, FactionQuestRank.D)),
    TRUSTED("Trusted", 3_000, 10, 10, List.of(FactionQuestRank.B, FactionQuestRank.C, FactionQuestRank.C, FactionQuestRank.D, FactionQuestRank.D)),
    HONORED("Honored", 7_000, 20, 15, List.of(FactionQuestRank.A, FactionQuestRank.B, FactionQuestRank.C, FactionQuestRank.C, FactionQuestRank.D)),
    HERO("Hero", 12_000, 40, 20, List.of(FactionQuestRank.S, FactionQuestRank.A, FactionQuestRank.B, FactionQuestRank.C, FactionQuestRank.C));

    private final String displayName;
    private final int requiredReputation;
    private final int skyBlockXP;
    private final int shopDiscountPercent;
    private final List<FactionQuestRank> dailyQuestRanks;

    public static ReputationTier of(int reputation) {
        ReputationTier reached = NEUTRAL;
        for (ReputationTier tier : values()) {
            if (reputation >= tier.requiredReputation) reached = tier;
        }
        return reached;
    }

    public double applyDiscount(double coins) {
        return coins * (100 - shopDiscountPercent) / 100;
    }
}
