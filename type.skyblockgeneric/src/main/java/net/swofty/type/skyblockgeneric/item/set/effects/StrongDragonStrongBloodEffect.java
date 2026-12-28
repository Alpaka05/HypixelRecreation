package net.swofty.type.skyblockgeneric.item.set.effects;

import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetBonusType;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetContext;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetEffect;

import java.util.List;

import static net.swofty.commons.skyblock.statistics.ItemStatistic.DAMAGE;

public final class StrongDragonStrongBloodEffect extends ArmorSetEffect {
    @Override
    public String getName() { return "Strong Blood"; }

    @Override
    public ArmorSetBonusType getType() { return ArmorSetBonusType.FULL_SET; }

    @Override
    public List<String> getDescription(ArmorSetContext context) {
        return List.of("Improves <9>Aspect of the End",
                "<8>⋗ <sbstat:damage:+75>",
                "<6>Instant Transmission:",
                "<8>⋗ <a>+2 <7>teleport range",
                "<8>⋗ <a>+3 <7>seconds",
                "<8>⋗ <sbstat:strength:+5> <7>on cast");
    }

    @Override
    public ItemStatistics getStatistics(ArmorSetContext context) {
        ItemType held = new SkyBlockItem(context.player().getItemInMainHand()).getAttributeHandler().getPotentialType();
        return held == ItemType.ASPECT_OF_THE_END || held == ItemType.ASPECT_OF_THE_VOID
                ? baseStatistic(DAMAGE, 75) : ItemStatistics.empty();
    }
}
