package net.swofty.type.skyblockgeneric.community;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.Nullable;

@Getter
@RequiredArgsConstructor
public enum FameRank {
    NEW_PLAYER("New Player", 0L, 1.0, 1),
    SETTLER("Settler", 20_000L, 1.1, 1),
    CITIZEN("Citizen", 80_000L, 1.2, 2),
    CONTRIBUTOR("Contributor", 200_000L, 1.3, 3),
    PHILANTHROPIST("Philanthropist", 400_000L, 1.4, 5),
    PATRON("Patron", 800_000L, 1.6, 10),
    FAMOUS_PLAYER("Famous Player", 1_500_000L, 1.8, 20),
    ATTACHE("Attaché", 3_000_000L, 1.9, 25),
    AMBASSADOR("Ambassador", 10_000_000L, 2.0, 50),
    STATESPERSON("Statesperson", 20_000_000L, 2.04, 75),
    SENATOR("Senator", 33_000_000L, 2.08, 100),
    DIGNITARY("Dignitary", 50_000_000L, 2.12, 100),
    COUNCILOR("Councilor", 72_000_000L, 2.16, 100),
    MINISTER("Minister", 100_000_000L, 2.2, 100),
    PREMIER("Premier", 135_000_000L, 2.22, 100),
    CHANCELLOR("Chancellor", 178_000_000L, 2.24, 100),
    SUPREME("Supreme", 230_000_000L, 2.26, 100),
    OVERSEER("Overseer", 250_000_000L, 2.28, 100),
    REGENT("Regent", 290_000_000L, 2.3, 100),
    VICEROY("Viceroy", 330_000_000L, 2.32, 100),
    SOVEREIGN("Sovereign", 370_000_000L, 2.34, 100),
    ARCHON("Archon", 410_000_000L, 2.36, 100),
    IMPERATOR("Imperator", 450_000_000L, 2.38, 100),
    PARAGON("Paragon", 500_000_000L, 2.4, 100);

    private final String displayName;
    private final long requiredFame;
    private final double bitsMultiplier;
    private final int electionVotes;

    public static FameRank of(long fame) {
        FameRank reached = NEW_PLAYER;
        for (FameRank rank : values()) {
            if (fame >= rank.requiredFame) reached = rank;
        }
        return reached;
    }

    public @Nullable FameRank next() {
        return ordinal() + 1 < values().length ? values()[ordinal() + 1] : null;
    }
}
