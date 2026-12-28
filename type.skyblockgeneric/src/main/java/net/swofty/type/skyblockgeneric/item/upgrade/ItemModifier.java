package net.swofty.type.skyblockgeneric.item.upgrade;

import lombok.Getter;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.item.PotatoType;
import net.swofty.commons.skyblock.item.Rarity;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.item.ItemAttributeHandler;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.components.AbilityComponent;
import net.swofty.type.skyblockgeneric.item.components.AccessoryComponent;
import net.swofty.type.skyblockgeneric.item.components.AxeComponent;
import net.swofty.type.skyblockgeneric.item.components.DrillComponent;
import net.swofty.type.skyblockgeneric.item.components.FishingRodComponent;
import net.swofty.type.skyblockgeneric.item.components.FishingRodMetadataComponent;
import net.swofty.type.skyblockgeneric.item.components.HoeComponent;
import net.swofty.type.skyblockgeneric.item.components.HotPotatoableComponent;
import net.swofty.type.skyblockgeneric.item.components.StandardItemComponent;
import net.swofty.type.skyblockgeneric.item.handlers.ability.RegisteredAbility.AbilityActivation;
import net.swofty.type.skyblockgeneric.skilltree.HotmAbilityService;
import net.swofty.type.skyblockgeneric.slayer.blaze.BlazeDaggers;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/** Items that are consumed to permanently improve another item, applied in the Anvil or The Hex. */
@Getter
public enum ItemModifier {
    THE_ART_OF_WAR(ItemType.THE_ART_OF_WAR, 1, item -> isWeapon(item) || item.hasComponent(AxeComponent.class),
            Map.of(ItemStatistic.STRENGTH, 5D)),
    THE_ART_OF_PEACE(ItemType.THE_ART_OF_PEACE, 1, item -> takesPotatoBooks(item, PotatoType.ARMOR),
            Map.of(ItemStatistic.HEALTH, 40D)),
    BOOK_OF_STATS(ItemType.BOOK_OF_STATS, 1, item -> isWeapon(item) || isFarmingTool(item)),
    FARMING_FOR_DUMMIES(ItemType.FARMING_FOR_DUMMIES, 5, item -> isFarmingTool(item) || isVacuum(item),
            Map.of(ItemStatistic.FARMING_FORTUNE, 1D)),
    BOOKWORMS_FAVORITE_BOOK(ItemType.BOOKWORMS_FAVORITE_BOOK, 5, ItemModifier::isVacuum,
            Map.of(ItemStatistic.DAMAGE, 20D)),
    WET_BOOK(ItemType.WET_BOOK, 5, item -> item.hasComponent(FishingRodComponent.class)
            || item.hasComponent(FishingRodMetadataComponent.class), Map.of(ItemStatistic.FISHING_SPEED, 1D)),
    POLARVOID_BOOK(ItemType.POLARVOID_BOOK, 5, item -> item.hasComponent(DrillComponent.class),
            Map.of(ItemStatistic.MINING_SPEED, 10D)),
    JALAPENO_BOOK(ItemType.JALAPENO_BOOK, 1, item -> isDeployable(item) && !isLantern(item)),
    MANA_DISINTEGRATOR(ItemType.MANA_DISINTEGRATOR, 10, item -> isDeployable(item)
            || Set.of("FIRE_VEIL_WAND", "STAFF_OF_THE_VOLCANO", "GYROKINETIC_WAND", "HOLLOW_WAND").contains(id(item))),
    TRANSMISSION_TUNER(ItemType.TRANSMISSION_TUNER, 4, item -> AbilityComponent.of(item).stream()
            .anyMatch(ability -> ability.getName().contains("Transmission"))),

    IMPLOSION_SCROLL(ItemType.IMPLOSION_SCROLL, 1, ItemModifier::isWitherBlade),
    WITHER_SHIELD_SCROLL(ItemType.WITHER_SHIELD_SCROLL, 1, ItemModifier::isWitherBlade),
    SHADOW_WARP_SCROLL(ItemType.SHADOW_WARP_SCROLL, 1, ItemModifier::isWitherBlade),

