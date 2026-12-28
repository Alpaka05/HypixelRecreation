package net.swofty.type.dwarvenmines.npcs;

import net.minestom.server.coordinate.Pos;
import net.swofty.type.dwarvenmines.forge.GUIForge;
import net.swofty.type.generic.entity.npc.HypixelNPC;
import net.swofty.type.generic.entity.npc.configuration.HumanConfiguration;
import net.swofty.type.generic.event.custom.NPCInteractEvent;
import net.swofty.type.generic.user.HypixelPlayer;

public class NPCForgeForeman extends HypixelNPC {
    public NPCForgeForeman() {
        super(new HumanConfiguration() {
            @Override
            public String[] holograms(HypixelPlayer player) {
                return new String[]{"Forge Foreman", "<e><l>CLICK"};
            }

            @Override
            public String signature(HypixelPlayer player) {
                return "";
            }

            @Override
            public String texture(HypixelPlayer player) {
                return "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvMmRkZDg5YTZhZTk1N2Y3NjZkMzAwMDExZmY0NDcxNDgxYzNiYjYxYjY3NjA3OGE4YzZjM2M0MDgzMjAxYjVjMiIsIm1ldGFkYXRhIjp7fX19LCJwcm9maWxlSWQiOiI4MTM4ZjE5N2Q0YjAyMjNjYjUwNzJkNmY3YzY2YzQxMiIsInByb2ZpbGVOYW1lIjoibmVhODkiLCJpc1B1YmxpYyI6dHJ1ZSwidGltZXN0YW1wIjoxNzUyMTU3Njg4MTg4fQ==";
            }

            @Override
            public Pos position(HypixelPlayer player) {
                return new Pos(-2.5, 149, -68.5, -90, 0);
            }

            @Override
            public boolean looking(HypixelPlayer player) {
                return true;
            }
        });
    }

    @Override
    public void onClick(NPCInteractEvent event) {
        event.player().openView(new GUIForge());
    }
}
