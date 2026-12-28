package net.swofty.service.bazaar.endpoints;

import net.swofty.commons.protocol.RedisProtocol;
import net.swofty.commons.protocol.objects.bazaar.BazaarSellProtocol;
import net.swofty.service.bazaar.BazaarMarket;
import net.swofty.service.bazaar.BazaarMarket.LimitOrder;
import net.swofty.commons.redis.RedisMessageHandler;
import org.tinylog.Logger;

import java.time.Instant;
import net.swofty.commons.redis.RedisMessageContext;

public class EndpointBazaarSellOrder implements RedisMessageHandler<
        BazaarSellProtocol.BazaarSellMessage,
        BazaarSellProtocol.BazaarSellResponse> {

    @Override
    public RedisProtocol protocol() {
        return new BazaarSellProtocol();
    }

    @Override
    public BazaarSellProtocol.BazaarSellResponse handle(BazaarSellProtocol.BazaarSellMessage msg, RedisMessageContext context) {

        try {
            String error = BazaarMarket.get().submit(new LimitOrder(
                    msg.orderId(), msg.itemName(), msg.playerUUID(), msg.profileUUID(), LimitOrder.Side.SELL,
                    msg.price(), msg.taxRate(), msg.amount(), Instant.now()
            ), msg.instant(), msg.orderLimit());
            return new BazaarSellProtocol.BazaarSellResponse(error == null, error);
        } catch (Exception e) {
            Logger.error(e, "Failed to submit sell order for {} by {}", msg.itemName(), msg.playerUUID());
            return new BazaarSellProtocol.BazaarSellResponse(false, "Sell order failed");
        }
    }
}
