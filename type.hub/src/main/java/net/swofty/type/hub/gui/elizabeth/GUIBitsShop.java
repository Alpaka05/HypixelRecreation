package net.swofty.type.hub.gui.elizabeth;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.minestom.server.event.inventory.InventoryPreClickEvent;
import net.minestom.server.item.ItemStack;
import net.minestom.server.item.Material;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.text.Text;
import net.swofty.type.generic.data.datapoints.DatapointToggles;
import net.swofty.type.generic.gui.inventory.ItemStacks;
import net.swofty.type.generic.gui.inventory.item.GUIClickableItem;
import net.swofty.type.generic.gui.inventory.item.GUIMaterial;
import net.swofty.type.generic.user.HypixelPlayer;
import net.swofty.type.hub.gui.elizabeth.subguis.GUIBitsAbiphone;
import net.swofty.type.hub.gui.elizabeth.subguis.GUIBitsSubCategorys;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.List;

public class GUIBitsShop extends GUICommunityShop {
    private static final int[] ITEM_SLOTS = {19, 20, 23, 24, 25, 28, 29, 30, 31, 33, 37};

    private static final List<CommunityShopItem> ITEMS = List.of(
            new CommunityShopItem(ItemType.GOD_POTION, 1500, 1),
            new CommunityShopItem(ItemType.KISMET_FEATHER, 1350, 1),
            new CommunityShopItem(ItemType.MATRIARCHS_PERFUME, 1200, 1),
            new CommunityShopItem(ItemType.HOLOGRAM, 2000, 1),
            new CommunityShopItem(ItemType.DITTO_BLOB, 600, 1),
            new CommunityShopItem(ItemType.BUILDERS_WAND, 12000, 1),
            new CommunityShopItem(ItemType.BLOCK_ZAPPER, 5000, 1),
            new CommunityShopItem(ItemType.BITS_TALISMAN, 15000, 1),
            new CommunityShopItem(ItemType.SHARD_BITBUG, 5000, 1),
            new CommunityShopItem(ItemType.PORTALIZER, 4800, 1),
            new CommunityShopItem(ItemType.AUTOPET_RULES_2_PACK, 21000, 1)
    );

    public GUIBitsShop() {
        super(Category.BITS_SHOP);
    }

