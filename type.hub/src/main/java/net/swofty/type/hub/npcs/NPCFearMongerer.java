package net.swofty.type.hub.npcs;

import net.minestom.server.coordinate.Pos;
import net.swofty.type.generic.entity.npc.HypixelNPC;
import net.swofty.type.generic.entity.npc.configuration.HumanConfiguration;
import net.swofty.type.generic.event.custom.NPCInteractEvent;
import net.swofty.type.generic.user.HypixelPlayer;
import net.swofty.type.hub.gui.GUIShopFearMongerer;
import net.swofty.type.skyblockgeneric.seasonal.spooky.SpookyFestival;

public class NPCFearMongerer extends HypixelNPC {
    public NPCFearMongerer() {
        super(new HumanConfiguration() {
            @Override
            public String[] holograms(HypixelPlayer player) {
                return new String[]{"Fear Mongerer", "<e><l>CLICK"};
            }

            @Override
            public String signature(HypixelPlayer player) {
                return "";
            }

            @Override
            public String texture(HypixelPlayer player) {
                return "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvODU2NjQ1NzQ0YmZjYTZhZjAzYzIzZTI5N2U2ZWRlNzliNTI4ZDFkMjRlYzUwZDNhNjRhYmVjM2EwODM0Yjk0NSIsIm1ldGFkYXRhIjp7fX19LCJwcm9maWxlSWQiOiIyZGI5YWQ3NDI2ZDkyMDgzYjNmZjcwMmIwNzE0MjEzMiIsInByb2ZpbGVOYW1lIjoibmVhODkiLCJpc1B1YmxpYyI6dHJ1ZSwidGltZXN0YW1wIjoxNzgxNTMzNzI4NzgxfQ==";
            }

            @Override
            public Pos position(HypixelPlayer player) {
                return new Pos(-32.5, 69, 6.5);
            }

            @Override
            public boolean looking(HypixelPlayer player) {
                return true;
            }

            @Override
            public boolean visible(HypixelPlayer player) {
                return SpookyFestival.isFearMongererAround();
            }
        });
    }

    @Override
    public void onClick(NPCInteractEvent event) {
        event.player().openView(new GUIShopFearMongerer());
    }
}