    RUBY_POWER_SCROLL(ItemType.RUBY_POWER_SCROLL, Group.POWER_SCROLL, ItemModifier::hasRightClickAbility, Map.of()),
    SAPPHIRE_POWER_SCROLL(ItemType.SAPPHIRE_POWER_SCROLL, Group.POWER_SCROLL, ItemModifier::hasRightClickAbility, Map.of()),
    JASPER_POWER_SCROLL(ItemType.JASPER_POWER_SCROLL, Group.POWER_SCROLL, ItemModifier::hasRightClickAbility, Map.of()),
    AMETHYST_POWER_SCROLL(ItemType.AMETHYST_POWER_SCROLL, Group.POWER_SCROLL, ItemModifier::hasRightClickAbility, Map.of()),
    AMBER_POWER_SCROLL(ItemType.AMBER_POWER_SCROLL, Group.POWER_SCROLL, ItemModifier::hasRightClickAbility, Map.of()),
    OPAL_POWER_SCROLL(ItemType.OPAL_POWER_SCROLL, Group.POWER_SCROLL, ItemModifier::hasRightClickAbility, Map.of()),

    SPEED_ENRICHMENT(ItemType.SPEED_ENRICHMENT, ItemStatistic.SPEED, 1),
    INTELLIGENCE_ENRICHMENT(ItemType.INTELLIGENCE_ENRICHMENT, ItemStatistic.INTELLIGENCE, 2),
    CRITICAL_DAMAGE_ENRICHMENT(ItemType.CRITICAL_DAMAGE_ENRICHMENT, ItemStatistic.CRITICAL_DAMAGE, 1),
    CRITICAL_CHANCE_ENRICHMENT(ItemType.CRITICAL_CHANCE_ENRICHMENT, ItemStatistic.CRITICAL_CHANCE, 1),
    STRENGTH_ENRICHMENT(ItemType.STRENGTH_ENRICHMENT, ItemStatistic.STRENGTH, 1),
    DEFENSE_ENRICHMENT(ItemType.DEFENSE_ENRICHMENT, ItemStatistic.DEFENSE, 1),
    HEALTH_ENRICHMENT(ItemType.HEALTH_ENRICHMENT, ItemStatistic.HEALTH, 3),
    MAGIC_FIND_ENRICHMENT(ItemType.MAGIC_FIND_ENRICHMENT, ItemStatistic.MAGIC_FIND, 0.5),
    FEROCITY_ENRICHMENT(ItemType.FEROCITY_ENRICHMENT, ItemStatistic.FEROCITY, 0.3),
    SEA_CREATURE_CHANCE_ENRICHMENT(ItemType.SEA_CREATURE_CHANCE_ENRICHMENT, ItemStatistic.SEA_CREATURE_CHANCE, 0.3),
    ATTACK_SPEED_ENRICHMENT(ItemType.ATTACK_SPEED_ENRICHMENT, ItemStatistic.BONUS_ATTACK_SPEED, 0.5),

    FIRST_MASTER_STAR(ItemType.FIRST_MASTER_STAR, 1, 300),
    SECOND_MASTER_STAR(ItemType.SECOND_MASTER_STAR, 2, 350),
    THIRD_MASTER_STAR(ItemType.THIRD_MASTER_STAR, 3, 400),
    FOURTH_MASTER_STAR(ItemType.FOURTH_MASTER_STAR, 4, 450),
    FIFTH_MASTER_STAR(ItemType.FIFTH_MASTER_STAR, 5, 500);

