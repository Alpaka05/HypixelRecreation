package net.swofty.type.skyblockgeneric.data.datapoints;

import net.swofty.commons.protocol.Serializer;
import net.swofty.type.skyblockgeneric.beacon.IslandBeacon;
import net.swofty.type.skyblockgeneric.data.SkyBlockDatapoint;

public class DatapointIslandBeacon extends SkyBlockDatapoint<IslandBeacon> {
    private static final Serializer<IslandBeacon> SERIALIZER = new Serializer<>() {
        @Override
        public String serialize(IslandBeacon value) {
            return value.serialize();
        }

        @Override
        public IslandBeacon deserialize(String json) {
            return IslandBeacon.deserialize(json);
        }

        @Override
        public IslandBeacon clone(IslandBeacon value) {
            return value;
        }
    };

    public DatapointIslandBeacon(String key, IslandBeacon value) {
        super(key, value, SERIALIZER);
    }

    public DatapointIslandBeacon(String key) {
        this(key, IslandBeacon.NONE);
    }
}
