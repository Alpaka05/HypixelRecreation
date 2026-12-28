package net.swofty.type.skyblockgeneric.enchantment.impl;

import net.minestom.server.entity.LivingEntity;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentType;
import net.swofty.type.skyblockgeneric.enchantment.UltimateEnchantments;
import net.swofty.type.skyblockgeneric.enchantment.abstr.EventBasedEnchant;
import net.swofty.type.skyblockgeneric.enchantment.abstr.PlayerStatisticEnchant;
import net.swofty.type.skyblockgeneric.enchantment.abstr.UltimateEnchantment;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.slayer.SlayerBossMob;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.slayer.blaze.BlazeDaggers;
import net.swofty.type.skyblockgeneric.slayer.enderman.EndermanKatana;
import net.swofty.type.skyblockgeneric.slayer.gear.SlayerSword;
import net.swofty.type.skyblockgeneric.slayer.zombie.ZombieSlayerWeapon;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.utility.groups.EnchantItemGroups;

public final class EnchantmentHabaneroTactics extends UltimateEnchantment implements PlayerStatisticEnchant, EventBasedEnchant {
    private static final String SMOLDERING_POLARIZATION = "Smoldering Polarization";

    public EnchantmentHabaneroTactics() {
        super(28, 4, new int[]{223, 266}, EnchantItemGroups.ARMOR);
    }

    @Override
    public String getDescription(int level) {
        return "Heal <a>+" + format(wandPercent(level)) + "% <7>more from wands. Deal <c>+" + 5 * level
                + "% damage <7>against <4>Slayer Bosses <7>with <4>Slayer Weapons<7>. Gain <3>+" + format(combatWisdom(level))
                + " <stat:combat_wisdom> <7>with <4>Slayer Weapons<7>. Gain <b>+" + level
                + " <stat:magic_find> <7>while killing <4>Slayer Bosses <7>with <4>Slayer Weapons <7>if <a>"
                + SMOLDERING_POLARIZATION + " <7>is active.";
    }

    public static double wandMultiplier(SkyBlockPlayer player) {
        return 1 + UltimateEnchantments.wornLevels(player, EnchantmentType.HABANERO_TACTICS)
                .mapToDouble(EnchantmentHabaneroTactics::wandPercent).sum() / 100;
    }

    @Override
    public ItemStatistics getStatistics(SkyBlockPlayer player, int level) {
        return holdsSlayerWeapon(player) ? base(ItemStatistic.COMBAT_WISDOM, combatWisdom(level)) : ItemStatistics.empty();
    }

    @Override
    public ItemStatistics getStatisticsOnDamage(SkyBlockPlayer causer, LivingEntity receiver, int level) {
        if (!(receiver instanceof SlayerBossMob) || !holdsSlayerWeapon(causer)) return ItemStatistics.empty();
        ItemStatistics statistics = percent(ItemStatistic.DAMAGE, 5 * level);
        return causer.getStatistics().hasActiveStatistic(SMOLDERING_POLARIZATION)
                ? statistics.addBase(ItemStatistic.MAGIC_FIND, (double) level) : statistics;
    }

    private static double wandPercent(int level) {
        return 1.5 * level;
    }

    private static double combatWisdom(int level) {
        return 2.5 * (level - 3);
    }

    private static boolean holdsSlayerWeapon(SkyBlockPlayer player) {
        SkyBlockItem held = new SkyBlockItem(player.getItemInMainHand());
        ItemType type = held.getAttributeHandler().getPotentialType();
        ZombieSlayerWeapon zombieWeapon = ZombieSlayerWeapon.of(type);
        return zombieWeapon != null && zombieWeapon != ZombieSlayerWeapon.UNDEAD_SWORD
                || SlayerSword.of(type) != null || EndermanKatana.of(type) != null || BlazeDaggers.isDagger(held);
    }
}
