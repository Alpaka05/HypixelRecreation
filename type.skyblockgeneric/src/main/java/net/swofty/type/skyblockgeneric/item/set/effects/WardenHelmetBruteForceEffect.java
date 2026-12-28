package net.swofty.type.skyblockgeneric.item.set.effects;

import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetBonusType;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetContext;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetEffect;

import java.util.List;

import static net.swofty.commons.skyblock.statistics.ItemStatistic.SPEED;

public final class WardenHelmetBruteForceEffect extends ArmorSetEffect {
    @Override
    public String getName() { return "Brute Force"; }

    @Override
    public ArmorSetBonusType getType() { return ArmorSetBonusType.ABILITY; }

    @Override
    public List<String> getDescription(ArmorSetContext context) {
        return List.of("Halves your <f>+25 Speed <7>but grants",
                "<c>+20% <7>base weapon damage for every",
                "<f>+25 Speed<7>.");
    }

    @Override
    public int getRequiredPieces(ArmorSetContext context) { return 1; }

    @Override
    public ItemStatistics convertStatistics(ItemStatistics total) {
        return ItemStatistics.add(total, ItemStatistics.builder().withMultiplicative(SPEED, 0.5).build());
    }

    @Override
    public float modifyOutgoingDamage(ArmorSetContext context, SkyBlockMob mob, float damage) {
        double speed = context.player().getStatistics().allStatistics().getOverall(SPEED);
        return (float) (damage * damageMultiplier(speed));
    }

    static double damageMultiplier(double halvedSpeed) {
        return 1 + 0.2 * Math.floor(Math.max(0, halvedSpeed) / 25);
    }
}
