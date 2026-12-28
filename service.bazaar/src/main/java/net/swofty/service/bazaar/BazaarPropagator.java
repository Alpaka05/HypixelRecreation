package net.swofty.service.bazaar;

import net.swofty.commons.protocol.objects.bazaar.BazaarTransactionPushProtocol;
import net.swofty.commons.redis.RedisClient;
import net.swofty.commons.skyblock.bazaar.BazaarTransaction;
import net.swofty.commons.skyblock.bazaar.OrderExpiredBazaarTransaction;
import net.swofty.commons.skyblock.bazaar.SuccessfulBazaarTransaction;
import org.tinylog.Logger;

public class BazaarPropagator {
    private static final BazaarTransactionPushProtocol PROTOCOL = new BazaarTransactionPushProtocol();

    /**
     * Stores the transaction for everyone it concerns, then tells the servers to collect it for players who are online.
     */
    public void propagate(BazaarTransaction transaction) {
        switch (transaction) {
            case SuccessfulBazaarTransaction success -> {
                PendingTransactionsDatabase.storePendingTransaction(success.buyer(), success.buyerProfile(), success);
                PendingTransactionsDatabase.storePendingTransaction(success.seller(), success.sellerProfile(), success);
            }
            case OrderExpiredBazaarTransaction expired ->
                    PendingTransactionsDatabase.storePendingTransaction(expired.owner(), expired.ownerProfile(), expired);
            default -> throw new IllegalArgumentException("Unknown transaction " + transaction.getClass().getSimpleName());
        }

        var request = new BazaarTransactionPushProtocol.Request(
                transaction.getClass().getSimpleName(),
                transaction.toJSON().toString()
        );
        RedisClient.requestAllServersFromService(PROTOCOL, request, 5000).exceptionally(throwable -> {
            Logger.error(throwable, "Failed to announce bazaar transaction");
            return null;
        });
    }
}
