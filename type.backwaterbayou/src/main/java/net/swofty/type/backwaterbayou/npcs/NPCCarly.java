package net.swofty.type.backwaterbayou.npcs;

import net.minestom.server.coordinate.Pos;
import net.swofty.type.backwaterbayou.gui.GUIBayouSeaCreatures;
import net.swofty.type.generic.data.datapoints.DatapointToggles;
import net.swofty.type.generic.entity.npc.HypixelNPC;
import net.swofty.type.generic.entity.npc.configuration.HumanConfiguration;
import net.swofty.type.generic.event.custom.NPCInteractEvent;
import net.swofty.type.generic.user.HypixelPlayer;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.stream.Stream;

public class NPCCarly extends HypixelNPC {

    public NPCCarly() {
        super(new HumanConfiguration() {
            @Override
            public String[] holograms(HypixelPlayer player) {
                return new String[]{"<2>Carly", "<e><l>CLICK"};
            }

            @Override
            public String signature(HypixelPlayer player) {
                return "";
            }

            @Override
            public String texture(HypixelPlayer player) {
                return "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNGRjYTk3MTUzYzRlOThiZjVkNjIwZmFjZTE5ZGY5ZGUxMDRiYjYwZjg4NDQxYTY5OTY1ODA4MTA2MTNlZWY0NyIsIm1ldGFkYXRhIjp7fX19LCJwcm9maWxlSWQiOiI4ZmUwNjA5MWM3ZmQyNzM1YWQ3MWRjNjAxYmFkNTlmMSIsInByb2ZpbGVOYW1lIjoibmVhODkiLCJpc1B1YmxpYyI6dHJ1ZSwidGltZXN0YW1wIjoxNzk2OTU5NDMwMTEwfQ==";
            }

            @Override
            public Pos position(HypixelPlayer player) {
                return new Pos(38.5, 71, 6.5, 90, 0);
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

        boolean introduced = player.getToggles().get(DatapointToggles.Toggles.ToggleType.HAS_SPOKEN_TO_CARLY);
        setDialogue(player, introduced ? "idle" : "first-interaction").thenRun(() -> {
            player.getToggles().set(DatapointToggles.Toggles.ToggleType.HAS_SPOKEN_TO_CARLY, true);
            player.openView(new GUIBayouSeaCreatures());
        });
    }

    @Override
    protected DialogueSet[] dialogues(HypixelPlayer player) {
        return Stream.of(
            DialogueSet.builder()
                .key("first-interaction").lines(
                    "You gotta be careful 'round these parts.",
                    "Lotsa dangerous stuff livin' in this here bayou.",
                    "'ere, take a look!"
                ).build(),
            DialogueSet.builder()
                .key("idle").lines(
                    "Lotsa dangerous stuff livin' in this here bayou."
                ).build()
        ).toArray(DialogueSet[]::new);
    }
}
