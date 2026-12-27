package net.swofty.type.skyblockgeneric.item.handlers.ability.abilities;

import net.minestom.server.coordinate.Pos;
import net.minestom.server.coordinate.Vec;
import net.minestom.server.item.Material;
import net.minestom.server.network.packet.server.play.ParticlePacket;
import net.minestom.server.particle.Particle;
import net.swofty.commons.StringUtility;
import net.swofty.type.skyblockgeneric.entity.AbilityProjectile;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.item.handlers.ability.AbilityDamage;
import net.swofty.type.skyblockgeneric.item.handlers.ability.RegisteredAbility;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

public class ShowtimeAbility extends RegisteredAbility {
    private static final double SCALING = 0.2;
    private static final double EXPLOSION_RADIUS = 2;
    private static final int TICKS_PER_SHOT = 5;
    private static final double BLOCKS_PER_TICK = 0.6;

    public ShowtimeAbility(String id, int damage) {
        super(id, "Showtime",
                (_, _) -> "<7>Shoots balloons that create a large explosion on impact, dealing up to <c>"
                        + StringUtility.commaify(damage) + " <7>damage.",
                AbilityActivation.RIGHT_CLICK, TICKS_PER_SHOT, new AbilityManaCost(90),
                (player, _, _, _) -> {
                    double initialDamage = AbilityDamage.initial(player, damage, SCALING);
                    AbilityProjectile.ofItem(player, Material.RED_WOOL, BLOCKS_PER_TICK)
                            .onEnd(position -> {
                                for (SkyBlockMob mob : AbilityDamage.mobsWithin(player.getInstance(), position, EXPLOSION_RADIUS)) {
                                    AbilityDamage.hit(player, mob, initialDamage);
                                }
                                player.getInstance().sendGroupedPacket(new ParticlePacket(Particle.FIREWORK,
                                        position, new Vec(0.5, 0.5, 0.5), 0.1f, 20));
                                launchCaster(player, position);
                            })
                            .launch();
                    return true;
                });
    }

    private static void launchCaster(SkyBlockPlayer player, Pos impact) {
        if (player.getPosition().distance(impact) > EXPLOSION_RADIUS) return;
        Vec backwards = player.getPosition().withPitch(0).direction().neg();
        player.setVelocity(backwards.mul(28).withY(10));
    }
}
