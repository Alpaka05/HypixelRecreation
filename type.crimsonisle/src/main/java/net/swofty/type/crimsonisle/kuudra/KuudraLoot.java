package net.swofty.type.crimsonisle.kuudra;

import lombok.experimental.UtilityClass;
import net.swofty.commons.StringUtility;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.item.Rarity;
import net.swofty.commons.text.Text;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentType;
import net.swofty.type.skyblockgeneric.enchantment.SkyBlockEnchantment;
import net.swofty.type.skyblockgeneric.hunting.AttributeDefinition;
import net.swofty.type.skyblockgeneric.hunting.AttributeRegistry;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.set.KuudraTier;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import java.util.stream.Stream;

/** The contents of the reward chests. Chances are percentages per tier, from Basic to Infernal. */
@UtilityClass
public class KuudraLoot {
    private static final List<String> SETS = List.of("CRIMSON", "AURORA", "TERROR", "HOLLOW", "FERVOR");
    private static final List<String> PIECES = List.of("HELMET", "CHESTPLATE", "LEGGINGS", "BOOTS");
    private static final double[] ARMOR = {4.31, 4.06, 3.43, 3.09, 2.95};
    private static final double[] WANDS = {1.05, 0.99, 0.84, 0.75, 0.72};
    private static final double[] MOLTEN = {1.20, 1.27, 1.19, 1.18, 1.23};
    private static final double[] MANA_BOOKS = {21.87, 19.71, 12.81, 10.47, 9.72};
    private static final double[] ULTIMATE_BOOKS = {0.03, 0.13, 0.16, 0.18, 0.22};
    private static final double TENTACLE_CHANCE = 10;

    private static final List<Entry> SHARDS = List.of(
            shard("Bezal", 6.76, 6.36, 5.38, 4.84, 4.63), shard("Magma Slug", 0, 5.30, 4.48, 4.03, 3.86),
            shard("Kada Knight", 0, 0, 3.64, 3.28, 3.14), shard("Wither Specter", 0, 0, 3.64, 3.28, 3.14),
            shard("Matcho", 0, 0, 3.64, 3.28, 3.14), shard("Lava Flame", 0, 0, 2.99, 2.69, 2.57),
            shard("Fire Eel", 0, 0, 0, 2.04, 1.95), shard("Flare", 0, 0, 0, 2.04, 1.95),
            shard("Barbarian Duke X", 0, 0, 0, 2.04, 1.95), shard("Hellwisp", 0, 0, 0, 1.67, 1.59),
            shard("XYZ", 0, 0, 0, 1.34, 1.29), shard("Taurus", 0, 0, 0, 0, 0.67), shard("Lord Jawbus", 0, 0, 0, 0, 0.51),
            shard("Cinderbat", 0, 0, 0, 0, 0.67), shard("Daemon", 0, 0, 0, 0, 0.51), shard("Moltenfish", 0, 0, 0, 0, 0.51),
            shard("Ananke", 0, 0, 0, 0, 0.05));
    /** The first slot: a piece of gear, or a shard. */
    private static final List<Entry> GEAR = gear();
    /** The second slot: a book, a bundle, or a shard. */
    private static final List<Entry> SECOND = second();

    private static final int[][] FREE_ESSENCE = {{1, 2}, {14, 18, 22}, {25, 30}, {100}, {200}};
    private static final int[] ESSENCE = {80, 200, 400, 800, 2_000};
    private static final int[] TEETH = {1, 1, 2, 2, 3};
    private static final double[] SECOND_KRAKEN_SHARD = {0, 0, 0, 25, 50};

    private static Entry shard(String name, double... chances) {
        return new Entry(Kind.SHARD, name, 1, chances);
    }

    private static Entry item(String id, int amount, double... chances) {
        return new Entry(Kind.ITEM, id, amount, chances);
    }

