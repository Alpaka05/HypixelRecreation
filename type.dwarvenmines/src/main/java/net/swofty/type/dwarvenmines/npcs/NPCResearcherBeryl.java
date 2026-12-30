package net.swofty.type.dwarvenmines.npcs;

import net.minestom.server.coordinate.Pos;
import net.swofty.type.skyblockgeneric.entity.npc.EssenceShopNPC;
import net.swofty.type.skyblockgeneric.gui.inventories.essence.EssenceShop;

public class NPCResearcherBeryl extends EssenceShopNPC {
    public NPCResearcherBeryl() {
        super("Researcher Beryl", "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNTVlYzVlMmQ1NTcyM2M5ODdjZTYwYjg5MTEzN2VlMzk5NTk4ZTE1ZWY5MTBjNzU0MmQzYzMxNmZlYzY2MjY0ZCIsIm1ldGFkYXRhIjp7fX19LCJwcm9maWxlSWQiOiI0NDdiYTk5ODQ0ZjIyN2ZjOGQ1MjJhNTNiYThmOWY4MyIsInByb2ZpbGVOYW1lIjoibmVhODkiLCJpc1B1YmxpYyI6dHJ1ZSwidGltZXN0YW1wIjoxNzk3MDM3ODYzNDMxfQ==",
                new Pos(35.5, 128, 236.5, 90, 0), () -> EssenceShop.FOSSIL);
    }
}
