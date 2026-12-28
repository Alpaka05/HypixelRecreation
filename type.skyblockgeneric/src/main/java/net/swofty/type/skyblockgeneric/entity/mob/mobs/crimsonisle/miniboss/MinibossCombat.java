package net.swofty.type.skyblockgeneric.entity.mob.mobs.crimsonisle.miniboss;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import net.minestom.server.coordinate.Point;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.coordinate.Vec;
import net.minestom.server.entity.Entity;
import net.minestom.server.entity.damage.EntityDamage;
import net.minestom.server.instance.Instance;
import net.minestom.server.network.packet.server.play.ParticlePacket;
import net.minestom.server.particle.Particle;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.event.value.SkyBlockValueEvent;
import net.swofty.type.skyblockgeneric.event.value.events.PlayerDamagedByMobValueUpdateEvent;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.user.statistics.PlayerStatistics;
import net.swofty.type.skyblockgeneric.user.statistics.TemporaryStatistic;
import net.swofty.type.skyblockgeneric.utility.DamageIndicator;

import java.util.Comparator;
import java.util.List;

/** What the minibosses and their summons share when they attack: ability damage, slows, particles. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
final class MinibossCombat {
    private static final double PARTICLE_RANGE = 48;

    /** Ability damage of a fixed size, reduced by the player's defense like a melee hit. Returns the damage dealt. */
    static float strike(SkyBlockMob source, SkyBlockPlayer player, double damage) {
        ItemStatistics attack = ItemStatistics.builder().withBase(ItemStatistic.DAMAGE, damage).build();
        double reduced = PlayerStatistics.runPrimaryDamageFormula(attack, player.getStatistics().allStatistics()).getKey();
        PlayerDamagedByMobValueUpdateEvent event =
                new PlayerDamagedByMobValueUpdateEvent(player, (float) reduced, source);
        SkyBlockValueEvent.callValueUpdateEvent(event);
        float dealt = ((Number) event.getValue()).floatValue();
        strikeTrue(source, player, dealt);
        return dealt;
    }

    /** Damage that ignores defense, for attacks that take a share of the player's health. */
    static void strikeTrue(SkyBlockMob source, SkyBlockPlayer player, float damage) {
        if (damage <= 0) return;
        player.damage(new EntityDamage(source, damage));
        new DamageIndicator().damage(damage).pos(player.getPosition()).display(player.getInstance());
    }

    static void slow(SkyBlockPlayer player, double speed, int ticks) {
        player.getStatistics().boostStatistic(TemporaryStatistic.builder()
                .withStatistics(ItemStatistics.builder().withBase(ItemStatistic.SPEED, -speed).build())
                .withExpirationInTicks(ticks)
                .build());
    }

    static List<SkyBlockPlayer> players(Instance instance) {
        if (instance == null) return List.of();
        return instance.getPlayers().stream()
                .filter(SkyBlockPlayer.class::isInstance)
                .map(SkyBlockPlayer.class::cast)
                .filter(player -> !player.isDead())
                .toList();
    }

    static List<SkyBlockPlayer> playersNear(Instance instance, Point center, double range) {
        return players(instance).stream()
                .filter(player -> player.getPosition().distanceSquared(center) <= range * range)
                .toList();
    }

    static SkyBlockPlayer nearest(List<SkyBlockPlayer> players, Point center) {
        return players.stream()
                .min(Comparator.comparingDouble(player -> player.getPosition().distanceSquared(center)))
                .orElse(null);
    }

    static double horizontalDistance(Point first, Point second) {
        return Math.hypot(first.x() - second.x(), first.z() - second.z());
    }

    static Vec aim(Point from, Entity target) {
        Vec direction = target.getPosition().add(0, target.getEyeHeight() * 0.6, 0).sub(from).asVec();
        return direction.lengthSquared() < 1.0E-6 ? new Vec(0, -1, 0) : direction.normalize();
    }

    static void particles(Instance instance, Particle particle, Point at, double spread, int count) {
        if (instance == null) return;
        ParticlePacket packet = new ParticlePacket(particle, true, true, at.x(), at.y(), at.z(),
                (float) spread, (float) spread, (float) spread, 0.01f, count);
        playersNear(instance, at, PARTICLE_RANGE).forEach(player -> player.sendPacket(packet));
    }

    static void ring(Instance instance, Particle particle, Point center, double radius, int points) {
        for (int i = 0; i < points; i++) {
            double angle = Math.PI * 2 * i / points;
            particles(instance, particle,
                    center.add(Math.cos(angle) * radius, 0.15, Math.sin(angle) * radius), 0.05, 1);
        }
    }

    static void beam(Instance instance, Particle particle, Point from, Point to) {
        double length = from.distance(to);
        for (double travelled = 0; travelled < length; travelled += 0.75) {
            double progress = travelled / length;
            particles(instance, particle, new Pos(
                    from.x() + (to.x() - from.x()) * progress,
                    from.y() + (to.y() - from.y()) * progress,
                    from.z() + (to.z() - from.z()) * progress), 0, 1);
        }
    }

    static void sound(Instance instance, String key, Point at, float volume, float pitch) {
        if (instance == null) return;
        instance.playSound(Sound.sound(Key.key(key), Sound.Source.HOSTILE, volume, pitch), at);
    }
}
