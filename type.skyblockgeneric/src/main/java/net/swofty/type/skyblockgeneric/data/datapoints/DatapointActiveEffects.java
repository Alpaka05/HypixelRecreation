package net.swofty.type.skyblockgeneric.data.datapoints;

import net.swofty.commons.protocol.Serializer;
import net.swofty.type.skyblockgeneric.data.SkyBlockDatapoint;
import net.swofty.type.skyblockgeneric.potion.ActiveEffects;

public class DatapointActiveEffects extends SkyBlockDatapoint<ActiveEffects> {
    private static final Serializer<ActiveEffects> SERIALIZER = new Serializer<>() {
        @Override
        public String serialize(ActiveEffects value) {
            return value.serialize();
        }

        @Override
        public ActiveEffects deserialize(String json) {
            return ActiveEffects.deserialize(json);
        }

        @Override
        public ActiveEffects clone(ActiveEffects value) {
            return ActiveEffects.deserialize(value.serialize());
        }
    };

    public DatapointActiveEffects(String key, ActiveEffects value) {
        super(key, value, SERIALIZER);
    }

    public DatapointActiveEffects(String key) {
        this(key, new ActiveEffects());
    }
}
