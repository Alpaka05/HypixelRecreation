package net.swofty.type.skyblockgeneric.beacon;

import lombok.With;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import org.jetbrains.annotations.Nullable;
import org.json.JSONObject;

/**
 * The beacon of a private island. Its fuel is kept as the moments it runs out at, so that it burns while nobody is
 * online; Scorched Power Crystals burn before ordinary ones.
 *
 * @param tier 0 while no beacon is placed
 */
public record IslandBeacon(int tier, @With @Nullable BeaconStat stat, long poweredUntil, long scorchedUntil) {
    public static final IslandBeacon NONE = new IslandBeacon(0, null, 0, 0);
    public static final int MAX_TIER = 5;
    public static final long CRYSTAL_MS = 48 * 3_600_000L;
    private static final int MINION_SPEED_PER_TIER = 2;
    private static final int SCORCHED_MINION_SPEED = 1;

    public static IslandBeacon placed(int tier) {
        return new IslandBeacon(tier, null, 0, 0);
    }

    public boolean isPowered(long now) {
        return tier > 0 && now < poweredUntil;
    }

    public boolean isScorched(long now) {
        return isPowered(now) && now < scorchedUntil;
    }

    public IslandBeacon fuel(boolean scorched, long now) {
        return new IslandBeacon(tier, stat, Math.max(now, poweredUntil) + CRYSTAL_MS,
                scorched ? Math.max(now, scorchedUntil) + CRYSTAL_MS : scorchedUntil);
    }

    public int minionSpeed(long now) {
        if (!isPowered(now)) return 0;
        return tier * MINION_SPEED_PER_TIER + (isScorched(now) ? SCORCHED_MINION_SPEED : 0);
    }

    public ItemStatistics statistics(long now) {
        if (stat == null || !isPowered(now)) return ItemStatistics.empty();
        return ItemStatistics.builder().withBase(stat.getStatistic(), stat.amount(tier, isScorched(now))).build();
    }

    public String serialize() {
        return new JSONObject()
                .put("tier", tier)
                .putOpt("stat", stat == null ? null : stat.name())
                .put("powered_until", poweredUntil)
                .put("scorched_until", scorchedUntil)
                .toString();
    }

    public static IslandBeacon deserialize(String json) {
        JSONObject object = new JSONObject(json);
        return new IslandBeacon(object.optInt("tier"), object.optEnum(BeaconStat.class, "stat"),
                object.optLong("powered_until"), object.optLong("scorched_until"));
    }
}
