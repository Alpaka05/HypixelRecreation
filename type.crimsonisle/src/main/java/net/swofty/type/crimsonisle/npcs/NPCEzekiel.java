package net.swofty.type.crimsonisle.npcs;

import net.minestom.server.coordinate.Pos;
import net.swofty.type.crimsonisle.gui.GUIShopBrews;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.mission.missions.crimsonisle.MissionTalkToVillagers.Town;

public class NPCEzekiel extends CrimsonVillager {
    public NPCEzekiel() {
        super("<5>Ezekiel", CrimsonLook.WIZARD, Town.SCARLETON, new Pos(-27.5, 107, -770.5),
                lines("Try some of <5>Scarleton's <f>finest spirits!"));
    }

    @Override
    protected void onGreeted(SkyBlockPlayer player) {
        onTalk(player);
    }

    @Override
    protected void onTalk(SkyBlockPlayer player) {
        player.openView(new GUIShopBrews("Ezekiel"));
    }
}
