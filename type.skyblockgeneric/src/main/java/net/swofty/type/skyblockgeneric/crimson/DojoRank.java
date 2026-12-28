package net.swofty.type.skyblockgeneric.crimson;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum DojoRank {
    F(0, "<c>", "You were not good enough."),
    D(200, "<f>", "Hardly skilled, but I'll let it pass."),
    C(400, "<a>", "Rather average, I'd say."),
    B(600, "<9>", "That was pretty good!"),
    A(800, "<5>", "Wow, that was really impressive."),
    S(1_000, "<6>", "That was a remarkable performance!");

    private final int requiredPoints;
    private final String color;
    private final String comment;

    public static DojoRank of(int points) {
        DojoRank reached = F;
        for (DojoRank rank : values()) {
            if (points >= rank.requiredPoints) reached = rank;
        }
        return reached;
    }

    public static DojoRank of(FactionQuestRank questRank) {
        return valueOf(questRank.name());
    }
}
