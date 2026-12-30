package net.swofty.type.hub.gui.elizabeth;

import net.minestom.server.event.inventory.InventoryPreClickEvent;
import net.minestom.server.item.ItemStack;
import net.minestom.server.item.Material;
import net.swofty.commons.text.Text;
import net.swofty.type.generic.gui.inventory.ItemStacks;
import net.swofty.type.generic.gui.inventory.item.GUIClickableItem;
import net.swofty.type.generic.user.HypixelPlayer;
import net.swofty.type.hub.gui.elizabeth.subguis.GUICityProject;
import net.swofty.type.hub.gui.elizabeth.subguis.GUIPreviousCityProjects;
import net.swofty.type.skyblockgeneric.community.project.CityProject;
import net.swofty.type.skyblockgeneric.community.project.CityProjects;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.List;

public class GUICityProjects extends GUICommunityShop {
    public GUICityProjects() {
        super(Category.CITY_PROJECTS);
    }

    @Override
    protected void showItems(SkyBlockPlayer player) {
        CityProject current = CityProjects.getCurrent(System.currentTimeMillis());
        if (current != null) {
            set(new GUIClickableItem(31) {
                @Override
                public void run(InventoryPreClickEvent e, HypixelPlayer p) {
                    new GUICityProject(current).open(p);
                }

                @Override
                public ItemStack.Builder getItem(HypixelPlayer p) {
                    List<Text> lore = GUICityProject.progressLore((SkyBlockPlayer) p, current);
                    lore.add(Text.empty());
                    lore.add(Text.of("<e>Click to view!"));
                    return ItemStacks.of(current.icon(), Text.of("<a>City project: <e>{}", current.name()), lore);
                }
            });
        }
        set(new GUIClickableItem(50) {
            @Override
            public void run(InventoryPreClickEvent e, HypixelPlayer p) {
                new GUIPreviousCityProjects().open(p);
            }

            @Override
            public ItemStack.Builder getItem(HypixelPlayer p) {
                List<CityProject> released = CityProjects.getReleased(System.currentTimeMillis());
                long contributed = released.stream()
                        .filter(project -> CityProjects.getContributions((SkyBlockPlayer) p, project) > 0).count();
                return ItemStacks.item(Material.BOOKSHELF, """
                        <a>Previous Projects
                        <7>The community completed <e>{} <7>project{}
                        <7>in the past.

                        <7>You contributed to <b>{} <7>of those
                        <7>projects!

                        <e>Click to view them!""", released.size(), released.size() == 1 ? "" : "s", contributed);
            }
        });
    }
}
