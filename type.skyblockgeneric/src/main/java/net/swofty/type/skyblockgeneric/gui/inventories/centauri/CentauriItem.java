package net.swofty.type.skyblockgeneric.gui.inventories.centauri;

import net.minestom.server.item.Material;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.item.Rarity;
import net.swofty.type.skyblockgeneric.enchantment.SkyBlockEnchantment;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import org.jetbrains.annotations.Nullable;

import java.util.Set;

/**
 * An entry of the item list.
 *
 * @param type        {@code null} for vanilla materials that are no SkyBlock item
 * @param enchantment the enchantment of an enchanted book
 * @param group       kind of item within the category
 * @param family      items that belong together, e.g. an armor set or a talisman with its ring and artifact
 * @param tier        position within the family
 */
public record CentauriItem(@Nullable ItemType type, Material material, @Nullable SkyBlockEnchantment enchantment,
                           String name, String searchText, Rarity rarity, Set<CentauriItemCategory> categories,
                           CentauriItemCategory category, int group, String family, int tier, boolean unfinished) {

    public SkyBlockItem create() {
        if (type == null) return new SkyBlockItem(material);
        SkyBlockItem item = new SkyBlockItem(type);
        if (enchantment != null) item.getAttributeHandler().addEnchantment(enchantment);
        return item;
    }
}
