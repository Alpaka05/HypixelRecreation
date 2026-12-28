package net.swofty.type.skyblockgeneric.data.datapoints;

import lombok.Getter;
import lombok.NoArgsConstructor;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.item.Rarity;
import net.swofty.commons.skyblock.item.UnderstandableSkyBlockItem;
import net.swofty.commons.protocol.Serializer;
import net.swofty.type.skyblockgeneric.accessory.AccessoryPower;
import net.swofty.type.skyblockgeneric.data.SkyBlockDatapoint;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import org.jetbrains.annotations.Nullable;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class DatapointAccessoryBag extends SkyBlockDatapoint<DatapointAccessoryBag.PlayerAccessoryBag> {
    public static Serializer<DatapointAccessoryBag.PlayerAccessoryBag> serializer = new Serializer<>() {
        @Override
        public String serialize(DatapointAccessoryBag.PlayerAccessoryBag value) {
            JSONObject serialized = new JSONObject();

            serialized.put("discoveredAccessories", value.getDiscoveredAccessories().stream().map(ItemType::name).toList());

            for (Map.Entry<Integer, SkyBlockItem> entry : value.getAccessoryMap().entrySet()) {
                serialized.put(String.valueOf(entry.getKey()),
                        entry.getValue().toUnderstandable().serialize());
            }

            return serialized.toString();
        }

        @Override
        public DatapointAccessoryBag.PlayerAccessoryBag deserialize(String json) {
            JSONObject obj = new JSONObject(json);
            Map<Integer, SkyBlockItem> map = new HashMap<>();
            List<ItemType> discoveredAccessories = new ArrayList<>();

            for (String key : obj.keySet()) {
                if (key.equals("discoveredAccessories")) {
                    // Profiles saved before the list was stored as an array hold a string here
                    if (!(obj.get(key) instanceof JSONArray discovered)) continue;
                    for (Object o : discovered) {
                        ItemType type = ItemType.get(o.toString());
                        if (type != null) discoveredAccessories.add(type);
                    }
                    continue;
                }

                map.put(Integer.parseInt(key),
                        new SkyBlockItem(UnderstandableSkyBlockItem.deserialize(obj.getString(key))));
            }

            return new DatapointAccessoryBag.PlayerAccessoryBag(map, discoveredAccessories);
        }

        @Override
        public DatapointAccessoryBag.PlayerAccessoryBag clone(DatapointAccessoryBag.PlayerAccessoryBag value) {
            return new DatapointAccessoryBag.PlayerAccessoryBag(value.getAccessoryMap(), new ArrayList<>(value.getDiscoveredAccessories()));
        }
    };

    public DatapointAccessoryBag(String key, DatapointAccessoryBag.PlayerAccessoryBag value) {
        super(key, value, serializer);
    }

    public DatapointAccessoryBag(String key) {
        super(key, new DatapointAccessoryBag.PlayerAccessoryBag(), serializer);
    }

    @Getter
    @NoArgsConstructor
    public static class PlayerAccessoryBag {
        /** The statistics of the accessories are calculated on another thread. */
        private final Map<Integer, SkyBlockItem> accessoryMap = new ConcurrentHashMap<>();
        private List<ItemType> discoveredAccessories = new ArrayList<>();

        public PlayerAccessoryBag(Map<Integer, SkyBlockItem> accessoryMap, List<ItemType> discoveredAccessories) {
            this.accessoryMap.putAll(accessoryMap);
            this.discoveredAccessories = discoveredAccessories;
        }

        public @Nullable SkyBlockItem getInSlot(int slot) {
            return accessoryMap.get(slot);
        }

        public List<SkyBlockItem> getAllAccessories() {
            return List.copyOf(accessoryMap.values());
        }

        public List<SkyBlockItem> getUniqueAccessories() {
            return AccessoryPower.effective(accessoryMap.values());
        }

        public List<SkyBlockItem> getUniqueAccessories(Rarity rarity) {
            return getUniqueAccessories().stream()
                    .filter(accessory -> AccessoryPower.rarityOf(accessory) == rarity).toList();
        }

        public void addDiscoveredAccessory(ItemType type) {
            if (discoveredAccessories.contains(type)) return;
            discoveredAccessories.add(type);
        }

        public boolean hasDiscoveredAccessory(ItemType type) {
            return discoveredAccessories.contains(type);
        }

        public void removeFromSlot(int slot) {
            accessoryMap.remove(slot);
        }

        public void setInSlot(int slot, SkyBlockItem item) {
            accessoryMap.put(slot, item);
        }

        public void add(SkyBlockItem item) {
            int slot = 0;
            while (accessoryMap.containsKey(slot)) slot++;
            accessoryMap.put(slot, item);
        }
    }
}
