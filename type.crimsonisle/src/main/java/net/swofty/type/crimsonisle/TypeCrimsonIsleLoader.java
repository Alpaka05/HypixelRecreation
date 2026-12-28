package net.swofty.type.crimsonisle;

import net.minestom.server.MinecraftServer;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.network.packet.server.play.ParticlePacket;
import net.minestom.server.particle.Particle;
import net.minestom.server.timer.TaskSchedule;
import net.swofty.commons.CustomWorlds;
import net.swofty.commons.ServerType;
import net.swofty.commons.ServiceType;
import net.swofty.commons.redis.RedisMessageHandler;
import net.swofty.type.crimsonisle.npcs.CrimsonVillager;
import net.swofty.type.crimsonisle.npcs.NPCElle;
import net.swofty.type.crimsonisle.dojo.DojoManager;
import net.swofty.type.crimsonisle.faction.RescueMission;
import net.swofty.type.crimsonisle.faction.TownBoard;
import net.swofty.type.crimsonisle.npcs.faction.RescueGuard;
import net.swofty.type.crimsonisle.kuudra.KuudraPlayer;
import net.swofty.type.crimsonisle.kuudra.KuudraRuns;
import net.swofty.type.generic.redis.RedisOriginServer;
import net.swofty.type.crimsonisle.matriarch.Matriarch;
import net.swofty.type.crimsonisle.miniboss.CrimsonMinibossManager;
import net.swofty.type.generic.HypixelConst;
import net.swofty.type.generic.tab.AreaServerModule;
import net.swofty.type.generic.SkyBlockTypeLoader;
import net.swofty.type.generic.entity.npc.HypixelNPC;
import net.swofty.type.generic.event.HypixelEventClass;
import net.swofty.type.generic.tab.TablistManager;
import net.swofty.type.generic.tab.TablistModule;
import net.swofty.type.skyblockgeneric.SkyBlockGenericLoader;
import net.swofty.type.skyblockgeneric.mission.missions.crimsonisle.MissionTalkToVillagers;
import net.swofty.type.skyblockgeneric.fishing.lava.BlazingVolcano;
import net.swofty.type.skyblockgeneric.tabmodules.AccountInformationModule;
import net.swofty.type.skyblockgeneric.tabmodules.SkyBlockPlayersOnlineModule;
import org.jetbrains.annotations.Nullable;
import org.tinylog.Logger;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class TypeCrimsonIsleLoader implements SkyBlockTypeLoader {
    private static final double VILLAGER_MARKER_DISTANCE = 32;

    @Override
    public ServerType getType() {
        return ServerType.SKYBLOCK_CRIMSON_ISLE;
    }

    @Override
    public void onInitialize(MinecraftServer server) {
        MinecraftServer.getConnectionManager().setPlayerProvider((connection, profile) -> {
            KuudraPlayer player = new KuudraPlayer(profile, connection);
            ServerType originServer = RedisOriginServer.consume(player.getUuid());
            if (originServer != null) player.setOriginServer(originServer);
            return player;
        });
        Logger.info("TypeCrimsonIsleLoader initialized!");
    }

    @Override
    public void afterInitialize(MinecraftServer server) {
        BlazingVolcano.start(HypixelConst.getInstanceContainer());
        MinecraftServer.getSchedulerManager().scheduleTask(TypeCrimsonIsleLoader::markWantedVillagers,
                TaskSchedule.seconds(1), TaskSchedule.seconds(1));
        CrimsonMinibossManager.initialize(HypixelConst.getInstanceContainer());
        TownBoard.spawnAll(HypixelConst.getInstanceContainer());
        RescueMission.initialize();
        DojoManager.initialize();
        KuudraRuns.initialize();
        Matriarch.start(HypixelConst.getInstanceContainer());
    }

    private static void markWantedVillagers() {
        SkyBlockGenericLoader.getLoadedPlayers().stream()
                .filter(player -> player.getMissionData().isCurrentlyActive(MissionTalkToVillagers.ID))
                .forEach(player -> HypixelNPC.getRegisteredNPCs().forEach(npc -> {
                    if (!(npc instanceof CrimsonVillager villager)) return;
                    Pos position = villager.getParameters().position(player);
                    if (position.distanceSquared(player.getPosition()) > VILLAGER_MARKER_DISTANCE * VILLAGER_MARKER_DISTANCE) return;
                    if (!villager.isWantedByElle(player)) return;
                    player.sendPacket(new ParticlePacket(Particle.HAPPY_VILLAGER, false, false,
                            position.x(), position.y() + 2.8, position.z(), 0.25f, 0.2f, 0.25f, 0f, 5));
                }));
    }

    @Override
    public LoaderValues getLoaderValues() {
        return new LoaderValues(
            (type) -> new Pos(-360.5, 80, -430.5, -180, 0), // Spawn position
                true // Announce death messages
        );
    }

    public TablistManager getTablistManager() {
        return new TablistManager() {
            @Override
            public List<TablistModule> getModules() {
                return new ArrayList<>(List.of(
                        new SkyBlockPlayersOnlineModule(1),
                        new SkyBlockPlayersOnlineModule(2),
                        new AreaServerModule("tablist.server_info.area.crimson_isle"),
                        new AccountInformationModule()
                ));
            }
        };
    }

    @Override
    public List<HypixelEventClass> getTraditionalEvents() {
        return SkyBlockGenericLoader.loopThroughPackage(
                "net.swofty.type.crimsonisle.events",
                HypixelEventClass.class
        ).collect(Collectors.toList());
    }

    @Override
    public List<HypixelEventClass> getCustomEvents() {
        return new ArrayList<>();
    }

    @Override
    public List<HypixelNPC> getNPCs() {
        List<HypixelNPC> npcs = new ArrayList<>(SkyBlockGenericLoader.loopThroughPackage(
                "net.swofty.type.crimsonisle.npcs",
                HypixelNPC.class
        ).toList());
        npcs.addAll(NPCElle.createAll());
        npcs.addAll(RescueGuard.createAll());
        return npcs;
    }


    @Override
    public List<RedisMessageHandler<?, ?>> getProxyHandlers() {
        return List.of();
    }

    @Override
    public List<ServiceType> getRequiredServices() {
        return new ArrayList<>();
    }

    @Override
    public @Nullable CustomWorlds getMainInstance() {
        return CustomWorlds.SKYBLOCK_CRIMSON_ISLE;
    }
}
