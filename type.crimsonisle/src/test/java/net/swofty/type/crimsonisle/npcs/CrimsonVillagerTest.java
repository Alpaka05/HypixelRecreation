package net.swofty.type.crimsonisle.npcs;

import net.minestom.server.MinecraftServer;
import net.minestom.server.coordinate.Pos;
import net.swofty.type.generic.entity.npc.HypixelNPC;
import net.swofty.type.skyblockgeneric.SkyBlockGenericLoader;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CrimsonVillagerTest {
    private static List<CrimsonVillager> villagers;

    @BeforeAll
    static void createVillagers() {
        MinecraftServer.init();
        villagers = SkyBlockGenericLoader.loopThroughPackage("net.swofty.type.crimsonisle.npcs", HypixelNPC.class)
                .filter(CrimsonVillager.class::isInstance)
                .map(CrimsonVillager.class::cast)
                .toList();
    }

    @Test
    void everyVillagerClassCanBeCreated() {
        assertEquals(49, villagers.size());
    }

    @Test
    void everyDialogueHasLinesAndAUniqueKey() {
        villagers.forEach(villager -> {
            HypixelNPC.DialogueSet[] dialogues = villager.dialogues(null);
            Set<String> keys = new HashSet<>();
            for (HypixelNPC.DialogueSet dialogue : dialogues) {
                assertTrue(keys.add(dialogue.key()), villager.getName() + " repeats " + dialogue.key());
                assertTrue(dialogue.lines().length > 0, villager.getName() + " has no lines for " + dialogue.key());
            }
        });
    }

    @Test
    void bothTownsHaveEnoughVillagersForElle() {
        assertTrue(countInTown("Oh, a new face! Welcome to the City of Magic!") >= 4);
        assertTrue(countInTown("Are you a Wizard?") >= 4);
    }

    @Test
    void noTwoVillagersShareASpot() {
        Set<Pos> positions = new HashSet<>();
        villagers.forEach(villager -> assertTrue(positions.add(villager.getParameters().position(null)), villager.getName()));
    }

    @Test
    void elleHasOneNpcPerPlace() {
        assertEquals(NPCElle.Place.values().length, NPCElle.createAll().size());
    }

    private static long countInTown(String firstQuestLine) {
        return villagers.stream()
                .flatMap(villager -> Arrays.stream(villager.dialogues(null)))
                .filter(dialogue -> dialogue.key().equals("quest-1"))
                .filter(dialogue -> dialogue.lines()[0].plain().equals(firstQuestLine))
                .count();
    }
}
