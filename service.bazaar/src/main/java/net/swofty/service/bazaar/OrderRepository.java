package net.swofty.service.bazaar;

import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Updates;
import net.swofty.service.bazaar.BazaarMarket.LimitOrder;
import org.bson.Document;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class OrderRepository {

    public void saveNew(LimitOrder order) {
        OrderDatabase.ordersCollection.insertOne(new Document("_id", order.orderId.toString())
                .append("itemName", order.itemName)
                .append("owner", order.owner.toString())
                .append("profileUuid", order.profileUuid.toString())
                .append("side", order.side.name())
                .append("originalPrice", order.originalPrice)
                .append("taxRate", order.taxRate)
                .append("remaining", order.remaining)
                .append("ts", order.ts.toString()));
    }

    public void updateRemaining(UUID id, double remaining) {
        OrderDatabase.ordersCollection.updateOne(
                Filters.eq("_id", id.toString()),
                Updates.set("remaining", remaining)
        );
    }

    public void delete(UUID id) {
        OrderDatabase.ordersCollection.deleteOne(Filters.eq("_id", id.toString()));
    }

    public List<LimitOrder> loadAll() {
        List<LimitOrder> orders = new ArrayList<>();
        for (Document document : OrderDatabase.ordersCollection.find()) {
            Double taxRate = document.getDouble("taxRate");
            orders.add(new LimitOrder(
                    UUID.fromString(document.getString("_id")),
                    document.getString("itemName"),
                    UUID.fromString(document.getString("owner")),
                    UUID.fromString(document.getString("profileUuid")),
                    LimitOrder.Side.valueOf(document.getString("side")),
                    document.getDouble("originalPrice"),
                    taxRate == null ? BazaarMarket.DEFAULT_TAX_RATE : taxRate,
                    document.getDouble("remaining"),
                    Instant.parse(document.getString("ts"))
            ));
        }
        return orders;
    }
}
