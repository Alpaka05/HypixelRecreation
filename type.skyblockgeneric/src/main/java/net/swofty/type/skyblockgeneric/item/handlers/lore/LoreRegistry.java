package net.swofty.type.skyblockgeneric.item.handlers.lore;

import net.swofty.commons.StringUtility;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.item.PotatoType;
import net.swofty.commons.text.Text;
import net.swofty.type.skyblockgeneric.darkauction.Greed;
import net.swofty.type.skyblockgeneric.enchantment.SkyBlockEnchantment;
import net.swofty.type.skyblockgeneric.fishing.rod.FishingRodLoreBuilder;
import net.swofty.type.skyblockgeneric.utility.groups.EnchantItemGroups;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public class LoreRegistry {
    private static final Map<String, LoreConfig> REGISTERED_HANDLERS = new HashMap<>();

    static {
        register("ENCHANTED_BOOK", new LoreConfig(
                (item, player) -> {
                    List<SkyBlockEnchantment> enchantments = item.getAttributeHandler().getEnchantments().toList();
                    ArrayList<String> lore = new ArrayList<>();

                    enchantments.forEach(enchantment -> {
                        lore.add(Text.of("<9>{} {:roman}",
                                StringUtility.toNormalCase(enchantment.type().name()),
                                enchantment.level()).serialize());
                        Text.of("<7><wrap:30>{}</wrap>",
                                        Text.parseLenient(enchantment.type().getDescription(enchantment.level(), player)))
                                .lines().forEach(line -> lore.add(line.serialize()));
                    });

                    lore.add(" ");
                    lore.add("<7>Apply Cost: <3>" + enchantments.stream()
                            .mapToInt(enchant -> enchant.type().getApplyCost(enchant.level(), player))
                            .sum() + " Exp Levels");
                    lore.add(" ");

                    Set<String> sourceTypes = enchantments.stream()
                            .flatMap(enchantment -> enchantment.type().getEnch().getGroups().stream())
                            .map(EnchantItemGroups::getDisplayName)
                            .collect(Collectors.toSet());

                    lore.add("<7>Applicable on: <9>" + String.join("<7>, <9>", sourceTypes));
                    lore.add("<7>Use this on an item in an Anvil to");
                    lore.add("<7>apply it!");

                    return lore;
                }, null));
        register("SKYBLOCK_MENU_LORE", new LoreConfig((item, player) -> Arrays.asList(
                "<7>View all of your SkyBlock progress,",
                "<7>including your Skills, Collections,",
                "<7>Recipes, and more!",
                "<e> ",
                "<e>Click to open!"
        ), (item, player) -> "<a>SkyBlock Menu <7>(Click)"));
        register("HOT_POTATO_BOOK", new LoreConfig((item, player) -> PotatoType.allLores(), null));
        register("FISHING_ROD", new LoreConfig(
            (item, player) -> {
                var lore = FishingRodLoreBuilder.build(item, player);
                return lore == null ? List.of() : lore.lore();
            },
            null
        ));
        register("MIDAS_SWORD", new LoreConfig((item, player) -> {
            List<String> lore = new ArrayList<>();
            long pricePaid = item.getAttributeHandler().getDarkAuctionPrice();
            int greedBonus = Greed.bonus(pricePaid,
                    item.getAttributeHandler().getPotentialType() == ItemType.STARRED_MIDAS_SWORD);

            lore.add(Text.of("<7>Price paid: <6>{:,} Coins", pricePaid).serialize());
            lore.add("<c>❁ Strength <7>bonus: <c>+" + greedBonus);
            lore.add("<c>❁ Damage <7>bonus: <c>+" + greedBonus);

            return lore;
        }, null, LoreConfig.LoreConfigLocation.AFTER_ABILITY));
    }

    public static void register(String id, LoreConfig handler) {
        REGISTERED_HANDLERS.put(id, handler);
    }

    public static LoreConfig getHandler(String id) {
        return REGISTERED_HANDLERS.get(id);
    }
}
