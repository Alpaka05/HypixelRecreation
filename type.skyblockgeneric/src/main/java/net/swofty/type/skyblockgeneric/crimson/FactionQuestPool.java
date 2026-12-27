package net.swofty.type.skyblockgeneric.crimson;

import lombok.experimental.UtilityClass;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.skyblockgeneric.fishing.registry.FishingRegistry;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Predicate;
import java.util.random.RandomGenerator;

import static net.swofty.type.skyblockgeneric.crimson.FactionQuestRank.*;

@UtilityClass
public class FactionQuestPool {
    public static final String RESCUE_TARGET = "Rescue Mission";
    public static final List<String> MINIBOSSES = List.of(
            "Bladesoul", "Mage Outlaw", "Barbarian Duke X", "Ashfang", "Magma Boss");

    public record Objective(FactionQuestRank rank, String target, int amount) {
    }

    public record ItemReward(String itemId, int amount) {
    }

    private static final List<Objective> FISHING = List.of(
            new Objective(D, "SULPHUR_SKITTER", 2), new Objective(D, "BLOBFISH", 2),
            new Objective(D, "GUSHER", 1), new Objective(D, "STEAMING_HOT_FLOUNDER", 1),
            new Objective(C, "GUSHER", 2), new Objective(C, "STEAMING_HOT_FLOUNDER", 2),
            new Objective(C, "SLUGFISH", 1), new Objective(C, "FLYFISH", 1),
            new Objective(B, "LAVAHORSE", 1), new Objective(B, "MANA_RAY", 1),
            new Objective(B, "VOLCANIC_STONEFISH", 1),
            new Objective(A, "VOLCANIC_STONEFISH", 2), new Objective(A, "SKELETON_FISH", 1),
            new Objective(A, "MOLDFIN", 1),
            new Objective(S, "SOUL_FISH", 1), new Objective(S, "GOLDEN_FISH", 1));

    private static final List<Objective> FETCH = List.of(
            new Objective(D, "MAGMAG", 10), new Objective(D, "SPECTRE_DUST", 10),
            new Objective(D, "DIGESTED_MUSHROOMS", 10), new Objective(D, "KADA_LEAD", 10),
            new Objective(D, "WITHER_SOUL", 10), new Objective(D, "BURNING_EYE", 10),
            new Objective(D, "SULPHUR", 32), new Objective(D, "GUNPOWDER", 32),
            new Objective(D, "MYCELIUM", 64), new Objective(D, "RED_SAND", 64),
            new Objective(C, "MAGMAG", 20), new Objective(C, "SPECTRE_DUST", 20),
            new Objective(C, "DIGESTED_MUSHROOMS", 20), new Objective(C, "KADA_LEAD", 20),
            new Objective(C, "WITHER_SOUL", 20), new Objective(C, "BURNING_EYE", 20),
            new Objective(C, "SULPHUR", 64), new Objective(C, "GUNPOWDER", 64),
            new Objective(C, "MYCELIUM", 128), new Objective(C, "RED_SAND", 128),
            new Objective(B, "MUTATED_BLAZE_ASHES", 5), new Objective(B, "TENTACLE_MEAT", 10),
            new Objective(B, "GAZING_PEARL", 3), new Objective(B, "MYCELIUM", 256),
            new Objective(B, "RED_SAND", 256),
            new Objective(A, "MUTATED_BLAZE_ASHES", 10), new Objective(A, "TENTACLE_MEAT", 25),
            new Objective(A, "GAZING_PEARL", 6), new Objective(A, "MYCELIUM", 512),
            new Objective(A, "RED_SAND", 512),
            new Objective(S, "CORRUPTED_FRAGMENT", 10), new Objective(S, "MYCELIUM", 1_024),
            new Objective(S, "RED_SAND", 1_024));

    public static List<FactionQuest> generate(CrimsonFaction faction, ReputationTier tier,
                                              Predicate<String> minibossExists, RandomGenerator random) {
        List<FactionQuestRank> ranks = new ArrayList<>(tier.getDailyQuestRanks());
        Collections.shuffle(ranks, random);

        List<FactionQuest> quests = new ArrayList<>();
        FactionQuestCategory[] categories = FactionQuestCategory.values();
        for (int index = 0; index < categories.length; index++) {
            FactionQuestRank rank = ranks.get(index);
            FactionQuestCategory category = categories[index];
            List<Objective> objectives = objectives(category, rank, minibossExists);
            if (objectives.isEmpty()) {
                category = FactionQuestCategory.FETCH;
                objectives = objectives(category, rank, minibossExists);
            }
            List<Objective> unused = objectives.stream()
                    .filter(objective -> quests.stream().noneMatch(quest -> quest.getTarget().equals(objective.target())))
                    .toList();
            List<Objective> candidates = unused.isEmpty() ? objectives : unused;
            Objective objective = candidates.get(random.nextInt(candidates.size()));
            quests.add(new FactionQuest(category, rank, faction, objective.target(), objective.amount()));
        }
        return quests;
    }

