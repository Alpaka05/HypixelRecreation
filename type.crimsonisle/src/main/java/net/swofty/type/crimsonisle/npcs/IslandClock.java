package net.swofty.type.crimsonisle.npcs;

import lombok.experimental.UtilityClass;
import net.swofty.type.skyblockgeneric.calendar.SkyBlockCalendar;

@UtilityClass
class IslandClock {
    boolean isDay() {
        int hour = SkyBlockCalendar.getHour();
        return hour >= 6 && hour < 19;
    }

    boolean isNight() {
        return !isDay();
    }
}
