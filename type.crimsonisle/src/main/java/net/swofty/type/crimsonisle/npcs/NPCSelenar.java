package net.swofty.type.crimsonisle.npcs;

import net.minestom.server.coordinate.Pos;
import net.swofty.type.generic.user.categories.Rank;
import net.swofty.type.skyblockgeneric.bazaar.BazaarCategories;
import net.swofty.type.skyblockgeneric.gui.inventories.bazaar.GUIBazaar;
import net.swofty.type.skyblockgeneric.gui.inventories.bazaar.GUISpecialBazaar;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

public class NPCSelenar extends CrimsonVillager {
    public NPCSelenar() {
        super("<6>Selenar", CrimsonLook.WIZARD, null, new Pos(-71, 107, -757), lines());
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
