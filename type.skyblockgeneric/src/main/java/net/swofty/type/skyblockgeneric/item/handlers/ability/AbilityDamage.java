package net.swofty.type.skyblockgeneric.item.handlers.ability;

import net.minestom.server.coordinate.Point;
import net.minestom.server.coordinate.Vec;
import net.minestom.server.instance.Instance;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.utility.AttackService;

import java.util.Collection;
import java.util.List;
import java.util.Locale;

/**
 * Magic damage as described on the wiki's Damage Calculation page. {@code initial} damage is rolled once
 * when the ability is cast, so swapping items while a projectile flies does not change it.
 */
public final class AbilityDamage {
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
        double damage = afterDefense(initialDamage, mob.getBaseStatistics().getOverall(ItemStatistic.DEFENSE));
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

    public static List<SkyBlockMob> mobsWithin(Instance instance, Point center, double radius) {
        return instance.getNearbyEntities(center, radius).stream()
                .filter(SkyBlockMob.class::isInstance)
                .map(SkyBlockMob.class::cast)
                .filter(mob -> !mob.isDead() && !mob.isRemoved())
                .toList();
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
