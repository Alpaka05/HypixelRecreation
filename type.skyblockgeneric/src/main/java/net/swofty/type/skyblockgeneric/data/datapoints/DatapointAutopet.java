package net.swofty.type.skyblockgeneric.data.datapoints;

import lombok.Getter;
import lombok.Setter;
import net.swofty.commons.protocol.Serializer;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.skyblockgeneric.autopet.AutopetException;
import net.swofty.type.skyblockgeneric.autopet.AutopetRule;
import net.swofty.type.skyblockgeneric.autopet.AutopetTrigger;
import net.swofty.type.skyblockgeneric.data.SkyBlockDatapoint;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class DatapointAutopet extends SkyBlockDatapoint<DatapointAutopet.AutopetData> {
    private static final Serializer<AutopetData> SERIALIZER = new Serializer<>() {
        @Override
        public String serialize(AutopetData value) {
            JSONArray rules = new JSONArray();
            for (AutopetRule rule : value.rules) {
                JSONArray exceptions = new JSONArray();
                for (AutopetRule.Except except : rule.exceptions()) {
                    exceptions.put(new JSONObject().put("type", except.type().name()).put("option", except.option()));
                }
                rules.put(new JSONObject().put("pet", rule.pet().name()).put("trigger", rule.trigger().name())
                        .put("option", rule.option()).put("exceptions", exceptions));
            }
            return new JSONObject().put("unlocked", value.unlockedRules).put("rules", rules).toString();
        }

        @Override
        public AutopetData deserialize(String serialized) {
            AutopetData data = new AutopetData();
            JSONObject json = new JSONObject(serialized);
            data.unlockedRules = json.optInt("unlocked");
            JSONArray rules = json.optJSONArray("rules", new JSONArray());
            for (int i = 0; i < rules.length(); i++) {
                JSONObject rule = rules.getJSONObject(i);
                ItemType pet = ItemType.get(rule.optString("pet"));
                AutopetTrigger trigger = rule.optEnum(AutopetTrigger.class, "trigger");
                if (pet == null || trigger == null) continue;
                data.rules.add(new AutopetRule(pet, trigger, rule.optString("option", null),
                        readExceptions(rule.optJSONArray("exceptions", new JSONArray()))));
            }
            return data;
        }

        private List<AutopetRule.Except> readExceptions(JSONArray json) {
            List<AutopetRule.Except> exceptions = new ArrayList<>();
            for (int i = 0; i < json.length(); i++) {
                JSONObject except = json.getJSONObject(i);
                AutopetException type = except.optEnum(AutopetException.class, "type");
                if (type != null) exceptions.add(new AutopetRule.Except(type, except.optString("option", null)));
            }
            return exceptions;
        }

        @Override
        public AutopetData clone(AutopetData value) {
            return deserialize(serialize(value));
        }
    };

    public DatapointAutopet(String key) {
        super(key, new AutopetData(), SERIALIZER);
    }

    @Getter
    public static class AutopetData {
        /** Read by events of any thread while the menu edits it. */
        private final List<AutopetRule> rules = new CopyOnWriteArrayList<>();
        @Setter
        private int unlockedRules;
        @Setter
        private volatile long lastActivation;
    }
}