    @Getter
    @RequiredArgsConstructor
    private enum SubCategorys {
        KAT_ITEMS(21, "Kat Items", new GUIMaterial(Material.RED_TULIP), true, """
                <b>Kat Items
                <7>Reduce the amount of time it takes
                <7>to upgrade your pet at <b>Kat</b>.""",
                List.of(
                        new CommunityShopItem(ItemType.KAT_FLOWER, 500, 1),
                        new CommunityShopItem(ItemType.KAT_BOUQUET, 2500, 1)
                )),
        UPGRADE_COMPONENTS(22, "Upgrade Components",
                new GUIMaterial("59358703ab7727df3324336969e81d6f92b7aa79edb966c0be91ab161bad1f01"), false, """
                <c>Upgrade Components
                <7>Upgrade many items in SkyBlock
                <7>through special crafting
                <7>components.""",
                List.of(
                        new CommunityShopItem(ItemType.HEAT_CORE, 3000, 1),
                        new CommunityShopItem(ItemType.HYPER_CATALYST_UPGRADER, 300, 1),
                        new CommunityShopItem(ItemType.ULTIMATE_CARROT_CANDY_UPGRADE, 8000, 1),
                        new CommunityShopItem(ItemType.COLOSSAL_EXPERIENCE_BOTTLE_UPGRADE, 1200, 1),
                        new CommunityShopItem(ItemType.JUMBO_BACKPACK_UPGRADE, 4000, 1),
                        new CommunityShopItem(ItemType.MINION_STORAGE_EXPANDER, 1500, 1)
                )),
        SACKS(32, "Sacks",
                new GUIMaterial("7442c66f4bf9aa4256fa7b49c6367d4658408ec408477879ac8076794402d95b"), false, """
                <5>Sacks
                <7>Obtain sack capacity upgrades as well
                <7>as exclusive bits shop sacks.""",
                List.of(
                        new CommunityShopItem(ItemType.POCKET_SACK_IN_A_SACK, 8000, 1),
                        new CommunityShopItem(ItemType.DUNGEON_SACK, 14000, 1),
                        new CommunityShopItem(ItemType.RUNE_SACK, 14000, 1),
                        new CommunityShopItem(ItemType.FLOWER_SACK, 14000, 1),
                        new CommunityShopItem(ItemType.DWARVEN_SACK, 14000, 1),
                        new CommunityShopItem(ItemType.CRYSTAL_HOLLOWS_SACK, 14000, 1)
                )),
        DYES(38, "Dyes", new GUIMaterial(Material.ORANGE_DYE), false, """
                <a>D<e>y<c>e<d>s
                <7>Dyes are exceedingly exclusive items
                <7>which let you colorize armor pieces.""",
                List.of(
                        new CommunityShopItem(ItemType.PURE_WHITE_DYE, 250000, 1),
                        new CommunityShopItem(ItemType.PURE_BLACK_DYE, 250000, 1)
                )),
        INFERNO_FUEL_BLOCKS(39, "Inferno Fuel",
                new GUIMaterial("28a1884ee3f8a6e66692a91ed763cb78d9f2017706d8b42a9263b417b2d715d2"), false, """
                <9>Inferno Fuel Blocks
                <7>Use fuel blocks when creating
                <6>Inferno <7>minion fuel and level up
                <7>your <c>Chili Pepper <7>collection!""",
                List.of(
                        new CommunityShopItem(ItemType.INFERNO_FUEL_BLOCK, 75, 1),
                        new CommunityShopItem(ItemType.INFERNO_FUEL_BLOCK, 3600, 64)
                )),
        STACKING_ENCHANTS(40, "Stacking Enchants", new GUIMaterial(Material.ENCHANTED_BOOK), false, """
                <9>Stacking Enchants
                <7>Unlock unique <9>enchants </9>to apply
                <7>on your gear.

                <7>Stacking enchants become
                <7>stronger as you use the gear it's
                <7>on.""",
                List.of(
                        new CommunityShopItem(ItemType.EXPERTISE, 4000, 1),
                        new CommunityShopItem(ItemType.COMPACT, 4000, 1),
                        new CommunityShopItem(ItemType.CULTIVATING, 4000, 1),
                        new CommunityShopItem(ItemType.CHAMPION, 4000, 1),
                        new CommunityShopItem(ItemType.HECATOMB, 6000, 1),
                        new CommunityShopItem(ItemType.TOXOPHILITE, 4000, 1)
                )),
        ENRICHMENTS(41, "Enrichments",
                new GUIMaterial("32fa8f38c7b22096619c3a6d6498b405530e48d5d4f91e2aacea578844d5c67"), false, """
                <d>Enrichments
                <7>Add a <d>boost </d>of a stat of your choice
                <7>to your accessories.

                <7>Only one enrichment may be
                <7>applied per item.""",
                List.of(
                        new CommunityShopItem(ItemType.SPEED_ENRICHMENT, 5000, 1),
                        new CommunityShopItem(ItemType.INTELLIGENCE_ENRICHMENT, 5000, 1),
                        new CommunityShopItem(ItemType.CRITICAL_DAMAGE_ENRICHMENT, 5000, 1),
                        new CommunityShopItem(ItemType.CRITICAL_CHANCE_ENRICHMENT, 5000, 1),
                        new CommunityShopItem(ItemType.STRENGTH_ENRICHMENT, 5000, 1),
                        new CommunityShopItem(ItemType.DEFENSE_ENRICHMENT, 5000, 1),
                        new CommunityShopItem(ItemType.HEALTH_ENRICHMENT, 5000, 1),
                        new CommunityShopItem(ItemType.MAGIC_FIND_ENRICHMENT, 5000, 1),
                        new CommunityShopItem(ItemType.FEROCITY_ENRICHMENT, 5000, 1),
                        new CommunityShopItem(ItemType.SEA_CREATURE_CHANCE_ENRICHMENT, 5000, 1),
                        new CommunityShopItem(ItemType.ATTACK_SPEED_ENRICHMENT, 5000, 1),
                        new CommunityShopItem(ItemType.ACCESSORY_ENRICHMENT_SWAPPER, 200, 1)
                )),
        ;

