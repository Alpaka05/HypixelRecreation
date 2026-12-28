package net.swofty.type.skyblockgeneric.fishing.ship;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointShipState;
import net.swofty.type.skyblockgeneric.fishing.item.FishingItemSupport;
import net.swofty.type.skyblockgeneric.fishing.rod.FishingShipPartSlot;
import net.swofty.type.skyblockgeneric.item.components.FishingShipPartComponent;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.Nullable;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class FishingShipService {

    public static DatapointShipState.ShipState getState(SkyBlockPlayer player) {
        return player.getSkyblockDataHandler().get(SkyBlockDataHandler.Data.SHIP_STATE, DatapointShipState.class).getValue();
    }

    public static @Nullable String getInstalledPart(SkyBlockPlayer player, FishingShipPartSlot slot) {
        DatapointShipState.ShipState state = getState(player);
        return switch (slot) {
            case HELM -> state.getHelm();
            case ENGINE -> state.getEngine();
            case HULL -> state.getHull();
        };
    }

    public static void installPart(SkyBlockPlayer player, String itemId, FishingShipPartComponent definition) {
        DatapointShipState.ShipState state = getState(player);
        switch (definition.getSlot()) {
            case HELM -> state.setHelm(itemId);
            case ENGINE -> state.setEngine(itemId);
            case HULL -> state.setHull(itemId);
        }
        player.getSkyblockDataHandler().get(SkyBlockDataHandler.Data.SHIP_STATE, DatapointShipState.class).setValue(state);
    }

    public static ItemStatistics getStatistics(DatapointShipState.ShipState state) {
        double fishingWisdom = 0;
        for (String part : new String[]{state.getHelm(), state.getEngine(), state.getHull()}) {
            FishingShipPartComponent definition = FishingItemSupport.getShipPart(part);
            if (definition != null) {
                fishingWisdom += definition.getFishingWisdom();
            }
        }
        return ItemStatistics.builder().withBase(ItemStatistic.FISHING_WISDOM, fishingWisdom).build();
    }

    public static void unlockDestination(SkyBlockPlayer player, String destinationId) {
        DatapointShipState.ShipState state = getState(player);
        state.unlockDestination(destinationId);
        player.getSkyblockDataHandler().get(SkyBlockDataHandler.Data.SHIP_STATE, DatapointShipState.class).setValue(state);
    }
}
