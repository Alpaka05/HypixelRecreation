package net.swofty.type.hub.gui.elizabeth;

import net.kyori.adventure.inventory.Book;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.format.TextColor;
import net.minestom.server.event.inventory.InventoryCloseEvent;
import net.minestom.server.event.inventory.InventoryPreClickEvent;
import net.minestom.server.inventory.Inventory;
import net.minestom.server.inventory.InventoryType;
import net.minestom.server.item.ItemStack;
import net.minestom.server.item.Material;
import net.swofty.commons.StringUtility;
import net.swofty.commons.text.Text;
import net.swofty.type.generic.gui.inventory.HypixelInventoryGUI;
import net.swofty.type.generic.gui.inventory.ItemStacks;
import net.swofty.type.generic.gui.inventory.item.GUIClickableItem;
import net.swofty.type.generic.gui.inventory.item.GUIItem;
import net.swofty.type.generic.user.HypixelPlayer;
import net.swofty.type.skyblockgeneric.accessory.AccessoryBagService;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointAccessoryPowers;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointWardrobe;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.wardrobe.WardrobeService;
import net.swofty.type.skyblockgeneric.wardrobe.WardrobeUpgrade;

public class GUIAccountAndProfileUpgrades extends HypixelInventoryGUI {

    public GUIAccountAndProfileUpgrades() {
        super("Community Shop", InventoryType.CHEST_6_ROW);
    }

    private static final int[] UPGRADE_SLOTS = {29, 30, 31};
    private final int[] categoriesItemsSlots = {
            10, 11, 12, 13, 14, 16
    };
    private final int[] tabSlots = {
            1, 2, 3, 4, 5, 7
    };
    public enum ShopCategorys {
        CITY_PROJECTS(new GUICityProjects(), Material.GOLDEN_HORSE_ARMOR, false, """
                <a>City Projects
                <7>Participate with the whole SkyBlock
                <7>community to upgrade the village
                <7>and more.

                <b>Contribute <7>to various projects to
                <7>obtain unique perks!

                """),
        ACCOUNT_AND_PROFILE_UPGRADES(new GUIAccountAndProfileUpgrades(), Material.HOPPER, false, """
                <d>Account & Profile Upgrades
                <7>Upgrade your current profile and your
                <7>SkyBlock account with permanent
                <7>upgrades.

                <7>Profile: <8>Nothing going on!
                <7>Account: <8>None underway!

                """),
        BOOSTER_COOKIE(new GUIBuyBoosterCookies(), Material.COOKIE, true, """
                <6>Booster Cookie
                <7>Obtain a temporary buff letting
                <7>you earn <b>bits</b>, as well as <d>tons of
                <d>perks<7>.

                """),
        BITS_SHOP(new GUIBitsShop(), Material.DIAMOND, true, """
                <b>Bits Shop
                <7>Spend <b>bits </b>on a variety of
                <7>powerful items.

                <7>Earn bits from <6>Booster Cookies</6>.

                """),
        FIRE_SALES(new GUIFIRESales(), Material.BLAZE_POWDER, true, """
                <6>♨ <c><l>FIRE </l>Sales <6>♨
                <7>Acquire <6>exclusive <7>cosmetics which are
                <7>only available in <c>limited quantity
                <7>across all of SkyBlock.

                <6><l>UPCOMING SALE</l>
                <c><l>0 </l><7>Fire Sales are starting soon.

                """),
        HYPIXEL_RANKS(new GUIHypixelRanks(), Material.EMERALD, true, """
                <e>Hypixel Ranks
                <7>Browse the SkyBlock perks of our
                <e>server-wide <7>ranks such as the
                <6>[MVP<2>++<6>] <7>rank.

                """),
        ;
        public final HypixelInventoryGUI gui;
        private final Material material;
        private final boolean enchanted;
        private final String textBlock;

        ShopCategorys(HypixelInventoryGUI gui, Material material, boolean enchanted, String textBlock) {
            this.gui = gui;
            this.material = material;
            this.enchanted = enchanted;
            this.textBlock = textBlock;
        }

        public ItemStack.Builder buildStack(boolean selected) {
            ItemStack.Builder builder = ItemStacks.item(material,
                    textBlock + (selected ? "<a>Currently selected!" : "<e>Click to view!"));
            return enchanted ? ItemStacks.enchanted(builder) : builder;
        }
    }

