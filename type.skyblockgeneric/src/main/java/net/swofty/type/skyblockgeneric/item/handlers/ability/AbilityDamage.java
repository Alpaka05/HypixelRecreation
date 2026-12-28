package net.swofty.type.skyblockgeneric.item.handlers.ability;

import net.minestom.server.coordinate.Point;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.coordinate.Vec;
import net.minestom.server.instance.Instance;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.enchantment.SkyBlockEnchantment;
import net.swofty.type.skyblockgeneric.enchantment.abstr.DamageEventEnchant;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.event.value.SkyBlockValueEvent;
import net.swofty.type.skyblockgeneric.event.value.events.PlayerDamageMobValueUpdateEvent;
import net.swofty.type.skyblockgeneric.hunting.AttributeEffectService;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetEvent;
import net.swofty.type.skyblockgeneric.slayer.zombie.ZombieSlayerWeapon;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.user.statistics.PlayerStatistics;
import net.swofty.type.skyblockgeneric.utility.AttackService;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Magic damage as described on the wiki's Damage Calculation page. {@code initial} damage is rolled once
 * when the ability is cast, so swapping items while a projectile flies does not change it.
 */
public final class AbilityDamage {
    private static final double TOUCH_SEARCH_RADIUS = 6;
    private static final double SIGHT_STEP = 0.5;

    private AbilityDamage() {
    }

    public static double initial(SkyBlockPlayer player, double baseDamage, double intelligenceScaling) {
        ItemStatistics statistics = player.getStatistics().allStatistics();
        return initial(baseDamage, intelligenceScaling, statistics.getOverall(ItemStatistic.INTELLIGENCE),
                statistics.getOverall(ItemStatistic.ABILITY_DAMAGE));
    }

    static double initial(double baseDamage, double intelligenceScaling, double intelligence, double abilityDamage) {
        return baseDamage * (1 + intelligence / 100 * intelligenceScaling) * (1 + abilityDamage / 100);
    }

    static double afterDefense(double damage, double defense) {
        return damage * 100 / (100 + Math.max(0, defense));
    }

    /** @return the damage dealt, or 0 if the mob could not be hit */
    public static double hit(SkyBlockPlayer player, SkyBlockMob mob, double initialDamage) {
        double damage = afterDefense(initialDamage, mob.getBaseStatistics().getOverall(ItemStatistic.DEFENSE) * (1 - mob.getBrokenDefense()));
        return AttackService.applyMagicHit(player, mob, (float) damage) ? damage : 0;
    }

    /** Hits every mob and sends Hypixel's {@code Your Implosion hit 3 enemies for 1,234.5 damage.} line. */
    public static void hitAll(SkyBlockPlayer player, Collection<SkyBlockMob> mobs, double initialDamage, String source) {
        int hits = 0;
        double total = 0;
        for (SkyBlockMob mob : mobs) {
            double dealt = hit(player, mob, initialDamage);
            if (dealt <= 0) continue;
            hits++;
            total += dealt;
        }
        if (hits == 0) return;
        player.sendMessage("<7>Your {} hit <c>{} <7>{} for <c>{} <7>damage.", source, hits,
                hits == 1 ? "enemy" : "enemies", String.format(Locale.US, "%,.1f", total));
    }

    /**
     * A hit with the damage of the held weapon but nothing that needs a real swing: no Ferocity and no
     * enchantments that work on the target.
     */
    public static void weaponHit(SkyBlockPlayer player, SkyBlockMob mob, double multiplier) {
        Map.Entry<Double, Boolean> hit = PlayerStatistics.runPrimaryDamageFormula(
                player.getStatistics().allStatistics(), mob.getStatistics(), mob);
        AttackService.applyHit(player, mob, weaponDamage(player, mob, hit.getKey() * multiplier), hit.getValue());
    }

