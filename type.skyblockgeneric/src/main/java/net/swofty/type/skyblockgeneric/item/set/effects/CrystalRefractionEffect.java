package net.swofty.type.skyblockgeneric.item.set.effects;

import net.minestom.server.coordinate.Pos;
import net.minestom.server.instance.Instance;
import net.swofty.commons.StringUtility;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetBonusType;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetContext;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetEffect;

import java.util.List;

import static net.swofty.commons.skyblock.statistics.ItemStatistic.DEFENSE;
import static net.swofty.commons.skyblock.statistics.ItemStatistic.INTELLIGENCE;

public final class CrystalRefractionEffect extends ArmorSetEffect {
    private static final int NIGHT_DARKNESS = 11;

    @Override
    public String getName() { return "Refraction"; }

    @Override
    public ArmorSetBonusType getType() { return ArmorSetBonusType.FULL_SET; }

    @Override
    public List<String> getDescription(ArmorSetContext context) {
        return List.of("The stats of this armor change from",
                "<a>0 <7>to <a>200% <7>depending on the current",
                "light level.",
                "<7>Current Light Level",
                "<e>" + lightLevel(context) + " <8>(" + StringUtility.decimalify(factor(lightLevel(context)) * 100, 1) + "%)");
    }

    @Override
    public ItemStatistics getStatistics(ArmorSetContext context) {
        ItemStatistics armor = armorStatistics(context);
        double change = factor(lightLevel(context)) - 1;
        return ItemStatistics.builder()
                .withBase(DEFENSE, armor.getBase(DEFENSE) * change)
                .withBase(INTELLIGENCE, armor.getBase(INTELLIGENCE) * change)
                .build();
    }

    static double factor(int lightLevel) {
        return (lightLevel + 1) / 8D;
    }

    private static int lightLevel(ArmorSetContext context) {
        if (context.player() == null || context.player().getInstance() == null) return 0;
        Instance instance = context.player().getInstance();
        Pos position = context.player().getPosition();
        if (!instance.isChunkLoaded(position)) return 0;
        long time = instance.getTime() % 24_000;
        int skyLight = instance.getSkyLight(position.blockX(), position.blockY(), position.blockZ())
                - (time > 13_000 && time < 23_000 ? NIGHT_DARKNESS : 0);
        return Math.clamp(Math.max(skyLight, instance.getBlockLight(position.blockX(), position.blockY(), position.blockZ())), 0, 15);
    }
}
