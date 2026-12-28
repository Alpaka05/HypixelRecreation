package net.swofty.type.hub.gui;

import java.util.List;
import java.util.Map;
import net.minestom.server.item.ItemStack;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.text.Text;
import net.swofty.type.generic.data.datapoints.DatapointInteger;
import net.swofty.type.generic.gui.inventory.ItemStacks;
import net.swofty.type.generic.gui.v2.context.ClickContext;
import net.swofty.type.generic.gui.v2.context.ViewContext;
import net.swofty.type.generic.user.HypixelPlayer;
import net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler;
import net.swofty.type.skyblockgeneric.gui.ShopView;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.shop.ShopPrice;
import net.swofty.type.skyblockgeneric.shop.type.CoinShopPrice;
import net.swofty.type.skyblockgeneric.shop.type.CombinedShopPrice;
import net.swofty.type.skyblockgeneric.shop.type.ItemShopPrice;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

public class GUIShopLucius extends ShopView {
    private static final Map<ItemType, Integer> REQUIRED_PURCHASES = Map.of(
            ItemType.SHADY_RING, 1, ItemType.CROOKED_ARTIFACT, 3, ItemType.SEAL_OF_THE_FAMILY, 7);

    public GUIShopLucius() {
        super("Lucius", new int[]{11, 13, 15});
    }

    public static int purchases(SkyBlockPlayer player) {
        return player.getSkyblockDataHandler()
                .get(SkyBlockDataHandler.Data.DARK_AUCTION_PURCHASES, DatapointInteger.class).getValue();
    }

    @Override
    public void initializeShopItems() {
        sell(ItemType.SHADY_RING, new CoinShopPrice(500_000));
        sell(ItemType.CROOKED_ARTIFACT, new CombinedShopPrice(List.of(
                new CoinShopPrice(2_000_000), new ItemShopPrice(ItemType.SHADY_RING, 1))));
        sell(ItemType.SEAL_OF_THE_FAMILY, new CombinedShopPrice(List.of(
                new CoinShopPrice(10_000_000), new ItemShopPrice(ItemType.CROOKED_ARTIFACT, 1))));
    }

    @Override
    protected ShopPrice priceFor(ShopItem item, SkyBlockPlayer player) {
        return item.getPrice();
    }

    @Override
    protected ItemStack.Builder renderItem(ShopItem item, int index, HypixelPlayer player) {
        ItemStack.Builder builder = super.renderItem(item, index, player);
        if (isUnlocked((SkyBlockPlayer) player, item)) return builder;
        List<Text> lore = ItemStacks.loreText(builder);
        lore.set(lore.size() - 1, Text.of("<c>Purchase {} items from the Dark Auction!", required(item)));
        return ItemStacks.lore(builder, lore);
    }

    @Override
    protected void onItemClick(ClickContext<State> click, ViewContext ctx, ShopItem item, int index) {
        if (isUnlocked((SkyBlockPlayer) ctx.player(), item)) super.onItemClick(click, ctx, item, index);
    }

    private void sell(ItemType item, ShopPrice price) {
        attachItem(new ShopItem(new SkyBlockItem(item), 1, price, false, false));
    }

    private static boolean isUnlocked(SkyBlockPlayer player, ShopItem item) {
        return purchases(player) >= required(item);
    }

    private static int required(ShopItem item) {
        return REQUIRED_PURCHASES.get(item.getItem().getAttributeHandler().getPotentialType());
    }
}
