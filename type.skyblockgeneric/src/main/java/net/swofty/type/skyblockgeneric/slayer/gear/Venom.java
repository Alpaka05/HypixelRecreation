package net.swofty.type.skyblockgeneric.slayer.gear;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;

/** The venom Octodexterity leaves on a mob, which weakens its healing for a few seconds. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class Venom {
    private static final long DURATION_MS = 4_000L;
    private static final Map<UUID, Dose> POISONED = new ConcurrentHashMap<>();

    public static void apply(SkyBlockMob mob, double healingReduction) {
        long now = System.currentTimeMillis();
        POISONED.values().removeIf(dose -> dose.until() <= now);
        POISONED.put(mob.getUuid(), new Dose(healingReduction, now + DURATION_MS));
    }

    public static double healingMultiplier(SkyBlockMob mob) {
        Dose dose = POISONED.get(mob.getUuid());
        return dose == null || dose.until() <= System.currentTimeMillis() ? 1D : 1D - dose.healingReduction();
    }

    private record Dose(double healingReduction, long until) {
    }
}
