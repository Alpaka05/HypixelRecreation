package net.swofty.type.skyblockgeneric.gui.inventories.farming;

import net.minestom.server.inventory.click.Click;
import net.swofty.type.generic.data.domain.PlayerDataService;
import net.swofty.type.generic.gui.inventory.ItemStacks;
import net.swofty.type.generic.gui.v2.DefaultState;
import net.swofty.type.generic.gui.v2.View;
import net.swofty.type.generic.gui.v2.ViewLayout;
import net.swofty.type.generic.gui.v2.ViewNavigator;
import net.swofty.type.generic.gui.v2.ViewSession;
import net.swofty.type.generic.gui.v2.context.ClickContext;
import net.swofty.type.skyblockgeneric.data.SkyBlockDomain;
import net.swofty.type.skyblockgeneric.farming.contest.ContestBracket.Medal;
import net.swofty.type.skyblockgeneric.farming.contest.FarmingUpgrades;
import net.swofty.type.skyblockgeneric.farming.contest.JacobContests;
import net.swofty.type.skyblockgeneric.garden.GardenData.ContestParticipation;
import net.swofty.type.skyblockgeneric.garden.GardenData.GardenPersonalData;
import net.swofty.type.skyblockgeneric.levels.LevelTestServer;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FarmingMenusTest {
    private SkyBlockPlayer player;
    private GardenPersonalData personal;

    @BeforeAll
    static void load() throws IOException {
        LevelTestServer.load();
    }

    @BeforeEach
    void join() {
        player = LevelTestServer.player();
        personal = JacobContests.personal(player);
    }

    @AfterEach
    void leave() {
        ViewNavigator.remove(player);
        PlayerDataService.evict(SkyBlockDomain.KEY, player.getUuid());
    }

    private ViewSession<DefaultState> open(View<DefaultState> menu) {
        return ViewNavigator.get(player).replace(menu, new DefaultState());
    }

    private void click(ViewSession<DefaultState> session, int slot) {
        ViewLayout<DefaultState> layout = new ViewLayout<>(session.view().configuration().getInventoryType());
        session.view().layout(layout, session.state(), session.context());
        layout.components().get(slot).onClick().accept(new ClickContext<>(slot, new Click.Left(slot), player, session.state()), session.context());
    }

    private static String text(ViewSession<DefaultState> session, int slot) {
        var item = session.inventory().getItemStack(slot);
        String text = ItemStacks.nameText(item).plain() + "\n"
                + String.join("\n", ItemStacks.loreText(item).stream().map(line -> line.plain()).toList());
        assertFalse(text.contains("{") || text.contains("<stat"), text);
        return text;
    }

    @Test
    void anitaTradesMedalsAndUpgrades() {
        personal.getMedals().put(Medal.GOLD.name(), 3);
        ViewSession<DefaultState> session = open(new GUIAnita());
        assertTrue(text(session, 4).contains("Wheat: None"));
        assertTrue(text(session, 13).contains("Requires gold in 1 different crops"));

        click(session, 11);
        assertEquals(1, personal.getExtraFarmingFortune());
        assertTrue(text(session, 11).contains("Jacob's Ticket x50"), text(session, 11));
        click(session, 13);
        assertEquals(0, personal.getFarmingLevelCap());

        click(session, 30);
        assertEquals(1, FarmingUpgrades.medals(player, Medal.GOLD));
        assertEquals(4, FarmingUpgrades.medals(player, Medal.SILVER));
        click(session, 31);
        assertEquals(2, FarmingUpgrades.medals(player, Medal.GOLD));
        assertEquals(0, FarmingUpgrades.medals(player, Medal.SILVER));
        for (int slot : new int[]{15, 19, 20, 21, 23, 24, 28, 29, 32, 33, 34}) assertTrue(text(session, slot).contains("Click to trade!"));
    }

    @Test
    void jacobShowsResultsAndPaysThemOut() {
        ContestParticipation contest = new ContestParticipation();
        contest.getCollected().put("CACTUS", 12_345L);
        contest.setCrop("CACTUS");
        contest.setBracket("PLATINUM");
        contest.setPosition(3);
        contest.setParticipants(80);
        contest.setSettled(true);
        personal.getFarmingContests().put(5L, contest);

        ViewSession<DefaultState> session = open(new GUIJacobContests());
        assertTrue(text(session, 13).contains("Contest service unavailable"));
        String rewards = text(session, 15);
        assertTrue(rewards.contains("Collected 12,345 crops.") && rewards.contains("You placed in the PLATINUM bracket!"), rewards);

        int bits = player.getBits();
        click(session, 15);
        assertEquals(1, FarmingUpgrades.medals(player, Medal.GOLD));
        assertEquals(1, FarmingUpgrades.medals(player, Medal.BRONZE));
        assertTrue(player.getBits() >= bits + 70);
        assertTrue(personal.getFarmingContests().isEmpty());
    }
}
