package net.swofty.type.skyblockgeneric.enchantment.impl;

import lombok.NonNull;
import net.minestom.server.entity.LivingEntity;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentSource;
import net.swofty.type.skyblockgeneric.enchantment.abstr.Ench;
import net.swofty.type.skyblockgeneric.enchantment.abstr.EventBasedEnchant;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.utility.groups.EnchantItemGroups;

import java.util.List;
import java.util.Set;

public class EnchantmentTabasco implements Ench, EventBasedEnchant {
    private static final Set<ItemType> DRAGON_PETS = Set.of(ItemType.ENDER_DRAGON_PET, ItemType.GOLDEN_DRAGON_PET,
            ItemType.JADE_DRAGON_PET, ItemType.ROSE_DRAGON_PET);

    @Override
    public String getDescription(int level) {
        return "Grants <c>+" + level + " <7>weapon damage if you don't have a <5>Dragon <7>pet equipped.";
    }

    @Override
    public ApplyLevels getLevelsToApply(@NonNull SkyBlockPlayer player) {
        return ApplyLevels.startingAt(2, 0, 0);
    }

    @Override
    public int getMaximumCombinedLevel() {
        return 3;
    }

    @Override
    public List<EnchantItemGroups> getGroups() {
        return List.of(EnchantItemGroups.FISHING_ROD, EnchantItemGroups.SWORD, EnchantItemGroups.FISHING_WEAPON,
                EnchantItemGroups.AXE, EnchantItemGroups.LONG_SWORD, EnchantItemGroups.GAUNTLET, EnchantItemGroups.BOW);
    }

    @Override
    public List<EnchantmentSource> getSourcesBesidesTable() {
        return List.of(new EnchantmentSource("Chili Pepper Collection", 2, 2),
                new EnchantmentSource("Bazaar", 2, 3));
    }

    @Override
    public ItemStatistics getStatisticsOnDamage(SkyBlockPlayer causer, LivingEntity receiver, int level) {
        SkyBlockItem pet = causer.getPetData().getEnabledPet();
        if (pet != null && DRAGON_PETS.contains(pet.getAttributeHandler().getPotentialType())) return ItemStatistics.empty();
        return ItemStatistics.builder().withBase(ItemStatistic.DAMAGE, (double) level).build();
    }
}
