package net.swofty.type.skyblockgeneric.auction;

import lombok.experimental.UtilityClass;
import net.swofty.commons.ServiceType;
import net.swofty.commons.protocol.objects.auctions.AuctionBidProtocol;
import net.swofty.commons.protocol.objects.auctions.AuctionBidProtocol.AuctionBidMessage;
import net.swofty.commons.protocol.objects.auctions.AuctionBidProtocol.AuctionBidResponse;
import net.swofty.commons.protocol.objects.auctions.AuctionFetchItemProtocol;
import net.swofty.commons.protocol.objects.auctions.AuctionFetchItemProtocol.AuctionFetchItemMessage;
import net.swofty.commons.skyblock.auctions.AuctionItem;
import net.swofty.commons.skyblock.auctions.AuctionItem.BidResult;
import net.swofty.proxyapi.ProxyService;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.tinylog.Logger;

@UtilityClass
public class AuctionBidder {

    /**
     * Takes the coins the player still has to add for that bid and returns them if the bid is not accepted. Blocks until
     * the auction house has answered.
     */
    public static AuctionBidResponse bid(SkyBlockPlayer player, AuctionItem item, long amount) {
        long additional = amount - item.getHighestBidOf(player.getUuid());
        player.removeCoins(additional);
        AuctionBidResponse response = place(player, item, amount);
        if (response.result() == BidResult.ACCEPTED) {
            AuctionRules.rememberBid(player, item.getUuid());
        } else {
            player.addCoins(additional);
        }
        return response;
    }

    private static AuctionBidResponse place(SkyBlockPlayer player, AuctionItem item, long amount) {
        ProxyService service = new ProxyService(ServiceType.AUCTION_HOUSE);
        try {
            return service.handleRequest(new AuctionBidProtocol(),
                    new AuctionBidMessage(item.getUuid(), player.getUuid(), amount)).join();
        } catch (Exception exception) {
            Logger.error(exception, "No answer to the bid of {} on {}", player.getUsername(), item.getUuid());
        }
        try {
            AuctionItem current = service.handleRequest(new AuctionFetchItemProtocol(),
                    new AuctionFetchItemMessage(item.getUuid())).join().item();
            boolean arrived = current.getHighestBidOf(player.getUuid()) == amount;
            return new AuctionBidResponse(arrived ? BidResult.ACCEPTED : BidResult.ENDED, current);
        } catch (Exception exception) {
            return new AuctionBidResponse(BidResult.ENDED, null);
        }
    }
}
