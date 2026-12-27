package net.swofty.type.skyblockgeneric.slayer;

import java.util.Map;
import net.swofty.commons.StringUtility;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.text.Text;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentType;
import net.swofty.type.skyblockgeneric.enchantment.SkyBlockEnchantment;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.loottable.BossDropRarity;
import org.jetbrains.annotations.Nullable;

/** One entry of a slayer boss's drop table; the guaranteed token is part of {@link SlayerTierDefinition}. */
public record SlayerDrop(
    ItemType item,
    @Nullable EnchantmentType enchantment,
    int enchantmentLevel,
    int requiredLevel,
    int fixedMeterXp,
    Map<SlayerTier, Roll> rolls
) {
    /** RNG Meter XP for a drop is this divided by its chance in percent, e.g. 0.1 % needs 500,000 XP. */
    private static final double METER_XP_FACTOR = 50_000D;

    public record Roll(int minimum, int maximum, double chancePercent) {
    }

    public String id() {
        return enchantment == null ? item.name() : item.name() + ":" + enchantment.name() + ":" + enchantmentLevel;
    }

    public SkyBlockItem createItem(int amount) {
        SkyBlockItem stack = new SkyBlockItem(item, amount);
        if (enchantment != null) {
            stack.getAttributeHandler().addEnchantment(new SkyBlockEnchantment(enchantment, enchantmentLevel));
        }
        return stack;
    }

    public Text displayName() {
        if (enchantment != null) {
            return Text.of("<f>{} {}", enchantment.getName(), StringUtility.getAsRomanNumeral(enchantmentLevel));
        }
        return Text.of("<color:{}>{}", item.rarity.getColor().asHexString(), item.getDisplayName());
    }

    public SlayerTier minimumTier() {
        return rolls.keySet().stream().min(Enum::compareTo).orElseThrow();
    }

    /** The best chance over the tiers up to {@code highestTier}, or the first tier's while none is reached. */
    public double bestChance(SlayerTier highestTier) {
        return rolls.entrySet().stream()
            .filter(entry -> entry.getKey().compareTo(highestTier) <= 0)
            .mapToDouble(entry -> entry.getValue().chancePercent())
            .max()
            .orElseGet(() -> rolls.get(minimumTier()).chancePercent());
    }

    public double meterXp(SlayerTier highestTier) {
        return fixedMeterXp > 0 ? fixedMeterXp : Math.floor(METER_XP_FACTOR / bestChance(highestTier));
    }

    /** The odds names Hypixel's RNG Meter menu shows for these chances. */
    public static BossDropRarity rarity(double chancePercent) {
        if (chancePercent >= 100) return BossDropRarity.GUARANTEED;
        if (chancePercent >= 20) return BossDropRarity.OCCASIONAL;
        if (chancePercent >= 3) return BossDropRarity.RARE;
        if (chancePercent >= 1) return BossDropRarity.EXTRAORDINARY;
        if (chancePercent >= 0.03) return BossDropRarity.PRAY_RNGESUS;
        return BossDropRarity.RNGESUS_INCARNATE;
    }
}
