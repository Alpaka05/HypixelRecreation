package net.swofty.type.crimsonisle.npcs;

import net.minestom.server.coordinate.Pos;
import net.swofty.type.crimsonisle.gui.GUIShopMinions;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

public class NPCHilda extends CrimsonVillager {
    public NPCHilda() {
        super("Hilda", CrimsonLook.ENCHANTRESS, null, new Pos(-46.5, 107, -779.5),
                lines("Morning, adventurer!",
                        "Wait, is it? I'm not sure; it's always so dark here...",
                        "Oh well, anyway, I can provide all manners of fun minions to you!"));
    }

    @Override
    protected void onGreeted(SkyBlockPlayer player) {
        onTalk(player);
    }

    @Override
    protected void onTalk(SkyBlockPlayer player) {
        player.openView(new GUIShopMinions("Hilda"));
    }
}
