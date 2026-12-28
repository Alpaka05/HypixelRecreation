package net.swofty.type.skyblockgeneric.farming;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.minestom.server.coordinate.Point;
import net.minestom.server.item.Material;
import net.swofty.commons.StringUtility;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.text.Text;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetContext;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class RareCrops {
    public static void onHarvest(SkyBlockPlayer player, Material crop, Point position) {
        ItemType material = HarvestFeast.materialInSeason(crop);
        if (material != null) roll(player, material, HarvestFeast.MATERIAL_CHANCE, position);

        Set<ItemType> wornItems = ArmorSetContext.getWornItems(player);
        for (RareCrop rareCrop : RareCrop.values()) {
            double chance = rareCrop.chance(crop, wornItems);
            if (chance > 0) roll(player, rareCrop.item, chance, position);
        }
    }

    private static void roll(SkyBlockPlayer player, ItemType item, double percent, Point position) {
        double overbloom = player.getStatistics().allStatistics().getOverall(ItemStatistic.OVERBLOOM);
        if (ThreadLocalRandom.current().nextDouble(100) >= percent * (1 + overbloom / 100)) return;
        player.giveLoot(new SkyBlockItem(item), 1, position.asPos());
        Text message = Text.of("<6><l>RARE CROP!</l> <color:{}>{}", item.rarity.getColor(), item.getDisplayName());
        player.sendMessage(overbloom == 0 ? message
                : message.append(" <b>(+{}{})", StringUtility.decimalify(overbloom, 1), ItemStatistic.OVERBLOOM.getSymbol().getSprite()));
    }
}
