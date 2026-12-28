package net.swofty.type.skyblockgeneric.utility;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.minestom.server.tag.Tag;
import net.minestom.server.timer.Task;
import net.minestom.server.timer.TaskSchedule;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class HealOverTime {

    /**
     * Heals once a second, the first time immediately. A new heal under the same tag replaces the running one, so
     * they never stack.
     */
    public static void start(SkyBlockPlayer player, Tag<Task> tag, double healthPerSecond, int seconds) {
        Task running = player.getTag(tag);
        if (running != null) {
            running.cancel();
        }

        int[] remaining = {seconds};
        player.setTag(tag, player.scheduler().submitTask(() -> {
            heal(player, healthPerSecond);
            return --remaining[0] > 0 ? TaskSchedule.seconds(1) : TaskSchedule.stop();
        }));
    }

    public static void heal(SkyBlockPlayer player, double amount) {
        if (player.getHealth() > 0) {
            player.setHealth((float) Math.min(player.getMaxHealth(), player.getHealth() + amount));
        }
    }
}
