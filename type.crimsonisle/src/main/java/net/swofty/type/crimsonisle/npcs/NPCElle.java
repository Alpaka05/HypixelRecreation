package net.swofty.type.crimsonisle.npcs;

import lombok.RequiredArgsConstructor;
import net.kyori.adventure.text.format.NamedTextColor;
import net.minestom.server.coordinate.Pos;
import net.swofty.type.crimsonisle.kuudra.KuudraPlayer;
import net.swofty.type.crimsonisle.kuudra.KuudraQueue;
import net.swofty.type.generic.entity.npc.NPCOption;
import net.swofty.type.generic.event.custom.NPCInteractEvent;
import net.swofty.type.generic.user.HypixelPlayer;
import net.swofty.type.skyblockgeneric.crimson.CrimsonFaction;
import net.swofty.type.skyblockgeneric.crimson.CrimsonIsleService;
import net.swofty.type.skyblockgeneric.crimson.KuudraProgress;
import net.swofty.type.skyblockgeneric.item.set.KuudraTier;
import net.swofty.type.skyblockgeneric.mission.MissionData;
import net.swofty.type.skyblockgeneric.mission.missions.crimsonisle.MissionBringElleItems;
import net.swofty.type.skyblockgeneric.mission.missions.crimsonisle.MissionExploreCrimsonIsle;
import net.swofty.type.skyblockgeneric.mission.missions.crimsonisle.MissionReturnToElle;
import net.swofty.type.skyblockgeneric.mission.missions.crimsonisle.MissionTalkToElle;
import net.swofty.type.skyblockgeneric.mission.missions.crimsonisle.MissionTalkToVillagers;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** Elle moves around the island as her quest advances, so there is one NPC per place she waits at. */
public class NPCElle extends CrimsonNpc {
    /** Where players stand when they come back from Kuudra. */
    public static final Pos SKULL_ARRIVAL = Place.FORGOTTEN_SKULL.position.add(0, 0, 1);
    private static final Map<Place, NPCElle> ELLES = new EnumMap<>(Place.class);

    private final Place place;

    private NPCElle(Place place) {
        super("<c>Elle", CrimsonLook.ELLE, place.position, player -> isAt(player, place));
        this.place = place;
    }

    @RequiredArgsConstructor
    public enum Place {
        ISLAND_ENTRANCE(new Pos(-364.5, 80, -476.5)),
        STRONGHOLD(new Pos(-360.5, 86, -517.5)),
        DRAGONTAIL(new Pos(-563.5, 98, -681.5)),
        CHIEFS_HUT(new Pos(-595.5, 108, -671.5)),
        COMMUNITY_CENTER(new Pos(-125.5, 92, -761.5)),
        FORGOTTEN_SKULL(new Pos(-369, 113, -1026));

        private final Pos position;
    }

    public static List<NPCElle> createAll() {
        Arrays.stream(Place.values()).forEach(place -> ELLES.put(place, new NPCElle(place)));
        return List.copyOf(ELLES.values());
    }

    /**
     * Turns a player without a faction away from a faction leader's rooms and continues Elle's quest.
     */
    public static void stopAtFactionLeader(SkyBlockPlayer player, boolean chiefsHut) {
        Place place = chiefsHut ? Place.CHIEFS_HUT : Place.COMMUNITY_CENTER;
        player.teleport(place.position.add(0, 0, 1));
        player.getMissionData().endMission(MissionExploreCrimsonIsle.ID);
        ELLES.get(place).setDialogue(player, chiefsHut ? "stop-chiefs-hut" : "stop-throne-room");
    }

    private static boolean isAt(SkyBlockPlayer player, Place place) {
        if (ELLES.get(place).isInDialogue(player)) return true;
        MissionData missions = player.getMissionData();
        return switch (place) {
            case ISLAND_ENTRANCE -> !missions.hasCompleted(MissionTalkToElle.ID);
            case STRONGHOLD -> missions.isCurrentlyActive(MissionBringElleItems.ID);
            case DRAGONTAIL -> missions.isCurrentlyActive(MissionExploreCrimsonIsle.ID);
            case CHIEFS_HUT, COMMUNITY_CENTER -> missions.hasCompleted(MissionExploreCrimsonIsle.ID);
            case FORGOTTEN_SKULL -> CrimsonIsleService.getData(player).getFaction() != null
                    && !KuudraProgress.hasCompleted(player, KuudraTier.BASIC);
        };
    }

    @Override
    public void onClick(NPCInteractEvent event) {
        SkyBlockPlayer player = (SkyBlockPlayer) event.player();
        if (isInDialogue(player)) return;

        switch (place) {
            case ISLAND_ENTRANCE -> askForHelp(player);
            case STRONGHOLD -> collectItems(player);
            case DRAGONTAIL -> setRandomDialogue(player, "explore-", 2);
            case CHIEFS_HUT, COMMUNITY_CENTER -> talkAboutFactions(player);
            case FORGOTTEN_SKULL -> offerKuudra(player);
        }
    }

