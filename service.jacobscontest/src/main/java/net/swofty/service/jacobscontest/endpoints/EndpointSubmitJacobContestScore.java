package net.swofty.service.jacobscontest.endpoints;

import net.swofty.commons.protocol.RedisProtocol;
import net.swofty.commons.protocol.objects.jacobscontest.SubmitJacobContestScoreProtocol;
import net.swofty.commons.protocol.objects.jacobscontest.SubmitJacobContestScoreProtocol.SubmitScoreMessage;
import net.swofty.commons.protocol.objects.jacobscontest.SubmitJacobContestScoreProtocol.SubmitScoreResponse;
import net.swofty.commons.redis.RedisMessageContext;
import net.swofty.commons.redis.RedisMessageHandler;
import net.swofty.service.jacobscontest.ContestScoreDatabase;
import org.tinylog.Logger;

public class EndpointSubmitJacobContestScore implements RedisMessageHandler<SubmitScoreMessage, SubmitScoreResponse> {
    @Override
    public RedisProtocol<SubmitScoreMessage, SubmitScoreResponse> protocol() {
        return new SubmitJacobContestScoreProtocol();
    }

    @Override
    public SubmitScoreResponse handle(SubmitScoreMessage message, RedisMessageContext context) {
        try {
            ContestScoreDatabase.submit(message.contest(), message.player(), message.crop(), message.collected(), message.goated());
            return new SubmitScoreResponse(true);
        } catch (Exception e) {
            Logger.error(e, "Failed to store a farming contest score");
            return new SubmitScoreResponse(false);
        }
    }
}
