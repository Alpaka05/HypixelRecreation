package net.swofty.type.dwarvenmines.npcs;

import net.minestom.server.coordinate.Pos;
import net.swofty.type.skyblockgeneric.entity.npc.EssenceShopNPC;
import net.swofty.type.skyblockgeneric.gui.inventories.essence.EssenceShop;
import net.swofty.type.skyblockgeneric.item.upgrade.Essence;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

public class NPCMarigold extends EssenceShopNPC {
    private static final String GOLDEN_GOBLIN = "GOBLIN";
    private static final int STARTING_ESSENCE = 25;

    public NPCMarigold() {
        super("Marigold", "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHBzOi8vdGV4dHVyZXMubWluZWNyYWZ0Lm5ldC90ZXh0dXJlL2NjYjA1OTc1ODJmNWE2YzJmNDQ1ZDhkYTY5NzFiM2YzZThiYmQ5Y2MyOTY4ZmQ2MzA3NWQzNGFiYjAyYzFjYjMifX19",
                new Pos(181.5, 150, 60.5, 90, 0), () -> EssenceShop.GOLD);
    }

    @Override
    protected boolean isUnlocked(SkyBlockPlayer player) {
        return player.getBestiaryData().getAmount(GOLDEN_GOBLIN) > 0;
    }

    @Override
    protected String[] lockedLines() {
        return new String[]{
                "A pesky <6>Golden Goblin <f>just came by and snatched a bunch of my <d>Gold Essence<f>! How can I operate safely with thieves like that running around?",
                "Speak to me again after killing a <6>Golden Goblin <f>and I'll show you my shop!"
        };
    }

    @Override
    protected String[] greetingLines() {
        return new String[]{
                "As a token of my gratitude, here's <d>25 Gold Essence <f>to get you started at my shop!"
        };
    }

    @Override
    protected void onGreeted(SkyBlockPlayer player) {
        Essence.GOLD.add(player, STARTING_ESSENCE);
    }
}
