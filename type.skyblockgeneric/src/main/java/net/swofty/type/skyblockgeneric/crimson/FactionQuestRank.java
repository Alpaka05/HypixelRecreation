package net.swofty.type.skyblockgeneric.crimson;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum FactionQuestRank {
    D("Ⓓ", "<f>", 2_000, 30, 20),
    C("Ⓒ", "<a>", 5_000, 50, 30),
    B("Ⓑ", "<9>", 10_000, 75, 40),
    A("Ⓐ", "<5>", 15_000, 100, 50),
    S("Ⓢ", "<6>", 20_000, 125, 60);

    private final String symbol;
    private final String color;
    private final int combatXP;
    private final int reputation;
    private final int bits;
}
