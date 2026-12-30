package net.swofty.commons.protocol.objects.jacobscontest;

import net.swofty.commons.protocol.JacksonSerializer;
import net.swofty.commons.protocol.RedisProtocol;
import net.swofty.commons.protocol.Serializer;

import java.util.UUID;

public class GetJacobContestResultProtocol extends RedisProtocol<GetJacobContestResultProtocol.GetResultMessage,
    GetJacobContestResultProtocol.GetResultResponse> {
    private static final Serializer<GetResultMessage> SERIALIZER = new JacksonSerializer<>(GetResultMessage.class);
    private static final Serializer<GetResultResponse> RETURN_SERIALIZER = new JacksonSerializer<>(GetResultResponse.class);

    @Override
    public Serializer<GetResultMessage> getSerializer() {
        return SERIALIZER;
    }

    @Override
    public Serializer<GetResultResponse> getReturnSerializer() {
        return RETURN_SERIALIZER;
    }

    public record GetResultMessage(long contest, UUID player, String crop) {}

    /** @param bracket empty if the player reached none */
    public record GetResultResponse(boolean success, long position, long participants, String bracket) {}
}
