package net.swofty.type.skyblockgeneric.redis.service;

import net.swofty.commons.protocol.RedisProtocol;
import net.swofty.commons.protocol.objects.bazaar.BazaarTransactionPushProtocol;
import net.swofty.commons.protocol.objects.bazaar.BazaarTransactionPushProtocol.Request;
import net.swofty.commons.protocol.objects.bazaar.BazaarTransactionPushProtocol.Response;
import net.swofty.commons.redis.RedisMessageContext;
import net.swofty.commons.redis.RedisMessageHandler;
import net.swofty.type.skyblockgeneric.SkyBlockGenericLoader;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.json.JSONObject;

import java.util.UUID;

/**
 * The transaction itself waits in the Bazaar service, this only makes the players on this server collect it right away.
 */
public class BazaarTransactionHandler implements RedisMessageHandler<Request, Response> {
    private static final BazaarTransactionPushProtocol PROTOCOL = new BazaarTransactionPushProtocol();

    @Override
    public RedisProtocol<Request, Response> protocol() {
        return PROTOCOL;
    }

    @Override
    public Response handle(Request message, RedisMessageContext context) {
        JSONObject data = new JSONObject(message.transactionJson());
        boolean buyerHandled = collect(data.optString(data.has("owner") ? "owner" : "buyer"));
        boolean sellerHandled = data.has("seller") && collect(data.getString("seller"));
        return new Response(true, buyerHandled, sellerHandled, null, null);
    }

    private boolean collect(String playerId) {
        SkyBlockPlayer player = SkyBlockGenericLoader.getFromUUID(UUID.fromString(playerId));
        if (player == null) return false;
        player.getBazaarConnector().processAllPendingTransactions();
        return true;
    }
}
