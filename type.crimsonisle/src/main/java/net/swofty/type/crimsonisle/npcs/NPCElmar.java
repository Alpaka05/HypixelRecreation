package net.swofty.type.crimsonisle.npcs;

import net.minestom.server.coordinate.Pos;
import net.swofty.type.skyblockgeneric.gui.inventories.auction.GUIAuctionHouse;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

public class NPCElmar extends CrimsonVillager {
    public NPCElmar() {
        super("<5>Elmar", CrimsonLook.WIZARD, null, new Pos(-60.5, 108, -746.5),
                lines("Hey there, I'm the Auction Master.",
                        "At the auction house you can put your valuable items up for auction!",
                        "You may also want to check back here to see what items other players are selling to see if you can get a good deal.",
                        "Talk to me if you would like to start your first auction or if you want to see the items currently being sold."));
    }

    @Override
    protected void onGreeted(SkyBlockPlayer player) {
        onTalk(player);
    }

    @Override
    protected void onTalk(SkyBlockPlayer player) {
        new GUIAuctionHouse().open(player);
    }
}
