package net.swofty.type.hub.npcs;

import net.kyori.adventure.text.format.NamedTextColor;
import net.minestom.server.coordinate.Pos;
import net.swofty.type.generic.entity.npc.HypixelNPC;
import net.swofty.type.generic.entity.npc.NPCOption;
import net.swofty.type.generic.entity.npc.configuration.HumanConfiguration;
import net.swofty.type.generic.event.custom.NPCInteractEvent;
import net.swofty.type.generic.user.HypixelPlayer;
import net.swofty.type.hub.gui.maxwell.GUIMaxwell;
import net.swofty.type.skyblockgeneric.accessory.AccessoryBagService;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.List;
import java.util.stream.Stream;

public class NPCMaxwell extends HypixelNPC {

    public NPCMaxwell() {
        super(new HumanConfiguration() {
            @Override
            public String[] holograms(HypixelPlayer player) {
                return new String[]{"<6>Thaumaturgist", "<f>Maxwell", "<e><l>CLICK"};
            }

            @Override
            public String signature(HypixelPlayer player) {
                return "CALy0nHX/3+BBjSHm3DEfAUEkDJKHU+jgvi3iS9Z3SCxwTGUaP9DiL0Izyc2MJth3B4Qxe9CwYzJ2l5KFBpHu52KTGWyv/cwyJn4GxZ+rDeOkCqeK1aWN7hzOQsZH1kYQ5Xf/KgeF0oIhOgCpexYtIUsU+bERMcl4QCVeogZ6Ewzvyux3tdLTw/TjYDpuAgW+594QtcjKYKE1lFb51DrHxl/c38nddaAPi8Ss4rPe/O3gUp5NVLNnaJ3+hZ8rsOhkEk3YwFCEBLMZ2xlAFm3s8yyILCzT4huZ8lqmZDj3xUM5bFKwl+iGdjfvZyrZUDNr/+zf2ZwhGllzIfttWm6y8xwzwv6JIqu/XTo+taohn7MPZGmJVt0nkrpmrXNBeZAK/g6pvJzNvqiNugXIaokcLsNYzTSKsV++/qbz7ZIaWqsImB7efH6/7fcz30JUga+wdnOMauISONzjvsQOzcGKHTHpaNP402IBjVa3hu0lIDxLwfhm4JYa/RfNGdQwJV8L3G7Vu3EdGMmu28MhfRtmge8CTI5cCf5Jt40HSr4rlTPM+PG2uq6iruOCoK1vtNKbqJubcuNO0AYWfXInlHB/NzrwZ9blemPe4/Lmack8skjrsTxzoM/X6Ze3cBIvOCLtUN8s+v0V4RAkyiA38eR4Z6cLNqVLiGbc3zCTBic34s=";
            }

            @Override
            public String texture(HypixelPlayer player) {
                return "ewogICJ0aW1lc3RhbXAiIDogMTY0OTM1MTIyNzU1NywKICAicHJvZmlsZUlkIiA6ICIwNjNhMTc2Y2RkMTU0ODRiYjU1MjRhNjQyMGM1YjdhNCIsCiAgInByb2ZpbGVOYW1lIiA6ICJkYXZpcGF0dXJ5IiwKICAic2lnbmF0dXJlUmVxdWlyZWQiIDogdHJ1ZSwKICAidGV4dHVyZXMiIDogewogICAgIlNLSU4iIDogewogICAgICAidXJsIiA6ICJodHRwOi8vdGV4dHVyZXMubWluZWNyYWZ0Lm5ldC90ZXh0dXJlLzQ0Y2RmNGE4NDJjMWRjZTNhZDJjZmFlNDAzNjZlNTM5ZTlmNGYwNTdhMzliZGI3NzdlM2MxOWYyZWE2ODZlODIiLAogICAgICAibWV0YWRhdGEiIDogewogICAgICAgICJtb2RlbCIgOiAic2xpbSIKICAgICAgfQogICAgfQogIH0KfQ==";
            }

            @Override
            public Pos position(HypixelPlayer player) {
                return new Pos(-66.5, 70, -66.5, -90, 0);
            }

            @Override
            public boolean looking(HypixelPlayer player) {
                return true;
            }
        });
    }

    @Override
    public void onClick(NPCInteractEvent e) {
        SkyBlockPlayer player = (SkyBlockPlayer) e.player();
        if (isInDialogue(player)) return;
        if (player.getAccessoryPowers().isMetMaxwell()) {
            player.openView(new GUIMaxwell());
            return;
        }
        setDialogue(player, "hello").thenRun(() -> offer(player, "Ok, then what?",
                () -> setDialogue(player, "accessory-power").thenRun(() -> offer(player, "Accessory Power?",
                        () -> setDialogue(player, "stats").thenRun(() -> offer(player, "That's amazing!",
                                () -> setDialogue(player, "magic").thenRun(() -> {
                                    player.getAccessoryPowers().setMetMaxwell(true);
                                    AccessoryBagService.savePowers(player);
                                    player.openView(new GUIMaxwell());
                                })))))));
    }

    private static void offer(SkyBlockPlayer player, String answer, Runnable action) {
        NPCOption.sendOption(player, "maxwell", true, List.of(NPCOption.Option.builder()
                .key("next")
                .color(NamedTextColor.GREEN)
                .bold(false)
                .name(answer)
                .action(_ -> action.run())
                .build()));
    }

    @Override
    public DialogueSet[] dialogues(HypixelPlayer player) {
        return Stream.of(
                DialogueSet.builder().key("hello").lines(
                        "Accessories are <6><k>X</k> magical <f><k>X</k> pieces of gear.",
                        "To truly harness their power, collect as many as possible and store them in your <a>Accessory Bag<f>!"
                ).build(),
                DialogueSet.builder().key("accessory-power").lines(
                        "On top of their existing abilities, each accessory makes your <a>Accessory Bag <f>more powerful!",
                        "Accessories add some <6><l>ACCESSORY POWER</l> <f>to the bag depending on their <d>rarity<f>."
                ).build(),
                DialogueSet.builder().key("stats").lines(
                        "Yes! The more <6>Accessory Power<f>, the more stats like <c>❤ Health <f>or <b>✎ Intelligence <f>you get from your <a>Accessory Bag<f>."
                ).build(),
                DialogueSet.builder().key("magic").lines(
                        "No, it's <6>magic<f>!",
                        "Even better, YOU choose what stats you get!",
                        "Check it out!"
                ).build()
        ).toArray(DialogueSet[]::new);
    }
}
