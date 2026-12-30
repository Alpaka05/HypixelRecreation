package net.swofty.type.skyblockgeneric.data.datapoints;

import lombok.Getter;
import lombok.Setter;
import net.swofty.commons.protocol.Serializer;
import net.swofty.type.skyblockgeneric.data.SkyBlockDatapoint;
import net.swofty.type.skyblockgeneric.skilltree.SkillTreeState;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.HashSet;

/** Experience and Forest Whispers have datapoints of their own, which are older than the tree. */
public class DatapointHOTF extends SkyBlockDatapoint<DatapointHOTF.PlayerHOTFData> {
    private static final Serializer<PlayerHOTFData> SERIALIZER = new Serializer<>() {
        @Override
        public String serialize(PlayerHOTFData value) {
            JSONArray trees = new JSONArray();
            for (SkillTreeState tree : value.treeStates) {
                trees.put(new JSONObject()
                        .put("levels", new JSONObject(tree.getLevels()))
                        .put("disabledNodes", new JSONArray(tree.getDisabledNodes()))
                        .putOpt("selectedAbility", tree.getSelectedAbility()));
            }
            return new JSONObject()
                    .put("treeStates", trees)
                    .put("abilityReadyAt", value.abilityReadyAt)
                    .put("lastDailyWishes", value.lastDailyWishes)
                    .put("giftDay", value.giftDay)
                    .put("gifts", value.gifts)
                    .toString();
        }

        @Override
        public PlayerHOTFData deserialize(String json) {
            PlayerHOTFData data = new PlayerHOTFData();
            if (json == null || json.isEmpty()) return data;
            JSONObject object = new JSONObject(json);
            data.abilityReadyAt = object.optLong("abilityReadyAt");
            data.lastDailyWishes = object.optLong("lastDailyWishes");
            data.giftDay = object.optLong("giftDay");
            data.gifts = object.optInt("gifts");
            JSONArray trees = object.optJSONArray("treeStates");
            if (trees == null) return data;
            for (int slot = 0; slot < Math.min(trees.length(), data.treeStates.length); slot++) {
                JSONObject saved = trees.getJSONObject(slot);
                SkillTreeState tree = data.treeStates[slot];
                JSONObject levels = saved.getJSONObject("levels");
                for (String perk : levels.keySet()) tree.setLevel(perk, levels.getInt(perk));
                HashSet<String> disabled = new HashSet<>();
                saved.getJSONArray("disabledNodes").forEach(perk -> disabled.add((String) perk));
                tree.setDisabledNodes(disabled);
                tree.setSelectedAbility(saved.optString("selectedAbility", null));
            }
            return data;
        }

        @Override
        public PlayerHOTFData clone(PlayerHOTFData value) {
            return deserialize(serialize(value));
        }
    };

    public DatapointHOTF(String key, PlayerHOTFData value) {
        super(key, value, SERIALIZER);
    }

    public DatapointHOTF(String key) {
        this(key, new PlayerHOTFData());
    }

    @Getter
    @Setter
    public static class PlayerHOTFData {
        private final SkillTreeState[] treeStates = new SkillTreeState[DatapointLoadouts.TREE_SLOT_COUNT];
        private long abilityReadyAt;
        private long lastDailyWishes;
        private long giftDay;
        private int gifts;

        public PlayerHOTFData() {
            for (int slot = 0; slot < treeStates.length; slot++) treeStates[slot] = new SkillTreeState();
        }

        public int giftsOn(long day) {
            return giftDay == day ? gifts : 0;
        }

        public void addGift(long day) {
            gifts = giftsOn(day) + 1;
            giftDay = day;
        }
    }
}
