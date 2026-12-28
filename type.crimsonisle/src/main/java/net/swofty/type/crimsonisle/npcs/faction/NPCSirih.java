package net.swofty.type.crimsonisle.npcs.faction;

import net.minestom.server.coordinate.Pos;
import net.minestom.server.entity.EntityType;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.generic.user.HypixelPlayer;
import net.swofty.type.skyblockgeneric.crimson.CrimsonFaction;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.Nullable;

import java.time.Duration;

public class NPCSirih extends FactionDonationNpc {
    public NPCSirih() {
        super("<c>Sirih", EntityType.PIG, new Pos(-699.5, 131, -887.5), CrimsonFaction.BARBARIAN,
                "SIRIH", 10, Duration.ofDays(2));
    }

    @Override
    protected @Nullable ItemType requestedItem(SkyBlockPlayer player) {
        return ItemType.SULPHUR;
    }

    @Override
    protected DialogueSet[] dialogues(HypixelPlayer player) {
        return new DialogueSet[]{
                lines("outsider",
                        "Oink."),
                lines("request",
                        "Oink."),
                lines("delivered",
                        "Again...",
                        "I get so absorbed by my work...",
                        "Time really flies when you work on something you love.",
                        "Thanks for the Sulphur! I'll finish my new novel now."),
                lines("waiting",
                        "I'm a writer, so I need calm to concentrate on my new novel.",
                        "I really need to get back to work.")
        };
    }
}
