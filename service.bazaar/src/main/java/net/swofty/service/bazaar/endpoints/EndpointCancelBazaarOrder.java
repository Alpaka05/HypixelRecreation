package net.swofty.service.bazaar.endpoints;

import net.swofty.commons.protocol.objects.bazaar.BazaarCancelProtocol;
import net.swofty.commons.protocol.objects.bazaar.BazaarCancelProtocol.CancelMessage;
import net.swofty.commons.protocol.objects.bazaar.BazaarCancelProtocol.CancelResponse;
import net.swofty.service.bazaar.BazaarMarket;
import net.swofty.commons.redis.RedisMessageHandler;
import net.swofty.commons.redis.RedisMessageContext;

public class EndpointCancelBazaarOrder implements RedisMessageHandler<
        CancelMessage, CancelResponse> {

    @Override
    public BazaarCancelProtocol protocol() {
        return new BazaarCancelProtocol();
    }

    @Override
    public CancelResponse handle(CancelMessage msg, RedisMessageContext context) {
        var result = BazaarMarket.get().cancel(msg.orderId(), msg.playerUuid(), msg.profileUuid());
        boolean success = result == BazaarMarket.CancelResult.CANCELLED;
        return new CancelResponse(success, result != BazaarMarket.CancelResult.UNKNOWN, success ? null : "Cancel failed");
    }
}
