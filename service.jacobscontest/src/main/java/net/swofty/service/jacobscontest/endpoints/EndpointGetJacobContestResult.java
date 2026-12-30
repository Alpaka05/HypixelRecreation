package net.swofty.service.jacobscontest.endpoints;

import net.swofty.commons.protocol.RedisProtocol;
import net.swofty.commons.protocol.objects.jacobscontest.GetJacobContestResultProtocol;
import net.swofty.commons.protocol.objects.jacobscontest.GetJacobContestResultProtocol.GetResultMessage;
import net.swofty.commons.protocol.objects.jacobscontest.GetJacobContestResultProtocol.GetResultResponse;
import net.swofty.commons.redis.RedisMessageContext;
import net.swofty.commons.redis.RedisMessageHandler;
import net.swofty.service.jacobscontest.ContestBrackets;
import net.swofty.service.jacobscontest.ContestScoreDatabase;
import org.tinylog.Logger;

public class EndpointGetJacobContestResult implements RedisMessageHandler<GetResultMessage, GetResultResponse> {
    @Override
    public RedisProtocol<GetResultMessage, GetResultResponse> protocol() {
        return new GetJacobContestResultProtocol();
    }

    @Override
    public GetResultResponse handle(GetResultMessage message, RedisMessageContext context) {
        try {
            ContestScoreDatabase.Standing standing = ContestScoreDatabase.standing(message.contest(), message.player(), message.crop());
            if (standing == null) return new GetResultResponse(false, 0, 0, "");
            return new GetResultResponse(true, standing.position(), standing.participants(), ContestBrackets.bracket(standing));
        } catch (Exception e) {
            Logger.error(e, "Failed to read a farming contest result");
            return new GetResultResponse(false, 0, 0, "");
        }
    }
}
