package net.swofty.type.skyblockgeneric.gui.inventories.centauri;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.minestom.server.item.Material;
import net.swofty.commons.StringUtility;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.item.Rarity;
import net.swofty.commons.text.Text;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentType;
import net.swofty.type.skyblockgeneric.enchantment.SkyBlockEnchantment;
import net.swofty.type.skyblockgeneric.enchantment.abstr.Ench;
import net.swofty.type.skyblockgeneric.fishing.catches.TrophyTier;
import net.swofty.type.skyblockgeneric.item.ConfigurableSkyBlockItem;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.accessory.AccessoryPower;
import net.swofty.type.skyblockgeneric.accessory.AccessoryRegistry;
import net.swofty.type.skyblockgeneric.item.components.CustomDisplayNameComponent;
import net.swofty.type.skyblockgeneric.item.components.GemstoneImplComponent;
import net.swofty.type.skyblockgeneric.item.components.NotFinishedYetComponent;
import net.swofty.type.skyblockgeneric.item.components.StandardItemComponent;
import net.swofty.type.skyblockgeneric.item.components.UpgradesComponent;
import net.swofty.type.skyblockgeneric.item.set.ArmorSetRegistry;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/** Every item that can be claimed, classified once and kept in category order. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class CentauriItemCatalog {
    private static final List<String> ACCESSORY_TIERS = List.of("TALISMAN", "RING", "ARTIFACT", "RELIC");
    private static final List<String> SIZES = List.of("SMALL", "MEDIUM", "LARGE", "GREATER", "JUMBO", "XLARGE", "XXLARGE");
    private static final List<String> TROPHY_TIERS = Arrays.stream(TrophyTier.values()).map(Enum::name).toList();
    private static final List<String> VARIANTS = List.of("ENCHANTED", "STARRED");
    private static final List<String> PIECES = Arrays.stream(StandardItemComponent.StandardItemType.values())
            .filter(type -> type.isArmor() || type.isEquipment()).map(Enum::name).toList();

    private static List<CentauriItem> items;

    /**
     * @param player only used to read the enchantment levels, which are the same for everybody
     */
    public static synchronized List<CentauriItem> items(SkyBlockPlayer player) {
        if (items == null) items = load(player);
        return items;
    }

    private static List<CentauriItem> load(SkyBlockPlayer player) {
        Map<ItemType, ItemType> prestigedFrom = prestigedFrom();
        List<CentauriItem> loaded = new ArrayList<>();
        for (ItemType type : ItemType.values()) {
            if (type == ItemType.ENCHANTED_BOOK) loaded.addAll(enchantedBooks(player));
            else if (type != ItemType.AIR) loaded.add(entry(new SkyBlockItem(type), prestigedFrom));
        }
        for (Material material : Material.values()) {
            if (material == Material.AIR || ItemType.isVanillaReplaced(material.key().value())) continue;
            loaded.add(entry(new SkyBlockItem(material), prestigedFrom));
        }
        loaded.sort(CentauriItemFilter.Sort.CATEGORY.getComparator());
        return List.copyOf(loaded);
    }

    private static Map<ItemType, ItemType> prestigedFrom() {
        Map<ItemType, ItemType> prestigedFrom = new EnumMap<>(ItemType.class);
        for (ItemType type : ItemType.values()) {
            ConfigurableSkyBlockItem config = ConfigurableSkyBlockItem.getFromID(type.name());
            if (config == null || !config.hasComponent(UpgradesComponent.class)) continue;
            UpgradesComponent.Prestige prestige = config.getComponent(UpgradesComponent.class).getPrestige();
            if (prestige != null) prestigedFrom.put(prestige.item(), type);
        }
        return prestigedFrom;
    }

    private static List<CentauriItem> enchantedBooks(SkyBlockPlayer player) {
        SkyBlockItem book = new SkyBlockItem(ItemType.ENCHANTED_BOOK);
        List<CentauriItem> books = new ArrayList<>();
        for (EnchantmentType enchantment : EnchantmentType.values()) {
            Ench.ApplyLevels levels = enchantment.getEnch().getLevelsToApply(player);
            for (int level : levels.levelsFromTableToApply().keySet()) {
                String name = enchantment.getName() + " " + StringUtility.getAsRomanNumeral(level);
                books.add(new CentauriItem(ItemType.ENCHANTED_BOOK, book.getMaterial(),
                        new SkyBlockEnchantment(enchantment, level), name,
                        searchText(name, "ENCHANTED_BOOK " + enchantment.name() + " " + level),
                        ItemType.ENCHANTED_BOOK.rarity, Set.of(CentauriItemCategory.ENCHANTED_BOOKS),
                        CentauriItemCategory.ENCHANTED_BOOKS, 0, enchantment.name(), level, false));
            }
        }
        return books;
    }

    private static CentauriItem entry(SkyBlockItem item, Map<ItemType, ItemType> prestigedFrom) {
        ItemType type = item.getItemType();
        String id = type == null ? item.getMaterial().key().value().toUpperCase(Locale.ROOT) : type.name();
        CentauriItemCategory category = CentauriItemCategory.of(item);
        Set<CentauriItemCategory> categories = EnumSet.of(category);
        for (CentauriItemCategory additional : CentauriItemCategory.values()) {
            if (additional.isAdditional() && additional.matches(item)) categories.add(additional);
        }

        String name = name(item, type, id);
        Family family = family(item, type, id, category, prestigedFrom);
        return new CentauriItem(type, item.getMaterial(), null, name, searchText(name, id),
                type == null ? Rarity.COMMON : type.rarity, Collections.unmodifiableSet(categories), category,
                category.componentIndex(item), family.name(), family.tier(), item.hasComponent(NotFinishedYetComponent.class));
    }

    private static String name(SkyBlockItem item, ItemType type, String id) {
        String name = "";
        if (item.hasComponent(CustomDisplayNameComponent.class)) {
            name = item.getComponent(CustomDisplayNameComponent.class).getDisplayName(item).plain();
        }
        if (name.isBlank() && item.getConfig().getName() != null) {
            name = Text.parseLenient(item.getConfig().getName()).plain();
        }
        if (name.isBlank()) return type == null ? StringUtility.toNormalCase(id) : type.getDisplayName();
        return name.replaceAll("§.", "");
    }

    private static String searchText(String name, String id) {
        return CentauriItemFilter.normalize(name + " " + id.replace('_', ' ') + " " + id);
    }

    private record Family(String name, int tier) {
    }

    private static Family family(SkyBlockItem item, ItemType type, String id, CentauriItemCategory category,
                                 Map<ItemType, ItemType> prestigedFrom) {
        if (item.hasComponent(GemstoneImplComponent.class)) {
            GemstoneImplComponent gem = item.getComponent(GemstoneImplComponent.class);
            return new Family(gem.getGemstone().name(), gem.getGemRarity().ordinal());
        }

        if (AccessoryPower.isAccessory(item)) {
            AccessoryRegistry.Tier accessory = AccessoryRegistry.tierOf(type);
            if (!accessory.family().equals(type.name())) return new Family(accessory.family(), accessory.tier());
        }

        int tier = 0;
        ItemType basic = type;
        while (prestigedFrom.containsKey(basic) && tier < prestigedFrom.size()) {
            basic = prestigedFrom.get(basic);
            tier++;
        }

        List<String> words = new ArrayList<>(List.of((basic == null ? id : basic.name()).split("_")));
        if (words.size() > 1 && words.getLast().chars().allMatch(Character::isDigit) && words.getLast().length() < 3) {
            tier += Integer.parseInt(words.removeLast());
        }
        if (words.size() > 1 && VARIANTS.contains(words.getFirst())) {
            words.removeFirst();
            tier++;
        }
        tier += removeWord(words, SIZES);
        if (category == CentauriItemCategory.ACCESSORIES) tier += removeWord(words, ACCESSORY_TIERS);
        if (category == CentauriItemCategory.FISHING && TROPHY_TIERS.contains(words.getFirst())) {
            tier += removeWord(words, TROPHY_TIERS);
        }
        if (category != CentauriItemCategory.ARMOR && category != CentauriItemCategory.EQUIPMENT) {
            return new Family(String.join(" ", words), tier);
        }

        int piece = removeWord(words, PIECES);
        if (piece == 0 && item.hasComponent(StandardItemComponent.class)) {
            piece = Math.max(0, PIECES.indexOf(item.getComponent(StandardItemComponent.class).getType().name()));
        }
        List<ArmorSetRegistry> sets = ArmorSetRegistry.getArmorSets(basic);
        String family = sets.isEmpty() ? String.join(" ", words) : sets.getFirst().name().replace('_', ' ');
        return new Family(family, tier * PIECES.size() + piece);
    }

    /** Removes the first of the ranked words and returns its rank, 0 if there is none. */
    private static int removeWord(List<String> words, List<String> ranked) {
        if (words.size() < 2) return 0;
        for (String word : words) {
            int rank = ranked.indexOf(word);
            if (rank < 0) continue;
            words.remove(word);
            return rank;
        }
        return 0;
    }
}
