package net.swofty.type.skyblockgeneric.item.set.effects;

import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetContext;
import net.swofty.type.skyblockgeneric.item.set.impl.SetHitType;
import net.swofty.type.skyblockgeneric.item.set.impl.StackingArmorSetEffect;

import java.util.List;

public final class TerrorHydraStrikeEffect extends StackingArmorSetEffect {
    private static final double[] DAMAGE = {0.02, 0.0275, 0.035, 0.0425, 0.05};
    private static final double[] ARROW_SPEED = {0.01, 0.015, 0.02, 0.025, 0.03};
    private static final double[] EXTRA_ARROW_DAMAGE = {0.2, 0.3, 0.4, 0.5, 0.6};

    @Override
    public String getName() { return "Hydra Strike"; }

    @Override
    protected String getSymbol() { return "⁑"; }

    @Override
    protected long getGainCooldown(ArmorSetContext context) { return 200; }

    @Override
    public List<String> getDescription(ArmorSetContext context) {
        int tier = context.lowestTier().ordinal();
        return List.of(
                "Every <green>0.2s</green>, arrow attacks grant <red>1</red>",
                "stack of <gold>⁑ Hydra Strike</gold>. Lose <red>1</red> stack",
                "after <red>" + getDrainTime(context) / 1000 + "s</red> of not gaining a stack.",
                "",
                "Each stack grants <red>+" + number(damagePerStack(context) * 100, 1) + "% Damage</red> and <aqua>+"
                        + number(ARROW_SPEED[tier] * 100, 1) + "%</aqua>",
                "<aqua>Arrow Speed</aqua>.",
                "",
                "At <red>10</red> stacks shoot <green>+2</green> arrows that deal <red>"
                        + number(EXTRA_ARROW_DAMAGE[tier] * 100, 0) + "%",
                "<red>Arrow Damage</red>."
        );
    }

    @Override
    public ItemStatistics getStatistics(ArmorSetContext context) {
        int stacks = getStacks(context);
        if (stacks == 0) return ItemStatistics.empty();
        return ItemStatistics.builder().withAdditive(ItemStatistic.DAMAGE, damagePerStack(context) * stacks).build();
    }

    @Override
    public void onMobHit(ArmorSetContext context, SkyBlockMob mob, float damage, SetHitType hitType) {
        if (hitType == SetHitType.ARROW) gainStack(context);
    }

    @Override
    public double getArrowSpeedMultiplier(ArmorSetContext context) {
        return 1 + ARROW_SPEED[context.lowestTier().ordinal()] * getStacks(context);
    }

    @Override
    public double getExtraArrowDamage(ArmorSetContext context) {
        return isFullyStacked(context) ? EXTRA_ARROW_DAMAGE[context.lowestTier().ordinal()] : 0;
    }

    static double damagePerStack(ArmorSetContext context) {
        return DAMAGE[context.lowestTier().ordinal()] * context.tierValue(1, 1, 2, 3);
    }
}
