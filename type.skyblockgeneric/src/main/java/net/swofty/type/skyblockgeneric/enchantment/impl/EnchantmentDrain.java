package net.swofty.type.skyblockgeneric.enchantment.impl;

import lombok.NonNull;
import net.minestom.server.entity.LivingEntity;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentSource;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentType;
import net.swofty.type.skyblockgeneric.enchantment.abstr.ConflictingEnch;
import net.swofty.type.skyblockgeneric.enchantment.abstr.DamageEventEnchant;
import net.swofty.type.skyblockgeneric.enchantment.abstr.Ench;
import net.swofty.type.skyblockgeneric.enchantment.abstr.EnchFromTable;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.utility.groups.EnchantItemGroups;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class EnchantmentDrain implements Ench, EnchFromTable, DamageEventEnchant, ConflictingEnch {
    private static final long COOLDOWN_MILLISECONDS = 1_000;
    private static final Map<UUID, Long> COOLDOWNS = new ConcurrentHashMap<>();

    @Override
    public String getDescription(int level) {
        return "Regen <4>+" + Ench.format(level * 0.5) + " <stat:vitality> <7>every time you hit a mob. <8>(1s Cooldown).";
    }

    @Override
    public ApplyLevels getLevelsToApply(@NonNull SkyBlockPlayer player) {
        return ApplyLevels.of(20, 25, 30, 50, 200);
    }

    @Override
    public TableLevels getLevelsFromTableToApply(@NonNull SkyBlockPlayer player) {
        return getLevelsToApply(player).upTo(3);
    }

    @Override
    public int getMaximumCombinedLevel() {
        return 3;
    }

    @Override
    public int getRequiredEnchantingLevel() {
        return 15;
    }

    @Override
    public List<EnchantItemGroups> getGroups() {
        return EnchantItemGroups.MELEE_WEAPONS;
    }

    @Override
    public List<EnchantmentSource> getSourcesBesidesTable() {
        return List.of(new EnchantmentSource("Experiments", 4, 5),
                new EnchantmentSource("Bazaar", 4, 5),
                new EnchantmentSource("Vargul", 5, 5));
    }

    @Override
    public List<EnchantmentType> getConflictingEnchantments() {
        return List.of(EnchantmentType.MANA_STEAL);
    }

    @Override
    public void onDamageDealt(SkyBlockPlayer player, LivingEntity target, double damageDealt, int level) {
        if (!(target instanceof SkyBlockMob)) return;
        long now = System.currentTimeMillis();
        if (now < COOLDOWNS.getOrDefault(player.getUuid(), 0L)) return;
        COOLDOWNS.put(player.getUuid(), now + COOLDOWN_MILLISECONDS);

        float missing = player.getMaxVitality(player.getStatistics().allStatistics()) - player.getVitality();
        if (missing > 0) player.refundVitality(Math.min(missing, level * 0.5F));
    }
}
