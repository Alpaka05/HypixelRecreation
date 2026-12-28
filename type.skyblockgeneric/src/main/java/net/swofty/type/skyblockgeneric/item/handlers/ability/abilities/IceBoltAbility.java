package net.swofty.type.skyblockgeneric.item.handlers.ability.abilities;

import net.minestom.server.coordinate.Vec;
import net.minestom.server.item.Material;
import net.minestom.server.network.packet.server.play.ParticlePacket;
import net.minestom.server.particle.Particle;
import net.swofty.commons.StringUtility;
import net.swofty.type.skyblockgeneric.entity.AbilityProjectile;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.item.handlers.ability.AbilityDamage;
import net.swofty.type.skyblockgeneric.item.handlers.ability.RegisteredAbility;

public class IceBoltAbility extends RegisteredAbility {
    private static final double SCALING = 0.3;
    private static final double SLOW_PERCENT = 50;
    private static final long SLOW_MILLIS = 5_000;
    private static final double EXPLOSION_RADIUS = 3;
    private static final double BLOCKS_PER_TICK = 1.2;

    public IceBoltAbility(String id, int damage, int manaCost, boolean explodes) {
        super(id, "Ice Bolt",
                (_, _) -> "<7>Shoots <a>1 <7>Ice Bolt that deals <c>" + StringUtility.commaify(damage)
                        + " <7>damage and slows enemies hit for <a>5 <7>seconds!"
                        + (explodes ? " When hitting the ground, also creates an explosion of <a>3 <7>blocks, dealing the same damage." : ""),
                AbilityActivation.RIGHT_CLICK, 0, new AbilityManaCost(manaCost),
                (player, _, _, _) -> {
                    double initialDamage = AbilityDamage.initial(player, damage, SCALING);
                    AbilityProjectile.ofItem(player, Material.ICE, BLOCKS_PER_TICK)
                            .trail(Particle.SNOWFLAKE)
                            .onMobHit(mob -> {
                                AbilityDamage.hit(player, mob, initialDamage);
                                mob.slow(SLOW_PERCENT, SLOW_MILLIS);
                                return true;
                            })
                            .onBlockHit(position -> {
                                if (!explodes) return;
                                for (SkyBlockMob mob : AbilityDamage.mobsWithin(player.getInstance(), position, EXPLOSION_RADIUS)) {
                                    AbilityDamage.hit(player, mob, initialDamage);
                                }
                                player.getInstance().sendGroupedPacket(new ParticlePacket(Particle.SNOWFLAKE,
                                        position, new Vec(1.5, 0.5, 1.5), 0.05f, 30));
                            })
                            .launch();
                    return true;
                });
    }
}
