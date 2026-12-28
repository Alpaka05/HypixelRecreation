package net.swofty.type.skyblockgeneric.seasonal.spooky;

import lombok.experimental.UtilityClass;
import net.swofty.type.skyblockgeneric.calendar.CalendarEvent;
import net.swofty.type.skyblockgeneric.calendar.SkyBlockCalendar;

@UtilityClass
public class SpookyFestival {
    private static final int AUTUMN = 8;
    private static final int LATE_AUTUMN = 9;

    public static boolean isActive() {
        return SkyBlockCalendar.getCurrentEvents().contains(CalendarEvent.SPOOKY_FESTIVAL);
    }

    /** The Fear Mongerer arrives three days before the festival and leaves three days after it. */
    public static boolean isFearMongererAround() {
        return isFearMongererAround(SkyBlockCalendar.getMonth(), SkyBlockCalendar.getDay());
    }

    public static boolean isFearMongererAround(int month, int day) {
        return month == AUTUMN && day >= 26 || month == LATE_AUTUMN && day <= 3;
    }

    public static boolean isNight() {
        int hour = SkyBlockCalendar.getHour();
        return hour < 6 || hour >= 20;
    }
}
