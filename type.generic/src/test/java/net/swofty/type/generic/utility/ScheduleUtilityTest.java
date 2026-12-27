package net.swofty.type.generic.utility;

import net.minestom.server.MinecraftServer;
import net.minestom.server.timer.Scheduler;
import net.minestom.server.timer.TaskSchedule;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ScheduleUtilityTest {
    @BeforeAll
    static void initialize() {
        MinecraftServer.init();
    }

    @Test
    void aFailingElementNeitherSkipsTheOthersNorEndsTheLoop() {
        Scheduler scheduler = Scheduler.newScheduler();
        AtomicInteger healthyRuns = new AtomicInteger();
        scheduler.submitTask(() -> {
            ScheduleUtility.forEachIsolated("test loop", List.of("broken", "healthy"), element -> {
                if (element.equals("broken")) throw new IllegalStateException("Data already unloaded");
                healthyRuns.incrementAndGet();
            });
            return TaskSchedule.tick(1);
        });

        for (int tick = 0; tick < 3; tick++) scheduler.processTick();

        assertEquals(4, healthyRuns.get());
    }
}
