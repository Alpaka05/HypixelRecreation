package net.swofty.type.skyblockgeneric.slayer;

import java.util.List;
import java.util.Locale;
import java.util.Objects;
import net.kyori.adventure.key.Key;
import net.swofty.commons.text.Text;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointSlayer;
import net.swofty.type.skyblockgeneric.loottable.BossDropRarity;
import net.swofty.type.skyblockgeneric.rngmeter.RNGMeterDefinition;
import net.swofty.type.skyblockgeneric.rngmeter.RNGMeterLoot;
import net.swofty.type.skyblockgeneric.rngmeter.RNGMeterReward;
import net.swofty.type.skyblockgeneric.rngmeter.RNGMeterType;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

/** One boss's RNG Meter. The XP a drop needs goes by the best tier the player has beaten, so it is per player. */
public record SlayerRNGMeter(SlayerType slayer, List<Reward> rewards) implements RNGMeterDefinition {

    public static SlayerRNGMeter of(SlayerDefinition definition, DatapointSlayer.SlayerData data) {
        SlayerTier highestTier = Objects.requireNonNullElse(
            SlayerRewards.highestTier(data, definition.type()), SlayerTier.I);
        return new SlayerRNGMeter(definition.type(), definition.drops().stream()
            .map(drop -> new Reward(definition.type(), drop, highestTier))
            .toList());
    }

    public static boolean unlocked(DatapointSlayer.SlayerData data, SlayerType type) {
        SlayerTier highestTier = SlayerRewards.highestTier(data, type);
        return highestTier != null && fills(highestTier);
    }

    public static boolean fills(SlayerTier tier) {
        return tier.number() >= 3;
    }

    @Override
    public RNGMeterType type() {
        return RNGMeterType.SLAYER;
    }

    @Override
    public String id() {
        return "SLAYER_" + slayer.name();
    }

    @Override
    public Text displayName() {
        return Text.literal(slayer.displayName());
    }

    @Override
    public Text progressName() {
        return Text.literal(slayer.categoryName() + " Slayer XP");
    }

    @Override
    public Text rewardProgressName() {
        return Text.literal("Slayer XP");
    }

    @Override
    public RNGMeterReward defaultReward() {
        return rewards.getFirst();
    }

    @Override
    public boolean keepsSelectionAfterDrop() {
        return true;
    }

    public record Reward(SlayerType slayer, SlayerDrop drop, SlayerTier highestTier) implements RNGMeterReward {
        @Override
        public String id() {
            return drop.id();
        }

        @Override
        public Text displayName() {
            return drop.displayName();
        }

        @Override
        public double requiredXp() {
            return drop.meterXp(highestTier);
        }

        @Override
        public void give(SkyBlockPlayer player) {
            player.addAndUpdateItem(drop.createItem(1));
        }

        @Override
        public RNGMeterLoot loot() {
            double chance = drop.bestChance(highestTier);
            BossDropRarity rarity = SlayerDrop.rarity(chance);
            return new RNGMeterLoot(Key.key("skyblock",
                "slayer/" + slayer.name().toLowerCase(Locale.ROOT) + "/" + drop.item().name().toLowerCase(Locale.ROOT)),
                rarity, chance, rarity.announcement());
        }
    }
}
