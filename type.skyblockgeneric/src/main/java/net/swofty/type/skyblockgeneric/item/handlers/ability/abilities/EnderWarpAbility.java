package net.swofty.type.skyblockgeneric.item.handlers.ability.abilities;

import net.minestom.server.coordinate.BlockVec;
import net.minestom.server.entity.attribute.Attribute;
import net.minestom.server.item.Material;
import net.minestom.server.particle.Particle;
import net.swofty.type.skyblockgeneric.entity.AbilityProjectile;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.item.handlers.ability.AbilityDamage;
import net.swofty.type.skyblockgeneric.item.handlers.ability.RegisteredAbility;
import net.swofty.type.skyblockgeneric.item.handlers.ability.TeleportPath;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.function.Predicate;

public class EnderWarpAbility extends RegisteredAbility {
    private static final double RADIUS = 8;
    private static final double HEALTH_FRACTION = 0.1;
    private static final double MAX_DAMAGE = 500;
    private static final double BLOCKS_PER_TICK = 1.5;
    private static final double GRAVITY_PER_TICK = 0.03;
    private static final double MAX_DISTANCE = 100;

    public EnderWarpAbility() {
        super("ENDER_WARP", "Ender Warp",
                (_, _) -> "<7>Shoots an Ender Pearl. Upon landing you deal damage to all Monsters in a <a>8 <7>block radius for <a>10% <7>of their <c>❤ Health<7>. <8>(Max 500 damage)",
                AbilityActivation.LEFT_CLICK, 100, new AbilityMovementManaCost(50),
                (player, _, _, _) -> {
                    AbilityProjectile.ofItem(player, Material.ENDER_PEARL, BLOCKS_PER_TICK)
                            .gravityPerTick(GRAVITY_PER_TICK)
                            .maxDistance(MAX_DISTANCE)
                            .trail(Particle.PORTAL)
                            .onEnd(position -> land(player, position.asBlockVec()))
                            .launch();
                    return true;
                });
    }

    private static void land(SkyBlockPlayer player, BlockVec impact) {
        Predicate<BlockVec> passable = TeleportPath.passableIn(player.getInstance());
        BlockVec feet = passable.test(impact.add(0, 1, 0)) ? impact : impact.add(0, -1, 0);
        if (!passable.test(feet) || !passable.test(feet.add(0, 1, 0))) return;

        InstantTransmissionAbility.moveTo(player, feet);
        for (SkyBlockMob mob : AbilityDamage.mobsWithin(player.getInstance(), feet, RADIUS)) {
            AbilityDamage.hit(player, mob, Math.min(MAX_DAMAGE, mob.getAttributeValue(Attribute.MAX_HEALTH) * HEALTH_FRACTION));
        }
    }
}
