package net.swofty.type.skyblockgeneric.slayer;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.minestom.server.entity.EntityType;
import net.swofty.commons.YamlFileUtils;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentType;
import net.swofty.type.skyblockgeneric.entity.mob.MobType;
import org.jetbrains.annotations.Nullable;
import org.tinylog.Logger;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class SlayerRegistry {
    private static final File SLAYERS_FILE = new File("./configuration/skyblock/slayers.yml");
    private static final Map<SlayerType, SlayerDefinition> DEFINITIONS = new LinkedHashMap<>();

    private static final Map<ItemType, RecipeUnlock> RECIPE_UNLOCKS = new EnumMap<>(ItemType.class);

    public record RecipeUnlock(SlayerType type, int level) {
    }

    public static void loadAll() {
        loadAll(SLAYERS_FILE);
    }

    static void loadAll(File file) {
        DEFINITIONS.clear();
        RECIPE_UNLOCKS.clear();

        try {
            Map<String, Object> root = YamlFileUtils.loadYaml(file);
            List<Map<String, Object>> slayers = (List<Map<String, Object>>) root.getOrDefault("slayers", Collections.emptyList());
            for (Map<String, Object> entry : slayers) {
                SlayerType type = SlayerType.valueOf(string(entry, "id"));
                List<MobType> targetMobTypes = mobTypes((List<Object>) entry.getOrDefault("targetMobTypes", Collections.emptyList()));
                DEFINITIONS.put(type, new SlayerDefinition(
                    type,
                    booleanValue(entry, "enabled", true),
                    unlock((Map<String, Object>) entry.get("unlock")),
                    entry.containsKey("bossMobTypes") ? mobTypes((List<Object>) entry.get("bossMobTypes")) : targetMobTypes,
                    targetMobTypes,
                    entityTypes((List<Object>) entry.getOrDefault("targetEntityTypes", Collections.emptyList())),
                    levels((List<Map<String, Object>>) entry.getOrDefault("levels", Collections.emptyList())),
                    tiers((List<Map<String, Object>>) entry.getOrDefault("tiers", Collections.emptyList())),
                    drops(type, (List<Map<String, Object>>) entry.getOrDefault("drops", Collections.emptyList()))
                ));
            }
            for (SlayerDefinition definition : DEFINITIONS.values()) {
                for (SlayerLevelReward reward : definition.levels()) {
                    reward.recipes().forEach(item ->
                        RECIPE_UNLOCKS.put(item, new RecipeUnlock(definition.type(), reward.level())));
                }
            }
        } catch (Exception exception) {
            Logger.error(exception, "Failed to load slayer configuration");
        }
    }

    public static @Nullable SlayerDefinition get(SlayerType type) {
        return DEFINITIONS.get(type);
    }

    public static List<SlayerDefinition> all() {
        return List.copyOf(DEFINITIONS.values());
    }

    /** The slayer level that unlocks crafting {@code item}, or null when no slayer gates it. */
    public static @Nullable RecipeUnlock recipeUnlock(@Nullable ItemType item) {
        return item == null ? null : RECIPE_UNLOCKS.get(item);
    }

    private static Set<EntityType> entityTypes(List<Object> values) {
        Set<EntityType> result = new HashSet<>();
        for (Object value : values) {
            EntityType type = EntityType.fromKey(String.valueOf(value).toLowerCase(Locale.ROOT));
            if (type == null) {
                throw new IllegalArgumentException("Unknown entity type '" + value + "'");
            }
            result.add(type);
        }
        return Set.copyOf(result);
    }

    private static List<MobType> mobTypes(List<Object> values) {
        List<MobType> result = new ArrayList<>();
        for (Object value : values) {
            result.add(MobType.valueOf(String.valueOf(value)));
        }
        return result;
    }

    private static Optional<SlayerUnlockRequirement> unlock(@Nullable Map<String, Object> entry) {
        if (entry == null || entry.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(new SlayerUnlockRequirement(
            SlayerType.valueOf(string(entry, "type")),
            SlayerTier.valueOf(string(entry, "tier"))
        ));
    }

    private static List<SlayerLevelReward> levels(List<Map<String, Object>> entries) {
        List<SlayerLevelReward> result = new ArrayList<>();
        for (Map<String, Object> entry : entries) {
            result.add(new SlayerLevelReward(
                intValue(entry, "level", 0),
                intValue(entry, "requiredXp", 0),
                string(entry, "title"),
                intValue(entry, "skyblockXp", 0),
                statistics((Map<String, Object>) entry.getOrDefault("stats", Collections.emptyMap())),
                intValue(entry, "bossMagicFind", 0),
                knownItems((List<Object>) entry.getOrDefault("items", Collections.emptyList())),
                knownItems((List<Object>) entry.getOrDefault("recipes", Collections.emptyList()))
            ));
        }
        return result;
    }

    private static Map<ItemStatistic, Double> statistics(Map<String, Object> entries) {
        Map<ItemStatistic, Double> result = new EnumMap<>(ItemStatistic.class);
        entries.forEach((statistic, amount) ->
            result.put(ItemStatistic.valueOf(statistic), Double.parseDouble(String.valueOf(amount))));
        return result;
    }

    /** Rewards name every item Hypixel lists; the ones this project does not have yet are left out. */
    private static List<ItemType> knownItems(List<Object> values) {
        return values.stream()
            .map(value -> constantOrNull(ItemType.class, String.valueOf(value)))
            .filter(Objects::nonNull)
            .toList();
    }

    private static <E extends Enum<E>> @Nullable E constantOrNull(Class<E> type, String name) {
        try {
            return Enum.valueOf(type, name);
        } catch (IllegalArgumentException ignored) {
            return null;
        }
    }

    private static List<SlayerDrop> drops(SlayerType type, List<Map<String, Object>> entries) {
        List<SlayerDrop> result = new ArrayList<>();
        List<String> unavailable = new ArrayList<>();
        for (Map<String, Object> entry : entries) {
            String itemId = string(entry, "item");
            String enchantmentId = entry.containsKey("enchantment") ? string(entry, "enchantment") : null;
            ItemType item = constantOrNull(ItemType.class, itemId);
            EnchantmentType enchantment = enchantmentId == null
                ? null
                : constantOrNull(EnchantmentType.class, enchantmentId);
            if (item == null || (enchantmentId != null && enchantment == null)) {
                unavailable.add(enchantmentId == null ? itemId : enchantmentId);
                continue;
            }
            Map<SlayerTier, SlayerDrop.Roll> rolls = new EnumMap<>(SlayerTier.class);
            ((Map<String, Map<String, Object>>) entry.get("tiers")).forEach((tier, roll) -> {
                String[] amount = string(roll, "amount").split("-");
                rolls.put(SlayerTier.valueOf(tier), new SlayerDrop.Roll(
                    Integer.parseInt(amount[0]),
                    Integer.parseInt(amount[amount.length - 1]),
                    doubleValue(roll, "chance", 0D)
                ));
            });
            result.add(new SlayerDrop(item, enchantment, intValue(entry, "enchantmentLevel", 0),
                intValue(entry, "level", 0), intValue(entry, "meterXp", 0), rolls));
        }
        if (!unavailable.isEmpty()) {
            Logger.info("{} drops without an item or enchantment yet: {}", type, String.join(", ", unavailable));
        }
        return List.copyOf(result);
    }

    private static Map<SlayerTier, SlayerTierDefinition> tiers(List<Map<String, Object>> entries) {
        Map<SlayerTier, SlayerTierDefinition> result = new EnumMap<>(SlayerTier.class);
        for (Map<String, Object> entry : entries) {
            SlayerTier tier = SlayerTier.valueOf(string(entry, "tier"));
            result.put(tier, new SlayerTierDefinition(
                tier,
                intValue(entry, "cost", 0),
                intValue(entry, "requiredCombatXp", 0),
                intValue(entry, "slayerXp", 0),
                intValue(entry, "bossLevel", 1),
                doubleValue(entry, "bossHealth", 100D),
                doubleValue(entry, "bossDamage", 5D),
                doubleValue(entry, "bossSpeed", 100D),
                intValue(entry, "tokenDrops", 0),
                optionalItem(entry.get("tokenItem")),
                intValue(entry, "timeLimitSeconds", 180),
                intValue(entry, "tokenDropsMax", intValue(entry, "tokenDrops", 0))
            ));
        }
        return result;
    }

    private static Optional<ItemType> optionalItem(Object value) {
        if (value == null || String.valueOf(value).isBlank()) {
            return Optional.empty();
        }
        return Optional.of(ItemType.valueOf(String.valueOf(value)));
    }

    private static String string(Map<String, Object> map, String key) {
        Object value = map.get(key);
        if (value == null) {
            throw new IllegalArgumentException("Missing required slayer key '" + key + "'");
        }
        return String.valueOf(value);
    }

    private static int intValue(Map<String, Object> map, String key, int fallback) {
        Object value = map.get(key);
        if (value == null) return fallback;
        if (value instanceof Number number) return number.intValue();
        return Integer.parseInt(String.valueOf(value));
    }

    private static double doubleValue(Map<String, Object> map, String key, double fallback) {
        Object value = map.get(key);
        if (value == null) return fallback;
        if (value instanceof Number number) return number.doubleValue();
        return Double.parseDouble(String.valueOf(value));
    }

    private static boolean booleanValue(Map<String, Object> map, String key, boolean fallback) {
        Object value = map.get(key);
        if (value == null) return fallback;
        if (value instanceof Boolean bool) return bool;
        return Boolean.parseBoolean(String.valueOf(value));
    }
}
