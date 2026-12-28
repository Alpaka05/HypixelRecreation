package net.swofty.type.skyblockgeneric.gui.inventories.auction;

import net.swofty.type.skyblockgeneric.auction.AuctionRules;
import net.minestom.server.event.inventory.InventoryCloseEvent;
import net.minestom.server.event.inventory.InventoryPreClickEvent;
import net.minestom.server.inventory.Inventory;
import net.minestom.server.inventory.InventoryType;
import net.minestom.server.item.ItemStack;
import net.minestom.server.item.Material;
import net.swofty.commons.ServiceType;
import net.swofty.commons.StringUtility;
import net.swofty.commons.protocol.objects.auctions.AuctionAddItemProtocol;
import net.swofty.commons.skyblock.auctions.AuctionItem;
import net.swofty.commons.text.Text;
import net.swofty.proxyapi.ProxyService;
import net.swofty.type.generic.gui.inventory.HypixelInventoryGUI;
import net.swofty.type.generic.gui.inventory.ItemStacks;
import net.swofty.type.generic.gui.inventory.RefreshingGUI;
import net.swofty.type.generic.gui.inventory.item.GUIClickableItem;
import net.swofty.type.generic.gui.inventory.item.GUIQueryItem;
import net.swofty.type.generic.user.HypixelPlayer;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointAuctionEscrow;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointUUIDList;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.updater.NonPlayerItemUpdater;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.ArrayList;
import java.util.List;

public class GUIAuctionCreateItem extends HypixelInventoryGUI implements RefreshingGUI {
    private final HypixelInventoryGUI previousGUI;

    public GUIAuctionCreateItem(HypixelInventoryGUI previousGUI) {
        super(Text.key("gui_auction.create.title"), InventoryType.CHEST_6_ROW);

        this.previousGUI = previousGUI;
    }

