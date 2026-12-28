package net.swofty.type.skyblockgeneric.enchantment;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.minestom.server.entity.attribute.Attribute;
import net.minestom.server.entity.damage.Damage;
import net.minestom.server.entity.damage.DamageType;
import net.minestom.server.registry.RegistryKey;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.type.skyblockgeneric.enchantment.impl.EnchantmentBlastProtection;
import net.swofty.type.skyblockgeneric.enchantment.impl.EnchantmentCounterStrike;
import net.swofty.type.skyblockgeneric.enchantment.impl.EnchantmentDepthStrider;
import net.swofty.type.skyblockgeneric.enchantment.impl.EnchantmentFireProtection;
import net.swofty.type.skyblockgeneric.enchantment.impl.EnchantmentProjectileProtection;
import net.swofty.type.skyblockgeneric.enchantment.impl.EnchantmentReflection;
import net.swofty.type.skyblockgeneric.enchantment.impl.EnchantmentThorns;
import net.swofty.type.skyblockgeneric.enchantment.impl.EnchantmentTidal;
import net.swofty.type.skyblockgeneric.enchantment.impl.EnchantmentVampiricVitality;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.seacreature.SeaCreatureMob;
import net.swofty.type.skyblockgeneric.user.PlayerEnchantmentHandler;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.utility.HitType;

import java.util.List;
import java.util.Set;

/** The armor enchantments that act on something happening to their wearer. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class ArmorEnchantments {
    private static final Set<RegistryKey<DamageType>> EXPLOSIONS = Set.of(DamageType.EXPLOSION, DamageType.PLAYER_EXPLOSION);
    private static final Set<RegistryKey<DamageType>> FIRE = Set.of(DamageType.IN_FIRE, DamageType.ON_FIRE,
            DamageType.CAMPFIRE, DamageType.LAVA, DamageType.HOT_FLOOR);
    private static final double VANILLA_SUBMERGED_MINING_SPEED = 0.2;

    /** Defense that only counts against this attack, on top of the player's own. */
    public static double bonusDefense(SkyBlockPlayer player, SkyBlockMob mob, double defense, boolean projectile) {
        PlayerEnchantmentHandler enchantments = player.getEnchantmentHandler();
        double bonus = 0;
        if (projectile) {
            bonus += enchantments.getTotalArmorLevel(EnchantmentType.PROJECTILE_PROTECTION)
                    * EnchantmentProjectileProtection.DEFENSE_PER_LEVEL;
        }
        if (mob instanceof SeaCreatureMob) {
            bonus += Math.max(0, defense) * enchantments.getTotalArmorLevel(EnchantmentType.TIDAL)
                    * EnchantmentTidal.PERCENT_PER_LEVEL / 100;
        }
        return bonus;
    }

    /** Blast Protection and Fire Protection raise the defense against damage without an attacker. */
    public static float reduceEnvironmentalDamage(SkyBlockPlayer player, Damage damage) {
        if (EXPLOSIONS.contains(damage.getType())) {
            return reduce(player, damage, ItemStatistic.DEFENSE, EnchantmentType.BLAST_PROTECTION,
                    EnchantmentBlastProtection.DEFENSE_PER_LEVEL);
        }
        if (FIRE.contains(damage.getType())) {
            return reduce(player, damage, ItemStatistic.TRUE_DEFENSE, EnchantmentType.FIRE_PROTECTION,
                    EnchantmentFireProtection.TRUE_DEFENSE_PER_LEVEL);
        }
        return damage.getAmount();
    }

    private static float reduce(SkyBlockPlayer player, Damage damage, ItemStatistic statistic,
                                EnchantmentType enchantment, int perLevel) {
        int bonus = player.getEnchantmentHandler().getTotalArmorLevel(enchantment) * perLevel;
        if (bonus == 0) return damage.getAmount();
        double defense = Math.max(0, player.getStatistics().allStatistics().getOverall(statistic));
        return (float) (damage.getAmount() * (100 + defense) / (100 + defense + bonus));
    }

    public static void onDamagedByMob(SkyBlockPlayer player, SkyBlockMob mob, float damage) {
        PlayerEnchantmentHandler enchantments = player.getEnchantmentHandler();
        if (!enchantments.getArmorLevels(EnchantmentType.COUNTER_STRIKE).isEmpty()) {
            EnchantmentCounterStrike.onHit(player, mob);
        }
        strikeBack(player, mob, EnchantmentThorns.reboundDamage(enchantments.getArmorLevels(EnchantmentType.THORNS), damage));
    }

    public static void onDamagedByArrow(SkyBlockPlayer player, SkyBlockMob shooter) {
        for (int level : player.getEnchantmentHandler().getArmorLevels(EnchantmentType.REFLECTION)) {
            double intelligence = player.getStatistics().allStatistics().getOverall(ItemStatistic.INTELLIGENCE);
            strikeBack(player, shooter, EnchantmentReflection.reflectedDamage(level, intelligence));
        }
    }

    private static void strikeBack(SkyBlockPlayer player, SkyBlockMob mob, double damage) {
        if (damage <= 0 || mob.isDead() || mob.isRemoved()) return;
        mob.damage(HitType.ENCHANTMENT.mark(
                new Damage(DamageType.THORNS, null, player, player.getPosition(), (float) damage)));
    }

    public static void onVitalityUsed(SkyBlockPlayer player, float amount) {
        double healed = player.getEnchantmentHandler().getArmorLevels(EnchantmentType.VAMPIRIC_VITALITY).stream()
                .mapToDouble(level -> EnchantmentVampiricVitality.healthPerVitality(level) * amount)
                .sum();
        if (healed > 0) player.heal((float) healed);
    }

    /** Depth Strider and Aqua Affinity are vanilla attributes the client moves and mines by. */
    public static void updateWaterAttributes(SkyBlockPlayer player) {
        PlayerEnchantmentHandler enchantments = player.getEnchantmentHandler();
        List<Integer> depthStrider = enchantments.getArmorLevels(EnchantmentType.DEPTH_STRIDER);
        player.getAttribute(Attribute.WATER_MOVEMENT_EFFICIENCY).setBaseValue(
                depthStrider.isEmpty() ? 0 : EnchantmentDepthStrider.slowReduction(depthStrider.getFirst()));
        boolean aquaAffinity = !enchantments.getArmorLevels(EnchantmentType.AQUA_AFFINITY).isEmpty();
        player.getAttribute(Attribute.SUBMERGED_MINING_SPEED).setBaseValue(aquaAffinity ? 1 : VANILLA_SUBMERGED_MINING_SPEED);
    }
}