    private static List<Entry> gear() {
        List<Entry> entries = new ArrayList<>(SHARDS);
        SETS.forEach(set -> PIECES.forEach(piece -> entries.add(item(set + "_" + piece, 1, ARMOR))));
        Stream.of("RUNIC_STAFF", "HOLLOW_WAND").forEach(wand -> entries.add(item(wand, 1, WANDS)));
        Stream.of("NECKLACE", "CLOAK", "BELT", "BRACELET").forEach(piece -> entries.add(item("MOLTEN_" + piece, 1, MOLTEN)));
        entries.add(item("TENTACLE_DYE", 1, 0.001, 0.00125, 0.00167, 0.0025, 0.005));
        entries.add(item("BURNING_KUUDRA_CORE", 1, 0, 0, 0.12, 0.32, 0.51));
        entries.add(item("MANDRAA", 1, 0, 0, 0.96, 1.08, 1.23));
        entries.add(item("TORMENTOR", 1, 0, 0, 0, 0, 0.10));
        entries.add(item("HELLSTORM_STAFF", 1, 0, 0, 0, 0, 0.10));
        return List.copyOf(entries);
    }

    private static List<Entry> second() {
        double[][] shardChances = {
                {11.93, 10.75, 7.04, 5.71, 5.30}, {0, 8.96, 5.87, 4.76, 5.30}, {0, 0, 4.77, 3.87, 3.59}, {0, 0, 4.77, 3.87, 3.59},
                {0, 0, 4.77, 3.87, 3.59}, {0, 0, 3.91, 3.17, 2.95}, {0, 0, 0, 2.41, 2.24}, {0, 0, 0, 2.41, 2.24},
                {0, 0, 0, 2.41, 2.24}, {0, 0, 0, 1.97, 1.83}, {0, 0, 0, 1.59, 1.47}, {0, 0, 0, 0, 0.77}, {0, 0, 0, 0, 0.59},
                {0, 0, 0, 0, 0.77}, {0, 0, 0, 0, 0.59}, {0, 0, 0, 0, 0.59}, {0, 0, 0, 0, 0.06}};
        List<Entry> entries = new ArrayList<>();
        for (int index = 0; index < SHARDS.size(); index++) entries.add(shard(SHARDS.get(index).id(), shardChances[index]));
        entries.add(item("WHEEL_OF_FATE", 1, 0.53, 1.19, 1.25, 1.40, 1.65));
        Stream.of("FATAL_TEMPO", "INFERNO").forEach(book -> entries.add(new Entry(Kind.ULTIMATE_BOOK, book, 1, ULTIMATE_BOOKS)));
        Stream.of("VIVACIOUS_VITALITY", "HARDENED_VITALITY", "VAMPIRIC_VITALITY", "STRONG_VITALITY")
                .forEach(book -> entries.add(new Entry(Kind.MANA_BOOK, book, 1, MANA_BOOKS)));
        double[] small = {0, 0, 7.82, 6.35, 5.89};
        double[] medium = {0, 0, 0, 0.63, 0.59};
        double[] large = {0, 0, 0, 0, 0.06};
        entries.add(new Entry(Kind.ESSENCE, "CRIMSON", 500, small));
        entries.add(new Entry(Kind.ESSENCE, "CRIMSON", 2_500, medium));
        entries.add(new Entry(Kind.ESSENCE, "CRIMSON", 10_000, large));
        entries.add(item("KUUDRA_MANDIBLE", 1, 0, 0, 1.44, 1.41, 1.38));
        entries.add(item("KUUDRA_TEETH", 5, small));
        entries.add(item("KUUDRA_TEETH", 25, medium));
        entries.add(item("KUUDRA_TEETH", 100, large));
        entries.add(item("HEAVY_PEARL", 3, 0, 0, 0, 6.35, 5.89));
        entries.add(item("HEAVY_PEARL", 10, 0, 0, 0, 0, 0.59));
        return List.copyOf(entries);
    }

    public static List<Reward> rollFree(KuudraTier tier, Random random) {
        int[] amounts = FREE_ESSENCE[tier.ordinal()];
        return List.of(new Reward(Kind.ESSENCE, "CRIMSON", amounts[random.nextInt(amounts.length)], 0));
    }

