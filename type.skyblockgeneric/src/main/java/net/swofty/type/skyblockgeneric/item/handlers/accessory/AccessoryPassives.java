package net.swofty.type.skyblockgeneric.item.handlers.accessory;

import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.region.SkyBlockRegenConfiguration;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.minestom.server.MinecraftServer;
import net.minestom.server.entity.LivingEntity;
import net.minestom.server.timer.TaskSchedule;
import net.swofty.commons.ServerType;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.generic.HypixelConst;
import net.swofty.type.generic.utility.ScheduleUtility;
import net.swofty.type.skyblockgeneric.SkyBlockGenericLoader;
import net.swofty.type.skyblockgeneric.calendar.SkyBlockCalendar;
import net.swofty.type.skyblockgeneric.entity.mob.MobType;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.seacreature.SeaCreatureMob;
import net.swofty.type.skyblockgeneric.potion.PotionEffectType;
import net.swofty.type.skyblockgeneric.region.RegionType;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Set;

/** Accessory effects that are not plain statistics of the item; {@code active} holds the accessories a player carries. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class AccessoryPassives {
    private static final String CAMPFIRE_BADGE = "CAMPFIRE_TALISMAN_";
    private static final int DAY_START_HOUR = 6;
    private static final int DAY_END_HOUR = 20;
    private static final double FALL_DAMAGE_PER_BLOCK = 2;

    public static void start() {
        MinecraftServer.getSchedulerManager().scheduleTask(() -> ScheduleUtility.forEachIsolated("accessory coins",
                SkyBlockGenericLoader.getLoadedPlayers(), player -> {
                    int coins = coinsPerMinute(player.getStatistics().getActiveAccessories());
                    if (coins > 0) player.addCoins(coins);
                    CoinTalismans.spawn(player);
                }), TaskSchedule.minutes(1), TaskSchedule.minutes(1));
        MinecraftServer.getSchedulerManager().scheduleTask(() -> ScheduleUtility.forEachIsolated("growing accessories",
                SkyBlockGenericLoader.getLoadedPlayers(), AccessoryGrowth::updateRarities),
                TaskSchedule.seconds(10), TaskSchedule.seconds(10));
        MinecraftServer.getSchedulerManager().scheduleTask(() -> ScheduleUtility.forEachIsolated("farmer orb",
                SkyBlockGenericLoader.getLoadedPlayers(), player -> {
                    if (player.getStatistics().getActiveAccessories().contains(ItemType.FARMER_ORB)) {
                        SkyBlockRegenConfiguration.regrowCropNear(player);
                    }
                }), TaskSchedule.seconds(3), TaskSchedule.seconds(3));
    }

    public static ItemStatistics statistics(SkyBlockPlayer player, SkyBlockItem item) {
        return ItemStatistics.add(statistics(player, item.getAttributeHandler().getPotentialType()), AccessoryGrowth.statistics(item));
    }

    static ItemStatistics statistics(SkyBlockPlayer player, @Nullable ItemType type) {
        return switch (type) {
            case HASTE_TALISMAN -> PotionEffectType.HASTE.getStatistics(1);
            case HASTE_RING -> PotionEffectType.HASTE.getStatistics(2);
            case HASTE_ARTIFACT -> PotionEffectType.HASTE.getStatistics(3);
            case DAY_CRYSTAL -> isDay(SkyBlockCalendar.getHour()) ? strengthAndDefense(5) : ItemStatistics.empty();
            case MOONLIGHT_CRYSTAL -> isDay(SkyBlockCalendar.getHour()) ? ItemStatistics.empty() : strengthAndDefense(10);
            case MINE_AFFINITY_TALISMAN -> isMiningIsland(HypixelConst.getTypeLoader().getType())
                    ? single(ItemStatistic.SPEED, 25) : ItemStatistics.empty();
            case VILLAGE_AFFINITY_TALISMAN -> player.getRegion() != null
                    && player.getRegion().getType() == RegionType.VILLAGE
                    ? single(ItemStatistic.SPEED, 10) : ItemStatistics.empty();
            case null -> ItemStatistics.empty();
            default -> type.name().startsWith(CAMPFIRE_BADGE) && player.isOnFire()
                    ? campfireBadge(type) : ItemStatistics.empty();
        };
    }

    static boolean isDay(int hour) {
        return hour >= DAY_START_HOUR && hour < DAY_END_HOUR;
    }

    private static ItemStatistics strengthAndDefense(double amount) {
        return ItemStatistics.builder().withBase(ItemStatistic.STRENGTH, amount)
                .withBase(ItemStatistic.DEFENSE, amount).build();
    }

    static ItemStatistics campfireBadge(ItemType badge) {
        return single(ItemStatistic.HEALTH_REGENERATION,
                Integer.parseInt(badge.name().substring(CAMPFIRE_BADGE.length())) + 1);
    }

    private static boolean isMiningIsland(ServerType server) {
        return server == ServerType.SKYBLOCK_GOLD_MINE || server == ServerType.SKYBLOCK_DEEP_CAVERNS
                || server == ServerType.SKYBLOCK_DWARVEN_MINES;
    }

    private static ItemStatistics single(ItemStatistic statistic, double amount) {
        return ItemStatistics.builder().withBase(statistic, amount).build();
    }

    public static ItemStatistics hotspotStatistics(Set<ItemType> active) {
        return switch (highest(active, ItemType.HOTSPOT_ARTIFACT, ItemType.HOTSPOT_RING, ItemType.HOTSPOT_TALISMAN)) {
            case HOTSPOT_ARTIFACT -> ItemStatistics.builder().withBase(ItemStatistic.FISHING_SPEED, 10D)
                    .withBase(ItemStatistic.SEA_CREATURE_CHANCE, 1D)
                    .withBase(ItemStatistic.TREASURE_CHANCE, 0.5).build();
            case HOTSPOT_RING -> ItemStatistics.builder().withBase(ItemStatistic.FISHING_SPEED, 5D)
                    .withBase(ItemStatistic.SEA_CREATURE_CHANCE, 0.5).build();
            case HOTSPOT_TALISMAN -> single(ItemStatistic.FISHING_SPEED, 2.5);
            case null, default -> ItemStatistics.empty();
        };
    }

    public static float modifyFallDamage(Set<ItemType> active, float damage) {
        return switch (highest(active, ItemType.FEATHER_ARTIFACT, ItemType.FEATHER_RING, ItemType.FEATHER_TALISMAN)) {
            case FEATHER_ARTIFACT -> reduceFall(damage, 10, 0.85);
            case FEATHER_RING -> reduceFall(damage, 7, 0.95);
            case FEATHER_TALISMAN -> reduceFall(damage, 5, 1);
            case null, default -> damage;
        };
    }

    private static float reduceFall(float damage, int extraBlocks, double multiplier) {
        return (float) (Math.max(0, damage - extraBlocks * FALL_DAMAGE_PER_BLOCK) * multiplier);
    }

    public static double incomingMultiplier(Set<ItemType> active, List<MobType> attacker) {
        double multiplier = 1;
        if (attacker.contains(MobType.SKELETAL) && active.contains(ItemType.SKELETON_TALISMAN)) multiplier *= 0.95;
        if (attacker.contains(MobType.INFERNAL) && active.contains(ItemType.BLAZE_TALISMAN)) multiplier *= 0.95;
        if (attacker.contains(MobType.ENDER)) {
            if (active.contains(ItemType.ENDER_RELIC)) multiplier *= 0.75;
            else if (active.contains(ItemType.ENDER_ARTIFACT)) multiplier *= 0.8;
        }
        return multiplier;
    }

    public static double burststopperMultiplier(Set<ItemType> active, double damage, double maxHealth) {
        if (damage < maxHealth / 2) return 1;
        if (active.contains(ItemType.BURSTSTOPPER_ARTIFACT)) return 0.9;
        return active.contains(ItemType.BURSTSTOPPER_TALISMAN) ? 0.95 : 1;
    }

    public static double dragonDamageMultiplier(Set<ItemType> active) {
        return switch (highest(active, ItemType.DRACONIC_ARTIFACT, ItemType.DRACONIC_RING, ItemType.DRACONIC_TALISMAN)) {
            case DRACONIC_ARTIFACT -> 1.05;
            case DRACONIC_RING -> 1.03;
            case DRACONIC_TALISMAN -> 1.02;
            case null, default -> 1;
        };
    }

    public static double experienceMultiplier(Set<ItemType> active) {
        if (active.contains(ItemType.EXPERIENCE_ARTIFACT)) return 1.25;
        return active.contains(ItemType.EXPERIENCE_RING) ? 1.1 : 1;
    }

    public static double baitPreservationChance(Set<ItemType> active) {
        if (active.contains(ItemType.BAIT_ARTIFACT)) return 10;
        if (active.contains(ItemType.BAIT_RING)) return 5;
        return active.contains(ItemType.BAIT_TALISMAN) ? 2.5 : 0;
    }

    public static double rareVisitorMultiplier(Set<ItemType> active) {
        if (active.contains(ItemType.COPPER_ARTIFACT)) return 1.12;
        if (active.contains(ItemType.COPPER_RING)) return 1.08;
        return active.contains(ItemType.COPPER_TALISMAN) ? 1.04 : 1;
    }

    static int coinsPerMinute(Set<ItemType> active) {
        if (active.contains(ItemType.EMERALD_ARTIFACT)) return 20;
        if (active.contains(ItemType.EMERALD_RING)) return 5;
        return active.contains(ItemType.EMERALD_TALISMAN) ? 1 : 0;
    }

    /** Mobs still fight back when they are hit; only the proximity targeting ignores the player. */
    public static boolean isIntimidated(LivingEntity mob, SkyBlockPlayer player) {
        return mob instanceof SkyBlockMob skyBlockMob && !(mob instanceof SeaCreatureMob)
                && skyBlockMob.getLevel() <= intimidationLevel(player.getStatistics().getActiveAccessories());
    }

    static int intimidationLevel(Set<ItemType> active) {
        return switch (highest(active, ItemType.INTIMIDATION_RELIC, ItemType.INTIMIDATION_ARTIFACT,
                ItemType.INTIMIDATION_RING, ItemType.INTIMIDATION_TALISMAN)) {
            case INTIMIDATION_RELIC -> 30;
            case INTIMIDATION_ARTIFACT -> 25;
            case INTIMIDATION_RING -> 5;
            case INTIMIDATION_TALISMAN -> 1;
            case null, default -> 0;
        };
    }

    private static @Nullable ItemType highest(Set<ItemType> active, ItemType... highestFirst) {
        for (ItemType type : highestFirst) {
            if (active.contains(type)) return type;
        }
        return null;
    }
}
