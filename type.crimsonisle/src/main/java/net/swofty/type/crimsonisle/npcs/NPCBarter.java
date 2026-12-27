package net.swofty.type.crimsonisle.npcs;

import net.minestom.server.coordinate.Pos;
import net.swofty.type.generic.user.categories.Rank;
import net.swofty.type.skyblockgeneric.bazaar.BazaarCategories;
import net.swofty.type.skyblockgeneric.gui.inventories.bazaar.GUIBazaar;
import net.swofty.type.skyblockgeneric.gui.inventories.bazaar.GUISpecialBazaar;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

public class NPCBarter extends CrimsonVillager {
    public NPCBarter() {
        super("<6>Barter", CrimsonLook.PIGLIN, null, new Pos(-624.5, 101, -794.5), lines());
    }

    @Override
    protected void onTalk(SkyBlockPlayer player) {
        if (player.getSkyBlockExperience().getLevel().asInt() < 7 && !player.getRank().isEqualOrHigherThan(Rank.STAFF)) {
            player.sendMessage("<c>You need SkyBlock Level 7 to access this feature!");
            return;
        }
        if (player.isIronman()) {
            player.openView(new GUISpecialBazaar());
        } else {
            new GUIBazaar(BazaarCategories.FARMING).open(player);
        }
    }
}
