package net.swofty.type.skyblockgeneric.entity.mob.mobs.crimsonisle.miniboss;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.skyblockgeneric.loottable.BestiaryDropRarity;
import net.swofty.type.skyblockgeneric.loottable.MobLootTable;
import org.tinylog.Logger;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static net.swofty.type.skyblockgeneric.loottable.BestiaryDropRarity.COMMON;
import static net.swofty.type.skyblockgeneric.loottable.BestiaryDropRarity.LEGENDARY;
import static net.swofty.type.skyblockgeneric.loottable.BestiaryDropRarity.RARE;
import static net.swofty.type.skyblockgeneric.loottable.BestiaryDropRarity.RNGESUS;
import static net.swofty.type.skyblockgeneric.loottable.BestiaryDropRarity.UNCOMMON;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
final class CrimsonMinibossLoot {
    private static final Map<CrimsonMiniboss, MobLootTable> TABLES = new ConcurrentHashMap<>();

    static MobLootTable of(CrimsonMiniboss boss) {
        return TABLES.computeIfAbsent(boss, CrimsonMinibossLoot::create);
    }

    private static MobLootTable create(CrimsonMiniboss boss) {
        Drops drops = new Drops(boss);
        switch (boss) {
            case BLADESOUL -> drops
                    .add("HALLOWED_SKULL", 1, 100, COMMON)
                    .materials("COAL", "ENCHANTED_COAL")
                    .keys(6, 4)
                    .add("RAGNAROCK_AXE", 1, 0.5, LEGENDARY)
                    .add("BONE_DYE", 1, 100D / 3_000_000, RNGESUS);
            case MAGE_OUTLAW -> drops
                    .add("SPELL_POWDER", 1, 100, COMMON)
                    .materials("GLOWSTONE_DUST", "ENCHANTED_GLOWSTONE_DUST")
                    .keys(6, 4)
                    .add("FIRE_FREEZE_STAFF", 1, 0.5, LEGENDARY)
                    .add("WAND_OF_STRENGTH", 1, 0.5, LEGENDARY)
                    .add("ENCHANTED_BOOK", 1, 0.5, LEGENDARY);
            case BARBARIAN_DUKE_X -> drops
                    .add("LEATHER_CLOTH", 1, 100, COMMON)
                    .materials("PORKCHOP", "ENCHANTED_PORK")
                    .keys(6, 4)
                    .add("ENCHANTED_BOOK", 1, 2, RARE)
                    .add("FLAMING_FIST", 1, 0.5, LEGENDARY);
            case ASHFANG -> drops
                    .add("LUMINO_FIBER", 1, 100, COMMON)
                    .materials("BLAZE_ROD", "ENCHANTED_BLAZE_POWDER")
                    .keys(6, 4)
                    .add("FIRE_VEIL_WAND", 1, 0.5, LEGENDARY);
            case MAGMA_BOSS -> drops
                    .add("COMPACT_OOZE", 1, 100, COMMON)
                    .add("REKINDLED_EMBER_FRAGMENT", 1, 100, COMMON)
                    .materials("MAGMA_CREAM", "ENCHANTED_MAGMA_CREAM")
                    .keys(12, 8)
                    .add("MAGMA_CUBE_PET", 1, 2.5, RARE)
                    .add("FIRE_FURY_STAFF", 1, 0.5, LEGENDARY)
                    .add("MOLTEN_CUBE", 1, 0.5, LEGENDARY);
        }
        drops.add("MAGMA_URCHIN", 1, 2, RARE).add("CYCLAMEN_DYE", 1, 0.0008, RNGESUS);
        return drops.build();
    }

    static boolean usesMagicFind(ItemType type) {
        return type == ItemType.CYCLAMEN_DYE || type == ItemType.BONE_DYE;
    }

    private static final class Drops {
        private final CrimsonMiniboss boss;
        private final List<MobLootTable.Drop> drops = new ArrayList<>();

        private Drops(CrimsonMiniboss boss) {
            this.boss = boss;
        }

        private Drops add(String itemId, int amount, double chance, BestiaryDropRarity rarity) {
            ItemType type = ItemType.get(itemId);
            if (type == null) {
                Logger.warn("{} cannot drop {}: the item does not exist", boss.getDisplayName(), itemId);
            } else {
                drops.add(new MobLootTable.Drop(type, amount, chance, rarity));
            }
            return this;
        }

        private Drops materials(String material, String enchanted) {
            return add(material, 20, 100, COMMON).add(material, 10, 70, COMMON).add(material, 5, 50, COMMON)
                    .add(enchanted, 1, 50, COMMON).add(enchanted, 1, 50, COMMON);
        }

        private Drops keys(double kuudraKey, double hotKuudraKey) {
            return add("KUUDRA_TIER_KEY", 1, kuudraKey, UNCOMMON).add("KUUDRA_HOT_TIER_KEY", 1, hotKuudraKey, RARE);
        }

        private MobLootTable build() {
            return new MobLootTable(boss.getMobId(), drops.toArray(MobLootTable.Drop[]::new));
        }
    }
}
