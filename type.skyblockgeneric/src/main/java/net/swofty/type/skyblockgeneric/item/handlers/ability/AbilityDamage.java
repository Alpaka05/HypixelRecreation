package net.swofty.type.skyblockgeneric.item.handlers.ability;

import net.minestom.server.coordinate.Point;
import net.minestom.server.coordinate.Vec;
import net.minestom.server.instance.Instance;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentType;
import net.swofty.type.skyblockgeneric.enchantment.abstr.EventBasedEnchant;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.hunting.AttributeEffectService;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.utility.AttackService;

import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Magic damage as described on the wiki's Damage Calculation page. {@code initial} damage is rolled once
 * when the ability is cast, so swapping items while a projectile flies does not change it.
 */
public final class AbilityDamage {
    private static final Set<EnchantmentType> WEAPON_ONLY = Set.of(EnchantmentType.SHARPNESS, EnchantmentType.FIRST_STRIKE,
            EnchantmentType.TRIPLE_STRIKE, EnchantmentType.POWER, EnchantmentType.SNIPE);

    private AbilityDamage() {
    }

    public static double initial(SkyBlockPlayer player, double baseDamage, double intelligenceScaling) {
        ItemStatistics statistics = player.getStatistics().allStatistics();
        return initial(baseDamage, intelligenceScaling, statistics.getOverall(ItemStatistic.INTELLIGENCE),
                statistics.getOverall(ItemStatistic.ABILITY_DAMAGE)) * additive(player, statistics);
    }

    static double initial(double baseDamage, double intelligenceScaling, double intelligence, double abilityDamage) {
        return baseDamage * (1 + intelligence / 100 * intelligenceScaling) * (1 + abilityDamage / 100);
    }

    /** The additive damage multiplier without the enchantments that only count for swings and shots. */
    private static double additive(SkyBlockPlayer player, ItemStatistics statistics) {
        double weaponOnly = new SkyBlockItem(player.getItemInMainHand()).getAttributeHandler().getEnchantments()
                .filter(enchantment -> WEAPON_ONLY.contains(enchantment.type()))
                .mapToDouble(enchantment -> enchantment.type().getEnch().getStatistics(enchantment.level())
                        .getAdditive(ItemStatistic.DAMAGE) - 1)
                .sum();
        return statistics.getAdditive(ItemStatistic.DAMAGE) - weaponOnly;
    }

    /** What the bonuses against this mob in particular, like Giant Killer and Smite, add to a cast. */
    public static double againstMob(SkyBlockPlayer player, SkyBlockMob mob) {
        double general = additive(player, player.getStatistics().allStatistics());
        double weaponOnly = new SkyBlockItem(player.getItemInMainHand()).getAttributeHandler().getEnchantments()
                .filter(enchantment -> WEAPON_ONLY.contains(enchantment.type()))
                .filter(enchantment -> enchantment.type().getEnch() instanceof EventBasedEnchant)
                .mapToDouble(enchantment -> ((EventBasedEnchant) enchantment.type().getEnch())
                        .getStatisticsOnDamage(player, mob, enchantment.level()).getAdditive(ItemStatistic.DAMAGE) - 1)
                .sum();
        double against = additive(player, player.getStatistics().allStatistics(player, mob)) - weaponOnly
                + AttributeEffectService.rulerDamage(player.getHuntingData(), mob) / 100;
        return against / general;
    }

    static double afterDefense(double damage, double defense) {
        return damage * 100 / (100 + Math.max(0, defense));
    }

    /** @return the damage dealt, or 0 if the mob could not be hit */
    public static double hit(SkyBlockPlayer player, SkyBlockMob mob, double initialDamage) {
        double damage = afterDefense(initialDamage * againstMob(player, mob), mob.getBaseStatistics().getOverall(ItemStatistic.DEFENSE));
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
