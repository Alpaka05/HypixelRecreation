package net.swofty.type.skyblockgeneric.gui.inventories.farming;

import net.minestom.server.inventory.InventoryType;
import net.minestom.server.item.ItemStack;
import net.minestom.server.item.Material;
import net.swofty.commons.StringUtility;
import net.swofty.type.generic.gui.inventory.ItemStacks;
import net.swofty.type.generic.gui.v2.Components;
import net.swofty.type.generic.gui.v2.DefaultState;
import net.swofty.type.generic.gui.v2.StatelessView;
import net.swofty.type.generic.gui.v2.ViewConfiguration;
import net.swofty.type.generic.gui.v2.ViewLayout;
import net.swofty.type.generic.gui.v2.context.ViewContext;
import net.swofty.type.skyblockgeneric.farming.FarmingCrop;
import net.swofty.type.skyblockgeneric.farming.contest.ContestBracket;
import net.swofty.type.skyblockgeneric.farming.contest.JacobContests;
import net.swofty.type.skyblockgeneric.garden.GardenData.ContestParticipation;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.List;
import java.util.Map;

public class GUIJacobContests extends StatelessView {
    @Override
    public ViewConfiguration<DefaultState> configuration() {
        return new ViewConfiguration<>("Jacob's Farming Contests", InventoryType.CHEST_4_ROW);
    }

    @Override
    public void layout(ViewLayout<DefaultState> layout, DefaultState state, ViewContext ctx) {
        Components.fill(layout);
        Components.backOrClose(layout, 31, ctx);
        JacobContests.settle((SkyBlockPlayer) ctx.player());

        layout.slot(11, ItemStacks.item(Material.OAK_SIGN, """
                <a>What is this?
                <8>Instructions

                <7>Every 3 SkyBlock days, Jacob holds a
                <7>contest for 3 <e>farming <7>collections.

                <7>The contests last 1 SkyBlock day.
                <8>(20 minutes).

                <b>Co-ops do NOT pool their collection!

                <7>Requirement: <a>Farming X
                <7>Requirement: <a>Talk to Jacob
                <7>Reward floor: <e>100 crops"""));
        layout.slot(13, upcoming());
        layout.slot(15, (_, c) -> rewards((SkyBlockPlayer) c.player()), (_, c) -> {
            if (JacobContests.claim((SkyBlockPlayer) c.player())) c.session().refresh();
        });
    }

    private static ItemStack.Builder upcoming() {
        ItemStack.Builder item = ItemStacks.item(Material.CLOCK, "<6>Upcoming Contests\n<8>Schedule\n");
        List<JacobContests.Contest> contests = JacobContests.upcoming();
        if (contests.isEmpty()) return ItemStacks.appendLore(item, "<c>Contest service unavailable");
        for (JacobContests.Contest contest : contests) {
            ItemStacks.appendLore(item, "<e>{}{}", JacobContests.date(contest.number()), contest.isRunning() ? " ACTIVE NOW!" : "");
            for (FarmingCrop crop : contest.crops()) ItemStacks.appendLore(item, "<e>○ <7>{}", crop.getDisplayName());
            ItemStacks.appendLore(item, "");
        }
        return item;
    }

    private static ItemStack.Builder rewards(SkyBlockPlayer player) {
        List<Map.Entry<Long, ContestParticipation>> contests = JacobContests.claimable(player);
        if (contests.isEmpty()) {
            return ItemStacks.item(Material.WHEAT, """
                    <b>Claim your rewards!
                    <7>Participate in a contest to earn
                    <7>rewards here.""");
        }
        ItemStack.Builder item = ItemStacks.item(Material.WHEAT, "<b>Claim your rewards!");
        for (Map.Entry<Long, ContestParticipation> entry : contests.subList(Math.max(0, contests.size() - 5), contests.size())) {
            ContestParticipation contest = entry.getValue();
            FarmingCrop crop = FarmingCrop.byId(contest.getCrop());
            ContestBracket bracket = ContestBracket.byId(contest.getBracket());
            ItemStacks.appendLore(item, "<e>{} Contest <8>{}", crop.getDisplayName(), JacobContests.date(entry.getKey()));
            ItemStacks.appendLore(item, "<7>Collected <e>{} <7>crops.", StringUtility.commaify(contest.getCollected().get(crop.name())));
            ItemStacks.appendLore(item, "<7>Position: <b>#{} <8>/ {}", StringUtility.commaify(contest.getPosition()),
                    StringUtility.commaify(contest.getParticipants()));
            if (bracket != null) ItemStacks.appendLore(item, "<7>You placed in the " + bracket.getColor() + bracket.name() + "</l> <7>bracket!");
            ItemStacks.appendLore(item, "");
        }
        return ItemStacks.appendLore(item, "<e>Click to claim!");
    }
}
