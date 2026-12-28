package net.swofty.type.skyblockgeneric.enchantment.impl;

import lombok.NonNull;
import net.swofty.type.skyblockgeneric.collection.CustomCollectionAward;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentSource;
import net.swofty.type.skyblockgeneric.enchantment.abstr.Ench;
import net.swofty.type.skyblockgeneric.enchantment.abstr.EnchFromTable;
import net.swofty.type.skyblockgeneric.enchantment.abstr.KillEventEnchant;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.utility.groups.EnchantItemGroups;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class EnchantmentVampirism implements Ench, EnchFromTable, KillEventEnchant {
    private static final long COOLDOWN_MILLISECONDS = 500;
    private static final Map<UUID, Long> COOLDOWNS = new ConcurrentHashMap<>();

    @Override
    public String getDescription(int level) {
        return "Heal <c>" + level * 5 + "❤ <7>every time you kill a mob. <8>(0.5s Cooldown).";
    }

    @Override
    public ApplyLevels getLevelsToApply(@NonNull SkyBlockPlayer player) {
        return ApplyLevels.of(20, 25, 30, 40, 50, 200)
                .discounted(player, CustomCollectionAward.VAMPIRISM_DISCOUNT);
    }

    @Override
    public TableLevels getLevelsFromTableToApply(@NonNull SkyBlockPlayer player) {
        return getLevelsToApply(player).upTo(5);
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
        return List.of(new EnchantmentSource("Spooky Festival", 6, 6),
                new EnchantmentSource("Bazaar", 6, 6));
    }

    @Override
    public void onMobKilled(SkyBlockPlayer player, SkyBlockMob killedMob, int level) {
        long now = System.currentTimeMillis();
        if (now < COOLDOWNS.getOrDefault(player.getUuid(), 0L)) return;
        COOLDOWNS.put(player.getUuid(), now + COOLDOWN_MILLISECONDS);
        player.heal(level * 5F);
    }
}
