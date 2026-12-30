package net.swofty.type.skyblockgeneric.trapper;

import lombok.experimental.UtilityClass;
import net.swofty.type.generic.data.datapoints.DatapointInteger;
import net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

@UtilityClass
public class Pelts {
    public static int get(SkyBlockPlayer player) {
        return datapoint(player).getValue();
    }

    public static void add(SkyBlockPlayer player, int amount) {
        datapoint(player).setValue(get(player) + amount);
    }

    private static DatapointInteger datapoint(SkyBlockPlayer player) {
        return player.getSkyblockDataHandler().get(SkyBlockDataHandler.Data.PELTS, DatapointInteger.class);
    }
}
