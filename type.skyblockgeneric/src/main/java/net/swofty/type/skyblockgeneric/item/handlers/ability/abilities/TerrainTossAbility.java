package net.swofty.type.skyblockgeneric.item.handlers.ability.abilities;

import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import net.minestom.server.coordinate.Vec;
import net.minestom.server.instance.block.Block;
import net.minestom.server.item.Material;
import net.minestom.server.network.packet.server.play.ParticlePacket;
import net.minestom.server.particle.Particle;
import net.swofty.commons.StringUtility;
import net.swofty.type.skyblockgeneric.entity.AbilityProjectile;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.item.handlers.ability.AbilityDamage;
import net.swofty.type.skyblockgeneric.item.handlers.ability.RegisteredAbility;

public class TerrainTossAbility extends RegisteredAbility {
    private static final double SCALING = 0.3;
    private static final double RANGE = 32;
    private static final double EXPLOSION_RADIUS = 5;
    private static final double BLOCKS_PER_TICK = 1.2;
    private static final double GRAVITY_PER_TICK = 0.04;
    private static final double LIFT_PER_TICK = 0.35;

    public TerrainTossAbility(String id, int damage) {
        super(id, "Terrain Toss",
                (_, _) -> "<7>Throws a chunk of terrain in the direction you are facing! Deals up to <c>"
                        + StringUtility.commaify(damage) + " <7>damage.",
                AbilityActivation.RIGHT_CLICK, 20, new AbilityManaCost(250),
                (player, _, _, _) -> {
                    double initialDamage = AbilityDamage.initial(player, damage, SCALING);
                    Block ground = player.getInstance().getBlock(player.getPosition().sub(0, 1, 0));
                    Material terrain = ground.registry().material() == null ? Material.ICE : ground.registry().material();
                    AbilityProjectile.ofItem(player, terrain, BLOCKS_PER_TICK)
                            .velocityPerTick(player.getPosition().direction().mul(BLOCKS_PER_TICK).add(0, LIFT_PER_TICK, 0))
                            .gravityPerTick(GRAVITY_PER_TICK)
                            .maxDistance(RANGE)
                            .onEnd(position -> {
                                for (SkyBlockMob mob : AbilityDamage.mobsWithin(player.getInstance(), position, EXPLOSION_RADIUS)) {
                                    double falloff = 1 - mob.getPosition().distance(position) / EXPLOSION_RADIUS;
                                    AbilityDamage.hit(player, mob, initialDamage * Math.max(0.1, falloff));
                                }
                                player.getInstance().sendGroupedPacket(new ParticlePacket(Particle.EXPLOSION,
                                        position, new Vec(1.5, 0.5, 1.5), 0, 6));
                                player.getInstance().playSound(Sound.sound(Key.key("entity.generic.explode"),
                                        Sound.Source.PLAYER, 1f, 1f), position);
                            })
                            .launch();
                    return true;
                });
    }
}
