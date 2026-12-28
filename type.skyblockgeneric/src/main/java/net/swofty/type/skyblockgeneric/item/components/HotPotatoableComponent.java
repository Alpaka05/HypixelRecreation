package net.swofty.type.skyblockgeneric.item.components;

import lombok.Getter;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.item.PotatoType;
import net.swofty.type.skyblockgeneric.item.SkyBlockItemComponent;

import java.util.Map;

@Getter
public class HotPotatoableComponent extends SkyBlockItemComponent {
    private static final int HOT_POTATO_BOOKS = 10;
    private static final int FUMING_POTATO_BOOKS = 5;

    private final PotatoType potatoType;

    private final Map<ItemType, Integer> applicableItems;

    public HotPotatoableComponent(PotatoType type) {
        this.potatoType = type;

        applicableItems = Map.of(ItemType.HOT_POTATO_BOOK, HOT_POTATO_BOOKS, ItemType.FUMING_POTATO_BOOK, FUMING_POTATO_BOOKS);
    }

    public HotPotatoableComponent(PotatoType type, Map<ItemType, Integer> applicableItems) {
        this.potatoType = type;
        this.applicableItems = applicableItems;
    }

    public boolean canApply(ItemType type) {
        return applicableItems.containsKey(type);
    }

    public int getMax(ItemType type) {
        return applicableItems.getOrDefault(type, 0);
    }

    public boolean canApply(ItemType type, int appliedBooks) {
        if (!canApply(type)) return false;
        return type == ItemType.FUMING_POTATO_BOOK
                ? appliedBooks >= HOT_POTATO_BOOKS && appliedBooks < HOT_POTATO_BOOKS + FUMING_POTATO_BOOKS
                : appliedBooks < HOT_POTATO_BOOKS;
    }
}
