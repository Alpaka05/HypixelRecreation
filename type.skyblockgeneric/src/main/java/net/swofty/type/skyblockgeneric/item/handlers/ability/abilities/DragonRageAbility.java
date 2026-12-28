package net.swofty.type.skyblockgeneric.item.handlers.ability.abilities;

import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.coordinate.Vec;
import net.minestom.server.network.packet.server.play.ParticlePacket;
import net.minestom.server.particle.Particle;
import net.swofty.type.skyblockgeneric.entity.mob.MobType;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.slayer.SlayerBossMob;
import net.swofty.type.skyblockgeneric.item.handlers.ability.AbilityDamage;
import net.swofty.type.skyblockgeneric.item.handlers.ability.RegisteredAbility;
import net.swofty.type.skyblockgeneric.item.set.ArmorSetRegistry;

import java.util.Collections;
import java.util.Set;

public class DragonRageAbility extends RegisteredAbility {
    private static final double DAMAGE = 12_000;
    private static final double SCALING = 0.1;
    private static final double LENGTH = 7.5;
    private static final double ANGLE = 60;
    private static final Set<MobType> UNAFFECTED = Set.of(MobType.MYTHOLOGICAL, MobType.AQUATIC, MobType.MAGMATIC);

    public DragonRageAbility() {
        super("DRAGON_RAGE", "Dragon Rage",
                (_, _) -> "<7>All Monsters in front of you take <c>12,000 <7>damage. Hit monsters take large knockback.",
                AbilityActivation.RIGHT_CLICK, 0, new AbilityManaCost(100),
                (player, _, _, _) -> {
                    double damage = AbilityDamage.initial(player, DAMAGE, SCALING)
                            * (player.getArmorSet() == ArmorSetRegistry.SUPERIOR_DRAGON ? 1.5 : 1);
                    for (SkyBlockMob mob : AbilityDamage.mobsInCone(player, LENGTH, ANGLE)) {
                        if (mob instanceof SlayerBossMob || !Collections.disjoint(UNAFFECTED, mob.getMobTypes())) continue;
                        AbilityDamage.hit(player, mob, damage);
                        Vec away = mob.getPosition().sub(player.getPosition()).asVec().withY(0);
                        if (!away.isZero()) mob.setVelocity(away.normalize().mul(14).withY(7));
                    }

                    Pos eyes = player.getPosition().add(0, player.getEyeHeight() - 0.3, 0);
                    Vec direction = player.getPosition().direction();
                    for (double distance = 1; distance <= LENGTH; distance += 0.5) {
                        double spread = distance * Math.tan(Math.toRadians(ANGLE / 2)) / 2;
                        player.getInstance().sendGroupedPacket(new ParticlePacket(Particle.FLAME,
                                eyes.add(direction.mul(distance)), new Vec(spread, spread / 2, spread), 0, 6));
                    }
                    player.getInstance().playSound(Sound.sound(Key.key("entity.ender_dragon.growl"),
                            Sound.Source.PLAYER, 1f, 1f), player.getPosition());
                    return true;
                });
    }
}
