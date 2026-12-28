package net.swofty.type.crimsonisle.matriarch;

import lombok.experimental.UtilityClass;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import net.minestom.server.MinecraftServer;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.coordinate.Vec;
import net.minestom.server.entity.Entity;
import net.minestom.server.entity.Player;
import net.minestom.server.instance.Instance;
import net.minestom.server.timer.TaskSchedule;
import net.swofty.type.skyblockgeneric.crimson.CrimsonIsleService;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointCrimsonIsle.CrimsonIsleData;
import net.swofty.type.skyblockgeneric.skill.SkillCategories;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.time.Duration;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** The Matriarch swallows whoever comes close to her while she holds Heavy Pearls. */
@UtilityClass
public class Matriarch {
    static final Pos MOUTH = new Pos(-540.5, 36, -888.5);

    private static final String COOLDOWN = "MATRIARCH";
    private static final Duration DIGESTION_COOLDOWN = Duration.ofMinutes(10);
    private static final int REQUIRED_COMBAT_LEVEL = 22;
    private static final double PULL_RANGE = 10;
    private static final double SWALLOW_RANGE = 2.5;
    private static final double PULL_SPEED = 10;
    private static final int PULL_INTERVAL = 5;
    private static final Map<UUID, StomachRun> RUNS = new ConcurrentHashMap<>();

    public static void start(Instance instance) {
        MinecraftServer.getSchedulerManager().scheduleTask(() -> RUNS.values().removeIf(run -> {
            run.tick();
            return run.isFinished();
        }), TaskSchedule.nextTick(), TaskSchedule.nextTick());
        MinecraftServer.getSchedulerManager().scheduleTask(() -> instance.getPlayers().forEach(Matriarch::pull),
                TaskSchedule.tick(PULL_INTERVAL), TaskSchedule.tick(PULL_INTERVAL));
    }

    public static void hit(Player player, Entity target) {
        StomachRun run = RUNS.get(player.getUuid());
        if (run != null) run.hit(target);
    }

    private static void pull(Player viewer) {
        double distance = viewer.getPosition().distance(MOUTH);
        if (distance > PULL_RANGE || !(viewer instanceof SkyBlockPlayer player) || !isEdible(player)) return;

        if (distance <= SWALLOW_RANGE) {
            swallow(player);
            return;
        }
        Vec direction = MOUTH.sub(player.getPosition()).asVec().normalize();
        player.setVelocity(direction.mul(PULL_SPEED));
    }

    private static void swallow(SkyBlockPlayer player) {
        StomachRun run = new StomachRun(player, player.getInstance());
        RUNS.put(player.getUuid(), run);
        player.playSound(Sound.sound(Key.key("entity.generic.eat"), Sound.Source.HOSTILE, 1f, 0.5f));
        run.start(CrimsonIsleService.getAvailablePearls(player));
    }

    static boolean isEdible(SkyBlockPlayer player) {
        return !RUNS.containsKey(player.getUuid()) && !player.isInChallenge()
                && player.getSkills().getCurrentLevel(SkillCategories.COMBAT) >= REQUIRED_COMBAT_LEVEL
                && !CrimsonIsleService.getData(player).isOnCooldown(COOLDOWN, System.currentTimeMillis())
                && CrimsonIsleService.getAvailablePearls(player) > 0;
    }

    static void startDigestionCooldown(SkyBlockPlayer player) {
        CrimsonIsleData data = CrimsonIsleService.getData(player);
        data.getNpcCooldowns().put(COOLDOWN, System.currentTimeMillis() + DIGESTION_COOLDOWN.toMillis());
        CrimsonIsleService.save(player, data);
    }
}