    public static final int STARS_BEFORE_MASTER_STARS = 5;
    private static final double POLARVOID_MINING_FORTUNE = 5;
    private static final double MANA_DISINTEGRATOR_REDUCTION = 0.01;
    private static final Set<String> WITHER_BLADES =
            Set.of("NECRON_BLADE", "HYPERION", "ASTRAEA", "SCYLLA", "VALKYRIE");
    private static final Set<String> LANTERNS = Set.of("LANTERN", "MITHRIL_LANTERN", "TITANIUM_LANTERN",
            "GLACITE_LANTERN", "WILL_O_WISP");
    private static final Set<String> DEPLOYABLES = Set.of("RADIANT_POWER_ORB", "MANA_FLUX_POWER_ORB",
            "OVERFLUX_POWER_ORB", "PLASMAFLUX_POWER_ORB", "WARNING_FLARE", "ALERT_FLARE", "SOS_FLARE", "UMBERELLA",
            "TOTEM_OF_CORRUPTION");
    private static final Set<String> VACUUMS = Set.of("SKYMART_VACUUM", "SKYMART_TURBO_VACUUM", "SKYMART_HYPER_VACUUM",
            "TURBOMAX_VACUUM", "INFINI_VACUUM", "INFINI_VACUUM_HOOVERIUS");

    private static final Map<ItemType, ItemModifier> BY_ITEM = Arrays.stream(values())
            .collect(Collectors.toMap(ItemModifier::getItem, Function.identity()));

    /** Only one modifier of an exclusive group fits on an item, applying another one replaces it. */
    public enum Group {
        STACKING,
        POWER_SCROLL,
        ENRICHMENT,
        MASTER_STAR
    }

    private final ItemType item;
    private final int limit;
    private final Group group;
    private final Predicate<SkyBlockItem> applicableTo;
    private final Map<ItemStatistic, Double> statistics;
    private final int levelCost;

    ItemModifier(ItemType item, int limit, Group group, Predicate<SkyBlockItem> applicableTo,
                 Map<ItemStatistic, Double> statistics, int levelCost) {
        this.item = item;
        this.limit = limit;
        this.group = group;
        this.applicableTo = applicableTo;
        this.statistics = statistics;
        this.levelCost = levelCost;
    }

    ItemModifier(ItemType item, int limit, Predicate<SkyBlockItem> applicableTo, Map<ItemStatistic, Double> statistics) {
        this(item, limit, Group.STACKING, applicableTo, statistics, 0);
    }

    ItemModifier(ItemType item, int limit, Predicate<SkyBlockItem> applicableTo) {
        this(item, limit, applicableTo, Map.of());
    }

    ItemModifier(ItemType item, Group group, Predicate<SkyBlockItem> applicableTo, Map<ItemStatistic, Double> statistics) {
        this(item, 1, group, applicableTo, statistics, 0);
    }

    ItemModifier(ItemType item, ItemStatistic statistic, double amount) {
        this(item, Group.ENRICHMENT, ItemModifier::isEnrichable, Map.of(statistic, amount));
    }

    ItemModifier(ItemType item, int star, int levelCost) {
        this(item, 1, Group.MASTER_STAR, target -> target.getAttributeHandler().isDungeonItem()
                && target.getAttributeHandler().getUpgradeLevel() >= STARS_BEFORE_MASTER_STARS
                && masterStars(target) == star - 1, Map.of(), levelCost);
    }

    public static @Nullable ItemModifier of(@Nullable ItemType item) {
        return item == null ? null : BY_ITEM.get(item);
    }

    public static List<ItemModifier> ofGroup(Group group) {
        return Arrays.stream(values()).filter(modifier -> modifier.group == group).toList();
    }

    public int countOn(SkyBlockItem target) {
        return target.getAttributeHandler().getAppliedUpgrades().getOrDefault(item, 0);
    }

    public boolean canApplyTo(SkyBlockItem target) {
        return target.getAmount() == 1 && countOn(target) < limit && applicableTo.test(target);
    }

