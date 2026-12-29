package net.swofty.type.hub.gui.elizabeth;

import lombok.RequiredArgsConstructor;
import net.kyori.adventure.inventory.Book;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.format.TextColor;
import net.minestom.server.event.inventory.InventoryPreClickEvent;
import net.minestom.server.inventory.InventoryType;
import net.minestom.server.item.ItemStack;
import net.minestom.server.item.Material;
import net.swofty.commons.text.Text;
import net.swofty.type.generic.gui.inventory.HypixelInventoryGUI;
import net.swofty.type.generic.gui.inventory.ItemStacks;
import net.swofty.type.generic.gui.inventory.item.GUIClickableItem;
import net.swofty.type.generic.user.HypixelPlayer;
import net.swofty.type.skyblockgeneric.community.CommunityShop;
import net.swofty.type.skyblockgeneric.community.CommunityUpgrade;
import net.swofty.type.skyblockgeneric.community.CommunityUpgrades;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.function.Supplier;

/**
 * The tabs, dividers and footer every page of Elizabeth's shop has in common.
 */
public abstract class GUICommunityShop extends HypixelInventoryGUI {
    protected static final String CANNOT_AFFORD = """
            <c>Cannot afford this!
            <e>Click here to get gems!""";

    private static final Book STORE = Book.builder()
            .addPage(Component.text("Purchase ranks, gems and more on our webstore!")
                    .appendNewline()
                    .appendNewline()
                    .append(Component.text("      "))
                    .append(Component.text("VISIT STORE")
                            .clickEvent(ClickEvent.openUrl("http://bit.ly/4aG54lt"))
                            .color(TextColor.fromHexString("#00AAAA"))))
            .build();

    private final Category selected;

    protected GUICommunityShop(Category selected) {
        super("Community Shop", InventoryType.CHEST_6_ROW);
        this.selected = selected;
    }

    protected abstract void showItems(SkyBlockPlayer player);

    protected static void openStore(HypixelPlayer player) {
        player.openBook(STORE);
    }

    @Override
    public void onOpen(InventoryGUIOpenEvent e) {
        fill(ItemStacks.filler(Material.BLACK_STAINED_GLASS_PANE));
        for (Category category : Category.values()) {
            set(tab(category));
            set(category.slot + 9, ItemStacks.item(category == selected
                    ? Material.LIME_STAINED_GLASS_PANE
                    : Material.GRAY_STAINED_GLASS_PANE, """
                    <8>▲ <7>Categories
                    <8>▼ <7>Items"""));
        }
        set(footer());
        showItems((SkyBlockPlayer) getPlayer());
        updateItemStacks(getInventory(), getPlayer());
    }

    private GUIClickableItem tab(Category category) {
        return new GUIClickableItem(category.slot) {
            @Override
            public void run(InventoryPreClickEvent e, HypixelPlayer p) {
                if (category != selected) category.gui.get().open(p);
            }

            @Override
            public ItemStack.Builder getItem(HypixelPlayer p) {
                SkyBlockPlayer player = (SkyBlockPlayer) p;
                ItemStack.Builder builder = ItemStacks.item(category.material, category.textBlock
                                + (category == selected ? "<a>Currently selected!" : "<e>Click to view!"),
                        underway(player, CommunityUpgrade.Scope.PROFILE, "Nothing going on!"),
                        underway(player, CommunityUpgrade.Scope.ACCOUNT, "None underway!"));
                return category.enchanted ? ItemStacks.enchanted(builder) : builder;
            }
        };
    }

    private static Text underway(SkyBlockPlayer player, CommunityUpgrade.Scope scope, String nothing) {
        CommunityUpgrade upgrade = CommunityUpgrades.getUnderway(player, scope);
        return upgrade == null
                ? Text.of("<8>{}", nothing)
                : Text.of("<a>{}", upgrade.getDisplayName(CommunityUpgrades.getLevel(player, upgrade) + 1));
    }

    private static GUIClickableItem footer() {
        return new GUIClickableItem(49) {
            @Override
            public void run(InventoryPreClickEvent e, HypixelPlayer p) {
                openStore(p);
            }

            @Override
            public ItemStack.Builder getItem(HypixelPlayer p) {
                SkyBlockPlayer player = (SkyBlockPlayer) p;
                return ItemStacks.enchanted(ItemStacks.item(Material.EMERALD, """
                        <a>Community Shop
                        <8>Elizabeth

                        <7>Gems: <a>{:,}
                        <8>Purchase on store.hypixel.net!

                        <7>Bits: <b>{:,}
                        <8>Earn from Booster Cookies!

                        <7>Fame Rank: <e>{}
                        <8>Rank up by spending gems & bits!
                        <e>Click to get link!""", player.getGems(), player.getBits(),
                        CommunityShop.getRank(player).getDisplayName()));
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

    @RequiredArgsConstructor
    protected enum Category {
        CITY_PROJECTS(1, GUICityProjects::new, Material.GOLDEN_HORSE_ARMOR, false, """
                <a>City Projects
                <7>Participate with the whole SkyBlock
                <7>community to upgrade the village
                <7>and more.

                <b>Contribute <7>to various projects to
                <7>obtain unique perks!

                """),
        ACCOUNT_AND_PROFILE_UPGRADES(2, GUIAccountAndProfileUpgrades::new, Material.HOPPER, false, """
                <d>Account & Profile Upgrades
                <7>Upgrade your current profile and your
                <7>SkyBlock account with permanent
                <7>upgrades.

                <7>Profile: {}
                <7>Account: {}

                """),
        BOOSTER_COOKIE(3, GUIBuyBoosterCookies::new, Material.COOKIE, true, """
                <6>Booster Cookie
                <7>Obtain a temporary buff letting
                <7>you earn <b>bits</b>, as well as <d>tons of
                <d>perks<7>.

                """),
        BITS_SHOP(4, GUIBitsShop::new, Material.DIAMOND, true, """
                <b>Bits Shop
                <7>Spend <b>bits </b>on a variety of
                <7>powerful items.

                <7>Earn bits from <6>Booster Cookies</6>.

                """),
        FIRE_SALES(5, GUIFIRESales::new, Material.BLAZE_POWDER, true, """
                <6>♨ <c><l>FIRE </l>Sales <6>♨
                <7>Acquire <6>exclusive <7>cosmetics which are
                <7>only available in <c>limited quantity
                <7>across all of SkyBlock.

                <6><l>UPCOMING SALE</l>
                <c><l>0 </l><7>Fire Sales are starting soon.

                """),
        HYPIXEL_RANKS(7, GUIHypixelRanks::new, Material.EMERALD, true, """
                <e>Hypixel Ranks
                <7>Browse the SkyBlock perks of our
                <e>server-wide <7>ranks such as the
                <6>[MVP<2>++<6>] <7>rank.

                """);

        private final int slot;
        private final Supplier<HypixelInventoryGUI> gui;
        private final Material material;
        private final boolean enchanted;
        private final String textBlock;
    }
}
