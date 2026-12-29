package net.swofty.type.hub.gui.elizabeth;

import net.minestom.server.event.inventory.InventoryPreClickEvent;
import net.minestom.server.item.ItemStack;
import net.minestom.server.item.Material;
import net.swofty.type.generic.gui.inventory.ItemStacks;
import net.swofty.type.generic.gui.inventory.item.GUIClickableItem;
import net.swofty.type.generic.user.HypixelPlayer;
import net.swofty.type.hub.gui.elizabeth.subguis.GUIPreviousCityProjects;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

public class GUICityProjects extends GUICommunityShop {
    public GUICityProjects() {
        super(Category.CITY_PROJECTS);
    }

    @Override
    protected void showItems(SkyBlockPlayer player) {
        set(new GUIClickableItem(50) {
            @Override
            public void run(InventoryPreClickEvent e, HypixelPlayer p) {
                new GUIPreviousCityProjects().open(p);
            }

            @Override
            public ItemStack.Builder getItem(HypixelPlayer p) {
                return ItemStacks.item(Material.BOOKSHELF, """
                        <a>Previous Projects
                        <7>The community completed <e>7 <7>projects
                        <7>in the past.

                        <7>You contributed to <b>0 <7>of those
                        <7>projects!

                        <e>Click to view them!""");
            }
        });
    }
}
