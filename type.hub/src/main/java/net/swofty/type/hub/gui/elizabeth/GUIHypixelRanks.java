package net.swofty.type.hub.gui.elizabeth;

import net.minestom.server.event.inventory.InventoryPreClickEvent;
import net.minestom.server.item.ItemStack;
import net.minestom.server.item.Material;
import net.swofty.type.generic.gui.inventory.ItemStacks;
import net.swofty.type.generic.gui.inventory.item.GUIClickableItem;
import net.swofty.type.generic.user.HypixelPlayer;
import net.swofty.type.generic.user.categories.Rank;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.user.island.IslandVisits;
import net.swofty.type.skyblockgeneric.wardrobe.WardrobeService;

public class GUIHypixelRanks extends GUICommunityShop {
    public GUIHypixelRanks() {
        super(Category.HYPIXEL_RANKS);
    }

    @Override
    protected void showItems(SkyBlockPlayer player) {
        showRank(27, Rank.VIP, "<a>VIP", Material.EMERALD);
        showRank(29, Rank.VIP_PLUS, "<a>VIP<6>+", Material.EMERALD_BLOCK);
        showRank(31, Rank.MVP, "<b>MVP", Material.DIAMOND);
        showRank(33, Rank.MVP_PLUS, "<b>MVP<c>+", Material.DIAMOND_BLOCK);
        showRank(35, Rank.MVP_PLUS_PLUS, "<6>MVP<2>++", Material.GOLD_BLOCK);
    }

    private void showRank(int slot, Rank rank, String title, Material material) {
        set(new GUIClickableItem(slot) {
            @Override
            public void run(InventoryPreClickEvent e, HypixelPlayer p) {
                openStore(p);
            }

            @Override
            public ItemStack.Builder getItem(HypixelPlayer p) {
                return ItemStacks.item(material, title + """

                        <8>Purchase on store.hypixel.net!

                        <e>Click to get link!""");
            }
        });
        String travelScrolls = rank.isEqualOrHigherThan(Rank.MVP_PLUS) ? "\n<7>▸ Epic <5>Travel Scrolls" : "";
        set(slot + 9, ItemStacks.item(Material.BOOK, "<7>View " + title + " <7>Perks" + """

                <7>▸ <a>{} <7>Armor Wardrobe slots
                <7>▸ <a>{} <7>Equipment Wardrobe slots
                <7>▸ <a>{} <7>Loadout slots
                <7>▸ <a>{} <7>guests on your island""" + travelScrolls,
                WardrobeService.rankSlots(rank), WardrobeService.equipmentRankSlots(rank),
                WardrobeService.rankSlots(rank), IslandVisits.getGuestLimit(rank)));
    }
}
