package net.swofty.type.skyblockgeneric.seasonal;

import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.item.Rarity;
import net.swofty.type.generic.gui.v2.context.ClickContext;
import net.swofty.type.generic.gui.v2.context.ViewContext;
import net.swofty.type.skyblockgeneric.gui.ShopView;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.shop.ShopPrice;
import net.swofty.type.skyblockgeneric.shop.type.CombinedShopPrice;
import net.swofty.type.skyblockgeneric.shop.type.ItemShopPrice;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

/** A shop of a seasonal event, most of which sell upgrades that keep the modifiers of the item traded in. */
public abstract class SeasonalShopView extends ShopView {
    private final Map<ShopItem, ItemType> upgradedItems = new HashMap<>();

    protected SeasonalShopView(String title) {
        super(title, DEFAULT);
    }

    protected void attach(ItemType item, ShopPrice... prices) {
        attach(new SkyBlockItem(item), prices);
    }

    protected void attach(SkyBlockItem item, ShopPrice... prices) {
        attachItem(new ShopItem(item, 1, new CombinedShopPrice(List.of(prices)), false, false));
    }

    protected void attachPet(ItemType pet, Rarity rarity, ShopPrice... prices) {
        SkyBlockItem item = new SkyBlockItem(pet);
        item.getAttributeHandler().setRarity(rarity);
        attach(item, prices);
    }

    protected void attachUpgrade(ItemType result, ItemType base, ShopPrice... prices) {
        ShopPrice price = new CombinedShopPrice(
                Stream.concat(Stream.of(new ItemShopPrice(base, 1)), Stream.of(prices)).toList());
        ShopItem item = new ShopItem(new SkyBlockItem(result), 1, price, false, false);
        upgradedItems.put(item, base);
        attachItem(item);
    }

    @Override
    protected void onItemClick(ClickContext<State> click, ViewContext ctx, ShopItem item, int index) {
        ItemType base = upgradedItems.get(item);
        SkyBlockPlayer player = (SkyBlockPlayer) ctx.player();
        ShopPrice price = priceFor(item, player);
        if (base == null || !price.canAfford(player)) {
            super.onItemClick(click, ctx, item, index);
            return;
        }

        SkyBlockItem traded = player.getAllOfTypeInInventory(base).keySet().stream().findFirst()
                .map(slot -> new SkyBlockItem(player.getInventory().getItemStack(slot))).orElseThrow();
        price.processPurchase(player);
        SkyBlockItem upgraded = new SkyBlockItem(item.getItem().getItemStack());
        upgraded.copyModifiersFrom(traded);
        player.addAndUpdateItem(upgraded);
        player.playSound(Sound.sound(Key.key("block.note_block.pling"), Sound.Source.PLAYER, 1.0f, 2.0f));
        ctx.session(Object.class).refresh();
    }
}
