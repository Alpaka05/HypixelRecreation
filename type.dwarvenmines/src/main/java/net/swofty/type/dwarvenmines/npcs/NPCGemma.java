package net.swofty.type.dwarvenmines.npcs;

import net.minestom.server.coordinate.Pos;
import net.swofty.type.skyblockgeneric.entity.npc.EssenceShopNPC;
import net.swofty.type.skyblockgeneric.gui.inventories.essence.EssenceShop;

public class NPCGemma extends EssenceShopNPC {
    public NPCGemma() {
        super("Gemma", "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvOGU0MjAxNWQwYmZhODU1Zjk5ZDA5YWYwNmYzMjc5MGQ5ZTM5MzgzOTYxNzY2ZDhlMmM4ZjE2MDQ1ODUyNDViOSIsIm1ldGFkYXRhIjp7fX19LCJwcm9maWxlSWQiOiI2NGMwY2ZhYmJmZjYyNjU1ODBmYWVhZjJjZjRkNDk3ZSIsInByb2ZpbGVOYW1lIjoibmVhODkiLCJpc1B1YmxpYyI6dHJ1ZSwidGltZXN0YW1wIjoxNzk2OTU5MDQzMTUxfQ==",
                new Pos(181.5, 150, 58.5, 90, 0), () -> EssenceShop.DIAMOND);
    }

    @Override
    protected String[] greetingLines() {
        return new String[]{
                "Hello there! That's strange... you don't look like a dwarf, but you also don't look like a Goblin!"
        };
    }
}
