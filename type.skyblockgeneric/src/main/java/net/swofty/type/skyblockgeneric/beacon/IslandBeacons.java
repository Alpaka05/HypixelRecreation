package net.swofty.type.skyblockgeneric.beacon;

import java.util.Map;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.minestom.server.potion.PotionEffect;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.generic.HypixelConst;
import net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointIslandBeacon;
import net.swofty.type.skyblockgeneric.minion.IslandMinionData;
import net.swofty.type.skyblockgeneric.potion.PotionEffectType;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

/** What the beacon of an island does for its owners: one statistic everywhere and more at home. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class IslandBeacons {
    private static final byte JUMP_BOOST_II = 1;

    /** The beacon is shared by everyone in the co-op. */
    public static IslandBeacon of(SkyBlockPlayer player) {
        SkyBlockDataHandler data = SkyBlockDataHandler.getUser(player);
        return data == null ? IslandBeacon.NONE
                : data.get(SkyBlockDataHandler.Data.ISLAND_BEACON, DatapointIslandBeacon.class).getValue();
    }

    public static void save(SkyBlockPlayer player, IslandBeacon beacon) {
        player.getSkyblockDataHandler().get(SkyBlockDataHandler.Data.ISLAND_BEACON, DatapointIslandBeacon.class)
                .setValue(beacon);
        IslandMinionData minions = player.getSkyBlockIsland().getMinionData();
        if (minions != null) minions.setBeacon(beacon);
    }

    public static boolean insertCrystal(SkyBlockPlayer player, ItemType crystal, long now) {
        if (of(player).tier() == 0 || player.takeItem(crystal, 1) == null) return false;
        save(player, of(player).fuel(crystal == ItemType.SCORCHED_POWER_CRYSTAL, now));
        return true;
    }

    public static ItemStatistics statistics(SkyBlockPlayer player) {
        long now = System.currentTimeMillis();
        IslandBeacon beacon = of(player);
        if (!beacon.isPowered(now)) return ItemStatistics.empty();
        return isHome(player) ? ItemStatistics.add(beacon.statistics(now), homeStatistics(beacon.tier()))
                : beacon.statistics(now);
    }

    /** Every tier adds an effect to those of the tiers below it. */
    static ItemStatistics homeStatistics(int tier) {
        ItemStatistics statistics = ItemStatistics.builder().withBase(ItemStatistic.SPEED, 50D).build();
        if (tier >= 3) statistics = ItemStatistics.add(statistics, PotionEffectType.HASTE.getStatistics(2));
        if (tier >= 4) statistics = ItemStatistics.add(statistics, PotionEffectType.REGENERATION.getStatistics(2));
        if (tier >= 5) statistics = ItemStatistics.add(statistics, ItemStatistics.builder()
                .withBase(ItemStatistic.STRENGTH, 40D).withBase(ItemStatistic.DEFENSE, 40D).build());
        return statistics;
    }

    public static Map<PotionEffect, Byte> vanillaEffects(SkyBlockPlayer player) {
        IslandBeacon beacon = of(player);
        return beacon.tier() >= 2 && beacon.isPowered(System.currentTimeMillis()) && isHome(player)
                ? Map.of(PotionEffect.JUMP_BOOST, JUMP_BOOST_II) : Map.of();
    }

    private static boolean isHome(SkyBlockPlayer player) {
        return HypixelConst.getTypeLoader() != null && HypixelConst.isIslandServer() && !player.isGuest();
    }
}
