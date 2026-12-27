package net.swofty.type.crimsonisle.npcs;

import net.minestom.server.coordinate.Pos;
import net.swofty.type.skyblockgeneric.gui.inventories.banker.GUIBanker;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

public class NPCBelanor extends CrimsonVillager {
    public NPCBelanor() {
        super("Belanor", CrimsonLook.WIZARD, null, new Pos(-83.5, 108, -775.5),
                lines("Deposit your <6>Coins <f>before the <c>Mushroom Bulls <f>get to you!"));
    }

    @Override
    protected void onGreeted(SkyBlockPlayer player) {
        onTalk(player);
    }

    @Override
    protected void onTalk(SkyBlockPlayer player) {
        new GUIBanker().open(player);
    }
}
