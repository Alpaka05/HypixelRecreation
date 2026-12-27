package net.swofty.type.skyblockgeneric.mission.missions.crimsonisle;

import net.minestom.server.coordinate.Pos;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.skyblockgeneric.mission.LocationAssociatedMission;
import net.swofty.type.skyblockgeneric.mission.MissionData;
import net.swofty.type.skyblockgeneric.mission.SkyBlockMission;
import net.swofty.type.skyblockgeneric.region.RegionType;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class MissionBringElleItems extends SkyBlockMission implements LocationAssociatedMission {
    public static final String ID = "crimson_bring_elle_items";

    private static final List<RequiredItem> REQUIRED_ITEMS = List.of(
            new RequiredItem(ItemType.BLAZE_ASHES, 3),
            new RequiredItem(ItemType.MAGMA_CHUNK, 4),
            new RequiredItem(ItemType.SPECTRE_DUST, 2)
    );

    private record RequiredItem(ItemType type, int amount) {
    }

    /**
     * Hands every requested item over, or none of them if the player is missing some.
     */
    public static boolean takeItems(SkyBlockPlayer player) {
        for (RequiredItem required : REQUIRED_ITEMS) {
            if (player.getAmountInInventory(required.type()) < required.amount()) return false;
        }
        for (RequiredItem required : REQUIRED_ITEMS) {
            player.takeItem(required.type(), required.amount());
            player.sendMessage("<c>-{} {}", required.amount(), required.type().getDisplayName());
        }
        return true;
    }

    @Override
    public String getID() {
        return ID;
    }

    @Override
    public String getName() {
        return "Bring Elle the items";
    }

    @Override
    public Map<String, Object> onStart(SkyBlockPlayer player, MissionData.ActiveMission mission) {
        mission.getNewObjectiveText().forEach(player::sendMessage);
        return new HashMap<>();
    }

    @Override
    public void onEnd(SkyBlockPlayer player, Map<String, Object> customData, MissionData.ActiveMission mission) {
        player.getMissionData().startMission(MissionExploreCrimsonIsle.class);
    }

    @Override
    public Set<RegionType> getValidRegions() {
        return Set.of(RegionType.STRONGHOLD, RegionType.CRIMSON_ISLE, RegionType.CRIMSON_FIELDS);
    }

    @Override
    public Pos getLocation() {
        return new Pos(-360.5, 86, -517.5);
    }
}
