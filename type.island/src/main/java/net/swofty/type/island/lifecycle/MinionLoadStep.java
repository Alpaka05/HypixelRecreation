package net.swofty.type.island.lifecycle;

import net.swofty.type.skyblockgeneric.minion.IslandMinionData;
import net.swofty.type.skyblockgeneric.minion.MinionOfflineProduction;
import net.swofty.type.skyblockgeneric.user.island.IslandLifecycleContext;
import net.swofty.type.skyblockgeneric.user.island.IslandLifecyclePhase;
import net.swofty.type.skyblockgeneric.user.island.IslandLifecycleStep;
import org.bson.Document;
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
        Document document = context.island().getDatabase().getDocument();
        Map<String, Object> rawData = document == null ? null : (Map<String, Object>) document.get("minions");

        IslandMinionData minionData = rawData == null
                ? new IslandMinionData(context.island())
                : IslandMinionData.deserialize(rawData, context.island());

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
