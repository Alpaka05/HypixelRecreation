package net.swofty.type.skyblockgeneric.enchantment.impl;

import lombok.NonNull;
import net.swofty.type.skyblockgeneric.enchantment.abstr.Ench;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.utility.groups.EnchantItemGroups;

import java.util.List;

/** Part of Looting since 0.27.3, kept for the items that still carry it. */
public final class EnchantmentChance implements Ench {
    @Override
    public String getDescription(int level) {
        return "<7>Merged into <9>Looting<7>. No longer has an effect.";
    }

    @Override
    public ApplyLevels getLevelsToApply(@NonNull SkyBlockPlayer player) {
        return ApplyLevels.of(15, 30, 45, 100, 200);
    }

    @Override
    public int getRequiredEnchantingLevel() {
        return 11;
    }

    @Override
    public List<EnchantItemGroups> getGroups() {
        return List.of();
    }
}
