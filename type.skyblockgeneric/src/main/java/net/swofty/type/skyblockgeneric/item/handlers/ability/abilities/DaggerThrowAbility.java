package net.swofty.type.skyblockgeneric.item.handlers.ability.abilities;

import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import net.minestom.server.item.Material;
import net.swofty.type.skyblockgeneric.entity.AbilityProjectile;
import net.swofty.type.skyblockgeneric.item.handlers.ability.AbilityDamage;
import net.swofty.type.skyblockgeneric.item.handlers.ability.RegisteredAbility;

public final class DaggerThrowAbility extends RegisteredAbility {
    /* Hypixel does not publish the speed. */
    private static final double BLOCKS_PER_TICK = 1;

    public DaggerThrowAbility() {
        super("LIVID_DAGGER_THROW", "Throw", (_, _) -> "<7>Throw your dagger at your enemies!",
                AbilityActivation.RIGHT_CLICK, 100, new AbilityManaCost(150),
                (player, item, _, _) -> {
                    AbilityProjectile.ofItem(player, Material.IRON_SWORD, BLOCKS_PER_TICK)
                            .onMobHit(mob -> {
                                AbilityDamage.meleeHit(player, mob, item, 1);
                                return true;
                            })
                            .launch();
                    player.getInstance().playSound(Sound.sound(Key.key("entity.snowball.throw"),
                            Sound.Source.PLAYER, 1f, 0.6f), player.getPosition());
                    return true;
                });
    }
}
