package net.swofty.type.dungeon.run;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.minestom.server.MinecraftServer;
import net.minestom.server.timer.TaskSchedule;
import net.swofty.dungeons.catacombs.CatacombsAPI;
import net.swofty.dungeons.catacombs.CatacombsFloor;
import net.swofty.dungeons.catacombs.CatacombsMode;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** The dungeon runs hosted by this server. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class CatacombsGames {
    private static final int MAX_GAMES = 4;
    private static final Map<UUID, CatacombsGame> GAMES = new ConcurrentHashMap<>();

    /** @param mode {@code <mode>:<floor>:<party size>}, as built by the queue */
    public static CatacombsGame create(String mode) {
        if (remainingSlots() == 0) throw new IllegalStateException("This server is full");
        String[] parts = mode.split(":");
        CatacombsGame game = new CatacombsGame(CatacombsAPI.floor(
                CatacombsFloor.valueOf(parts[1]), CatacombsMode.valueOf(parts[0])), Integer.parseInt(parts[2]));
        GAMES.put(game.getId(), game);
        return game;
    }

    public static @Nullable CatacombsGame get(UUID id) {
        return GAMES.get(id);
    }


    public static Collection<CatacombsGame> all() {
        return List.copyOf(GAMES.values());
    }

    public static int remainingSlots() {
        return Math.max(0, MAX_GAMES - GAMES.size());
    }

    public static void startCleanupTask() {
        MinecraftServer.getSchedulerManager().buildTask(() -> {
            for (CatacombsGame game : GAMES.values()) {
                if (game.disposeIfEmpty()) GAMES.remove(game.getId());
            }
        }).repeat(TaskSchedule.seconds(1)).schedule();
    }
}
