package net.swofty.service.bazaar.endpoints;

import net.swofty.commons.protocol.objects.bazaar.BazaarGetPricesProtocol;
import net.swofty.commons.protocol.objects.bazaar.BazaarGetPricesProtocol.BazaarGetPricesMessage;
import net.swofty.commons.protocol.objects.bazaar.BazaarGetPricesProtocol.BazaarGetPricesResponse;
import net.swofty.commons.redis.RedisMessageContext;
import net.swofty.commons.redis.RedisMessageHandler;
import net.swofty.service.bazaar.BazaarMarket;

public class EndpointGetBazaarPrices implements RedisMessageHandler<BazaarGetPricesMessage, BazaarGetPricesResponse> {

    @Override
    public BazaarGetPricesProtocol protocol() {
        return new BazaarGetPricesProtocol();
    }

    @Override
    public BazaarGetPricesResponse handle(BazaarGetPricesMessage message, RedisMessageContext context) {
        return new BazaarGetPricesResponse(BazaarMarket.get().getPrices());
    }
}
