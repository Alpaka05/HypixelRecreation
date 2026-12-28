package net.swofty.type.skyblockgeneric.accessory;

import lombok.Getter;
import net.minestom.server.item.Material;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import static net.swofty.commons.skyblock.statistics.ItemStatistic.*;

/**
 * The powers Maxwell applies to the Accessory Bag, in the order his menu lists them.
 */
@Getter
public enum BagPower {
    NO_POWER("No Power", Tier.STARTER, Material.LIME_STAINED_GLASS_PANE, Map.of()),

    SCORCHING(ItemType.SCORCHED_BOOKS, "Scorching", Tier.MARVELOUS_STONE,
            "Drops from the <4>Inferno Demonlord\nslayer boss.",
            shares(STRENGTH, 35, CRITICAL_DAMAGE, 40, BONUS_ATTACK_SPEED, 25), bonus(FEROCITY, 7)),
    HEALTHY(ItemType.VITAMIN_DEATH, "Healthy", Tier.GRANDIOSE_STONE,
            "Drops from <c>Healthy</c> mobs in <c>The\n<c>Catacombs<f>.",
            shares(HEALTH, 100), bonus(HEALTH, 200)),
    SLENDER(ItemType.HAZMAT_ENDERMAN, "Slender", Tier.GRANDIOSE_STONE,
            "Drops from the <5>Voidgloom Seraph\nslayer boss.",
            shares(HEALTH, 25, DEFENSE, 25, STRENGTH, 25, CRITICAL_DAMAGE, 25, BONUS_ATTACK_SPEED, 15,
                    INTELLIGENCE, 25, SPEED, 5), bonus(DEFENSE, 100, STRENGTH, 50)),
    STRONG(ItemType.MANDRAA, "Strong", Tier.GRANDIOSE_STONE,
            "Obtained from defeating <c>Kuudra</c> at\nthe <6>Burning</6> tier or above.",
            shares(STRENGTH, 50, CRITICAL_DAMAGE, 50), bonus(STRENGTH, 25, CRITICAL_DAMAGE, 25)),
    BIZARRE(ItemType.ECCENTRIC_PAINTING, "Bizarre", Tier.MASTER_STONE,
            "Sold by Sirius in the <5>Dark Auction</5>.",
            shares(STRENGTH, -10, CRITICAL_DAMAGE, -10, INTELLIGENCE, 120), bonus(ABILITY_DAMAGE, 5)),
    BUBBA(ItemType.BUBBA_BLISTER, "Bubba", Tier.MASTER_STONE,
            "Drops from <4>Riftstalker Bloodfiend\nslayer boss.",
            shares(HEALTH, 15, DEFENSE, -40, TRUE_DEFENSE, 20, STRENGTH, 25, CRITICAL_CHANCE, 10,
                    CRITICAL_DAMAGE, 45, BONUS_ATTACK_SPEED, 25), bonus(COMBAT_WISDOM, 2)),
    DEMONIC(ItemType.HORNS_OF_TORMENT, "Demonic", Tier.MASTER_STONE,
            "Unlocked from the <a>Mutton IX\ncollection.",
            shares(STRENGTH, 23, INTELLIGENCE, 77), bonus(CRITICAL_DAMAGE, 50)),
    HURTFUL(ItemType.MAGMA_URCHIN, "Hurtful", Tier.MASTER_STONE,
            "Drops from minibosses in the <c>Crimson\n<c>Isle<f>.",
            shares(STRENGTH, 20, CRITICAL_DAMAGE, 80), bonus(BONUS_ATTACK_SPEED, 15)),
    PLEASANT(ItemType.PRECIOUS_PEARL, "Pleasant", Tier.MASTER_STONE,
            "Very rare reward from opening the\n<5>Crystal Nucleus<f>.",
            shares(HEALTH, 40, DEFENSE, 60), bonus()),
    ADEPT(ItemType.END_STONE_SHULKER, "Adept", Tier.ADVANCED_STONE,
            "Rarely drops from <e>glowing</e> end stone\nblocks in <d>The End</d>.",
            shares(HEALTH, 50, DEFENSE, 40, INTELLIGENCE, 10), bonus(HEALTH, 100, DEFENSE, 50)),
    BLOODY(ItemType.BEATING_HEART, "Bloody", Tier.ADVANCED_STONE,
            "Drops from mobs in the <c>Blood Room\nof <c>The Catacombs</c>.",
            shares(STRENGTH, 45, CRITICAL_DAMAGE, 45, INTELLIGENCE, 10), bonus(BONUS_ATTACK_SPEED, 10)),
    BUTTERY(ItemType.SUNFLOWER_BUTTER, "Buttery", Tier.ADVANCED_STONE,
            "Crafted using <a>Salted Sunflower\n<a>Seeds<f>.",
            shares(BONUS_ATTACK_SPEED, 30, SPEED, 20), bonus(BONUS_ATTACK_SPEED, 5)),
    CRUMBLY(ItemType.CHOCOLATE_CHIP, "Crumbly", Tier.ADVANCED_STONE,
            "Drops from <4>Riftstalker Bloodfiend\nslayer boss.",
            shares(HEALTH, 30, TRUE_DEFENSE, 40, CRITICAL_CHANCE, 5, BONUS_ATTACK_SPEED, 10, INTELLIGENCE, 15),
            bonus(SPEED, 25)),
    FORCEFUL(ItemType.ACACIA_BIRDHOUSE, "Forceful", Tier.ADVANCED_STONE,
            "Unlocked from <a>Acacia IX</a> collection.",
            shares(HEALTH, 5, STRENGTH, 75, CRITICAL_DAMAGE, 20), bonus(FEROCITY, 4)),
    FROZEN(ItemType.GLACITE_SHARD, "Frozen", Tier.ADVANCED_STONE,
            "Drops from mobs in <b>Glacite\n<b>Mineshafts<f>.",
            shares(DEFENSE, 55, TRUE_DEFENSE, 45), bonus(TRUE_DEFENSE, 10, STRENGTH, 25, CRITICAL_DAMAGE, 25)),
    ITCHY(ItemType.FURBALL, "Itchy", Tier.ADVANCED_STONE,
            "Drops from the <c>Sven Packmaster\nslayer boss.",
            shares(DEFENSE, 20, STRENGTH, 10, CRITICAL_DAMAGE, 40, BONUS_ATTACK_SPEED, 30),
            bonus(STRENGTH, 15, CRITICAL_DAMAGE, 15)),
    LABGROWN(ItemType.DIAMOND_FLESH, "Labgrown", Tier.ADVANCED_STONE,
            "Unlocked from <a>Diamond VIII</a> collection.",
            shares(DEFENSE, 100), bonus(TRUE_DEFENSE, 10)),
    MYTHICAL(ItemType.OBSIDIAN_TABLET, "Mythical", Tier.ADVANCED_STONE,
            "Unlocked from <a>Obsidian IX</a> collection.",
            shares(HEALTH, 17, DEFENSE, 17, STRENGTH, 17, CRITICAL_CHANCE, 17, CRITICAL_DAMAGE, 17,
                    INTELLIGENCE, 17, SPEED, 8), bonus(HEALTH, 150, STRENGTH, 40)),
    SHADED(ItemType.DARK_ORB, "Shaded", Tier.ADVANCED_STONE,
            "Sometimes obtained from defeating\n<c>Livid</c> in <c>The Catacombs</c>.",
            shares(STRENGTH, 20, CRITICAL_DAMAGE, 75, SPEED, 5), bonus(BONUS_ATTACK_SPEED, 3, FEROCITY, 3)),
    SIGHTED(ItemType.ENDER_MONOCLE, "Sighted", Tier.INTERMEDIATE_STONE,
            "Drops from Seers in <d>The End</d>.",
            shares(INTELLIGENCE, 100), bonus(ABILITY_DAMAGE, 3)),
    SILKY(ItemType.LUXURIOUS_SPOOL, "Silky", Tier.INTERMEDIATE_STONE,
            "Drops from the <c>Broodmother</c> in the\n<c>Spider's Den</c>.",
            shares(CRITICAL_DAMAGE, 95, SPEED, 5), bonus(BONUS_ATTACK_SPEED, 5)),
    SWEET(ItemType.ROCK_CANDY, "Sweet", Tier.INTERMEDIATE_STONE,
            "Drops from <6>Trick or Treat Chests\nduring the <6>Spooky Festival</6>.",
            shares(HEALTH, 45, DEFENSE, 45, SPEED, 10), bonus(SPEED, 5)),
    SANGUISUGE(ItemType.DISPLACED_LEECH, "Sanguisuge", Tier.STARTER_STONE,
            "Unlocked from <a>Hemovibe V</a> collection.",
            shares(HEALTH, 10, STRENGTH, 60, CRITICAL_CHANCE, 10, CRITICAL_DAMAGE, 20), bonus(INTELLIGENCE, 100)),

