package net.swofty.type.crimsonisle.npcs.faction;

import net.kyori.adventure.text.format.NamedTextColor;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.entity.EntityType;
import net.swofty.type.generic.entity.npc.NPCOption;
import net.swofty.type.generic.event.custom.NPCInteractEvent;
import net.swofty.type.generic.user.HypixelPlayer;
import net.swofty.type.skyblockgeneric.crimson.CrimsonFaction;
import net.swofty.type.skyblockgeneric.crimson.CrimsonIsleService;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.List;

public class NPCElle extends CrimsonNpc {
    public NPCElle() {
        super("<6>Elle", EntityType.PLAYER, new Pos(-364.5, 80, -476.5));
    }

    @Override
    public void onClick(NPCInteractEvent event) {
        SkyBlockPlayer player = (SkyBlockPlayer) event.player();
        if (isInDialogue(player)) return;

        CrimsonFaction faction = CrimsonIsleService.getData(player).getFaction();
        if (faction == null) {
            setDialogue(player, "choose").thenAccept(key -> {
                if (key == null) return;
                NPCOption.sendOption(player, "elle_choose_faction", false, List.of(
                        option("barbarians", NamedTextColor.RED, "BARBARIANS", () -> join(player, null, CrimsonFaction.BARBARIAN)),
                        option("mages", NamedTextColor.DARK_PURPLE, "MAGES", () -> join(player, null, CrimsonFaction.MAGE))));
            });
            return;
        }

        setDialogue(player, "switch").thenAccept(key -> {
            if (key == null) return;
            NPCOption.sendOption(player, "elle_switch_faction", false, List.of(
                    option("yes", NamedTextColor.GREEN, "YES", () -> join(player, faction, faction.opposite())),
                    option("no", NamedTextColor.RED, "NO", () -> setDialogue(player, "stay"))));
        });
    }

    private void join(SkyBlockPlayer player, CrimsonFaction expected, CrimsonFaction chosen) {
        if (isInDialogue(player) || CrimsonIsleService.getData(player).getFaction() != expected) return;
        String dialogue = (expected == null ? "chose-" : "switch-") + chosen.name();
        setDialogue(player, dialogue).thenAccept(key -> {
            if (key != null) CrimsonIsleService.joinFaction(player, chosen);
        });
    }

    private static NPCOption.Option option(String key, NamedTextColor color, String name, Runnable action) {
        return new NPCOption.Option(key, color, true, name, _ -> action.run());
    }

    @Override
    protected DialogueSet[] dialogues(HypixelPlayer player) {
        return new DialogueSet[]{
                lines("choose",
                        "I hope you know which faction you want to join. But don't worry, you'll be able to change factions if you want.",
                        "Anyways, which faction did you choose?"),
                lines("chose-MAGE", "Hum, so you chose the Mage Faction then."),
                lines("chose-BARBARIAN", "You want to join the Barbarian Faction, hum.", "What a strange choice."),
                lines("switch",
                        "How do you like your Faction?",
                        "If you want to swap Factions let me know, it really isn't that hard.",
                        "Do you want to change your Faction?"),
                lines("switch-MAGE", "So you want to join the Mage Faction then..."),
                lines("switch-BARBARIAN", "So you want to join the Barbarian Faction then..."),
                lines("stay", "Great!")
        };
    }
}
