package net.swofty.type.skyblockgeneric.levels;

import lombok.experimental.UtilityClass;
import net.minestom.server.tag.Tag;
import net.swofty.type.generic.leaderboard.LeaderboardService;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.LockSupport;

/** The place of a player on the SkyBlock XP leaderboard. It is looked up in the background and remembered on the player. */
@UtilityClass
public class SkyBlockLevelRanking {
    public static final int REQUIRED_LEVEL = 10;
    private static final String LEADERBOARD = "skyblock:level";
    private static final long DELAY_MS = 1_000;
    private static final Tag<Double> PENDING_XP = Tag.Transient("skyblock_level_rank_pending");
    private static final Tag<Integer> RANK = Tag.<Integer>Transient("skyblock_level_rank").defaultValue(0);

    /** Experience often comes in many small parts at once, which become a single update. */
    public static void update(SkyBlockPlayer player) {
        if (!LeaderboardService.isInitialized()) return;
        boolean pending = player.hasTag(PENDING_XP);
        player.setTag(PENDING_XP, player.getSkyBlockExperience().getTotalXP());
        if (pending) return;
        Thread.startVirtualThread(() -> {
            LockSupport.parkNanos(TimeUnit.MILLISECONDS.toNanos(DELAY_MS));
            double xp = player.getTag(PENDING_XP);
            player.removeTag(PENDING_XP);
            LeaderboardService.updateScore(LEADERBOARD, player.getUuid(), xp);
            player.setTag(RANK, LeaderboardService.getPlayerRank(LEADERBOARD, player.getUuid()));
        });
    }

    /** @return 0 or less while the rank is not known */
    public static int get(SkyBlockPlayer player) {
        return player.getTag(RANK);
    }
}
