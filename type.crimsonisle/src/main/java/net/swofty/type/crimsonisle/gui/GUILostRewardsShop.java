package net.swofty.type.crimsonisle.gui;

import net.minestom.server.item.ItemStack;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.text.Text;
import net.swofty.type.generic.gui.inventory.ItemStacks;
import net.swofty.type.generic.gui.v2.Components;
import net.swofty.type.generic.gui.v2.ViewLayout;
import net.swofty.type.generic.gui.v2.context.ClickContext;
import net.swofty.type.generic.gui.v2.context.ViewContext;
import net.swofty.type.generic.user.HypixelPlayer;
import net.swofty.type.skyblockgeneric.fishing.trophy.TrophyFisherRank;
import net.swofty.type.skyblockgeneric.gui.ShopView;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.shop.type.CoinShopPrice;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.Arrays;
import java.util.List;

public class GUILostRewardsShop extends ShopView {
    private static final int[] SLOTS = {
            10, 12, 13, 14, 15, 16,
            19, 21, 22, 23, 24, 25,
            28, 30, 31, 32, 33, 34,
            37, 39, 40, 41, 42, 43
    };

    public GUILostRewardsShop() {
        super("Lost Rewards Shop", SLOTS);
    }

    @Override
    public void initializeShopItems() {
        sell(ItemType.STARTER_LAVA_ROD, 10_000);
        sell(100_000, ItemType.ODGERS_BRONZE_TOOTH, ItemType.BRONZE_HUNTER_HELMET, ItemType.BRONZE_HUNTER_CHESTPLATE,
                ItemType.BRONZE_HUNTER_LEGGINGS, ItemType.BRONZE_HUNTER_BOOTS);
        sell(ItemType.BRONZE_TROPHY_FISHING_SACK, 1_000_000);
        sell(500_000, ItemType.ODGERS_SILVER_TOOTH, ItemType.SILVER_HUNTER_HELMET, ItemType.SILVER_HUNTER_CHESTPLATE,
                ItemType.SILVER_HUNTER_LEGGINGS, ItemType.SILVER_HUNTER_BOOTS);
        sell(ItemType.SILVER_TROPHY_FISHING_SACK, 5_000_000);
        sell(1_000_000, ItemType.ODGERS_GOLD_TOOTH, ItemType.GOLD_HUNTER_HELMET, ItemType.GOLD_HUNTER_CHESTPLATE,
                ItemType.GOLD_HUNTER_LEGGINGS, ItemType.GOLD_HUNTER_BOOTS);
        sell(ItemType.DIAMOND_THE_FISH, 10_000_000);
        sell(2_500_000, ItemType.ODGERS_DIAMOND_TOOTH, ItemType.DIAMOND_HUNTER_HELMET, ItemType.DIAMOND_HUNTER_CHESTPLATE,
                ItemType.DIAMOND_HUNTER_LEGGINGS, ItemType.DIAMOND_HUNTER_BOOTS);
    }

    @Override
    protected void layoutCustom(ViewLayout<State> layout, State state, ViewContext ctx) {
        super.layoutCustom(layout, state, ctx);
        Components.back(layout, 48, ctx);
    }

    @Override
    protected ItemStack.Builder renderItem(ShopItem item, int index, HypixelPlayer player) {
        ItemStack.Builder builder = super.renderItem(item, index, player);
        if (isUnlocked((SkyBlockPlayer) player, item)) return builder;
        List<Text> lore = ItemStacks.loreText(builder);
        lore.set(lore.size() - 1, Text.of("<c>Not unlocked!"));
        return ItemStacks.lore(builder, lore);
    }

    @Override
    protected void onItemClick(ClickContext<State> click, ViewContext ctx, ShopItem item, int index) {
        if (isUnlocked((SkyBlockPlayer) ctx.player(), item)) super.onItemClick(click, ctx, item, index);
    }

    private void sell(double price, ItemType... items) {
        for (ItemType item : items) sell(item, price);
    }

    private void sell(ItemType item, double price) {
        attachItem(new ShopItem(new SkyBlockItem(item), 1, new CoinShopPrice(price), false, false));
    }

    private static boolean isUnlocked(SkyBlockPlayer player, ShopItem item) {
        ItemType type = item.getItem().getAttributeHandler().getPotentialType();
        return Arrays.stream(TrophyFisherRank.values())
                .filter(rank -> rank.getItems().contains(type))
                .allMatch(player.getTrophyFishData()::hasClaimed);
    }
}
