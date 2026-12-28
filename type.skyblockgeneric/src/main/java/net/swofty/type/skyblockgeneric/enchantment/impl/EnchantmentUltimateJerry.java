package net.swofty.type.skyblockgeneric.enchantment.impl;

import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.enchantment.abstr.PlayerStatisticEnchant;
import net.swofty.type.skyblockgeneric.enchantment.abstr.UltimateEnchantment;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.utility.groups.EnchantItemGroups;

public final class EnchantmentUltimateJerry extends UltimateEnchantment implements PlayerStatisticEnchant {
    private static final int MULTIPLIER_PER_LEVEL = 10;

    public EnchantmentUltimateJerry() {
        super(18, LOWER_COSTS, EnchantItemGroups.SWORD);
    }

    @Override
    public String getDescription(int level) {
        return "Increases the base damage of <f>Aspect of the Jerry <7>by <a>" + MULTIPLIER_PER_LEVEL * level * 100 + "%<7>.";
    }

    @Override
    public boolean canApplyTo(SkyBlockItem item) {
        ItemType type = item.getAttributeHandler().getPotentialType();
        return type == ItemType.ASPECT_OF_THE_JERRY || type == ItemType.ASPECT_OF_THE_JERRY_SIGNATURE;
    }

    @Override
    public ItemStatistics getStatistics(SkyBlockPlayer player, int level) {
        double baseDamage = new SkyBlockItem(player.getItemInMainHand()).getAttributeHandler()
                .getBaseStatistics().getBase(ItemStatistic.DAMAGE);
        return base(ItemStatistic.DAMAGE, baseDamage * MULTIPLIER_PER_LEVEL * level);
    }
}
