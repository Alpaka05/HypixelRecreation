package net.swofty.type.theend.dragon;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.swofty.commons.skyblock.item.ItemType;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.random.RandomGenerator;

/** Every damager has a loot quality. It decides which major drop is possible, and what is left of it becomes fragments and pearls. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class DragonLoot {
    private static final int QUALITY_PER_EYE = 100;
    private static final int FRAGMENT_QUALITY = 22;
    private static final int ENCHANTED_PEARL_QUALITY = 15;
    private static final int PEARL_QUALITY = 5;
    private static final double ARMOR_CHANCE = 30;

    private record MajorDrop(ItemType item, int quality, double chancePercent) {
    }

    /** @param damageShare the damage of the player compared to the first place, 0 to 1 */
    static int quality(int eyesPlaced, int rank, double damageShare) {
        return rankQuality(rank) + QUALITY_PER_EYE * eyesPlaced + (int) (100 * damageShare);
    }

    private static int rankQuality(int rank) {
        if (rank == 1) return 300;
        if (rank == 2) return 250;
        if (rank == 3) return 200;
        if (rank == 4) return 125;
        if (rank == 5) return 110;
        if (rank <= 8) return 100;
        if (rank <= 10) return 90;
        if (rank <= 12) return 80;
        return 70;
    }

    static Map<ItemType, Integer> roll(EndDragonVariant variant, int quality, int eyesPlaced, double magicFind, RandomGenerator random) {
        Map<ItemType, Integer> loot = new LinkedHashMap<>();
        for (MajorDrop drop : majorDrops(variant, eyesPlaced)) {
            if (quality < drop.quality() || random.nextDouble(100) >= drop.chancePercent() * (1 + magicFind / 100)) continue;
            loot.put(drop.item(), 1);
            quality -= drop.quality();
            break;
        }
        quality = convert(loot, variant.fragment(), quality, FRAGMENT_QUALITY);
        quality = convert(loot, ItemType.ENCHANTED_ENDER_PEARL, quality, ENCHANTED_PEARL_QUALITY);
        convert(loot, ItemType.ENDER_PEARL, quality, PEARL_QUALITY);
        return loot;
    }

    private static int convert(Map<ItemType, Integer> loot, ItemType item, int quality, int price) {
        if (quality >= price) loot.put(item, quality / price);
        return quality % price;
    }

    private static List<MajorDrop> majorDrops(EndDragonVariant variant, int eyesPlaced) {
        boolean superior = variant == EndDragonVariant.SUPERIOR;
        return List.of(
                new MajorDrop(ItemType.DRAGON_HORN, 448, superior ? 30 : 0),
                new MajorDrop(ItemType.ASPECT_OF_THE_DRAGON, 447, superior ? 0 : 3 * eyesPlaced),
                new MajorDrop(ItemType.DRAGON_CLAW, 446, 2 * eyesPlaced),
                new MajorDrop(armor(variant, "CHESTPLATE"), 410, ARMOR_CHANCE),
                new MajorDrop(armor(variant, "LEGGINGS"), 360, ARMOR_CHANCE),
                new MajorDrop(ItemType.DRAGON_SCALE, 296, variant == EndDragonVariant.YOUNG ? 30 : 0),
                new MajorDrop(armor(variant, "HELMET"), 295, ARMOR_CHANCE),
                new MajorDrop(armor(variant, "BOOTS"), 290, ARMOR_CHANCE));
    }

    private static ItemType armor(EndDragonVariant variant, String piece) {
        return ItemType.valueOf(variant.name() + "_DRAGON_" + piece);
    }
}
