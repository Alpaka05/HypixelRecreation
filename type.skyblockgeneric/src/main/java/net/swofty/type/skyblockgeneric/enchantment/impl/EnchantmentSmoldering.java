package net.swofty.type.skyblockgeneric.enchantment.impl;

import net.swofty.type.skyblockgeneric.enchantment.EnchantmentSource;
import net.swofty.type.skyblockgeneric.enchantment.abstr.MobTypeDamageEnchantment;
import net.swofty.type.skyblockgeneric.entity.mob.MobType;
import net.swofty.type.skyblockgeneric.utility.groups.EnchantItemGroups;

import java.util.List;
import java.util.Set;

public final class EnchantmentSmoldering extends TableEnchantment implements MobTypeDamageEnchantment {
    private static final double[] BONUSES = {5, 10, 15, 20, 30, 40};

    public EnchantmentSmoldering() {
        super(5, null, new int[]{10, 15, 20, 25, 30, 100},
                List.of(EnchantItemGroups.SWORD, EnchantItemGroups.FISHING_WEAPON, EnchantItemGroups.LONG_SWORD, EnchantItemGroups.GAUNTLET, EnchantItemGroups.BOW),
                new EnchantmentSource("Inferno Demonlord", 6, 6),
                new EnchantmentSource(EnchantmentSource.SourceType.BAZAAR, 6, 6));
    }

    @Override
    public Set<MobType> affectedMobTypes() {
        return Set.of(MobType.INFERNAL);
    }

    @Override
    public double[] damageBonuses() {
        return BONUSES;
    }

    @Override
    public String getDescription(int level) {
        return "Increases damage dealt to " + MobType.INFERNAL.getFullDisplayName().serialize() + "<7> mobs by <a>" + BONUSES[level - 1] + "%<7>.";
    }
}
