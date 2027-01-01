package net.swofty.type.skyblockgeneric.bazaar;

import net.minestom.server.item.ItemStack;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.item.Rarity;
import net.swofty.commons.text.Text;
import net.swofty.type.generic.gui.inventory.ItemStacks;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentType;
import net.swofty.type.skyblockgeneric.enchantment.SkyBlockEnchantment;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.updater.NonPlayerItemUpdater;
import net.swofty.type.skyblockgeneric.item.upgrade.Essence;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Something that is traded on the Bazaar: an item, a book with one enchantment, or an essence.
 *
 * @param id stored with every order
 */
public record BazaarProduct(String id, @Nullable ItemType itemType, @Nullable SkyBlockEnchantment enchantment,
                            @Nullable Essence essence) {
    private static final Pattern ENCHANTMENT_ID = Pattern.compile("ENCHANTMENT_(.+)_(\\d+)");
    /** Hypixel kept the ids of enchantments it renamed. */
    private static final Map<String, EnchantmentType> RENAMED_ENCHANTMENTS = Map.ofEntries(
            Map.entry("AIMING", EnchantmentType.DRAGON_TRACER),
            Map.entry("ARCANE", EnchantmentType.WOODSPLITTER),
            Map.entry("DRAGON_HUNTER", EnchantmentType.GRAVITY),
            Map.entry("FEROCIOUS_MANA", EnchantmentType.VIVACIOUS_VITALITY),
            Map.entry("HARDENED_MANA", EnchantmentType.HARDENED_VITALITY),
            Map.entry("MAGMARIZER", EnchantmentType.PYROCLASM),
            Map.entry("MANA_VAMPIRE", EnchantmentType.VAMPIRIC_VITALITY),
            Map.entry("STRONG_MANA", EnchantmentType.STRONG_VITALITY),
            Map.entry("SYPHON", EnchantmentType.DRAIN),
            Map.entry("ULTIMATE_REITERATE", EnchantmentType.DUPLEX));
    private static final String ESSENCE_PREFIX = "ESSENCE_";
    private static final int INVENTORY_SLOTS = 36;
    private static final int MAXIMUM_STACKABLE_ORDER = 71_680;
    private static final int MAXIMUM_UNSTACKABLE_ORDER = 256;

    public static BazaarProduct of(ItemType itemType) {
        return new BazaarProduct(itemType.name(), itemType, null, null);
    }

    /**
     * @return null if the project has no such item, enchantment or essence
     */
    public static @Nullable BazaarProduct byId(String id) {
        Matcher enchantmentId = ENCHANTMENT_ID.matcher(id);
        if (enchantmentId.matches()) {
            EnchantmentType type = enchantmentType(enchantmentId.group(1));
            return type == null ? null : new BazaarProduct(id, ItemType.ENCHANTED_BOOK,
                    new SkyBlockEnchantment(type, Integer.parseInt(enchantmentId.group(2))), null);
        }
        if (id.startsWith(ESSENCE_PREFIX)) {
            Essence essence = Essence.byName(id.substring(ESSENCE_PREFIX.length()));
            return essence == null ? null : new BazaarProduct(id, null, null, essence);
        }
        ItemType itemType = ItemType.get(id);
        return itemType == null ? null : of(itemType);
    }

    private static @Nullable EnchantmentType enchantmentType(String name) {
        EnchantmentType renamed = RENAMED_ENCHANTMENTS.get(name);
        if (renamed != null) return renamed;
        String shortName = name.startsWith("ULTIMATE_") ? name.substring("ULTIMATE_".length()) : name;
        EnchantmentType match = null;
        for (EnchantmentType type : EnchantmentType.values()) {
            if (type.name().equals(name)) return type;
            if (type.name().equals(shortName)) match = type;
        }
        return match;
    }

    public SkyBlockItem createItem() {
        if (essence != null) throw new IllegalStateException(id + " is not an item");
        SkyBlockItem item = new SkyBlockItem(itemType);
        if (enchantment != null) item.getAttributeHandler().addEnchantment(enchantment);
        return item;
    }

    public ItemStack.Builder display() {
        if (essence != null) {
            return ItemStacks.head(BazaarRegistry.getEssenceTexture(essence), coloredName(), List.of());
        }
        return new NonPlayerItemUpdater(createItem()).getUpdatedItem();
    }

    public String displayName() {
        if (essence != null) return essence.getDisplayName();
        if (enchantment != null) return Text.of("{} {:roman}", enchantment.type().getName(), enchantment.level()).plain();
        return createItem().getDisplayName();
    }

    public Rarity rarity() {
        if (essence != null) return Rarity.MYTHIC;
        return enchantment != null ? Rarity.RARE : itemType.rarity;
    }

    public Text coloredName() {
        return Text.of("<color:{}>{}", rarity().getColor(), displayName());
    }

    public int maxStackSize() {
        return itemType == null ? 64 : itemType.material.maxStackSize();
    }

    public int maximumOrder() {
        return maxStackSize() == 1 ? MAXIMUM_UNSTACKABLE_ORDER : MAXIMUM_STACKABLE_ORDER;
    }

    public boolean matches(SkyBlockItem item) {
        if (itemType == null || item.getAttributeHandler().getPotentialType() != itemType) return false;
        if (itemType != ItemType.ENCHANTED_BOOK) return true;
        return enchantment != null
                && item.getAttributeHandler().getEnchantments().toList().equals(List.of(enchantment));
    }

    public int amountHeldBy(SkyBlockPlayer player) {
        if (essence != null) return Math.clamp(essence.get(player), 0, MAXIMUM_STACKABLE_ORDER);
        int amount = 0;
        for (int slot = 0; slot < INVENTORY_SLOTS; slot++) {
            ItemStack stack = player.getInventory().getItemStack(slot);
            if (!stack.isAir() && matches(new SkyBlockItem(stack))) amount += stack.amount();
        }
        return amount;
    }

    public int maximumFitting(SkyBlockPlayer player) {
        if (essence != null) return MAXIMUM_STACKABLE_ORDER;
        int space = 0;
        for (int slot = 0; slot < INVENTORY_SLOTS; slot++) {
            if (player.getInventory().getItemStack(slot).isAir()) space += maxStackSize();
        }
        return space;
    }

    /**
     * @return false if the player does not hold that many, nothing is taken then
     */
    public boolean take(SkyBlockPlayer player, int amount) {
        if (amount <= 0 || amountHeldBy(player) < amount) return false;
        if (essence != null) {
            essence.add(player, -amount);
            return true;
        }
        int missing = amount;
        for (int slot = 0; slot < INVENTORY_SLOTS && missing > 0; slot++) {
            ItemStack stack = player.getInventory().getItemStack(slot);
            if (stack.isAir() || !matches(new SkyBlockItem(stack))) continue;
            int taken = Math.min(missing, stack.amount());
            player.getInventory().setItemStack(slot, stack.consume(taken));
            missing -= taken;
        }
        return true;
    }

    public void give(SkyBlockPlayer player, int amount) {
        if (essence != null) {
            essence.add(player, amount);
            return;
        }
        for (int left = amount; left > 0; left -= maxStackSize()) {
            SkyBlockItem item = createItem();
            item.setAmount(Math.min(left, maxStackSize()));
            player.addAndUpdateItem(item);
        }
    }
}
