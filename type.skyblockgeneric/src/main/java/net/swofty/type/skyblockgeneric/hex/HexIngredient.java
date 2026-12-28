package net.swofty.type.skyblockgeneric.hex;

import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.text.Text;
import net.swofty.type.skyblockgeneric.enchantment.SkyBlockEnchantment;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** Items an upgrade uses up; {@code enchantment} is the only one an Enchanted Book may hold to count. */
public record HexIngredient(ItemType type, int amount, @Nullable SkyBlockEnchantment enchantment) {
    public HexIngredient(ItemType type, int amount) {
        this(type, amount, null);
    }

    public boolean accepts(SkyBlockItem item) {
        return enchantment == null || item.getAttributeHandler().getEnchantments().toList().equals(List.of(enchantment));
    }

    public Text displayName() {
        if (enchantment != null) return Text.of("<9>{} {:roman}", enchantment.type().getName(), enchantment.level());
        Text name = new SkyBlockItem(type).getDisplayNameText();
        return amount == 1 ? name : name.append(" <8>x{}", amount);
    }
}
