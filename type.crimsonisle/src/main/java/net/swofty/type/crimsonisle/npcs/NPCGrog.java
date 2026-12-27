package net.swofty.type.crimsonisle.npcs;

import net.minestom.server.coordinate.Pos;
import net.swofty.type.crimsonisle.gui.GUIShopBrews;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.mission.missions.crimsonisle.MissionTalkToVillagers.Town;

public class NPCGrog extends CrimsonVillager {
    public NPCGrog() {
        super("<d>Grog", CrimsonLook.PIGLIN, Town.DRAGONTAIL, new Pos(-663.5, 107, -736.5),
                lines("Me Grog, you thirsty. Buy drink!"));
    }

    @Override
    protected void onGreeted(SkyBlockPlayer player) {
        onTalk(player);
    }

    @Override
    protected void onTalk(SkyBlockPlayer player) {
        player.openView(new GUIShopBrews("Grog"));
    }
}
