package net.swofty.type.skyblockgeneric.gui.inventories.auction.view;

import net.swofty.commons.protocol.objects.auctions.AuctionBidProtocol.AuctionBidResponse;
import net.swofty.type.skyblockgeneric.auction.AuctionRules;
import net.swofty.type.skyblockgeneric.auction.AuctionBidder;
import net.minestom.server.event.inventory.InventoryPreClickEvent;
import net.minestom.server.item.ItemStack;
import net.minestom.server.item.Material;
import net.swofty.commons.StringUtility;
import net.swofty.commons.skyblock.auctions.AuctionItem;
import net.swofty.commons.text.Text;
import net.swofty.proxyapi.ProxyPlayer;
import net.swofty.proxyapi.ProxyPlayerSet;
import net.swofty.type.generic.gui.inventory.HypixelInventoryGUI;
import net.swofty.type.generic.gui.inventory.ItemStacks;
import net.swofty.type.generic.gui.inventory.item.GUIClickableItem;
import net.swofty.type.generic.gui.inventory.item.GUIItem;
import net.swofty.type.generic.gui.inventory.item.GUIQueryItem;
import net.swofty.type.generic.user.HypixelPlayer;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointUUIDList;
import net.swofty.type.skyblockgeneric.data.monogdb.CoopDatabase;
import net.swofty.type.skyblockgeneric.gui.inventories.auction.GUIAuctionViewItem;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.*;

