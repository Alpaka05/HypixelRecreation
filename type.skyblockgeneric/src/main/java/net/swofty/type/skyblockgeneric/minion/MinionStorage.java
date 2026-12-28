package net.swofty.type.skyblockgeneric.minion;

import lombok.AllArgsConstructor;
import lombok.Getter;
import net.swofty.commons.skyblock.item.ItemType;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;

@Getter
@AllArgsConstructor
public enum MinionStorage {
    SMALL(ItemType.SMALL_ENCHANTED_CHEST, 3),
    MEDIUM(ItemType.MEDIUM_ENCHANTED_CHEST, 9),
    LARGE(ItemType.LARGE_ENCHANTED_CHEST, 15),
    X_LARGE(ItemType.XLARGE_ENCHANTED_CHEST, 21),
    XX_LARGE(ItemType.XXLARGE_ENCHANTED_CHEST, 27),
    ;

    private final ItemType itemType;
    private final int slots;

    public static @Nullable MinionStorage fromItemType(@Nullable ItemType itemType) {
        return Arrays.stream(values()).filter(storage -> storage.itemType == itemType).findFirst().orElse(null);
    }
}
