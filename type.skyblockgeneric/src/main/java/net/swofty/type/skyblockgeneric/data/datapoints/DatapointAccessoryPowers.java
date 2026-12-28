package net.swofty.type.skyblockgeneric.data.datapoints;

import lombok.Getter;
import lombok.Setter;
import net.swofty.commons.protocol.Serializer;
import net.swofty.type.skyblockgeneric.accessory.BagPower;
import net.swofty.type.skyblockgeneric.accessory.TuningStat;
import net.swofty.type.skyblockgeneric.data.SkyBlockDatapoint;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

public class DatapointAccessoryPowers extends SkyBlockDatapoint<DatapointAccessoryPowers.AccessoryPowers> {
    private static final Serializer<AccessoryPowers> serializer = new Serializer<>() {
        @Override
        public String serialize(AccessoryPowers value) {
            JSONObject object = new JSONObject();
            object.put("selected", value.selected.name());
            object.put("learned", value.learned.stream().map(Enum::name).toList());
            object.put("tuning", tuning(value.tuning));
            JSONObject templates = new JSONObject();
            value.templates.forEach((slot, template) -> templates.put(String.valueOf(slot), tuning(template)));
            object.put("templates", templates);
            object.put("jacobus_upgrades", value.jacobusUpgrades);
            object.put("community_upgrades", value.communityUpgrades);
            object.put("community_upgrade_end", value.communityUpgradeEnd);
            object.put("redstone_miner_quest", value.redstoneMinerQuest);
            object.put("met_maxwell", value.metMaxwell);
            return object.toString();
        }

        @Override
        public AccessoryPowers deserialize(String json) {
            AccessoryPowers powers = new AccessoryPowers();
            if (json == null || json.isEmpty()) return powers;

            JSONObject object = new JSONObject(json);
            powers.selected = object.optEnum(BagPower.class, "selected", BagPower.NO_POWER);
            JSONArray learned = object.optJSONArray("learned", new JSONArray());
            for (int i = 0; i < learned.length(); i++) {
                BagPower power = learned.optEnum(BagPower.class, i);
                if (power != null) powers.learned.add(power);
            }
            powers.tuning = tuning(object.optJSONObject("tuning", new JSONObject()));
            JSONObject templates = object.optJSONObject("templates", new JSONObject());
            for (String slot : templates.keySet()) {
                powers.templates.put(Integer.parseInt(slot), tuning(templates.getJSONObject(slot)));
            }
            powers.jacobusUpgrades = object.optInt("jacobus_upgrades");
            powers.communityUpgrades = object.optInt("community_upgrades");
            powers.communityUpgradeEnd = object.optLong("community_upgrade_end");
            powers.redstoneMinerQuest = object.optBoolean("redstone_miner_quest");
            powers.metMaxwell = object.optBoolean("met_maxwell");
            return powers;
        }

        @Override
        public AccessoryPowers clone(AccessoryPowers value) {
            return deserialize(serialize(value));
        }

        private JSONObject tuning(Map<TuningStat, Integer> tuning) {
            JSONObject object = new JSONObject();
            tuning.forEach((stat, points) -> object.put(stat.name(), points));
            return object;
        }

        private Map<TuningStat, Integer> tuning(JSONObject object) {
            Map<TuningStat, Integer> tuning = new EnumMap<>(TuningStat.class);
            for (TuningStat stat : TuningStat.values()) {
                if (object.optInt(stat.name()) > 0) tuning.put(stat, object.getInt(stat.name()));
            }
            return tuning;
        }
    };

    public DatapointAccessoryPowers(String key, AccessoryPowers value) {
        super(key, value, serializer);
    }

    public DatapointAccessoryPowers(String key) {
        this(key, new AccessoryPowers());
    }

    @Getter
    @Setter
    public static class AccessoryPowers {
        private BagPower selected = BagPower.NO_POWER;
        private final Set<BagPower> learned = EnumSet.noneOf(BagPower.class);
        /** Replaced as a whole on every change, the statistics are calculated on another thread. */
        private Map<TuningStat, Integer> tuning = Map.of();
        /** Unlocked template slots, an empty tuning means nothing is saved in the slot. */
        private final Map<Integer, Map<TuningStat, Integer>> templates = new TreeMap<>(Map.of(1, Map.of()));
        private int jacobusUpgrades;
        private int communityUpgrades;
        private long communityUpgradeEnd;
        private boolean redstoneMinerQuest;
        private boolean metMaxwell;
    }
}
