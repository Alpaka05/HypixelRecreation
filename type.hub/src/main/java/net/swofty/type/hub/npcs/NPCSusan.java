package net.swofty.type.hub.npcs;

import net.kyori.adventure.text.format.NamedTextColor;
import net.minestom.server.coordinate.Pos;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.generic.entity.npc.HypixelNPC;
import net.swofty.type.generic.entity.npc.NPCOption;
import net.swofty.type.generic.entity.npc.configuration.HumanConfiguration;
import net.swofty.type.generic.event.custom.NPCInteractEvent;
import net.swofty.type.generic.user.HypixelPlayer;
import net.swofty.type.skyblockgeneric.accessory.ClaimedAccessories;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.List;
import java.util.stream.IntStream;

public class NPCSusan extends HypixelNPC {
    private static final int REQUIRED_LEVEL = 10;

    private static final List<Question> QUESTIONS = List.of(
            new Question("Why is account security important?", List.of(
                    new Answer("You could lose your items and money.", true),
                    new Answer("You could lose your Minecraft account.", true),
                    new Answer("You could lose your SkyBlock profile.", true))),
            new Question("A party member sends you a Discord invite code without the \"discord.gg\" part. What do you do?", List.of(
                    new Answer("Type the link into a browser and join.", false),
                    new Answer("Leave the party and report the player.", true),
                    new Answer("Add them on Discord and ask for the link there.", false))),
            new Question("A friend asks you to vote for them to win a prize, but the link wants you to log in. What do you do?", List.of(
                    new Answer("Create an account and sign in.", false),
                    new Answer("Sign in with a linked Google or Facebook account.", false),
                    new Answer("Look for signs of your friend getting hacked, and don't click on that website any further.", true))));

    public NPCSusan() {
        super(new HumanConfiguration() {
            @Override
            public String[] holograms(HypixelPlayer player) {
                return new String[]{"Susan", "<e><l>CLICK"};
            }

            @Override
            public String signature(HypixelPlayer player) {
                return "";
            }

            @Override
            public String texture(HypixelPlayer player) {
                return "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvOWY1MDdiMDc4Mjc0Y2UxNDc1NjVmYmYxNjZiODgyZWI0M2FkNmE0ZDkzYWUxNjAxOGFkOWIwMGEyZWE0YTA4ZiIsIm1ldGFkYXRhIjp7fX19LCJwcm9maWxlSWQiOiJlYjVhZDNkZDViZmYyMjM0YjEyNTAyODZiMzNlODdiZSIsInByb2ZpbGVOYW1lIjoibmVhODkiLCJpc1B1YmxpYyI6dHJ1ZSwidGltZXN0YW1wIjoxNzgzNTcxMDQ0NzcwfQ==";
            }

            @Override
            public Pos position(HypixelPlayer player) {
                return new Pos(-1.5, 79, 22.5, 180, 0);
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
        if (isInDialogue(player)) return;
        if (ClaimedAccessories.has(player, ItemType.SAFETY_BADGE)) {
            setDialogue(player, "done");
            return;
        }
        if (player.getSkyBlockExperience().getLevel().asInt() < REQUIRED_LEVEL) {
            sendNPCMessage(player, "Come back when you are <b>SkyBlock Level {}<f>!", REQUIRED_LEVEL);
            return;
        }
        setDialogue(player, "intro").thenRun(() -> NPCOption.sendOption(player, "susan", true, List.of(
                new NPCOption.Option("join", NamedTextColor.GREEN, false, "Absolutely!", p ->
                        setDialogue(p, "training").thenRun(() -> ask((SkyBlockPlayer) p, 0))))));
    }

    private void ask(SkyBlockPlayer player, int index) {
        if (index == QUESTIONS.size()) {
            setDialogue(player, "passed").thenRun(() -> ClaimedAccessories.offer(player, ItemType.SAFETY_BADGE));
            return;
        }
        Question question = QUESTIONS.get(index);
        sendNPCMessage(player, "{}", question.text());
        NPCOption.sendOption(player, "susan", true, IntStream.range(0, question.answers().size()).mapToObj(number -> {
            Answer answer = question.answers().get(number);
            return new NPCOption.Option("question_" + index + "_" + number, NamedTextColor.YELLOW, false, answer.text(), p -> {
                if (answer.correct()) ask((SkyBlockPlayer) p, index + 1);
                else setDialogue(p, "wrong").thenRun(() -> ask((SkyBlockPlayer) p, index));
            });
        }).toList());
    }

    @Override
    protected DialogueSet[] dialogues(HypixelPlayer player) {
        return new DialogueSet[]{
                DialogueSet.builder().key("intro").lines(
                        "Hello! I'm looking for new <a>Safety Advocates <f>to join the <a>Safety Squad<f>.",
                        "Would you like to join?"
                ).build(),
                DialogueSet.builder().key("training").lines(
                        "Rule number 1, never trust strangers on the internet.",
                        "Links in chat are often attempts to steal your account, even when a friend seems to have sent them.",
                        "If you meet someone suspicious, use <e>/report<f>.",
                        "Let's see what you have learned!"
                ).build(),
                DialogueSet.builder().key("wrong").lines("That wouldn't be safe. Think about it again!").build(),
                DialogueSet.builder().key("passed").lines("Well done! You are a certified <a>Safety Advocate <f>now!").build(),
                DialogueSet.builder().key("done").lines("Stay safe out there!").build()
        };
    }

    private record Question(String text, List<Answer> answers) {
    }

    private record Answer(String text, boolean correct) {
    }
}
