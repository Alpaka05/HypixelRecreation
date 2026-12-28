package net.swofty.type.hub.gui.elizabeth;

import lombok.AllArgsConstructor;
import lombok.Getter;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentType;
import net.swofty.type.skyblockgeneric.enchantment.SkyBlockEnchantment;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import org.jetbrains.annotations.Nullable;

@AllArgsConstructor
@Getter
public class CommunityShopItem {
    private ItemType itemType;
    private int price;
    private int amount;
    private @Nullable EnchantmentType enchantment;

    public CommunityShopItem(ItemType itemType, int price, int amount) {
        this(itemType, price, amount, null);
    }

    public static CommunityShopItem stackingEnchantment(EnchantmentType enchantment, int price) {
        return new CommunityShopItem(ItemType.ENCHANTED_BOOK, price, 1, enchantment);
    }

    public SkyBlockItem createItem() {
        SkyBlockItem item = new SkyBlockItem(itemType);
        if (enchantment != null) item.getAttributeHandler().addEnchantment(new SkyBlockEnchantment(enchantment, 1));
        return item;
    }
}
