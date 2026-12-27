package net.swofty.type.skyblockgeneric.skilltree;

import net.minestom.server.coordinate.BlockVec;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointHOTM;
import net.swofty.type.skyblockgeneric.region.mining.MineableBlock;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HotmPerksTest {

    private static SkillTreeState tree(Object... perksAndLevels) {
        SkillTreeState tree = new SkillTreeState();
        for (int i = 0; i < perksAndLevels.length; i += 2) {
            tree.setLevel((String) perksAndLevels[i], (int) perksAndLevels[i + 1]);
        }
        return tree;
    }

    @Test
    void perksGrantTheirStatistics() {
        ItemStatistics statistics = HotmPerks.statistics(tree("mining_speed", 50, "speedy_mineman", 10,
                "mining_fortune", 50, "fortunate_mineman", 1, "efficient_miner", 100, "seasoned_mineman", 100), false);

        assertEquals(1400, statistics.getOverall(ItemStatistic.MINING_SPEED));
        assertEquals(103, statistics.getOverall(ItemStatistic.MINING_FORTUNE));
        assertEquals(300, statistics.getOverall(ItemStatistic.MINING_SPREAD));
        assertEquals(15, statistics.getOverall(ItemStatistic.MINING_WISDOM));
    }

    @Test
    void disabledPerksDoNothing() {
        SkillTreeState tree = tree("mining_speed", 50, "titanium_insanium", 50);
        tree.setEnabled("mining_speed", false);
        tree.setEnabled("titanium_insanium", false);

        assertEquals(0, HotmPerks.statistics(tree, true).getOverall(ItemStatistic.MINING_SPEED));
        assertEquals(0.5, HotmPerks.titaniumChance(tree));
    }

    @Test
    void someStatisticsNeedAMiningIsland() {
        SkillTreeState tree = tree("lonesome_miner", 1, "subterranean_fisher", 40);

        assertEquals(1, HotmPerks.statistics(tree, false).getAdditive(ItemStatistic.STRENGTH));
        assertEquals(1.05, HotmPerks.statistics(tree, true).getAdditive(ItemStatistic.STRENGTH), 1e-9);
        assertEquals(25, HotmPerks.statistics(tree, true).getOverall(ItemStatistic.FISHING_SPEED));
    }

    @Test
    void minesOnlyTheRightBlocksFaster() {
        SkillTreeState tree = tree("strong_arm", 100);
        assertEquals(500, HotmPerks.blockMiningSpeed(tree, MineableBlock.MITHRIL_WEAK));
        assertEquals(0, HotmPerks.blockMiningSpeed(tree, MineableBlock.ORE_COAL));
    }

    @Test
    void chancesAndPowderFollowTheirPerks() {
        assertEquals(7, HotmPerks.titaniumChance(tree("titanium_insanium", 50)), 1e-9);
        assertEquals(1.65, HotmPerks.powderMultiplier(tree("powder_buff", 50), true), 1e-9);
        assertEquals(1.8, HotmPerks.rareOccurrenceMultiplier(tree("luck_of_the_cave", 45), true), 1e-9);
    }

    @Test
    void coreOfTheMountainUnlocksItsRewardsInOrder() {
        String core = "core_of_the_mountain";
        assertEquals(List.of(1, 1, 1, 1, 2, 2, 3, 3, 3, 5),
                java.util.stream.IntStream.rangeClosed(1, 10).mapToObj(level -> HotmPerks.bonusTokens(tree(core, level))).toList());
        assertEquals(1, HotmPerks.abilityLevel(tree(core, 1)));
        assertEquals(2, HotmPerks.abilityLevel(tree(core, 2)));
        assertEquals(1, HotmPerks.bonusCommissionSlots(tree(core, 3)));
        assertEquals(1, HotmPerks.bonusMithrilPowder(tree(core, 4)));
    }

    @ParameterizedTest
    @CsvSource({
            "mining_speed, 1758267", "mining_fortune, 2114821", "titanium_insanium, 2544096",
            "luck_of_the_cave, 1502539", "efficient_miner, 4644659", "quick_forge, 93838", "mole, 6646936",
            "subterranean_fisher, 945621", "powder_buff, 3683370", "mining_master, 4705857",
            "core_of_the_mountain, 4550000"
    })
    void perksCostWhatTheyCostOnHypixel(String perk, long total) {
        TreeNodeDefinition node = SkillTreeRegistry.get(SkillTreeType.HOTM).node(perk);
        long cost = 0;
        for (int level = 1; level < node.maxLevel(); level++) cost += node.cost(level);
        assertEquals(total, cost);
    }

    @Test
    void abilitiesScaleWithTheirLevel() {
        assertEquals(3, HotmAbilityService.statistics(HotmAbilityService.MINING_SPEED_BOOST, 1, 0)
                .getAdditive(ItemStatistic.MINING_SPEED));
        assertEquals(3.5, HotmAbilityService.statistics(HotmAbilityService.MINING_SPEED_BOOST, 2, 0)
                .getAdditive(ItemStatistic.MINING_SPEED));
        assertEquals(10, HotmAbilityService.durationSeconds(HotmAbilityService.MINING_SPEED_BOOST, 1));
        assertEquals(30, HotmAbilityService.durationSeconds(HotmAbilityService.MANIAC_MINER, 2));
        assertEquals(25, HotmAbilityService.durationSeconds(HotmAbilityService.SHEER_FORCE, 2));
        assertEquals(60, HotmAbilityService.cooldownSeconds(HotmAbilityService.PICKOBULUS, 1));
        assertEquals(50, HotmAbilityService.cooldownSeconds(HotmAbilityService.PICKOBULUS, 2));
    }

    @Test
    void pickobulusOnlyReachesExposedBlocks() {
        BlockVec center = new BlockVec(0, 0, 0);
        List<BlockVec> blocks = Pickobulus.exposedBlocks(center, position -> position.blockY() > 0);

        assertEquals(36, blocks.size());
        assertTrue(blocks.stream().allMatch(block -> block.blockY() == 0));
    }

    @Test
    void skyMallIsStableForADayAndFollowsItsWeights() {
        UUID player = new UUID(4, 2);
        assertEquals(SkyMallBuff.forDay(player, 7), SkyMallBuff.forDay(player, 7));

        Map<SkyMallBuff, Integer> rolls = new EnumMap<>(SkyMallBuff.class);
        for (int day = 0; day < 22_000; day++) rolls.merge(SkyMallBuff.forDay(player, day), 1, Integer::sum);
        rolls.forEach((buff, amount) -> assertEquals(buff.getWeight() * 1000, amount, buff.getWeight() * 150, buff.name()));
    }

    @Test
    void cooldownAndDailyPowderSurviveAServerChange() {
        DatapointHOTM datapoint = new DatapointHOTM("hotm");
        datapoint.getValue().setAbilityReadyAt(1234);
        datapoint.getValue().setLastDailyPowder(20_000);

        DatapointHOTM.PlayerHOTMData copy = datapoint.getSerializer().deserialize(
                datapoint.getSerializer().serialize(datapoint.getValue()));
        assertEquals(1234, copy.getAbilityReadyAt());
        assertEquals(20_000, copy.getLastDailyPowder());
        assertEquals(1234, datapoint.getSerializer().clone(datapoint.getValue()).getAbilityReadyAt());
    }
}
