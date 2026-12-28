package net.swofty.type.skyblockgeneric.item.set.effects;

import net.minestom.server.entity.LivingEntity;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.entity.mob.MobType;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetBonusType;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetContext;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetEffect;

import java.util.List;

import static net.swofty.commons.skyblock.statistics.ItemStatistic.MAGIC_FIND;
import static net.swofty.commons.skyblock.statistics.ItemStatistic.SEA_CREATURE_CHANCE;

public final class MagmaLordLordsBlessingEffect extends ArmorSetEffect {
    @Override
    public String getName() { return "Lord's Blessing"; }

    @Override
    public ArmorSetBonusType getType() { return ArmorSetBonusType.TIERED; }

    @Override
    public List<String> getDescription(ArmorSetContext context) {
        return List.of(
                "Grants " + statistic(SEA_CREATURE_CHANCE, seaCreatureChance(context)) + ".",
                "Grants " + statistic(MAGIC_FIND, magicFind(context)) + " on <red>Lava Sea Creatures</red>."
        );
    }

    @Override
    public int getRequiredPieces(ArmorSetContext context) { return 2; }

    @Override
    public ItemStatistics getStatistics(ArmorSetContext context) {
        return baseStatistic(SEA_CREATURE_CHANCE, seaCreatureChance(context));
    }

    @Override
    public ItemStatistics getStatisticsAgainst(ArmorSetContext context, LivingEntity enemy) {
        return enemy instanceof SkyBlockMob mob && mob.getMobTypes().contains(MobType.MAGMATIC)
                ? baseStatistic(MAGIC_FIND, magicFind(context)) : ItemStatistics.empty();
    }

    private static double seaCreatureChance(ArmorSetContext context) {
        return context.tierValue(0.5, 0.5, 1, 1.5, 2);
    }

    private static double magicFind(ArmorSetContext context) {
        return context.tierValue(2.5, 2.5, 5, 7.5, 10);
    }
}
