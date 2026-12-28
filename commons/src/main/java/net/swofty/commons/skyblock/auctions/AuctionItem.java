package net.swofty.commons.skyblock.auctions;

import org.jetbrains.annotations.Nullable;
import java.util.Comparator;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;
import lombok.Setter;
import net.swofty.commons.skyblock.item.UnderstandableSkyBlockItem;
import net.swofty.commons.protocol.serializers.AuctionItemSerializer;
import net.swofty.commons.protocol.serializers.UnderstandableSkyBlockItemSerializer;
import org.bson.Document;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
public class AuctionItem {
    private static final long BID_EXTENSION = 2 * 60 * 1000;
    private static final double MINIMUM_RAISE = 1.025;

    private UUID uuid;
    private UUID originator;
    private UnderstandableSkyBlockItem item;
    private long endTime;

    private boolean isBin;
    private Integer startingPrice;

    private List<Bid> bids;

    public AuctionItem() {
        this.bids = new ArrayList<>();
    }

    public AuctionItem(UnderstandableSkyBlockItem item, UUID originator, long endTime, boolean isBin, Long startingPrice) {
        this.uuid = UUID.randomUUID();
        this.originator = originator;
        this.item = item;
        this.endTime = endTime;
        this.isBin = isBin;
        this.startingPrice = Math.toIntExact(startingPrice);

        this.bids = new ArrayList<>();
    }

    @JsonValue
    public String toSerializedString() {
        return new AuctionItemSerializer<>().serialize(this);
    }

    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public static AuctionItem fromSerializedString(String json) {
        return new AuctionItemSerializer<>().deserialize(json);
    }

    public enum BidResult {
        ACCEPTED,
        ENDED,
        TOO_LOW
    }

    /**
     * @param amount what the bidder offers in total, including what they already bid before
     */
    public BidResult placeBid(UUID bidder, long amount, long now) {
        if (now >= endTime || (isBin && !bids.isEmpty())) return BidResult.ENDED;
        if (amount < getMinimumBid()) return BidResult.TOO_LOW;

        List<Bid> newBids = new ArrayList<>(bids);
        newBids.add(new Bid(now, bidder, amount));
        bids = newBids;
        endTime = isBin ? now : Math.max(endTime, now + BID_EXTENSION);
        return BidResult.ACCEPTED;
    }

    public long getMinimumBid() {
        Bid highest = getHighestBid();
        return highest == null ? startingPrice : (long) Math.ceil(highest.value() * MINIMUM_RAISE);
    }

    public @Nullable Bid getHighestBid() {
        return bids.stream().max(Comparator.comparingLong(Bid::value)).orElse(null);
    }

    public long getHighestBidOf(UUID bidder) {
        return bids.stream().filter(bid -> bid.uuid().equals(bidder)).mapToLong(Bid::value).max().orElse(0);
    }

    public Document toDocument() {
        return new Document()
                .append("_id", uuid.toString())
                .append("originator", originator.toString())
                .append("item", new UnderstandableSkyBlockItemSerializer().serialize(item))
                .append("end", endTime)
                .append("bin", isBin)
                .append("starting-price", startingPrice)
                .append("bids", bids.stream().map(Bid::toString).toList());
    }

    public static AuctionItem fromDocument(Document document) {
        AuctionItem item = new AuctionItem();
        item.setUuid(UUID.fromString(document.getString("_id")));
        item.setOriginator(UUID.fromString(document.getString("originator")));
        item.setItem(new UnderstandableSkyBlockItemSerializer().deserialize(document.getString("item")));
        item.setEndTime(document.getLong("end"));
        item.setBin(document.getBoolean("bin"));
        item.setStartingPrice(document.getInteger("starting-price"));
        item.setBids(document.getList("bids", String.class).stream().map(Bid::fromString).toList());
        return item;
    }

    public record Bid(Long timestamp, UUID uuid, Long value) {
        public @NotNull String toString() {
            return timestamp + "," + uuid + "," + value;
        }

        public static Bid fromString(String string) {
            String[] parts = string.split(",");
            return new Bid(Long.parseLong(parts[0]), UUID.fromString(parts[1]), Long.parseLong(parts[2]));
        }
    }
}
