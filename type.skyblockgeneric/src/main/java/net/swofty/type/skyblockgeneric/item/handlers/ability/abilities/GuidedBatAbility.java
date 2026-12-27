package net.swofty.type.skyblockgeneric.item.handlers.ability.abilities;

import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import net.minestom.server.coordinate.Vec;
import net.minestom.server.entity.EntityType;
import net.minestom.server.network.packet.server.play.ParticlePacket;
import net.minestom.server.particle.Particle;
import net.swofty.commons.StringUtility;
import net.swofty.type.skyblockgeneric.entity.AbilityProjectile;
import net.swofty.type.skyblockgeneric.item.handlers.ability.AbilityDamage;
import net.swofty.type.skyblockgeneric.item.handlers.ability.RegisteredAbility;

public class GuidedBatAbility extends RegisteredAbility {
    private static final double SCALING = 0.2;
    private static final double EXPLOSION_RADIUS = 6;
    private static final double BLOCKS_PER_TICK = 0.8;

    public GuidedBatAbility(String id, int damage) {
        super(id, "Guided Bat",
                (_, _) -> "<7>Shoots a guided spirit bat, following your aim and exploding for <c>"
                        + StringUtility.commaify(damage) + " <7>damage.",
                AbilityActivation.RIGHT_CLICK, 0, new AbilityManaCost(200),
                (player, _, _, _) -> {
                    double initialDamage = AbilityDamage.initial(player, damage, SCALING);
                    new AbilityProjectile(player, EntityType.BAT, BLOCKS_PER_TICK)
                            .steering(_ -> player.getPosition().direction().mul(BLOCKS_PER_TICK))
                            .hitRadius(0.5)
                            .onEnd(position -> {
                                AbilityDamage.hitAll(player, AbilityDamage.mobsWithin(player.getInstance(), position, EXPLOSION_RADIUS),
                                        initialDamage, "Spirit Sceptre");
                                player.getInstance().sendGroupedPacket(new ParticlePacket(Particle.EXPLOSION, position, Vec.ZERO, 0, 1));
                                player.getInstance().playSound(Sound.sound(Key.key("entity.generic.explode"),
                                        Sound.Source.PLAYER, 1f, 1f), position);
                            })
                            .launch();
                    return true;
                });
    }
}
