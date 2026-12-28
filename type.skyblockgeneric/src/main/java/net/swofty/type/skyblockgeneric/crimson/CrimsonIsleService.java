package net.swofty.type.skyblockgeneric.crimson;

import lombok.experimental.UtilityClass;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.text.Text;
import net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointCrimsonIsle;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointCrimsonIsle.CrimsonIsleData;
import net.swofty.type.skyblockgeneric.entity.mob.MobRegistry;
import net.swofty.type.skyblockgeneric.levels.SkyBlockLevelCause;
import net.swofty.type.skyblockgeneric.skill.SkillCategories;
import net.swofty.type.skyblockgeneric.community.BoosterCookies;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.Nullable;

import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Predicate;

@UtilityClass
public class CrimsonIsleService {
    private static final int DAILY_MINIBOSS_REPUTATION = 20;
    private static final int FACTION_MEMBER_KILL_REPUTATION = -5;

    public static CrimsonIsleData getData(SkyBlockPlayer player) {
        return datapoint(player).getValue();
    }

    public static void save(SkyBlockPlayer player, CrimsonIsleData data) {
        datapoint(player).setValue(data);
    }

    private static DatapointCrimsonIsle datapoint(SkyBlockPlayer player) {
        return player.getSkyblockDataHandler().get(SkyBlockDataHandler.Data.CRIMSON_ISLE, DatapointCrimsonIsle.class);
    }

    public static int getAvailablePearls(SkyBlockPlayer player) {
        return getData(player).getAvailablePearls(LocalDate.now(ZoneOffset.UTC).toEpochDay());
    }

    /** Matriarch's Perfume makes the Matriarch produce another batch of Heavy Pearls. */
    public static boolean applyPerfume(SkyBlockPlayer player) {
        if (getAvailablePearls(player) > 0) {
            player.sendMessage("<c>There are pearls left in the matriarch!");
            player.sendMessage("<c>Applying the perfume like this could confuse the beast and cause her to implode.");
            return false;
        }
        CrimsonIsleData data = getData(player);
        if (data.getPerfumesUsed() >= CrimsonIsleData.DAILY_PERFUMES) {
            player.sendMessage("<c>You've already used perfume 4 times in the last 24 hours!");
            player.sendMessage("<c>You have to wait, otherwise the smell might stick to you forever!");
            return false;
        }
        data.applyPerfume();
        save(player, data);
        player.playSuccessSound();
        return true;
    }

    public static void joinFaction(SkyBlockPlayer player, CrimsonFaction faction) {
        CrimsonIsleData data = getData(player);
        data.join(faction);
        save(player, data);
        refreshDaily(player);
        player.playSuccessSound();
        player.sendMessage("<a>You joined the " + faction.getColor() + "{} Faction<a>!", faction.getDisplayName());
    }

    public static List<FactionQuest> refreshDaily(SkyBlockPlayer player) {
        CrimsonIsleData data = getData(player);
        synchronized (data) {
            boolean newDay = data.startDay(LocalDate.now(ZoneOffset.UTC).toEpochDay());
            CrimsonFaction faction = data.getFaction();
            boolean generate = faction != null && data.getQuests().isEmpty();
            if (generate) {
                data.getQuests().addAll(FactionQuestPool.generate(faction, data.getTier(faction),
                        CrimsonIsleService::minibossExists, ThreadLocalRandom.current()));
            }
            if (newDay || generate) save(player, data);
            return List.copyOf(data.getQuests());
        }
    }

    private static boolean minibossExists(String name) {
        return MobRegistry.REGISTERED_MOBS.stream()
                .anyMatch(mob -> name.equalsIgnoreCase(mob.getMobCache().getDisplayName()));
    }

    public static void changeReputation(SkyBlockPlayer player, CrimsonFaction faction, int amount) {
        CrimsonIsleData data = getData(player);
        ReputationTier previousTier = data.getTier(faction);
        int changed = data.changeReputation(faction, amount);
        if (changed == 0) return;
        save(player, data);

        player.sendMessage("{}{:,} " + faction.getColor() + "{} Reputation",
                Text.of(changed > 0 ? "<a>+" : "<c>-"), Math.abs(changed), faction.getDisplayName());

        ReputationTier tier = data.getTier(faction);
        if (tier.compareTo(previousTier) <= 0) return;
        player.sendMessage("<a>You are now <e>{} <a>with the " + faction.getColor() + "{} Faction<a>!",
                tier.getDisplayName(), faction.getDisplayName());
        for (ReputationTier reached : ReputationTier.values()) {
            if (reached == ReputationTier.NEUTRAL || reached.compareTo(tier) > 0) continue;
            player.getSkyBlockExperience().addExperience(SkyBlockLevelCause.getCause("crimson-reputation-" + reached.name()));
        }
    }

