package net.swofty.type.skyblockgeneric.slayer;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.swofty.commons.StringUtility;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointSlayer;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.crafting.SkyBlockRecipe;
import net.swofty.type.skyblockgeneric.levels.SkyBlockLevelCause;
import net.swofty.type.skyblockgeneric.levels.abstr.SkyBlockLevelCauseAbstr;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.Nullable;

/** What slayer levels and first kills are worth: stats, items, SkyBlock XP, recipes and the bonus rewards. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class SlayerRewards {
    public static final int AUTO_SLAYER_LEVEL = 6;
    public static final int BONUS_TOKENS_LEVEL = 6;
    public static final int BONUS_TOKENS = 3;
    public static final int CHEAPER_SLAYERS_LEVEL = 7;
    private static final double CHEAPER_SLAYERS_FACTOR = 0.96D;

    public static int level(DatapointSlayer.SlayerData data, SlayerType type) {
        SlayerDefinition definition = SlayerRegistry.get(type);
        return definition == null ? 0 : definition.levelForXp(data.progress(type).getXp());
    }

    /** The level reached on all of the first three bosses, which the bonus rewards go by. */
    public static int bonusLevel(DatapointSlayer.SlayerData data) {
        return Stream.of(SlayerType.REVENANT_HORROR, SlayerType.TARANTULA_BROODFATHER, SlayerType.SVEN_PACKMASTER)
            .mapToInt(type -> level(data, type))
            .min()
            .orElse(0);
    }

    public static int questCost(DatapointSlayer.SlayerData data, SlayerTierDefinition tier, boolean halfPrice) {
        double cost = halfPrice ? tier.cost() / 2D : tier.cost();
        if (bonusLevel(data) >= CHEAPER_SLAYERS_LEVEL) {
            cost *= CHEAPER_SLAYERS_FACTOR;
        }
        return (int) Math.round(cost);
    }

    public static ItemStatistics statistics(DatapointSlayer.SlayerData data) {
        ItemStatistics.Builder builder = ItemStatistics.builder();
        double[] totals = new double[ItemStatistic.values().length];
        for (SlayerDefinition definition : SlayerRegistry.all()) {
            DatapointSlayer.SlayerProgress progress = data.getProgress().get(definition.type());
            if (progress == null) {
                continue;
            }
            for (SlayerLevelReward reward : definition.levels()) {
                if (progress.getXp() >= reward.requiredXp()) {
                    reward.statistics().forEach((statistic, amount) -> totals[statistic.ordinal()] += amount);
                }
            }
        }
        totals[ItemStatistic.COMBAT_WISDOM.ordinal()] += combatWisdom(data);
        for (ItemStatistic statistic : ItemStatistic.values()) {
            if (totals[statistic.ordinal()] != 0) {
                builder.withBase(statistic, totals[statistic.ordinal()]);
            }
        }
        return builder.build();
    }

    /** The Global Combat Wisdom Buff: each boss tier slain once counts for good. */
    public static int combatWisdom(DatapointSlayer.SlayerData data) {
        return data.getProgress().values().stream()
            .flatMap(progress -> progress.getCompletions().entrySet().stream())
            .filter(completion -> completion.getValue() > 0)
            .mapToInt(completion -> completion.getKey().combatWisdom())
            .sum();
    }

    public static @Nullable SlayerTier highestTier(DatapointSlayer.SlayerData data, SlayerType type) {
        return data.progress(type).getCompletions().entrySet().stream()
            .filter(completion -> completion.getValue() > 0)
            .map(Map.Entry::getKey)
            .max(Comparator.naturalOrder())
            .orElse(null);
    }

    /** Hands out what levels reached since the last call are worth. */
    static void grantLevels(SkyBlockPlayer player, SlayerDefinition definition, DatapointSlayer.SlayerProgress progress) {
        int level = definition.levelForXp(progress.getXp());
        List<SlayerLevelReward> reached = definition.levels().stream()
            .filter(reward -> reward.level() > progress.getRewardedLevel() && reward.level() <= level)
            .toList();
        progress.setRewardedLevel(Math.max(progress.getRewardedLevel(), level));
        for (SlayerLevelReward reward : reached) {
            player.sendMessage("   <a><l>LVL UP! <5>➜ <e>{} Slayer LVL {}",
                definition.type().categoryName(), reward.level());
            for (ItemType item : reward.items()) {
                player.addAndUpdateItem(new SkyBlockItem(item));
            }
            SkyBlockLevelCauseAbstr cause = SkyBlockLevelCause.getSlayerCause(definition.type(), reward.level());
            if (cause != null) {
                player.getSkyBlockExperience().addExperience(cause);
            }
        }
    }

    public static SkyBlockRecipe.CraftingResult canCraft(SkyBlockPlayer player, ItemType item) {
        SlayerRegistry.RecipeUnlock unlock = SlayerRegistry.recipeUnlock(item);
        if (unlock == null || level(player.getSlayerData(), unlock.type()) >= unlock.level()) {
            return new SkyBlockRecipe.CraftingResult(true, null);
        }
        return new SkyBlockRecipe.CraftingResult(false, new String[]{
            "<c>Requires " + unlock.type().categoryName() + " Slayer LVL " + unlock.level() + "!"});
    }

    /** What is missing to start, or to hit someone else's, {@code tier} of a boss; null when nothing is. */
    public static @Nullable String missingRequirement(DatapointSlayer.SlayerData data, int combatLevel,
                                            SlayerDefinition definition, SlayerTier tier) {
        SlayerUnlockRequirement unlock = definition.unlockRequirement().orElse(null);
        if (unlock != null && data.progress(unlock.type()).completions(unlock.tier()) <= 0) {
            return "Slay " + unlock.type().displayName() + " " + unlock.tier().numeral() + "!";
        }
        if (tier == SlayerTier.I) {
            return null;
        }
        if (combatLevel < tier.requiredCombatLevel()) {
            return "Requires Combat Level " + StringUtility.getAsRomanNumeral(tier.requiredCombatLevel()) + "!";
        }
        if (tier == SlayerTier.V && level(data, definition.type()) < 7) {
            return "Requires " + definition.type().categoryName() + " Slayer LVL 7!";
        }
        SlayerTier previous = SlayerTier.values()[tier.ordinal() - 1];
        if (data.progress(definition.type()).completions(previous) <= 0) {
            return "Slay " + definition.type().displayName() + " " + previous.numeral() + "!";
        }
        return null;
    }
}
