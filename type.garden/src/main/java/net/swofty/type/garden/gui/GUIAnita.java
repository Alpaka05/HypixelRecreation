package net.swofty.type.garden.gui;

import net.minestom.server.inventory.InventoryType;
import net.minestom.server.item.Material;
import net.swofty.commons.StringUtility;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.generic.gui.inventory.ItemStackCreator;
import net.swofty.type.generic.gui.v2.Components;
import net.swofty.type.generic.gui.v2.DefaultState;
import net.swofty.type.generic.gui.v2.StatelessView;
import net.swofty.type.generic.gui.v2.ViewConfiguration;
import net.swofty.type.generic.gui.v2.ViewLayout;
import net.swofty.type.generic.gui.v2.context.ViewContext;
import net.swofty.type.skyblockgeneric.garden.GardenData;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GUIAnita extends StatelessView {
    private static final int MEDALS_PER_ACCESSORY = 2;

    @Override
    public ViewConfiguration<DefaultState> configuration() {
        return new ViewConfiguration<>("Anita", InventoryType.CHEST_6_ROW);
    }

    @Override
    public void layout(ViewLayout<DefaultState> layout, DefaultState state, ViewContext ctx) {
        Components.backOrClose(layout, 49, ctx);

        SkyBlockPlayer player = (SkyBlockPlayer) ctx.player();

        layout.slot(20, ItemStackCreator.getStack(
            "§aContest Overview",
            Material.WHEAT,
            1,
            "§7Jacob's Tickets: §a" + GardenGuiSupport.personal(player).getJacobsTickets(),
            "§6Gold Medals: §6" + GardenGuiSupport.getMedalCount(player, "gold"),
            "§fSilver Medals: §f" + GardenGuiSupport.getMedalCount(player, "silver"),
            "§cBronze Medals: §c" + GardenGuiSupport.getMedalCount(player, "bronze"),
            "",
            "§eClick to view!"
        ), (click, c) -> c.push(new GUIJacobSFarmingContests()));

        layout.slot(22, ItemStackCreator.getStack(
            "§aPersonal Bests",
            Material.PAPER,
            1,
            "§7Tracked crop personal bests:",
            "§e" + GardenGuiSupport.personal(player).getContestPersonalBests().size(),
            "",
            "§7Anita purchases tracked:",
            "§e" + GardenGuiSupport.personal(player).getAnitaPurchases().size()
        ));

        layout.slot(24, ItemStackCreator.getStackHead(
            "§aGarden Chips",
            "560aa469cc6b667dbcbfdc63e827b7c05ca7726af8a178a4aa2e8ffa2690e843",
            1,
            "§7Manage redeemed Chips and spend",
            "§2Sowdust §7on upgrades.",
            "",
            "§eClick to view!"
        ), (click, c) -> c.push(new GUIManageChips()));

        accessory(layout, 30, ItemType.ANITA_TALISMAN, null, "BRONZE", 32);
        accessory(layout, 31, ItemType.ANITA_RING, ItemType.ANITA_TALISMAN, "SILVER", 64);
        accessory(layout, 32, ItemType.ANITA_ARTIFACT, ItemType.ANITA_RING, "GOLD", 100);
    }

    private static void accessory(ViewLayout<DefaultState> layout, int slot, ItemType accessory,
                                  @Nullable ItemType upgradesFrom, String medal, int tickets) {
        layout.slot(slot, (s, c) -> {
            List<String> lore = new ArrayList<>(List.of("§7Cost",
                "§f" + MEDALS_PER_ACCESSORY + " " + StringUtility.toNormalCase(medal) + " Medals",
                "§aJacob's Ticket §8x" + tickets));
            if (upgradesFrom != null) lore.add("§f" + upgradesFrom.getDisplayName());
            lore.addAll(List.of("", "§eClick to trade!"));
            return GardenGuiSupport.itemWithLore(accessory.name(), "§a" + accessory.getDisplayName(), lore);
        }, (click, c) -> {
            purchase((SkyBlockPlayer) c.player(), accessory, upgradesFrom, medal, tickets);
            c.session(Object.class).refresh();
        });
    }

    private static void purchase(SkyBlockPlayer player, ItemType accessory, @Nullable ItemType upgradesFrom,
                                 String medal, int tickets) {
        GardenData.GardenPersonalData personal = GardenGuiSupport.personal(player);
        int medals = GardenGuiSupport.getMedalCount(player, medal);
        if (medals < MEDALS_PER_ACCESSORY || personal.getJacobsTickets() < tickets
            || upgradesFrom != null && !player.removeItemFromPlayer(upgradesFrom, 1)) {
            player.sendMessage("§cYou don't have the required items!");
            return;
        }
        Map<String, Integer> remainingMedals = new HashMap<>(personal.getMedals());
        remainingMedals.put(medal, medals - MEDALS_PER_ACCESSORY);
        personal.setMedals(remainingMedals);
        personal.setJacobsTickets(personal.getJacobsTickets() - tickets);
        player.addAndUpdateItem(accessory);
        player.playSuccessSound();
    }
}
