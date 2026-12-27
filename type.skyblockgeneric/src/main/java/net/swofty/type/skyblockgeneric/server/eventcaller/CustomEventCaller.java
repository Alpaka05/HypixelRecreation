package net.swofty.type.skyblockgeneric.server.eventcaller;

import net.swofty.type.generic.utility.ScheduleUtility;
import net.minestom.server.MinecraftServer;
import net.minestom.server.timer.Scheduler;
import net.minestom.server.timer.TaskSchedule;
import net.swofty.type.skyblockgeneric.SkyBlockGenericLoader;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.AbstractMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class CustomEventCaller {
    private static final Map<SkyBlockPlayer, PlayerValues> playerValuesCache = new ConcurrentHashMap<>();
    private static ServerValues serverValuesCache = null;

    public static void start() {
        Scheduler scheduler = MinecraftServer.getSchedulerManager();

        // Per Player Caller
        scheduler.submitTask(() -> {
            ScheduleUtility.forEachIsolated("player value events", SkyBlockGenericLoader.getLoadedPlayers(), player -> {
                PlayerValues previousValues = playerValuesCache.get(player);
                if (previousValues == null) {
                    playerValuesCache.put(player, new PlayerValues(player, PlayerValues.Value.getValues()));
                    return;
                }

                PlayerValues newValues = new PlayerValues(player, PlayerValues.Value.getValues());
                List<PlayerValues.Value> differentValues = previousValues.getDifferentValues(newValues);
                playerValuesCache.put(player, newValues);

                ScheduleUtility.forEachIsolated("player value events", differentValues, playerValue ->
                        playerValue.getConsumer().accept(player, safeEntry(
                                previousValues.getValue(playerValue),
                                newValues.getValue(playerValue)
                        )));
            });

            return TaskSchedule.seconds(1);
        });

        // Server Caller
        scheduler.submitTask(() -> {
            if (serverValuesCache == null) {
                serverValuesCache = new ServerValues(ServerValues.Value.getValues());
                return TaskSchedule.seconds(1);
            }

            ServerValues newValues = new ServerValues(ServerValues.Value.getValues());
            List<ServerValues.Value> differentValues = serverValuesCache.getDifferentValues(newValues);

            ServerValues previousValues = serverValuesCache;
            serverValuesCache = newValues;
            ScheduleUtility.forEachIsolated("server value events", differentValues, serverValue -> {
                if (serverValue.getShouldCall().apply(previousValues.getValue(serverValue), newValues.getValue(serverValue))) {
                    serverValue.getConsumer().accept(newValues.getValue(serverValue));
                }
            });
            return TaskSchedule.seconds(1);
        });
    }

    public static void clearCache(SkyBlockPlayer player) {
        playerValuesCache.remove(player);
    }

    public static <K, V> Map.Entry<K, V> safeEntry(K key, V value) {
        return new AbstractMap.SimpleEntry<>(key, value);
    }
}
