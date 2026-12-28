package net.swofty.type.skyblockgeneric.item.set.impl;

import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.components.ItemRequirementsComponent;
import net.swofty.type.skyblockgeneric.item.handlers.equipment.CrimsonEquipment;
import net.swofty.type.skyblockgeneric.item.set.ArmorSetRegistry;
import net.swofty.type.skyblockgeneric.item.set.KuudraTier;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.Nullable;

import java.util.Comparator;
import java.util.EnumSet;
import java.util.Set;

public record ArmorSetContext(
        ArmorSetRegistry registry,
        @Nullable SkyBlockPlayer player,
        Set<ItemType> wornItems,
        int wornPieces,
        KuudraTier lowestTier
) {
    public ArmorSetContext {
        wornItems = Set.copyOf(wornItems);
    }

    /** The lowest prestige tier among the worn pieces of a set decides how strong its bonus is. */
    public ArmorSetContext(ArmorSetRegistry registry, @Nullable SkyBlockPlayer player, Set<ItemType> wornItems, int wornPieces) {
        this(registry, player, wornItems, wornPieces, lowestTier(registry, wornItems));
    }

    /** The context for the lore of {@code item}, which shows its own tier while it is not worn. */
    public static ArmorSetContext forLore(ArmorSetRegistry registry, @Nullable SkyBlockPlayer player,
                                          Set<ItemType> wornItems, ItemType item) {
        int wornPieces = registry.getWornPieceCount(wornItems);
        return new ArmorSetContext(registry, player, wornItems, wornPieces,
                wornPieces == 0 ? KuudraTier.of(item) : lowestTier(registry, wornItems));
    }

    public static ArmorSetContext of(ArmorSetRegistry registry, @Nullable SkyBlockPlayer player) {
        if (player == null) return preview(registry, Set.of());
        Set<ItemType> wornItems = getWornItems(player);
        return new ArmorSetContext(registry, player, wornItems, registry.getWornPieceCount(wornItems));
    }

    /** The worn pieces the player meets the requirements of; the others give neither statistics nor bonuses. */
    public static Set<ItemType> getWornItems(SkyBlockPlayer player) {
        Set<ItemType> wornItems = EnumSet.noneOf(ItemType.class);
        for (SkyBlockItem item : player.getArmor()) {
            if (item == null || !ItemRequirementsComponent.canUse(item, player)) continue;
            ItemType itemType = item.getAttributeHandler().getPotentialType();
            if (itemType == null) continue;
            wornItems.add(itemType);
        }
        wornItems.addAll(CrimsonEquipment.getWorn(player));
        return wornItems;
    }

    public static ArmorSetContext preview(ArmorSetRegistry registry, Set<ItemType> wornItems) {
        return new ArmorSetContext(registry, null, wornItems, registry.getWornPieceCount(wornItems));
    }

    private static KuudraTier lowestTier(ArmorSetRegistry registry, Set<ItemType> wornItems) {
        return wornItems.stream()
                .filter(item -> registry.getItemTypes().contains(KuudraTier.basicPiece(item)))
                .map(KuudraTier::of)
                .min(Comparator.naturalOrder())
                .orElse(KuudraTier.BASIC);
    }

    public double tierValue(double... values) {
        if (values.length == 0) return 0;
        int index = Math.clamp(wornPieces - 1, 0, values.length - 1);
        return values[index];
    }
}
