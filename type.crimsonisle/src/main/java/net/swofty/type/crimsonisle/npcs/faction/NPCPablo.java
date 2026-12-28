package net.swofty.type.crimsonisle.npcs.faction;

import net.minestom.server.coordinate.Pos;
import net.minestom.server.entity.EntityType;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.generic.user.HypixelPlayer;
import net.swofty.type.skyblockgeneric.crimson.CrimsonFaction;
import net.swofty.type.skyblockgeneric.crimson.CrimsonIsleService;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointCrimsonIsle.CrimsonIsleData;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.Nullable;

import java.time.Duration;
import java.util.concurrent.ThreadLocalRandom;

public class NPCPablo extends FactionDonationNpc {
    public NPCPablo() {
        super("<5>Pablo", EntityType.PLAYER, new Pos(-130, 127.5, -815.5), CrimsonFaction.MAGE,
                "PABLO", 25, Duration.ofDays(2));
    }

    @Override
    protected @Nullable ItemType requestedItem(SkyBlockPlayer player) {
        CrimsonIsleData data = CrimsonIsleService.getData(player);
        ItemType requested = data.getRequestedFlower() == null ? null : ItemType.get(data.getRequestedFlower());
        if (requested != null) return requested;

        ItemType flower = rollFlower();
        data.setRequestedFlower(flower.name());
        CrimsonIsleService.save(player, data);
        return flower;
    }

    private static ItemType rollFlower() {
        ItemType endStoneRose = ItemType.get("END_STONE_ROSE");
        int roll = ThreadLocalRandom.current().nextInt(100);
        if (roll < 10 && endStoneRose != null) return endStoneRose;
        return roll < 55 ? ItemType.ENCHANTED_DANDELION : ItemType.ENCHANTED_POPPY;
    }

    @Override
    protected void onDelivered(CrimsonIsleData data) {
        data.setRequestedFlower(null);
    }

    @Override
    protected DialogueSet[] dialogues(HypixelPlayer player) {
        String flower = player == null ? "flower" : requestedItem((SkyBlockPlayer) player).getDisplayName();
        return new DialogueSet[]{
                lines("outsider",
                        "I need quiet, please.",
                        "Sorry, but I need to concentrate."),
                lines("request",
                        "I am a modest painter.",
                        "I paint all sorts of things, but it costs a lot of colored dyes.",
                        "Could you help me and bring me some flowers? Most flowers cannot spawn on the Crimson Isle.",
                        "I need a " + flower + "."),
                lines("delivered",
                        "Thank you for supporting my passion.",
                        "I often need flowers, feel free to come back in a few days."),
                lines("waiting",
                        "I can sense a great deal of virtue in you. You are a source of inspiration.")
        };
    }
}
