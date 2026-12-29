package net.swofty.type.skyblockgeneric.bestiary;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointBestiary;
import net.swofty.type.skyblockgeneric.skill.SkillCategories;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.stream.IntStream;

/** Ten family tiers are one milestone. Its Health counts at once, the Combat Experience is claimed in the Bestiary. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class BestiaryMilestones {
    public static final int TIERS_PER_MILESTONE = 10;
    public static final int HEALTH_PER_MILESTONE = 1;
    private static final int COMBAT_XP_INTERVAL = 5;
    private static final int SKYBLOCK_XP_INTERVAL = 10;
    private static final int SKYBLOCK_XP = 10;
    private static final int[] COMBAT_XP = {
            5_000, 10_000, 20_000, 30_000, 45_000, 50_000, 65_000, 80_000, 100_000, 125_000,
            150_000, 175_000, 200_000, 250_000, 300_000, 350_000, 400_000, 500_000, 750_000, 1_000_000
    };

    /** The highest milestone all families together can reach. */
    public static int highest() {
        return BestiaryRegistry.families().stream().mapToInt(BestiaryFamily::maxTier).sum() / TIERS_PER_MILESTONE;
    }

    public static int combatXp(int milestone) {
        if (milestone % COMBAT_XP_INTERVAL != 0) return 0;
        return COMBAT_XP[Math.min(milestone / COMBAT_XP_INTERVAL, COMBAT_XP.length) - 1];
    }

    public static int skyBlockXp(int milestone) {
        return milestone % SKYBLOCK_XP_INTERVAL == 0 ? SKYBLOCK_XP : 0;
    }

    public static boolean hasRewardToClaim(DatapointBestiary.PlayerBestiary bestiary) {
        return IntStream.rangeClosed(bestiary.getClaimedMilestone() + 1, bestiary.getMilestone())
                .anyMatch(milestone -> combatXp(milestone) > 0);
    }

    public static void claim(SkyBlockPlayer player) {
        DatapointBestiary.PlayerBestiary bestiary = player.getBestiaryData();
        int claimed = bestiary.getClaimedMilestone();
        int reached = bestiary.getMilestone();
        if (reached <= claimed) return;
        bestiary.setClaimedMilestone(reached);

        double combatXp = 0;
        for (int milestone = claimed + 1; milestone <= reached; milestone++) {
            combatXp += combatXp(milestone);
        }
        // Combat Wisdom does not raise this experience.
        if (combatXp > 0) {
            player.getSkills().setRaw(player, SkillCategories.COMBAT,
                    player.getSkills().getRaw(SkillCategories.COMBAT) + combatXp);
        }
    }
}
