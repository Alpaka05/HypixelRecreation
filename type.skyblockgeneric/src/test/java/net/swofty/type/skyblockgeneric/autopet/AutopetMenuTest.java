package net.swofty.type.skyblockgeneric.autopet;

import net.minestom.server.event.inventory.InventoryPreClickEvent;
import net.minestom.server.inventory.Inventory;
import net.minestom.server.inventory.click.Click;
import net.minestom.server.item.Material;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.item.Rarity;
import net.swofty.type.generic.gui.v2.ViewNavigator;
import net.swofty.type.skyblockgeneric.bestiary.BestiaryRegistry;
import net.swofty.type.skyblockgeneric.gui.inventories.sbmenu.autopet.GUIAutopet;
import net.swofty.type.skyblockgeneric.item.pet.PetTestPlayer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AutopetMenuTest {
    private PetTestPlayer player;

    @BeforeAll
    static void load() throws Exception {
        PetTestPlayer.loadItems();
        BestiaryRegistry.loadAll();
    }

    @BeforeEach
    void openRules() {
        player = new PetTestPlayer();
        player.own(ItemType.LION_PET, Rarity.LEGENDARY, 100);
        Autopet.data(player).setUnlockedRules(2);
        player.openView(new GUIAutopet());
    }

    @AfterEach
    void leave() {
        ViewNavigator.remove(player);
        player.leave();
    }

    private Inventory menu() {
        return (Inventory) player.getOpenInventory();
    }

    private void click(int slot) {
        ViewNavigator.get(player).getCurrentSession()
                .onPreClickEvent(new InventoryPreClickEvent(menu(), player, new Click.Left(slot)));
    }

    private List<AutopetRule> rules() {
        return Autopet.data(player).getRules();
    }

    @Test
    void aRuleIsCreatedEditedAndDeleted() {
        assertEquals(Material.GREEN_STAINED_GLASS_PANE, menu().getItemStack(11).material());
        assertEquals(Material.RED_STAINED_GLASS_PANE, menu().getItemStack(12).material());

        click(10); // empty rule
        click(11); // gain skill XP
        click(10); // Combat
        click(10); // the only pet
        AutopetRule rule = new AutopetRule(ItemType.LION_PET, AutopetTrigger.GAIN_SKILL_XP, "COMBAT", List.of());
        assertEquals(List.of(rule), rules());
        assertEquals(Material.EXPERIENCE_BOTTLE, menu().getItemStack(10).material());

        click(10); // the rule
        click(29); // empty exception
        click(16); // Thursday
        assertEquals(List.of(new AutopetRule.Except(AutopetException.THURSDAY, null)), rules().getFirst().exceptions());
        click(30);
        click(10); // in an island
        click(10); // the first one
        assertEquals(2, rules().getFirst().exceptions().size());
        click(29);
        assertEquals(AutopetException.IN_ISLAND, rules().getFirst().exceptions().getFirst().type());

        click(50);
        assertEquals(List.of(), rules());
        assertEquals(Material.GREEN_STAINED_GLASS_PANE, menu().getItemStack(10).material());
    }

    @Test
    void aTriggerWithoutOptionsGoesStraightToThePet() {
        click(10);
        click(10);
        click(10);
        assertEquals(List.of(new AutopetRule(ItemType.LION_PET, AutopetTrigger.LOGIN, null, List.of())), rules());
        assertEquals(Material.OAK_DOOR, menu().getItemStack(10).material());
    }

    @Test
    void everyOptionHasANameAndAnIcon() {
        for (AutopetOptions options : AutopetOptions.values()) {
            List<AutopetOptions.Option> list = options.list(player);
            assertFalse(list.isEmpty(), options.name());
            assertEquals(list.size(), list.stream().map(AutopetOptions.Option::id).distinct().count(), options.name());
            for (AutopetOptions.Option option : list) {
                assertFalse(option.icon().render().build().isAir(), option.id());
                assertEquals(option.name(), options.nameOf(player, option.id()));
            }
        }
    }
}
