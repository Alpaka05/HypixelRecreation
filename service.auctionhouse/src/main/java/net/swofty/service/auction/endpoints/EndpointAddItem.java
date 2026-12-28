package net.swofty.service.auction.endpoints;

import com.mongodb.client.model.ReplaceOptions;
import com.mongodb.client.model.Filters;
import net.swofty.commons.skyblock.auctions.AuctionCategories;
import net.swofty.commons.skyblock.auctions.AuctionItem;
import net.swofty.commons.protocol.objects.auctions.AuctionAddItemProtocol;
import net.swofty.service.auction.AuctionActiveDatabase;
import net.swofty.commons.redis.RedisMessageHandler;
import org.bson.Document;

import java.util.UUID;
import net.swofty.commons.redis.RedisMessageContext;

public class EndpointAddItem implements RedisMessageHandler<
        AuctionAddItemProtocol.AuctionAddItemMessage,
        AuctionAddItemProtocol.AuctionAddItemResponse> {

    @Override
    public AuctionAddItemProtocol protocol() {
        return new AuctionAddItemProtocol();
    }

    @Override
    public AuctionAddItemProtocol.AuctionAddItemResponse handle(AuctionAddItemProtocol.AuctionAddItemMessage messageObject, RedisMessageContext context) {
        AuctionItem auctionItem = messageObject.item();
        AuctionCategories category = messageObject.category();
        Document document = auctionItem.toDocument();
        document.put("category", category.name());

        AuctionActiveDatabase.collection.replaceOne(Filters.eq("_id", document.get("_id")), document,
                new ReplaceOptions().upsert(true));

        return new AuctionAddItemProtocol.AuctionAddItemResponse(UUID.fromString((String) document.get("_id")), true, null);
    }
}
