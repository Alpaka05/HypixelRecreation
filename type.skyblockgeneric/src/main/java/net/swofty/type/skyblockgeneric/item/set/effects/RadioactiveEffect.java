package net.swofty.type.skyblockgeneric.item.set.effects;

import net.swofty.commons.StringUtility;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetBonusType;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetContext;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetEffect;

import java.util.List;
import java.util.Set;

import static net.swofty.commons.skyblock.statistics.ItemStatistic.CRITICAL_DAMAGE;
import static net.swofty.commons.skyblock.statistics.ItemStatistic.STRENGTH;

public class RadioactiveEffect extends ArmorSetEffect {
    private static final double MAX_STRENGTH = 1_000;

    private final ItemType helmet;
    private final double critDamagePerStep;

    public RadioactiveEffect() {
        this(ItemType.TARANTULA_HELMET, 1);
    }

    protected RadioactiveEffect(ItemType helmet, double critDamagePerStep) {
        this.helmet = helmet;
        this.critDamagePerStep = critDamagePerStep;
    }

    @Override
    public String getName() { return "Radioactive"; }

    @Override
    public ArmorSetBonusType getType() { return ArmorSetBonusType.EXTRA; }

    @Override
    public List<String> getDescription(ArmorSetContext context) {
        return List.of("Grants <9>+" + StringUtility.decimalify(critDamagePerStep, 1) + " Crit Damage <7>per <c>10",
                "<c>Strength<7>. <8>(Max 1,000 Strength)");
    }

    @Override
    public Set<ItemType> getRequiredItems() { return Set.of(helmet); }

    @Override
    public ItemStatistics convertStatistics(ItemStatistics total) {
        double strength = Math.clamp(total.getOverall(STRENGTH), 0, MAX_STRENGTH);
        return total.addBase(CRITICAL_DAMAGE, strength / 10 * critDamagePerStep);
    }
}
