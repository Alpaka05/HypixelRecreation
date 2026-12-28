package net.swofty.type.skyblockgeneric.hunting;

import net.swofty.commons.ServerType;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.generic.HypixelConst;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.crimsonisle.miniboss.CrimsonMinibossMob;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.slayer.SlayerBossMob;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.slayer.SlayerMiniBossMob;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abilities.grandma_wolf.KillComboAbility;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

/** Attributes whose effect depends on the state of the fight, not only on the mob. */
public final class AttributeCombat {
    private static final double LIFELINE_HEALTH = 0.2;
    private static final int MAXIMUM_COMBO = 50;
    private static final long BREEZE_DELAY_MS = 5_000;
    private static final long MANA_STEAL_COOLDOWN_MS = 500;
    private static final long PAYBACK_MEMORY_MS = 60_000;
    private static final String PAYBACK = "attribute_payback";
    private static final String RECENTLY_DAMAGED = "attribute_recently_damaged";
    private static final String MANA_STEAL_COOLDOWN = "attribute_mana_steal_cooldown";

    private AttributeCombat() {
    }

    /** Percent added to the additive damage bonus of the hit that is about to land. */
    public static double additiveDamage(SkyBlockPlayer player, SkyBlockMob mob) {
        double percentage = 0;
        double dominance = AttributeEffectService.value(player, "E57");
        double lifeline = AttributeEffectService.value(player, "R36");
        if (dominance > 0 || lifeline > 0) {
            double healthRatio = player.getHealth() / player.getMaxHealth();
            if (healthRatio >= 1) percentage += dominance;
            if (healthRatio < LIFELINE_HEALTH) percentage += lifeline;
        }
        if (isBoss(mob)) percentage += AttributeEffectService.value(player, "L30");
        percentage += AttributeEffectService.value(player, "U30") * Math.min(MAXIMUM_COMBO, KillComboAbility.combo(player));
        if (new SkyBlockItem(player.getItemInMainHand()).getAttributeHandler().getPotentialType() == ItemType.DRAGON_SHORTBOW
                && HypixelConst.getTypeLoader().getType() == ServerType.SKYBLOCK_THE_END) {
            percentage += AttributeEffectService.value(player, "U15");
        }
        percentage += player.getAbilityHandler().getBuff(PAYBACK);
        return percentage;
    }

    private static boolean isBoss(SkyBlockMob mob) {
        return mob instanceof SlayerBossMob || mob instanceof SlayerMiniBossMob || mob instanceof CrimsonMinibossMob;
    }

    /** The Defense Lifeline adds while the player is below 20% health. */
    public static double lifelineDefense(SkyBlockPlayer player, ItemStatistics statistics) {
        double lifeline = AttributeEffectService.value(player, "R36");
        if (lifeline == 0 || player.getHealth() >= player.getMaxHealth(statistics) * LIFELINE_HEALTH) return 0;
        return Math.max(0, statistics.getOverall(ItemStatistic.DEFENSE)) * lifeline / 100;
    }

    public static void onDamaged(SkyBlockPlayer player) {
        player.getAbilityHandler().setBuff(RECENTLY_DAMAGED, 1, BREEZE_DELAY_MS);
        player.getAbilityHandler().setBuff(PAYBACK, AttributeEffectService.value(player, "L14"), PAYBACK_MEMORY_MS);
    }

    public static void onHit(SkyBlockPlayer player) {
        player.getAbilityHandler().setBuff(PAYBACK, 0, 0);
        double mana = AttributeEffectService.value(player, "U12");
        if (mana == 0 || player.getAbilityHandler().getBuff(MANA_STEAL_COOLDOWN) > 0) return;
        player.getAbilityHandler().setBuff(MANA_STEAL_COOLDOWN, 1, MANA_STEAL_COOLDOWN_MS);
        player.setMana((float) Math.min(player.getMaxMana(), player.getMana() + mana));
    }

    public static int modifyManaCost(SkyBlockPlayer player, int manaCost) {
        if (player.getAbilityHandler().getBuff(RECENTLY_DAMAGED) > 0) return manaCost;
        return (int) Math.ceil(manaCost * (1 - AttributeEffectService.value(player, "R39") / 100));
    }

    public static double fireDurationMultiplier(SkyBlockPlayer player) {
        return 1 + AttributeEffectService.value(player, "R42") / 100;
    }
}
