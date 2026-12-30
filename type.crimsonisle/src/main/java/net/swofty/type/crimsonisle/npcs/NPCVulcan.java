package net.swofty.type.crimsonisle.npcs;

import net.minestom.server.coordinate.Pos;
import net.swofty.type.skyblockgeneric.gui.inventories.essence.EssenceShop;
import net.swofty.type.skyblockgeneric.gui.inventories.essence.GUIEssencePerkShop;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

public class NPCVulcan extends CrimsonVillager {
    public NPCVulcan() {
        super("<c>Vulcan", CrimsonLook.WIZARD, null, new Pos(-363.5, 114, -1030.5),
                lines("Do you really have what it takes to fight <c>Kuudra<f>?",
                        "Because if you don't... I have exactly what you need!",
                        "I'm the <d>Crimson Essence<f> guy, but you can call me <c>Vulcan<f>."));
    }

    @Override
    protected void onTalk(SkyBlockPlayer player) {
        player.openView(new GUIEssencePerkShop(EssenceShop.CRIMSON));
    }
}
