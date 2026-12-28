package net.swofty.service.bazaar.endpoints;

import net.swofty.commons.protocol.objects.bazaar.BazaarGetPendingOrdersProtocol;
import net.swofty.commons.protocol.objects.bazaar.BazaarGetPendingOrdersProtocol.PendingOrder;
import net.swofty.commons.redis.RedisMessageHandler;
import net.swofty.service.bazaar.BazaarMarket;

import java.util.List;
import net.swofty.commons.redis.RedisMessageContext;

public class EndpointGetPendingOrders implements RedisMessageHandler<
        BazaarGetPendingOrdersProtocol.BazaarGetPendingOrdersMessage,
        BazaarGetPendingOrdersProtocol.BazaarGetPendingOrdersResponse> {

    @Override
    public BazaarGetPendingOrdersProtocol protocol() {
        return new BazaarGetPendingOrdersProtocol();
    }

    @Override
    public BazaarGetPendingOrdersProtocol.BazaarGetPendingOrdersResponse handle(BazaarGetPendingOrdersProtocol.BazaarGetPendingOrdersMessage msg, RedisMessageContext context) {

        List<PendingOrder> out = BazaarMarket.get().getOrders(msg.playerUUID(), msg.profileUUID()).stream()
                .map(order -> new PendingOrder(order.orderId, order.itemName, order.side.name(), order.originalPrice,
                        order.remaining, order.profileUuid))
                .toList();

        return new BazaarGetPendingOrdersProtocol.BazaarGetPendingOrdersResponse(out, true, null);
    }
}
