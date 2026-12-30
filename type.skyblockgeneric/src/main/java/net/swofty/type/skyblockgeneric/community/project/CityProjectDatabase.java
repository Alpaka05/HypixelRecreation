package net.swofty.type.skyblockgeneric.community.project;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.UpdateOptions;
import com.mongodb.client.model.Updates;
import lombok.experimental.UtilityClass;
import net.swofty.type.generic.data.mongodb.MongoConnection;
import org.bson.Document;

import java.util.HashMap;
import java.util.Map;

/** Every call blocks, and every change is one atomic update, because all servers write to the same documents. */
@UtilityClass
class CityProjectDatabase {
    private static final String CONTRIBUTIONS = "contributions";
    private static final String COMPONENTS = "components";
    private static final String COMPLETED_AT = "completedAt";

    static void add(String project, int component, long amount) {
        collection().updateOne(Filters.eq("_id", project),
                Updates.combine(Updates.inc(CONTRIBUTIONS, amount), Updates.inc(COMPONENTS + "." + component, amount)),
                new UpdateOptions().upsert(true));
    }

    /** Only the first server to notice sets the time. */
    static void complete(String project, long goal, long now) {
        collection().updateOne(Filters.and(Filters.eq("_id", project), Filters.gte(CONTRIBUTIONS, goal),
                Filters.exists(COMPLETED_AT, false)), Updates.set(COMPLETED_AT, now));
    }

    static Map<String, CityProjectProgress> load() {
        Map<String, CityProjectProgress> progress = new HashMap<>();
        for (Document document : collection().find()) progress.put(document.getString("_id"), read(document));
        return progress;
    }

    static CityProjectProgress read(Document document) {
        Map<Integer, Long> components = new HashMap<>();
        document.get(COMPONENTS, new Document())
                .forEach((component, amount) -> components.put(Integer.valueOf(component), ((Number) amount).longValue()));
        return new CityProjectProgress(number(document, CONTRIBUTIONS), components, number(document, COMPLETED_AT));
    }

    private static long number(Document document, String key) {
        return document.get(key) instanceof Number number ? number.longValue() : 0;
    }

    private static MongoCollection<Document> collection() {
        return MongoConnection.collection("city_projects");
    }
}
