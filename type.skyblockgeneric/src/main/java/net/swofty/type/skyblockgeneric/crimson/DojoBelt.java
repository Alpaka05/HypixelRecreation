package net.swofty.type.skyblockgeneric.crimson;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.swofty.commons.skyblock.item.ItemType;
import org.jetbrains.annotations.Nullable;

@Getter
@RequiredArgsConstructor
public enum DojoBelt {
    WHITE("White Belt", "<f>", 0, 0, ItemType.DOJO_WHITE_BELT, 0.5),
    YELLOW("Yellow Belt", "<e>", 1_000, 80_000, ItemType.DOJO_YELLOW_BELT, 1),
    GREEN("Green Belt", "<a>", 2_000, 100_000, ItemType.DOJO_GREEN_BELT, 3),
    BLUE("Blue Belt", "<9>", 4_000, 120_000, ItemType.DOJO_BLUE_BELT, 4),
    BROWN("Brown Belt", "<6>", 6_000, 140_000, ItemType.DOJO_BROWN_BELT, 5),
    BLACK("Black Belt", "<8>", 7_000, 160_000, ItemType.DOJO_BLACK_BELT, 6);

    private final String displayName;
    private final String color;
    private final int requiredPoints;
    private final int combatXP;
    private final ItemType item;
    private final double damageReductionPercent;

    public static @Nullable DojoBelt of(@Nullable ItemType item) {
        for (DojoBelt belt : values()) {
            if (belt.item == item) return belt;
        }
        return null;
    }

    public static DojoBelt of(int totalPoints) {
        DojoBelt reached = WHITE;
        for (DojoBelt belt : values()) {
            if (totalPoints >= belt.requiredPoints) reached = belt;
        }
        return reached;
    }
}
