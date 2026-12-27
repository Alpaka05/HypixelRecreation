package net.swofty.type.crimsonisle.npcs;

import net.minestom.server.coordinate.Pos;
import net.swofty.type.crimsonisle.gui.GUIShopMinions;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

public class NPCMarthos extends CrimsonVillager {
    public NPCMarthos() {
        super("<d>Marthos", CrimsonLook.PIGLIN, null, new Pos(-644.5, 101, -825.5),
                lines("Evening, adventurer!",
                        "Wait, is it? I'm not sure; it's always so bright in here...",
                        "Oh well, anyway, I can sell all kinds of functional minions to you!"));
    }

    @Override
    protected void onGreeted(SkyBlockPlayer player) {
        onTalk(player);
    }

    @Override
    protected void onTalk(SkyBlockPlayer player) {
        player.openView(new GUIShopMinions("Marthos"));
    }
}