    COMMANDO("Commando", Tier.INTERMEDIATE, Material.STICK,
            shares(HEALTH, 15, DEFENSE, 10, STRENGTH, 35, CRITICAL_CHANCE, 5, CRITICAL_DAMAGE, 35)),
    DISCIPLINED("Disciplined", Tier.INTERMEDIATE, Material.IRON_SWORD,
            shares(HEALTH, 15, DEFENSE, 10, STRENGTH, 30, CRITICAL_CHANCE, 15, CRITICAL_DAMAGE, 30)),
    INSPIRED("Inspired", Tier.INTERMEDIATE, Material.LAPIS_LAZULI,
            shares(HEALTH, 5, DEFENSE, 5, STRENGTH, 20, INTELLIGENCE, 45, CRITICAL_CHANCE, 10, CRITICAL_DAMAGE, 15)),
    OMINOUS("Ominous", Tier.INTERMEDIATE, Material.PRISMARINE_CRYSTALS,
            shares(HEALTH, 15, SPEED, 8, STRENGTH, 15, INTELLIGENCE, 17, CRITICAL_CHANCE, 15,
                    CRITICAL_DAMAGE, 15, BONUS_ATTACK_SPEED, 15)),
    PREPARED("Prepared", Tier.INTERMEDIATE, Material.BREAD,
            shares(HEALTH, 37, DEFENSE, 47, STRENGTH, 8, CRITICAL_CHANCE, 4, CRITICAL_DAMAGE, 4)),

