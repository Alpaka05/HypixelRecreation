package net.swofty.type.crimsonisle.npcs;

import net.minestom.server.coordinate.Pos;
import net.swofty.type.crimsonisle.gui.GUIShopEngineer;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

public class NPCDesperateEngineer extends CrimsonVillager {
    public NPCDesperateEngineer() {
        super("Desperate Engineer", CrimsonLook.ENGINEER, null, new Pos(-289.5, 127, -982.7),
                lines("I hate Blazes. Blazes are terrible. Blazes hurt. Blazes make me cry."));
    }

    @Override
    protected void onGreeted(SkyBlockPlayer player) {
        onTalk(player);
    }

    @Override
    protected void onTalk(SkyBlockPlayer player) {
        player.openView(new GUIShopEngineer("Desperate Engineer"));
    }
}
