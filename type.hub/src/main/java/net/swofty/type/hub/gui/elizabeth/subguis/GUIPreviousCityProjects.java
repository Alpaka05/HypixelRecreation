package net.swofty.type.hub.gui.elizabeth.subguis;

import net.minestom.server.event.inventory.InventoryPreClickEvent;
import net.minestom.server.inventory.InventoryType;
import net.minestom.server.item.ItemStack;
import net.minestom.server.item.Material;
import net.swofty.commons.text.Text;
import net.swofty.type.generic.gui.inventory.HypixelInventoryGUI;
import net.swofty.type.generic.gui.inventory.ItemStacks;
import net.swofty.type.generic.gui.inventory.item.GUIClickableItem;
import net.swofty.type.generic.gui.inventory.item.GUIItem;
import net.swofty.type.generic.user.HypixelPlayer;
import net.swofty.type.hub.gui.elizabeth.GUICityProjects;
import net.swofty.type.skyblockgeneric.community.project.CityProject;
import net.swofty.type.skyblockgeneric.community.project.CityProjects;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class GUIPreviousCityProjects extends HypixelInventoryGUI {
    private static final int[] PROJECT_SLOTS = {
            10, 11, 12, 13, 14, 15, 16,
            19, 20, 21, 22, 23, 24, 25,
            28, 29, 30, 31, 32, 33, 34
    };
    private static final DateTimeFormatter RELEASE_DATE = DateTimeFormatter.ofPattern("MMMM yyyy", Locale.ENGLISH)
            .withZone(ZoneOffset.UTC);

    public GUIPreviousCityProjects() {
        super("Previous City Projects", InventoryType.CHEST_5_ROW);
    }

    @Override
    public void onOpen(InventoryGUIOpenEvent e) {
        border(ItemStacks.filler(Material.BLACK_STAINED_GLASS_PANE));
        set(GUIClickableItem.getGoBackItem(40, new GUICityProjects()));

        List<CityProject> released = CityProjects.getReleased(System.currentTimeMillis());
        for (int index = 0; index < Math.min(released.size(), PROJECT_SLOTS.length); index++) {
            set(projectItem(PROJECT_SLOTS[index], released.get(index)));
        }
        updateItemStacks(getInventory(), getPlayer());
    }

    private static GUIItem projectItem(int slot, CityProject project) {
        return new GUIItem(slot) {
            @Override
            public ItemStack.Builder getItem(HypixelPlayer p) {
                List<Text> lore = new ArrayList<>();
                lore.add(Text.of("<8>Released {}", RELEASE_DATE.format(
                        Instant.ofEpochMilli(CityProjects.getProgress(project).releasedAt()))));
                lore.add(Text.empty());
                GUICityProject.addDescription(lore, project);
                lore.addAll(GUICityProject.bonusLore((SkyBlockPlayer) p, project));
                return ItemStacks.of(project.icon(), Text.of("<a>City project: <e>{}", project.name()), lore);
            }
        };
    }

    @Override
    public boolean allowHotkeying() {
        return false;
    }

    @Override
    public void onBottomClick(InventoryPreClickEvent e) {
    }
}
