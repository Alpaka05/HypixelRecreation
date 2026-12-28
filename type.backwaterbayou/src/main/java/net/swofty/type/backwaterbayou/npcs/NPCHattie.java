package net.swofty.type.backwaterbayou.npcs;

import java.util.List;
import net.kyori.adventure.text.format.NamedTextColor;
import net.minestom.server.coordinate.Pos;
import net.swofty.type.generic.data.datapoints.DatapointToggles;
import net.swofty.type.generic.entity.npc.HypixelNPC;
import net.swofty.type.generic.entity.npc.NPCOption;
import net.swofty.type.generic.entity.npc.configuration.HumanConfiguration;
import net.swofty.type.generic.event.custom.NPCInteractEvent;
import net.swofty.type.generic.user.HypixelPlayer;

import java.util.stream.Stream;
import net.swofty.type.skyblockgeneric.fishing.bayou.BayouChapterService;
import net.swofty.type.skyblockgeneric.fishing.bayou.BayouTask;
import net.swofty.type.skyblockgeneric.fishing.hotspot.FishingHotspotService;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

public class NPCHattie extends HypixelNPC {

    public NPCHattie() {
        super(new HumanConfiguration() {
            @Override
            public String[] holograms(HypixelPlayer player) {
                return new String[]{
                    "<d>Hattie",
                    "<e><l>CLICK"
                };
            }

            @Override
            public String signature(HypixelPlayer player) {
                return "vQ5zgSiec5YR9aUfRwR+dZH29487jWT9Pr7PfdIx9pCuK07orJTg5/h8LQBsLFFiNNxQDnENw7/JeaRUP9JxZcxT/OjVLGnlR/P5fn+AET6tSok86mYS81JMDuFPFR2qhoEPBEmOnT0JDmMW4MCCVZtjBz5ENvHvVelZ3eDqy5KROz2u1qwjVBL6QToyT1pLravS8Y/juJDkmFEr4HW76cErnsXU73TOcJ8VeN0oV8KMeKyayLnFK6zZ0OMHZmBEDyQJ59tfoNo12jkdyEZ2rIo/Ix2inZ/VB4QYA+sODyFbTb+YGWSOBU50fkGngwLXsCsc51xm3nGNm3+fVvO5Y6MoVKsUk9G7pddppFdw0G/dOLuoyMTtcWVbuYPqvVhd+b47h5z3zG5767FmZbm2QwlR1VqKC6KqyZFSR5T8p6RdZxz5to+d6RGs1reK5tCGyyPwyVc0TW1hTXQ523uiMYmPKbRWUssjd2uypIAFSiytjVWRl9LI2K5QrRazyv4t8e4JIoDczELdgM8y2qxHrbb4rdMbkSS2/KQnYWDBZoR4xprZR0j4rOxbXVjwQ/lZsHhYV7SPbtun2sHyNd/nD+XvydM7V7Zjci1Zt48AvHpkHGn+4J/eTLpBHe4C4aKdDCnnfdwb1F3DPWyQKs5nsc/LSvTacfwYZwW7SQ6f+U0=";
            }

            @Override
            public String texture(HypixelPlayer player) {
                return "ewogICJ0aW1lc3RhbXAiIDogMTczOTk4ODE2OTQyNCwKICAicHJvZmlsZUlkIiA6ICI0YWY1YmQ3NTdmZDE0MWEwOTczYmUxNTFkZWRjNmM5ZiIsCiAgInByb2ZpbGVOYW1lIiA6ICJjcmFzaGludG95b3VybW9tIiwKICAic2lnbmF0dXJlUmVxdWlyZWQiIDogdHJ1ZSwKICAidGV4dHVyZXMiIDogewogICAgIlNLSU4iIDogewogICAgICAidXJsIiA6ICJodHRwOi8vdGV4dHVyZXMubWluZWNyYWZ0Lm5ldC90ZXh0dXJlL2E4NzQxZTFiZTdjY2VlN2E3YjY2ZDE5YWMwZjZmNDM2ZmFlNjhkNGFkZjNlNzVkMjBmNTk1MjIxYzIyOTMwMSIsCiAgICAgICJtZXRhZGF0YSIgOiB7CiAgICAgICAgIm1vZGVsIiA6ICJzbGltIgogICAgICB9CiAgICB9CiAgfQp9";
            }

            @Override
            public Pos position(HypixelPlayer player) {
                return new Pos(17.5, 71, 14.5, -135, 20);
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

        var toggles = player.getToggles();
        if (!toggles.get(DatapointToggles.Toggles.ToggleType.HAS_SPOKEN_TO_HATTIE)) {
            setDialogue(player, "first-interaction").thenRun(() ->
                NPCOption.sendOption(player, "hattie", true, List.of(NPCOption.Option.builder()
                    .key("what")
                    .color(NamedTextColor.GREEN)
                    .bold(false)
                    .name("No, what's that?")
                    .action(_ -> explainHotspots(player))
                    .build())));
            return;
        }

        if (!toggles.get(DatapointToggles.Toggles.ToggleType.HAS_FISHED_IN_HOTSPOT)) {
            FishingHotspotService.spawnNear(player);
            setDialogue(player, "before-fishing");
            return;
        }

        if (!BayouChapterService.isCompleted(player, BayouTask.LEARN_ABOUT_HOTSPOTS)) {
            setDialogue(player, "after-fishing").thenRun(() ->
                BayouChapterService.complete(player, BayouTask.LEARN_ABOUT_HOTSPOTS));
            return;
        }

        setDialogue(player, "idle-" + (1 + (int) (Math.random() * 3)));
    }

    private void explainHotspots(SkyBlockPlayer player) {
        if (isInDialogue(player)) {
            return;
        }
        setDialogue(player, "explanation").thenRun(() -> {
            player.getToggles().set(DatapointToggles.Toggles.ToggleType.HAS_SPOKEN_TO_HATTIE, true);
            FishingHotspotService.spawnNear(player);
        });
    }

    @Override
    protected DialogueSet[] dialogues(HypixelPlayer player) {
        return Stream.of(
            DialogueSet.builder()
                .key("first-interaction").lines(
                    "Ever heard of a <d>Fishing Hotspot<f>?"
                ).build(),
            DialogueSet.builder()
                .key("explanation").lines(
                    "Sometimes, a ring of <d>particles <f>will appear on the surface of the water near you.",
                    "This is a <d>Fishing Hotspot<f>, and it will only be around for a little while. So cast your rod ASAP!",
                    "After all, some rare <3>Sea Creatures <f>are exclusive to <d>Fishing Hotspots<f>!",
                    "Wow! Look!",
                    "A <d>Hotspot <f>just popped up right behind you!",
                    "Cast your rod into it and fish something up!"
                ).build(),
            DialogueSet.builder()
                .key("before-fishing").lines(
                    "Look! There's a <d>Hotspot <f>right there!",
                    "Cast your rod into it to gain its stat bonus!"
                ).build(),
            DialogueSet.builder()
                .key("after-fishing")
                .line("Marvelous, <7>{}<f>!", player == null ? "" : player.getUsername())
                .line("These <d>Hotspots <f>can appear all over the <2>Backwater Bayou<f>!")
                .line("They show up in the <a>Hub <f>and <c>Crimson Isle<f>, too!")
                .line("Plenty of rare <3>Sea Creatures <f>can only be found by fishing in these <d>Hotspots<f>.")
                .line("I'm most interested by the <c>Blue-Ringed Octopus<f>, which doesn't really behave like a traditional octopus!")
                .build(),
            DialogueSet.builder()
                .key("idle-1").lines(
                    "There are <d>Hotspots <f>here, in the <a>Hub<f>, and in the <c>Crimson Isle<f>!"
                ).build(),
            DialogueSet.builder()
                .key("idle-2").lines(
                    "Some <3>Sea Creatures <f>can only be caught in <d>Hotspots<f>!",
                    "The <c>Snapping Turtle<f>, <c>Blue-Ringed Octopus<f>, and <c>Wiki-Tiki <f>can be found here on the <2>Bayou<f>!",
                    "Some others can only be found in <d>Hotspots <f>on the <c>Crimson Isle<f>!"
                ).build(),
            DialogueSet.builder()
                .key("idle-3").lines(
                    "You can gain certain <a>Fishing <f>stat bonuses by casting your rod in <d>Fishing Hotspots<f>!",
                    "I like fishing in <d>Hotspots <f>that grant <3>Sea Creature Chance <f>because I love finding new <3>Sea Creatures<f>!"
                ).build()
        ).toArray(DialogueSet[]::new);
    }
}
