package net.swofty.type.crimsonisle.kuudra;

import lombok.RequiredArgsConstructor;
import net.minestom.server.inventory.InventoryType;
import net.minestom.server.item.ItemStack;
import net.minestom.server.item.Material;
import net.swofty.commons.StringUtility;
import net.swofty.commons.text.Text;
import net.swofty.type.crimsonisle.kuudra.KuudraPerk.Route;
import net.swofty.type.generic.gui.inventory.ItemStacks;
import net.swofty.type.generic.gui.v2.Components;
import net.swofty.type.generic.gui.v2.DefaultState;
import net.swofty.type.generic.gui.v2.StatelessView;
import net.swofty.type.generic.gui.v2.ViewConfiguration;
import net.swofty.type.generic.gui.v2.ViewLayout;
import net.swofty.type.generic.gui.v2.context.ViewContext;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** The Perk Menu: the choice of a route, and the page of one route. */
@RequiredArgsConstructor
public class GUIKuudraPerks extends StatelessView {
    private static final int LORE_WIDTH = 32;

    private final KuudraRun run;
    private final KuudraMember member;
    private final @Nullable Route page;

    @Override
    public ViewConfiguration<DefaultState> configuration() {
        return new ViewConfiguration<>("Perk Menu", InventoryType.CHEST_6_ROW);
    }

    @Override
    public void layout(ViewLayout<DefaultState> layout, DefaultState state, ViewContext ctx) {
        Components.fill(layout);
        if (page == null) layoutRoutes(layout);
        else layoutPerks(layout);
        for (KuudraItem item : KuudraItem.values()) {
            int slot = page == null ? item.getMenuSlot() : item.getRoute() == null || item.getRoute() == page ? item.getRouteSlot() : -1;
            if (slot < 0) continue;
            layout.slot(slot, (_, _) -> itemIcon(item), (_, c) -> {
                run.buyItem(member, item);
                c.session(DefaultState.class).refresh();
            });
        }
        layout.slot(4, (_, _) -> ItemStacks.item(Material.PURPLE_DYE, "<5>{} Tokens", StringUtility.commaify(member.getTokens())));
    }

    private void layoutRoutes(ViewLayout<DefaultState> layout) {
        Components.close(layout, 49);
        for (Route route : Route.values()) {
            layout.slot(route.getSlot(), (_, _) -> routeIcon(route), (_, c) -> c.push(new GUIKuudraPerks(run, member, route)));
        }
    }

    private void layoutPerks(ViewLayout<DefaultState> layout) {
        layout.slot(49, ItemStacks.item(Material.ARROW, "<a>Go Back\n<7>To Perk Menu"),
                (_, c) -> c.replace(new GUIKuudraPerks(run, member, null)));
        layout.slot(10, (_, _) -> selectIcon(), (_, c) -> {
            run.chooseRoute(member, page);
            c.session(DefaultState.class).refresh();
        });
        for (KuudraPerk perk : KuudraPerk.values()) {
            if (perk.getRoute() != page) continue;
            layout.slot(perk.getSlot(), (_, _) -> perkIcon(perk), (_, c) -> {
                run.buyPerk(member, perk);
                c.session(DefaultState.class).refresh();
            });
        }
    }

