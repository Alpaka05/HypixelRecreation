package net.swofty.type.skyblockgeneric.farming.contest;

import net.swofty.commons.protocol.objects.jacobscontest.GetJacobContestResultProtocol.GetResultResponse;
import net.swofty.commons.protocol.objects.jacobscontest.GetJacobContestScheduleProtocol.ContestScheduleEntry;
import net.swofty.commons.protocol.objects.jacobscontest.GetJacobContestScheduleProtocol.GetJacobContestScheduleResponse;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.type.generic.data.domain.PlayerDataService;
import net.swofty.type.skyblockgeneric.calendar.SkyBlockCalendar;
import net.swofty.type.skyblockgeneric.data.SkyBlockDomain;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointGardenPersonal;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentType;
import net.swofty.type.skyblockgeneric.enchantment.abstr.PlayerStatisticEnchant;
import net.swofty.type.skyblockgeneric.farming.FarmingCrop;
import net.swofty.type.skyblockgeneric.farming.contest.ContestBracket.Medal;
import net.swofty.type.skyblockgeneric.garden.GardenData.ContestParticipation;
import net.swofty.type.skyblockgeneric.garden.GardenData.GardenPersonalData;
import net.swofty.type.skyblockgeneric.levels.LevelTestServer;
import net.swofty.type.skyblockgeneric.levels.SkyBlockLevelTask;
import net.swofty.type.skyblockgeneric.skill.SkillCategories;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JacobContestsTest {
    private SkyBlockPlayer player;
    private GardenPersonalData personal;

    @BeforeAll
    static void loadLikeTheServer() throws IOException {
        LevelTestServer.load();
    }

    @BeforeEach
    void createPlayer() {
        player = LevelTestServer.player();
        personal = JacobContests.personal(player);
    }

    @AfterEach
    void cleanup() {
        PlayerDataService.evict(SkyBlockDomain.KEY, player.getUuid());
    }

    private static ContestParticipation participation(Map<String, Long> collected) {
        ContestParticipation participation = new ContestParticipation();
        participation.getCollected().putAll(collected);
        return participation;
    }

    private void finish(FarmingCrop crop, long collected, ContestBracket bracket) {
        ContestParticipation participation = participation(Map.of(crop.name(), collected));
        personal.getFarmingContests().put((long) personal.getFarmingContests().size(), participation);
        JacobContests.applyResult(player, participation, crop, new GetResultResponse(true, 1, 10, bracket == null ? "" : bracket.name()));
    }

    @Test
    void contestsAreCountedAcrossTheYears() {
        List<JacobContests.Contest> contests = JacobContests.schedule(new GetJacobContestScheduleResponse(2, 123, List.of(
                new ContestScheduleEntry(123, 0, 0, 1, List.of("WHEAT", "CACTUS", "MELON_SLICE")),
                new ContestScheduleEntry(0, 0, 0, 1, List.of("CARROT")))));
        assertEquals(List.of(247L, 248L), contests.stream().map(JacobContests.Contest::number).toList());
        assertEquals(List.of(FarmingCrop.WHEAT, FarmingCrop.CACTUS, FarmingCrop.MELON_SLICE), contests.getFirst().crops());
        assertEquals("Early Spring 1st, Year 3", JacobContests.date(248));
    }

    @Test
    void aContestLastsOneDayOfThree() {
        assertTrue(JacobContests.isContestRunning(0));
        assertTrue(JacobContests.isContestRunning(SkyBlockCalendar.DAY - 1));
        assertFalse(JacobContests.isContestRunning(SkyBlockCalendar.DAY));
        assertTrue(JacobContests.isContestRunning(JacobContests.INTERVAL));
        assertEquals(1, JacobContests.contestAt(JacobContests.INTERVAL));
    }

    @Test
    void theMostCollectedCropCounts() {
        assertEquals(FarmingCrop.CARROT, JacobContests.bestCrop(participation(Map.of("WHEAT", 500L, "CARROT", 700L))));
        assertNull(JacobContests.bestCrop(participation(Map.of("WHEAT", 99L))));
    }

    @Test
    void medalsAreClaimedOnceAndTheBestBracketStays() {
        finish(FarmingCrop.WHEAT, 5_000, ContestBracket.DIAMOND);
        finish(FarmingCrop.WHEAT, 1_000, ContestBracket.SILVER);
        assertEquals(ContestBracket.DIAMOND, JacobContests.bestBracket(player, "WHEAT"));
        assertEquals(5_000, personal.getContestPersonalBests().get("WHEAT"));

        assertTrue(JacobContests.claim(player));
        assertEquals(1, FarmingUpgrades.medals(player, Medal.GOLD));
        assertEquals(2, FarmingUpgrades.medals(player, Medal.SILVER));
        assertFalse(JacobContests.claim(player));
        assertEquals(1, FarmingUpgrades.medals(player, Medal.GOLD));
    }

    @Test
    void goldMedalsAndAnitasUpgradesAreWorthSkyBlockXp() {
        finish(FarmingCrop.WHEAT, 5_000, ContestBracket.GOLD);
        finish(FarmingCrop.MELON_SLICE, 5_000, ContestBracket.PLATINUM);
        finish(FarmingCrop.CARROT, 5_000, ContestBracket.SILVER);
        personal.setExtraFarmingFortune(2);
        double before = player.getSkyBlockExperience().getTotalXP();
        player.getSkyBlockExperience().refresh(SkyBlockLevelTask.JACOBS_CONTEST);
        player.getSkyBlockExperience().refresh(SkyBlockLevelTask.JACOBS_CONTEST);
        assertEquals(before + 20, player.getSkyBlockExperience().getTotalXP());
        player.getSkyBlockExperience().refresh(SkyBlockLevelTask.ANITA_SHOP_UPGRADES);
        assertEquals(before + 40, player.getSkyBlockExperience().getTotalXP());
        assertEquals(130, SkyBlockLevelTask.JACOBS_CONTEST.getMaximumXp());
        assertEquals(250, SkyBlockLevelTask.ANITA_SHOP_UPGRADES.getMaximumXp());
    }

    @Test
    void theFarmingLevelIsCappedUntilAnitaRaisesIt() {
        personal.getMedals().put(Medal.GOLD.name(), 10);
        player.getSkills().getSkills().put(SkillCategories.FARMING, 1_000_000_000D);
        assertEquals(50, player.getSkills().getCurrentLevel(SkillCategories.FARMING));
        assertFalse(FarmingUpgrades.buyLevelCap(player));

        finish(FarmingCrop.WHEAT, 5_000, ContestBracket.GOLD);
        double coins = player.getCoins();
        assertTrue(FarmingUpgrades.buyLevelCap(player));
        assertEquals(51, player.getSkills().getCurrentLevel(SkillCategories.FARMING));
        assertTrue(player.getCoins() > coins);
        assertFalse(FarmingUpgrades.buyLevelCap(player));
        assertEquals(9, FarmingUpgrades.medals(player, Medal.GOLD));
    }

    @Test
    void upgradesCostStoredTicketsAndGiveFortune() {
        personal.getMedals().put(Medal.GOLD.name(), 3);
        personal.setJacobsTickets(60);
        assertTrue(FarmingUpgrades.buyExtraFortune(player));
        assertTrue(FarmingUpgrades.buyExtraFortune(player));
        assertEquals(10, personal.getJacobsTickets());
        assertFalse(FarmingUpgrades.buyExtraFortune(player));
        assertEquals(8, FarmingUpgrades.getStatistics(player).getOverall(ItemStatistic.FARMING_FORTUNE));
    }

    @Test
    void thePricesMatchTheTotalsOfTheWiki() {
        assertEquals(66, FarmingUpgrades.EXTRA_FORTUNE.stream().mapToInt(FarmingUpgrades.Price::goldMedals).sum());
        assertEquals(3_750, FarmingUpgrades.EXTRA_FORTUNE.stream().mapToInt(FarmingUpgrades.Price::tickets).sum());
        assertEquals(16, FarmingUpgrades.LEVEL_CAP.stream().mapToInt(FarmingUpgrades.Price::goldMedals).sum());
        assertEquals(1_550, FarmingUpgrades.LEVEL_CAP.stream().mapToInt(FarmingUpgrades.Price::tickets).sum());
    }

    @Test
    void personalBestsAreWorthFortuneUpToTheMaximum() {
        assertEquals(46.69, FarmingUpgrades.personalBestFortune(FarmingCrop.POTATO, 1_400_694), 0.005);
        assertEquals(100, FarmingUpgrades.personalBestFortune(FarmingCrop.WHEAT, 5_000_000));
    }

    @Test
    void theHighestTurboLevelsNeedABracket() {
        PlayerStatisticEnchant turbo = (PlayerStatisticEnchant) EnchantmentType.TURBO_MELON.getEnch();
        assertEquals(15, turbo.getStatistics(player, 3).getOverall(ItemStatistic.MELON_FORTUNE));
        assertEquals(0, turbo.getStatistics(player, 4).getOverall(ItemStatistic.MELON_FORTUNE));
        finish(FarmingCrop.MELON_SLICE, 5_000, ContestBracket.BRONZE);
        assertEquals(20, turbo.getStatistics(player, 4).getOverall(ItemStatistic.MELON_FORTUNE));
        assertEquals(0, turbo.getStatistics(player, 5).getOverall(ItemStatistic.MELON_FORTUNE));
        assertEquals("Turbo-Cacti", EnchantmentType.TURBO_CACTUS.getName());
    }

    @Test
    void contestsAreKeptInTheProfileAndOldProfilesStillLoad() {
        personal.getFarmingContests().put(7L, participation(Map.of("WHEAT", 500L)));
        DatapointGardenPersonal datapoint = new DatapointGardenPersonal("garden_personal", personal);
        GardenPersonalData loaded = datapoint.getSerializer().deserialize(datapoint.getSerializer().serialize(personal));
        assertEquals(500L, loaded.getFarmingContests().get(7L).getCollected().get("WHEAT"));

        GardenPersonalData old = datapoint.getSerializer().deserialize("{\"jacobsTickets\":5,\"medals\":{\"GOLD\":2}}");
        assertEquals(5, old.getJacobsTickets());
        assertTrue(old.getFarmingContests().isEmpty());
        assertEquals(0, old.getExtraFarmingFortune());
    }
}
