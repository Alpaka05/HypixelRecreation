package net.swofty.type.dungeon.events;

import net.minestom.server.event.player.AsyncPlayerConfigurationEvent;
import net.minestom.server.event.player.PlayerDisconnectEvent;
import net.minestom.server.event.player.PlayerSpawnEvent;
import net.minestom.server.coordinate.Pos;
import net.swofty.commons.ServerType;
import net.swofty.type.dungeon.run.CatacombsGame;
import net.swofty.type.dungeon.run.CatacombsGames;
import net.swofty.type.dungeon.user.DungeonPlayer;
import net.swofty.type.generic.HypixelConst;
import net.swofty.type.generic.event.EventNodes;
import net.swofty.type.generic.event.HypixelEventClass;
import net.swofty.type.generic.event.phase.EventPhase;
import net.swofty.type.generic.event.phase.PhasedEvent;
import net.swofty.type.generic.redis.service.GameInformationHandler;

import java.util.UUID;

public class ActionPlayerJoin implements HypixelEventClass {
    @PhasedEvent(node = EventNodes.PLAYER, requireDataLoaded = false, phase = EventPhase.CONNECT)
    public void onConnect(AsyncPlayerConfigurationEvent event) {
        DungeonPlayer player = (DungeonPlayer) event.getPlayer();
        String gameId = GameInformationHandler.game.remove(player.getUuid());
        CatacombsGame game = gameId == null ? null : CatacombsGames.get(UUID.fromString(gameId));
        if (game == null) {
            event.setSpawningInstance(HypixelConst.getEmptyInstance());
            player.setRespawnPoint(new Pos(0, 100, 0));
            return;
        }
        player.setGame(game);
        event.setSpawningInstance(game.instance());
        player.setRespawnPoint(game.spawnPosition());
    }

    @PhasedEvent(node = EventNodes.PLAYER, requireDataLoaded = true, phase = EventPhase.GAMEPLAY)
    public void onSpawn(PlayerSpawnEvent event) {
        if (!event.isFirstSpawn()) return;
        DungeonPlayer player = (DungeonPlayer) event.getPlayer();
        CatacombsGame game = player.getGame();
        if (game == null) {
            player.sendMessage("<c>This dungeon no longer exists!");
            player.sendTo(ServerType.SKYBLOCK_DUNGEON_HUB);
            return;
        }
        game.join(player);
    }

    @PhasedEvent(node = EventNodes.PLAYER, requireDataLoaded = false, phase = EventPhase.GAMEPLAY)
    public void onDisconnect(PlayerDisconnectEvent event) {
        DungeonPlayer player = (DungeonPlayer) event.getPlayer();
        CatacombsGame game = player.getGame();
        if (game != null) game.leave(player);
    }
}
