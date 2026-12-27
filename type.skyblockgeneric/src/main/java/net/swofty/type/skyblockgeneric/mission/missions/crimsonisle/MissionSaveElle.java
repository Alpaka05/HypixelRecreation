package net.swofty.type.skyblockgeneric.mission.missions.crimsonisle;

import net.minestom.server.coordinate.Pos;
import net.minestom.server.timer.Scheduler;
import net.minestom.server.timer.Task;
import net.minestom.server.timer.TaskSchedule;
import net.swofty.commons.ServerType;
import net.swofty.type.generic.HypixelConst;
import net.swofty.type.generic.event.EventNodes;
import net.swofty.type.generic.event.phase.EventPhase;
import net.swofty.type.generic.event.phase.PhasedEvent;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.crimsonisle.MobElleBlaze;
import net.swofty.type.skyblockgeneric.event.custom.PlayerKilledSkyBlockMobEvent;
import net.swofty.type.skyblockgeneric.event.custom.PlayerRegionChangeEvent;
import net.swofty.type.skyblockgeneric.mission.LocationAssociatedMission;
import net.swofty.type.skyblockgeneric.mission.MissionData;
import net.swofty.type.skyblockgeneric.mission.MissionRepeater;
import net.swofty.type.skyblockgeneric.mission.SkyBlockProgressMission;
import net.swofty.type.skyblockgeneric.region.RegionType;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.stream.Collectors;

public class MissionSaveElle extends SkyBlockProgressMission implements LocationAssociatedMission, MissionRepeater {
    public static final String ID = "crimson_save_elle";

    private static final Pos ELLE = new Pos(-364.5, 80, -476.5);
    private static final double SPAWN_DISTANCE = 48;
    private static final List<Pos> BLAZE_POSITIONS = List.of(
            new Pos(-358.5, 82, -480.5),
            new Pos(-360.5, 83, -483.5),
            new Pos(-362.5, 82, -484.5)
    );
    private static final Map<UUID, List<MobElleBlaze>> BLAZES = new ConcurrentHashMap<>();

    @PhasedEvent(node = EventNodes.CUSTOM, requireDataLoaded = false, phase = EventPhase.GAMEPLAY)
    public void onRegionChange(PlayerRegionChangeEvent event) {
        if (HypixelConst.getTypeLoader().getType() != ServerType.SKYBLOCK_CRIMSON_ISLE) return;
        MissionData data = event.getPlayer().getMissionData();
        if (data.isCurrentlyActive(ID) || data.hasCompleted(ID)) return;

        data.setSkyBlockPlayer(event.getPlayer());
        data.startMission(MissionSaveElle.class);
    }

    @PhasedEvent(node = EventNodes.CUSTOM, requireDataLoaded = false, phase = EventPhase.GAMEPLAY)
    public void onKilledBlaze(PlayerKilledSkyBlockMobEvent event) {
        if (!(event.getKilledMob() instanceof MobElleBlaze)) return;
        MissionData data = event.getPlayer().getMissionData();
        if (!data.isCurrentlyActive(ID)) return;

        MissionData.ActiveMission mission = data.getMission(ID).getKey();
        mission.setMissionProgress(mission.getMissionProgress() + 1);
        mission.checkIfMissionEnded(event.getPlayer());
    }

    @Override
    public Task getTask(Scheduler scheduler) {
        return scheduler.scheduleTask(this::updateBlazes, TaskSchedule.seconds(1), TaskSchedule.seconds(1));
    }

    private void updateBlazes() {
        if (HypixelConst.getTypeLoader().getType() != ServerType.SKYBLOCK_CRIMSON_ISLE) return;

        Map<UUID, SkyBlockPlayer> fighting = getPlayersWithMissionActive().stream()
                .filter(player -> player.getPosition().distanceSquared(ELLE) <= SPAWN_DISTANCE * SPAWN_DISTANCE)
                .collect(Collectors.toMap(SkyBlockPlayer::getUuid, Function.identity(), (first, _) -> first));

        BLAZES.entrySet().removeIf(entry -> {
            if (fighting.containsKey(entry.getKey())) return false;
            entry.getValue().stream().filter(blaze -> !blaze.isDead()).forEach(MobElleBlaze::despawnQuietly);
            return true;
        });

        fighting.values().forEach(player -> {
            List<MobElleBlaze> blazes = BLAZES.computeIfAbsent(player.getUuid(), _ -> new ArrayList<>());
            blazes.removeIf(blaze -> blaze.isDead() || blaze.isRemoved());

            int remaining = getMaxProgress() - player.getMissionData().getMission(ID).getKey().getMissionProgress();
            while (blazes.size() < remaining) {
                MobElleBlaze blaze = new MobElleBlaze();
                blaze.setInstance(HypixelConst.getInstanceContainer(), BLAZE_POSITIONS.get(blazes.size()));
                blazes.add(blaze);
            }
        });
    }

    @Override
    public String getID() {
        return ID;
    }

    @Override
    public String getName() {
        return "Help Elle defeat the Blazes";
    }

    @Override
    public Map<String, Object> onStart(SkyBlockPlayer player, MissionData.ActiveMission mission) {
        mission.getNewObjectiveText().forEach(player::sendMessage);
        return new HashMap<>();
    }

    @Override
    public void onEnd(SkyBlockPlayer player, Map<String, Object> customData, MissionData.ActiveMission mission) {
        player.getMissionData().startMission(MissionTalkToElle.class);
    }

    @Override
    public Set<RegionType> getValidRegions() {
        return Set.of(RegionType.STRONGHOLD, RegionType.CRIMSON_ISLE);
    }

    @Override
    public int getMaxProgress() {
        return 3;
    }

    @Override
    public Pos getLocation() {
        return ELLE;
    }
}
