package net.swofty.type.crimsonisle.npcs;

import net.minestom.server.coordinate.Pos;
import net.swofty.type.skyblockgeneric.gui.inventories.blacksmith.GUIDungeonBlacksmith;
import net.swofty.type.skyblockgeneric.mission.missions.crimsonisle.MissionTalkToVillagers.Town;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

public class NPCAlwin extends CrimsonVillager {
    public NPCAlwin() {
        super("<c>Alwin", CrimsonLook.WIZARD, Town.SCARLETON, new Pos(-82.5, 92, -734.5),
                lines("Good tidings, <7>[player]<f>!",
                        "For a price, I can <a>upgrade <f>and <a>salvage <f>your items!"));
    }

    @Override
    protected void onGreeted(SkyBlockPlayer player) {
        onTalk(player);
    }

    @Override
    protected void onTalk(SkyBlockPlayer player) {
        player.openView(new GUIDungeonBlacksmith());
    }
}
