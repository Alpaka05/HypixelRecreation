package net.swofty.service.election.endpoints;

import net.swofty.commons.protocol.RedisProtocol;
import net.swofty.commons.protocol.objects.election.PlaceStonksBidProtocol;
import net.swofty.commons.redis.RedisMessageContext;
import net.swofty.commons.redis.RedisMessageHandler;
import net.swofty.service.election.StonksAuctionDatabase;
import org.tinylog.Logger;

public class PlaceStonksBidEndpoint implements RedisMessageHandler
        <PlaceStonksBidProtocol.PlaceStonksBidMessage,
                PlaceStonksBidProtocol.PlaceStonksBidResponse> {

    @Override
    public RedisProtocol<PlaceStonksBidProtocol.PlaceStonksBidMessage,
            PlaceStonksBidProtocol.PlaceStonksBidResponse> protocol() {
        return new PlaceStonksBidProtocol();
    }

    @Override
    public PlaceStonksBidProtocol.PlaceStonksBidResponse handle(PlaceStonksBidProtocol.PlaceStonksBidMessage message, RedisMessageContext context) {
        try {
            StonksAuctionDatabase.placeBid(message.auctionId(), message.profileId(), message.bid());
            return new PlaceStonksBidProtocol.PlaceStonksBidResponse(true);
        } catch (Exception e) {
            Logger.error(e, "Failed to place a Stonks Auction bid");
            return new PlaceStonksBidProtocol.PlaceStonksBidResponse(false);
        }
    }
}
