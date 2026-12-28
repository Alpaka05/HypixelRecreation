package net.swofty.type.skyblockgeneric.item.upgrade;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler;
import net.swofty.type.generic.data.datapoints.DatapointLong;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.Nullable;

@Getter
@RequiredArgsConstructor
public enum Essence {
    CRIMSON("Crimson Essence", SkyBlockDataHandler.Data.CRIMSON_ESSENCE),
    FOREST("Forest Essence", SkyBlockDataHandler.Data.FOREST_ESSENCE);

    private static final long MAXIMUM = 2_000_000_000L;

    private final String displayName;
    private final SkyBlockDataHandler.Data data;

    public static @Nullable Essence byName(String name) {
        for (Essence essence : values()) {
            if (essence.name().equalsIgnoreCase(name)) return essence;
        }
        return null;
    }

    public long get(SkyBlockPlayer player) {
        return datapoint(player).getValue();
    }

    public void add(SkyBlockPlayer player, long amount) {
        DatapointLong datapoint = datapoint(player);
        datapoint.setValue(Math.clamp(datapoint.getValue() + amount, 0L, MAXIMUM));
    }

    private DatapointLong datapoint(SkyBlockPlayer player) {
        return player.getSkyblockDataHandler().get(data, DatapointLong.class);
    }
}