    @Override
    public void onOpen(InventoryGUIOpenEvent e) {
        fill(Material.BLACK_STAINED_GLASS_PANE, "");
        set(GUIClickableItem.getGoBackItem(49, previousGUI));

        DatapointAuctionEscrow.AuctionEscrow escrow = ((SkyBlockPlayer) getPlayer()).getSkyblockDataHandler().get(net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler.Data.AUCTION_ESCROW, DatapointAuctionEscrow.class).getValue();
        if (escrow.isBin())
            setTitle(Text.key("gui_auction.create.title_bin"));

        set(new GUIClickableItem(13) {
            @Override
            public ItemStack.Builder getItem(HypixelPlayer p) {
                if (escrow.getItem() == null)
                    return ItemStacks.item(Material.STONE_BUTTON, 1,
                            Text.key("gui_auction.create.select_item"),
                            List.of(Text.key("gui_auction.create.select_item.lore")));

                SkyBlockItem item = escrow.getItem();
                ItemStack itemStack = new NonPlayerItemUpdater(item).getUpdatedItem().build();
                List<Text> lore = new ArrayList<>();

                lore.add(Text.literal(" "));
                lore.add(ItemStacks.nameText(itemStack));
                lore.addAll(ItemStacks.loreText(itemStack));
                lore.add(Text.literal(" "));
                lore.add(Text.key("gui_auction.create.auction_for_item_pickup"));

                return ItemStacks.item(itemStack.material(), itemStack.amount(),
                        Text.key("gui_auction.create.auction_for_item"), lore);
            }

            @Override
            public void run(InventoryPreClickEvent e, HypixelPlayer p) {
                SkyBlockPlayer player = (SkyBlockPlayer) p;
                if (escrow.getItem() == null) return;
                player.addAndUpdateItem(escrow.getItem());
                escrow.setItem(null);

                new GUIAuctionCreateItem(previousGUI).open(player);
            }
        });

        set(new GUIClickableItem(33) {
            @Override
            public void run(InventoryPreClickEvent e, HypixelPlayer p) {
                SkyBlockPlayer player = (SkyBlockPlayer) p;
                new GUIAuctionDuration().open(player);
            }

            @Override
            public ItemStack.Builder getItem(HypixelPlayer p) {
                List<Text> lore = new ArrayList<>();
                if (escrow.isBin()) {
                    lore.addAll(Text.keyLines("gui_auction.create.duration_bin.lore"));
                } else {
                    lore.addAll(Text.keyLines("gui_auction.create.duration_normal.lore"));
                }
                lore.add(Text.literal(" "));
                lore.add(Text.key("gui_auction.create.duration_extra_fee", escrow.getDuration() / 180000));
                lore.add(Text.literal(" "));
                lore.add(Text.key("gui_auction.create.duration_click"));

                return ItemStacks.item(Material.CLOCK, 1,
                        Text.key("gui_auction.create.duration_label", StringUtility.getAuctionSetupFormattedTime(escrow.getDuration())),
                        lore);
            }
        });
        set(new GUIClickableItem(48) {
            @Override
            public void run(InventoryPreClickEvent e, HypixelPlayer p) {
                SkyBlockPlayer player = (SkyBlockPlayer) p;
                escrow.setBin(!escrow.isBin());
                new GUIAuctionCreateItem(previousGUI).open(player);
            }

            @Override
            public ItemStack.Builder getItem(HypixelPlayer p) {
                if (escrow.isBin()) {
                    return ItemStacks.item(Material.POWERED_RAIL, 1,
                            Text.key("gui_auction.create.switch_to_auction"),
                            Text.keyLines("gui_auction.create.switch_to_auction.lore"));
                } else {
                    return ItemStacks.item(Material.GOLD_INGOT, 1,
                            Text.key("gui_auction.create.switch_to_bin"),
                            Text.keyLines("gui_auction.create.switch_to_bin.lore"));
                }
            }
        });
        set(new GUIClickableItem(29) {
            @Override
            public void run(InventoryPreClickEvent e, HypixelPlayer p) {
                SkyBlockPlayer player = (SkyBlockPlayer) p;
                SkyBlockItem escrowed = escrow.getItem();
                if (escrowed == null) return;
                long price = escrow.getPrice();
                long duration = escrow.getDuration();
                boolean bin = escrow.isBin();
                long fee = AuctionRules.getCreationFee(price, duration, bin);
                if (player.getCoins() < fee) {
                    player.sendMessage(Text.key("gui_auction.create.not_enough_coins"));
                    return;
                }
                player.removeCoins(fee);
                escrow.setItem(null);
                player.closeInventory();
                player.sendMessage(Text.key("gui_auction.create.escrow_message"));

                AuctionItem item = new AuctionItem(escrowed.toUnderstandable(), player.getUuid(),
                        duration + System.currentTimeMillis(), bin, price);
                player.sendMessage(Text.key("gui_auction.create.setup_message"));
                new ProxyService(ServiceType.AUCTION_HOUSE).handleRequest(new AuctionAddItemProtocol(),
                                new AuctionAddItemProtocol.AuctionAddItemMessage(item, AuctionRules.getCategory(escrowed)))
                        .whenComplete((response, error) -> {
                            if (error != null) {
                                player.addCoins(fee);
                                player.addAndUpdateItem(escrowed);
                                player.sendMessage(Text.key("gui_auction.create.offline_message"));
                                return;
                            }
                            DatapointUUIDList owned = player.getSkyblockDataHandler()
                                    .get(net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler.Data.AUCTION_ACTIVE_OWNED, DatapointUUIDList.class);
                            owned.setValue(new ArrayList<>(owned.getValue()) {{
                                add(item.getUuid());
                            }});
                            player.getSkyblockDataHandler().get(net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler.Data.AUCTION_ESCROW, DatapointAuctionEscrow.class).clearEscrow();
                            player.sendMessage(Text.key("gui_auction.create.started_message", escrowed.getDisplayNameText()));
                            player.sendMessage(Text.key("gui_auction.create.started_id", item.getUuid().toString()));
                        });
            }

            @Override
            public ItemStack.Builder getItem(HypixelPlayer p) {
                if (escrow.getItem() == null) {
                    return ItemStacks.item(Material.RED_TERRACOTTA, 1,
                            Text.key("gui_auction.create.submit_no_item"),
                            Text.keyLines("gui_auction.create.submit_no_item.lore"));
                } else {
                    return ItemStacks.item(Material.GREEN_TERRACOTTA, 1,
                        Text.key("gui_auction.create.submit_ready", escrow.isBin() ? "Bin " : ""),
                        Text.keyLines("gui_auction.create.submit_ready.lore",
                            escrow.getItem().getDisplayNameText(),
                            StringUtility.getAuctionSetupFormattedTime(escrow.getDuration()),
                            escrow.isBin() ? Text.key("gui_auction.create.price_bin_label") : Text.key("gui_auction.create.price_normal_label"),
                            StringUtility.commaify(escrow.getPrice()),
                            AuctionRules.getCreationFee(escrow.getPrice(), escrow.getDuration(), escrow.isBin())));
                }
            }
        });
        set(new GUIQueryItem(31) {

            @Override
            public HypixelInventoryGUI onQueryFinish(String query, HypixelPlayer player) {
                long val;
                try {
                    val = Long.parseLong(query);
                } catch (NumberFormatException ex) {
                    player.sendMessage(Text.key("gui_auction.create.number_parse_error"));
                    return GUIAuctionCreateItem.this;
                }
                if (val <= 50) {
                    player.sendMessage(Text.key("gui_auction.create.price_too_low"));
                    return GUIAuctionCreateItem.this;
                }
                if (val > Integer.MAX_VALUE) {
                    player.sendMessage(Text.key("gui_auction.create.number_parse_error"));
                    return GUIAuctionCreateItem.this;
                }
                escrow.setPrice(val);

                return GUIAuctionCreateItem.this;
            }

            @Override
            public ItemStack.Builder getItem(HypixelPlayer p) {
                Material material;
                List<Text> lore = new ArrayList<>();
                if (escrow.isBin()) {
                    material = Material.GOLD_INGOT;
                    lore.addAll(Text.keyLines("gui_auction.create.price_bin.lore"));
                } else {
                    material = Material.POWERED_RAIL;
                    lore.addAll(Text.keyLines("gui_auction.create.price_normal.lore"));
                }
                lore.add(Text.literal(" "));
                lore.add(Text.key("gui_auction.create.price_extra_fee",
                        (long) (escrow.getPrice() * AuctionRules.getPriceFeeRate(escrow.getPrice(), escrow.isBin())),
                        AuctionRules.getPriceFeeRate(escrow.getPrice(), escrow.isBin()) * 100));
                lore.add(Text.literal(" "));
                lore.add(Text.key("gui_auction.create.price_click"));

                String priceKey = escrow.isBin() ? "gui_auction.create.price_label_bin" : "gui_auction.create.price_label_normal";
                return ItemStacks.item(material, 1,
                    Text.key(priceKey, StringUtility.commaify(escrow.getPrice())), lore);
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
        ItemStack current = e.getClickedItem();
        SkyBlockItem item = new SkyBlockItem(current);

        if (item.isNA()) return;
        if (item.isAir()) return;

        DatapointAuctionEscrow.AuctionEscrow escrow = ((SkyBlockPlayer) getPlayer()).getSkyblockDataHandler().get(net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler.Data.AUCTION_ESCROW, DatapointAuctionEscrow.class).getValue();

        if (escrow.getItem() != null) {
            ((HypixelPlayer) e.getPlayer()).sendMessage(Text.key("gui_auction.create.already_have_item"));
            return;
        }

        e.setCancelled(true);
        if (item.getAttributeHandler().getSoulBoundData() != null) {
            ((HypixelPlayer) e.getPlayer()).sendMessage(Text.key("gui_auction.create.soulbound"));
            return;
        }
        escrow.setItem(item);
        e.getPlayer().getInventory().setItemStack(e.getSlot(), ItemStack.AIR);
        new GUIAuctionCreateItem(previousGUI).open(getPlayer());
    }

    @Override
    public void refreshItems(HypixelPlayer player) {
        new ProxyService(ServiceType.AUCTION_HOUSE).isOnline().thenAccept(online -> {
            if (!online) {
                player.sendMessage(Text.key("gui_auction.create.offline_message"));
                player.closeInventory();
            }
        });
    }

    @Override
    public int refreshRate() {
        return 10;
    }
}
