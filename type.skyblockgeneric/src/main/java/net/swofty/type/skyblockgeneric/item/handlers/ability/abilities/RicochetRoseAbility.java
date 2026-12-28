package net.swofty.type.skyblockgeneric.item.handlers.ability.abilities;

import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.coordinate.Vec;
import net.minestom.server.item.Material;
import net.swofty.type.skyblockgeneric.entity.AbilityProjectile;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.item.handlers.ability.AbilityDamage;
import net.swofty.type.skyblockgeneric.item.handlers.ability.RegisteredAbility;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.Comparator;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import java.util.function.IntToDoubleFunction;

/** The roses of the Flower of Truth and the Bouquet of Lies, which bounce from enemy to enemy. */
public final class RicochetRoseAbility extends RegisteredAbility {
    private static final double RANGE = 20;
    private static final double HOMING_AFTER = 5;
    private static final double HOMING_RANGE = 10;
    /* Hypixel does not publish the speed and the spread. */
    private static final double BLOCKS_PER_TICK = 0.8;
    private static final float SPREAD = 15;

    private RicochetRoseAbility(String id, String name, String description, int healthCost, int roses, int maxHits, DamagePerHit damage) {
        super(id, name, (_, _) -> description, AbilityActivation.RIGHT_CLICK, 20,
                new HealthManaCost(0, _ -> healthCost, String.valueOf(healthCost)),
                (player, _, _, _) -> {
                    for (int rose = 0; rose < roses; rose++) {
                        shoot(player, (rose - (roses - 1) / 2F) * SPREAD, maxHits, damage.of(player));
                    }
                    player.getInstance().playSound(Sound.sound(Key.key("entity.ghast.shoot"),
                            Sound.Source.PLAYER, 0.5f, 1.5f), player.getPosition());
                    return true;
                });
    }

    public static RicochetRoseAbility heatSeekingRose() {
        return new RicochetRoseAbility("HEAT_SEEKING_ROSE", "Heat-Seeking Rose",
                "<7>Shoots a rose that ricochets between enemies, damaging up to <a>3 <7>of your foes! Damage multiplies as more enemies are hit.",
                100, 1, 3, _ -> hit -> hit);
    }

    public static RicochetRoseAbility petalBarrage() {
        return new RicochetRoseAbility("PETAL_BARRAGE", "Petal Barrage",
                "<7>Fire a <c>barrage <7>of <c>3 <7>roses that ricochets between enemies, hitting up to <a>5 <7>foes. For every <c>10% <7>of your health missing, your roses deal <c>2% <7>more damage.",
                250, 3, 5, player -> {
            double multiplier = missingHealthMultiplier(player.getHealth() / player.getMaxHealth());
            return _ -> multiplier;
        });
    }

    static double missingHealthMultiplier(double healthShare) {
        return 1 + 0.02 * Math.floor((1 - healthShare) * 10 + 1e-6);
    }

    private static void shoot(SkyBlockPlayer player, float yaw, int maxHits, IntToDoubleFunction multiplierOfHit) {
        Set<SkyBlockMob> alreadyHit = new HashSet<>();
        AbilityProjectile rose = AbilityProjectile.ofItem(player, Material.POPPY, BLOCKS_PER_TICK);
        Pos aim = player.getPosition();
        rose.velocityPerTick(aim.withYaw(aim.yaw() + yaw).direction().mul(BLOCKS_PER_TICK))
                .maxDistance(RANGE)
                .steering(velocity -> rose.travelled() < HOMING_AFTER ? velocity
                        : nextTarget(rose, alreadyHit).map(mob -> towards(rose, mob)).orElse(velocity))
                .onMobHit(mob -> {
                    alreadyHit.add(mob);
                    AbilityDamage.weaponHit(player, mob, multiplierOfHit.applyAsDouble(alreadyHit.size()));
                    return alreadyHit.size() < maxHits;
                })
                .launch();
    }

    private static Optional<SkyBlockMob> nextTarget(AbilityProjectile rose, Set<SkyBlockMob> alreadyHit) {
        return AbilityDamage.mobsWithin(rose.getInstance(), rose.getPosition(), HOMING_RANGE).stream()
                .filter(mob -> !alreadyHit.contains(mob))
                .min(Comparator.comparingDouble(mob -> mob.getPosition().distanceSquared(rose.getPosition())));
    }

    private static Vec towards(AbilityProjectile rose, SkyBlockMob mob) {
        Vec path = mob.getPosition().add(0, mob.getBoundingBox().height() / 2, 0).sub(rose.getPosition()).asVec();
        return path.isZero() ? path : path.normalize().mul(BLOCKS_PER_TICK);
    }

    @FunctionalInterface
    private interface DamagePerHit {
        IntToDoubleFunction of(SkyBlockPlayer player);
    }
}
