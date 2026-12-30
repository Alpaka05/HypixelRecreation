package net.swofty.commons.protocol.objects.jacobscontest;

import net.swofty.commons.protocol.JacksonSerializer;
import net.swofty.commons.protocol.RedisProtocol;
import net.swofty.commons.protocol.Serializer;

import java.util.UUID;

public class SubmitJacobContestScoreProtocol extends RedisProtocol<SubmitJacobContestScoreProtocol.SubmitScoreMessage,
    SubmitJacobContestScoreProtocol.SubmitScoreResponse> {
    private static final Serializer<SubmitScoreMessage> SERIALIZER = new JacksonSerializer<>(SubmitScoreMessage.class);
    private static final Serializer<SubmitScoreResponse> RETURN_SERIALIZER = new JacksonSerializer<>(SubmitScoreResponse.class);

    @Override
    public Serializer<SubmitScoreMessage> getSerializer() {
        return SERIALIZER;
    }

    @Override
    public Serializer<SubmitScoreResponse> getReturnSerializer() {
        return RETURN_SERIALIZER;
    }

    /** @param contest counts every contest since the first SkyBlock year */
    public record SubmitScoreMessage(long contest, UUID player, String crop, long collected, boolean goated) {}

    public record SubmitScoreResponse(boolean success) {}
}
