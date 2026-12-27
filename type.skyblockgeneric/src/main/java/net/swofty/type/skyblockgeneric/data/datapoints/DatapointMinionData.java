package net.swofty.type.skyblockgeneric.data.datapoints;

import net.swofty.commons.protocol.Serializer;
import net.swofty.type.skyblockgeneric.data.SkyBlockDatapoint;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class DatapointMinionData extends SkyBlockDatapoint<DatapointMinionData.ProfileMinionData> {

    public DatapointMinionData(String key, DatapointMinionData.ProfileMinionData value) {
        super(key, value, new Serializer<>() {
            @Override
            public String serialize(DatapointMinionData.ProfileMinionData value) {
                StringBuilder sb = new StringBuilder();
                sb.append("{");

                for (Map.Entry<String, List<Integer>> entry : value.craftedMinions) {
                    sb.append(entry.getKey()).append(":[");
                    entry.getValue().forEach(tier -> sb.append(tier).append(","));
                    if (sb.length() > 1) {
                        sb.deleteCharAt(sb.length() - 1);
                    }
                    sb.append("],");
                }

                if (sb.length() > 1) {
                    sb.deleteCharAt(sb.length() - 1);
                }
                sb.append("}");
                return sb.toString();
            }

            @Override
            public DatapointMinionData.ProfileMinionData deserialize(String json) {
                JSONObject jsonObject = new JSONObject(json);
                List<Map.Entry<String, List<Integer>>> craftedMinions = new ArrayList<>();
                for (String key : jsonObject.keySet()) {
                    List<Integer> list = new ArrayList<>();
                    for (Object object : jsonObject.getJSONArray(key)) {
                        list.add((int) object);
                    }
                    craftedMinions.add(Map.entry(key, list));
                }
                return new ProfileMinionData(craftedMinions);
            }

            @Override
            public ProfileMinionData clone(ProfileMinionData value) {
                return new ProfileMinionData(new ArrayList<>(value.craftedMinions));
            }
        });
    }

    public DatapointMinionData(String key) {
        this(key, new ProfileMinionData(new ArrayList<>()));
    }

    public void recordCraft(String minion, int tier) {
        ProfileMinionData minions = getValue();
        minions.addCraft(minion, tier);
        setValue(minions);
    }

    public record ProfileMinionData(List<Map.Entry<String, List<Integer>>> craftedMinions) {
        private static final int DEFAULT_SLOTS = 5;
        /** Unique crafts needed for each additional slot. */
        private static final List<Integer> CRAFTS_FOR_BONUS_SLOT = List.of(
                5, 15, 30, 50, 75, 100, 125, 150, 175, 200, 225,
                250, 275, 300, 350, 400, 450, 500, 550, 600, 650, 700);

        /** Every tier of every minion counts once. */
        public int getUniqueMinions() {
            return craftedMinions.stream().mapToInt(minion -> (int) minion.getValue().stream().distinct().count()).sum();
        }

        public int getSlots() {
            int crafted = getUniqueMinions();
            return DEFAULT_SLOTS + (int) CRAFTS_FOR_BONUS_SLOT.stream().filter(needed -> crafted >= needed).count();
        }

        public void addCraft(String minion, int tier) {
            List<Integer> tiers = new ArrayList<>();
            craftedMinions.stream().filter(crafted -> crafted.getKey().equals(minion))
                    .forEach(crafted -> tiers.addAll(crafted.getValue()));
            if (tiers.contains(tier)) return;

            tiers.add(tier);
            craftedMinions.removeIf(crafted -> crafted.getKey().equals(minion));
            craftedMinions.add(Map.entry(minion, tiers));
        }
    }
}
