package net.swofty.type.crimsonisle.npcs;

import net.minestom.server.coordinate.Pos;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.type.generic.event.custom.NPCInteractEvent;
import net.swofty.type.generic.user.HypixelPlayer;
import net.swofty.type.skyblockgeneric.mission.missions.crimsonisle.MissionTalkToVillagers;
import net.swofty.type.skyblockgeneric.mission.missions.crimsonisle.MissionTalkToVillagers.Town;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Predicate;

/**
 * A resident with a one-time greeting and random lines afterwards. Residents that belong to a town
 * also count towards Elle's request to talk to the villagers of both factions.
 */
public abstract class CrimsonVillager extends CrimsonNpc {
    private static final String GREETING = "greeting";
    protected static final String[] REFUSALS = {
            "You seem suspicious.",
            "Sorry, I can't talk to you right now.",
            "Please stop bothering me."
    };

    private final @Nullable Town town;
    private final String[] greeting;
    private final String[][] idle;

    protected CrimsonVillager(String name, CrimsonLook look, @Nullable Town town, Pos position,
                              String[] greeting, String[]... idle) {
        this(name, look, town, position, _ -> true, greeting, idle);
    }

    protected CrimsonVillager(String name, CrimsonLook look, @Nullable Town town, Pos position,
                              Predicate<SkyBlockPlayer> visible, String[] greeting, String[]... idle) {
        super(name, look, position, visible);
        this.town = town;
        this.greeting = greeting;
        this.idle = idle;
    }

    protected static String[] lines(String... lines) {
        return lines;
    }

    public boolean isWantedByElle(SkyBlockPlayer player) {
        return town != null && MissionTalkToVillagers.canTalkTo(player, town, getName());
    }

    @Override
    public final void onClick(NPCInteractEvent event) {
        SkyBlockPlayer player = (SkyBlockPlayer) event.player();
        if (isInDialogue(player)) return;

        if (town != null && player.getMissionData().isCurrentlyActive(MissionTalkToVillagers.ID)) {
            int conversation = MissionTalkToVillagers.talkTo(player, town, getName());
            if (conversation == 0) {
                setRandomDialogue(player, "refusal-", REFUSALS.length);
            } else {
                setDialogue(player, "quest-" + conversation);
            }
            return;
        }

        if (greeting.length > 0 && !hasSpoken(player, GREETING)) {
            markSpoken(player, GREETING);
            setDialogue(player, GREETING).thenRun(() -> onGreeted(player));
            return;
        }
        onTalk(player);
    }

    protected void onGreeted(SkyBlockPlayer player) {
    }

    protected void onTalk(SkyBlockPlayer player) {
        if (idle.length == 0) {
            setDialogue(player, GREETING);
        } else {
            setRandomDialogue(player, "idle-", idle.length);
        }
    }

    protected List<DialogueSet> extraDialogues(@Nullable SkyBlockPlayer player) {
        return List.of();
    }

    protected static DialogueSet dialogue(String key, String... lines) {
        return DialogueSet.builder().key(key).lines(lines).build();
    }

    @Override
    protected final DialogueSet[] dialogues(@Nullable HypixelPlayer hypixelPlayer) {
        SkyBlockPlayer player = (SkyBlockPlayer) hypixelPlayer;
        List<DialogueSet> sets = new ArrayList<>(extraDialogues(player));
        if (greeting.length > 0) sets.add(dialogue(GREETING, withPlayerName(greeting, player)));
        for (int i = 0; i < idle.length; i++) {
            sets.add(dialogue("idle-" + i, idle[i]));
        }
        if (town != null) {
            for (int i = 0; i < REFUSALS.length; i++) {
                sets.add(dialogue("refusal-" + i, REFUSALS[i]));
            }
            sets.addAll(town == Town.SCARLETON ? scarletonDialogues(player) : dragontailDialogues());
        }
        return sets.toArray(DialogueSet[]::new);
    }

    private static String[] withPlayerName(String[] lines, @Nullable SkyBlockPlayer player) {
        String name = player == null ? "" : player.getUsername();
        return Arrays.stream(lines).map(line -> line.replace("[player]", name)).toArray(String[]::new);
    }

    private static List<DialogueSet> scarletonDialogues(@Nullable SkyBlockPlayer player) {
        int intelligence = player == null ? 0
                : (int) player.getStatistics().allStatistics().getOverall(ItemStatistic.INTELLIGENCE).doubleValue();
        return List.of(
                dialogue("quest-1",
                        "Oh, a new face! Welcome to the <5>City of Magic<f>!",
                        "We used to be Pig Farmers centuries ago, but thanks to <7>Sulphur <f>we are now superior beings capable of mastering the magical elements!",
                        "If you are interested in tourist attractions I suggest you visit our <5>Cathedral<f>, which is also our Academy now."),
                dialogue("quest-2", "<b>" + intelligence + " <f>Intelligence! " + intelligenceRemark(intelligence)),
                dialogue("quest-3",
                        "Have you tried the new ability phone?",
                        "The new one is barely better than the one from last year, people still buy them like sheep...",
                        "Wait, you don't even have an <3>Abiphone<f>?",
                        "Yikes..."),
                dialogue("quest-4",
                        "Ah, the Piglins yes, quite troublesome they are.",
                        "I wouldn't go there if I were you.")
        );
    }

    private static String intelligenceRemark(int intelligence) {
        if (intelligence < 1000) return "That's...ok I guess!";
        if (intelligence <= 2000) return "Wow that's not bad at all!";
        return "What, how? Who are you even?";
    }

    private static List<DialogueSet> dragontailDialogues() {
        return List.of(
                dialogue("quest-1",
                        "Are you a Wizard?",
                        "Well you don't look like one, and you don't smell like one either.",
                        "In that case, I have nothing against you. I wish you a sulphuric day sir."),
                dialogue("quest-2",
                        "Hello stranger. Are you looking to join our faction?",
                        "What a fantastic choice!",
                        "We have a range of motives far deeper and more interesting than those terrible fire mages.",
                        "Joining our faction is quite hard but I'm sure an incredible individual like you will manage!"),
                dialogue("quest-3", "Sul-phur", "Sulphur?", "Me Sulphur."),
                dialogue("quest-4",
                        "Are you a Hero?",
                        "Did you come to free us from the everlasting threat of the wizards?",
                        "The mighty Volcano is protecting us, but for how long?")
        );
    }
}