    /** A full melee hit dealt by an ability, for example with a thrown weapon. */
    public static void meleeHit(SkyBlockPlayer player, SkyBlockMob mob, SkyBlockItem weapon, double multiplier) {
        Map.Entry<Double, Boolean> melee = player.getStatistics().runPrimaryDamageFormula(mob.getStatistics(), player, mob);
        boolean critical = melee.getValue();
        float dealt = weaponDamage(player, mob, melee.getKey() * multiplier
                * WeaponPassives.criticalMultiplier(weapon, player, mob, critical));
        if (!AttackService.applyHit(player, mob, dealt, critical)) return;

        AttackService.scheduleExtraHits(player, mob, dealt, critical,
                player.getStatistics().allStatistics().getOverall(ItemStatistic.FEROCITY));
        for (SkyBlockEnchantment enchantment : weapon.getAttributeHandler().getEnchantments().toList()) {
            if (enchantment.type().getEnch() instanceof DamageEventEnchant enchant) {
                enchant.onDamageDealt(player, mob, dealt, enchantment.level());
            }
        }
        ZombieSlayerWeapon.onHit(player, weapon);
        player.getPetData().dispatch(new PetEvent.MeleeDamageDealt(
                player, player.getPetData().getEnabledPet(), mob, weapon, dealt));
    }

    private static float weaponDamage(SkyBlockPlayer player, SkyBlockMob mob, double damage) {
        PlayerDamageMobValueUpdateEvent event = new PlayerDamageMobValueUpdateEvent(player, (float) (damage
                * AttributeEffectService.outgoingDamageMultiplier(player.getHuntingData(), mob, false)), mob);
        SkyBlockValueEvent.callValueUpdateEvent(event);
        return ((Number) event.getValue()).floatValue();
    }

    public static List<SkyBlockMob> mobsWithin(Instance instance, Point center, double radius) {
        return instance.getNearbyEntities(center, radius).stream()
                .filter(SkyBlockMob.class::isInstance)
                .map(SkyBlockMob.class::cast)
                .filter(mob -> !mob.isDead() && !mob.isRemoved())
                .toList();
    }

    /** Mobs whose hitbox is at most {@code margin} away from the point. */
    public static List<SkyBlockMob> mobsTouching(Instance instance, Point point, double margin) {
        return mobsWithin(instance, point, TOUCH_SEARCH_RADIUS).stream()
                .filter(mob -> {
                    Point feet = mob.getPosition();
                    double halfWidth = mob.getBoundingBox().width() / 2 + margin;
                    return Math.abs(point.x() - feet.x()) <= halfWidth && Math.abs(point.z() - feet.z()) <= halfWidth
                            && point.y() >= feet.y() - margin
                            && point.y() <= feet.y() + mob.getBoundingBox().height() + margin;
                })
                .toList();
    }

    /** Mobs along the player's line of sight up to the first solid block, nearest first. */
    public static List<SkyBlockMob> mobsInSight(SkyBlockPlayer player, double range, double margin) {
        Instance instance = player.getInstance();
        Pos eyes = player.getPosition().add(0, player.getEyeHeight(), 0);
        Vec direction = eyes.direction();
        Set<SkyBlockMob> mobs = new LinkedHashSet<>();
        for (double distance = SIGHT_STEP; distance <= range; distance += SIGHT_STEP) {
            Pos point = eyes.add(direction.mul(distance));
            if (!instance.isChunkLoaded(point) || instance.getBlock(point).solid()) break;
            mobs.addAll(mobsTouching(instance, point, margin));
        }
        return List.copyOf(mobs);
    }

    public static List<SkyBlockMob> mobsInCone(SkyBlockPlayer player, double length, double angleDegrees) {
        Vec direction = player.getPosition().direction();
        return mobsWithin(player.getInstance(), player.getPosition(), length).stream()
                .filter(mob -> isInCone(direction, mob.getPosition().sub(player.getPosition()).asVec(), length, angleDegrees))
                .toList();
    }

    static boolean isInCone(Vec direction, Vec toTarget, double length, double angleDegrees) {
        double distance = toTarget.length();
        if (distance > length) return false;
        if (distance < 1) return true;
        return Math.toDegrees(direction.angle(toTarget)) <= angleDegrees / 2;
    }
}
