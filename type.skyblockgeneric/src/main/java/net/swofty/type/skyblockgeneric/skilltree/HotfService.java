package net.swofty.type.skyblockgeneric.skilltree;

import net.swofty.type.generic.data.datapoints.DatapointLong;
import net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointHOTF;
import net.swofty.type.skyblockgeneric.foraging.TreeGiftService;
import net.swofty.type.skyblockgeneric.item.handlers.reforge.ReforgeBonuses;
import net.swofty.type.skyblockgeneric.levels.SkyBlockLevelTask;
import net.swofty.type.skyblockgeneric.loadout.LoadoutManager;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

public final class HotfService {
    public static final String CENTER = "center_of_the_forest";
    private static final String ROOT = "sweep";
    private static final SkillTreeDefinition DEFINITION = SkillTreeRegistry.get(SkillTreeType.HOTF);

    private HotfService() {
    }

    public static SkillTreeDefinition definition() {
        return DEFINITION;
    }

    public static DatapointHOTF.PlayerHOTFData data(SkyBlockPlayer player) {
        return player.getSkyblockDataHandler().get(SkyBlockDataHandler.Data.HOTF, DatapointHOTF.class).getValue();
    }

    public static SkillTreeState activeTree(SkyBlockPlayer player) {
        return data(player).getTreeStates()[LoadoutManager.activeSlot(player, SkillTreeType.HOTF)];
    }

    public static long experience(SkyBlockPlayer player) {
        return amount(player, SkyBlockDataHandler.Data.HOTF_EXPERIENCE).getValue();
    }

    public static int tier(SkyBlockPlayer player) {
        return tier(experience(player));
    }

    static int tier(long experience) {
        return (int) DEFINITION.tiers().stream().filter(tier -> experience >= tier.cumulativeExperience()).count();
    }

    public static void addExperience(SkyBlockPlayer player, long amount) {
        DatapointLong experience = amount(player, SkyBlockDataHandler.Data.HOTF_EXPERIENCE);
        experience.setValue(experience.getValue() + amount);
        player.getSkyBlockExperience().refresh(SkyBlockLevelTask.HEART_OF_THE_FOREST);
    }

    public static long whispers(SkyBlockPlayer player) {
        return amount(player, SkyBlockDataHandler.Data.FOREST_WHISPERS).getValue();
    }

    public static void addWhispers(SkyBlockPlayer player, long amount) {
        DatapointLong whispers = amount(player, SkyBlockDataHandler.Data.FOREST_WHISPERS);
        whispers.setValue(whispers.getValue() + amount);
    }

    private static DatapointLong amount(SkyBlockPlayer player, SkyBlockDataHandler.Data key) {
        return player.getSkyblockDataHandler().get(key, DatapointLong.class);
    }

    /** All whispers a player ever collected: what is left and what the perks of every tree cost. */
    public static long totalWhispers(SkyBlockPlayer player) {
        return whispers(player) + Arrays.stream(data(player).getTreeStates())
                .flatMap(tree -> DEFINITION.nodes().stream().map(node -> spent(node, tree.level(node.id()))))
                .mapToLong(Long::longValue).sum();
    }

    private static long spent(TreeNodeDefinition node, int level) {
        long spent = 0;
        for (int upgraded = 1; upgraded < level; upgraded++) spent += node.cost(upgraded);
        return spent;
    }

    public static int centerLevel(SkyBlockPlayer player) {
        return Arrays.stream(data(player).getTreeStates()).mapToInt(tree -> tree.level(CENTER)).max().orElse(0);
    }

    /** Every tree is unlocked with the tokens of all tiers, otherwise a second tree could not hold anything. */
    public static int availableTokens(SkyBlockPlayer player) {
        SkillTreeState tree = activeTree(player);
        int earned = DEFINITION.tiers().stream().limit(tier(player)).mapToInt(TreeTierDefinition::tokenReward).sum();
        int spent = (int) DEFINITION.nodes().stream().filter(node -> !isFree(node) && tree.level(node.id()) > 0).count();
        return Math.max(0, earned + HotfPerks.bonusTokens(tree.level(CENTER)) - spent);
    }

    public static boolean isFree(TreeNodeDefinition node) {
        return node.id().equals(CENTER);
    }

    /** Perks are reached from the unlocked ones next to them, starting with Sweep. */
    static boolean isConnected(SkillTreeState tree, TreeNodeDefinition node) {
        return node.id().equals(ROOT) || isFree(node)
                || neighbours(node).stream().anyMatch(neighbour -> tree.level(neighbour.id()) > 0);
    }

