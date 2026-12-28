package net.swofty.type.dungeon;

import net.minestom.server.MinecraftServer;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.timer.TaskSchedule;
import net.swofty.commons.CustomWorlds;
import net.swofty.commons.ServerType;
import net.swofty.commons.ServiceType;
import net.swofty.type.game.game.GameObject;
import net.swofty.commons.protocol.objects.orchestrator.GameHeartbeatProtocol;
import net.swofty.commons.redis.RedisMessageHandler;
import net.swofty.proxyapi.ProxyService;
import net.swofty.type.generic.redis.RedisOriginServer;
import net.swofty.type.dungeon.redis.InstantiateDungeonHandler;
import net.swofty.type.dungeon.run.CatacombsGame;
import net.swofty.type.dungeon.run.CatacombsGames;
import net.swofty.type.dungeon.user.DungeonPlayer;
import net.swofty.type.generic.HypixelConst;
import net.swofty.type.generic.SkyBlockTypeLoader;
import net.swofty.type.generic.entity.npc.HypixelNPC;
import net.swofty.type.generic.event.HypixelEventClass;
import net.swofty.type.generic.tab.AreaServerModule;
import net.swofty.type.generic.tab.TablistManager;
import net.swofty.type.generic.tab.TablistModule;
import net.swofty.type.skyblockgeneric.SkyBlockGenericLoader;
import net.swofty.type.skyblockgeneric.tabmodules.AccountInformationModule;
import net.swofty.type.skyblockgeneric.tabmodules.SkyBlockPlayersOnlineModule;
import org.jetbrains.annotations.Nullable;
import org.tinylog.Logger;

import java.util.ArrayList;
import java.util.List;

/** Hosts Catacombs runs. Floors are generated on request of the orchestrator, there is no world file. */
public class TypeDungeonLoader implements SkyBlockTypeLoader {
    @Override
    public ServerType getType() {
        return ServerType.SKYBLOCK_DUNGEON;
    }

    @Override
    public void onInitialize(MinecraftServer server) {
        MinecraftServer.getConnectionManager().setPlayerProvider((connection, profile) -> {
            DungeonPlayer player = new DungeonPlayer(profile, connection);
            ServerType originServer = RedisOriginServer.consume(player.getUuid());
            if (originServer != null) player.setOriginServer(originServer);
            return player;
        });
        Logger.info("TypeDungeonLoader initialized!");
    }

    @Override
    public void afterInitialize(MinecraftServer server) {
        CatacombsGames.startCleanupTask();
        MinecraftServer.getSchedulerManager().buildTask(TypeDungeonLoader::sendHeartbeat)
                .delay(TaskSchedule.seconds(5)).repeat(TaskSchedule.seconds(1)).schedule();
    }

    private static void sendHeartbeat() {
        if (HypixelConst.getServerUUID() == null || HypixelConst.getShortenedServerName() == null) return;
        List<GameObject> games = new ArrayList<>();
        for (CatacombsGame game : CatacombsGames.all()) {
            GameObject object = new GameObject();
            object.setGameId(game.getId());
            object.setType(ServerType.SKYBLOCK_DUNGEON);
            object.setMap("generated");
            object.setGameTypeName(game.getFloor().floor().name());
            object.setAcceptingJoins(game.isAcceptingJoins());
            object.setInvolvedPlayers(new ArrayList<>(game.memberIds()));
            object.setDisconnectedPlayers(List.of());
            games.add(object);
        }
        new ProxyService(ServiceType.ORCHESTRATOR).handleRequest(new GameHeartbeatProtocol.HeartbeatMessage(
                HypixelConst.getServerUUID(), HypixelConst.getShortenedServerName(), ServerType.SKYBLOCK_DUNGEON,
                HypixelConst.getMaxPlayers(), MinecraftServer.getConnectionManager().getOnlinePlayers().size(),
                games, List.of(), CatacombsGames.remainingSlots()));
    }

    @Override
    public LoaderValues getLoaderValues() {
        return new LoaderValues(new Pos(0, 100, 0), false);
    }

    @Override
    public TablistManager getTablistManager() {
        return new TablistManager() {
            @Override
            public List<TablistModule> getModules() {
                return new ArrayList<>(List.of(
                        new SkyBlockPlayersOnlineModule(1),
                        new SkyBlockPlayersOnlineModule(2),
                        new AreaServerModule("tablist.server_info.area.dungeon"),
                        new AccountInformationModule()
                ));
            }
        };
    }

    @Override
    public List<HypixelEventClass> getTraditionalEvents() {
        return SkyBlockGenericLoader.loopThroughPackage(
                "net.swofty.type.dungeon.events", HypixelEventClass.class).toList();
    }

    @Override
    public List<HypixelEventClass> getCustomEvents() {
        return List.of();
    }

    @Override
    public List<HypixelNPC> getNPCs() {
        return List.of();
    }

    @Override
    public List<RedisMessageHandler<?, ?>> getProxyHandlers() {
        return List.of();
    }

    @Override
    public List<RedisMessageHandler<?, ?>> getServiceHandlers() {
        return List.of(new InstantiateDungeonHandler());
    }

    @Override
    public List<ServiceType> getRequiredServices() {
        return List.of(ServiceType.ORCHESTRATOR, ServiceType.PARTY, ServiceType.ITEM_TRACKER);
    }

    @Override
    public @Nullable CustomWorlds getMainInstance() {
        return null;
    }
}
