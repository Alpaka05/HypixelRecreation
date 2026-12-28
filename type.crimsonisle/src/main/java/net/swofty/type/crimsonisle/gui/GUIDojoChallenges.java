package net.swofty.type.crimsonisle.gui;

import net.minestom.server.inventory.InventoryType;
import net.minestom.server.item.Material;
import net.swofty.commons.text.Text;
import net.swofty.type.crimsonisle.dojo.DojoManager;
import net.swofty.type.generic.gui.inventory.ItemStacks;
import net.swofty.type.generic.gui.v2.Components;
import net.swofty.type.generic.gui.v2.DefaultState;
import net.swofty.type.generic.gui.v2.StatelessView;
import net.swofty.type.generic.gui.v2.ViewConfiguration;
import net.swofty.type.generic.gui.v2.ViewLayout;
import net.swofty.type.generic.gui.v2.context.ViewContext;
import net.swofty.type.skyblockgeneric.crimson.CrimsonIsleService;
import net.swofty.type.skyblockgeneric.crimson.DojoBelt;
import net.swofty.type.skyblockgeneric.crimson.DojoRank;
import net.swofty.type.skyblockgeneric.crimson.DojoTest;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointCrimsonIsle.CrimsonIsleData;
import net.swofty.type.skyblockgeneric.skill.SkillCategories;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.ArrayList;
import java.util.List;

public class GUIDojoChallenges extends StatelessView {
    private static final int REQUIRED_COMBAT_LEVEL = 22;
    private static final int FIRST_TEST_SLOT = 19;
    private static final int BELT_REWARDS_SLOT = 50;

    @Override
    public ViewConfiguration<DefaultState> configuration() {
        return new ViewConfiguration<>("Challenges", InventoryType.CHEST_6_ROW);
    }

    @Override
    public void layout(ViewLayout<DefaultState> layout, DefaultState state, ViewContext ctx) {
        CrimsonIsleData data = CrimsonIsleService.getData((SkyBlockPlayer) ctx.player());
        Components.fill(layout);
        Components.close(layout, 49);

        for (DojoTest test : DojoTest.values()) {
            layout.slot(FIRST_TEST_SLOT + test.ordinal(),
                    ItemStacks.item(test.getIcon(), Text.of(test.getColor() + "Test of {}", test.getDisplayName()), lore(data, test)),
                    (_, context) -> enter((SkyBlockPlayer) context.player(), test));
        }

        int total = data.getTotalDojoScore();
        DojoBelt belt = DojoBelt.of(total);
        layout.slot(BELT_REWARDS_SLOT, ItemStacks.item(Material.GOLD_BLOCK, Text.of("<6>Belt Rewards"), List.of(
                        Text.of("<7>Total Points: <6>{:,}", total),
                        Text.of("<7>Current Belt: " + belt.getColor() + "{}", belt.getDisplayName()),
                        Text.empty(),
                        Text.of("<e>Click to view!"))),
                (_, context) -> context.player().openView(new GUIDojoBelts()));
    }

    private static List<Text> lore(CrimsonIsleData data, DojoTest test) {
        int score = data.getDojoScore(test);
        DojoRank rank = DojoRank.of(score);
        List<Text> lore = new ArrayList<>();
        test.getDescription().forEach(line -> lore.add(Text.of("<7>{}", line)));
        lore.add(Text.empty());
        if (score > 0) {
            lore.add(Text.of("<7>Your Rank: " + rank.getColor() + "{} <8>({})", rank.name(), score));
            lore.add(Text.empty());
        }
        lore.add(data.isDojoTestUnlocked(test)
                ? Text.of("<e>Click to start!")
                : Text.of("<c>Reach Rank D in the Test of {} first!", DojoTest.values()[test.ordinal() - 1].getDisplayName()));
        return lore;
    }

    private static void enter(SkyBlockPlayer player, DojoTest test) {
        if (!CrimsonIsleService.getData(player).isDojoTestUnlocked(test)) return;
        if (player.getSkills().getCurrentLevel(SkillCategories.COMBAT) < REQUIRED_COMBAT_LEVEL) {
            player.sendMessage("<c>You need Combat Level {} to take on the Dojo!", REQUIRED_COMBAT_LEVEL);
            return;
        }
        if (player.getPetData().getEnabledPet() != null) {
            taoSays(player, "No pets allowed in the dojo!");
            return;
        }
        if (!DojoManager.hasEmptyInventory(player)) {
            taoSays(player, "I only test people who use their bare skills.");
            return;
        }
        player.closeInventory();
        taoSays(player, "Ahhh, here we go! Let's get you into the Arena.");
        DojoManager.start(player, test);
    }

    private static void taoSays(SkyBlockPlayer player, String line) {
        player.sendMessage("<e>[NPC] <6>Master Tao<f>: {}", line);
    }
}