    public void applyTo(SkyBlockItem target) {
        Map<ItemType, Integer> applied = new EnumMap<>(ItemType.class);
        applied.putAll(target.getAttributeHandler().getAppliedUpgrades());
        if (group == Group.POWER_SCROLL || group == Group.ENRICHMENT) {
            ofGroup(group).forEach(other -> applied.remove(other.item));
        }
        applied.merge(item, 1, Integer::sum);
        target.getAttributeHandler().setAppliedUpgrades(applied);
    }

    public static @Nullable ItemModifier appliedOf(SkyBlockItem target, Group group) {
        return target.getAttributeHandler().getAppliedUpgrades().keySet().stream()
                .map(ItemModifier::of)
                .filter(modifier -> modifier != null && modifier.group == group)
                .findFirst().orElse(null);
    }

    public static int masterStars(SkyBlockItem target) {
        return (int) target.getAttributeHandler().getAppliedUpgrades().keySet().stream()
                .map(ItemModifier::of)
                .filter(modifier -> modifier != null && modifier.group == Group.MASTER_STAR)
                .count();
    }

    /** What all modifiers of an item add to its statistics. */
    public static ItemStatistics statisticsOf(SkyBlockItem target) {
        Map<ItemType, Integer> applied = target.getAttributeHandler().getAppliedUpgrades();
        if (applied.isEmpty()) return ItemStatistics.empty();
        ItemStatistics total = ItemStatistics.empty();
        for (Map.Entry<ItemType, Integer> entry : applied.entrySet()) {
            ItemModifier modifier = of(entry.getKey());
            if (modifier == null) continue;
            for (Map.Entry<ItemStatistic, Double> statistic : modifier.statistics.entrySet()) {
                total = total.addBase(statistic.getKey(), statistic.getValue() * entry.getValue());
            }
            if (modifier == POLARVOID_BOOK) total = total.addBase(ItemStatistic.MINING_FORTUNE, POLARVOID_MINING_FORTUNE);
        }
        return total;
    }

    public static int reducedManaCost(SkyBlockItem target, int manaCost) {
        return (int) Math.round(manaCost * (1 - MANA_DISINTEGRATOR.countOn(target) * MANA_DISINTEGRATOR_REDUCTION));
    }

    private static String id(SkyBlockItem item) {
        return item.getAttributeHandler().getTypeAsString();
    }

    private static boolean takesPotatoBooks(SkyBlockItem item, PotatoType type) {
        return item.hasComponent(HotPotatoableComponent.class)
                && item.getComponent(HotPotatoableComponent.class).getPotatoType() == type;
    }

    private static boolean isWeapon(SkyBlockItem item) {
        return takesPotatoBooks(item, PotatoType.WEAPONS);
    }

    private static boolean isFarmingTool(SkyBlockItem item) {
        return item.hasComponent(HoeComponent.class) || item.hasComponent(StandardItemComponent.class)
                && item.getComponent(StandardItemComponent.class).getType() == StandardItemComponent.StandardItemType.HOE;
    }

    private static boolean isVacuum(SkyBlockItem item) {
        return VACUUMS.contains(id(item));
    }

    private static boolean isLantern(SkyBlockItem item) {
        return LANTERNS.contains(id(item));
    }

    private static boolean isDeployable(SkyBlockItem item) {
        return isLantern(item) || DEPLOYABLES.contains(id(item));
    }

    private static boolean isWitherBlade(SkyBlockItem item) {
        return WITHER_BLADES.contains(id(item));
    }

    private static boolean isEnrichable(SkyBlockItem item) {
        ItemAttributeHandler handler = item.getAttributeHandler();
        return item.hasComponent(AccessoryComponent.class) && handler.getEffectiveRarity().isAtLeast(Rarity.LEGENDARY);
    }

    private static boolean hasRightClickAbility(SkyBlockItem item) {
        return HotmAbilityService.isPickaxe(item) || BlazeDaggers.isDagger(item)
                || AbilityComponent.of(item).stream().anyMatch(ability -> ability.getActivation() == AbilityActivation.RIGHT_CLICK);
    }
}
