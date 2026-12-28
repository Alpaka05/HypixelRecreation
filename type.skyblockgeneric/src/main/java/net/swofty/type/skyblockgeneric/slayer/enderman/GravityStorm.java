package net.swofty.type.skyblockgeneric.slayer.enderman;

import java.time.Duration;
import java.util.List;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.minestom.server.MinecraftServer;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.coordinate.Vec;
import net.minestom.server.entity.Entity;
import net.minestom.server.entity.EntityType;
import net.minestom.server.entity.metadata.other.FallingBlockMeta;
import net.minestom.server.instance.Instance;
import net.minestom.server.instance.block.Block;
import net.minestom.server.timer.TaskSchedule;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.slayer.SlayerBossMob;

/** The Gyrokinetic Wand's rift: pulls every mob within 10 blocks to its centre and holds them for 4 seconds. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class GravityStorm {
    private static final double RADIUS = 10D;
    private static final int HOLD_TICKS = 80;
    private static final double HELD_WITHIN = 1D;
    private static final double MAX_PULL_SPEED = 20D;
    private static final int WAVE_BLOCKS = 24;
    private static final int WAVE_TICKS = 20;
    private static final Block[] WAVE_COLOURS = {Block.BLACK_CONCRETE, Block.PURPLE_CONCRETE};

    public static void open(Instance instance, Pos centre) {
        List<SkyBlockMob> caught = instance.getNearbyEntities(centre, RADIUS).stream()
            .filter(entity -> entity instanceof SkyBlockMob && !(entity instanceof SlayerBossMob))
            .map(SkyBlockMob.class::cast)
            .toList();
        showWave(instance, centre);

        int[] ticks = {0};
        MinecraftServer.getSchedulerManager().submitTask(() -> {
            caught.stream().filter(mob -> !mob.isDead() && !mob.isRemoved()).forEach(mob -> pull(mob, centre));
            return ++ticks[0] >= HOLD_TICKS ? TaskSchedule.stop() : TaskSchedule.tick(1);
        });
    }

    private static void pull(SkyBlockMob mob, Pos centre) {
        Vec path = centre.sub(mob.getPosition()).asVec();
        double distance = path.length();
        mob.getVanillaNavigator().stop();
        mob.setVelocity(distance <= HELD_WITHIN
            ? Vec.ZERO
            : path.normalize().mul(Math.min(MAX_PULL_SPEED, distance * 4)));
    }

    private static void showWave(Instance instance, Pos centre) {
        for (int i = 0; i < WAVE_BLOCKS; i++) {
            double angle = Math.PI * 2 * i / WAVE_BLOCKS;
            Vec outwards = new Vec(Math.cos(angle), 0, Math.sin(angle));
            Block colour = WAVE_COLOURS[i % WAVE_COLOURS.length];
            Entity block = new Entity(EntityType.FALLING_BLOCK);
            block.editEntityMeta(FallingBlockMeta.class, meta -> meta.setBlock(colour));
            block.setNoGravity(true);
            block.setInstance(instance, centre.add(outwards.mul(RADIUS)));
            block.setVelocity(outwards.mul(-RADIUS * 20D / WAVE_TICKS));
            block.scheduleRemove(Duration.ofMillis(WAVE_TICKS * 50L));
        }
    }
}
