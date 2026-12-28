package net.swofty.type.skyblockgeneric.seasonal.gift;

import lombok.AllArgsConstructor;
import lombok.Getter;
import net.kyori.adventure.key.Key;
import net.swofty.commons.loot.LootEntry;
import net.swofty.commons.loot.LootPool;
import net.swofty.commons.loot.LootTable;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.item.Rarity;
import net.swofty.commons.skyblock.item.attribute.attributes.ItemAttributePotionData.PotionData;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentType;
import net.swofty.type.skyblockgeneric.enchantment.SkyBlockEnchantment;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.potion.BrewingRecipes;
import net.swofty.type.skyblockgeneric.potion.PotionEffectType;
import net.swofty.type.skyblockgeneric.seasonal.SeasonalReward;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * The item chances are Hypixel's. What is left of them are coins and Skill XP, whose split is not published, nor is
 * which gift holds which of the known amounts and how many North Stars it brings.
 */
@Getter
@AllArgsConstructor
public enum GiftType {
    WHITE(ItemType.WHITE_GIFT, 1, 78.088, List.of(
            coins(Tier.COMMON, 5_000), experience(500),
            snowSuit(ItemType.SNOW_SUIT_HELMET, 0.029), snowSuit(ItemType.SNOW_SUIT_CHESTPLATE, 0.044),
            snowSuit(ItemType.SNOW_SUIT_LEGGINGS, 0.044), snowSuit(ItemType.SNOW_SUIT_BOOTS, 0.029),
            scavenger(0.371), snowMinion(0.446), potion(2, 3.718), potion(1, 7.436))),
    GREEN(ItemType.GREEN_GIFT, 4, 76.842, List.of(
            coins(Tier.RARE, 20_000), experience(2_000), goldGift(0.03),
            snowSuit(ItemType.SNOW_SUIT_HELMET, 0.06), snowSuit(ItemType.SNOW_SUIT_CHESTPLATE, 0.09),
            snowSuit(ItemType.SNOW_SUIT_LEGGINGS, 0.09), snowSuit(ItemType.SNOW_SUIT_BOOTS, 0.06),
            scavenger(0.453), snowMinion(0.756), potion(1, 1.89), potion(3, 1.89), potion(2, 7.56))),
    RED(ItemType.RED_GIFT, 5, 59.0885, List.of(
            coins(Tier.SWEET, 100_000), experience(10_000), goldGift(0.125),
            new Entry(Tier.SANTA, new SeasonalReward.Item(GiftType::snowmanPet), 0.025),
            snowSuit(ItemType.SNOW_SUIT_HELMET, 0.627), snowSuit(ItemType.SNOW_SUIT_CHESTPLATE, 0.627),
            snowSuit(ItemType.SNOW_SUIT_LEGGINGS, 0.627), snowSuit(ItemType.SNOW_SUIT_BOOTS, 0.627),
            scavenger(1.003), snowMinion(1.63), potion(3, 12.54), potion(2, 3.135)));

    private static final double SHARED_REMAINDER = -1;
    private static final List<PotionEffectType> XP_BOOSTS = List.of(PotionEffectType.ALCHEMY_XP_BOOST,
            PotionEffectType.MINING_XP_BOOST, PotionEffectType.COMBAT_XP_BOOST, PotionEffectType.ENCHANTING_XP_BOOST,
            PotionEffectType.FARMING_XP_BOOST, PotionEffectType.FORAGING_XP_BOOST, PotionEffectType.FISHING_XP_BOOST);

    private final ItemType item;
    private final int northStars;
    private final double coinsAndExperienceChance;
    private final List<Entry> entries;

    public static @Nullable GiftType of(@Nullable ItemType item) {
        return Arrays.stream(values()).filter(gift -> gift.item == item).findFirst().orElse(null);
    }

    Entry roll() {
        List<LootEntry<Void, Entry>> loot = new ArrayList<>();
        for (int i = 0; i < entries.size(); i++) {
            Entry entry = entries.get(i);
            double weight = entry.weight() == SHARED_REMAINDER ? coinsAndExperienceChance / 2 : entry.weight();
            loot.add(new LootEntry<>(Key.key("skyblock", "gift/" + i), entry, weight));
        }
        Key key = Key.key("skyblock", "gift");
        return new LootTable<Void, Entry>(key, List.of(new LootPool<>(key, LootPool.Mode.WEIGHTED, loot)))
                .roll(null).getFirst().value();
    }

    private static Entry coins(Tier tier, int amount) {
        return new Entry(tier, new SeasonalReward.Coins(amount), SHARED_REMAINDER);
    }

    private static Entry experience(int amount) {
        return new Entry(Tier.COMMON, new SeasonalReward.SkillExperience(amount), SHARED_REMAINDER);
    }

    private static Entry snowSuit(ItemType piece, double chance) {
        return new Entry(Tier.SWEET, SeasonalReward.item(piece, 1), chance);
    }

    private static Entry snowMinion(double chance) {
        return new Entry(Tier.SWEET, SeasonalReward.item(ItemType.SNOW_MINION, 1), chance);
    }

    private static Entry goldGift(double chance) {
        return new Entry(Tier.SANTA, SeasonalReward.item(ItemType.GOLD_GIFT, 1), chance);
    }

    private static Entry scavenger(double chance) {
        return new Entry(Tier.RARE, new SeasonalReward.Item(
                () -> new SkyBlockEnchantment(EnchantmentType.SCAVENGER, 4).asBook()), chance);
    }

    private static Entry potion(int level, double chance) {
        return new Entry(Tier.RARE, new SeasonalReward.Item(() -> experienceBoost(level)), chance);
    }

    private static SkyBlockItem experienceBoost(int level) {
        PotionEffectType effect = XP_BOOSTS.get(ThreadLocalRandom.current().nextInt(XP_BOOSTS.size()));
        SkyBlockItem potion = new SkyBlockItem(ItemType.WATER_BOTTLE);
        potion.getAttributeHandler().setPotionData(new PotionData(effect.name(), level, effect.getBaseSecondsDuration()));
        potion.getAttributeHandler().setRarity(BrewingRecipes.rarity(level));
        return potion;
    }

    private static SkyBlockItem snowmanPet() {
        SkyBlockItem pet = new SkyBlockItem(ItemType.SNOWMAN_PET);
        pet.getAttributeHandler().setRarity(Rarity.LEGENDARY);
        return pet;
    }

    record Entry(Tier tier, SeasonalReward reward, double weight) {
    }

    @Getter
    @AllArgsConstructor
    enum Tier {
        COMMON("<f><l>COMMON!</l>"),
        RARE("<9><l>RARE!</l>"),
        SWEET("<e><l>SWEET!</l>"),
        SANTA("<c><l>SANTA TIER!</l>");

        private final String markup;
    }
}
