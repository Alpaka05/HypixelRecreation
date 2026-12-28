package net.swofty.type.skyblockgeneric.skilltree;

import net.swofty.commons.ServerType;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.generic.HypixelConst;
import net.swofty.type.skyblockgeneric.calendar.SkyBlockCalendar;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.region.mining.MineableBlock;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.List;

/**
 * What the Heart of the Mountain perks of a tree do.
 */
public final class HotmPerks {
    private static final double BASE_TITANIUM_CHANCE = 0.5;
    private static final List<ItemStatistic> LONESOME_MINER_STATISTICS = List.of(ItemStatistic.STRENGTH,
            ItemStatistic.CRITICAL_CHANCE, ItemStatistic.CRITICAL_DAMAGE, ItemStatistic.DEFENSE, ItemStatistic.HEALTH);

    private HotmPerks() {
    }

    public static boolean onMiningIsland() {
        ServerType type = HypixelConst.getTypeLoader().getType();
        return type == ServerType.SKYBLOCK_GOLD_MINE
                || type == ServerType.SKYBLOCK_DEEP_CAVERNS
                || type == ServerType.SKYBLOCK_DWARVEN_MINES;
    }

    /**
     * The level that takes effect, which is zero while the perk is disabled.
     */
    public static int level(SkillTreeState tree, String perk) {
        return tree.isEnabled(perk) ? tree.level(perk) : 0;
    }

    public static boolean has(SkillTreeState tree, String perk) {
        return level(tree, perk) > 0;
    }

    public static ItemStatistics statistics(SkyBlockPlayer player) {
        SkillTreeState tree = HotmService.activeTree(player);
        if (tree.isEmpty()) return ItemStatistics.empty();
        boolean miningIsland = onMiningIsland();
        ItemStatistics statistics = statistics(tree, miningIsland);
        if (!miningIsland || !has(tree, "sky_mall")) return statistics;
        return switch (skyMallBuff(player)) {
            case MINING_SPEED -> statistics.addBase(ItemStatistic.MINING_SPEED, 100D);
            case MINING_FORTUNE -> statistics.addBase(ItemStatistic.MINING_FORTUNE, 50D);
            default -> statistics;
        };
    }

    public static ItemStatistics statistics(SkillTreeState tree, boolean miningIsland) {
        ItemStatistics.Builder statistics = ItemStatistics.builder()
                .withBase(ItemStatistic.MINING_SPEED,
                        level(tree, "mining_speed") * 20D + level(tree, "speedy_mineman") * 40D)
                .withBase(ItemStatistic.MINING_FORTUNE,
                        level(tree, "mining_fortune") * 2D + level(tree, "fortunate_mineman") * 3D)
                .withBase(ItemStatistic.MINING_SPREAD, level(tree, "efficient_miner") * 3D)
                .withBase(ItemStatistic.ORE_FORTUNE, level(tree, "old_school") * 5D)
                .withBase(ItemStatistic.BLOCK_FORTUNE, level(tree, "blockhead") * 5D)
                .withBase(ItemStatistic.DWARVEN_METAL_FORTUNE, level(tree, "metal_head") * 5D)
                .withBase(ItemStatistic.GEMSTONE_FORTUNE, scaled(tree, "gem_lover", 20, 4))
                .withBase(ItemStatistic.MINING_WISDOM, scaled(tree, "seasoned_mineman", 5, 0.1))
                .withBase(ItemStatistic.HEAT_RESISTANCE, level(tree, "keep_it_cool") * 0.4)
                .withBase(ItemStatistic.COLD_RESISTANCE, level(tree, "warm_heart") * 0.4)
                .withBase(ItemStatistic.PRISTINE, level(tree, "mining_master") * 0.1);
        if (!miningIsland) return statistics.build();

        statistics.withBase(ItemStatistic.FISHING_SPEED, scaled(tree, "subterranean_fisher", 5, 0.5))
                .withBase(ItemStatistic.SEA_CREATURE_CHANCE, scaled(tree, "subterranean_fisher", 1, 0.1))
                .withBase(ItemStatistic.MAGIC_FIND, level(tree, "miners_blessing") * 30D);
        double lonesomeMiner = scaled(tree, "lonesome_miner", 4.5, 0.5);
        for (ItemStatistic statistic : LONESOME_MINER_STATISTICS) {
            statistics.withAdditivePercentage(statistic, lonesomeMiner);
        }
        return statistics.build();
    }

