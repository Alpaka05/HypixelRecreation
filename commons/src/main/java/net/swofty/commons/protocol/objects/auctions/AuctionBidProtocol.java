package net.swofty.commons.protocol.objects.auctions;

import net.swofty.commons.protocol.RedisProtocol;
import net.swofty.commons.skyblock.auctions.AuctionItem;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public class AuctionBidProtocol
        extends RedisProtocol<AuctionBidProtocol.AuctionBidMessage, AuctionBidProtocol.AuctionBidResponse> {

    public AuctionBidProtocol() {
        super(AuctionBidMessage.class, AuctionBidResponse.class);
    }

    public record AuctionBidMessage(UUID auction, UUID bidder, long amount) {}

    /**
     * @param item the auction after the bid, null if it does not exist
     */
    public record AuctionBidResponse(AuctionItem.BidResult result, @Nullable AuctionItem item) {}
}
