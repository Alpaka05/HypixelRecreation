package net.swofty.type.skyblockgeneric.item.set.effects;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import net.minestom.server.coordinate.Vec;
import net.minestom.server.entity.EntityType;
import net.minestom.server.instance.Instance;
import net.minestom.server.network.packet.server.play.ParticlePacket;
import net.minestom.server.particle.Particle;
import net.swofty.type.skyblockgeneric.entity.AbilityProjectile;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.item.handlers.ability.AbilityDamage;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.Comparator;
import java.util.List;

/** A summoned creature that flies at an enemy and explodes on it. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
final class SeekingMinion {
    private static final double SEARCH_RADIUS = 16;
    private static final double EXPLOSION_RADIUS = 6;
    private static final double BLOCKS_PER_TICK = 0.8;

    /** Sends out up to {@code count} minions, each at another enemy as long as there are enough. */
    static boolean launch(SkyBlockPlayer player, EntityType type, int count, double damage) {
        List<SkyBlockMob> targets = AbilityDamage.mobsWithin(player.getInstance(), player.getPosition(), SEARCH_RADIUS).stream()
                .sorted(Comparator.comparingDouble(mob -> mob.getPosition().distanceSquared(player.getPosition())))
                .toList();
        if (targets.isEmpty()) return false;
        for (int index = 0; index < count; index++) launch(player, type, targets.get(index % targets.size()), damage);
        return true;
    }

    private static void launch(SkyBlockPlayer player, EntityType type, SkyBlockMob target, double damage) {
        AbilityProjectile minion = new AbilityProjectile(player, type, BLOCKS_PER_TICK);
        minion.steering(velocity -> {
                    if (target.isDead() || target.isRemoved()) return velocity;
                    Vec towards = target.getPosition().add(0, target.getEyeHeight() / 2, 0).sub(minion.getPosition()).asVec();
                    return towards.isZero() ? velocity : towards.normalize().mul(BLOCKS_PER_TICK);
                })
                .onEnd(position -> {
                    Instance instance = player.getInstance();
                    AbilityDamage.mobsWithin(instance, position, EXPLOSION_RADIUS)
                            .forEach(mob -> AbilityDamage.hit(player, mob, damage));
                    instance.sendGroupedPacket(new ParticlePacket(Particle.EXPLOSION, position, Vec.ZERO, 0, 1));
                    instance.playSound(Sound.sound(Key.key("entity.generic.explode"), Sound.Source.PLAYER, 1f, 1f), position);
                })
                .launch();
    }
}
