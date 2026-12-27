package net.swofty.type.skyblockgeneric.mission.missions.crimsonisle;

import net.swofty.type.skyblockgeneric.mission.MissionData;
import net.swofty.type.skyblockgeneric.mission.SkyBlockProgressMission;
import net.swofty.type.skyblockgeneric.region.RegionType;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class MissionTalkToVillagers extends SkyBlockProgressMission {
    public static final String ID = "crimson_talk_to_villagers";
    public static final int VILLAGERS_PER_TOWN = 4;

    public enum Town {
        SCARLETON,
        DRAGONTAIL
    }

    /**
     * Counts a conversation towards the mission.
     *
     * @return which of the town's four conversations this is (1-4), or 0 if it does not count because
     * the villager was already spoken to or the town is done
     */
    public static int talkTo(SkyBlockPlayer player, Town town, String villager) {
        MissionData.ActiveMission mission = player.getMissionData().getMission(ID).getKey();
        int conversation = recordVisit(mission.getCustomData(), town, villager);
        if (conversation == 0) return 0;

        mission.setMissionProgress(mission.getMissionProgress() + 1);
        mission.checkIfMissionEnded(player);
        return conversation;
    }

    public static boolean canTalkTo(SkyBlockPlayer player, Town town, String villager) {
        if (!player.getMissionData().isCurrentlyActive(ID)) return false;
        List<String> visited = visited(player.getMissionData().getMission(ID).getKey().getCustomData(), town);
        return visited.size() < VILLAGERS_PER_TOWN && !visited.contains(villager);
    }

    static int recordVisit(Map<String, Object> customData, Town town, String villager) {
        List<String> visited = visited(customData, town);
        if (visited.size() >= VILLAGERS_PER_TOWN || visited.contains(villager)) return 0;

        visited.add(villager);
        customData.put(town.name(), visited);
        return visited.size();
    }

    private static List<String> visited(Map<String, Object> customData, Town town) {
        List<String> visited = new ArrayList<>();
        if (customData.get(town.name()) instanceof List<?> stored) {
            stored.forEach(villager -> visited.add(String.valueOf(villager)));
        }
        return visited;
    }

    @Override
    public String getID() {
        return ID;
    }

    @Override
    public String getName() {
        return "Talk to Villagers from both Factions";
    }

    @Override
    public Map<String, Object> onStart(SkyBlockPlayer player, MissionData.ActiveMission mission) {
        mission.getNewObjectiveText().forEach(player::sendMessage);
        return new HashMap<>();
    }

    @Override
    public void onEnd(SkyBlockPlayer player, Map<String, Object> customData, MissionData.ActiveMission mission) {
        player.getMissionData().startMission(MissionReturnToElle.class);
    }

    @Override
    public Set<RegionType> getValidRegions() {
        return Set.of(RegionType.DRAGONTAIL, RegionType.DRAGONTAIL_TOWNSQUARE, RegionType.CHIEFS_HUT, RegionType.SCARLETON, RegionType.SCARLETON_PLAZA, RegionType.SCARLETON_COMMUNITY_CENTER);
    }

    @Override
    public int getMaxProgress() {
        return VILLAGERS_PER_TOWN * Town.values().length;
    }
}
