package net.swofty.type.skyblockgeneric.gui.inventories.essence;

import lombok.RequiredArgsConstructor;
import net.minestom.server.inventory.InventoryType;
import net.minestom.server.item.ItemStack;
import net.swofty.commons.StringUtility;
import net.swofty.commons.text.Text;
import net.swofty.type.generic.gui.inventory.ItemStacks;
import net.swofty.type.generic.gui.v2.Components;
import net.swofty.type.generic.gui.v2.DefaultState;
import net.swofty.type.generic.gui.v2.StatelessView;
import net.swofty.type.generic.gui.v2.ViewConfiguration;
import net.swofty.type.generic.gui.v2.ViewLayout;
import net.swofty.type.generic.gui.v2.context.ViewContext;
import net.swofty.type.skyblockgeneric.item.updater.PlayerItemUpdater;
import net.swofty.type.skyblockgeneric.item.upgrade.Essence;
import net.swofty.type.skyblockgeneric.item.upgrade.EssencePerk;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.ArrayList;
import java.util.List;

@RequiredArgsConstructor
public class GUIEssencePerkShop extends StatelessView {
    private final EssenceShop shop;

    @Override
    public ViewConfiguration<DefaultState> configuration() {
        return new ViewConfiguration<>(shop.getTitle(), InventoryType.CHEST_6_ROW);
    }

    @Override
    public void layout(ViewLayout<DefaultState> layout, DefaultState state, ViewContext ctx) {
        Components.fill(layout);
        Components.close(layout, 49);
        layout.slot(4, (_, context) -> header(shop, (SkyBlockPlayer) context.player()));
        shop.getPerks().forEach((slot, perk) -> layout.slot(slot,
                (_, context) -> render((SkyBlockPlayer) context.player(), perk),
                (_, context) -> {
                    unlock((SkyBlockPlayer) context.player(), perk);
                    context.session(DefaultState.class).refresh();
                }));
        shop.getOffers().forEach((slot, offer) -> layout.slot(slot,
                (_, context) -> render((SkyBlockPlayer) context.player(), offer),
                (_, context) -> {
                    buy((SkyBlockPlayer) context.player(), offer);
                    context.session(DefaultState.class).refresh();
                }));
    }

    public static ItemStack.Builder header(EssenceShop shop, SkyBlockPlayer player) {
        String essence = shop.getEssence().getDisplayName();
        List<Text> lore = new ArrayList<>();
        lore.add(Text.of("<7>Exchange <d>{} <7>for", essence));
        shop.getPurpose().forEach(line -> lore.add(Text.of(line)));
        lore.add(Text.empty());
        lore.add(Text.of("<7>Your {}: <d>{:,}", essence, shop.getEssence().get(player)));
        return ItemStacks.head(shop.getTexture(), Text.of("<a>{}", shop.getTitle()), lore);
    }

    private static ItemStack.Builder render(SkyBlockPlayer player, EssencePerk perk) {
        int level = perk.getLevel(player);
        boolean maximum = level == perk.getMaximumLevel();
        int shown = maximum ? level : level + 1;
        String value = StringUtility.decimalify(perk.getValues()[shown - 1], 1);

        List<Text> lore = new ArrayList<>();
        perk.getDescription().forEach(line -> lore.add(Text.of(line.replace("{}", value))));
        lore.add(Text.empty());
        if (maximum) {
            lore.add(Text.of("<a><l>UNLOCKED"));
        } else {
            Essence essence = perk.getEssence();
            int cost = perk.getCosts()[level];
            lore.add(Text.of("<7>Cost"));
            lore.add(Text.of("<d>{:,} {}", cost, essence.getDisplayName()));
            lore.add(Text.empty());
            if (!perk.isFinished()) lore.add(Text.of("<c><l>PERK IS NOT FINISHED!"));
            else lore.add(essence.get(player) >= cost
                    ? Text.of("<e>Click to unlock!") : Text.of("<c>Not enough {}!", essence.getDisplayName()));
        }
        return ItemStacks.item(perk.getIcon(), 1,
                Text.of("<a>{} {}", perk.getDisplayName(), StringUtility.getAsRomanNumeral(shown)), lore);
    }

    private ItemStack.Builder render(SkyBlockPlayer player, EssenceShop.Offer offer) {
        ItemStack.Builder item = PlayerItemUpdater.playerUpdate(player, offer.item().get().getItemStackBuilder().build());
        return ItemStacks.appendLore(item, List.of(Text.empty(), Text.of("<7>Cost"),
                Text.of("<d>{:,} {}", offer.cost(), shop.getEssence().getDisplayName()),
                Text.empty(), Text.of("<e>Click to trade!")));
    }

    private static void unlock(SkyBlockPlayer player, EssencePerk perk) {
        if (!perk.isFinished() || perk.getLevel(player) == perk.getMaximumLevel()) return;
        if (perk.upgrade(player)) player.playSuccessSound();
        else player.sendMessage("<c>You don't have enough {}!", perk.getEssence().getDisplayName());
    }

    private void buy(SkyBlockPlayer player, EssenceShop.Offer offer) {
        Essence essence = shop.getEssence();
        if (essence.get(player) < offer.cost()) {
            player.sendMessage("<c>You don't have enough {}!", essence.getDisplayName());
            return;
        }
        essence.add(player, -offer.cost());
        player.addAndUpdateItem(offer.item().get());
        player.playSuccessSound();
    }
}
