package net.swofty.type.skyblockgeneric.levels;

import lombok.experimental.UtilityClass;
import net.minestom.server.tag.Tag;
import net.swofty.type.generic.leaderboard.LeaderboardService;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

/** The place of a player on the SkyBlock XP leaderboard. It is looked up in the background and remembered on the player. */
@UtilityClass
public class SkyBlockLevelRanking {
    public static final int REQUIRED_LEVEL = 10;
    private static final String LEADERBOARD = "skyblock:level";
    private static final Tag<Integer> RANK = Tag.<Integer>Transient("skyblock_level_rank").defaultValue(0);

    public static void update(SkyBlockPlayer player) {
        if (!LeaderboardService.isInitialized()) return;
        double xp = player.getSkyBlockExperience().getTotalXP();
        Thread.startVirtualThread(() -> {
            LeaderboardService.updateScore(LEADERBOARD, player.getUuid(), xp);
            player.setTag(RANK, LeaderboardService.getPlayerRank(LEADERBOARD, player.getUuid()));
        });
    }

    /** @return 0 or less while the rank is not known */
    public static int get(SkyBlockPlayer player) {
        return player.getTag(RANK);
    }
}
