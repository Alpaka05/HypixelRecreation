package net.swofty.type.skyblockgeneric.data.datapoints;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.protocol.Serializer;
import net.swofty.type.skyblockgeneric.data.SkyBlockDatapoint;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.components.RuneComponent;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class DatapointItemsInSacks extends SkyBlockDatapoint<DatapointItemsInSacks.PlayerItemsInSacks> {
    private static final String RUNE_LEVEL_SEPARATOR = ";";

    public DatapointItemsInSacks(String key, PlayerItemsInSacks value) {
        super(key, value, new Serializer<>() {
            public String serialize(PlayerItemsInSacks value) {
                StringBuilder sb = new StringBuilder();
                sb.append("{");
                for (Map.Entry<ItemType, Integer> entry : value.items.entrySet()) {
                    sb.append("\"").append(entry.getKey().toString()).append("\":").append(entry.getValue()).append(",");
                }
                for (Map.Entry<String, Integer> entry : value.runes.entrySet()) {
                    sb.append("\"").append(entry.getKey()).append("\":").append(entry.getValue()).append(",");
                }
                if (sb.charAt(sb.length() - 1) == ',') {
                    sb.deleteCharAt(sb.length() - 1);
                }
                sb.append("}");
                return sb.toString();
            }

            @Override
            public PlayerItemsInSacks deserialize(String json) {
                JSONObject jsonObject = new JSONObject(json);
                PlayerItemsInSacks sacks = new PlayerItemsInSacks(new HashMap<>());
                for (String key : jsonObject.keySet()) {
                    if (key.contains(RUNE_LEVEL_SEPARATOR)) sacks.runes.put(key, jsonObject.getInt(key));
                    else sacks.items.put(ItemType.valueOf(key), jsonObject.getInt(key));
                }
                return sacks;
            }

            @Override
            public PlayerItemsInSacks clone(PlayerItemsInSacks value) {
                PlayerItemsInSacks copy = new PlayerItemsInSacks(new HashMap<>(value.items));
                copy.runes.putAll(value.runes);
                return copy;
            }
        });
    }

    public DatapointItemsInSacks(String key) {
        this(key, new PlayerItemsInSacks(new HashMap<>()));
    }

    @Getter
    @RequiredArgsConstructor
    public static class PlayerItemsInSacks {
        private final Map<ItemType, Integer> items;
        /** Runes by type and level, such as {@code BLOOD_RUNE;2}. */
        private final Map<String, Integer> runes = new HashMap<>();

        public void set(ItemType type, int amount) {
            items.put(type, amount);
        }

        public void increase(ItemType type, Integer amount) {
            items.put(type, getAmount(type) + amount);
        }

        public void decrease(ItemType type, Integer amount) {
            items.put(type, getAmount(type) - amount);
        }

        public Integer getAmount(ItemType item) {
            return items.getOrDefault(item, 0);
        }

        public int getAmount(SkyBlockItem item) {
            return item.hasComponent(RuneComponent.class) ? runes.getOrDefault(runeKey(item), 0)
                    : getAmount(item.getAttributeHandler().getPotentialType());
        }

        public void increase(SkyBlockItem item, int amount) {
            if (item.hasComponent(RuneComponent.class)) runes.merge(runeKey(item), amount, Integer::sum);
            else increase(item.getAttributeHandler().getPotentialType(), amount);
        }

        public void decrease(SkyBlockItem item, int amount) {
            increase(item, -amount);
        }

        private static String runeKey(SkyBlockItem rune) {
            return rune.getAttributeHandler().getTypeAsString() + RUNE_LEVEL_SEPARATOR + rune.getAttributeHandler().getRuneLevel();
        }
    }
}
