package net.swofty.type.crimsonisle.gui;

import net.minestom.server.inventory.InventoryType;
import net.minestom.server.item.ItemStack;
import net.minestom.server.item.Material;
import net.swofty.commons.text.Text;
import net.swofty.type.generic.gui.inventory.ItemStacks;
import net.swofty.type.generic.gui.v2.Components;
import net.swofty.type.generic.gui.v2.DefaultState;
import net.swofty.type.generic.gui.v2.StatelessView;
import net.swofty.type.generic.gui.v2.ViewConfiguration;
import net.swofty.type.generic.gui.v2.ViewLayout;
import net.swofty.type.generic.gui.v2.context.ViewContext;
import net.swofty.type.skyblockgeneric.crimson.CrimsonIsleService;
import net.swofty.type.skyblockgeneric.crimson.DojoBelt;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointCrimsonIsle.CrimsonIsleData;
import net.swofty.type.skyblockgeneric.skill.SkillCategories;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.ArrayList;
import java.util.List;

public class GUIDojoBelts extends StatelessView {
    private static final List<DojoBelt> MILESTONES = List.of(
            DojoBelt.YELLOW, DojoBelt.GREEN, DojoBelt.BLUE, DojoBelt.BROWN, DojoBelt.BLACK);
    private static final int FIRST_BELT_SLOT = 20;

    @Override
    public ViewConfiguration<DefaultState> configuration() {
        return new ViewConfiguration<>("Belt Rewards", InventoryType.CHEST_6_ROW);
    }

    @Override
    public void layout(ViewLayout<DefaultState> layout, DefaultState state, ViewContext ctx) {
        Components.fill(layout);
        Components.backOrClose(layout, 49, ctx);
        for (int index = 0; index < MILESTONES.size(); index++) {
            DojoBelt belt = MILESTONES.get(index);
            layout.slot(FIRST_BELT_SLOT + index,
                    (_, context) -> render(CrimsonIsleService.getData((SkyBlockPlayer) context.player()), belt),
                    (_, context) -> {
                        claim((SkyBlockPlayer) context.player(), belt);
                        context.session(DefaultState.class).refresh();
                    });
        }
    }

    private static ItemStack.Builder render(CrimsonIsleData data, DojoBelt belt) {
        int total = data.getTotalDojoScore();
        boolean reached = total >= belt.getRequiredPoints();
        boolean claimed = data.getClaimedBelts().contains(belt);
        List<Text> lore = new ArrayList<>(List.of(
                Text.of("<7>Points: <6>{:,}<7>/<6>{:,}", Math.min(total, belt.getRequiredPoints()), belt.getRequiredPoints()),
                Text.empty(),
                Text.of("<7>Rewards:"),
                Text.of(belt.getColor() + "{}", belt.getDisplayName()),
                Text.of("<8>+<3>{:,} Combat XP", belt.getCombatXP()),
                Text.empty()));
        if (claimed) lore.add(Text.of("<a>Already claimed!"));
        else lore.add(Text.of(reached ? "<e>Click to claim!" : "<c>Not enough points!"));

        Material material = claimed ? Material.LIME_STAINED_GLASS_PANE
                : reached ? Material.YELLOW_STAINED_GLASS_PANE : Material.RED_STAINED_GLASS_PANE;
        return ItemStacks.item(material, Text.of(belt.getColor() + "{}", belt.getDisplayName()), lore);
    }

    private static void claim(SkyBlockPlayer player, DojoBelt belt) {
        CrimsonIsleData data = CrimsonIsleService.getData(player);
        if (data.getTotalDojoScore() < belt.getRequiredPoints() || !data.getClaimedBelts().add(belt)) return;
        CrimsonIsleService.save(player, data);
        player.addAndUpdateItem(belt.getItem());
        player.getSkills().increase(player, SkillCategories.COMBAT, (double) belt.getCombatXP());
        player.playSuccessSound();
    }
}
