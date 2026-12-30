package net.swofty.type.skyblockgeneric.gui.inventories.farming;

import net.minestom.server.inventory.InventoryType;
import net.minestom.server.item.ItemStack;
import net.minestom.server.item.Material;
import net.swofty.commons.StringUtility;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.generic.gui.inventory.ItemStacks;
import net.swofty.type.generic.gui.v2.Components;
import net.swofty.type.generic.gui.v2.DefaultState;
import net.swofty.type.generic.gui.v2.StatelessView;
import net.swofty.type.generic.gui.v2.ViewConfiguration;
import net.swofty.type.generic.gui.v2.ViewLayout;
import net.swofty.type.generic.gui.v2.context.ViewContext;
import net.swofty.type.skyblockgeneric.farming.FarmingCrop;
import net.swofty.type.skyblockgeneric.farming.contest.ContestBracket;
import net.swofty.type.skyblockgeneric.farming.contest.ContestBracket.Medal;
import net.swofty.type.skyblockgeneric.farming.contest.FarmingUpgrades;
import net.swofty.type.skyblockgeneric.farming.contest.FarmingUpgrades.Price;
import net.swofty.type.skyblockgeneric.farming.contest.JacobContests;
import net.swofty.type.skyblockgeneric.garden.GardenData.GardenPersonalData;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.updater.NonPlayerItemUpdater;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Predicate;

public class GUIAnita extends StatelessView {
    private static final List<Ware> WARES = List.of(
            new Ware(19, ItemType.ANITA_TALISMAN, Medal.BRONZE, 2, 32, null),
            new Ware(20, ItemType.ANITA_RING, Medal.SILVER, 2, 64, ItemType.ANITA_TALISMAN),
            new Ware(21, ItemType.ANITA_ARTIFACT, Medal.GOLD, 2, 100, ItemType.ANITA_RING),
            new Ware(23, ItemType.MECHAMIND_GARDEN_CHIP, Medal.GOLD, 1, 0, null),
            new Ware(24, ItemType.OVERDRIVE_GARDEN_CHIP, Medal.GOLD, 2, 0, null));
    private static final List<Exchange> EXCHANGES = List.of(
            new Exchange(28, Medal.SILVER, 1, Medal.BRONZE, 2),
            new Exchange(29, Medal.BRONZE, 2, Medal.SILVER, 1),
            new Exchange(30, Medal.GOLD, 1, Medal.SILVER, 4),
            new Exchange(31, Medal.SILVER, 4, Medal.GOLD, 1));

    private record Ware(int slot, ItemType item, Medal medal, int medals, int tickets, @Nullable ItemType upgradesFrom) {
    }

    private record Exchange(int slot, Medal cost, int costAmount, Medal result, int resultAmount) {
    }

    @Override
    public ViewConfiguration<DefaultState> configuration() {
        return new ViewConfiguration<>("Anita", InventoryType.CHEST_6_ROW);
    }

    @Override
    public void layout(ViewLayout<DefaultState> layout, DefaultState state, ViewContext ctx) {
        Components.fill(layout);
        Components.backOrClose(layout, 49, ctx);

        layout.slot(4, (_, c) -> brackets((SkyBlockPlayer) c.player()));
        upgrade(layout, 11, GUIAnita::extraFortune, FarmingUpgrades::buyExtraFortune);
        upgrade(layout, 13, GUIAnita::levelCap, FarmingUpgrades::buyLevelCap);
        upgrade(layout, 15, GUIAnita::personalBests, FarmingUpgrades::buyPersonalBests);
        WARES.forEach(ware -> ware(layout, ware));
        EXCHANGES.forEach(exchange -> exchange(layout, exchange));
        for (Medal medal : Medal.values()) sell(layout, 32 + medal.ordinal(), medal);
    }

    private static void upgrade(ViewLayout<DefaultState> layout, int slot, java.util.function.Function<SkyBlockPlayer, ItemStack.Builder> display,
                                Predicate<SkyBlockPlayer> buy) {
        layout.slot(slot, (_, c) -> display.apply((SkyBlockPlayer) c.player()), (_, c) -> trade(c, buy));
    }

    private static void trade(ViewContext ctx, Predicate<SkyBlockPlayer> buy) {
        SkyBlockPlayer player = (SkyBlockPlayer) ctx.player();
        if (buy.test(player)) player.playSuccessSound();
        else player.sendMessage("<c>You don't have the required items!");
        ctx.session().refresh();
    }

    private static ItemStack.Builder brackets(SkyBlockPlayer player) {
        ItemStack.Builder item = ItemStacks.item(Material.PAINTING, """
                <a>Unique Brackets Reached
                <7>Jacob's Tickets: <a>{}
                <6>Gold <7>medals: <6>{}
                <f>Silver <7>medals: <f>{}
                <c>Bronze <7>medals: <c>{}
                """, StringUtility.commaify(FarmingUpgrades.tickets(player)), FarmingUpgrades.medals(player, Medal.GOLD),
                FarmingUpgrades.medals(player, Medal.SILVER), FarmingUpgrades.medals(player, Medal.BRONZE));
        for (FarmingCrop crop : FarmingCrop.values()) {
            ContestBracket bracket = JacobContests.bestBracket(player, crop.name());
            ItemStacks.appendLore(item, "<7>" + crop.getDisplayName() + ": " + (bracket == null ? "<8>None" : bracket.getColor() + bracket.name()));
        }
        return item;
    }

