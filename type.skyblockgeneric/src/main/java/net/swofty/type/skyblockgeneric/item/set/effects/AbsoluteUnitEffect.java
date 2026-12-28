package net.swofty.type.skyblockgeneric.item.set.effects;

import net.swofty.commons.StringUtility;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetBonusType;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetContext;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetCooldown;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetEffect;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.ArrayList;
import java.util.List;

import static net.swofty.commons.skyblock.statistics.ItemStatistic.CRITICAL_DAMAGE;
import static net.swofty.commons.skyblock.statistics.ItemStatistic.DEFENSE;
import static net.swofty.commons.skyblock.statistics.ItemStatistic.HEALTH;

abstract class AbsoluteUnitEffect extends ArmorSetEffect {
    private static final float VITALITY_COST = 5;

    private final float heal;
    private final int healthPercentCap;
    private final double healthPercent;
    private final int critDamagePerStep;
    private final int defenseCap;
    private final ArmorSetCooldown healCooldown = new ArmorSetCooldown(1_000);

    /** @param heal the health restored when hit, 0 for none */
    protected AbsoluteUnitEffect(float heal, double healthPercent, int critDamagePerStep, int healthPercentCap, int defenseCap) {
        this.heal = heal;
        this.healthPercent = healthPercent;
        this.critDamagePerStep = critDamagePerStep;
        this.healthPercentCap = healthPercentCap;
        this.defenseCap = defenseCap;
    }

    @Override
    public String getName() { return "Absolute Unit"; }

    @Override
    public ArmorSetBonusType getType() { return ArmorSetBonusType.FULL_SET; }

    @Override
    public List<String> getDescription(ArmorSetContext context) {
        List<String> description = new ArrayList<>();
        if (heal > 0) {
            description.add("<8>• <7>Heal <c>" + (int) heal + "❤ <7>when hit, consuming <4>5 Vitality<7>.");
            description.add("<8>(1s cooldown).");
        }
        description.add("<8>• <7>Gain <c>+" + StringUtility.decimalify(healthPercent, 1) + "%❤ Health <7>per <9>"
                + critDamagePerStep + " Crit Damage<7>.");
        description.add("<8>(Max " + healthPercentCap + "% HP).");
        description.add("<8>• <7>Gain <9>+1 Crit Damage <7>per <a>2 Defense<7>.");
        description.add("<8>• <7>Your <a>❈ Defense <7>is capped at <a>" + defenseCap + "<7>.");
        return description;
    }

    @Override
    public ItemStatistics convertStatistics(ItemStatistics total) {
        double defense = total.getOverall(DEFENSE);
        if (defense > defenseCap) {
            total = ItemStatistics.add(total, ItemStatistics.builder()
                    .withMultiplicative(DEFENSE, defenseCap / defense).build());
            defense = defenseCap;
        }
        total = total.addBase(CRITICAL_DAMAGE, Math.max(0, defense) / 2);
        double bonusPercent = Math.min(healthPercentCap,
                total.getOverall(CRITICAL_DAMAGE) / critDamagePerStep * healthPercent);
        return ItemStatistics.add(total, ItemStatistics.builder().withMultiplicativePercentage(HEALTH, bonusPercent).build());
    }

    @Override
    public float modifyIncomingDamage(ArmorSetContext context, SkyBlockMob mob, float damage) {
        SkyBlockPlayer player = context.player();
        if (heal > 0 && player.getVitality() >= VITALITY_COST && healCooldown.use(player)) {
            player.spendVitality(VITALITY_COST);
            player.heal(heal);
        }
        return damage;
    }
}