        private final int slot;
        private final String guiName;
        private final GUIMaterial material;
        private final boolean enchanted;
        private final String textBlock;
        private final List<CommunityShopItem> shopItems;

        private ItemStack.Builder buildStack() {
            ItemStack.Builder builder = ItemStacks.of(material, textBlock + "\n\n<e>Click to browse!");
            return enchanted ? ItemStacks.enchanted(builder) : builder;
        }
    }

    @Override
    protected void showItems(SkyBlockPlayer viewer) {
        for (int i = 0; i < ITEM_SLOTS.length; i++) {
            CommunityShopItem item = ITEMS.get(i);
            set(new GUIClickableItem(ITEM_SLOTS[i]) {
                @Override
                public void run(InventoryPreClickEvent e, HypixelPlayer p) {
                    item.click((SkyBlockPlayer) p, new GUIBitsShop());
                }

                @Override
                public ItemStack.Builder getItem(HypixelPlayer p) {
                    return item.display();
                }
            });
        }
        for (SubCategorys category : SubCategorys.values()) {
            set(new GUIClickableItem(category.getSlot()) {
                @Override
                public void run(InventoryPreClickEvent e, HypixelPlayer p) {
                    new GUIBitsSubCategorys(category.getShopItems(), category.getGuiName(), new GUIBitsShop()).open(p);
                }

                @Override
                public ItemStack.Builder getItem(HypixelPlayer p) {
                    return category.buildStack();
                }
            });
        }
        set(new GUIClickableItem(48) {
            @Override
            public void run(InventoryPreClickEvent e, HypixelPlayer p) {
                SkyBlockPlayer player = (SkyBlockPlayer) p;
                player.getToggles().set(DatapointToggles.Toggles.ToggleType.PURCHASE_CONFIRMATION_BITS,
                        !player.getToggles().get(DatapointToggles.Toggles.ToggleType.PURCHASE_CONFIRMATION_BITS));
                new GUIBitsShop().open(player);
            }

            @Override
            public ItemStack.Builder getItem(HypixelPlayer p) {
                SkyBlockPlayer player = (SkyBlockPlayer) p;
                String status;
                if (player.getToggles().get(DatapointToggles.Toggles.ToggleType.PURCHASE_CONFIRMATION_BITS)) {
                    status = "<a>Enabled!";
                } else {
                    status = "<c>OFF";
                }
                return ItemStacks.item(Material.COMPARATOR, """
                        <a>Purchase Confirmation
                        <7>Buying a lot and never
                        <7>second-guess a decision?

                        <7>Confirmations: {}

                        <e>Click to toggle confirm menu!""", Text.of(status));
            }
        });
        set(new GUIClickableItem(34) {
            @Override
            public void run(InventoryPreClickEvent e, HypixelPlayer p) {
                SkyBlockPlayer player = (SkyBlockPlayer) p;
                new GUIBitsAbiphone().open(player);
            }

            @Override
            public ItemStack.Builder getItem(HypixelPlayer p) {
                return ItemStacks.head("785d157db6c9fcc1a5bb24c4590988849933bd355608cae3a6a420660676bc33", """
                        <5>Abiphone Supershop
                        <7>Obtain upgrades and special cases
                        <7>for your Abiphone.

                        <7>Purchase an Abiphone in the <c>Crimson
                        <c>Isle <7>to contact NPCs from afar!

                        <e>Click to browse!""");
            }
        });
    }
}
