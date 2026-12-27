package net.swofty.type.generic.utility;

import net.minestom.server.MinecraftServer;
import net.minestom.server.timer.Task;
import net.minestom.server.timer.TaskSchedule;
import org.tinylog.Logger;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

public class ScheduleUtility {
    private static final long REPEATED_FAILURE_LOG_MILLIS = 60_000L;
    private static final Map<String, Long> LOGGED_FAILURES = new ConcurrentHashMap<>();

    public static Task delay(Runnable runnable, int ticks) {
        return MinecraftServer.getSchedulerManager().scheduleTask(runnable, TaskSchedule.tick(ticks), TaskSchedule.stop());
    }

    public static Task delay(Runnable runnable, TaskSchedule schedule) {
        return MinecraftServer.getSchedulerManager().scheduleTask(runnable, schedule, TaskSchedule.stop());
    }

    public static Task nextTick(Runnable runnable) {
        return MinecraftServer.getSchedulerManager().scheduleNextTick(runnable);
    }

    /**
     * Minestom permanently stops a repeating task whose body throws. Loops which serve every player go through
     * here, so that one failing element is skipped instead of ending the loop for the whole server.
     */
    public static <T> void forEachIsolated(String task, Iterable<T> elements, Consumer<? super T> action) {
        for (T element : elements) {
            runIsolated(task, () -> action.accept(element));
        }
    }

    public static void runIsolated(String task, Runnable action) {
        try {
            action.run();
        } catch (Exception exception) {
            long now = System.currentTimeMillis();
            Long loggedAt = LOGGED_FAILURES.get(task);
            if (loggedAt != null && now - loggedAt < REPEATED_FAILURE_LOG_MILLIS) return;
            LOGGED_FAILURES.put(task, now);
            Logger.error(exception, "Repeating task {} failed, continuing with the next run", task);
        }
    }

}
