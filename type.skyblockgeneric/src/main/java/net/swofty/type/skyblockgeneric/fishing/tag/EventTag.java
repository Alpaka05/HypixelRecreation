package net.swofty.type.skyblockgeneric.fishing.tag;

import java.util.function.BooleanSupplier;
import net.swofty.type.skyblockgeneric.calendar.SkyBlockCalendar;
import net.swofty.type.skyblockgeneric.elections.ElectionManager;
import net.swofty.type.skyblockgeneric.elections.SkyBlockMayor;
import net.swofty.type.skyblockgeneric.fishing.FishingContext;
import net.swofty.type.skyblockgeneric.seasonal.spooky.SpookyFestival;

/**
 * Gates loot behind a server-wide event being active (Spooky Festival,
 * Fishing Festival, etc.). The actual liveness check is supplied at
 * construction so the tag layer doesn't depend on event-specific code.
 */
public record EventTag(String id, BooleanSupplier activeCheck) implements FishingTag {

    /** Spooky creatures bite for as long as the Fear Mongerer is in the Village, not just during the festival. */
    public static final EventTag SPOOKY = of("SPOOKY",
            SpookyFestival::isFearMongererAround);
    /** With Marina's perk every month opens with a three day Fishing Festival. */
    public static final EventTag SHARK = of("SHARK",
            () -> SkyBlockCalendar.getDay() <= 3 && ElectionManager.isPerkActive(SkyBlockMayor.Perk.FISHING_FESTIVAL));

    public static EventTag of(String id, BooleanSupplier activeCheck) {
        return new EventTag(id, activeCheck);
    }

    /** Convenience: a never-active event tag for entries pending implementation. */
    public static EventTag dormant(String id) {
        return new EventTag(id, () -> false);
    }

    @Override
    public boolean isAvailable(FishingContext context) {
        return activeCheck.getAsBoolean();
    }
}
