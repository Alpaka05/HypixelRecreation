package net.swofty.type.skyblockgeneric.enchantment.impl;

import lombok.NonNull;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentSource;
import net.swofty.type.skyblockgeneric.enchantment.abstr.Ench;
import net.swofty.type.skyblockgeneric.enchantment.abstr.EnchFromTable;
import net.swofty.type.skyblockgeneric.enchantment.abstr.MobTypeDamageEnchantment;
import net.swofty.type.skyblockgeneric.entity.mob.MobType;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.utility.groups.EnchantItemGroups;

import java.util.List;
import java.util.Set;

public class EnchantmentPyroclasm implements Ench, EnchFromTable, MobTypeDamageEnchantment {
    private static final double[] BONUSES = {10, 20, 30, 40, 60, 80};

    @Override
    public String getDescription(int level) {
        return "Increases damage dealt to " + MobType.MAGMATIC.getFullDisplayName().serialize() + " <7>mobs by <a>" + Ench.format(BONUSES[level - 1]) + "%<7>.";
    }

    @Override
    public ApplyLevels getLevelsToApply(@NonNull SkyBlockPlayer player) {
        return ApplyLevels.of(10, 15, 20, 25, 30, 100);
    }

    @Override
    public TableLevels getLevelsFromTableToApply(@NonNull SkyBlockPlayer player) {
        return getLevelsToApply(player).upTo(5);
    }

    @Override
    public int getRequiredEnchantingLevel() {
        return 9;
    }

    @Override
    public List<EnchantItemGroups> getGroups() {
        return List.of(EnchantItemGroups.SWORD, EnchantItemGroups.FISHING_WEAPON, EnchantItemGroups.LONG_SWORD,
                EnchantItemGroups.GAUNTLET, EnchantItemGroups.FISHING_ROD);
    }

    @Override
    public List<EnchantmentSource> getSourcesBesidesTable() {
        return List.of(new EnchantmentSource("Fishing", 6, 6),
                new EnchantmentSource("Bazaar", 6, 6));
    }

    @Override
    public Set<MobType> affectedMobTypes() {
        return Set.of(MobType.MAGMATIC);
    }

    @Override
    public double[] damageBonuses() {
        return BONUSES;
    }
}
