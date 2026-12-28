package net.swofty.type.skyblockgeneric.data.monogdb;

import com.mongodb.client.MongoClient;
import net.swofty.commons.data.SwoftyData;
import net.swofty.commons.skyblock.IslandStorage;
import net.swofty.type.generic.data.mongodb.MongoDB;
import org.bson.Document;
import org.bson.types.Binary;
import redis.clients.jedis.Jedis;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

public record IslandDatabase(String profileUuid) implements MongoDB {
    private static final String WORLD_FIELD = "data";
    private static final String STRUCTURED_KEY = "value";
    private static final String STRUCTURED_PREFIX = "{\"" + STRUCTURED_KEY + "\":";

    public static void connect(MongoClient client) {
    }

    private byte[] islandKey() {
        return IslandStorage.key(profileUuid);
    }

    @Override
    public void set(String key, Object value) {
        insertOrUpdate(key, value);
    }

    public void insertOrUpdate(String key, Object value) {
        byte[] bytes = value instanceof Binary binary
                ? binary.getData()
                : encode(value).getBytes(StandardCharsets.UTF_8);
        try (Jedis jedis = SwoftyData.jedisPool().getResource()) {
            jedis.hset(islandKey(), key.getBytes(StandardCharsets.UTF_8), bytes);
        }
    }

    @Override
    public Object get(String key, Object def) {
        byte[] raw;
        try (Jedis jedis = SwoftyData.jedisPool().getResource()) {
            raw = jedis.hget(islandKey(), key.getBytes(StandardCharsets.UTF_8));
        }
        if (raw == null) return def;
        if (def == Binary.class) return new Binary(raw);
        String value = new String(raw, StandardCharsets.UTF_8);
        if (def == Integer.class) return Integer.parseInt(value);
        if (def == Long.class) return Long.parseLong(value);
        if (def instanceof Map<?, ?>) return decode(value) instanceof Map<?, ?> map ? map : def;
        if (def instanceof List<?>) return decode(value) instanceof List<?> list ? list : def;
        return value;
    }

    static String encode(Object value) {
        return value instanceof Map<?, ?> || value instanceof List<?>
                ? new Document(STRUCTURED_KEY, value).toJson()
                : String.valueOf(value);
    }

    static Object decode(String value) {
        if (value.startsWith(STRUCTURED_PREFIX)) return Document.parse(value).get(STRUCTURED_KEY);
        try {
            return Long.parseLong(value);
        } catch (NumberFormatException notAnInteger) {
            try {
                return Double.parseDouble(value);
            } catch (NumberFormatException notANumber) {
                return value;
            }
        }
    }

    public boolean has(String key) {
        try (Jedis jedis = SwoftyData.jedisPool().getResource()) {
            return jedis.hexists(islandKey(), key.getBytes(StandardCharsets.UTF_8));
        }
    }

    public boolean exists() {
        return IslandStorage.exists(profileUuid);
    }

    @Override
    public boolean remove(String id) {
        return IslandStorage.delete(id);
    }

    public List<Document> getAll() {
        return List.of();
    }

    /** Every stored field except the world itself, or null if the island was never saved. */
    public Document getDocument() {
        try (Jedis jedis = SwoftyData.jedisPool().getResource()) {
            byte[][] fields = jedis.hkeys(islandKey()).stream()
                    .filter(field -> !WORLD_FIELD.equals(new String(field, StandardCharsets.UTF_8)))
                    .toArray(byte[][]::new);
            if (fields.length == 0) return null;

            List<byte[]> values = jedis.hmget(islandKey(), fields);
            Document document = new Document();
            for (int i = 0; i < fields.length; i++) {
                if (values.get(i) == null) continue;
                document.put(new String(fields[i], StandardCharsets.UTF_8),
                        decode(new String(values.get(i), StandardCharsets.UTF_8)));
            }
            return document;
        }
    }
}
