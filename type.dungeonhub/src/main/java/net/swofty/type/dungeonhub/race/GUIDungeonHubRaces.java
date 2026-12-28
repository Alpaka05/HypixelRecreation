package net.swofty.type.dungeonhub.race;

import net.minestom.server.inventory.InventoryType;
import net.minestom.server.item.ItemStack;
import net.minestom.server.item.Material;
import net.swofty.commons.text.Text;
import net.swofty.type.generic.gui.inventory.ItemStacks;
import net.swofty.type.generic.gui.v2.Components;
import net.swofty.type.generic.gui.v2.View;
import net.swofty.type.generic.gui.v2.ViewConfiguration;
import net.swofty.type.generic.gui.v2.ViewLayout;
import net.swofty.type.generic.gui.v2.context.ViewContext;
import net.swofty.type.skyblockgeneric.race.RaceManager;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.ArrayList;
import java.util.List;

public class GUIDungeonHubRaces implements View<GUIDungeonHubRaces.State> {
    private static final int FIRST_SLOT = 11;

    public record State(boolean runback) {
    }

    @Override
    public ViewConfiguration<State> configuration() {
        return new ViewConfiguration<>("Dungeon Hub Races", InventoryType.CHEST_6_ROW);
    }

    @Override
    public void layout(ViewLayout<State> layout, State state, ViewContext ctx) {
        Components.fill(layout);
        for (DungeonHubRace.Course course : DungeonHubRace.Course.values()) {
            for (DungeonHubRace.Setting setting : DungeonHubRace.Setting.values()) {
                layout.slot(FIRST_SLOT + course.ordinal() * 9 + setting.ordinal() + (setting.ordinal() > 1 ? 1 : 0),
                        (s, c) -> raceItem((SkyBlockPlayer) c.player(), DungeonHubRaces.get(course, setting, s.runback())),
                        (click, c) -> {
                            SkyBlockPlayer player = (SkyBlockPlayer) c.player();
                            DungeonHubRaces.select(player, DungeonHubRaces.get(course, setting, click.state().runback()));
                            player.closeInventory();
                        });
            }
        }
        layout.slot(50, (s, _) -> ItemStacks.item(s.runback() ? Material.LIME_DYE : Material.GRAY_DYE, """
                <a>Runback
                <7>Run back to the start after
                <7>reaching the finish.

                <7>Currently: {}

                <e>Click to toggle!""", Text.parse(s.runback() ? "<a>ON" : "<c>OFF")),
                (_, c) -> c.session(State.class).update(s -> new State(!s.runback())));
        Components.close(layout, 49);
    }

    private static ItemStack.Builder raceItem(SkyBlockPlayer player, RaceManager manager) {
        DungeonHubRace race = (DungeonHubRace) manager.getRace();
        long best = race.bestTime(player);
        List<Text> lore = new ArrayList<>();
        lore.add(Text.of("<8>{}", race.getSetting().getDisplayName()));
        lore.add(Text.empty());
        lore.add(Text.of("<7>Objectives:"));
        for (int seconds : race.getObjectives()) {
            lore.add(Text.of(best <= seconds * 1_000L ? "<a>✔ {}" : "<c>✖ {}", DungeonHubRace.format(seconds * 1_000L)));
        }
        lore.add(Text.empty());
        lore.add(Text.of("<7>Best time: <e>{}", best == Long.MAX_VALUE ? "None" : DungeonHubRace.format(best)));
        lore.add(Text.empty());
        lore.add(Text.of("<e>Click to select!"));
        return ItemStacks.item(switch (race.getCourse()) {
            case CRYSTAL_CORE -> Material.DIAMOND;
            case GIANT_MUSHROOM -> Material.RED_MUSHROOM_BLOCK;
            case PRECURSOR_RUINS -> Material.MOSSY_COBBLESTONE;
        }, 1, Text.of("<6>{} Race", race.getCourse().getDisplayName()), lore);
    }
}