    private void offerKuudra(SkyBlockPlayer player) {
        String question = hasSpoken(player, "kuudra") ? "kuudra-again" : "kuudra";
        markSpoken(player, "kuudra");
        setDialogue(player, question).thenRun(() -> NPCOption.sendOption(player, "elle_kuudra", true, List.of(
                option("yes", NamedTextColor.GREEN, "YES", () -> KuudraQueue.start((KuudraPlayer) player, KuudraTier.BASIC)),
                option("no", NamedTextColor.RED, "NO", () -> setDialogue(player, "kuudra-declined")))));
    }

    private void askForHelp(SkyBlockPlayer player) {
        if (!player.getMissionData().isCurrentlyActive(MissionTalkToElle.ID)) {
            setRandomDialogue(player, "busy-", 2);
            return;
        }

        String question = hasSpoken(player, "saved") ? "ask-again" : "saved";
        markSpoken(player, "saved");
        setDialogue(player, question).thenRun(() -> NPCOption.sendOption(player, "elle", true, List.of(
                NPCOption.Option.builder()
                        .key("no").color(NamedTextColor.RED).bold(true).name("NO")
                        .action(_ -> setDialogue(player, "declined"))
                        .build(),
                NPCOption.Option.builder()
                        .key("yes").color(NamedTextColor.GREEN).bold(true).name("YES")
                        .action(_ -> acceptRequest(player))
                        .build()
        )));
    }

    private void acceptRequest(SkyBlockPlayer player) {
        if (!player.getMissionData().isCurrentlyActive(MissionTalkToElle.ID)) return;
        setDialogue(player, "accepted");
        player.getMissionData().endMission(MissionTalkToElle.ID);
    }

    private void collectItems(SkyBlockPlayer player) {
        if (!player.getMissionData().isCurrentlyActive(MissionBringElleItems.ID)) return;
        if (!hasSpoken(player, "items")) {
            markSpoken(player, "items");
            setDialogue(player, "items");
            return;
        }
        if (!MissionBringElleItems.takeItems(player)) {
            setRandomDialogue(player, "waiting-", 3);
            return;
        }
        setDialogue(player, "delivered");
        player.getMissionData().endMission(MissionBringElleItems.ID);
    }

    private void talkAboutFactions(SkyBlockPlayer player) {
        MissionData missions = player.getMissionData();
        if (missions.isCurrentlyActive(MissionReturnToElle.ID)) {
            missions.endMission(MissionReturnToElle.ID);
            setDialogue(player, "villagers-done").thenRun(() -> askForFaction(player));
        } else if (missions.hasCompleted(MissionReturnToElle.ID)) {
            if (CrimsonIsleService.getData(player).getFaction() == null) {
                askForFaction(player);
            } else {
                offerSwitch(player);
            }
        } else if (missions.isCurrentlyActive(MissionTalkToVillagers.ID)) {
            setRandomDialogue(player, "villagers-", 3);
        } else {
            setDialogue(player, "villagers-0");
        }
    }

    private void askForFaction(SkyBlockPlayer player) {
        setDialogue(player, "choose").thenRun(() -> NPCOption.sendOption(player, "elle_choose_faction", false, List.of(
                option("barbarians", NamedTextColor.RED, "BARBARIANS", () -> join(player, null, CrimsonFaction.BARBARIAN)),
                option("mages", NamedTextColor.DARK_PURPLE, "MAGES", () -> join(player, null, CrimsonFaction.MAGE)))));
    }

    private void offerSwitch(SkyBlockPlayer player) {
        CrimsonFaction faction = CrimsonIsleService.getData(player).getFaction();
        setDialogue(player, "switch").thenRun(() -> NPCOption.sendOption(player, "elle_switch_faction", false, List.of(
                option("yes", NamedTextColor.GREEN, "YES", () -> join(player, faction, faction.opposite())),
                option("no", NamedTextColor.RED, "NO", () -> setDialogue(player, "stay")))));
    }

    private void join(SkyBlockPlayer player, @Nullable CrimsonFaction expected, CrimsonFaction chosen) {
        if (isInDialogue(player) || CrimsonIsleService.getData(player).getFaction() != expected) return;
        setDialogue(player, (expected == null ? "chose-" : "switch-") + chosen.name())
                .thenRun(() -> CrimsonIsleService.joinFaction(player, chosen));
    }

    private static NPCOption.Option option(String key, NamedTextColor color, String name, Runnable action) {
        return new NPCOption.Option(key, color, true, name, _ -> action.run());
    }

