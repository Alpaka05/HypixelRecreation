package net.swofty.type.garden.gui;

import net.minestom.server.inventory.InventoryType;
import net.swofty.commons.StringUtility;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.garden.config.GardenConfigRegistry;
import net.swofty.type.generic.gui.v2.Components;
import net.swofty.type.generic.gui.v2.DefaultState;
import net.swofty.type.generic.gui.v2.StatelessView;
import net.swofty.type.generic.gui.v2.ViewConfiguration;
import net.swofty.type.generic.gui.v2.ViewLayout;
import net.swofty.type.generic.gui.v2.context.ViewContext;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentType;
import net.swofty.type.skyblockgeneric.enchantment.SkyBlockEnchantment;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.components.ReforgeStoneComponent;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.jetbrains.annotations.Nullable;

public class GUISkyMartCategory extends StatelessView {
    private static final int[] ENTRY_SLOTS = {
        10, 11, 12, 13, 14, 15, 16,
        19, 20, 21, 22, 23, 24, 25,
        28, 29, 30, 31, 32, 33, 34
    };

    private final String category;
    private final String title;

    public GUISkyMartCategory(String category, String title) {
        this.category = category;
        this.title = title;
    }

    @Override
    public ViewConfiguration<DefaultState> configuration() {
        return new ViewConfiguration<>(title, InventoryType.CHEST_6_ROW);
    }

    @Override
    public void layout(ViewLayout<DefaultState> layout, DefaultState state, ViewContext ctx) {
        Components.fill(layout);
        Components.backOrClose(layout, 49, ctx);

        List<Map<String, Object>> entries = net.swofty.type.garden.GardenServices.desk().getSkyMartEntries(category);
        for (int index = 0; index < Math.min(entries.size(), ENTRY_SLOTS.length); index++) {
            Map<String, Object> entry = entries.get(index);
            int slot = ENTRY_SLOTS[index];
            layout.slot(slot, (s, c) -> buildEntry((SkyBlockPlayer) c.player(), entry), (click, c) -> {
                SkyBlockPlayer player = (SkyBlockPlayer) c.player();
                String id = GardenConfigRegistry.getString(entry, "id", "");
                long copper = GardenGuiSupport.core(player).getCopper();
                long price = GardenConfigRegistry.getLong(entry, "copper", 0L);
                SkyBlockItem book = enchantedBook(entry);
                boolean repeatable = book != null || isRepeatable(id);
                if (!repeatable && GardenGuiSupport.core(player).getSkyMartPurchases().contains(id)) {
                    player.sendMessage("§eYou already bought that SkyMart unlock.");
                    return;
                }
                if (GardenGuiSupport.greenhouse(player).getDnaMilestone() < GardenConfigRegistry.getInt(entry, "dna_milestone", 0)) {
                    player.sendMessage("§cYou haven't unlocked this item yet!");
                    return;
                }
                if (copper < price) {
                    player.sendMessage("§cYou don't have enough Copper.");
                    return;
                }

                long coins = GardenConfigRegistry.getLong(entry, "coins", 0L);
                if (player.getCoins() < coins) {
                    player.sendMessage("§cYou don't have enough coins!");
                    return;
                }

                ItemType itemType = ItemType.get(id);
                if (id.endsWith("_BARN_SKIN")) {
                    GardenGuiSupport.core(player).setCopper(copper - price);
                    GardenGuiSupport.core(player).getSkyMartPurchases().add(id);
                    player.playSuccessSound();
                    player.sendMessage("§aPurchased " + GardenConfigRegistry.getString(entry, "display_name", id) + "§a.");
                    c.session(Object.class).refresh();
                    return;
                }
                if (itemType == null && book == null) {
                    player.sendMessage("§cThat item's runtime definition is not available yet.");
                    return;
                }

                ItemType upgradesFrom = ItemType.get(GardenConfigRegistry.getString(entry, "upgrades_from", ""));
                if (upgradesFrom != null && !player.removeItemFromPlayer(upgradesFrom, 1)) {
                    player.sendMessage("§cYou don't have the required items!");
                    return;
                }

                GardenGuiSupport.core(player).setCopper(copper - price);
                if (coins > 0) player.removeCoins(coins);
                player.addAndUpdateItem(book != null ? book : new SkyBlockItem(itemType));
                if (!repeatable) {
                    GardenGuiSupport.core(player).getSkyMartPurchases().add(id);
                }
                player.playSuccessSound();
                c.session(Object.class).refresh();
            });
        }
    }

    private net.minestom.server.item.ItemStack.Builder buildEntry(SkyBlockPlayer player, Map<String, Object> entry) {
        String id = GardenConfigRegistry.getString(entry, "id", "");
        String name = GardenConfigRegistry.getString(entry, "display_name", StringUtility.toNormalCase(id));
        long price = GardenConfigRegistry.getLong(entry, "copper", 0L);
        long coins = GardenConfigRegistry.getLong(entry, "coins", 0L);
        boolean book = enchantedBook(entry) != null;
        boolean repeatable = book || isRepeatable(id);
        boolean owned = GardenGuiSupport.core(player).getSkyMartPurchases().contains(id);
        boolean available = book || ItemType.get(id) != null || id.endsWith("_BARN_SKIN");

        List<String> lore = new ArrayList<>(List.of(
            "§7Cost",
            coins > 0 ? "§6" + StringUtility.commaify(coins) + " Coins" : "§c" + StringUtility.commaify(price) + " Copper"
        ));
        ItemType upgradesFrom = ItemType.get(GardenConfigRegistry.getString(entry, "upgrades_from", ""));
        if (upgradesFrom != null) lore.add("§7" + upgradesFrom.getDisplayName());
        lore.add("");
        if (!available) {
            lore.add("§8Runtime item data pending");
            lore.add("");
            lore.add("§cUnavailable");
        } else if (GardenGuiSupport.greenhouse(player).getDnaMilestone() < GardenConfigRegistry.getInt(entry, "dna_milestone", 0)) {
            lore.add("§cRequires DNA Milestone " + StringUtility.getAsRomanNumeral(GardenConfigRegistry.getInt(entry, "dna_milestone", 0)) + "!");
        } else if (!repeatable && owned) {
            lore.add("§aPURCHASED");
        } else {
            lore.add("§eClick to trade!");
        }

        return GardenGuiSupport.itemWithLore(id, "§a" + name, lore);
    }

    private static @Nullable SkyBlockItem enchantedBook(Map<String, Object> entry) {
        String enchantment = GardenConfigRegistry.getString(entry, "enchantment", "");
        if (enchantment.isEmpty()) return null;
        SkyBlockItem book = new SkyBlockItem(ItemType.ENCHANTED_BOOK);
        book.getAttributeHandler().addEnchantment(new SkyBlockEnchantment(EnchantmentType.valueOf(enchantment), 1));
        return book;
    }

    private boolean isRepeatable(String id) {
        ItemType type = ItemType.get(id);
        return id.endsWith("_GARDEN_CHIP") || id.endsWith("_VACUUM") || id.startsWith("HYDRO_CAN_") || id.startsWith("AQUAMASTER_") || id.startsWith("COPPER_")
            || type != null && new SkyBlockItem(type).hasComponent(ReforgeStoneComponent.class);
    }
}
