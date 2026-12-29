package net.swofty.type.skyblockgeneric.community;

import lombok.experimental.UtilityClass;
import net.swofty.type.generic.data.datapoints.DatapointMapStringLong;
import net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler;
import net.swofty.type.skyblockgeneric.levels.SkyBlockLevelCause;
import net.swofty.type.skyblockgeneric.levels.abstr.SkyBlockLevelCauseAbstr;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.Nullable;

import java.time.Duration;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.HashMap;
import java.util.Map;

/**
 * Levels are stored under the name of the upgrade, the time a running upgrade is done under its name and a suffix.
 */
@UtilityClass
public class CommunityUpgrades {
    private static final String READY_AT = ".readyAt";
    private static final String LAST_ALLOWANCE = "COINS_ALLOWANCE.lastDay";
    private static final String WELCOME_GEMS = "WELCOME_GEMS";
    private static final int WELCOME_GEMS_AMOUNT = 75;
    private static final int ALLOWANCE_PER_LEVEL = 10_000;

    public static int getLevel(SkyBlockPlayer player, CommunityUpgrade upgrade) {
        return getLevel(player.getSkyblockDataHandler(), upgrade);
    }

    public static int getLevel(SkyBlockDataHandler data, CommunityUpgrade upgrade) {
        return (int) read(data, upgrade.getScope(), upgrade.name());
    }

    /**
     * @return 0 if the upgrade is not underway
     */
    public static long getReadyAt(SkyBlockPlayer player, CommunityUpgrade upgrade) {
        return read(player, upgrade.getScope(), upgrade.name() + READY_AT);
    }

    public static @Nullable CommunityUpgrade getUnderway(SkyBlockPlayer player, CommunityUpgrade.Scope scope) {
        for (CommunityUpgrade upgrade : CommunityUpgrade.values()) {
            if (upgrade.getScope() == scope && getReadyAt(player, upgrade) > 0) return upgrade;
        }
        return null;
    }

    public static @Nullable CommunityUpgrade.Tier getNextTier(SkyBlockPlayer player, CommunityUpgrade upgrade) {
        int level = getLevel(player, upgrade);
        return level < upgrade.getTiers().size() ? upgrade.getTiers().get(level) : null;
    }

    public static boolean start(SkyBlockPlayer player, CommunityUpgrade upgrade, long now) {
        CommunityUpgrade.Tier tier = getNextTier(player, upgrade);
        if (tier == null || getUnderway(player, upgrade.getScope()) != null) return false;
        if (!CommunityShop.spendGems(player, tier.gems())) return false;
        write(player, upgrade.getScope(), Map.of(upgrade.name() + READY_AT, now + Duration.ofDays(tier.days()).toMillis()));
        if (tier.days() == 0) claim(player, upgrade, now);
        return true;
    }

    public static boolean claim(SkyBlockPlayer player, CommunityUpgrade upgrade, long now) {
        long readyAt = getReadyAt(player, upgrade);
        if (readyAt <= 0 || now < readyAt) return false;
        write(player, upgrade.getScope(), Map.of(
                upgrade.name() + READY_AT, 0L,
                upgrade.name(), getLevel(player, upgrade) + 1L));
        awardExperience(player);
        if (upgrade == CommunityUpgrade.ISLAND_SIZE && player.getSkyBlockIsland() != null) {
            player.getSkyBlockIsland().updateSize(player);
        }
        return true;
    }

    /** Grants every tier of the upgrade at once, one that is underway ends. */
    public static void complete(SkyBlockPlayer player, CommunityUpgrade upgrade) {
        write(player, upgrade.getScope(), Map.of(
                upgrade.name() + READY_AT, 0L,
                upgrade.name(), (long) upgrade.getTiers().size()));
    }

    public static int getSkipPrice(SkyBlockPlayer player, CommunityUpgrade upgrade, long now) {
        CommunityUpgrade.Tier tier = getNextTier(player, upgrade);
        if (tier == null) return 0;
        long left = Math.max(0, getReadyAt(player, upgrade) - now);
        return (int) Math.ceilDiv(left, Duration.ofHours(1).toMillis()) * tier.skipGemsPerHour();
    }

    public static boolean skip(SkyBlockPlayer player, CommunityUpgrade upgrade, long now) {
        if (getReadyAt(player, upgrade) <= now) return false;
        if (!CommunityShop.spendGems(player, getSkipPrice(player, upgrade, now))) return false;
        write(player, upgrade.getScope(), Map.of(upgrade.name() + READY_AT, now));
        return claim(player, upgrade, now);
    }

    /**
     * @return the coins that were paid out, 0 if today's allowance was already collected
     */
    public static int collectAllowance(SkyBlockPlayer player, long now) {
        int coins = getLevel(player, CommunityUpgrade.COINS_ALLOWANCE) * ALLOWANCE_PER_LEVEL;
        long today = LocalDate.ofInstant(java.time.Instant.ofEpochMilli(now), ZoneOffset.UTC).toEpochDay();
        if (coins == 0 || read(player, CommunityUpgrade.Scope.PROFILE, LAST_ALLOWANCE) >= today) return 0;
        write(player, CommunityUpgrade.Scope.PROFILE, Map.of(LAST_ALLOWANCE, today));
        player.addCoins(coins);
        return coins;
    }

    /**
     * Hands out the gems of the first talk with Elizabeth, once per account.
     */
    public static void collectWelcomeGems(SkyBlockPlayer player) {
        if (read(player, CommunityUpgrade.Scope.ACCOUNT, WELCOME_GEMS) > 0) return;
        write(player, CommunityUpgrade.Scope.ACCOUNT, Map.of(WELCOME_GEMS, 1L));
        player.addGems(WELCOME_GEMS_AMOUNT);
    }

    /**
     * Covers every claimed tier, because co-op members share upgrades that only one of them claimed.
     */
    public static void awardExperience(SkyBlockPlayer player) {
        for (CommunityUpgrade upgrade : CommunityUpgrade.values()) {
            for (int level = 1; level <= getLevel(player, upgrade); level++) {
                SkyBlockLevelCauseAbstr cause = SkyBlockLevelCause.getCommunityUpgradeCause(upgrade, level);
                if (cause != null) player.getSkyBlockExperience().addExperience(cause);
            }
        }
    }

    // Small numbers come back from the database as integers
    @SuppressWarnings({"unchecked", "rawtypes"})
    private static long read(SkyBlockDataHandler data, CommunityUpgrade.Scope scope, String key) {
        Map<String, ? extends Number> values = (Map) datapoint(data, scope).getValue();
        Number value = values.get(key);
        return value == null ? 0 : value.longValue();
    }

    private static long read(SkyBlockPlayer player, CommunityUpgrade.Scope scope, String key) {
        return read(player.getSkyblockDataHandler(), scope, key);
    }

    private static void write(SkyBlockPlayer player, CommunityUpgrade.Scope scope, Map<String, Long> changes) {
        DatapointMapStringLong datapoint = datapoint(player.getSkyblockDataHandler(), scope);
        Map<String, Long> values = new HashMap<>(datapoint.getValue());
        values.putAll(changes);
        datapoint.setValue(values);
    }

    private static DatapointMapStringLong datapoint(SkyBlockDataHandler data, CommunityUpgrade.Scope scope) {
        return data.get(scope.getData(), DatapointMapStringLong.class);
    }
}
