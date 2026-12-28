package net.swofty.type.backwaterbayou.npcs;

import net.minestom.server.coordinate.Pos;
import net.swofty.type.generic.data.datapoints.DatapointToggles;
import net.swofty.type.generic.entity.npc.HypixelNPC;
import net.swofty.type.generic.entity.npc.configuration.HumanConfiguration;
import net.swofty.type.generic.event.custom.NPCInteractEvent;
import net.swofty.type.generic.user.HypixelPlayer;
import net.swofty.type.skyblockgeneric.fishing.bayou.BayouChapterService;
import net.swofty.type.skyblockgeneric.gui.inventories.fishing.GUIBayouChapters;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.stream.Stream;

public class NPCJonesy extends HypixelNPC {

    public NPCJonesy() {
        super(new HumanConfiguration() {
            @Override
            public String[] holograms(HypixelPlayer player) {
                return new String[]{"<2>Jonesy", "<e><l>CLICK"};
            }

            @Override
            public String signature(HypixelPlayer player) {
                return "";
            }

            @Override
            public String texture(HypixelPlayer player) {
                return "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYzJhMzY1OWU2Yjk5NjQ2ZjJkNGFiMWM3YjNhMWM5MjExM2JiZDk3YjczZGY5MTlhZTAxNGJlZGE4N2I4ZGFhYiIsIm1ldGFkYXRhIjp7fX19LCJwcm9maWxlSWQiOiIzMjczY2IwODUxMjcyZWM2OGU2YzZiZmMyZmQ2MTdjMSIsInByb2ZpbGVOYW1lIjoibmVhODkiLCJpc1B1YmxpYyI6dHJ1ZSwidGltZXN0YW1wIjoxNzk2OTU5MzQ3MDEyfQ==";
            }

            @Override
            public Pos position(HypixelPlayer player) {
                return new Pos(-9.5, 74, -10, 90, 0);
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
        if (isInDialogue(player)) {
            return;
        }

        if (!player.getToggles().get(DatapointToggles.Toggles.ToggleType.HAS_SPOKEN_TO_JONESY)) {
            setDialogue(player, "first-interaction").thenRun(() -> {
                player.getToggles().set(DatapointToggles.Toggles.ToggleType.HAS_SPOKEN_TO_JONESY, true);
                openChapters(player);
            });
            return;
        }
        openChapters(player);
    }

    private void openChapters(SkyBlockPlayer player) {
        BayouChapterService.refresh(player);
        player.openView(new GUIBayouChapters());
    }

    @Override
    protected DialogueSet[] dialogues(HypixelPlayer player) {
        return Stream.of(
            DialogueSet.builder()
                .key("first-interaction").lines(
                    "We don't get many new faces around these parts...",
                    "Welcome, sailor, to our lil' <2>Backwater Bayou<f>!",
                    "We've got trash, junk, and everything in between!",
                    "I'm here to guide you through what our corner of SkyBlock has to offer!"
                ).build()
        ).toArray(DialogueSet[]::new);
    }
}
