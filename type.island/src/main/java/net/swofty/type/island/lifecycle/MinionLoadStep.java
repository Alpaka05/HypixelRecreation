package net.swofty.type.island.lifecycle;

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
}
