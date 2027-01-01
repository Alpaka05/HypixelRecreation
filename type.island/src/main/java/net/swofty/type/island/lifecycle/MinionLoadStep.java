package net.swofty.type.island.lifecycle;

import net.swofty.commons.data.SwoftyData;
import net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler;
import net.swofty.type.skyblockgeneric.beacon.IslandBeacons;
import net.swofty.type.skyblockgeneric.beacon.IslandBeacon;
import net.swofty.type.skyblockgeneric.minion.IslandMinionData;
import net.swofty.type.skyblockgeneric.minion.MinionOfflineProduction;
import net.swofty.type.skyblockgeneric.user.island.IslandLifecycleContext;
import net.swofty.type.skyblockgeneric.user.island.IslandLifecyclePhase;
import net.swofty.type.skyblockgeneric.user.island.IslandLifecycleStep;
import org.tinylog.Logger;

import java.util.Map;

public class MinionLoadStep implements IslandLifecycleStep {
    @Override
    public IslandLifecyclePhase phase() {
        return IslandLifecyclePhase.LOAD;
    }

    @Override
    public int order() {
        return 10;
    }

    @Override
    public void run(IslandLifecycleContext context) {
        // Islands saved before the minions were structured hold them as plain text, which counts as no minions.
        Map<String, Object> rawData = (Map<String, Object>) context.island().getDatabase().get("minions", Map.of());
        IslandMinionData minionData = IslandMinionData.deserialize(rawData, context.island());

        minionData.setBeacon(beacon(context));
        context.island().setMinionData(minionData);

        long lastSaved = context.island().getLastSaved();
        long currentTime = System.currentTimeMillis();

        minionData.getMinions().forEach(minion -> {
            if (lastSaved != 0) {
                try {
                    MinionOfflineProduction.simulate(minion, context.island().getIslandInstance(), lastSaved, currentTime);
                } catch (RuntimeException exception) {
                    Logger.error(exception, "[{}] Failed to simulate the offline time of a {} minion",
                            context.island().getIslandID(), minion.getMinion());
                }
            }
            minion.spawnMinion(context.island().getIslandInstance());
        });
    }

    /** Guests can load an island while none of its owners is online. */
    private static IslandBeacon beacon(IslandLifecycleContext context) {
        if (!context.onlineMembers().isEmpty()) return IslandBeacons.of(context.onlineMembers().getFirst());
        if (context.memberProfiles().isEmpty()) return IslandBeacon.NONE;
        String stored = SwoftyData.profile().get(context.memberProfiles().getFirst(),
                SkyBlockDataHandler.Data.ISLAND_BEACON.coopField());
        return stored == null ? IslandBeacon.NONE : IslandBeacon.deserialize(stored);
    }
}
