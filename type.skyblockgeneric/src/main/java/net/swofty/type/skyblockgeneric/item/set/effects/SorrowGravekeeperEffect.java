package net.swofty.type.skyblockgeneric.item.set.effects;

import net.minestom.server.entity.LivingEntity;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetBonusType;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetContext;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetEffect;

import java.util.List;

import static net.swofty.commons.skyblock.statistics.ItemStatistic.MAGIC_FIND;

public final class SorrowGravekeeperEffect extends ArmorSetEffect {
    @Override
    public String getName() { return "Gravekeeper"; }

    @Override
    public ArmorSetBonusType getType() { return ArmorSetBonusType.TIERED; }

    @Override
    public List<String> getDescription(ArmorSetContext context) {
        return List.of("Deal <a>+" + damagePercent(context) + "% <7>damage to <f>Ghosts <7>and gain",
                statistic(MAGIC_FIND, magicFind(context)) + " <7>on them.");
    }

    @Override
    public int getRequiredPieces(ArmorSetContext context) { return 2; }

    @Override
    public float modifyOutgoingDamage(ArmorSetContext context, SkyBlockMob mob, float damage) {
        return SorrowMistAuraEffect.isGhost(mob) ? damage * (1 + damagePercent(context) / 100F) : damage;
    }

    @Override
    public ItemStatistics getStatisticsAgainst(ArmorSetContext context, LivingEntity enemy) {
        return SorrowMistAuraEffect.isGhost(enemy) ? baseStatistic(MAGIC_FIND, magicFind(context)) : ItemStatistics.empty();
    }

    private static int damagePercent(ArmorSetContext context) {
        return (int) context.tierValue(10, 10, 20, 30);
    }

    private static double magicFind(ArmorSetContext context) {
        return context.tierValue(5, 5, 7.5, 10);
    }
}