public class AuctionViewThirdNormal implements AuctionView {
    @Override
    public void open(GUIAuctionViewItem gui, AuctionItem item, SkyBlockPlayer player) {
        gui.minimumBidAmount = item.getMinimumBid();
        if (gui.bidAmount == 0) gui.bidAmount = gui.minimumBidAmount;

        gui.set(new GUIItem(33) {
            @Override
            public ItemStack.Builder getItem(HypixelPlayer p) {
                List<Text> lore = new ArrayList<>();
                lore.add(Text.key("gui_auction.view_third_normal.bid_history_total", item.getBids().size()));

                List<AuctionItem.Bid> bids = new ArrayList<>(item.getBids());
                bids.sort(Comparator.comparingLong(AuctionItem.Bid::value).reversed());

                for (int i = 0; i < 10; i++) {
                    if (i >= bids.size())
                        break;
                    AuctionItem.Bid bid = bids.get(i);

                    lore.add(Text.key("gui_auction.view_third_normal.bid_separator"));
                    lore.add(Text.key("gui_auction.view_third_normal.bid_value", bid.value()));
                    lore.add(Text.key("gui_auction.view_third_normal.bid_by", SkyBlockPlayer.getDisplayName(bid.uuid())));
                    lore.add(Text.of("<b>{}", StringUtility.formatTimeAsAgo(bid.timestamp())));
                }

                return ItemStacks.item(Material.FILLED_MAP, 1,
                        Text.key("gui_auction.view_third_normal.bid_history"), lore);
            }
        });

        if (System.currentTimeMillis() > item.getEndTime()) {
            DatapointUUIDList activeBids = player.getSkyblockDataHandler().get(net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler.Data.AUCTION_ACTIVE_BIDS, DatapointUUIDList.class);

            AuctionItem.Bid winningBid = item.getBids().stream().max(Comparator.comparingLong(AuctionItem.Bid::value)).orElse(null);
            AuctionItem.Bid highestBidMadeByPlayer = item.getBids().stream().filter(bid -> bid.uuid().equals(player.getUuid())).max(Comparator.comparingLong(AuctionItem.Bid::value)).orElse(null);
            if (winningBid == null || !winningBid.uuid().equals(player.getUuid())) {
                if (activeBids.getValue().contains(item.getUuid())) {
                    gui.set(new GUIClickableItem(29) {
                        @Override
                        public void run(InventoryPreClickEvent e, HypixelPlayer p) {
                            SkyBlockPlayer player = (SkyBlockPlayer) p;
                            player.sendMessage(Text.key("gui_auction.view_third_normal.claiming_bid_coins"));
                            if (!AuctionRules.claimBid(player, item.getUuid())) return;
                            player.addCoins(highestBidMadeByPlayer.value());

                            player.sendMessage(Text.key("gui_auction.view_third_normal.coins_returned", highestBidMadeByPlayer.value()));
                            player.closeInventory();
                        }

                        @Override
                        public ItemStack.Builder getItem(HypixelPlayer p) {
                            return ItemStacks.item(Material.BARRIER, 1,
                                Text.key("gui_auction.view_third_normal.auction_ended_lost"),
                                Text.keyLines("gui_auction.view_third_normal.auction_ended_lost_claim.lore",
                                    highestBidMadeByPlayer.value()));
                        }
                    });
                } else {
                    gui.set(new GUIItem(29) {
                        @Override
                        public ItemStack.Builder getItem(HypixelPlayer p) {
                            return ItemStacks.item(Material.BARRIER, 1,
                                    Text.key("gui_auction.view_third_normal.auction_ended_lost"),
                                    Text.keyLines("gui_auction.view_third_normal.auction_ended_lost_no_claim.lore"));
                        }
                    });
                }
            } else {
                if (activeBids.getValue().contains(item.getUuid())) {
                    gui.set(new GUIClickableItem(29) {
                        @Override
                        public void run(InventoryPreClickEvent e, HypixelPlayer p) {
                            SkyBlockPlayer player = (SkyBlockPlayer) p;
                            player.sendMessage(Text.key("gui_auction.view_third_normal.claiming_item"));
                            if (!AuctionRules.claimBid(player, item.getUuid())) return;
                            player.addAndUpdateItem(item.getItem());

                            player.sendMessage(Text.key("gui_auction.view_third_normal.claimed_item"));
                            player.closeInventory();
                        }

                        @Override
                        public ItemStack.Builder getItem(HypixelPlayer p) {
                            return ItemStacks.item(Material.EMERALD, 1,
                                    Text.key("gui_auction.view_third_normal.auction_ended_won"),
                                    Text.keyLines("gui_auction.view_third_normal.auction_ended_won_claim.lore"));
                        }
                    });
                } else {
                    gui.set(new GUIItem(29) {
                        @Override
                        public ItemStack.Builder getItem(HypixelPlayer p) {
                            return ItemStacks.item(Material.EMERALD, 1,
                                    Text.key("gui_auction.view_third_normal.auction_ended_won"),
                                    Text.keyLines("gui_auction.view_third_normal.auction_ended_won_claimed.lore"));
                        }
                    });
                }
            }
            return;
        }

        gui.set(new GUIQueryItem(31) {
            @Override
            public HypixelInventoryGUI onQueryFinish(String query, HypixelPlayer player) {
                long val;
                try {
                    val = Long.parseLong(query);
                } catch (NumberFormatException ex) {
                    player.sendMessage(Text.key("gui_auction.view_third_normal.number_parse_error"));
                    return gui;
                }
                if (val < gui.minimumBidAmount) {
                    player.sendMessage(Text.key("gui_auction.view_third_normal.bid_too_low", gui.minimumBidAmount));
                    return gui;
                }

                gui.bidAmount = val;

                return gui;
            }

            @Override
            public ItemStack.Builder getItem(HypixelPlayer p) {
                return ItemStacks.item(Material.GOLD_INGOT, 1,
                    Text.key("gui_auction.view_third_normal.bid_amount", gui.bidAmount),
                    Text.keyLines("gui_auction.view_third_normal.bid_amount.lore", gui.minimumBidAmount, gui.bidAmount));
            }
        });
        gui.set(new GUIClickableItem(29) {
            @Override
            public void run(InventoryPreClickEvent e, HypixelPlayer p) {
                SkyBlockPlayer player = (SkyBlockPlayer) p;
                if (gui.bidAmount < gui.minimumBidAmount) {
                    player.sendMessage(Text.key("gui_auction.view_third_normal.bid_too_low", gui.minimumBidAmount));
                    return;
                }

                if (player.getCoins() < gui.bidAmount - item.getHighestBidOf(player.getUuid())) {
                    player.sendMessage(Text.key("gui_auction.view_third_normal.not_enough_coins"));
                    return;
                }

                UUID topBidder = item.getBids().stream().max(Comparator.comparingLong(AuctionItem.Bid::value)).map(AuctionItem.Bid::uuid).orElse(null);
                if (topBidder != null && topBidder.equals(player.getUuid())) {
                    player.sendMessage(Text.key("gui_auction.view_third_normal.already_top_bid"));
                    return;
                }

                player.closeInventory();
                long amount = gui.bidAmount;
                Thread.startVirtualThread(() -> {
                    CoopDatabase.Coop originatorCoop = CoopDatabase.getFromMember(item.getOriginator());
                    CoopDatabase.Coop purchaserCoop = CoopDatabase.getFromMember(player.getUuid());
                    if (originatorCoop != null && purchaserCoop != null && originatorCoop.isSameAs(purchaserCoop)) {
                        player.sendMessage(Text.key("gui_auction.view_third_normal.same_coop"));
                        return;
                    }

                    player.sendMessage(Text.key("gui_auction.view_third_normal.escrow_message"));
                    player.sendMessage(Text.key("gui_auction.view_third_normal.processing_bid"));
                    AuctionBidResponse response = AuctionBidder.bid(player, item, amount);
                    if (response.result() != AuctionItem.BidResult.ACCEPTED) {
                        player.sendMessage(Text.key(response.result() == AuctionItem.BidResult.TOO_LOW
                                ? "gui_auction.view_third_normal.bid_changed" : "gui_auction.view_third_normal.auction_ended_error"));
                        player.sendMessage(Text.key("gui_auction.view_third_normal.returning_escrow"));
                        return;
                    }
                    AuctionItem item = response.item();

                    player.sendMessage(Text.key("gui_auction.view_third_normal.bid_placed", amount));
                    new GUIAuctionViewItem(gui.auctionID, gui.previousGUI).open(player);

                    List<UUID> alertsSentOutTo = new ArrayList<>();
                    new ProxyPlayerSet(item.getBids().stream().map(AuctionItem.Bid::uuid).toList()).asProxyPlayers().forEach(proxyPlayer -> {
                        if (proxyPlayer.isOnline().join()) {
                            long playersBid = item.getBids().stream().filter(bid -> bid.uuid().equals(proxyPlayer.uuid())).mapToLong(AuctionItem.Bid::value).max().orElse(0);

                            if (playersBid < amount && !alertsSentOutTo.contains(proxyPlayer.uuid())) {
                                alertsSentOutTo.add(proxyPlayer.uuid());
                                proxyPlayer.sendMessage(Text.of("<click:run:'/ahview {0}'>{1}</click>",
                                    gui.auctionID.toString(),
                                    Text.key("gui_auction.view_third_normal.outbid_notification",
                                        player.getFullDisplayName(),
                                        amount - playersBid,
                                        Text.literal(new SkyBlockItem(item.getItem()).getDisplayName()))));
                            }
                        }
                    });

                    ProxyPlayer auctionOwner = new ProxyPlayer(item.getOriginator());
                    if (auctionOwner.isOnline().join()) {
                        auctionOwner.sendMessage(Text.of("<click:run:'/ahview {0}'>{1}</click>",
                            gui.auctionID.toString(),
                            Text.key("gui_auction.view_third_normal.owner_bid_notification",
                                player.getFullDisplayName(),
                                amount,
                                Text.literal(new SkyBlockItem(item.getItem()).getDisplayName()))));
                    }
                });
            }

            @Override
            public ItemStack.Builder getItem(HypixelPlayer p) {
                return ItemStacks.item(Material.GOLD_NUGGET, 1,
                    Text.key("gui_auction.view_third_normal.submit_bid"),
                    Text.keyLines("gui_auction.view_third_normal.submit_bid.lore", gui.bidAmount));
            }
        });
    }
}
