package net.swofty.type.skyblockgeneric.seasonal;

import lombok.RequiredArgsConstructor;
import net.swofty.type.skyblockgeneric.calendar.SkyBlockCalendar;

/** The SkyBlock years that bring a shop of their own to the Hub, each once in a cycle of twelve. */
@RequiredArgsConstructor
public enum ZodiacYear {
    WITCH(8),
    PIG(11);

    private static final int CYCLE = 12;

    private final int yearInCycle;

    public boolean isActive() {
        return isActive(SkyBlockCalendar.getYear());
    }

    boolean isActive(int year) {
        return year % CYCLE == yearInCycle;
    }
}
