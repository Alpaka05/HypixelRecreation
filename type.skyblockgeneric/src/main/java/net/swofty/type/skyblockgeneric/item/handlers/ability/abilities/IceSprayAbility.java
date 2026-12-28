package net.swofty.type.skyblockgeneric.item.handlers.ability.abilities;

import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.coordinate.Vec;
import net.minestom.server.network.packet.server.play.ParticlePacket;
import net.minestom.server.particle.Particle;
import net.swofty.commons.StringUtility;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.item.handlers.ability.AbilityDamage;
import net.swofty.type.skyblockgeneric.item.handlers.ability.RegisteredAbility;

public class IceSprayAbility extends RegisteredAbility {
    private static final double SCALING = 0.1;
    private static final double LENGTH = 7.5;
    private static final double ANGLE = 60;
    private static final long FREEZE_MS = 5000;
    private static final double FROZEN_DAMAGE_MULTIPLIER = 1.1;

    public IceSprayAbility(String id, int damage) {
        super(id, "Ice Spray",
                (_, _) -> "<7>Produces a cone of ice in front of the caster that deals <c>" + StringUtility.commaify(damage)
                        + " <7>damage to mobs and freezes them in place for <e>5 <7>seconds! Frozen mobs take <c>10% <7>increased damage!",
                AbilityActivation.RIGHT_CLICK, 100, new AbilityManaCost(50),
                (player, _, _, _) -> {
                    double initialDamage = AbilityDamage.initial(player, damage, SCALING);
                    for (SkyBlockMob mob : AbilityDamage.mobsInCone(player, LENGTH, ANGLE)) {
                        AbilityDamage.hit(player, mob, initialDamage);
                        mob.freeze(FREEZE_MS);
                        mob.expose(FROZEN_DAMAGE_MULTIPLIER, FREEZE_MS);
                    }

                    Pos eyes = player.getPosition().add(0, player.getEyeHeight() - 0.3, 0);
                    Vec direction = player.getPosition().direction();
                    for (double distance = 1; distance <= LENGTH; distance++) {
                        double spread = distance * Math.tan(Math.toRadians(ANGLE / 2)) / 2;
                        player.getInstance().sendGroupedPacket(new ParticlePacket(Particle.SNOWFLAKE,
                                eyes.add(direction.mul(distance)), new Vec(spread, spread / 2, spread), 0, 10));
                    }
                    player.getInstance().playSound(Sound.sound(Key.key("entity.ender_dragon.growl"),
                            Sound.Source.PLAYER, 1f, 1f), player.getPosition());
                    return true;
                });
    }
}