    public void onOpen(InventoryGUIOpenEvent e) {
        fill(ItemStacks.filler(Material.BLACK_STAINED_GLASS_PANE));

        ShopCategorys[] allShopCategorys = ShopCategorys.values();
        int index = 0;
        for (int slot : tabSlots) {
            ShopCategorys shopCategorys = allShopCategorys[index];
            set(new GUIClickableItem(slot) {
                @Override
                public void run(InventoryPreClickEvent e, HypixelPlayer p) {
                    if (slot != 2) {
                        shopCategorys.gui.open(p);
                    }
                }
                @Override
                public ItemStack.Builder getItem(HypixelPlayer p) {
                    return shopCategorys.buildStack(slot == 2);
                }
            });
            index++;
        }

        for (int slot : categoriesItemsSlots) {
            set(new GUIItem(slot) {
                public ItemStack.Builder getItem(HypixelPlayer p) {
                    return ItemStacks.item(slot != 11
                            ? Material.GRAY_STAINED_GLASS_PANE
                            : Material.GREEN_STAINED_GLASS_PANE, """
                            <8>▲ <7>Categories
                            <8>▼ <7>Items""");
                }
            });
        }
        set(new GUIClickableItem(32) {
            @Override
            public void run(InventoryPreClickEvent e, HypixelPlayer p) {
                SkyBlockPlayer player = (SkyBlockPlayer) p;
                AccessoryBagService.advanceCommunityUpgrade(player.getAccessoryPowers(), System.currentTimeMillis());
                AccessoryBagService.savePowers(player);
                new GUIAccountAndProfileUpgrades().open(player);
            }

            @Override
            public ItemStack.Builder getItem(HypixelPlayer p) {
                return accessoryBagUpgrade(((SkyBlockPlayer) p).getAccessoryPowers());
            }
        });
        for (WardrobeUpgrade upgrade : WardrobeUpgrade.values()) {
            set(new GUIClickableItem(UPGRADE_SLOTS[upgrade.ordinal()]) {
                @Override
                public void run(InventoryPreClickEvent e, HypixelPlayer p) {
                    clickUpgrade((SkyBlockPlayer) p, upgrade);
                }

                @Override
                public ItemStack.Builder getItem(HypixelPlayer p) {
                    return upgradeItem((SkyBlockPlayer) p, upgrade);
                }
            });
        }
        set(new GUIClickableItem(49) {
            @Override
            public void run(InventoryPreClickEvent e, HypixelPlayer p) {
                p.openBook(Book.builder()
                        .addPage(Component.text("Purchase ranks, gems and more on our webstore!")
                                .appendNewline()
                                .appendNewline()
                                .append(Component.text("      "))
                                .append(Component.text("VISIT STORE").clickEvent(ClickEvent.openUrl("http://bit.ly/4aG54lt")).color(TextColor.fromHexString("#00AAAA"))))
                        .build()
                );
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

                        <7>Fame Rank: <e>
                        <8>Rank up by spending gems & bits!
                        <e>Click to get link!""", player.getGems(), player.getBits()));
            }
        });
        updateItemStacks(getInventory(), getPlayer());
    }

    private static ItemStack.Builder accessoryBagUpgrade(DatapointAccessoryPowers.AccessoryPowers powers) {
        long left = powers.getCommunityUpgradeEnd() - System.currentTimeMillis();
        int slots = powers.getCommunityUpgrades() * AccessoryBagService.SLOTS_PER_UPGRADE;
        Text status;
        if (AccessoryBagService.canStartCommunityUpgrade(powers)) {
            status = Text.of("""
                    <7>Next: <a>+{} slots
                    <7>Cost: <a>Free
                    <7>Duration: <b>{} days

                    <e>Click to start upgrade!""", slots + AccessoryBagService.SLOTS_PER_UPGRADE,
                    AccessoryBagService.communityUpgradeDays(powers));
        } else if (powers.getCommunityUpgradeEnd() == 0) {
            status = Text.of("<a>Maxed out!");
        } else if (left > 0) {
            status = Text.of("<7>Time left: <b>{}", StringUtility.formatTimeLeft(left));
        } else {
            status = Text.of("<e>Click to claim!");
        }
        return ItemStacks.head("961a918c0c49ba8d053e522cb91abc74689367b4d8aa06bfc1ba9154730985ff",
                Text.of("<a>Accessory Bag"), Text.of("""
                        <8>Profile Upgrade

                        <7>Unlock extra slots in your
                        <a>Accessory Bag<7>.

                        <7>Current: <a>+{} slots

                        {}""", slots, status).lines());
    }

    private static void clickUpgrade(SkyBlockPlayer player, WardrobeUpgrade upgrade) {
        DatapointWardrobe.WardrobeData data = WardrobeService.data(player);
        long now = System.currentTimeMillis();
        if (upgrade.isUnderway(data)) {
            if (!upgrade.claim(player, now)) {
                player.sendMessage("<c>This upgrade is still underway!");
                return;
            }
            player.sendMessage("<a>You claimed the <d>{} <a>upgrade!", upgrade.getDisplayName());
        } else if (upgrade.isMaxed(data)) {
            return;
        } else if (data.getUpgrade() != null) {
            player.sendMessage("<c>You already have an account upgrade underway!");
            return;
        } else if (!upgrade.start(player, now)) {
            player.sendMessage("<c>You don't have enough Gems!");
            return;
        } else {
            player.sendMessage("<a>You started the <d>{} <a>upgrade!", upgrade.getDisplayName());
        }
        new GUIAccountAndProfileUpgrades().open(player);
    }

    private static ItemStack.Builder upgradeItem(SkyBlockPlayer player, WardrobeUpgrade upgrade) {
        DatapointWardrobe.WardrobeData data = WardrobeService.data(player);
        int unlocked = upgrade.unlocked(data);
        boolean maxed = upgrade.isMaxed(data);
        String status;
        if (maxed) {
            status = "<a>Maxed out!";
        } else if (upgrade.isUnderway(data)) {
            long remaining = data.getUpgradeFinishesAt() - System.currentTimeMillis();
            status = remaining <= 0 ? "<e>Click to claim!"
                    : "<7>Finishes in: <b>" + StringUtility.formatTimeLeft(remaining);
        } else {
            int cost = upgrade.nextCost(data);
            status = "<7>Cost: <a>" + (cost == 0 ? "FREE!" : cost + " Gems") + "\n<8>Duration: 6d\n\n<e>Click to start upgrade!";
        }
        return ItemStacks.item(switch (upgrade) {
            case ARMOR -> Material.LEATHER_CHESTPLATE;
            case EQUIPMENT -> Material.BLACK_HARNESS;
            case LOADOUT -> Material.BARREL;
        }, """
                <d>{} {}
                <8>Account Upgrade

                <7>Unlocked: <a>+{} slots
                <7>Each tier: <a>+1 slot

                """ + status, upgrade.getDisplayName(),
                StringUtility.getAsRomanNumeral(maxed ? unlocked : unlocked + 1), unlocked);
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
    }
}
