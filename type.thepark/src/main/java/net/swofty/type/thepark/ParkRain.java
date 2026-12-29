package net.swofty.type.thepark;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.minestom.server.MinecraftServer;
import net.minestom.server.instance.Weather;
import net.minestom.server.timer.TaskSchedule;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.generic.HypixelConst;
import net.swofty.type.skyblockgeneric.SkyBlockGenericLoader;
import net.swofty.type.skyblockgeneric.item.handlers.accessory.AccessoryEffects;
import net.swofty.type.skyblockgeneric.region.RegionType;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.user.statistics.TemporaryConditionalStatistic;

import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

/** The rain Vanessa conjures. Everybody in Birch Park fishes faster while it lasts. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class ParkRain {
    public static final int COINS_PER_MINUTE = 5000;
    private static final long MINUTE_MILLIS = 60_000L;
    private static final long MAXIMUM_MILLIS = 30 * MINUTE_MILLIS;
    private static final double FISHING_SPEED = 25D;

    private static final Set<SkyBlockPlayer> BOOSTED = Collections.newSetFromMap(new WeakHashMap<>());
    private static volatile long endsAt;
    private static boolean raining;

    public static void start() {
        MinecraftServer.getSchedulerManager().buildTask(ParkRain::tick).repeat(TaskSchedule.seconds(1)).schedule();
    }

    public static boolean isRaining() {
        return System.currentTimeMillis() < endsAt;
    }

    /** Adds a minute of rain, unless that would exceed the half hour it can be bought ahead. */
    public static synchronized boolean addMinute() {
        long extended = extend(endsAt, System.currentTimeMillis());
        if (extended == endsAt) return false;
        endsAt = extended;
        return true;
    }

    static long extend(long endsAt, long now) {
        long extended = Math.max(endsAt, now) + MINUTE_MILLIS;
        return extended - now > MAXIMUM_MILLIS ? endsAt : extended;
    }

    private static void tick() {
        boolean shouldRain = isRaining();
        if (shouldRain != raining) {
            raining = shouldRain;
            HypixelConst.getInstanceContainer().setWeather(shouldRain ? Weather.RAIN : Weather.CLEAR);
            if (!shouldRain) BOOSTED.clear();
        }
        if (!shouldRain) return;

        for (SkyBlockPlayer player : SkyBlockGenericLoader.getLoadedPlayers()) {
            if (!BOOSTED.add(player)) continue;
            player.getStatistics().boostStatistic(TemporaryConditionalStatistic.builder()
                    .withStatistics(target -> isInBirchPark(target)
                            ? ItemStatistics.builder().withBase(ItemStatistic.FISHING_SPEED,
                                    FISHING_SPEED * AccessoryEffects.weatherMultiplier(target)).build()
                            : ItemStatistics.empty())
                    .withExpiry(target -> isRaining())
                    .build());
        }
    }

    private static boolean isInBirchPark(SkyBlockPlayer player) {
        return player.getRegion() != null && player.getRegion().getType() == RegionType.BIRCH_PARK;
    }
}
