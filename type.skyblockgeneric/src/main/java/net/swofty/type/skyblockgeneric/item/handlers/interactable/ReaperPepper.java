package net.swofty.type.skyblockgeneric.item.handlers.interactable;

import lombok.experimental.UtilityClass;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.generic.data.datapoints.DatapointInteger;
import net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.List;

@UtilityClass
public class ReaperPepper {
    private static final List<String> MESSAGES = List.of(
            "<a>You've eaten a reaper pepper, it's delicious!",
            "<a>You've eaten a reaper pepper, it's uh... really hot.",
            "<a>You've eaten a reaper pepper and begun regretting this decision.",
            "<a>You've eaten a reaper pepper, where is the MILK??",
            "<a>You've eaten a reaper pepper, you feel death creeping up in your spine. Your whole life flashes by. Is this what it means to be endgame?"
    );

    public static void eat(SkyBlockPlayer player) {
        DatapointInteger eaten = datapoint(player);
        if (eaten.getValue() >= MESSAGES.size()) {
            player.sendMessage("<c>You have already eaten the maximum number of reaper peppers!");
            player.sendMessage("<c>You may want to visit a hospital ASAP.");
            return;
        }
        player.setItemInMainHand(player.getItemInMainHand().consume(1));
        player.sendMessage(MESSAGES.get(eaten.getValue()));
        eaten.setValue(eaten.getValue() + 1);
    }

    public static ItemStatistics getStatistics(SkyBlockPlayer player) {
        double eaten = datapoint(player).getValue();
        return ItemStatistics.builder().withBase(ItemStatistic.HEALTH, eaten).withBase(ItemStatistic.COLD_RESISTANCE, eaten).build();
    }

    private static DatapointInteger datapoint(SkyBlockPlayer player) {
        return player.getSkyblockDataHandler().get(SkyBlockDataHandler.Data.REAPER_PEPPERS_EATEN, DatapointInteger.class);
    }
}
