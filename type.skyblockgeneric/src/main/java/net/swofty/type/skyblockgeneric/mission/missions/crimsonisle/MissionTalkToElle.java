package net.swofty.type.skyblockgeneric.mission.missions.crimsonisle;

import net.minestom.server.coordinate.Pos;
import net.swofty.type.skyblockgeneric.mission.LocationAssociatedMission;
import net.swofty.type.skyblockgeneric.mission.MissionData;
import net.swofty.type.skyblockgeneric.mission.SkyBlockMission;
import net.swofty.type.skyblockgeneric.region.RegionType;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public class MissionTalkToElle extends SkyBlockMission implements LocationAssociatedMission {
    public static final String ID = "crimson_talk_to_elle";

    @Override
    public String getID() {
        return ID;
    }

    @Override
    public String getName() {
        return "Talk to Elle";
    }

    @Override
    public Map<String, Object> onStart(SkyBlockPlayer player, MissionData.ActiveMission mission) {
        mission.getNewObjectiveText().forEach(player::sendMessage);
        return new HashMap<>();
    }

    @Override
    public void onEnd(SkyBlockPlayer player, Map<String, Object> customData, MissionData.ActiveMission mission) {
        player.getMissionData().startMission(MissionBringElleItems.class);
    }

    @Override
    public Set<RegionType> getValidRegions() {
        return Set.of(RegionType.STRONGHOLD, RegionType.CRIMSON_ISLE);
    }

    @Override
    public Pos getLocation() {
        return new Pos(-364.5, 80, -476.5);
    }
}