    private static List<Objective> objectives(FactionQuestCategory category, FactionQuestRank rank,
                                              Predicate<String> minibossExists) {
        return switch (category) {
            case FISHING -> FISHING.stream()
                    .filter(objective -> objective.rank() == rank)
                    .filter(objective -> FishingRegistry.getTrophyFish(objective.target()) != null)
                    .toList();
            case FETCH -> FETCH.stream()
                    .filter(objective -> objective.rank() == rank)
                    .filter(objective -> ItemType.get(objective.target()) != null)
                    .toList();
            case RESCUE -> List.of(new Objective(rank, RESCUE_TARGET, 1));
            case MINIBOSS -> MINIBOSSES.stream()
                    .filter(minibossExists)
                    .map(boss -> new Objective(rank, boss, minibossKills(rank)))
                    .toList();
            case DOJO -> List.of(DojoTest.values()).stream()
                    .map(test -> new Objective(rank, test.name(), 1))
                    .toList();
        };
    }

    private static int minibossKills(FactionQuestRank rank) {
        return switch (rank) {
            case D, C -> 1;
            case B, A -> 2;
            case S -> 3;
        };
    }

    public static List<ItemReward> itemRewards(FactionQuestCategory category, FactionQuestRank rank) {
        List<ItemReward> rewards = category == FactionQuestCategory.FISHING ? fishingRewards(rank) : regularRewards(rank);
        return rewards.stream().filter(reward -> ItemType.get(reward.itemId()) != null).toList();
    }

    private static List<ItemReward> regularRewards(FactionQuestRank rank) {
        return switch (rank) {
            case S -> List.of(new ItemReward("COMPACT_OOZE", 2), new ItemReward("CORRUPTED_FRAGMENT", 10),
                    new ItemReward("HALLOWED_SKULL", 1), new ItemReward("LEATHER_CLOTH", 1),
                    new ItemReward("LUMINO_FIBER", 1), new ItemReward("SPELL_POWDER", 1));
            case A -> List.of(new ItemReward("BEZOS", 3), new ItemReward("COMPACT_OOZE", 1),
                    new ItemReward("CORRUPTED_FRAGMENT", 5), new ItemReward("GAZING_PEARL", 3),
                    new ItemReward("HALLOWED_SKULL", 1), new ItemReward("LEATHER_CLOTH", 1),
                    new ItemReward("LUMINO_FIBER", 1), new ItemReward("MUTATED_BLAZE_ASHES", 4),
                    new ItemReward("SPELL_POWDER", 1), new ItemReward("TENTACLE_MEAT", 7));
            case B -> List.of(new ItemReward("BEZOS", 2), new ItemReward("GAZING_PEARL", 2),
                    new ItemReward("MUTATED_BLAZE_ASHES", 3), new ItemReward("TENTACLE_MEAT", 5));
            case C -> {
                List<ItemReward> rewards = new ArrayList<>(List.of(new ItemReward("BEZOS", 1),
                        new ItemReward("GAZING_PEARL", 1), new ItemReward("MUTATED_BLAZE_ASHES", 2),
                        new ItemReward("TENTACLE_MEAT", 3)));
                rewards.addAll(commonDrops(10));
                yield rewards;
            }
            case D -> commonDrops(5);
        };
    }

    private static List<ItemReward> commonDrops(int amount) {
        return List.of(new ItemReward("BLAZE_ASHES", amount), new ItemReward("BURNING_EYE", amount),
                new ItemReward("DIGESTED_MUSHROOMS", amount), new ItemReward("KADA_LEAD", amount),
                new ItemReward("MAGMAG", amount), new ItemReward("SPECTRE_DUST", amount),
                new ItemReward("WITHER_SOUL", amount));
    }

    private static List<ItemReward> fishingRewards(FactionQuestRank rank) {
        return switch (rank) {
            case S -> List.of(new ItemReward("HORN_OF_TAURUS", 1), new ItemReward("ORB_OF_ENERGY", 1));
            case A -> List.of(new ItemReward("HORN_OF_TAURUS", 1), new ItemReward("CUP_OF_BLOOD", 1),
                    new ItemReward("FLAMING_HEART", 1), new ItemReward("ORB_OF_ENERGY", 1));
            case B -> List.of(new ItemReward("CUP_OF_BLOOD", 1), new ItemReward("FLAMING_HEART", 1),
                    new ItemReward("ORB_OF_ENERGY", 1));
            case C -> List.of(new ItemReward("CUP_OF_BLOOD", 1), new ItemReward("FLAMING_HEART", 1),
                    new ItemReward("LUMP_OF_MAGMA", 4), new ItemReward("MOOGMA_PELT", 2),
                    new ItemReward("ORB_OF_ENERGY", 1), new ItemReward("PYROCLASTIC_SCALE", 2));
            case D -> List.of(new ItemReward("LUMP_OF_MAGMA", 2), new ItemReward("MOOGMA_PELT", 1),
                    new ItemReward("PYROCLASTIC_SCALE", 1));
        };
    }
}
