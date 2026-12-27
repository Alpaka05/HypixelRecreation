package net.swofty.type.skyblockgeneric.item.set.impl;

import net.swofty.commons.text.Text;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;

/** A tiered bonus of the Kuudra armor sets that builds up stacks in combat, active from two pieces. */
public abstract class StackingArmorSetEffect extends ArmorSetEffect {
    private final Map<SkyBlockPlayer, ArmorSetStacks> stacks = Collections.synchronizedMap(new WeakHashMap<>());

    protected abstract String getSymbol();

    protected abstract long getGainCooldown(ArmorSetContext context);

    public int getMaximumStacks(ArmorSetContext context) {
        return 10;
    }

    protected long getDrainTime(ArmorSetContext context) {
        return (long) context.tierValue(4000, 4000, 7000, 10000);
    }

    @Override
    public ArmorSetBonusType getType() {
        return ArmorSetBonusType.TIERED;
    }

    @Override
    public int getRequiredPieces(ArmorSetContext context) {
        return 2;
    }

    public int getStacks(ArmorSetContext context) {
        if (context.player() == null) return 0;
        return Math.min(getMaximumStacks(context),
                stacksOf(context).current(System.currentTimeMillis(), getDrainTime(context)));
    }

    public boolean consumeStacks(ArmorSetContext context, int amount) {
        return stacksOf(context).consume(amount, System.currentTimeMillis(), getDrainTime(context));
    }

    protected boolean gainStack(ArmorSetContext context) {
        return stacksOf(context).gain(System.currentTimeMillis(), getGainCooldown(context),
                getDrainTime(context), getMaximumStacks(context));
    }

    protected boolean isFullyStacked(ArmorSetContext context) {
        return getStacks(context) >= getMaximumStacks(context);
    }

    @Override
    public Text getActionBarDisplay(ArmorSetContext context) {
        int current = getStacks(context);
        if (current == 0) return Text.empty();
        return Text.of(current >= getMaximumStacks(context) ? "<6><l>{}{}" : "<6>{}{}", current, getSymbol());
    }

    protected static String number(double value, int decimals) {
        return BigDecimal.valueOf(value).setScale(6, RoundingMode.HALF_UP)
                .setScale(decimals, RoundingMode.HALF_EVEN).stripTrailingZeros().toPlainString();
    }

    private ArmorSetStacks stacksOf(ArmorSetContext context) {
        return stacks.computeIfAbsent(context.player(), _ -> new ArmorSetStacks());
    }
}
