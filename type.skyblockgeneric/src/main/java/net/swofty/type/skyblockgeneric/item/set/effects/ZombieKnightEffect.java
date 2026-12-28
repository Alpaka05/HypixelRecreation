package net.swofty.type.skyblockgeneric.item.set.effects;

import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetBonusType;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetContext;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetEffect;

import java.util.List;

import static net.swofty.commons.skyblock.statistics.ItemStatistic.DEFENSE;

public final class ZombieKnightEffect extends ArmorSetEffect {
    @Override
    public String getName() { return "Zombie Knight"; }

    @Override
    public ArmorSetBonusType getType() { return ArmorSetBonusType.FULL_SET; }

    @Override
    public List<String> getDescription(ArmorSetContext context) {
        return List.of("Gains <sbstat:defense:+50> when used with",
                "the <5>Zombie Knight Sword");
    }

    @Override
    public ItemStatistics getStatistics(ArmorSetContext context) {
        return new SkyBlockItem(context.player().getItemInMainHand()).getAttributeHandler().getPotentialType() == ItemType.ZOMBIE_KNIGHT_SWORD
                ? baseStatistic(DEFENSE, 50) : ItemStatistics.empty();
    }
}
