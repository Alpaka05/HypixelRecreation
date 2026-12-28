package net.swofty.type.skyblockgeneric.item.set.effects;

import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.item.set.ArmorSetRegistry;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetBonusType;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetContext;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetEffect;

import java.util.List;

import static net.swofty.commons.skyblock.statistics.ItemStatistic.MENDING;
import static net.swofty.commons.skyblock.statistics.ItemStatistic.VITALITY;

public final class MenderHelmetEffect extends ArmorSetEffect {
    @Override
    public String getName() { return ""; }

    @Override
    public ArmorSetBonusType getType() { return ArmorSetBonusType.PIECE; }

    @Override
    public List<String> getDescription(ArmorSetContext context) {
        return List.of("Grants <a>+" + bonus(context) + " Mending " + (healsWearer(context) ? "<7>and <4>Vitality" : "<7>while in"),
                healsWearer(context) ? "while in Dungeons." : "Dungeons.");
    }

    @Override
    public int getRequiredPieces(ArmorSetContext context) { return 1; }

    @Override
    public ItemStatistics getStatistics(ArmorSetContext context) {
        if (context.player().getDungeonRun() == null) return ItemStatistics.empty();
        double bonus = bonus(context);
        return ItemStatistics.builder().withBase(MENDING, bonus)
                .withBase(VITALITY, healsWearer(context) ? bonus : 0).build();
    }

    private static boolean healsWearer(ArmorSetContext context) {
        return context.registry() != ArmorSetRegistry.MENDER_HELMET;
    }

    private static int bonus(ArmorSetContext context) {
        return switch (context.registry()) {
            case MENDER_CROWN -> 80;
            case MENDER_FEDORA -> 65;
            default -> 50;
        };
    }
}