    private static ItemStack.Builder extraFortune(SkyBlockPlayer player) {
        int tier = JacobContests.personal(player).getExtraFarmingFortune();
        ItemStack.Builder item = ItemStacks.item(Material.WHEAT, """
                <a>Extra Farming Fortune
                <7>Permanently gain <6>+{} <stat:farming_fortune><7>.

                <7>You have: <6>+{} <stat:farming_fortune>
                """, FarmingUpgrades.FORTUNE_PER_TIER, tier * FarmingUpgrades.FORTUNE_PER_TIER);
        return tier >= FarmingUpgrades.EXTRA_FORTUNE.size() ? ItemStacks.appendLore(item, "<a><l>MAXED")
                : price(item, FarmingUpgrades.EXTRA_FORTUNE.get(tier));
    }

    private static ItemStack.Builder levelCap(SkyBlockPlayer player) {
        int tier = JacobContests.personal(player).getFarmingLevelCap();
        int golds = FarmingUpgrades.uniqueCrops(player, ContestBracket.GOLD);
        ItemStack.Builder item = ItemStacks.item(Material.DIAMOND_HOE, """
                <a>Farming Level Cap
                <7>Raises the maximum level of your
                <7>Farming Skill by <a>1<7>.

                <7>Current cap: <a>{}
                <7>Unique <6>GOLD <7>medals: <6>{}
                """, FarmingUpgrades.farmingLevelCap(player), golds);
        if (tier >= FarmingUpgrades.LEVEL_CAP.size()) return ItemStacks.appendLore(item, "<a><l>MAXED");
        if (golds <= tier) ItemStacks.appendLore(item, "<c>Requires gold in {} different crops!\n", tier + 1);
        return price(item, FarmingUpgrades.LEVEL_CAP.get(tier));
    }

    private static ItemStack.Builder personalBests(SkyBlockPlayer player) {
        GardenPersonalData personal = JacobContests.personal(player);
        ItemStack.Builder item = ItemStacks.item(Material.PAPER, """
                <a>Personal Bests
                <7>Gain <6>crop fortune <7>that grows with your
                <7>best contest result for each crop.
                """);
        for (FarmingCrop crop : FarmingCrop.values()) {
            long best = personal.getContestPersonalBests().getOrDefault(crop.name(), 0L);
            if (best > 0) ItemStacks.appendLore(item, "<7>{}: <e>{}", crop.getDisplayName(), StringUtility.commaify(best));
        }
        ItemStacks.appendLore(item, "");
        return personal.isPersonalBestsPerk() ? ItemStacks.appendLore(item, "<a><l>UNLOCKED") : price(item, FarmingUpgrades.PERSONAL_BESTS);
    }

    private static ItemStack.Builder price(ItemStack.Builder item, Price price) {
        return cost(item, Medal.GOLD, price.goldMedals(), price.tickets(), null);
    }

    private static ItemStack.Builder cost(ItemStack.Builder item, Medal medal, int medals, int tickets, @Nullable ItemType upgradesFrom) {
        ItemStacks.appendLore(item, "<7>Cost\n" + medal.getDisplayName() + " <8>x" + medals);
        if (tickets > 0) ItemStacks.appendLore(item, "<a>Jacob's Ticket <8>x{}", tickets);
        if (upgradesFrom != null) ItemStacks.appendLore(item, "<f>{}", upgradesFrom.getDisplayName());
        return ItemStacks.appendLore(item, "\n<e>Click to trade!");
    }

    private static void ware(ViewLayout<DefaultState> layout, Ware ware) {
        layout.slot(ware.slot(), (_, _) -> cost(ItemStacks.appendLore(new NonPlayerItemUpdater(new SkyBlockItem(ware.item())).getUpdatedItem(), ""),
                ware.medal(), ware.medals(), ware.tickets(), ware.upgradesFrom()), (_, c) -> trade(c, player -> {
            if (!FarmingUpgrades.canPay(player, ware.medal(), ware.medals(), ware.tickets())) return false;
            if (ware.upgradesFrom() != null && !player.removeItemFromPlayer(ware.upgradesFrom(), 1)) return false;
            FarmingUpgrades.pay(player, ware.medal(), ware.medals(), ware.tickets());
            player.addAndUpdateItem(ware.item());
            return true;
        }));
    }

    private static void exchange(ViewLayout<DefaultState> layout, Exchange exchange) {
        Material icon = switch (exchange.result()) {
            case BRONZE -> Material.COPPER_INGOT;
            case SILVER -> Material.IRON_INGOT;
            case GOLD -> Material.GOLD_INGOT;
        };
        layout.slot(exchange.slot(), (_, _) -> cost(ItemStacks.item(icon, exchange.result().getDisplayName() + " <8>x" + exchange.resultAmount() + "\n"),
                exchange.cost(), exchange.costAmount(), 0, null), (_, c) -> trade(c, player -> {
            if (!FarmingUpgrades.pay(player, exchange.cost(), exchange.costAmount(), 0)) return false;
            FarmingUpgrades.addMedals(player, exchange.result(), exchange.resultAmount());
            return true;
        }));
    }

    private static void sell(ViewLayout<DefaultState> layout, int slot, Medal medal) {
        layout.slot(slot, (_, _) -> cost(ItemStacks.item(Material.PAPER, "<a>Jacob's Ticket <8>x" + medal.getTicketValue() + "\n"), medal, 1, 0, null),
                (_, c) -> trade(c, player -> {
                    if (!FarmingUpgrades.pay(player, medal, 1, 0)) return false;
                    player.addAndUpdateItem(ItemType.JACOBS_TICKET, medal.getTicketValue());
                    return true;
                }));
    }
}