    static List<TreeNodeDefinition> neighbours(TreeNodeDefinition node) {
        int x = node.x(), y = node.y();
        return Stream.of(DEFINITION.nodeAt(x, y + 1), x == 0 ? null : DEFINITION.nodeAt(x - 1, y),
                        x == 6 ? null : DEFINITION.nodeAt(x + 1, y), DEFINITION.nodeAt(x, y - 1))
                .filter(Objects::nonNull).toList();
    }

    public static List<String> missingRequirements(SkyBlockPlayer player, TreeNodeDefinition node) {
        int requiredTier = DEFINITION.tierForY(node.y());
        if (tier(player) < requiredTier) return List.of("Tier " + requiredTier);
        return isConnected(activeTree(player), node) ? List.of() : List.of(neighbours(node).getFirst().name());
    }

    public static boolean canAffordNextLevel(SkyBlockPlayer player, TreeNodeDefinition node) {
        int level = activeTree(player).level(node.id());
        if (level == 0) return isFree(node) || availableTokens(player) > 0;
        return whispers(player) >= node.cost(level);
    }

    public static int upgrade(SkyBlockPlayer player, TreeNodeDefinition node, int requestedLevels) {
        SkillTreeState tree = activeTree(player);
        int changed = 0;
        while (changed < requestedLevels && tree.level(node.id()) < node.maxLevel()) {
            int level = tree.level(node.id());
            if (!missingRequirements(player, node).isEmpty() || !canAffordNextLevel(player, node)) break;
            if (level > 0) addWhispers(player, -node.cost(level));
            tree.setLevel(node.id(), level + 1);
            changed++;
        }
        if (changed > 0) {
            save(player);
            if (isFree(node)) player.getSkyBlockExperience().refresh(SkyBlockLevelTask.CENTER_OF_THE_FOREST);
        }
        return changed;
    }

    public static boolean isSelected(SkyBlockPlayer player, TreeNodeDefinition node) {
        return node.ability() && node.id().equals(activeTree(player).getSelectedAbility());
    }

    /** Selects or deselects an ability, enables or disables any other perk. */
    public static boolean toggle(SkyBlockPlayer player, TreeNodeDefinition node) {
        SkillTreeState tree = activeTree(player);
        if (tree.level(node.id()) <= 0 || isFree(node)) return false;
        if (!node.ability()) {
            tree.setEnabled(node.id(), !tree.isEnabled(node.id()));
        } else if (isSelected(player, node)) {
            tree.setSelectedAbility(null);
        } else {
            tree.setSelectedAbility(node.id());
            player.sendMessage("<a>You selected <6>{} <a>as your Axe Ability. This ability will apply to all of your axes!",
                    node.name());
        }
        save(player);
        return true;
    }

    /** Gives the whispers and tokens back. The Center of the Forest stays. */
    public static boolean resetActiveTree(SkyBlockPlayer player) {
        SkillTreeState tree = activeTree(player);
        long refund = 0;
        boolean reset = false;
        for (TreeNodeDefinition node : DEFINITION.nodes()) {
            int level = tree.level(node.id());
            if (isFree(node) || level == 0) continue;
            refund += spent(node, level);
            tree.setLevel(node.id(), 0);
            tree.setEnabled(node.id(), true);
            reset = true;
        }
        if (!reset) return false;
        tree.setSelectedAbility(null);
        addWhispers(player, refund);
        save(player);
        return true;
    }

    public static int giftsToday(SkyBlockPlayer player) {
        return data(player).giftsOn(today());
    }

    public static void countGift(SkyBlockPlayer player) {
        data(player).addGift(today());
        save(player);
    }

    /** What cutting logs on Galatea gives on top of the logs. */
    public static void onLogsCut(SkyBlockPlayer player, int logs) {
        SkillTreeState tree = activeTree(player);
        long whispers = (long) HotfPerks.whispersPerLog(tree) * logs;
        int dailyWishes = HotmPerks.level(tree, "daily_wishes");
        if (dailyWishes > 0 && data(player).getLastDailyWishes() != today()) {
            data(player).setLastDailyWishes(today());
            save(player);
            whispers += 200L * dailyWishes;
        }
        if (whispers > 0) addWhispers(player, TreeGiftService.randomRound(whispers * ReforgeBonuses.forestWhispersMultiplier(player)));
    }

    private static long today() {
        return LocalDate.now(HotmService.HYPIXEL_TIME_ZONE).toEpochDay();
    }

    static void save(SkyBlockPlayer player) {
        player.getSkyblockDataHandler().get(SkyBlockDataHandler.Data.HOTF, DatapointHOTF.class).setValue(data(player));
    }
}
