package net.swofty.type.skyblockgeneric.farming;

import lombok.RequiredArgsConstructor;
import net.minestom.server.item.Material;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.skyblockgeneric.item.set.ArmorSetRegistry;

import java.util.Set;

/** Crops that only drop while farming in an armor set of the farming line. Higher sets include the bonuses of the lower ones. */
@RequiredArgsConstructor
public enum RareCrop {
    CROPIE(ItemType.CROPIE, 0.03, 0.01,
            Set.of(Material.WHEAT, Material.CARROT, Material.POTATO),
            Set.of(ArmorSetRegistry.MELON, ArmorSetRegistry.FERMENTO, ArmorSetRegistry.HELIANTHUS)),
    SQUASH(ItemType.SQUASH, 0.01, 0.01,
            Set.of(Material.PUMPKIN, Material.CARVED_PUMPKIN, Material.MELON, Material.COCOA_BEANS),
            Set.of(ArmorSetRegistry.CROPIE, ArmorSetRegistry.FERMENTO, ArmorSetRegistry.HELIANTHUS)),
    FERMENTO(ItemType.FERMENTO, 0.005, 0.001,
            Set.of(Material.SUGAR_CANE, Material.CACTUS, Material.RED_MUSHROOM, Material.BROWN_MUSHROOM, Material.NETHER_WART),
            Set.of(ArmorSetRegistry.SQUASH, ArmorSetRegistry.FERMENTO, ArmorSetRegistry.HELIANTHUS)),
    HELIANTHUS(ItemType.HELIANTHUS, 0.002, 0.001,
            Set.of(Material.ROSE_BUSH, Material.SUNFLOWER, Material.BLUE_ORCHID),
            Set.of(ArmorSetRegistry.FERMENTO, ArmorSetRegistry.HELIANTHUS));

    private static final int REQUIRED_PIECES = 2;

    final ItemType item;
    private final double chanceWithTwoPieces;
    private final double chancePerFurtherPiece;
    private final Set<Material> crops;
    private final Set<ArmorSetRegistry> sets;

    /** @return the chance in percent before Overbloom */
    double chance(Material crop, Set<ItemType> wornItems) {
        if (!crops.contains(crop)) return 0;
        int pieces = sets.stream().mapToInt(set -> set.getWornPieceCount(wornItems)).max().orElse(0);
        return pieces < REQUIRED_PIECES ? 0 : chanceWithTwoPieces + chancePerFurtherPiece * (pieces - REQUIRED_PIECES);
    }
}