    /**
     * Mining Speed that only counts for the block being mined.
     */
    public static double blockMiningSpeed(SkillTreeState tree, MineableBlock block) {
        if (block.isGemstone()) return scaled(tree, "professional", 50, 5);
        return block.isDwarvenMetal() ? level(tree, "strong_arm") * 5D : 0;
    }

    public static double titaniumChance(SkyBlockPlayer player) {
        return titaniumChance(HotmService.activeTree(player));
    }

    public static double titaniumChance(SkillTreeState tree) {
        return has(tree, "titanium_insanium") ? scaled(tree, "titanium_insanium", 2, 0.1) : BASE_TITANIUM_CHANCE;
    }

    public static int titaniumToolFortune(SkyBlockItem tool) {
        return tool.getAttributeHandler().getPotentialType() == ItemType.RUSTY_TITANIUM_PICKAXE ? 25 : 0;
    }

    public static int bonusMithrilPowder(SkillTreeState tree) {
        return tree.level("core_of_the_mountain") >= 4 ? 1 : 0;
    }

    /**
     * Powder bonuses are additive with each other.
     */
    public static double powderMultiplier(SkillTreeState tree, boolean skyMallPowder) {
        return 1 + level(tree, "powder_buff") / 100D + (skyMallPowder ? 0.15 : 0);
    }

    /**
     * Luck of the Cave and Tunnel Vision are additive with each other.
     */
    public static double rareOccurrenceMultiplier(SkillTreeState tree, boolean tunnelVision) {
        double bonus = scaled(tree, "luck_of_the_cave", 5, 1);
        if (tunnelVision) bonus += abilityLevel(tree) >= 2 ? 40 : 30;
        return 1 + bonus / 100;
    }

    public static int abilityLevel(SkillTreeState tree) {
        return tree.level("core_of_the_mountain") >= 2 ? 2 : 1;
    }

    public static int bonusCommissionSlots(SkillTreeState tree) {
        return tree.level("core_of_the_mountain") >= 3 ? 1 : 0;
    }

    public static int bonusForgeSlots(SkillTreeState tree) {
        return tree.level("core_of_the_mountain") >= 2 ? 1 : 0;
    }

    /**
     * The share of the forging time that Quick Forge saves.
     */
    public static double forgeTimeReduction(SkillTreeState tree) {
        return level(tree, "quick_forge") >= 20 ? 0.3 : scaled(tree, "quick_forge", 10, 0.5) / 100;
    }

    public static int bonusTokens(SkillTreeState tree) {
        int core = tree.level("core_of_the_mountain");
        return (core >= 1 ? 1 : 0) + (core >= 5 ? 1 : 0) + (core >= 7 ? 1 : 0) + (core >= 10 ? 2 : 0);
    }

    public static boolean hasSkyMallBuff(SkyBlockPlayer player, SkyMallBuff buff) {
        return onMiningIsland() && has(HotmService.activeTree(player), "sky_mall") && skyMallBuff(player) == buff;
    }

    public static SkyMallBuff skyMallBuff(SkyBlockPlayer player) {
        return SkyMallBuff.forDay(player.getUuid(), SkyBlockCalendar.getElapsed() / SkyBlockCalendar.DAY);
    }

    private static double scaled(SkillTreeState tree, String perk, double base, double perLevel) {
        int level = level(tree, perk);
        return level == 0 ? 0 : base + level * perLevel;
    }
}
