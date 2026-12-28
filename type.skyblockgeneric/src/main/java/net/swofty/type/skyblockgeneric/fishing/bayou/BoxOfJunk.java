package net.swofty.type.skyblockgeneric.fishing.bayou;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.kyori.adventure.key.Key;
import net.swofty.commons.loot.LootEntry;
import net.swofty.commons.loot.LootPool;
import net.swofty.commons.loot.LootRoll;
import net.swofty.commons.loot.LootTable;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class BoxOfJunk {
    private static final int ROLLS = 5;
    /** Hypixel does not publish the box's odds, these are the Junk tier odds from fishing. */
    private static final LootTable<Void, ItemType> CONTENTS = new LootTable<>(key("box_of_junk"), List.of(
        new LootPool<>(key("contents"), LootPool.Mode.WEIGHTED, ROLLS, 0, List.of(
            new LootEntry<>(key("rusty_coin"), ItemType.RUSTY_COIN, 89),
            new LootEntry<>(key("busted_belt_buckle"), ItemType.BUSTED_BELT_BUCKLE, 10),
            new LootEntry<>(key("old_leather_boot"), ItemType.OLD_LEATHER_BOOT, 1)))));

    public static void open(SkyBlockPlayer player) {
        if (player.takeItem(ItemType.BOX_OF_JUNK, 1) == null) {
            return;
        }
        roll().forEach((type, amount) -> {
            player.addAndUpdateItem(type, amount);
            player.sendMessage("<a>You found <7>{}x <color:{}>{}<a>!", amount, type.rarity.getColor(), type.getDisplayName());
        });
    }

    static Map<ItemType, Integer> roll() {
        Map<ItemType, Integer> contents = new EnumMap<>(ItemType.class);
        CONTENTS.roll(null).stream().map(LootRoll::value).forEach(type -> contents.merge(type, 1, Integer::sum));
        return contents;
    }

    private static Key key(String value) {
        return Key.key("skyblock", "fishing/" + value);
    }
}
