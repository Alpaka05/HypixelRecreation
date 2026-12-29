package net.swofty.type.skyblockgeneric.skilltree;

import net.swofty.type.skyblockgeneric.item.handlers.accessory.AccessoryEffects;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetEvent;
import net.swofty.type.generic.event.HypixelEventHandler;
import net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointHOTM;
import net.swofty.type.skyblockgeneric.event.custom.PowderGainEvent;
import net.swofty.type.skyblockgeneric.levels.SkyBlockLevelCause;
import net.swofty.type.skyblockgeneric.levels.abstr.SkyBlockLevelCauseAbstr;
import net.swofty.type.skyblockgeneric.loadout.LoadoutManager;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public final class HotmService {
    public static final ZoneId HYPIXEL_TIME_ZONE = ZoneId.of("America/New_York");
    private static final SkillTreeDefinition DEFINITION = SkillTreeRegistry.get(SkillTreeType.HOTM);
    private static final String CORE = "core_of_the_mountain";
    private static volatile double eventPowderMultiplier = 1;

    private HotmService() {
    }

    public static DatapointHOTM.PlayerHOTMData data(SkyBlockPlayer player) {
        return player.getSkyblockDataHandler().get(SkyBlockDataHandler.Data.HOTM, DatapointHOTM.class).getValue();
    }

    public static SkillTreeState activeTree(SkyBlockPlayer player) {
        int slot = LoadoutManager.activeSlot(player, SkillTreeType.HOTM);
        return data(player).getTreeState(slot);
    }

    public static int activeTreeSlot(SkyBlockPlayer player) {
        return LoadoutManager.activeSlot(player, SkillTreeType.HOTM);
    }

    public static TreeNodeDefinition node(String nodeId) {
        return DEFINITION.node(nodeId);
    }

    public static int level(SkyBlockPlayer player, TreeNodeDefinition node) {
        return activeTree(player).level(node.id());
    }

    public static boolean isSelected(SkyBlockPlayer player, TreeNodeDefinition node) {
        return node.ability() && node.id().equals(activeTree(player).getSelectedAbility());
    }

    public static boolean isEnabled(SkyBlockPlayer player, TreeNodeDefinition node) {
        SkillTreeState state = activeTree(player);
        return state.level(node.id()) > 0 && state.isEnabled(node.id());
    }

    public static boolean available(SkyBlockPlayer player, TreeNodeDefinition node) {
        if (data(player).getTier() < DEFINITION.tierForY(node.y())) return false;
        SkillTreeState state = activeTree(player);
        for (String requirement : node.requirements()) {
            if (state.level(requirement) <= 0) return false;
        }
        return true;
    }

    public static List<String> missingRequirements(SkyBlockPlayer player, TreeNodeDefinition node) {
        List<String> missing = new ArrayList<>();
        int requiredTier = DEFINITION.tierForY(node.y());
        if (data(player).getTier() < requiredTier) missing.add("Heart of the Mountain " + requiredTier);

        SkillTreeState state = activeTree(player);
        for (String requirement : node.requirements()) {
            if (state.level(requirement) <= 0) {
                TreeNodeDefinition requiredNode = DEFINITION.node(requirement);
                missing.add(requiredNode == null ? requirement : requiredNode.name());
            }
        }
        return missing;
    }

    public static long cost(SkyBlockPlayer player, TreeNodeDefinition node) {
        int level = level(player, node);
        return level == 0 ? 0 : node.cost(level);
    }

    public static TreePowder costPowder(SkyBlockPlayer player, TreeNodeDefinition node) {
        return node.powder(level(player, node));
    }

    public static boolean canAffordNextLevel(SkyBlockPlayer player, TreeNodeDefinition node) {
        int level = level(player, node);
        if (level == 0) return isFree(node) || availableTokens(player) > 0;
        return data(player).getPowder(node.powder(level)) >= node.cost(level);
    }

    public static int upgrade(SkyBlockPlayer player, TreeNodeDefinition node, int requestedLevels) {
        if (requestedLevels <= 0) return 0;
        DatapointHOTM.PlayerHOTMData data = data(player);
        SkillTreeState state = activeTree(player);
        int changed = 0;

        while (changed < requestedLevels) {
            int current = state.level(node.id());
            if (current >= node.maxLevel()) break;
            if (current == 0) {
                if (!available(player, node)) break;
                if (!isFree(node)) {
                    if (availableTokens(player) <= 0) break;
                    data.setTokensSpent(data.getTokensSpent() + 1);
                }
            } else {
                long cost = node.cost(current);
                TreePowder powder = node.powder(current);
                if (cost <= 0 || !data.spendPowder(powder, cost)) break;
            }
            state.setLevel(node.id(), current + 1);
            changed++;
        }

        if (changed > 0) {
            save(player, data);
            if (node.id().equals(CORE)) awardLevelCauses(player, "core-of-the-mountain-", state.level(CORE));
        }
        return changed;
    }

    public static int availableTokens(SkyBlockPlayer player) {
        DatapointHOTM.PlayerHOTMData data = data(player);
        return Math.max(0, data.getTokens() + HotmPerks.bonusTokens(activeTree(player)) - data.getTokensSpent());
    }

    /**
     * Core of the Mountain is the only perk that is unlocked without a token.
     */
    public static boolean isFree(TreeNodeDefinition node) {
        return node.id().equals(CORE);
    }

    public static void addExperience(SkyBlockPlayer player, long amount) {
        DatapointHOTM.PlayerHOTMData data = data(player);
        data.addExperience(amount);
        save(player, data);
        awardLevelCauses(player, "heart-of-the-mountain-", data.getTier());
    }

    public static int coreLevel(SkyBlockPlayer player) {
        return Arrays.stream(data(player).getTreeStates()).mapToInt(state -> state.level(CORE)).max().orElse(0);
    }

    /** All powder a player ever collected: what is left and what the perks of every tree cost. */
    public static long totalPowder(SkyBlockPlayer player, TreePowder powder) {
        DatapointHOTM.PlayerHOTMData data = data(player);
        long total = data.getPowder(powder);
        for (SkillTreeState state : data.getTreeStates()) {
            for (TreeNodeDefinition node : DEFINITION.nodes()) {
                for (int level = 1; level < state.level(node.id()); level++) {
                    if (node.powder(level) == powder) total += node.cost(level);
                }
            }
        }
        return total;
    }

    private static void awardLevelCauses(SkyBlockPlayer player, String causePrefix, int level) {
        for (int current = 1; current <= level; current++) {
            SkyBlockLevelCauseAbstr cause = SkyBlockLevelCause.getCause(causePrefix + current);
            if (cause != null) player.getSkyBlockExperience().addExperience(cause);
        }
    }

    /**
     * @param mined whether the powder comes from breaking a block, which more bonuses apply to
     */
    public static void addPowder(SkyBlockPlayer player, TreePowder powder, double amount, boolean mined) {
        SkillTreeState tree = activeTree(player);
        boolean skyMall = mined && HotmPerks.hasSkyMallBuff(player, SkyMallBuff.POWDER);
        double total = amount * HotmPerks.powderMultiplier(tree, skyMall) * eventPowderMultiplier
                * AccessoryEffects.powderMultiplier(player, powder);
        if (powder == TreePowder.MITHRIL) {
            total = player.getPetData().dispatch(new PetEvent.ResourceGain(
                    player, null, PetEvent.Resource.MITHRIL_POWDER, total)).amount();
        }
        long gained = (long) total;
        if (ThreadLocalRandom.current().nextDouble() < total - gained) gained++;

        DatapointHOTM.PlayerHOTMData data = data(player);
        data.addPowder(powder, gained);
        save(player, data);
        HypixelEventHandler.callCustomEvent(new PowderGainEvent(player, powder, gained));
    }

    /**
     * Daily Powder pays out for the first ore of each real-life day.
     */
    public static void claimDailyPowder(SkyBlockPlayer player, TreePowder powder) {
        if (!HotmPerks.has(activeTree(player), "daily_powder")) return;
        DatapointHOTM.PlayerHOTMData data = data(player);
        long today = LocalDate.now(HYPIXEL_TIME_ZONE).toEpochDay();
        if (data.getLastDailyPowder() == today) return;
        data.setLastDailyPowder(today);
        addPowder(player, powder, 500D * data.getTier(), false);
    }

    public static void setEventPowderMultiplier(double multiplier) {
        eventPowderMultiplier = multiplier;
    }

    public static boolean toggleAbility(SkyBlockPlayer player, TreeNodeDefinition node) {
        if (!node.ability() || level(player, node) <= 0) return false;
        DatapointHOTM.PlayerHOTMData data = data(player);
        SkillTreeState state = activeTree(player);
        boolean select = !node.id().equals(state.getSelectedAbility());
        state.setSelectedAbility(select ? node.id() : null);
        save(player, data);
        if (select) {
            player.sendMessage("<a>You selected <6>{} <a>as your Pickaxe Ability. This ability will apply to all of your pickaxes!",
                    node.name());
        }
        return true;
    }

    public static boolean toggleNode(SkyBlockPlayer player, TreeNodeDefinition node) {
        if (level(player, node) <= 0) return false;
        if (node.ability()) return toggleAbility(player, node);
        DatapointHOTM.PlayerHOTMData data = data(player);
        SkillTreeState state = activeTree(player);
        state.setEnabled(node.id(), !state.isEnabled(node.id()));
        save(player, data);
        return true;
    }

    public static int resetActiveTree(SkyBlockPlayer player) {
        DatapointHOTM.PlayerHOTMData data = data(player);
        SkillTreeState state = activeTree(player);
        int reset = 0;

        for (TreeNodeDefinition node : DEFINITION.nodes()) {
            if (node.id().equals(CORE)) continue;
            int level = state.level(node.id());
            if (level <= 0) continue;
            data.setTokensSpent(Math.max(0, data.getTokensSpent() - 1));
            for (int upgradeLevel = 1; upgradeLevel < level; upgradeLevel++) {
                data.addPowder(node.powder(upgradeLevel), node.cost(upgradeLevel));
            }
            state.setLevel(node.id(), 0);
            state.setEnabled(node.id(), true);
            reset++;
        }
        state.setSelectedAbility(null);
        if (reset > 0) save(player, data);
        return reset;
    }

    public static SkillTreeDefinition definition() {
        return DEFINITION;
    }

    static void save(SkyBlockPlayer player, DatapointHOTM.PlayerHOTMData data) {
        player.getSkyblockDataHandler().get(SkyBlockDataHandler.Data.HOTM, DatapointHOTM.class).setValue(data);
    }
}