    /** @param extraToothChance chance in percent for one more Kuudra Teeth, from the Kuudra's Box attribute */
    public static List<Reward> rollPaid(KuudraTier tier, double extraToothChance, Random random) {
        List<Reward> rewards = new ArrayList<>();
        rewards.add(roll(GEAR, tier, random));
        rewards.add(roll(SECOND, tier, random));
        int teeth = TEETH[tier.ordinal()] + (random.nextDouble() * 100 < extraToothChance ? 1 : 0);
        rewards.add(new Reward(Kind.ITEM, "KUUDRA_TEETH", teeth, 0));
        rewards.add(new Reward(Kind.ESSENCE, "CRIMSON", ESSENCE[tier.ordinal()], 0));
        rewards.add(new Reward(Kind.SHARD, "Kraken", random.nextDouble() * 100 < SECOND_KRAKEN_SHARD[tier.ordinal()] ? 2 : 1, 0));
        if (random.nextDouble() * 100 < TENTACLE_CHANCE) rewards.add(new Reward(Kind.ITEM, "KUUDRA_TENTACLE", 1, 0));
        return List.copyOf(rewards);
    }

    /** The Wheel of Fate replaces a shard by one of a higher rarity, if the tier has any. */
    public static @Nullable Reward rerollShard(Reward shard, KuudraTier tier, Random random) {
        AttributeDefinition current = shard.shard();
        if (current == null) return null;
        List<Entry> better = SHARDS.stream()
                .filter(entry -> entry.chances()[tier.ordinal()] > 0)
                .filter(entry -> AttributeRegistry.findByShard(entry.id())
                        .filter(definition -> definition.rarity().compareTo(current.rarity()) > 0).isPresent())
                .toList();
        return better.isEmpty() ? null : roll(better, tier, random);
    }

    private static Reward roll(List<Entry> table, KuudraTier tier, Random random) {
        List<Entry> possible = table.stream()
                .filter(entry -> entry.chances()[tier.ordinal()] > 0 && entry.reward(tier).exists()).toList();
        double rolled = random.nextDouble() * possible.stream().mapToDouble(entry -> entry.chances()[tier.ordinal()]).sum();
        for (Entry entry : possible) {
            rolled -= entry.chances()[tier.ordinal()];
            if (rolled < 0) return entry.reward(tier);
        }
        return possible.getLast().reward(tier);
    }

    /** The name of an item as configured, in the color of its rarity. */
    static Text itemName(ItemType type) {
        return Text.of("<color:{}>{}", type.rarity.getColor(), new SkyBlockItem(type).getDisplayName());
    }

    enum Kind {
        ITEM, ESSENCE, SHARD, MANA_BOOK, ULTIMATE_BOOK
    }

    private record Entry(Kind kind, String id, int amount, double... chances) {
        private Reward reward(KuudraTier tier) {
            return new Reward(kind, id, amount, kind == Kind.MANA_BOOK ? tier.number() : 1);
        }
    }

    public record Reward(Kind kind, String id, int amount, int level) {
        /** Enchantments which the project does not have yet cannot be rolled. */
        boolean exists() {
            return !isBook() || enchantment() != null;
        }

        private boolean isBook() {
            return kind == Kind.MANA_BOOK || kind == Kind.ULTIMATE_BOOK;
        }

        private @Nullable EnchantmentType enchantment() {
            return Arrays.stream(EnchantmentType.values()).filter(type -> type.name().equals(id)).findFirst().orElse(null);
        }

        public @Nullable AttributeDefinition shard() {
            return kind == Kind.SHARD ? AttributeRegistry.findByShard(id).orElseThrow() : null;
        }

        /** The item of the reward, null for essence and shards. */
        public @Nullable SkyBlockItem item() {
            if (kind == Kind.ITEM) return new SkyBlockItem(ItemType.valueOf(id), amount);
            if (!isBook()) return null;
            SkyBlockItem book = new SkyBlockItem(ItemType.ENCHANTED_BOOK);
            book.getAttributeHandler().addEnchantment(new SkyBlockEnchantment(enchantment(), level));
            return book;
        }

        public Text text() {
            return switch (kind) {
                case ESSENCE -> Text.of("<d>Crimson Essence <8>x{}", StringUtility.commaify(amount));
                case SHARD -> Text.of("<color:{}>{} Shard <8>x{}",
                        Rarity.valueOf(shard().rarity().name()).getColor(), id, amount);
                case MANA_BOOK, ULTIMATE_BOOK -> Text.of("<f>Enchanted Book (<9>{} {}<f>)",
                        StringUtility.toNormalCase(id), StringUtility.getAsRomanNumeral(level));
                case ITEM -> {
                    Text name = itemName(ItemType.valueOf(id));
                    yield amount == 1 ? name : Text.of("{} <8>x{}", name, amount);
                }
            };
        }
    }
}
