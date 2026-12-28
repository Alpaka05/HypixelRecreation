package net.swofty.type.skyblockgeneric.enchantment.impl;

import lombok.NonNull;
import net.swofty.type.skyblockgeneric.collection.CustomCollectionAward;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentSource;
import net.swofty.type.skyblockgeneric.enchantment.abstr.Ench;
import net.swofty.type.skyblockgeneric.enchantment.abstr.EnchFromTable;
import net.swofty.type.skyblockgeneric.enchantment.abstr.MobTypeDamageEnchantment;
import net.swofty.type.skyblockgeneric.entity.mob.MobType;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.utility.groups.EnchantItemGroups;

import java.util.List;
import java.util.Set;

public class EnchantmentCubism implements Ench, EnchFromTable, MobTypeDamageEnchantment {
    private static final double[] BONUSES = {5, 10, 15, 20, 30, 40};

    @Override
    public String getDescription(int level) {
        return "Increases damage dealt to " + MobType.CUBIC.getFullDisplayName().serialize() + " <7>mobs by <a>" + Ench.format(BONUSES[level - 1]) + "%<7>.";
    }

    @Override
    public ApplyLevels getLevelsToApply(@NonNull SkyBlockPlayer player) {
        return ApplyLevels.of(10, 20, 30, 40, 50, 200)
                .discounted(player, CustomCollectionAward.CUBISM_DISCOUNT);
    }

    @Override
    public TableLevels getLevelsFromTableToApply(@NonNull SkyBlockPlayer player) {
        return getLevelsToApply(player).upTo(5);
    }

    @Override
    public int getRequiredEnchantingLevel() {
        return 3;
    }

    @Override
    public List<EnchantItemGroups> getGroups() {
        return List.of(EnchantItemGroups.SWORD, EnchantItemGroups.FISHING_WEAPON, EnchantItemGroups.LONG_SWORD,
                EnchantItemGroups.GAUNTLET, EnchantItemGroups.BOW);
    }

    @Override
    public List<EnchantmentSource> getSourcesBesidesTable() {
        return List.of(new EnchantmentSource("Experiments", 6, 6),
                new EnchantmentSource("Bazaar", 6, 6));
    }

    @Override
    public Set<MobType> affectedMobTypes() {
        return Set.of(MobType.CUBIC);
    }

    @Override
    public double[] damageBonuses() {
        return BONUSES;
    }
}
