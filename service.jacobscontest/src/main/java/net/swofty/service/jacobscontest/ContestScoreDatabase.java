package net.swofty.service.jacobscontest;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Indexes;
import com.mongodb.client.model.ReplaceOptions;
import org.bson.Document;
import org.bson.conversions.Bson;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

/** What every participant collected. A profile competes with one crop per contest. */
public final class ContestScoreDatabase {
    private static MongoCollection<Document> scores;

    private ContestScoreDatabase() {
    }

    public static void connect(String connectionString) {
        MongoClient client = MongoClients.create(connectionString);
        scores = client.getDatabase("Minestom").getCollection("jacobs-contest-scores");
        scores.createIndex(Indexes.ascending("contest", "crop", "collected"));
    }

    public static void submit(long contest, UUID player, String crop, long collected, boolean goated) {
        String id = contest + ":" + player;
        scores.replaceOne(Filters.eq("_id", id), new Document("_id", id).append("contest", contest).append("crop", crop)
            .append("collected", collected).append("goated", goated), new ReplaceOptions().upsert(true));
    }

    public static @Nullable Standing standing(long contest, UUID player, String crop) {
        Document own = scores.find(Filters.and(Filters.eq("_id", contest + ":" + player), Filters.eq("crop", crop))).first();
        if (own == null) return null;
        Bson participants = Filters.and(Filters.eq("contest", contest), Filters.eq("crop", crop));
        long ahead = scores.countDocuments(Filters.and(participants, Filters.gt("collected", own.getLong("collected"))));
        return new Standing(ahead + 1, scores.countDocuments(participants), own.getBoolean("goated", false));
    }

    public record Standing(long position, long participants, boolean goated) {
    }
}
