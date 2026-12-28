package net.swofty.type.skyblockgeneric.item.handlers.ability.abilities;

import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.coordinate.Vec;
import net.minestom.server.network.packet.server.play.ParticlePacket;
import net.minestom.server.particle.Particle;
import net.swofty.type.skyblockgeneric.item.handlers.ability.AbilityDamage;
import net.swofty.type.skyblockgeneric.item.handlers.ability.RegisteredAbility;

public final class GiantsSlamAbility extends RegisteredAbility {
    private static final double DAMAGE = 100_000;
    private static final double SCALING = 0.05;
    private static final double RADIUS = 8;
    private static final double DISTANCE = 5;

    public GiantsSlamAbility() {
        super("GIANTS_SLAM", "Giant's Slam",
                (_, _) -> "<7>Slam your sword into the ground dealing <c>100,000 <7>damage to nearby enemies.",
                AbilityActivation.RIGHT_CLICK, 600, new AbilityManaCost(100),
                (player, _, _, _) -> {
                    Pos feet = player.getPosition();
                    Pos center = feet.add(feet.withPitch(0).direction().mul(DISTANCE));
                    AbilityDamage.hitAll(player, AbilityDamage.mobsWithin(player.getInstance(), center, RADIUS),
                            AbilityDamage.initial(player, DAMAGE, SCALING), "Giant's Sword");
                    player.getInstance().sendGroupedPacket(new ParticlePacket(Particle.EXPLOSION, center,
                            new Vec(RADIUS / 2, 0.5, RADIUS / 2), 0, 10));
                    player.getInstance().playSound(Sound.sound(Key.key("block.anvil.land"),
                            Sound.Source.PLAYER, 1f, 0.5f), center);
                    return true;
                });
    }
}
