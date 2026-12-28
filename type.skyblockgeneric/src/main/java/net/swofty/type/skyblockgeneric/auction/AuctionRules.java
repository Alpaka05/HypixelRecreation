package net.swofty.type.skyblockgeneric.auction;

import lombok.experimental.UtilityClass;
import net.minestom.server.item.Material;
import net.swofty.commons.skyblock.auctions.AuctionCategories;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointUUIDList;
import net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.components.AccessoryComponent;
import net.swofty.type.skyblockgeneric.item.components.AuctionCategoryComponent;
import net.swofty.type.skyblockgeneric.item.components.BowComponent;
import net.swofty.type.skyblockgeneric.item.components.PotionDataComponent;
import net.swofty.type.skyblockgeneric.item.components.StandardItemComponent;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@UtilityClass
public class AuctionRules {
    private static final long MILLISECONDS_PER_COIN = 180_000;
    private static final long CLAIM_TAX_THRESHOLD = 1_000_000;
    private static final double CLAIM_TAX = 0.01;

    public static AuctionCategories getCategory(SkyBlockItem item) {
        if (item.hasComponent(AuctionCategoryComponent.class)) {
            return item.getComponent(AuctionCategoryComponent.class).getCategory();
        }
        if (item.hasComponent(StandardItemComponent.class)) {
            StandardItemComponent.StandardItemType type = item.getComponent(StandardItemComponent.class).getType();
            if (type.isArmor()) return AuctionCategories.ARMOR;
            if (type.isEquipment()) return AuctionCategories.ACCESSORIES;
            if (type == StandardItemComponent.StandardItemType.SWORD || type == StandardItemComponent.StandardItemType.BOW) {
                return AuctionCategories.WEAPONS;
            }
            return AuctionCategories.TOOLS;
        }
        if (item.hasComponent(BowComponent.class)) return AuctionCategories.WEAPONS;
        if (item.hasComponent(AccessoryComponent.class)) return AuctionCategories.ACCESSORIES;
        if (item.hasComponent(PotionDataComponent.class)) return AuctionCategories.CONSUMABLES;
        Material material = item.getMaterial();
        return material.block() != null && material != Material.PLAYER_HEAD ? AuctionCategories.BLOCKS : AuctionCategories.TOOLS;
    }

    public static double getPriceFeeRate(long price, boolean bin) {
        if (!bin) return 0.05;
        if (price < 10_000_000) return 0.01;
        return price <= 100_000_000 ? 0.02 : 0.025;
    }

    public static long getCreationFee(long price, long duration, boolean bin) {
        return (long) (price * getPriceFeeRate(price, bin)) + duration / MILLISECONDS_PER_COIN;
    }

    public static long getProceeds(long soldFor) {
        if (soldFor <= CLAIM_TAX_THRESHOLD) return soldFor;
        return Math.max(CLAIM_TAX_THRESHOLD, (long) (soldFor * (1 - CLAIM_TAX)));
    }

    /**
     * @return false if the player has already claimed that auction
     */
    public static boolean claimOwned(SkyBlockPlayer player, UUID auction) {
        return move(player, auction, SkyBlockDataHandler.Data.AUCTION_ACTIVE_OWNED, SkyBlockDataHandler.Data.AUCTION_INACTIVE_OWNED);
    }

    /**
     * @return false if the player has already claimed that auction
     */
    public static boolean claimBid(SkyBlockPlayer player, UUID auction) {
        return move(player, auction, SkyBlockDataHandler.Data.AUCTION_ACTIVE_BIDS, SkyBlockDataHandler.Data.AUCTION_INACTIVE_BIDS);
    }

    public static void rememberBid(SkyBlockPlayer player, UUID auction) {
        DatapointUUIDList bids = player.getSkyblockDataHandler()
                .get(SkyBlockDataHandler.Data.AUCTION_ACTIVE_BIDS, DatapointUUIDList.class);
        if (bids.getValue().contains(auction)) return;
        List<UUID> changed = new ArrayList<>(bids.getValue());
        changed.add(auction);
        bids.setValue(changed);
    }

    private static synchronized boolean move(SkyBlockPlayer player, UUID auction, SkyBlockDataHandler.Data from,
                                             SkyBlockDataHandler.Data to) {
        DatapointUUIDList active = player.getSkyblockDataHandler().get(from, DatapointUUIDList.class);
        List<UUID> remaining = new ArrayList<>(active.getValue());
        if (!remaining.removeIf(auction::equals)) return false;
        active.setValue(remaining);

        DatapointUUIDList inactive = player.getSkyblockDataHandler().get(to, DatapointUUIDList.class);
        List<UUID> claimed = new ArrayList<>(inactive.getValue());
        claimed.add(auction);
        inactive.setValue(claimed);
        return true;
    }
}
