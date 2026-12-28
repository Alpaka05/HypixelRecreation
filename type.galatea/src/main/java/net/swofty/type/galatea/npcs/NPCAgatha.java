package net.swofty.type.galatea.npcs;

import net.minestom.server.coordinate.Pos;
import net.swofty.type.galatea.gui.GUIAgathaShop;
import net.swofty.type.generic.entity.npc.HypixelNPC;
import net.swofty.type.generic.entity.npc.configuration.HumanConfiguration;
import net.swofty.type.generic.event.custom.NPCInteractEvent;
import net.swofty.type.generic.user.HypixelPlayer;
import net.swofty.type.skyblockgeneric.foraging.AgathaContest;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

public class NPCAgatha extends HypixelNPC {

    public NPCAgatha() {
        super(new HumanConfiguration() {
            @Override
            public String[] holograms(HypixelPlayer player) {
                return new String[]{"<b>Agatha", "<e><l>CLICK"};
            }

            @Override
            public String signature(HypixelPlayer player) {
                return "";
            }

            @Override
            public String texture(HypixelPlayer player) {
                return "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvZjUwYjEzNjE2OGYzNzA4YzBjY2E2ZjQyZDE0MDQ2NWMzYTFhNDQ3YTJlNDI1ZWM0NWU3ODhjNWM3OTIwZDM2NSIsIm1ldGFkYXRhIjp7fX19LCJwcm9maWxlSWQiOiJiMTU0NTgzMDUwMDcyY2ZlYWJjMGMyYTJiOGQwMWJiMCIsInByb2ZpbGVOYW1lIjoibmVhODkiLCJpc1B1YmxpYyI6dHJ1ZSwidGltZXN0YW1wIjoxNzg1OTQxMDY5NzA1fQ==";
            }

            @Override
            public Pos position(HypixelPlayer player) {
                return new Pos(-648.5, 89, -3.5, 90, 0);
            }

            @Override
            public boolean looking(HypixelPlayer player) {
                return true;
            }
        });
    }

    @Override
    public void onClick(NPCInteractEvent event) {
        SkyBlockPlayer player = (SkyBlockPlayer) event.player();
        AgathaContest.claimCoupons(player);
        player.openView(new GUIAgathaShop());
    }
}
