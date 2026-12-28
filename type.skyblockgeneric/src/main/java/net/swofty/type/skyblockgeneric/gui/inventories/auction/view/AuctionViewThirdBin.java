package net.swofty.type.skyblockgeneric.gui.inventories.auction.view;

import net.swofty.type.skyblockgeneric.auction.AuctionRules;
import net.swofty.type.skyblockgeneric.auction.AuctionBidder;
import net.minestom.server.event.inventory.InventoryPreClickEvent;
import net.minestom.server.item.ItemStack;
import net.minestom.server.item.Material;
import net.swofty.commons.skyblock.auctions.AuctionItem;
import net.swofty.commons.text.Text;
import net.swofty.proxyapi.ProxyPlayer;
import net.swofty.type.generic.gui.inventory.ItemStacks;
import net.swofty.type.generic.gui.inventory.item.GUIClickableItem;
import net.swofty.type.generic.gui.inventory.item.GUIItem;
import net.swofty.type.generic.user.HypixelPlayer;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointUUIDList;
import net.swofty.type.skyblockgeneric.data.monogdb.CoopDatabase;
import net.swofty.type.skyblockgeneric.gui.inventories.auction.GUIAuctionViewItem;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;


public class AuctionViewThirdBin implements AuctionView {
    @Override
    public void open(GUIAuctionViewItem gui, AuctionItem item, SkyBlockPlayer player) {
        if (!item.getBids().isEmpty()) {
            if (item.getBids().getFirst().uuid().equals(player.getUuid())) {
                DatapointUUIDList activeBids = player.getSkyblockDataHandler().get(net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler.Data.AUCTION_ACTIVE_BIDS, DatapointUUIDList.class);

                if (activeBids.getValue().contains(item.getUuid())) {
                    gui.set(new GUIClickableItem(31) {
                        @Override
                        public void run(InventoryPreClickEvent e, HypixelPlayer p) {
                            SkyBlockPlayer player = (SkyBlockPlayer) p;
                            player.sendMessage(Text.key("gui_auction.view_third_bin.claiming_item"));
                            if (!AuctionRules.claimBid(player, item.getUuid())) return;
                            player.addAndUpdateItem(item.getItem());

                            player.sendMessage(Text.key("gui_auction.view_third_bin.claimed_item"));
                            player.closeInventory();
                        }

                        @Override
                        public ItemStack.Builder getItem(HypixelPlayer p) {
                            return ItemStacks.item(Material.GOLD_BLOCK, 1,
                                Text.key("gui_auction.view_third_bin.claim_item"),
                                Text.keyLines("gui_auction.view_third_bin.claim_sold.lore",
                                    SkyBlockPlayer.getDisplayName(item.getBids().getFirst().uuid()),
                                    item.getBids().getFirst().value()));
                        }
                    });
                } else {
                    gui.set(new GUIItem(31) {
                        @Override
                        public ItemStack.Builder getItem(HypixelPlayer p) {
                            return ItemStacks.item(Material.BEDROCK, 1,
                                Text.key("gui_auction.view_third_bin.item_sold"),
                                Text.keyLines("gui_auction.view_third_bin.item_sold_claimed.lore",
                                    SkyBlockPlayer.getDisplayName(item.getBids().getFirst().uuid()),
                                    item.getBids().getFirst().value()));
                        }
                    });
                }
                return;
            }

            gui.set(new GUIItem(31) {
                @Override
                public ItemStack.Builder getItem(HypixelPlayer p) {
                    return ItemStacks.item(Material.BEDROCK, 1,
                        Text.key("gui_auction.view_third_bin.item_sold"),
                        Text.keyLines("gui_auction.view_third_bin.item_sold_other.lore",
                            SkyBlockPlayer.getDisplayName(item.getBids().getFirst().uuid()),
                            item.getBids().getFirst().value()));
                }
            });
            return;
        }

        gui.set(new GUIClickableItem(31) {
            @Override
            public void run(InventoryPreClickEvent e, HypixelPlayer p) {
                Thread.startVirtualThread(() -> {
                SkyBlockPlayer player = (SkyBlockPlayer) p;
                if (player.getCoins() < item.getStartingPrice()) {
                    player.sendMessage(Text.key("gui_auction.view_third_bin.not_enough_coins"));
                    return;
                }

                CoopDatabase.Coop originatorCoop = CoopDatabase.getFromMember(item.getOriginator());
                CoopDatabase.Coop purchaserCoop = CoopDatabase.getFromMember(player.getUuid());
                if (originatorCoop != null && purchaserCoop != null && originatorCoop.isSameAs(purchaserCoop)) {
                    player.sendMessage(Text.key("gui_auction.view_third_bin.same_coop"));
                    return;
                }

                player.sendMessage(Text.key("gui_auction.view_third_bin.escrow_message"));
                player.sendMessage(Text.key("gui_auction.view_third_bin.processing"));
                if (AuctionBidder.bid(player, item, item.getStartingPrice()).result() != AuctionItem.BidResult.ACCEPTED) {
                    player.sendMessage(Text.key("gui_auction.view_third_bin.already_sold"));
                    player.sendMessage(Text.key("gui_auction.view_third_bin.returning_escrow"));
                    return;
                }

                player.sendMessage(Text.key("gui_auction.view_third_bin.purchased",
                    Text.literal(new SkyBlockItem(item.getItem()).getDisplayName()),
                    item.getStartingPrice()));

                ProxyPlayer owner = new ProxyPlayer(item.getOriginator());
                if (owner.isOnline().join()) {
                    owner.sendMessage(Text.of("<click:run:'/ahview {0}'>{1}</click>",
                        item.getUuid().toString(),
                        Text.key("gui_auction.view_third_bin.owner_notification",
                            player.getFullDisplayName(),
                            Text.literal(new SkyBlockItem(item.getItem()).getDisplayName()))));
                }
                });
            }

            @Override
            public ItemStack.Builder getItem(HypixelPlayer p) {
                return ItemStacks.item(Material.GOLD_NUGGET, 1,
                    Text.key("gui_auction.view_third_bin.buy_now"),
                    Text.keyLines("gui_auction.view_third_bin.buy_now.lore", item.getStartingPrice()));
            }
        });
    }
}
