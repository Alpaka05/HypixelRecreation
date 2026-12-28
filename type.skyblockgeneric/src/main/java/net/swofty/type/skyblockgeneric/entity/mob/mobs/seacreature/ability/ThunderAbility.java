package net.swofty.type.skyblockgeneric.entity.mob.mobs.seacreature.ability;

import net.minestom.server.coordinate.Pos;
import net.minestom.server.coordinate.Vec;
import net.minestom.server.particle.Particle;
import net.minestom.server.timer.TaskSchedule;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.seacreature.SeaCreatureAbility;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.seacreature.SeaCreatureMob;

public final class ThunderAbility implements SeaCreatureAbility {
    private static final double RANGE = 20;
    private static final double LASER_DAMAGE = 2_000;
    private static final double LANTERN_DAMAGE = 15_000;
    private static final double LANTERN_RADIUS = 3;
    private static final double SLAM_RADIUS = 4;

    private int ticks;

    @Override
    public void tick(SeaCreatureMob mob) {
        ticks++;
        if (ticks % 60 == 0) {
            SeaCreatureAttacks.nearestPlayer(mob, RANGE)
                    .ifPresent(player -> SeaCreatureAttacks.beam(mob, player, Particle.ELECTRIC_SPARK, LASER_DAMAGE));
        }
        if (ticks % 100 == 0) {
            SeaCreatureAttacks.nearestPlayer(mob, RANGE).ifPresent(player -> {
                Pos center = player.getPosition();
                SeaCreatureAttacks.ring(mob, center, LANTERN_RADIUS, Particle.END_ROD, Particle.SOUL_FIRE_FLAME);
                SeaCreatureAttacks.delayedStrike(mob, center, LANTERN_RADIUS, 20, LANTERN_DAMAGE);
            });
        }
        if (ticks % 160 == 0 && SeaCreatureAttacks.nearestPlayer(mob, RANGE).isPresent()) {
            mob.setVelocity(new Vec(0, 16, 0));
            mob.scheduler().buildTask(() -> {
                if (mob.isRemoved() || mob.isDead()) return;
                mob.setVelocity(new Vec(0, -30, 0));
                SeaCreatureAttacks.damageAround(mob, mob.getPosition(), SLAM_RADIUS, mob.getProfile().damage());
            }).delay(TaskSchedule.tick(20)).schedule();
        }
    }
}
