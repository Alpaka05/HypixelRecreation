package net.swofty.type.skyblockgeneric.item.handlers.ability.abilities;

import net.minestom.server.item.Material;
import net.minestom.server.particle.Particle;
import net.minestom.server.potion.Potion;
import net.minestom.server.potion.PotionEffect;
import net.swofty.type.skyblockgeneric.entity.AbilityProjectile;
import net.swofty.type.skyblockgeneric.item.handlers.ability.AbilityDamage;
import net.swofty.type.skyblockgeneric.item.handlers.ability.RegisteredAbility;

public class InkBombAbility extends RegisteredAbility {
    private static final double DAMAGE = 10_000;
    private static final double SCALING = 1;
    private static final double RADIUS = 0.5;
    private static final double BLOCKS_PER_TICK = 1;
    private static final double GRAVITY_PER_TICK = 0.03;
    private static final int BLINDNESS_TICKS = 100;

    public InkBombAbility() {
        super("INK_BOMB", "Ink Bomb",
                (_, _) -> "<7>Shoot an ink bomb in front of you dealing <a>10,000 <7>damage and giving blindness!",
                AbilityActivation.RIGHT_CLICK, 20 * 30, new AbilityManaCost(60),
                (player, _, _, _) -> {
                    double damage = AbilityDamage.initial(player, DAMAGE, SCALING);
                    AbilityProjectile.ofItem(player, Material.INK_SAC, BLOCKS_PER_TICK)
                            .gravityPerTick(GRAVITY_PER_TICK)
                            .hitRadius(RADIUS)
                            .trail(Particle.SQUID_INK)
                            .onMobHit(mob -> {
                                AbilityDamage.hit(player, mob, damage);
                                mob.addEffect(new Potion(PotionEffect.BLINDNESS, (byte) 0, BLINDNESS_TICKS));
                                return true;
                            })
                            .launch();
                    return true;
                });
    }
}
