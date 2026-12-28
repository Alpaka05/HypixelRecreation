package net.swofty.type.skyblockgeneric.data.datapoints;

import net.swofty.commons.skyblock.bazaar.OrderExpiredBazaarTransaction;
import net.swofty.commons.skyblock.bazaar.SuccessfulBazaarTransaction;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import net.swofty.commons.protocol.Serializer;
import net.swofty.type.skyblockgeneric.data.SkyBlockDatapoint;
import org.json.JSONArray;
import org.json.JSONObject;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class DatapointCompletedBazaarTransactions extends SkyBlockDatapoint<DatapointCompletedBazaarTransactions.PlayerCompletedBazaarTransactions> {

    private static final Serializer<PlayerCompletedBazaarTransactions> serializer = new Serializer<>() {
        @Override
        public String serialize(PlayerCompletedBazaarTransactions value) {
            JSONArray jsonArray = new JSONArray();

            for (CompletedBazaarTransaction transaction : value.getTransactions()) {
                JSONObject transactionObj = new JSONObject();
                transactionObj.put("id", transaction.getId());
                transactionObj.put("type", transaction.getType().name());
                transactionObj.put("itemName", transaction.getItemName());
                transactionObj.put("quantity", transaction.getQuantity());
                transactionObj.put("pricePerUnit", transaction.getPricePerUnit());
                transactionObj.put("secondaryAmount", transaction.getSecondaryAmount());
                transactionObj.put("originalBidPrice", transaction.getOriginalBidPrice());
                transactionObj.put("relatedOrderId", transaction.getRelatedOrderId() != null ?
                        transaction.getRelatedOrderId().toString() : null);
                transactionObj.put("timestamp", transaction.getTimestamp().toString());
                transactionObj.put("claimed", transaction.isClaimed());

                jsonArray.put(transactionObj);
            }

            return jsonArray.toString();
        }

        @Override
        public PlayerCompletedBazaarTransactions deserialize(String json) {
            List<CompletedBazaarTransaction> transactions = new ArrayList<>();

            if (json == null || json.isEmpty()) {
                return new PlayerCompletedBazaarTransactions(transactions);
            }

            try {
                JSONArray jsonArray = new JSONArray(json);

                for (int i = 0; i < jsonArray.length(); i++) {
                    JSONObject transactionObj = jsonArray.getJSONObject(i);

                    String relatedOrderIdStr = transactionObj.optString("relatedOrderId", null);
                    UUID relatedOrderId = null;
                    if (relatedOrderIdStr != null && !relatedOrderIdStr.equals("null")) {
                        try {
                            relatedOrderId = UUID.fromString(relatedOrderIdStr);
                        } catch (IllegalArgumentException e) {
                            // Invalid UUID format, leave as null
                        }
                    }

                    CompletedBazaarTransaction transaction = new CompletedBazaarTransaction(
                            transactionObj.getString("id"),
                            TransactionType.valueOf(transactionObj.getString("type")),
                            transactionObj.getString("itemName"),
                            transactionObj.getDouble("quantity"),
                            transactionObj.getDouble("pricePerUnit"),
                            transactionObj.optDouble("secondaryAmount", 0.0),
                            transactionObj.optDouble("originalBidPrice", 0.0),
                            relatedOrderId,
                            Instant.parse(transactionObj.getString("timestamp")),
                            transactionObj.getBoolean("claimed")
                    );

                    transactions.add(transaction);
                }
            } catch (Exception e) {
                org.tinylog.Logger.error(e, "Failed to deserialize completed bazaar transactions");
                return new PlayerCompletedBazaarTransactions(new ArrayList<>());
            }

            return new PlayerCompletedBazaarTransactions(transactions);
        }

        @Override
        public PlayerCompletedBazaarTransactions clone(PlayerCompletedBazaarTransactions value) {
            List<CompletedBazaarTransaction> clonedTransactions = new ArrayList<>();
            for (CompletedBazaarTransaction transaction : value.getTransactions()) {
                clonedTransactions.add(new CompletedBazaarTransaction(
                        transaction.getId(),
                        transaction.getType(),
                        transaction.getItemName(),
                        transaction.getQuantity(),
                        transaction.getPricePerUnit(),
                        transaction.getSecondaryAmount(),
                        transaction.getOriginalBidPrice(),
                        transaction.getRelatedOrderId(),
                        transaction.getTimestamp(),
                        transaction.isClaimed()
                ));
            }
            return new PlayerCompletedBazaarTransactions(clonedTransactions);
        }
    };

    public DatapointCompletedBazaarTransactions(String key, PlayerCompletedBazaarTransactions value) {
        super(key, value, serializer);
    }

    public DatapointCompletedBazaarTransactions(String key) {
        super(key, new PlayerCompletedBazaarTransactions(), serializer);
    }

    @Getter
    @Setter
    @AllArgsConstructor
    @NoArgsConstructor
    public static class PlayerCompletedBazaarTransactions {
        private static final Duration CLAIMED_RETENTION = Duration.ofDays(7);

        private List<CompletedBazaarTransaction> transactions = new ArrayList<>();

        /**
         * Add a new completed transaction (unclaimed by default)
         *
         * @return false if the transaction was already added before
         */
        public synchronized boolean addTransaction(CompletedBazaarTransaction transaction) {
            if (getTransactionById(transaction.getId()) != null) return false;
            removeClaimedTransactionsOlderThan(Instant.now().minus(CLAIMED_RETENTION));
            return transactions.add(transaction);
        }

        /**
         * Get all unclaimed transactions
         */
        public List<CompletedBazaarTransaction> getUnclaimedTransactions() {
            return transactions.stream()
                    .filter(transaction -> !transaction.isClaimed())
                    .toList();
        }

        /**
         * Get all claimed transactions
         */
        public List<CompletedBazaarTransaction> getClaimedTransactions() {
            return transactions.stream()
                    .filter(CompletedBazaarTransaction::isClaimed)
                    .toList();
        }

        /**
         * Mark a transaction as claimed by its ID
         */
        public boolean claimTransaction(String transactionId) {
            for (CompletedBazaarTransaction transaction : transactions) {
                if (transaction.getId().equals(transactionId)) {
                    transaction.setClaimed(true);
                    return true;
                }
            }
            return false;
        }

        /**
         * Mark multiple transactions as claimed
         */
        public int claimTransactions(List<String> transactionIds) {
            int claimedCount = 0;
            for (String id : transactionIds) {
                if (claimTransaction(id)) {
                    claimedCount++;
                }
            }
            return claimedCount;
        }

        /**
         * Get a transaction by its ID
         */
        public CompletedBazaarTransaction getTransactionById(String id) {
            return transactions.stream()
                    .filter(transaction -> transaction.getId().equals(id))
                    .findFirst()
                    .orElse(null);
        }

        /**
         * Remove old claimed transactions (for cleanup)
         */
        public void removeClaimedTransactionsOlderThan(Instant cutoff) {
            transactions.removeIf(transaction ->
                    transaction.isClaimed() && transaction.getTimestamp().isBefore(cutoff));
        }

        /**
         * Get count of unclaimed transactions
         */
        public int getUnclaimedCount() {
            return (int) transactions.stream().filter(transaction -> !transaction.isClaimed()).count();
        }
    }

    @Getter
    @Setter
    @AllArgsConstructor
    @NoArgsConstructor
    public static class CompletedBazaarTransaction {
        private String id;
        private TransactionType type;
        private String itemName;
        private double quantity;
        private double pricePerUnit;
        private double secondaryAmount;  // Tax for sells, refund for expired buys, price improvement for buys
        private double originalBidPrice; // Track original bid for buy transactions
        private UUID relatedOrderId;     // Track which order this belongs to
        private Instant timestamp;
        private boolean claimed;

        public static CompletedBazaarTransaction buy(String id, SuccessfulBazaarTransaction trade) {
            return new CompletedBazaarTransaction(id, TransactionType.BUY_COMPLETED, trade.itemName(), trade.quantity(),
                    trade.actualPricePerUnit(), trade.priceImprovement(), trade.originalBuyerBid(), trade.buyerOrderId(),
                    Instant.now(), false);
        }

        public static CompletedBazaarTransaction sell(String id, SuccessfulBazaarTransaction trade) {
            return new CompletedBazaarTransaction(id, TransactionType.SELL_COMPLETED, trade.itemName(), trade.quantity(),
                    trade.actualPricePerUnit(), trade.taxTaken(), 0, trade.sellerOrderId(), Instant.now(), false);
        }

        public static CompletedBazaarTransaction expired(String id, OrderExpiredBazaarTransaction order) {
            boolean buy = "BUY".equals(order.side());
            return new CompletedBazaarTransaction(id,
                    buy ? TransactionType.BUY_ORDER_EXPIRED : TransactionType.SELL_ORDER_EXPIRED,
                    order.itemName(), order.remainingQty(), order.originalPricePaid(),
                    buy ? order.originalPricePaid() * order.remainingQty() : 0,
                    buy ? order.originalPricePaid() : 0, order.orderId(), Instant.now(), false);
        }

        public double getClaimableCoins() {
            return switch (type) {
                case SELL_COMPLETED -> pricePerUnit * quantity - secondaryAmount;
                case BUY_COMPLETED, BUY_ORDER_EXPIRED, REFUND -> secondaryAmount;
                case SELL_ORDER_EXPIRED -> 0;
            };
        }

        public int getClaimableItems() {
            return givesItems() ? (int) quantity : 0;
        }

        /**
         * Get the total value of this transaction
         */
        public double getTotalValue() {
            return switch (type) {
                case BUY_COMPLETED -> pricePerUnit * quantity; // Items received
                case SELL_COMPLETED -> (pricePerUnit * quantity) - secondaryAmount; // Net earnings
                case BUY_ORDER_EXPIRED -> secondaryAmount; // Refund amount
                case SELL_ORDER_EXPIRED -> 0.0; // Items returned
                case REFUND -> secondaryAmount; // Pure refund
            };
        }

        public String getDescription() {
            return switch (type) {
                case BUY_COMPLETED -> {
                    if (secondaryAmount > 0) {
                        yield String.format("Bought %.0fx %s for %.2f coins each (saved %.2f coins!)",
                                quantity, itemName, pricePerUnit, secondaryAmount);
                    } else {
                        yield String.format("Bought %.0fx %s for %.2f coins each",
                                quantity, itemName, pricePerUnit);
                    }
                }
                case SELL_COMPLETED -> String.format("Sold %.0fx %s for %.2f coins each",
                        quantity, itemName, pricePerUnit);
                case BUY_ORDER_EXPIRED -> String.format("Buy order expired: refund of %.2f coins",
                        secondaryAmount);
                case SELL_ORDER_EXPIRED -> String.format("Sell order expired: %.0fx %s returned",
                        quantity, itemName);
                case REFUND -> String.format("Refund: %.2f coins from %s order",
                        secondaryAmount, itemName);
            };
        }

        public boolean givesItems() {
            return type == TransactionType.BUY_COMPLETED || type == TransactionType.SELL_ORDER_EXPIRED;
        }

        public boolean givesCoins() {
            return type == TransactionType.SELL_COMPLETED ||
                    type == TransactionType.BUY_ORDER_EXPIRED ||
                    type == TransactionType.REFUND;
        }
    }

    public enum TransactionType {
        BUY_COMPLETED,     // Player bought items (receive items)
        SELL_COMPLETED,    // Player sold items (receive coins)
        BUY_ORDER_EXPIRED, // Buy order expired (receive coin refund)
        SELL_ORDER_EXPIRED, // Sell order expired (receive items back)
        REFUND              // For price improvement refunds
    }
}