package net.swofty.type.skyblockgeneric.data.datapoints;

import lombok.Getter;
import lombok.Setter;
import net.swofty.commons.protocol.Serializer;
import net.swofty.type.skyblockgeneric.crimson.CrimsonFaction;
import net.swofty.type.skyblockgeneric.crimson.DojoBelt;
import net.swofty.type.skyblockgeneric.crimson.DojoRank;
import net.swofty.type.skyblockgeneric.crimson.DojoTest;
import net.swofty.type.skyblockgeneric.crimson.FactionQuest;
import net.swofty.type.skyblockgeneric.crimson.ReputationTier;
import net.swofty.type.skyblockgeneric.data.SkyBlockDatapoint;
import net.swofty.type.skyblockgeneric.item.set.KuudraTier;
import org.jetbrains.annotations.Nullable;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class DatapointCrimsonIsle extends SkyBlockDatapoint<DatapointCrimsonIsle.CrimsonIsleData> {
    private static final Serializer<CrimsonIsleData> serializer = new Serializer<>() {
        @Override
        public String serialize(CrimsonIsleData value) {
            JSONObject json = new JSONObject();
            if (value.faction != null) json.put("faction", value.faction.name());
            json.put("reputation", names(value.reputation));
            json.put("joinedFactions", value.joinedFactions.stream().map(Enum::name).toList());
            json.put("day", value.day);
            json.put("quests", new JSONArray(value.quests.stream().map(FactionQuest::toJson).toList()));
            json.put("minibossesToday", value.minibossesToday);
            json.put("npcCooldowns", value.npcCooldowns);
            json.put("requestedFlower", value.requestedFlower);
            json.put("dojoScores", names(value.dojoScores));
            json.put("claimedBelts", value.claimedBelts.stream().map(Enum::name).toList());
            json.put("kuudraWaves", names(value.kuudraWaves));
            json.put("matriarchDay", value.matriarchDay);
            json.put("pearlsCollected", value.pearlsCollected);
            json.put("perfumesUsed", value.perfumesUsed);
            return json.toString();
        }

        @Override
        public CrimsonIsleData deserialize(String json) {
            CrimsonIsleData data = new CrimsonIsleData();
            if (json == null || json.isEmpty()) return data;

            JSONObject object = new JSONObject(json);
            if (object.has("faction")) data.faction = CrimsonFaction.valueOf(object.getString("faction"));
            JSONObject reputation = object.getJSONObject("reputation");
            reputation.keySet().forEach(key -> data.reputation.put(CrimsonFaction.valueOf(key), reputation.getInt(key)));
            object.getJSONArray("joinedFactions").forEach(name -> data.joinedFactions.add(CrimsonFaction.valueOf((String) name)));
            data.day = object.getLong("day");
            object.getJSONArray("quests").forEach(quest -> data.quests.add(FactionQuest.fromJson((JSONObject) quest)));
            object.getJSONArray("minibossesToday").forEach(name -> data.minibossesToday.add((String) name));
            JSONObject cooldowns = object.getJSONObject("npcCooldowns");
            cooldowns.keySet().forEach(key -> data.npcCooldowns.put(key, cooldowns.getLong(key)));
            data.requestedFlower = object.optString("requestedFlower", null);
            JSONObject scores = object.getJSONObject("dojoScores");
            scores.keySet().forEach(key -> data.dojoScores.put(DojoTest.valueOf(key), scores.getInt(key)));
            object.getJSONArray("claimedBelts").forEach(name -> data.claimedBelts.add(DojoBelt.valueOf((String) name)));
            JSONObject waves = object.optJSONObject("kuudraWaves", new JSONObject());
            waves.keySet().forEach(key -> data.kuudraWaves.put(KuudraTier.valueOf(key), waves.getInt(key)));
            data.matriarchDay = object.optLong("matriarchDay", -1);
            data.pearlsCollected = object.optInt("pearlsCollected");
            data.perfumesUsed = object.optInt("perfumesUsed");
            return data;
        }

        @Override
        public CrimsonIsleData clone(CrimsonIsleData value) {
            return deserialize(serialize(value));
        }

        private <E extends Enum<E>> Map<String, Integer> names(Map<E, Integer> values) {
            Map<String, Integer> named = new HashMap<>();
            values.forEach((key, amount) -> named.put(key.name(), amount));
            return named;
        }
    };

    public DatapointCrimsonIsle(String key, CrimsonIsleData value) {
        super(key, value, serializer);
    }

    public DatapointCrimsonIsle(String key) {
        this(key, new CrimsonIsleData());
    }

    @Getter
    @Setter
    public static class CrimsonIsleData {
        public static final int PEARLS_PER_BATCH = 3;
        public static final int DAILY_PERFUMES = 4;

        private @Nullable CrimsonFaction faction;
        private final Map<CrimsonFaction, Integer> reputation = new EnumMap<>(CrimsonFaction.class);
        private final Set<CrimsonFaction> joinedFactions = EnumSet.noneOf(CrimsonFaction.class);
        private long day = -1;
        private final List<FactionQuest> quests = new ArrayList<>();
        private final Set<String> minibossesToday = new HashSet<>();
        private final Map<String, Long> npcCooldowns = new HashMap<>();
        private @Nullable String requestedFlower;
        private final Map<DojoTest, Integer> dojoScores = new EnumMap<>(DojoTest.class);
        private final Set<DojoBelt> claimedBelts = EnumSet.noneOf(DojoBelt.class);
        private final Map<KuudraTier, Integer> kuudraWaves = new EnumMap<>(KuudraTier.class);

        private long matriarchDay = -1;
        private int pearlsCollected;
        private int perfumesUsed;

        /** The Heavy Pearls left in the Matriarch, who makes a batch a day and another one for each perfume. */
        public int getAvailablePearls(long today) {
            if (matriarchDay != today) {
                matriarchDay = today;
                pearlsCollected = 0;
                perfumesUsed = 0;
            }
            return PEARLS_PER_BATCH * (1 + perfumesUsed) - pearlsCollected;
        }

        public void collectPearl() {
            pearlsCollected++;
        }

        public void applyPerfume() {
            perfumesUsed++;
        }

        public int getReputation(CrimsonFaction faction) {
            return reputation.getOrDefault(faction, 0);
        }

        public ReputationTier getTier(CrimsonFaction faction) {
            return ReputationTier.of(getReputation(faction));
        }

        public void join(CrimsonFaction faction) {
            this.faction = faction;
            joinedFactions.add(faction);
        }

        public int changeReputation(CrimsonFaction faction, int change) {
            int previous = getReputation(faction);
            int updated = Math.max(0, previous + change);
            reputation.put(faction, updated);
            return updated - previous;
        }

        public boolean startDay(long today) {
            if (day == today) return false;
            day = today;
            quests.clear();
            minibossesToday.clear();
            return true;
        }

        public boolean isOnCooldown(String npc, long now) {
            return npcCooldowns.getOrDefault(npc, 0L) > now;
        }

        public int getDojoScore(DojoTest test) {
            return dojoScores.getOrDefault(test, 0);
        }

        public boolean recordDojoScore(DojoTest test, int score) {
            if (score <= getDojoScore(test)) return false;
            dojoScores.put(test, score);
            return true;
        }

        /** The highest wave of Kuudra's minions defeated in this or a higher tier. */
        public int getHighestKuudraWave(KuudraTier tier) {
            return kuudraWaves.entrySet().stream()
                    .filter(entry -> entry.getKey().compareTo(tier) >= 0)
                    .mapToInt(Map.Entry::getValue).max().orElse(0);
        }

        public void recordKuudraWave(KuudraTier tier, int wave) {
            kuudraWaves.merge(tier, wave, Math::max);
        }

        public int getTotalDojoScore() {
            return dojoScores.values().stream().mapToInt(Integer::intValue).sum();
        }

        public boolean isDojoTestUnlocked(DojoTest test) {
            return test.ordinal() == 0
                    || getDojoScore(DojoTest.values()[test.ordinal() - 1]) >= DojoRank.D.getRequiredPoints();
        }
    }
}
