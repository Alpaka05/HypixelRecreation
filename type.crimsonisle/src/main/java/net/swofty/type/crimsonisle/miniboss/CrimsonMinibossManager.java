package net.swofty.type.crimsonisle.miniboss;

import net.minestom.server.MinecraftServer;
import net.minestom.server.instance.Instance;
import net.minestom.server.timer.TaskSchedule;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.crimsonisle.miniboss.CrimsonMiniboss;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.crimsonisle.miniboss.CrimsonMinibossMob;
import org.tinylog.Logger;

import java.util.EnumMap;
import java.util.Map;

/** Keeps the five minibosses spawned and brings each back after its respawn time. */
public final class CrimsonMinibossManager {
    private final Instance instance;
    private final Map<CrimsonMiniboss, CrimsonMinibossMob> alive = new EnumMap<>(CrimsonMiniboss.class);
    private final Map<CrimsonMiniboss, Long> nextSpawns = new EnumMap<>(CrimsonMiniboss.class);

    private CrimsonMinibossManager(Instance instance) {
        this.instance = instance;
    }

    public static void initialize(Instance instance) {
        CrimsonMinibossManager manager = new CrimsonMinibossManager(instance);
        MinecraftServer.getSchedulerManager().buildTask(manager::tick)
                .delay(TaskSchedule.seconds(1)).repeat(TaskSchedule.seconds(1)).schedule();
    }

    private void tick() {
        long now = System.currentTimeMillis();
        for (CrimsonMiniboss boss : CrimsonMiniboss.values()) {
            try {
                update(boss, now);
            } catch (RuntimeException exception) {
                Logger.error(exception, "Could not update {}", boss.getDisplayName());
            }
        }
    }

    private void update(CrimsonMiniboss boss, long now) {
        CrimsonMinibossMob mob = alive.get(boss);
        if (mob != null) {
            if (!mob.isDead() && !mob.isRemoved()) return;
            alive.remove(boss);
            nextSpawns.put(boss, boss.nextSpawnAt(now));
        }
        if (now >= nextSpawns.getOrDefault(boss, 0L)) spawn(boss);
    }

    private void spawn(CrimsonMiniboss boss) {
        CrimsonMinibossMob mob = boss.getFactory().get();
        alive.put(boss, mob);
        instance.loadOptionalChunk(boss.spawnColumn())
                .thenCompose(_ -> mob.setInstance(instance, boss.spawnPosition(instance)))
                .thenRun(mob::announceSpawn)
                .exceptionally(exception -> {
                    Logger.error(exception, "Could not spawn {}", boss.getDisplayName());
                    mob.remove();
                    return null;
                });
    }
}