    private ItemStack.Builder routeIcon(Route route) {
        List<Text> lore = new ArrayList<>();
        lore.add(Text.of("<7>Select a route to master during"));
        lore.add(Text.of("<7>your battle against Kuudra!"));
        lore.add(Text.literal(" "));
        lore.add(Text.of(route.getColor() + "<l>{}", route.getDisplayName()));
        wrap(lore, route.getDescription());
        lore.add(Text.literal(" "));
        lore.add(Text.of("<a>Available Perks:"));
        Arrays.stream(KuudraPerk.values()).filter(perk -> perk.getRoute() == route).forEach(perk ->
                lore.add(Text.of("<8>• <b>{} <8>(I-{})", perk.getDisplayName(), StringUtility.getAsRomanNumeral(perk.maxLevel()))));
        Arrays.stream(KuudraItem.values()).filter(item -> item.getRoute() == route).forEach(item ->
                lore.add(Text.of("<8>• <b>{} <8>(Consumable)", item.getDisplayName())));
        lore.add(Text.literal(" "));
        lore.add(member.getRoute() == route ? Text.of("<a>Selected!") : Text.of("<7>Cost to unlock: <5>{} Tokens", Route.COST));
        lore.add(Text.literal(" "));
        lore.add(Text.of(member.getRoute() == route ? "<e>Click to view!" : "<b>Click to preview!"));
        return ItemStacks.item(route.getIcon(), Text.of("<a>{} Route", route.getDisplayName()), lore);
    }

    private ItemStack.Builder selectIcon() {
        if (member.getRoute() == page) return ItemStacks.item(Material.LIME_DYE, "<a>Route Selected");
        if (member.getRoute() != null) return ItemStacks.item(Material.GRAY_DYE, "<c>You already selected another route!");
        return ItemStacks.item(Material.LIME_DYE, """
                <a>Select {} Route
                <7>Cost to unlock: <5>{} Tokens

                <8><i>You cannot change routes
                <8><i>after you have selected one!

                <e>Click to select!""", page.getDisplayName(), Route.COST);
    }

    private ItemStack.Builder perkIcon(KuudraPerk perk) {
        int level = member.perkLevel(perk);
        boolean maxed = level == perk.maxLevel();
        List<Text> lore = new ArrayList<>();
        wrap(lore, perk.getDescription());
        lore.add(Text.literal(" "));
        lore.add(Text.of("<7>Current Tier: <e>" + perk.getEffect(), StringUtility.decimalify(perk.value(level), 1)));
        if (!maxed) lore.add(Text.of("<7>Next Tier: <e>" + perk.getEffect(), StringUtility.decimalify(perk.value(level + 1), 1)));
        lore.add(Text.literal(" "));
        if (!maxed) {
            lore.add(Text.of("<7>Cost: <5>{} Tokens", perk.cost(level)));
            lore.add(Text.literal(" "));
        }
        lore.add(Text.of(maxed ? "<a>MAXED OUT!" : member.getRoute() == page ? "<e>Click to purchase!" : "<b>Preview Mode"));
        return ItemStacks.item(perk.getIcon(), Text.of("<a>{} {}", perk.getDisplayName(),
                StringUtility.getAsRomanNumeral(maxed ? level : level + 1)), lore);
    }

    private ItemStack.Builder itemIcon(KuudraItem item) {
        List<Text> lore = new ArrayList<>();
        wrap(lore, item.getDescription());
        lore.add(Text.literal(" "));
        if (item == KuudraItem.AUTO_REVIVE) lore.add(Text.of("<7>Owned Auto Revives: <a>{}", member.getAutoRevives()));
        lore.add(item == KuudraItem.REMOTE_PERK_SHOP
                ? Text.of("<7>Cost: <6>{} Coins", StringUtility.commaify(KuudraItem.REMOTE_SHOP_COINS))
                : Text.of("<7>Cost: <5>{} Tokens", item.cost(member.getRoute())));
        if (item == KuudraItem.HUMAN_CANNONBALL) lore.add(Text.of("<8><i>Half price for Specialist route players!"));
        lore.add(Text.literal(" "));
        lore.add(Text.of(item.getRoute() == null || item.getRoute() == member.getRoute() ? "<e>Click to purchase!" : "<b>Preview Mode"));
        return ItemStacks.item(item.getIcon(), Text.of("<a>{}", item.getDisplayName()), lore);
    }

    private static void wrap(List<Text> lore, String text) {
        StringUtility.splitByWordAndLength(text, LORE_WIDTH).forEach(line -> lore.add(Text.of("<7>" + line)));
    }
}
