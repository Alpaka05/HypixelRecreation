package net.swofty.type.skyblockgeneric.farming;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.minestom.server.item.Material;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.skyblockgeneric.calendar.SkyBlockCalendar;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Random;

/** Runs through all three autumn months. Every month three other crops are in season and rarely drop their own material. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class HarvestFeast {
    static final double MATERIAL_CHANCE = 100D / 18_000;
    private static final int EARLY_AUTUMN = 7;
    private static final int LATE_AUTUMN = 9;
    private static final int CROPS_PER_MONTH = 3;
    private static final List<Material> CROPS = List.of(Material.WHEAT, Material.CARROT, Material.POTATO, Material.PUMPKIN,
            Material.SUGAR_CANE, Material.MELON, Material.CACTUS, Material.COCOA_BEANS, Material.RED_MUSHROOM,
            Material.NETHER_WART, Material.SUNFLOWER, Material.BLUE_ORCHID, Material.ROSE_BUSH);
    private static final Map<Material, ItemType> MATERIALS = Map.of(
            Material.CARROT, ItemType.CARROT_ZEST,
            Material.SUGAR_CANE, ItemType.CANE_KNOT);

    /** The crops are drawn from the year, so that every server has the same ones in season. */
    static List<Material> cropsInSeason(int year, int month) {
        if (month < EARLY_AUTUMN || month > LATE_AUTUMN) return List.of();
        List<Material> crops = new ArrayList<>(CROPS);
        Collections.shuffle(crops, new Random(year));
        int first = (month - EARLY_AUTUMN) * CROPS_PER_MONTH;
        return List.copyOf(crops.subList(first, first + CROPS_PER_MONTH));
    }

    /** @return the material the crop drops at the moment, null while it is out of season */
    public static @Nullable ItemType materialInSeason(Material crop) {
        ItemType material = MATERIALS.get(crop);
        return material != null && cropsInSeason(SkyBlockCalendar.getYear(), SkyBlockCalendar.getMonth()).contains(crop)
                ? material : null;
    }

    public static List<ItemType> materialsInSeason() {
        return cropsInSeason(SkyBlockCalendar.getYear(), SkyBlockCalendar.getMonth()).stream()
                .filter(MATERIALS::containsKey).map(MATERIALS::get).toList();
    }
}
