package net.swofty.commons.protocol.objects.election;

import net.swofty.commons.protocol.JacksonSerializer;
import net.swofty.commons.protocol.RedisProtocol;
import net.swofty.commons.protocol.Serializer;

import java.util.UUID;

public class PlaceStonksBidProtocol
        extends RedisProtocol<PlaceStonksBidProtocol.PlaceStonksBidMessage,
        PlaceStonksBidProtocol.PlaceStonksBidResponse> {
    private static final Serializer<PlaceStonksBidMessage> SERIALIZER =
            new JacksonSerializer<>(PlaceStonksBidMessage.class);
    private static final Serializer<PlaceStonksBidResponse> RETURN_SERIALIZER =
            new JacksonSerializer<>(PlaceStonksBidResponse.class);

    @Override
    public Serializer<PlaceStonksBidMessage> getSerializer() {
        return SERIALIZER;
    }

    @Override
    public Serializer<PlaceStonksBidResponse> getReturnSerializer() {
        return RETURN_SERIALIZER;
    }

    public record PlaceStonksBidMessage(long auctionId, UUID profileId, long bid) {}

    public record PlaceStonksBidResponse(boolean success) {}
}
