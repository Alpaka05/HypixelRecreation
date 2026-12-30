package net.swofty.type.jerrysworkshop.npcs;

import net.minestom.server.coordinate.Pos;
import net.swofty.type.skyblockgeneric.entity.npc.EssenceShopNPC;
import net.swofty.type.skyblockgeneric.gui.inventories.essence.EssenceShop;

public class NPCFrozenAlex extends EssenceShopNPC {
    public NPCFrozenAlex() {
        super("Frozen Alex", "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNTlhOWViMWZiYTU2Y2Q0NjIxYTVmN2Y2Mjk3OTNjYzFkMzYxODA4N2VlYTM2ZTE4YTUwYjVjOWFkYjNkNmE4NyIsIm1ldGFkYXRhIjp7fX19LCJwcm9maWxlSWQiOiIwMzZlZGJhOTkyNzUyZjIwODAxNDdmZjU1ZDU5ODViMSIsInByb2ZpbGVOYW1lIjoibmVhODkiLCJpc1B1YmxpYyI6dHJ1ZSwidGltZXN0YW1wIjoxNzk2OTU5OTkwMDY2fQ==",
                new Pos(-42.5, 84, -2.5, 180, 0), () -> EssenceShop.ICE);
    }

    @Override
    protected String[] greetingLines() {
        return new String[]{
                "Brrrrr, I've been stuck down here ever since I fell into the pond with Steve.",
                "Here, let me share some of my ice with you."
        };
    }
}
