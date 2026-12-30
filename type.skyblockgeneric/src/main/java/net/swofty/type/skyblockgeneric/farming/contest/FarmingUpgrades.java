package net.swofty.type.skyblockgeneric.farming.contest;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointGardenCore;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointGardenGreenhouse;
import net.swofty.type.skyblockgeneric.farming.FarmingCrop;
import net.swofty.type.skyblockgeneric.farming.contest.ContestBracket.Medal;
import net.swofty.type.skyblockgeneric.garden.GardenData;
import net.swofty.type.skyblockgeneric.levels.SkyBlockLevelCause;
import net.swofty.type.skyblockgeneric.levels.abstr.SkyBlockLevelCauseAbstr;
import net.swofty.type.skyblockgeneric.skill.SkillCategories;
import net.swofty.type.skyblockgeneric.skill.SkillCategory;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.Arrays;
import java.util.List;

/** What Anita sells for medals, and the farming statistics that follow from it and from the Garden. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class FarmingUpgrades {
    public static final int FORTUNE_PER_TIER = 4;
    public static final int BASE_LEVEL_CAP = 50;
    public static final Price PERSONAL_BESTS = new Price(2, 64);
    public static final List<Price> EXTRA_FORTUNE = List.of(
            new Price(1, 0), new Price(1, 50), new Price(1, 50), new Price(2, 100), new Price(2, 100),
            new Price(3, 150), new Price(3, 150), new Price(4, 200), new Price(4, 200), new Price(5, 250),
            new Price(6, 300), new Price(7, 350), new Price(8, 400), new Price(9, 450), new Price(10, 1_000));
    public static final List<Price> LEVEL_CAP = List.of(
            new Price(1, 0), new Price(1, 50), new Price(1, 50), new Price(1, 100), new Price(1, 100),
            new Price(2, 150), new Price(2, 150), new Price(2, 200), new Price(2, 250), new Price(3, 500));
    private static final double MAXIMUM_PERSONAL_BEST_FORTUNE = 100;
    private static final int FORTUNE_PER_CROP_UPGRADE = 5;
    private static final int FORTUNE_PER_PLOT = 3;
    private static final int FORTUNE_PER_DNA_MILESTONE = 5;
    private static final String CENTRAL_PLOT = "central";

    public record Price(int goldMedals, int tickets) {
    }

    public static ItemStatistics getStatistics(SkyBlockPlayer player) {
        GardenData.GardenPersonalData personal = JacobContests.personal(player);
        GardenData.GardenCoreData core = player.getSkyblockDataHandler()
                .get(SkyBlockDataHandler.Data.GARDEN_CORE, DatapointGardenCore.class).getValue();
        int dnaMilestone = player.getSkyblockDataHandler()
                .get(SkyBlockDataHandler.Data.GARDEN_GREENHOUSE, DatapointGardenGreenhouse.class).getValue().getDnaMilestone();
        long plots = core.getUnlockedPlots().stream().filter(plot -> !plot.equals(CENTRAL_PLOT)).count();

        ItemStatistics statistics = ItemStatistics.empty().addBase(ItemStatistic.FARMING_FORTUNE,
                (double) personal.getExtraFarmingFortune() * FORTUNE_PER_TIER
                        + plots * FORTUNE_PER_PLOT + dnaMilestone * FORTUNE_PER_DNA_MILESTONE);
        for (FarmingCrop crop : FarmingCrop.values()) {
            double fortune = core.getCropUpgrades().getOrDefault(crop.name(), 0) * FORTUNE_PER_CROP_UPGRADE;
            if (personal.isPersonalBestsPerk()) {
                fortune += personalBestFortune(crop, personal.getContestPersonalBests().getOrDefault(crop.name(), 0L));
            }
            if (fortune > 0) statistics = statistics.addBase(crop.getFortune(), fortune);
        }
        return statistics;
    }

    static double personalBestFortune(FarmingCrop crop, long personalBest) {
        return Math.min(MAXIMUM_PERSONAL_BEST_FORTUNE, personalBest / (crop.getPersonalBestStep() * 10D));
    }

    public static int farmingLevelCap(SkyBlockPlayer player) {
        return BASE_LEVEL_CAP + JacobContests.personal(player).getFarmingLevelCap();
    }

    public static int uniqueCrops(SkyBlockPlayer player, ContestBracket bracket) {
        return (int) Arrays.stream(FarmingCrop.values()).filter(crop -> JacobContests.hasReached(player, crop.name(), bracket)).count();
    }

    public static boolean buyExtraFortune(SkyBlockPlayer player) {
        GardenData.GardenPersonalData personal = JacobContests.personal(player);
        int tier = personal.getExtraFarmingFortune();
        if (tier >= EXTRA_FORTUNE.size() || !pay(player, EXTRA_FORTUNE.get(tier))) return false;
        personal.setExtraFarmingFortune(tier + 1);
        return true;
    }

    /** Every level above 50 needs a gold medal in one more crop. */
    public static boolean buyLevelCap(SkyBlockPlayer player) {
        GardenData.GardenPersonalData personal = JacobContests.personal(player);
        int tier = personal.getFarmingLevelCap();
        if (tier >= LEVEL_CAP.size() || uniqueCrops(player, ContestBracket.GOLD) <= tier || !pay(player, LEVEL_CAP.get(tier))) return false;
        int levelBefore = player.getSkills().getCurrentLevel(SkillCategories.FARMING);
        personal.setFarmingLevelCap(tier + 1);
        if (player.getSkills().getCurrentLevel(SkillCategories.FARMING) > levelBefore) grantLevel(player, levelBefore + 1);
        return true;
    }

    /** Profiles from before the cap existed may have been paid for this level already. */
    private static void grantLevel(SkyBlockPlayer player, int level) {
        SkyBlockLevelCauseAbstr cause = SkyBlockLevelCause.getSkillCause(SkillCategories.FARMING, level);
        if (cause != null && player.getSkyBlockExperience().hasExperienceFor(cause)) return;
        for (SkillCategory.Reward reward : SkillCategories.FARMING.asCategory().getReward(level).unlocks()) reward.onUnlock(player);
    }

    public static boolean buyPersonalBests(SkyBlockPlayer player) {
        GardenData.GardenPersonalData personal = JacobContests.personal(player);
        if (personal.isPersonalBestsPerk() || !pay(player, PERSONAL_BESTS)) return false;
        personal.setPersonalBestsPerk(true);
        return true;
    }

    private static boolean pay(SkyBlockPlayer player, Price price) {
        return pay(player, Medal.GOLD, price.goldMedals(), price.tickets());
    }

    public static boolean canPay(SkyBlockPlayer player, Medal medal, int medals, int tickets) {
        return medals(player, medal) >= medals && tickets(player) >= tickets;
    }

    public static boolean pay(SkyBlockPlayer player, Medal medal, int medals, int tickets) {
        if (!canPay(player, medal, medals, tickets)) return false;
        GardenData.GardenPersonalData personal = JacobContests.personal(player);
        int stored = Math.min(tickets, personal.getJacobsTickets());
        if (tickets > stored && !player.removeItemFromPlayer(ItemType.JACOBS_TICKET, tickets - stored)) return false;
        personal.setJacobsTickets(personal.getJacobsTickets() - stored);
        if (medals > 0) addMedals(player, medal, -medals);
        return true;
    }

    public static int medals(SkyBlockPlayer player, Medal medal) {
        return JacobContests.personal(player).getMedals().getOrDefault(medal.name(), 0);
    }

    public static void addMedals(SkyBlockPlayer player, Medal medal, int amount) {
        JacobContests.personal(player).getMedals().merge(medal.name(), amount, Integer::sum);
    }

    /** Older profiles have a number of tickets stored, new ones carry them as items. */
    public static int tickets(SkyBlockPlayer player) {
        return JacobContests.personal(player).getJacobsTickets() + player.getAmountInInventory(ItemType.JACOBS_TICKET)
                + player.getSackItems().getAmount(ItemType.JACOBS_TICKET);
    }
}
