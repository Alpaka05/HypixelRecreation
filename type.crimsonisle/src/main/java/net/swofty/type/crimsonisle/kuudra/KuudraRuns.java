package net.swofty.type.crimsonisle.kuudra;

import lombok.experimental.UtilityClass;
import net.minestom.server.MinecraftServer;
import net.minestom.server.timer.TaskSchedule;
import net.swofty.type.skyblockgeneric.item.set.KuudraTier;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/** The Kuudra runs on this server and the players who are on their way to them. */
@UtilityClass
public class KuudraRuns {
    private static final int MAXIMUM_RUNS = 8;
    private static final List<KuudraRun> RUNS = new CopyOnWriteArrayList<>();
    private static final Map<UUID, KuudraRun> INVITED = new ConcurrentHashMap<>();

    public static void initialize() {
        MinecraftServer.getSchedulerManager().buildTask(() -> {
            for (KuudraRun run : RUNS) {
                if (!run.disposeIfEmpty()) continue;
                RUNS.remove(run);
                INVITED.values().removeIf(run::equals);
            }
        }).repeat(TaskSchedule.seconds(1)).schedule();
    }

    public static synchronized @Nullable KuudraRun create(KuudraTier tier, int players) {
        if (RUNS.size() >= MAXIMUM_RUNS) return null;
        KuudraRun run = new KuudraRun(tier, players);
        RUNS.add(run);
        return run;
    }

    static void invite(UUID player, KuudraRun run) {
        INVITED.put(player, run);
    }

    public static @Nullable KuudraRun takeInvitation(UUID player) {
        return INVITED.remove(player);
    }
}
