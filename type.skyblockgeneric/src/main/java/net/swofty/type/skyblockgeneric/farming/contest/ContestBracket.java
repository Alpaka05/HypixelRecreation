package net.swofty.type.skyblockgeneric.farming.contest;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.Map;

/** The brackets of Jacob's Farming Contest from worst to best. The two best ones pay gold medals too. */
@Getter
@RequiredArgsConstructor
public enum ContestBracket {
    BRONZE("<c><l>", 10, 1, 40, Map.of(Medal.BRONZE, 1)),
    SILVER("<f><l>", 15, 1, 50, Map.of(Medal.SILVER, 1)),
    GOLD("<6><l>", 25, 2, 60, Map.of(Medal.GOLD, 1)),
    PLATINUM("<3><l>", 30, 2, 70, Map.of(Medal.GOLD, 1, Medal.BRONZE, 1)),
    DIAMOND("<b><l>", 35, 3, 80, Map.of(Medal.GOLD, 1, Medal.SILVER, 1));

    private final String color;
    private final int tickets;
    private final int carnivalTickets;
    private final int bits;
    private final Map<Medal, Integer> medals;

    public static @Nullable ContestBracket byId(@Nullable String id) {
        return Arrays.stream(values()).filter(bracket -> bracket.name().equals(id)).findFirst().orElse(null);
    }

    /** The names are the keys of the medal inventory in the profile. */
    @Getter
    @RequiredArgsConstructor
    public enum Medal {
        BRONZE("<c>Bronze Medal", 2),
        SILVER("<f>Silver Medal", 4),
        GOLD("<6>Gold Medal", 16);

        private final String displayName;
        private final int ticketValue;
    }
}
