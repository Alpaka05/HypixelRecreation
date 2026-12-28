package net.swofty.type.backwaterbayou.gui;

import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.item.Rarity;
import net.swofty.type.generic.gui.v2.context.ClickContext;
import net.swofty.type.generic.gui.v2.context.ViewContext;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentType;
import net.swofty.type.skyblockgeneric.enchantment.SkyBlockEnchantment;
import net.swofty.type.skyblockgeneric.fishing.bayou.BayouChapterService;
import net.swofty.type.skyblockgeneric.gui.ShopView;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.shop.ShopPrice;
import net.swofty.type.skyblockgeneric.shop.type.CoinShopPrice;
import net.swofty.type.skyblockgeneric.shop.type.CombinedShopPrice;
import net.swofty.type.skyblockgeneric.shop.type.ItemShopPrice;
import net.swofty.type.skyblockgeneric.skill.SkillCategories;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GUIJunkerJoel extends ShopView {
    private static final int TREASURE_HOOK_FISHING_LEVEL = 25;

    /** Trades that upgrade an item: its reforge, enchantments and other modifiers carry over. */
    private final Map<ShopItem, Upgrade> upgrades = new HashMap<>();

    private record Upgrade(ItemType base, ShopPrice remainingPrice) {
    }

    public GUIJunkerJoel() {
        super("Junker Joel", DEFAULT);
    }

    @Override
    public void initializeShopItems() {
        attach(new SkyBlockItem(ItemType.JUNK_SINKER), 1, new CoinShopPrice(10_000));
        attach(new SkyBlockItem(ItemType.TREASURE_BAIT), 16, coins(1));
        attach(new SkyBlockItem(ItemType.CHALLENGE_ROD), 1,
            new CombinedShopPrice(List.of(new ItemShopPrice(ItemType.FISHING_ROD, 1), coins(8))));
        attachUpgrade(ItemType.BACKWATER_HELMET, ItemType.ANGLER_HELMET, coins(4));
        attachUpgrade(ItemType.BACKWATER_CHESTPLATE, ItemType.ANGLER_CHESTPLATE, coins(4));
        attachUpgrade(ItemType.BACKWATER_LEGGINGS, ItemType.ANGLER_LEGGINGS, coins(4));
        attachUpgrade(ItemType.BACKWATER_BOOTS, ItemType.ANGLER_BOOTS, coins(4));

        attach(new SkyBlockItem(ItemType.JUNK_TALISMAN), 1, coins(32));
        attachUpgrade(ItemType.JUNK_RING, ItemType.JUNK_TALISMAN, buckles(4));
        attachUpgrade(ItemType.JUNK_ARTIFACT, ItemType.JUNK_RING, boots(1));
        attachUpgrade(ItemType.BACKWATER_NECKLACE, ItemType.ANGLER_NECKLACE, coins(4));
        attachUpgrade(ItemType.BACKWATER_CLOAK, ItemType.ANGLER_CLOAK, coins(4));
        attachUpgrade(ItemType.BACKWATER_BELT, ItemType.ANGLER_BELT, coins(4));
        attachUpgrade(ItemType.BACKWATER_GLOVES, ItemType.ANGLER_BRACELET, coins(4));

        SkyBlockItem luckOfTheSea = new SkyBlockItem(ItemType.ENCHANTED_BOOK);
        luckOfTheSea.getAttributeHandler().addEnchantment(new SkyBlockEnchantment(EnchantmentType.LUCK_OF_THE_SEA, 6));
        attach(luckOfTheSea, 1, coins(16));
        SkyBlockItem hermitCrab = new SkyBlockItem(ItemType.HERMIT_CRAB_PET);
        hermitCrab.getAttributeHandler().setRarity(Rarity.COMMON);
        attach(hermitCrab, 1, coins(32));
        attach(new SkyBlockItem(ItemType.STINGY_SINKER), 1, coins(64));
        attach(new SkyBlockItem(ItemType.SPEEDY_LINE), 1, buckles(8));
        attach(new SkyBlockItem(ItemType.BRONZE_SHIP_ENGINE), 1, new CombinedShopPrice(List.of(coins(64), buckles(8))));
        attach(new SkyBlockItem(ItemType.GOLD_BOTTLE_CAP), 1,
            new CombinedShopPrice(List.of(coins(512), buckles(64), boots(8))));
        attach(new SkyBlockItem(ItemType.TREASURE_HOOK), 1, new CombinedShopPrice(List.of(
            new ItemShopPrice(ItemType.BAYOU_WATER_ORB, 1), boots(4), buckles(32), coins(256))));
    }

    @Override
    protected void onItemClick(ClickContext<State> click, ViewContext ctx, ShopItem item, int index) {
        SkyBlockPlayer player = (SkyBlockPlayer) ctx.player();
        ItemType type = item.getItem().getAttributeHandler().getPotentialType();

        if (type == ItemType.TREASURE_HOOK
            && player.getSkills().getCurrentLevel(SkillCategories.FISHING) < TREASURE_HOOK_FISHING_LEVEL) {
            player.sendMessage("<c>You need Fishing Skill {} to buy this!", TREASURE_HOOK_FISHING_LEVEL);
            return;
        }
        if (!item.getPrice().canAfford(player)) {
            player.sendMessage(type == ItemType.JUNK_SINKER
                ? "<c>You don't have enough coins!" : "<c>You don't have the required items!");
            return;
        }

        SkyBlockItem bought = new SkyBlockItem(item.getItem().getItemStack());
        bought.setAmount(item.getAmount());
        Upgrade upgrade = upgrades.get(item);
        if (upgrade == null) {
            item.getPrice().processPurchase(player);
        } else {
            List<SkyBlockItem> taken = player.takeItem(upgrade.base(), 1);
            if (taken == null || taken.isEmpty()) {
                return;
            }
            upgrade.remainingPrice().processPurchase(player);
            bought.copyModifiersFrom(taken.getFirst());
        }

        player.addAndUpdateItem(bought);
        player.playSound(Sound.sound(Key.key("block.note_block.pling"), Sound.Source.PLAYER, 1.0f, 2.0f));
        BayouChapterService.onPurchase(player, type);
        ctx.session(Object.class).refresh();
    }

    private void attach(SkyBlockItem item, int amount, ShopPrice price) {
        attachItem(new ShopItem(item, amount, price, false, false));
    }

    private void attachUpgrade(ItemType result, ItemType base, ShopPrice remainingPrice) {
        ShopItem item = new ShopItem(new SkyBlockItem(result), 1,
            new CombinedShopPrice(List.of(new ItemShopPrice(base, 1), remainingPrice)), false, false);
        upgrades.put(item, new Upgrade(base, remainingPrice));
        attachItem(item);
    }

    private static ShopPrice coins(int amount) {
        return new ItemShopPrice(ItemType.RUSTY_COIN, amount);
    }

    private static ShopPrice buckles(int amount) {
        return new ItemShopPrice(ItemType.BUSTED_BELT_BUCKLE, amount);
    }

    private static ShopPrice boots(int amount) {
        return new ItemShopPrice(ItemType.OLD_LEATHER_BOOT, amount);
    }
}
