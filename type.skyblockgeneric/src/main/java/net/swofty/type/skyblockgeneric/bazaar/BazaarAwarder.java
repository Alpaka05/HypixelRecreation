package net.swofty.type.skyblockgeneric.bazaar;

import lombok.experimental.UtilityClass;
import net.swofty.commons.skyblock.bazaar.OrderExpiredBazaarTransaction;
import net.swofty.commons.skyblock.bazaar.SuccessfulBazaarTransaction;
import net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointCompletedBazaarTransactions;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointCompletedBazaarTransactions.CompletedBazaarTransaction;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointCompletedBazaarTransactions.PlayerCompletedBazaarTransactions;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.Nullable;
import org.json.JSONObject;

import java.text.DecimalFormat;
import java.util.List;
import java.util.UUID;

@UtilityClass
public class BazaarAwarder {
    private static final DecimalFormat FORMATTER = new DecimalFormat("#,###.##");

    /**
     * @param coins coins that were paid out
     * @param items items that were handed over
     * @param itemsLeft items that did not fit and can still be claimed
     */
    public record Claim(double coins, int items, int itemsLeft) {
    }

    public static PlayerCompletedBazaarTransactions getTransactions(SkyBlockPlayer player) {
        return datapoint(player).getValue();
    }

    static void save(SkyBlockPlayer player) {
        datapoint(player).setValue(getTransactions(player));
    }

    private static DatapointCompletedBazaarTransactions datapoint(SkyBlockPlayer player) {
        return player.getSkyblockDataHandler().get(
                SkyBlockDataHandler.Data.COMPLETED_BAZAAR_TRANSACTIONS,
                DatapointCompletedBazaarTransactions.class
        );
    }

    /**
     * @return null if the transaction does not belong to the player and their current profile
     */
    static @Nullable CompletedBazaarTransaction read(SkyBlockPlayer player, String id, String type, JSONObject data) {
        UUID uuid = player.getUuid();
        UUID profile = player.getProfiles().getCurrentlySelected();
        return switch (type) {
            case "SuccessfulBazaarTransaction" -> {
                var trade = SuccessfulBazaarTransaction.read(data);
                if (uuid.equals(trade.buyer()) && profile.equals(trade.buyerProfile())) {
                    yield CompletedBazaarTransaction.buy(id, trade);
                }
                yield uuid.equals(trade.seller()) && profile.equals(trade.sellerProfile())
                        ? CompletedBazaarTransaction.sell(id, trade) : null;
            }
            case "OrderExpiredBazaarTransaction" -> {
                var order = OrderExpiredBazaarTransaction.read(data);
                yield uuid.equals(order.owner()) && profile.equals(order.ownerProfile())
                        ? CompletedBazaarTransaction.expired(id, order) : null;
            }
            default -> null;
        };
    }

    /**
     * Pays out everything the transactions still owe. Items that do not fit stay claimable.
     */
    public static Claim claim(SkyBlockPlayer player, List<CompletedBazaarTransaction> transactions) {
        double coins = 0;
        int items = 0;
        int itemsLeft = 0;
        synchronized (getTransactions(player)) {
            for (CompletedBazaarTransaction transaction : transactions) {
                if (transaction.isClaimed()) continue;
                BazaarProduct product = BazaarProduct.byId(transaction.getItemName());
                int owed = transaction.getClaimableItems();
                if (owed > 0 && product == null) continue;

                int given = owed == 0 ? 0 : Math.min(owed, product.maximumFitting(player));
                double paid = transaction.getClaimableCoins();
                if (given < owed) {
                    transaction.setQuantity(transaction.getQuantity() - given);
                    transaction.setSecondaryAmount(0);
                } else {
                    transaction.setClaimed(true);
                }

                if (given > 0) product.give(player, given);
                if (paid > 0) player.addCoins(paid);
                coins += paid;
                items += given;
                itemsLeft += owed - given;
            }
            save(player);
        }
        return new Claim(coins, items, itemsLeft);
    }

    static void announce(SkyBlockPlayer player, CompletedBazaarTransaction transaction) {
        BazaarProduct product = BazaarProduct.byId(transaction.getItemName());
        String name = product == null ? transaction.getItemName() : product.displayName();
        int quantity = (int) transaction.getQuantity();
        switch (transaction.getType()) {
            case BUY_COMPLETED -> player.sendMessage("<6>[Bazaar] <7>Your <a>Buy Order <7>for <a>{:,}<7>x {} <7>was filled!",
                    quantity, name);
            case SELL_COMPLETED -> player.sendMessage("<6>[Bazaar] <7>Your <6>Sell Offer <7>for <a>{:,}<7>x {} <7>was filled!",
                    quantity, name);
            case BUY_ORDER_EXPIRED -> player.sendMessage("<6>[Bazaar] <7>Your <a>Buy Order <7>for <a>{:,}<7>x {} <7>expired! <6>{} coins <7>are ready to claim.",
                    quantity, name, FORMATTER.format(transaction.getClaimableCoins()));
            case SELL_ORDER_EXPIRED -> player.sendMessage("<6>[Bazaar] <7>Your <6>Sell Offer <7>for <a>{:,}<7>x {} <7>expired! The items are ready to claim.",
                    quantity, name);
            case REFUND -> {
            }
        }
        player.playSuccessSound();
    }
}
