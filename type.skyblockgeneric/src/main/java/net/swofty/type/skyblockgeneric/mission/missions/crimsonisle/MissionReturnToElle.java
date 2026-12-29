package net.swofty.type.skyblockgeneric.mission.missions.crimsonisle;

import net.swofty.type.skyblockgeneric.mission.MissionData;
import net.swofty.type.skyblockgeneric.mission.SkyBlockMission;
import net.swofty.type.skyblockgeneric.region.RegionType;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public class MissionReturnToElle extends SkyBlockMission {
    public static final String ID = "crimson_return_to_elle";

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
        mission.getObjectiveCompleteText(null).forEach(player::sendMessage);
    }

    @Override
    public Set<RegionType> getValidRegions() {
        return Set.of(RegionType.DRAGONTAIL, RegionType.DRAGONTAIL_TOWNSQUARE, RegionType.CHIEFS_HUT, RegionType.SCARLETON, RegionType.SCARLETON_PLAZA, RegionType.SCARLETON_COMMUNITY_CENTER);
    }

    @Override
    public Double getAttachedSkyBlockXP() {
        return 5D;
    }
}
