package net.swofty.type.skyblockgeneric.item.set.effects;

import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.dungeons.catacombs.CatacombsFloor;
import net.swofty.type.skyblockgeneric.dungeon.DungeonRun;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetBonusType;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetContext;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetEffect;

import java.util.List;

/** The heads double their statistics on the floor of their boss. The lore is part of the item. */
public final class BonzoHeadEffect extends ArmorSetEffect {
    @Override
    public String getName() { return ""; }

    @Override
    public ArmorSetBonusType getType() { return ArmorSetBonusType.PIECE; }

    @Override
    public List<String> getDescription(ArmorSetContext context) {
        return List.of();
    }

    @Override
    public int getRequiredPieces(ArmorSetContext context) { return 1; }

    @Override
    public ItemStatistics getStatistics(ArmorSetContext context) {
        DungeonRun run = context.player().getDungeonRun();
        return run != null && run.floor() == CatacombsFloor.FLOOR_ONE ? armorStatistics(context) : ItemStatistics.empty();
    }
}
