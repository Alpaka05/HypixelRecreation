package net.swofty.commons.protocol.objects.bazaar;

import net.swofty.commons.protocol.RedisProtocol;

import java.util.Map;

public class BazaarGetPricesProtocol
        extends RedisProtocol<BazaarGetPricesProtocol.BazaarGetPricesMessage, BazaarGetPricesProtocol.BazaarGetPricesResponse> {

    public BazaarGetPricesProtocol() {
        super(BazaarGetPricesMessage.class, BazaarGetPricesResponse.class);
    }

    public record BazaarGetPricesMessage() {}

    public record BazaarGetPricesResponse(Map<String, Prices> prices) {}

    /**
     * @param bestAsk lowest sell offer, 0 without offers
     * @param bestBid highest buy order, 0 without orders
     */
    public record Prices(double bestAsk, double bestBid) {}
}
