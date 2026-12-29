package net.swofty.type.crimsonisle.npcs;

import net.minestom.server.MinecraftServer;
import net.minestom.server.coordinate.Pos;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.item.attribute.ItemAttribute;
import net.swofty.type.crimsonisle.gui.GUIShopEngineer;
import net.swofty.type.generic.entity.npc.HypixelNPC;
import net.swofty.type.generic.entity.npc.configuration.HumanConfiguration;
import net.swofty.type.skyblockgeneric.SkyBlockGenericLoader;
import net.swofty.type.skyblockgeneric.gui.ShopView;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Base64;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CrimsonVillagerTest {
    private static List<CrimsonVillager> villagers;

    @BeforeAll
    static void createVillagers() {
        MinecraftServer.init();
        if (ItemAttribute.getPossibleAttributes().isEmpty()) ItemAttribute.registerItemAttributes();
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

    @Test
    void desperateEngineerWearsHisOwnSkinAndSellsTheGrappleshot() {
        HumanConfiguration look = (HumanConfiguration) new NPCDesperateEngineer().getParameters();
        String skin = new String(Base64.getDecoder().decode(look.texture(null)), StandardCharsets.UTF_8);
        assertTrue(skin.contains("775ea42050a478f28394884120b42091aa4212154876dc3d72062aea07cac0e9"), skin);
        assertNull(look.signature(null));

        List<ShopView.ShopItem> items = new GUIShopEngineer("Desperate Engineer").initialState().items();
        assertEquals(1, items.size());
        assertEquals(ItemType.MOODY_GRAPPLESHOT, items.getFirst().getItem().getAttributeHandler().getPotentialType());
        assertEquals("3700000 Coins", items.getFirst().getPrice().getGUIDisplay().getFirst().plain());
    }

    private static long countInTown(String firstQuestLine) {
        return villagers.stream()
                .flatMap(villager -> Arrays.stream(villager.dialogues(null)))
                .filter(dialogue -> dialogue.key().equals("quest-1"))
                .filter(dialogue -> dialogue.lines()[0].plain().equals(firstQuestLine))
                .count();
    }
}
