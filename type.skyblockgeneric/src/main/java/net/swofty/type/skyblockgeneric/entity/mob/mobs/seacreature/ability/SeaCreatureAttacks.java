package net.swofty.type.skyblockgeneric.entity.mob.mobs.seacreature.ability;

import lombok.experimental.UtilityClass;
import net.minestom.server.coordinate.Point;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.coordinate.Vec;
import net.minestom.server.entity.damage.EntityDamage;
import net.minestom.server.instance.Instance;
import net.minestom.server.network.packet.server.play.ParticlePacket;
import net.minestom.server.particle.Particle;
import net.minestom.server.timer.TaskSchedule;
import net.swofty.type.skyblockgeneric.enchantment.ArmorEnchantments;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.seacreature.SeaCreatureMob;
import net.swofty.type.skyblockgeneric.item.set.ArmorSetEffectDispatcher;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@UtilityClass
class SeaCreatureAttacks {
    static Optional<SkyBlockPlayer> nearestPlayer(SeaCreatureMob mob, double range) {
        return players(mob, mob.getPosition(), range).stream()
                .min(Comparator.comparingDouble(player -> player.getPosition().distanceSquared(mob.getPosition())));
    }

    static void beam(SeaCreatureMob mob, SkyBlockPlayer target, Particle particle, double damage) {
        Pos from = mob.getPosition().add(0, mob.getEyeHeight(), 0);
        Vec path = target.getPosition().add(0, 1, 0).sub(from).asVec();
        double length = path.length();
        for (double step = 1; step < length; step += 0.5) {
            show(mob, particle, from.add(path.mul(step / length)));
        }
        hit(mob, target, damage);
    }

    static void delayedStrike(SeaCreatureMob mob, Pos center, double radius, int delayTicks, double damage) {
        mob.scheduler().buildTask(() -> {
            if (mob.isRemoved() || mob.isDead()) return;
            show(mob, Particle.EXPLOSION, center);
            damageAround(mob, center, radius, damage);
        }).delay(TaskSchedule.tick(delayTicks)).schedule();
    }

    static void damageAround(SeaCreatureMob mob, Pos center, double radius, double damage) {
        players(mob, center, radius).forEach(player -> hit(mob, player, damage));
    }

    static void ring(SeaCreatureMob mob, Pos center, double radius, Particle... particles) {
        for (int i = 0; i < 24; i++) {
            double angle = Math.PI * 2 * i / 24;
            show(mob, particles[i % particles.length], center.add(Math.cos(angle) * radius, 0.2, Math.sin(angle) * radius));
        }
    }

    private static List<SkyBlockPlayer> players(SeaCreatureMob mob, Point center, double range) {
        Instance instance = mob.getInstance();
        if (instance == null) return List.of();
        return instance.getPlayers().stream()
                .filter(SkyBlockPlayer.class::isInstance).map(SkyBlockPlayer.class::cast)
                .filter(player -> !player.isDead() && player.getPosition().distance(center) <= range)
                .toList();
    }

    private static void hit(SeaCreatureMob mob, SkyBlockPlayer player, double damage) {
        if (ArmorSetEffectDispatcher.preventsSeaCreatures(player)) return;
        double defense = Math.max(0, player.getDefense());
        defense += ArmorEnchantments.bonusDefense(player, mob, defense, false);
        player.damage(new EntityDamage(mob, (float) (damage * 100 / (100 + defense))));
    }

    private static void show(SeaCreatureMob mob, Particle particle, Point position) {
        Instance instance = mob.getInstance();
        if (instance != null) instance.sendGroupedPacket(new ParticlePacket(particle, position, Vec.ZERO, 0, 1));
    }
}
