package net.swofty.service.auction.endpoints;

import com.mongodb.client.model.Filters;
import net.swofty.commons.protocol.objects.auctions.AuctionBidProtocol;
import net.swofty.commons.protocol.objects.auctions.AuctionBidProtocol.AuctionBidMessage;
import net.swofty.commons.protocol.objects.auctions.AuctionBidProtocol.AuctionBidResponse;
import net.swofty.commons.redis.RedisMessageContext;
import net.swofty.commons.redis.RedisMessageHandler;
import net.swofty.commons.skyblock.auctions.AuctionItem;
import net.swofty.commons.skyblock.auctions.AuctionItem.BidResult;
import net.swofty.service.auction.AuctionActiveDatabase;
import org.bson.Document;

public class EndpointBid implements RedisMessageHandler<AuctionBidMessage, AuctionBidResponse> {
    private static final Object BID_LOCK = new Object();

    @Override
    public AuctionBidProtocol protocol() {
        return new AuctionBidProtocol();
    }

    @Override
    public AuctionBidResponse handle(AuctionBidMessage message, RedisMessageContext context) {
        var query = Filters.eq("_id", message.auction().toString());
        synchronized (BID_LOCK) {
            Document document = AuctionActiveDatabase.collection.find(query).first();
            if (document == null) return new AuctionBidResponse(BidResult.ENDED, null);

            AuctionItem item = AuctionItem.fromDocument(document);
            BidResult result = item.placeBid(message.bidder(), message.amount(), System.currentTimeMillis());
            if (result == BidResult.ACCEPTED) {
                Document updated = item.toDocument();
                updated.put("category", document.getString("category"));
                AuctionActiveDatabase.collection.replaceOne(query, updated);
            }
            return new AuctionBidResponse(result, item);
        }
    }
}
