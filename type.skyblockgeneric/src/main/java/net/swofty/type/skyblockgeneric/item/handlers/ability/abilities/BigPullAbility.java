package net.swofty.type.skyblockgeneric.item.handlers.ability.abilities;

import net.minestom.server.item.Material;
import net.swofty.type.skyblockgeneric.entity.AbilityProjectile;
import net.swofty.type.skyblockgeneric.entity.GrapplingHook;
import net.swofty.type.skyblockgeneric.entity.mob.MobType;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.item.handlers.ability.RegisteredAbility;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

public class BigPullAbility extends RegisteredAbility {
    private static final double RANGE = 15;
    private static final double BLOCKS_PER_TICK = 1.5;

    public BigPullAbility() {
        super("BIG_PULL", "Big Pull",
                (_, _) -> "<7>Throw a hook to grab and pull blazes and certain other "
                        + MobType.AIRBORNE.getFullDisplayName().serialize() + " <7>mobs.\n\n"
                        + "<7>Pulling a mob multiplies its damage taken by <c>2x <7>and stops it from flying.",
                AbilityActivation.RIGHT_CLICK, 20, new AbilityManaCost(30),
                (player, _, _, _) -> {
                    AbilityProjectile.ofItem(player, Material.TRIPWIRE_HOOK, BLOCKS_PER_TICK)
                            .maxDistance(RANGE)
                            .onMobHit(mob -> !pull(player, mob))
                            .launch();
                    return true;
                });
    }

    static boolean pull(SkyBlockPlayer player, SkyBlockMob mob) {
        if (!mob.isGrappleable()) return false;
        mob.grapple();
        mob.setVelocity(GrapplingHook.pull(mob.getPosition(), player.getPosition(), 1));
        return true;
    }
}
