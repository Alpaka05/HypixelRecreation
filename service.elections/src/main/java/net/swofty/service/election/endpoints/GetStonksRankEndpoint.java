package net.swofty.service.election.endpoints;

import net.swofty.commons.protocol.RedisProtocol;
import net.swofty.commons.protocol.objects.election.GetStonksRankProtocol;
import net.swofty.commons.redis.RedisMessageContext;
import net.swofty.commons.redis.RedisMessageHandler;
import net.swofty.service.election.StonksAuctionDatabase;
import org.tinylog.Logger;

public class GetStonksRankEndpoint implements RedisMessageHandler
        <GetStonksRankProtocol.GetStonksRankMessage,
                GetStonksRankProtocol.GetStonksRankResponse> {

    @Override
    public RedisProtocol<GetStonksRankProtocol.GetStonksRankMessage,
            GetStonksRankProtocol.GetStonksRankResponse> protocol() {
        return new GetStonksRankProtocol();
    }

    @Override
    public GetStonksRankProtocol.GetStonksRankResponse handle(GetStonksRankProtocol.GetStonksRankMessage message, RedisMessageContext context) {
        try {
            return new GetStonksRankProtocol.GetStonksRankResponse(true,
                    StonksAuctionDatabase.rank(message.auctionId(), message.profileId()),
                    StonksAuctionDatabase.minimumBid(message.auctionId()));
        } catch (Exception e) {
            Logger.error(e, "Failed to look up a Stonks Auction rank");
            return new GetStonksRankProtocol.GetStonksRankResponse(false, 0, 0);
        }
    }
}