    public static void onMobKilled(SkyBlockPlayer player, String mobName) {
        CrimsonIsleData data = getData(player);
        switch (mobName) {
            case "Fire Mage" -> changeReputation(player, CrimsonFaction.MAGE, FACTION_MEMBER_KILL_REPUTATION);
            case "Barbarian" -> changeReputation(player, CrimsonFaction.BARBARIAN, FACTION_MEMBER_KILL_REPUTATION);
            default -> FactionQuestPool.MINIBOSSES.stream()
                    .filter(mobName::equalsIgnoreCase)
                    .findFirst()
                    .ifPresent(miniboss -> onMinibossKilled(player, data, miniboss));
        }
    }

    private static void onMinibossKilled(SkyBlockPlayer player, CrimsonIsleData data, String miniboss) {
        if (data.getFaction() == null) return;
        refreshDaily(player);
        progress(player, FactionQuestCategory.MINIBOSS, quest -> quest.getTarget().equals(miniboss), 1);
        if (data.getMinibossesToday().add(miniboss)) {
            save(player, data);
            changeReputation(player, data.getFaction(), DAILY_MINIBOSS_REPUTATION);
        }
    }

    public static void onTrophyFishCaught(SkyBlockPlayer player, String fishId) {
        progress(player, FactionQuestCategory.FISHING, quest -> quest.getTarget().equals(fishId), 1);
    }

    public static void onDojoCompleted(SkyBlockPlayer player, DojoTest test, int points) {
        progress(player, FactionQuestCategory.DOJO, quest -> quest.getTarget().equals(test.name())
                && points >= DojoRank.of(quest.getRank()).getRequiredPoints(), 1);
    }

    public static void onHostageRescued(SkyBlockPlayer player) {
        progress(player, FactionQuestCategory.RESCUE, _ -> true, 1);
    }

    public static @Nullable FactionQuest getActiveRescue(SkyBlockPlayer player) {
        return refreshDaily(player).stream()
                .filter(quest -> quest.getCategory() == FactionQuestCategory.RESCUE && !quest.isComplete())
                .findFirst().orElse(null);
    }

    private static void progress(SkyBlockPlayer player, FactionQuestCategory category,
                                 Predicate<FactionQuest> matches, int amount) {
        CrimsonIsleData data = getData(player);
        for (FactionQuest quest : refreshDaily(player)) {
            if (quest.getCategory() != category || quest.isComplete() || !matches.test(quest)) continue;
            quest.setProgress(Math.min(quest.getAmount(), quest.getProgress() + amount));
            save(player, data);
            if (quest.isComplete()) {
                player.sendMessage("<a>You completed your {} quest! Visit the Town Board to claim the rewards.",
                        category.getChatName());
            }
        }
    }

    public static boolean deliverFetchItems(SkyBlockPlayer player, FactionQuest quest) {
        ItemType item = ItemType.get(quest.getTarget());
        if (quest.getCategory() != FactionQuestCategory.FETCH || quest.isComplete() || item == null) return false;
        if (player.getAmountInInventory(item) < quest.getAmount()) return false;
        if (player.takeItem(item, quest.getAmount()) == null) return false;
        quest.setProgress(quest.getAmount());
        save(player, getData(player));
        return true;
    }

    public static boolean claim(SkyBlockPlayer player, FactionQuest quest) {
        CrimsonIsleData data = getData(player);
        if (!refreshDaily(player).contains(quest) || !quest.isComplete() || quest.isClaimed()) return false;
        quest.setClaimed(true);
        save(player, data);

        FactionQuestRank rank = quest.getRank();
        changeReputation(player, data.getFaction(), rank.getReputation());
        player.getSkills().increase(player, SkillCategories.COMBAT, (double) rank.getCombatXP());
        BoosterCookies.earn(player, rank.getBits());

        List<FactionQuestPool.ItemReward> rewards = FactionQuestPool.itemRewards(quest.getCategory(), rank);
        if (!rewards.isEmpty()) {
            FactionQuestPool.ItemReward reward = rewards.get(ThreadLocalRandom.current().nextInt(rewards.size()));
            player.addAndUpdateItem(ItemType.get(reward.itemId()), reward.amount());
        }
        player.playSuccessSound();
        return true;
    }
}
