package net.swofty.type.crimsonisle.npcs.faction;

import net.minestom.server.coordinate.Pos;
import net.minestom.server.entity.EntityType;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.generic.user.HypixelPlayer;
import net.swofty.type.skyblockgeneric.crimson.CrimsonFaction;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.Nullable;

import java.time.Duration;

public class NPCPomtair extends FactionDonationNpc {
    public NPCPomtair() {
        super("<c>Pomtair", EntityType.PIGLIN, new Pos(-569.5, 120, -775.5), CrimsonFaction.BARBARIAN,
                "POMTAIR", 50, Duration.ofDays(1));
    }

    @Override
    protected @Nullable ItemType requestedItem(SkyBlockPlayer player) {
        return ItemType.ENCHANTED_BONE_MEAL;
    }

    @Override
    protected DialogueSet[] dialogues(HypixelPlayer player) {
        return new DialogueSet[]{
                lines("outsider",
                        "I don't know...",
                        "What can I do, this is agony...",
                        "If only I were smarter..."),
                lines("request",
                        "Ahh...I don't know what I'm going to do...",
                        "This is rough to be honest, my potatoes...",
                        "I just want to eat something other than nether wart for once in my life...",
                        "And potatoes look so yummy and juicy...but water...instantly evaporates around here...",
                        "I'm just...so sad..."),
                lines("delivered",
                        "Oh thanks, I really appreciate you! You are a hero to me.",
                        "You help me like someone would help an insect stuck in a puddle."),
                lines("waiting",
                        "I'm so untalented, I'll probably burn the potatoes when I cook them.",
                        "I hope I won't lose this Enchanted Bone Meal...",
                        "Why did I not think of this...")
        };
    }
}