    FORTUITOUS("Fortuitous", Tier.STARTER, Material.GOLD_INGOT,
            shares(HEALTH, 10, DEFENSE, 5, STRENGTH, 20, CRITICAL_CHANCE, 45, CRITICAL_DAMAGE, 20)),
    PRETTY("Pretty", Tier.STARTER, Material.OXEYE_DAISY,
            shares(HEALTH, 5, DEFENSE, 5, SPEED, 5, STRENGTH, 20, INTELLIGENCE, 30,
                    CRITICAL_CHANCE, 15, CRITICAL_DAMAGE, 20)),
    PROTECTED("Protected", Tier.STARTER, Material.IRON_CHESTPLATE,
            shares(HEALTH, 35, DEFENSE, 45, STRENGTH, 10, CRITICAL_CHANCE, 5, CRITICAL_DAMAGE, 5)),
    SIMPLE("Simple", Tier.STARTER, Material.STONE,
            shares(HEALTH, 15, DEFENSE, 15, SPEED, 10, STRENGTH, 15, INTELLIGENCE, 15,
                    CRITICAL_CHANCE, 15, CRITICAL_DAMAGE, 15)),
    WARRIOR("Warrior", Tier.STARTER, Material.DIAMOND,
            shares(HEALTH, 10, DEFENSE, 5, STRENGTH, 35, CRITICAL_CHANCE, 25, CRITICAL_DAMAGE, 25));

    private static final int STONES_TO_LEARN = 9;

    private final String displayName;
    private final Tier tier;
    private final @Nullable Material icon;
    private final @Nullable ItemType stone;
    private final List<String> source;
    private final int combatLevel;
    private final Map<ItemStatistic, Double> scaledStatistics;
    private final Map<ItemStatistic, Double> uniqueBonus;

