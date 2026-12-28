package net.swofty.type.skyblockgeneric.enchantment.impl;

import net.minestom.server.tag.Tag;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.type.skyblockgeneric.enchantment.abstr.KillEventEnchant;
import net.swofty.type.skyblockgeneric.enchantment.abstr.UltimateEnchantment;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.user.statistics.PlayerStatistics;
import net.swofty.type.skyblockgeneric.utility.groups.EnchantItemGroups;
import org.jetbrains.annotations.Nullable;

public final class EnchantmentSoulEater extends UltimateEnchantment implements KillEventEnchant {
    private static final Tag<Soul> SOUL = Tag.Transient("soul_eater");
    private static final int MULTIPLIER_PER_LEVEL = 2;

    private record Soul(@Nullable ItemType weapon, double damage) {
    }

    public EnchantmentSoulEater() {
        super(36, LOWER_COSTS, EnchantItemGroups.SWORD, EnchantItemGroups.FISHING_WEAPON,
                EnchantItemGroups.LONG_SWORD, EnchantItemGroups.BOW);
    }

    @Override
    public String getDescription(int level) {
        return "Your weapon gains <c>" + MULTIPLIER_PER_LEVEL * level
                + "x <7>the Damage of the latest monster killed and adds it to your next critical hit.";
    }

    @Override
    public void onMobKilled(SkyBlockPlayer player, SkyBlockMob killedMob, int level) {
        double damage = killedMob.getStatistics().getOverall(ItemStatistic.DAMAGE) * MULTIPLIER_PER_LEVEL * level;
        player.setTag(SOUL, new Soul(heldType(player), damage));
    }

    /** The damage the soul in the held weapon adds to this hit. A critical hit uses the soul up. */
    public static double consume(SkyBlockPlayer player, SkyBlockMob target, boolean critical) {
        Soul soul = player.getTag(SOUL);
        if (soul == null || !critical || soul.weapon() != heldType(player)) return 0;
        player.removeTag(SOUL);
        double criticalDamage = player.getStatistics().allStatistics(player, target).getOverall(ItemStatistic.CRITICAL_DAMAGE);
        return soul.damage() * (1 + criticalDamage / 100) * PlayerStatistics.defenseMultiplier(target.getStatistics(), target);
    }

    private static @Nullable ItemType heldType(SkyBlockPlayer player) {
        return new SkyBlockItem(player.getItemInMainHand()).getAttributeHandler().getPotentialType();
    }
}
