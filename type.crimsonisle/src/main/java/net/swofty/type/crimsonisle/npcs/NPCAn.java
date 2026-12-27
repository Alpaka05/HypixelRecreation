package net.swofty.type.crimsonisle.npcs;

import net.minestom.server.coordinate.Pos;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.crimsonisle.gui.GUIShopMaterials;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.mission.missions.crimsonisle.MissionTalkToVillagers.Town;

public class NPCAn extends CrimsonVillager {
    public NPCAn() {
        super("<d>An", CrimsonLook.PIGLIN, Town.DRAGONTAIL, new Pos(-621.5, 108, -741.5),
                lines());
    }

    @Override
    protected void onTalk(SkyBlockPlayer player) {
        player.openView(new GUIShopMaterials("An", ItemType.RED_SAND));
    }
}
