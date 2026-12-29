package net.swofty.type.skyblockgeneric.data.datapoints;

import lombok.Getter;
import lombok.Setter;
import net.swofty.commons.protocol.Serializer;
import net.swofty.dungeons.catacombs.CatacombsFloor;
import net.swofty.dungeons.catacombs.CatacombsLevels;
import net.swofty.dungeons.catacombs.CatacombsMode;
import net.swofty.dungeons.catacombs.classes.DungeonClassType;
import net.swofty.type.skyblockgeneric.data.SkyBlockDatapoint;
import org.json.JSONObject;

import java.util.EnumMap;
import java.util.Map;

public class DatapointDungeons extends SkyBlockDatapoint<DatapointDungeons.DungeonData> {
    private static final Serializer<DungeonData> serializer = new Serializer<>() {
        @Override
        public String serialize(DungeonData value) {
            JSONObject json = new JSONObject();
            json.put("catacombsXp", value.catacombsXp);
            json.put("selectedClass", value.selectedClass.name());
            json.put("classXp", new JSONObject(value.classXp));
            json.put("completions", new JSONObject(value.completions));
            json.put("masterCompletions", new JSONObject(value.masterCompletions));
            json.put("dailyDay", value.dailyDay);
            json.put("dailyCompletions", value.dailyCompletions);
            return json.toString();
        }

        @Override
        public DungeonData deserialize(String json) {
            DungeonData data = new DungeonData();
            if (json == null || json.isEmpty()) return data;
            JSONObject object = new JSONObject(json);
            data.catacombsXp = object.optDouble("catacombsXp", 0);
            data.selectedClass = DungeonClassType.valueOf(object.optString("selectedClass", DungeonClassType.BERSERK.name()));
            JSONObject classXp = object.optJSONObject("classXp", new JSONObject());
            classXp.keySet().forEach(key -> data.classXp.put(DungeonClassType.valueOf(key), classXp.getDouble(key)));
            readCompletions(object, "completions", data.completions);
            readCompletions(object, "masterCompletions", data.masterCompletions);
            data.dailyDay = object.optLong("dailyDay", 0);
            data.dailyCompletions = object.optInt("dailyCompletions", 0);
            return data;
        }

        private void readCompletions(JSONObject object, String key, Map<CatacombsFloor, Integer> target) {
            JSONObject completions = object.optJSONObject(key, new JSONObject());
            completions.keySet().forEach(floor -> target.put(CatacombsFloor.valueOf(floor), completions.getInt(floor)));
        }

        @Override
        public DungeonData clone(DungeonData value) {
            return deserialize(serialize(value));
        }
    };

    public DatapointDungeons(String key, DungeonData value) {
        super(key, value, serializer);
    }

    public DatapointDungeons(String key) {
        this(key, new DungeonData());
    }

    @Getter
    public static class DungeonData {
        private static final int DAILY_BONUS_RUNS = 5;
        private static final double DAILY_BONUS = 1.4;

        private double catacombsXp;
        @Setter
        private DungeonClassType selectedClass = DungeonClassType.BERSERK;
        private final Map<DungeonClassType, Double> classXp = new EnumMap<>(DungeonClassType.class);
        private final Map<CatacombsFloor, Integer> completions = new EnumMap<>(CatacombsFloor.class);
        private final Map<CatacombsFloor, Integer> masterCompletions = new EnumMap<>(CatacombsFloor.class);
        private long dailyDay;
        private int dailyCompletions;

        public int catacombsLevel() {
            return CatacombsLevels.level(catacombsXp);
        }

        public double classXp(DungeonClassType type) {
            return classXp.getOrDefault(type, 0D);
        }

        public int classLevel(DungeonClassType type) {
            return CatacombsLevels.level(classXp(type));
        }

        public int completions(CatacombsFloor floor) {
            return completions(floor, CatacombsMode.NORMAL);
        }

        public int completions(CatacombsFloor floor, CatacombsMode mode) {
            return completionsIn(mode).getOrDefault(floor, 0);
        }

        private Map<CatacombsFloor, Integer> completionsIn(CatacombsMode mode) {
            return mode == CatacombsMode.MASTER ? masterCompletions : completions;
        }

        public double complete(CatacombsFloor floor, DungeonClassType type, double baseXp, long epochDay) {
            return complete(floor, CatacombsMode.NORMAL, type, baseXp, baseXp, epochDay);
        }

        /** Books a finished run and returns the Catacombs experience it was worth. */
        public double complete(CatacombsFloor floor, CatacombsMode mode, DungeonClassType type, double baseXp,
                               double earnedClassXp, long epochDay) {
            if (dailyDay != epochDay) {
                dailyDay = epochDay;
                dailyCompletions = 0;
            }
            double earned = dailyCompletions < DAILY_BONUS_RUNS ? baseXp * DAILY_BONUS : baseXp;
            dailyCompletions++;
            catacombsXp += earned;
            classXp.merge(type, earnedClassXp, Double::sum);
            completionsIn(mode).merge(floor, 1, Integer::sum);
            return earned;
        }
    }
}
