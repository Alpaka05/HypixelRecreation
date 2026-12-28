package net.swofty.type.skyblockgeneric.gui.inventories;

import net.minestom.server.event.inventory.InventoryCloseEvent;
import net.minestom.server.event.inventory.InventoryPreClickEvent;
import net.minestom.server.inventory.Inventory;
import net.minestom.server.inventory.InventoryType;
import net.minestom.server.item.ItemStack;
import net.minestom.server.item.Material;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.text.Text;
import net.swofty.type.generic.gui.inventory.HypixelInventoryGUI;
import net.swofty.type.generic.gui.inventory.ItemStacks;
import net.swofty.type.generic.gui.inventory.item.GUIClickableItem;
import net.swofty.type.generic.user.HypixelPlayer;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.user.BoosterCookie;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.List;

public class GUIBoosterCookie extends HypixelInventoryGUI {
    private static final List<String> PRAISES = List.of("", " Sweet!", " Delicious!", " Savory!", " Yummy!", " Tasty!",
            " Delectable!", " Scrumptious!", " Delightful!", " Divine!");

    public GUIBoosterCookie() {
        super(Text.key("gui_misc.booster_cookie.title"), InventoryType.CHEST_3_ROW);
    }

    @Override
    public void onOpen(InventoryGUIOpenEvent e) {
        fill(Material.BLACK_STAINED_GLASS_PANE, "");
        set(new GUIClickableItem(15) {
            @Override
            public ItemStack.Builder getItem(HypixelPlayer p) {
                return ItemStacks.item(Material.RED_CONCRETE, 1,
                        Text.key("gui_misc.booster_cookie.cancel_button"),
                        List.of(Text.key("gui_misc.booster_cookie.cancel_button.lore")));
            }

            @Override
            public void run(InventoryPreClickEvent e, HypixelPlayer p) {
                SkyBlockPlayer player = (SkyBlockPlayer) p;
                player.closeInventory();
            }
        });

        set(new GUIClickableItem(11) {
            @Override
            public void run(InventoryPreClickEvent e, HypixelPlayer p) {
                SkyBlockPlayer player = (SkyBlockPlayer) p;
                ItemStack held = player.getItemInMainHand();
                if (new SkyBlockItem(held).getAttributeHandler().getPotentialType() != ItemType.BOOSTER_COOKIE) return;
                BoosterCookie.consume(player, System.currentTimeMillis());
                player.setItemInMainHand(held.amount() > 1 ? held.withAmount(held.amount() - 1) : ItemStack.AIR);
                String praise = PRAISES.get((int) (Math.random() * PRAISES.size()));
                player.sendMessage("<e>You consumed a <6>Booster Cookie<e>!<d>{}", praise);
                player.closeInventory();
            }

            @Override
            public ItemStack.Builder getItem(HypixelPlayer p) {
                return ItemStacks.item(Material.COOKIE, 1,
                        Text.key("gui_misc.booster_cookie.consume_button"),
                        Text.keyLines("gui_misc.booster_cookie.consume_button.lore"));
            }
        });
        updateItemStacks(getInventory(), getPlayer());
    }

    @Override
    public boolean allowHotkeying() {
        return false;
    }

    @Override
    public void onClose(InventoryCloseEvent e, CloseReason reason) {
    }

    @Override
    public void suddenlyQuit(Inventory inventory, HypixelPlayer player) {
    }

    @Override
    public void onBottomClick(InventoryPreClickEvent e) {
        e.setCancelled(true);
    }
}
