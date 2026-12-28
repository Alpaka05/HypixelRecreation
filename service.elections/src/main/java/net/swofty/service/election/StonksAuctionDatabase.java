package net.swofty.service.election;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Sorts;
import com.mongodb.client.model.UpdateOptions;
import com.mongodb.client.model.Updates;
import org.bson.Document;

import java.util.UUID;

/** Every bid of every Stonks Auction. A profile keeps one bid per auction, which only ever grows. */
public final class StonksAuctionDatabase {
    private static final int LAST_RANK_WITH_A_CUTOFF = 5_000;
    private static final long MINIMUM_BID = 2_000_000;

    private StonksAuctionDatabase() {
    }

    private static MongoCollection<Document> bids() {
        return ElectionDatabase.database.getCollection("stonks-auction-bids");
    }

    public static void placeBid(long auctionId, UUID profileId, long bid) {
        bids().updateOne(Filters.eq("_id", id(auctionId, profileId)),
                Updates.combine(Updates.set("auction", auctionId), Updates.max("bid", bid)),
                new UpdateOptions().upsert(true));
    }

    /** The place of a bid from 1 up, 0 without one. */
    public static long rank(long auctionId, UUID profileId) {
        Document own = bids().find(Filters.eq("_id", id(auctionId, profileId))).first();
        if (own == null) return 0;
        return bids().countDocuments(Filters.and(Filters.eq("auction", auctionId), Filters.gt("bid", own.getLong("bid")))) + 1;
    }

    /** Two million coins, or what the last place with a cutoff bids if that is more. */
    public static long minimumBid(long auctionId) {
        Document last = bids().find(Filters.eq("auction", auctionId)).sort(Sorts.descending("bid"))
                .skip(LAST_RANK_WITH_A_CUTOFF - 1).limit(1).first();
        return last == null ? MINIMUM_BID : Math.max(MINIMUM_BID, last.getLong("bid"));
    }

    private static String id(long auctionId, UUID profileId) {
        return auctionId + ":" + profileId;
    }
}
