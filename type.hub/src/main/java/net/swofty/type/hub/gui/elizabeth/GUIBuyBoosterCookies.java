package net.swofty.type.hub.gui.elizabeth;

import net.minestom.server.event.inventory.InventoryPreClickEvent;
import net.minestom.server.item.ItemStack;
import net.minestom.server.item.Material;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.generic.gui.inventory.ItemStacks;
import net.swofty.type.generic.gui.inventory.item.GUIClickableItem;
import net.swofty.type.generic.user.HypixelPlayer;
import net.swofty.type.skyblockgeneric.community.CommunityShop;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

public class GUIBuyBoosterCookies extends GUICommunityShop {
    private static final int COOKIE_COST = 325;
    private static final String COOKIE_LORE = """


            <6>Booster Cookie <8>x{}
            <7>Consume to gain the <d>Cookie Buff <7>for
            <b>4 <7>days:

            <8>‣ <7>Ability to gain <b>Bits<7>!
            <8>‣ <3>+25☯ <7>on all <3>Wisdom <7>stats
            <8>‣ <b>+10 <7>Magic Find
            <8>‣ <7>Keep <6>coins <7>on death
            <8>‣ <e>Permafly <7>on private islands and gardens
            <8>‣ <7>Quick access to some menus using their
            <7>respective commands:
              <6>/ah<7>, <6>/bazaar<7>, <a>/bank<7>, <6>/accessorybag<7>,
              <f>/anvil <7>and <e>/quiver
            <8>‣ <7>Toggle specific <d>potion effects
            <8>‣ <7>Allows consuming <9>Mixins <7>directly from your inventory

            <6><l>LEGENDARY

            <7>Cost
            <a>{:,} SkyBlock Gems

            <7>You have: <a>{:,} Gems

            """;

    public GUIBuyBoosterCookies() {
        super(Category.BOOSTER_COOKIE);
    }

    @Override
    protected void showItems(SkyBlockPlayer player) {
        set(cookies(29, "<6>Single Cookie", 1));
        set(cookies(31, "<6>Half-Dozen Cookies", 6));
        set(cookies(33, "<6>A Dozen Cookies", 12));
    }

    private static GUIClickableItem cookies(int slot, String name, int amount) {
        int price = amount * COOKIE_COST;
        return new GUIClickableItem(slot) {
            @Override
            public void run(InventoryPreClickEvent e, HypixelPlayer p) {
                SkyBlockPlayer player = (SkyBlockPlayer) p;
                if (!CommunityShop.spendGems(player, price)) {
                    openStore(player);
                    return;
                }
                player.addAndUpdateItem(ItemType.BOOSTER_COOKIE, amount);
                new GUIBuyBoosterCookies().open(player);
            }

            @Override
            public ItemStack.Builder getItem(HypixelPlayer p) {
                int gems = ((SkyBlockPlayer) p).getGems();
                return ItemStacks.enchanted(ItemStacks.item(Material.COOKIE, name + COOKIE_LORE
                        + (gems >= price ? "<e>Click to purchase!" : CANNOT_AFFORD), amount, price, gems));
            }
        };
    }
}
