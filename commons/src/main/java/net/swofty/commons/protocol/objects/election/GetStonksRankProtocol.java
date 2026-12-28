package net.swofty.commons.protocol.objects.election;

import net.swofty.commons.protocol.JacksonSerializer;
import net.swofty.commons.protocol.RedisProtocol;
import net.swofty.commons.protocol.Serializer;

import java.util.UUID;

public class GetStonksRankProtocol
        extends RedisProtocol<GetStonksRankProtocol.GetStonksRankMessage,
        GetStonksRankProtocol.GetStonksRankResponse> {
    private static final Serializer<GetStonksRankMessage> SERIALIZER =
            new JacksonSerializer<>(GetStonksRankMessage.class);
    private static final Serializer<GetStonksRankResponse> RETURN_SERIALIZER =
            new JacksonSerializer<>(GetStonksRankResponse.class);

    @Override
    public Serializer<GetStonksRankMessage> getSerializer() {
        return SERIALIZER;
    }

    @Override
    public Serializer<GetStonksRankResponse> getReturnSerializer() {
        return RETURN_SERIALIZER;
    }

    public record GetStonksRankMessage(long auctionId, UUID profileId) {}

    public record GetStonksRankResponse(boolean success, long rank, long minimumBid) {}
}
