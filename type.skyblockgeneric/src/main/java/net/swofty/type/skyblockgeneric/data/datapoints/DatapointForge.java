package net.swofty.type.skyblockgeneric.data.datapoints;

import net.swofty.commons.protocol.Serializer;
import net.swofty.commons.skyblock.item.UnderstandableSkyBlockItem;
import net.swofty.type.skyblockgeneric.data.SkyBlockDatapoint;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import org.json.JSONObject;

import java.util.Map;
import java.util.TreeMap;

public class DatapointForge extends SkyBlockDatapoint<DatapointForge.PlayerForge> {
    private static final Serializer<PlayerForge> SERIALIZER = new Serializer<>() {
        @Override
        public String serialize(PlayerForge value) {
            JSONObject json = new JSONObject();
            value.processes().forEach((slot, process) -> json.put(String.valueOf(slot), new JSONObject()
                    .put("item", process.item().toUnderstandable().serialize())
                    .put("finishesAt", process.finishesAt())));
            return json.toString();
        }

        @Override
        public PlayerForge deserialize(String json) {
            JSONObject object = new JSONObject(json);
            Map<Integer, Process> processes = new TreeMap<>();
            for (String slot : object.keySet()) {
                JSONObject process = object.getJSONObject(slot);
                processes.put(Integer.parseInt(slot), new Process(
                        new SkyBlockItem(UnderstandableSkyBlockItem.deserialize(process.getString("item"))),
                        process.getLong("finishesAt")));
            }
            return new PlayerForge(processes);
        }

        @Override
        public PlayerForge clone(PlayerForge value) {
            return new PlayerForge(new TreeMap<>(value.processes()));
        }
    };

    public DatapointForge(String key, PlayerForge value) {
        super(key, value, SERIALIZER);
    }

    public DatapointForge(String key) {
        this(key, new PlayerForge(new TreeMap<>()));
    }

    /** What is being forged, by the index of the forge slot. */
    public record PlayerForge(Map<Integer, Process> processes) {
    }

    public record Process(SkyBlockItem item, long finishesAt) {
        public long remainingMillis() {
            return Math.max(0, finishesAt - System.currentTimeMillis());
        }

        public boolean isFinished() {
            return remainingMillis() == 0;
        }
    }
}
