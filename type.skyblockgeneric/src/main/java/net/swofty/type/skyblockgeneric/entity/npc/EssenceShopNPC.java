package net.swofty.type.skyblockgeneric.entity.npc;

import net.minestom.server.coordinate.Pos;
import net.swofty.type.generic.data.datapoints.DatapointStringList;
import net.swofty.type.generic.entity.npc.HypixelNPC;
import net.swofty.type.generic.entity.npc.configuration.HumanConfiguration;
import net.swofty.type.generic.entity.npc.configuration.NPCConfiguration;
import net.swofty.type.generic.event.custom.NPCInteractEvent;
import net.swofty.type.generic.user.HypixelPlayer;
import net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler;
import net.swofty.type.skyblockgeneric.gui.inventories.essence.EssenceShop;
import net.swofty.type.skyblockgeneric.gui.inventories.essence.GUIEssencePerkShop;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/** The keeper of an essence shop, who talks to a player once before the shop opens. */
public abstract class EssenceShopNPC extends HypixelNPC {
    private static final String GREETING = "greeting";
    private static final String LOCKED = "locked";

    /** Looked up on use, because the NPCs of an island are created before the item data the shops need. */
    private final Supplier<EssenceShop> shop;

    protected EssenceShopNPC(NPCConfiguration configuration, Supplier<EssenceShop> shop) {
        super(configuration);
        this.shop = shop;
    }

    protected EssenceShopNPC(String name, String texture, Pos position, Supplier<EssenceShop> shop) {
        this(new HumanConfiguration() {
            @Override
            public String[] holograms(HypixelPlayer player) {
                return new String[]{name, "<e><l>CLICK"};
            }

            @Override
            public String texture(HypixelPlayer player) {
                return texture;
            }

            @Override
            public String signature(HypixelPlayer player) {
                return "";
            }

            @Override
            public Pos position(HypixelPlayer player) {
                return position;
            }

            @Override
            public boolean looking(HypixelPlayer player) {
                return true;
            }
        }, shop);
    }

    protected boolean isUnlocked(SkyBlockPlayer player) {
        return true;
    }

    protected String[] lockedLines() {
        return new String[0];
    }

    /** Said once when the shop is unlocked, empty for keepers who open it right away. */
    protected String[] greetingLines() {
        return new String[0];
    }

    protected void onGreeted(SkyBlockPlayer player) {
    }

    @Override
    public final void onClick(NPCInteractEvent event) {
        SkyBlockPlayer player = (SkyBlockPlayer) event.player();
        if (isInDialogue(player)) return;
        if (!isUnlocked(player)) {
            setDialogue(player, LOCKED);
            return;
        }
        if (greetingLines().length > 0 && greet(player)) {
            setDialogue(player, GREETING).thenRun(() -> openShop(player));
            return;
        }
        openShop(player);
    }

    private void openShop(SkyBlockPlayer player) {
        player.openView(new GUIEssencePerkShop(shop.get()));
    }

    /** @return whether the player had not been greeted yet */
    private boolean greet(SkyBlockPlayer player) {
        DatapointStringList topics = player.getSkyblockDataHandler()
                .get(SkyBlockDataHandler.Data.SPOKEN_NPCS, DatapointStringList.class);
        String topic = getClass().getSimpleName() + ":" + GREETING;
        if (topics.getValue().contains(topic)) return false;

        List<String> spoken = new ArrayList<>(topics.getValue());
        spoken.add(topic);
        topics.setValue(spoken);
        onGreeted(player);
        return true;
    }

    @Override
    protected DialogueSet[] dialogues(HypixelPlayer player) {
        return new DialogueSet[]{
                DialogueSet.builder().key(LOCKED).lines(lockedLines()).build(),
                DialogueSet.builder().key(GREETING).lines(greetingLines()).build()
        };
    }
}
