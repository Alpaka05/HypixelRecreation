package net.swofty.type.skyblockgeneric.entity.mob.mobs.seacreature.ability;

import net.minestom.server.coordinate.Pos;
import net.minestom.server.coordinate.Vec;
import net.minestom.server.entity.Player;
import net.minestom.server.particle.Particle;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.seacreature.LavaSeaCreatureProfiles;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.seacreature.SeaCreatureAbility;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.seacreature.SeaCreatureMob;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.seacreature.SeaCreatureSpawner;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.IntStream;

public final class LordJawbusAbility implements SeaCreatureAbility {
    private static final double RANGE = 24;
    private static final double FIREBALL_DAMAGE = 2_500;
    private static final double LASER_DAMAGE = 30_000;
    private static final double[] FOLLOWER_PHASES = {0.6, 0.4, 0.2};
    private static final int FOLLOWERS = 2;
    private static final double FLOAT_HEIGHT = 5;

    private List<SeaCreatureMob> followers = List.of();
    private int phase;
    private int ticks;
    private double floatY;

    @Override
    public void tick(SeaCreatureMob mob) {
        if (isInvulnerable()) {
            if (followers.stream().allMatch(follower -> follower.isRemoved() || follower.isDead())) {
                followers = List.of();
                mob.setNoGravity(false);
                return;
            }
            mob.setVelocity(mob.getPosition().y() < floatY ? new Vec(0, 4, 0) : Vec.ZERO);
            if (ticks++ % 10 == 0) SeaCreatureAttacks.ring(mob, mob.getPosition(), 2, Particle.FLAME);
            return;
        }
        if (phase < FOLLOWER_PHASES.length && mob.getHealth() <= mob.getProfile().health() * FOLLOWER_PHASES[phase]) {
            phase++;
            callFollowers(mob);
            return;
        }

        ticks++;
        if (ticks % 40 == 0) {
            SeaCreatureAttacks.nearestPlayer(mob, RANGE).ifPresent(player -> {
                Pos center = player.getPosition();
                SeaCreatureAttacks.ring(mob, center, 1.5, Particle.FLAME);
                SeaCreatureAttacks.delayedStrike(mob, center, 1.5, 10, FIREBALL_DAMAGE);
            });
        }
        if (ticks % 200 == 0) {
            SeaCreatureAttacks.nearestPlayer(mob, RANGE)
                    .ifPresent(player -> SeaCreatureAttacks.beam(mob, player, Particle.FLAME, LASER_DAMAGE));
        }
    }

    @Override
    public boolean blocksDamage(SeaCreatureMob mob, @Nullable Player attacker) {
        return isInvulnerable();
    }

    private boolean isInvulnerable() {
        return !followers.isEmpty();
    }

    private void callFollowers(SeaCreatureMob mob) {
        floatY = mob.getPosition().y() + FLOAT_HEIGHT;
        mob.setNoGravity(true);
        followers = IntStream.range(0, FOLLOWERS).mapToObj(_ -> {
            var choices = LavaSeaCreatureProfiles.JAWBUS_FOLLOWERS;
            return SeaCreatureSpawner.summon(mob, choices.get(ThreadLocalRandom.current().nextInt(choices.size())), mob.getPosition());
        }).toList();
    }
}