    @Override
    protected DialogueSet[] dialogues(HypixelPlayer player) {
        return new DialogueSet[]{
                dialogue("busy-0",
                        "ONE SECOND I'M PRETTY BUSY RIGHT NOW!"),
                dialogue("busy-1",
                        "COULD YOU HELP ME INSTEAD OF JUST SITTING THERE?!"),
                dialogue("saved",
                        "Wow, that was something!",
                        "I'm immune to fire but those monsters are still quite troublesome...",
                        "Thanks for your help, I seriously appreciate that.",
                        "I'm in a bit of a hurry, though. I need to collect <2>2 Spectre Dust<f>, <2>3 Blaze Ashes<f>, <2>4 Magma Chunks<f> and I'm super late.",
                        "Will you help me?"),
                dialogue("ask-again",
                        "Will you help me?"),
                dialogue("declined",
                        "Okay, that's fine. I just won't be able to buy food today and I won't be able to pay my rent.",
                        "I might also die finding those items and you'll have that on your conscience.",
                        "Have a nice day."),
                dialogue("accepted",
                        "Thanks! You seem pretty strong, all you have to do is exterminate some of the monsters around. Follow me!"),
                dialogue("items",
                        "Here, some of the mobs are inside that building and some are on the outside if you follow the path. Piece of cake!",
                        "I need <2>2 Spectre Dust<f>, <2>3 Blaze Ashes<f>, <2>4 Magma Chunks<f>."),
                dialogue("waiting-0",
                        "Most monsters around drop valuable items, you can make a living killing them."),
                dialogue("waiting-1",
                        "I'll be right there, I need to catch my breath."),
                dialogue("waiting-2",
                        "I needed <2>2 Spectre Dust<f>, <2>3 Blaze Ashes<f>, <2>4 Magma Chunks<f>."),
                dialogue("delivered",
                        "Oh, you already got everything?",
                        "Yoink!",
                        "Thanks for the items, that's super nice of you!",
                        "You are new around here, right? Never seen you before.",
                        "You are probably wondering what the heck happened to this place?",
                        "This land actually used to be a peaceful forest with farmers, a long long time ago.",
                        "When the <c>Emperor Dragon<f> destroyed the world something awakened deep below the surface.",
                        "The giant volcano emerged and it kept on growing, over the centuries the whole place changed for the worse.",
                        "I've really got to go now but if you are interested I suggest you explore the island a bit more.",
                        "Thanks for your help, see you around!"),
                dialogue("explore-0",
                        "Why don't you explore the Village a bit more?"),
                dialogue("explore-1",
                        "You don't need to follow me everywhere you know?"),
                dialogue("stop-throne-room",
                        "Wow careful, you can't simply enter this building, this place is the residence of the <2>Queen<f>!",
                        "There are 2 different <c>Factions<f> on this island with incredible tensions between them!",
                        "They don't mind travelers but you have to earn their trust before you can do such things.",
                        "In fact, you'll have to <2>choose a faction<f>, but it's a little bit early for that.",
                        "Joining a faction is an important choice, I suggest you get to know the two factions first.",
                        "Perhaps you should start by <2>talking to multiple villagers from each faction<f>.",
                        "The other faction is on the other side of the island."),
                dialogue("stop-chiefs-hut",
                        "Wow careful, you can't simply enter this building, this place is the residence of the <2>Chief<f>!",
                        "There are 2 different <c>Factions<f> on this island with incredible tensions between them!",
                        "They don't mind travelers but you have to earn their trust before you can do such things.",
                        "In fact, you'll have to <2>choose a faction<f>, but it's a little bit early for that.",
                        "Joining a faction is an important choice, I suggest you get to know the two factions first.",
                        "Perhaps you should start by <2>talking to multiple villagers from each faction<f>.",
                        "The other faction is on the other side of the island."),
                dialogue("villagers-0",
                        "The history between the 2 factions is long and complicated."),
                dialogue("villagers-1",
                        "Talk to the villagers and come back to me."),
                dialogue("villagers-2",
                        "Make sure you also talk to villagers from the other faction before you make your choice."),
                dialogue("villagers-done",
                        "So you talked to a few villagers from both factions? Nice.",
                        "I hope you know which faction you want to join. But don't worry, you'll be able to change factions if you want.",
                        "However, changing factions usually means that you become unfriendly with your current faction."),
                dialogue("choose",
                        "Anyways, which faction did you choose?"),
                dialogue("chose-MAGE",
                        "Hum, so you chose the Mage Faction then."),
                dialogue("chose-BARBARIAN",
                        "You want to join the Barbarian Faction, hum.",
                        "What a strange choice."),
                dialogue("switch",
                        "How do you like your Faction?",
                        "If you want to swap Factions let me know, it really isn't that hard.",
                        "Do you want to change your Faction?"),
                dialogue("switch-MAGE",
                        "So you want to join the Mage Faction then..."),
                dialogue("switch-BARBARIAN",
                        "So you want to join the Barbarian Faction then..."),
                dialogue("stay",
                        "Great!"),
                dialogue("kuudra",
                        "<7>" + player.getUsername() + " <f>if you know other strong adventurers, now is the time to bring them.",
                        "This monster is something else, trust me.",
                        "Are you ready to fight?"),
                dialogue("kuudra-again",
                        "Are you ready?"),
                dialogue("kuudra-declined",
                        "Come back when you are ready, hurry up!")
        };
    }

    private static DialogueSet dialogue(String key, String... lines) {
        return DialogueSet.builder().key(key).lines(lines).build();
    }
}
