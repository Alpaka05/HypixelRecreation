package net.swofty.type.skyblockgeneric.crimson;

import lombok.Getter;
import net.minestom.server.item.Material;
import net.swofty.commons.ServerType;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.generic.HypixelConst;
import net.swofty.type.generic.data.datapoints.DatapointMapStringLong;
import net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler;
import net.swofty.type.skyblockgeneric.item.upgrade.Essence;
import net.swofty.type.skyblockgeneric.region.mining.MineableBlock;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** The perks Vulcan sells for Crimson Essence. The first four only take effect in the Kuudra boss fight. */
@Getter
public enum CrimsonEssencePerk {
    STRONGARM("Strongarm", Material.FISHING_ROD, new double[]{10, 25}, new int[]{1_000, 2_000},
            "<7>Your Fishing Rods pull Supplies and",
            "<7>Fuel Cells <a>{}% <7>further during the",
            "<c>Kuudra Boss Fight<7>."),
    FRESH_TOOLS("Fresh Tools", Material.WOODEN_AXE, new double[]{5, 7.5, 10, 12.5, 15}, new int[]{200, 400, 600, 800, 1_000},
            "<a>{}% <7>chance to double the speed of",
            "<7>repairing Elle's Ballista for <a>5s",
            "<7>during the <c>Kuudra Boss Fight<7>."),
    HEADSTART("Headstart", Material.EMERALD, new double[]{10, 20, 30, 40, 50}, new int[]{100, 200, 300, 400, 500},
            "<7>Start the <c>Kuudra Boss Fight<7> with <5>{}",
            "<7>Tokens."),
    KUUDRA_MASTER("Kuudra Master", Material.ZOMBIE_HEAD, new double[]{0.1}, new int[]{5_000},
            "<7>Deal <a>{}% <7>increased damage to",
            "<c>Kuudra's Minions<7>, multiplied by your",
            "<7>highest defeated wave in that tier or",
            "<7>higher. <8>(Max 10%)"),
    FUNGUS_FORTUNA("Fungus Fortuna", Material.MYCELIUM, fortune(), fortuneCosts(),
            "<7>Gain <a>+{} <6>☘ Mining Fortune <7>when mining",
            "<7>Mycelium."),
    HARENA_FORTUNA("Harena Fortuna", Material.RED_SAND, fortune(), fortuneCosts(),
            "<7>Gain <a>+{} <6>☘ Mining Fortune <7>when mining",
            "<7>Red Sand."),
    CRIMSON_TRAINING("Crimson Training", Material.WRITABLE_BOOK, new double[]{3, 5, 10}, new int[]{250, 1_250, 5_000},
            "<7>Increases your <3>☯ Combat Wisdom <7>by",
            "<a>{} <7>while on the <c>Crimson Isle <7>and in the",
            "<c>Kuudra Boss Fight<7>."),
    WITHER_PIPER("Wither Piper", Material.NETHER_STAR, new double[]{2, 4, 6, 8, 10}, new int[]{500, 750, 1_250, 2_000, 3_000},
            "<a>{}% <7>increased chance to find",
            "<c>Vanquishers<7> on the <c>Crimson Isle<7>.");

    private final String displayName;
    private final Material icon;
    private final double[] values;
    private final int[] costs;
    private final List<String> description;

    CrimsonEssencePerk(String displayName, Material icon, double[] values, int[] costs, String... description) {
        this.displayName = displayName;
        this.icon = icon;
        this.values = values;
        this.costs = costs;
        this.description = List.of(description);
    }

    private static double[] fortune() {
        return new double[]{2, 4, 6, 8, 10, 12, 14, 16, 18, 20};
    }

    private static int[] fortuneCosts() {
        return new int[]{100, 200, 300, 400, 500, 600, 700, 800, 900, 1_000};
    }

    public int getMaximumLevel() {
        return costs.length;
    }

    public int getLevel(SkyBlockPlayer player) {
        Map<String, ? extends Number> levels = datapoint(player).getValue();
        Number level = levels.get(name());
        return level == null ? 0 : Math.min(level.intValue(), getMaximumLevel());
    }

    /** What the perk does for the player, 0 while it is locked. */
    public double getValue(SkyBlockPlayer player) {
        int level = getLevel(player);
        return level == 0 ? 0 : values[level - 1];
    }

    public boolean upgrade(SkyBlockPlayer player) {
        int level = getLevel(player);
        if (level == getMaximumLevel() || Essence.CRIMSON.get(player) < costs[level]) return false;

        Essence.CRIMSON.add(player, -costs[level]);
        DatapointMapStringLong datapoint = datapoint(player);
        Map<String, Long> levels = new HashMap<>(datapoint.getValue());
        levels.put(name(), level + 1L);
        datapoint.setValue(levels);
        return true;
    }

    public static ItemStatistics statistics(SkyBlockPlayer player) {
        if (HypixelConst.getTypeLoader().getType() != ServerType.SKYBLOCK_CRIMSON_ISLE) return ItemStatistics.empty();
        return ItemStatistics.builder().withBase(ItemStatistic.COMBAT_WISDOM, CRIMSON_TRAINING.getValue(player)).build();
    }

    public static double miningFortune(SkyBlockPlayer player, MineableBlock block) {
        return switch (block) {
            case MYCELIUM -> FUNGUS_FORTUNA.getValue(player);
            case RED_SAND -> HARENA_FORTUNA.getValue(player);
            default -> 0;
        };
    }

    private static DatapointMapStringLong datapoint(SkyBlockPlayer player) {
        return player.getSkyblockDataHandler()
                .get(SkyBlockDataHandler.Data.CRIMSON_ESSENCE_PERKS, DatapointMapStringLong.class);
    }
}
