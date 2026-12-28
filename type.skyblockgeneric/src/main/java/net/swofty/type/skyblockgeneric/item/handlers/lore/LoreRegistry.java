package net.swofty.type.skyblockgeneric.item.handlers.lore;

import net.swofty.commons.StringUtility;
import net.swofty.commons.skyblock.item.PotatoType;
import net.swofty.commons.text.Text;
import net.swofty.type.skyblockgeneric.item.handlers.accessory.AccessoryToggle;
import net.swofty.type.skyblockgeneric.enchantment.SkyBlockEnchantment;
import net.swofty.type.skyblockgeneric.enchantment.abstr.ConflictingEnch;
import net.swofty.type.skyblockgeneric.enchantment.abstr.Ench;
import net.swofty.type.skyblockgeneric.enchantment.abstr.StackingEnchant;
import net.swofty.type.skyblockgeneric.fishing.rod.FishingRodLoreBuilder;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class LoreRegistry {
    private static final Map<String, LoreConfig> REGISTERED_HANDLERS = new HashMap<>();

    static {
        register("ENCHANTED_BOOK", new LoreConfig(LoreRegistry::enchantedBookLore, null));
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
            int greedBonus = calculateGreedBonus(pricePaid);

            lore.add(Text.of("<7>Price paid: <6>{:,} Coins", pricePaid).serialize());
            lore.add("<c>❁ Strength <7>bonus: <c>+" + greedBonus);
            lore.add("<c>❁ Damage <7>bonus: <c>+" + greedBonus);

            return lore;
        }, null, LoreConfig.LoreConfigLocation.AFTER_ABILITY));
        register("ACCESSORY_TOGGLE", new LoreConfig(AccessoryToggle::lore, null,
                LoreConfig.LoreConfigLocation.AFTER_ABILITY));
    }

    private static int calculateGreedBonus(long price) {
        if (price >= 50_000_000L) return 120;
        if (price >= 25_000_000L) {
            int bonus = 95 + (int)((price - 25_000_000L) / 1_000_000L);
            return Math.min(120, bonus);
        }
        if (price >= 7_500_000L) {
            int bonus = 60 + (int)((price - 7_500_000L) / 500_000L);
            return Math.min(95, bonus);
        }
        if (price >= 2_500_000L) {
            int bonus = 35 + (int)((price - 2_500_000L) / 200_000L);
            return Math.min(60, bonus);
        }
        if (price >= 1_000_000L) {
            int bonus = 20 + (int)((price - 1_000_000L) / 100_000L);
            return Math.min(35, bonus);
        }
        return (int) Math.min(20, price / 50_000L);
    }

    private static List<String> enchantedBookLore(SkyBlockItem item, @Nullable SkyBlockPlayer player) {
        List<SkyBlockEnchantment> enchantments = item.getAttributeHandler().getEnchantments()
                .sorted(Comparator.comparing(enchantment -> enchantment.type().getName())).toList();
        List<String> lore = new ArrayList<>();
        for (SkyBlockEnchantment enchantment : enchantments) {
            lore.add(Text.of(enchantment.type().isUltimate() ? "<d><l>{} {:roman}" : "<9>{} {:roman}",
                    enchantment.type().getName(), enchantment.level()).serialize());
            if (player != null) {
                Text.of("<7><wrap:36>{}</wrap>",
                                Text.parseLenient(enchantment.type().getDescription(enchantment.level(), player)))
                        .lines().forEach(line -> lore.add(line.serialize()));
            }
            if (enchantment.type().getEnch() instanceof StackingEnchant stacking) {
                lore.add(" ");
                long[] requirements = stacking.getLevelRequirements();
                for (int level = 2; level <= requirements.length; level++) {
                    lore.add("<8>" + stacking.getProgressDescription(abbreviate(requirements[level - 1]))
                            + " for Tier " + StringUtility.getAsRomanNumeral(level));
                }
                lore.add(" ");
                lore.add("<e>▲ <7>" + enchantment.type().getName() + " cannot be combined!");
            }
        }
        if (enchantments.size() != 1) return lore;
        if (enchantments.getFirst().type().isUltimate()) {
            lore.addAll(List.of(" ", "<c>You can only have 1 Ultimate", "<c>Enchantment on an item!"));
        }

        SkyBlockEnchantment enchantment = enchantments.getFirst();
        Ench ench = enchantment.type().getEnch();
        if (player != null) {
            addBookSection(lore, "Sources", ench.getSources(player).stream()
                    .map(source -> source.toString().strip()).toList());
        }
        addBookSection(lore, "Applied To", ench.getGroups().stream()
                .map(group -> "<7>- <f>" + group.getDisplayName()).distinct().toList());
        if (ench.getRequiredEnchantingLevel() > 0) {
            addBookSection(lore, "Requirements", List.of("<7>- <b>Enchanting Level " + ench.getRequiredEnchantingLevel()));
        }
        if (ench instanceof ConflictingEnch conflicting) {
            addBookSection(lore, "Conflicts", conflicting.getConflictingEnchantments().stream()
                    .map(type -> "<7>- <c>" + type.getName()).toList());
        }
        if (player != null) {
            int cost = enchantment.type().getApplyCost(enchantment.level(), player);
            if (cost > 0) addBookSection(lore, "Apply Cost", List.of("<7>- <3>" + cost + " Exp Levels"));
        }
        return lore;
    }

    private static void addBookSection(List<String> lore, String title, List<String> entries) {
        if (entries.isEmpty()) return;
        lore.add(" ");
        lore.add("<6>" + title + ":");
        entries.forEach(entry -> lore.add(" " + entry));
    }

    /** {@code 50000} becomes {@code 50k} and {@code 1500000} becomes {@code 1.5m}. */
    private static String abbreviate(long amount) {
        if (amount >= 1_000_000) return Ench.format(amount / 1_000_000D) + "m";
        return amount >= 1_000 ? Ench.format(amount / 1_000D) + "k" : String.valueOf(amount);
    }

    public static void register(String id, LoreConfig handler) {
        REGISTERED_HANDLERS.put(id, handler);
    }

    public static LoreConfig getHandler(String id) {
        return REGISTERED_HANDLERS.get(id);
    }
}
