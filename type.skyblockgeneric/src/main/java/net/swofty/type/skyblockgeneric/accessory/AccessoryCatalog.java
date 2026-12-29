package net.swofty.type.skyblockgeneric.accessory;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.skyblockgeneric.item.ConfigurableSkyBlockItem;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.components.AccessoryComponent;
import net.swofty.type.skyblockgeneric.item.components.NotFinishedYetComponent;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

/**
 * Every accessory line a player can collect, with its accessories from the lowest to the highest tier.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class AccessoryCatalog {
    private static class Holder {
        private static final Map<String, List<ItemType>> FAMILIES = Arrays.stream(ItemType.values())
                .filter(AccessoryCatalog::isObtainableAccessory)
                .sorted(Comparator.comparingInt(type -> AccessoryRegistry.tierOf(type).tier()))
                .collect(Collectors.groupingBy(type -> AccessoryRegistry.tierOf(type).family(),
                        TreeMap::new, Collectors.toUnmodifiableList()));
    }

    private static class BestHolder {
        private static final List<ItemType> BEST = AccessoryPower.effective(Arrays.stream(ItemType.values())
                        .filter(AccessoryCatalog::isAccessory).map(SkyBlockItem::new)
                        .filter(item -> isObtainableAccessory(item.getAttributeHandler().getPotentialType())
                                || AccessoryPower.of(item) > 0).toList()).stream()
                .map(item -> item.getAttributeHandler().getPotentialType()).toList();
    }

    public static Map<String, List<ItemType>> families() {
        return Holder.FAMILIES;
    }

    /** The highest accessory of every line, including the ones without an effect yet that give Accessory Power. */
    public static List<ItemType> best() {
        return BestHolder.BEST;
    }

    private static boolean isObtainableAccessory(ItemType type) {
        return isAccessory(type)
                && !ConfigurableSkyBlockItem.getFromID(type.name()).hasComponent(NotFinishedYetComponent.class);
    }

    private static boolean isAccessory(ItemType type) {
        ConfigurableSkyBlockItem item = ConfigurableSkyBlockItem.getFromID(type.name());
        return item != null && item.hasComponent(AccessoryComponent.class);
    }
}
