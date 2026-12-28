package net.swofty.type.crimsonisle.npcs.faction;

import net.minestom.server.coordinate.Pos;
import net.minestom.server.entity.EntityType;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.generic.user.HypixelPlayer;
import net.swofty.type.skyblockgeneric.crimson.CrimsonFaction;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.Nullable;

import java.time.Duration;

public class NPCAvorius extends FactionDonationNpc {
    public NPCAvorius() {
        super("<5>Avorius", EntityType.PLAYER, new Pos(-152.5, 128, -809.5), CrimsonFaction.MAGE,
                "AVORIUS", 5, Duration.ofDays(3));
    }

    @Override
    protected @Nullable ItemType requestedItem(SkyBlockPlayer player) {
        return ItemType.get("CUP_OF_BLOOD");
    }

    @Override
    protected DialogueSet[] dialogues(HypixelPlayer player) {
        return new DialogueSet[]{
                lines("outsider",
                        "I can't be seen conversing with you right now!"),
                lines("request",
                        "Have you noticed how everyone around here kind of resembles a Vampire?",
                        "It would be a pretty convenient place for a Vampire to hide.",
                        "Not that I'm a Vampire of course - I am definitely not."),
                lines("delivered",
                        "A Cup of Blood? What a strange present, I'm sure a Vampire would like that.",
                        "Thanks for the gift. I really appreciate it. Of course I won't be drinking that."),
                lines("waiting",
                        "My thirst is quenched!",
                        "Err, from water and other non-Vampire liquids that is.",
                        "Thank you for the gesture though!")
        };
    }
}