    BagPower(String displayName, Tier tier, Material icon, Map<ItemStatistic, Double> scaledStatistics) {
        this.displayName = displayName;
        this.tier = tier;
        this.icon = icon;
        this.stone = null;
        this.source = List.of();
        this.combatLevel = tier.combatLevel;
        this.scaledStatistics = scaledStatistics;
        this.uniqueBonus = Map.of();
    }

    BagPower(ItemType stone, String displayName, Tier tier, String source,
             Map<ItemStatistic, Double> scaledStatistics, Map<ItemStatistic, Double> uniqueBonus) {
        this.displayName = displayName;
        this.tier = tier;
        this.icon = null;
        this.stone = stone;
        this.source = List.of(source.split("\n"));
        this.combatLevel = tier.combatLevel;
        this.scaledStatistics = scaledStatistics;
        this.uniqueBonus = uniqueBonus;
    }

    public ItemStatistics statistics(int accessoryPower) {
        return ItemStatistics.add(scaledStatistics(accessoryPower), uniqueStatistics());
    }

    public ItemStatistics scaledStatistics(int accessoryPower) {
        return statistics(scaledStatistics, AccessoryPower.statMultiplier(accessoryPower));
    }

    public ItemStatistics uniqueStatistics() {
        return statistics(uniqueBonus, 1);
    }

    private static ItemStatistics statistics(Map<ItemStatistic, Double> amounts, double multiplier) {
        ItemStatistics.Builder builder = ItemStatistics.builder();
        amounts.forEach((statistic, amount) -> builder.withBase(statistic, amount * multiplier));
        return builder.build();
    }

    public static @Nullable BagPower fromStone(ItemType stone) {
        return Arrays.stream(values()).filter(power -> power.stone != null && power.stone == stone)
                .findFirst().orElse(null);
    }

    /** The power that nine identical stones unlock, null if any of them is missing or different. */
    public static @Nullable BagPower fromStones(List<SkyBlockItem> stones) {
        ItemType first = stones.getFirst().getAttributeHandler().getPotentialType();
        boolean identical = stones.size() == STONES_TO_LEARN && first != null
                && stones.stream().allMatch(stone -> stone.getAttributeHandler().getPotentialType() == first);
        return identical ? fromStone(first) : null;
    }

    /** Powers distribute 24 points over their statistics, of which each is worth a different amount. */
    private static Map<ItemStatistic, Double> shares(Object... percentages) {
        Map<ItemStatistic, Double> amounts = bonus(percentages);
        amounts.replaceAll((statistic, percentage) -> percentage / 100 * 24 * switch (statistic) {
            case HEALTH -> 1.4;
            case INTELLIGENCE -> 1.5;
            case SPEED -> 0.5;
            case CRITICAL_CHANCE -> 0.4;
            case BONUS_ATTACK_SPEED -> 0.3;
            case TRUE_DEFENSE -> 0.17;
            default -> 1;
        });
        return amounts;
    }

    private static Map<ItemStatistic, Double> bonus(Object... amounts) {
        Map<ItemStatistic, Double> statistics = new EnumMap<>(ItemStatistic.class);
        for (int i = 0; i < amounts.length; i += 2) {
            statistics.put((ItemStatistic) amounts[i], ((Integer) amounts[i + 1]).doubleValue());
        }
        return statistics;
    }

    public enum Tier {
        STARTER("Starter Power", 0),
        INTERMEDIATE("Intermediate Power", 15),
        STARTER_STONE("Starter Stone Power", 10),
        INTERMEDIATE_STONE("Intermediate Stone Power", 15),
        ADVANCED_STONE("Advanced Stone Power", 20),
        MASTER_STONE("Master Stone Power", 25),
        GRANDIOSE_STONE("Grandiose Stone Power", 30),
        MARVELOUS_STONE("Marvelous Stone Power", 35);

        @Getter
        private final String displayName;
        private final int combatLevel;

        Tier(String displayName, int combatLevel) {
            this.displayName = displayName;
            this.combatLevel = combatLevel;
        }
    }
}
