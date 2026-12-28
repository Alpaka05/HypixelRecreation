package net.swofty.service.auction.endpoints;

import net.swofty.commons.skyblock.auctions.AuctionCategories;
import net.swofty.commons.skyblock.auctions.AuctionsFilter;
import net.swofty.commons.skyblock.auctions.AuctionsSorting;
import net.swofty.commons.protocol.objects.auctions.AuctionFetchItemsProtocol;
import net.swofty.service.auction.AuctionService;
import net.swofty.commons.redis.RedisMessageHandler;
import net.swofty.commons.skyblock.auctions.AuctionItem;
import org.bson.Document;

import java.util.ArrayList;
import java.util.List;
import net.swofty.commons.redis.RedisMessageContext;

public class EndpointFetchItems implements RedisMessageHandler<
        AuctionFetchItemsProtocol.AuctionFetchItemsMessage,
        AuctionFetchItemsProtocol.AuctionFetchItemsResponse> {

    @Override
    public AuctionFetchItemsProtocol protocol() {
        return new AuctionFetchItemsProtocol();
    }

    @Override
    public AuctionFetchItemsProtocol.AuctionFetchItemsResponse handle(AuctionFetchItemsProtocol.AuctionFetchItemsMessage messageObject, RedisMessageContext context) {
        AuctionsSorting sorting = messageObject.sorting();
        AuctionsFilter filter = messageObject.filter();
        AuctionCategories category = messageObject.category();

        List<Document> results = new ArrayList<>(AuctionService.cacheService.getAuctions(category.toString(), filter));

        if (results.isEmpty()) {
            return new AuctionFetchItemsProtocol.AuctionFetchItemsResponse(new ArrayList<>(), true, null);
        }

        // Sort according to sorting
        switch (sorting) {
            case HIGHEST_BID:
                results.sort((o1, o2) -> {
                    return Long.compare(price(o2), price(o1));
                });
                break;
            case LOWEST_BID:
                results.sort((o1, o2) -> {
                    return Long.compare(price(o1), price(o2));
                });
                break;
            case ENDING_SOON:
                results.sort((o1, o2) -> {
                    long time1 = o1.getLong("end");
                    long time2 = o2.getLong("end");
                    return Long.compare(time1, time2);
                });
                break;
            case MOST_BIDS:
                results.sort((o1, o2) -> {
                    int bids1 = o1.getList("bids", String.class).size();
                    int bids2 = o2.getList("bids", String.class).size();
                    return Integer.compare(bids2, bids1);
                });
                break;
        }

        List<AuctionItem> items = new ArrayList<>(results.size());
        for (Document document : results) {
            try {
                items.add(AuctionItem.fromDocument(document));
            } catch (Exception e) {
                System.err.println("Skipping unreadable auction _id=" + document.get("_id") + " in category " + category);
                e.printStackTrace();
            }
        }
        return new AuctionFetchItemsProtocol.AuctionFetchItemsResponse(items, true, null);
    }

    private static long price(Document document) {
        return document.getList("bids", String.class).stream()
                .mapToLong(bid -> AuctionItem.Bid.fromString(bid).value())
                .max().orElse(document.getInteger("starting-price"));
    }
}
