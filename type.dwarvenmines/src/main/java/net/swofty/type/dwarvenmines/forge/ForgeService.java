package net.swofty.type.dwarvenmines.forge;

import lombok.experimental.UtilityClass;
import net.minestom.server.item.ItemStack;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointForge;
import net.swofty.type.skyblockgeneric.elections.ElectionManager;
import net.swofty.type.skyblockgeneric.elections.SkyBlockMayor;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.components.AccessoryComponent;
import net.swofty.type.skyblockgeneric.item.updater.PlayerItemUpdater;
import net.swofty.type.skyblockgeneric.skilltree.HotmPerks;
import net.swofty.type.skyblockgeneric.skilltree.HotmService;
import net.swofty.type.skyblockgeneric.skilltree.SkillTreeState;
import net.swofty.type.skyblockgeneric.skilltree.TreeTierDefinition;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Map;

/**
 * Forge processes are changed in place and never written through on their own. They are stored together with the
 * inventory and the sacks when the player is saved, so a crash cannot keep one side of a trade without the other.
 */
@UtilityClass
public class ForgeService {
    public static final int MAX_SLOTS = 7;
    private static final int UNLOCK_TIER = 2;
    private static final int STARTING_SLOTS = 2;
    private static final double MOLTEN_FORGE_REDUCTION = 0.25;

    public static int unlockedSlots(SkyBlockPlayer player) {
        return unlockedSlots(HotmService.data(player).getTier(), HotmService.activeTree(player));
    }

    static int unlockedSlots(int hotmTier, SkillTreeState tree) {
        if (hotmTier < UNLOCK_TIER) return 0;
        int rewarded = HotmService.definition().tiers().stream()
                .filter(tier -> tier.tier() <= hotmTier)
                .mapToInt(TreeTierDefinition::forgeSlotReward).sum();
        return Math.min(MAX_SLOTS, STARTING_SLOTS + rewarded + HotmPerks.bonusForgeSlots(tree));
    }

    public static int requiredTier(int slot) {
        SkillTreeState emptyTree = new SkillTreeState();
        return HotmService.definition().tiers().stream()
                .mapToInt(TreeTierDefinition::tier)
                .filter(tier -> unlockedSlots(tier, emptyTree) > slot)
                .min().orElseThrow();
    }

    public static long durationMillis(SkyBlockPlayer player, ForgeRecipe recipe) {
        return durationMillis(recipe, HotmService.activeTree(player),
                ElectionManager.isPerkActive(SkyBlockMayor.Perk.MOLTEN_FORGE));
    }

    static long durationMillis(ForgeRecipe recipe, SkillTreeState tree, boolean moltenForge) {
        double multiplier = (1 - HotmPerks.forgeTimeReduction(tree)) * (moltenForge ? 1 - MOLTEN_FORGE_REDUCTION : 1);
        return Math.round(recipe.duration().toMillis() * multiplier);
    }

    public static @Nullable DatapointForge.Process process(SkyBlockPlayer player, int slot) {
        return processes(player).get(slot);
    }

    public static boolean start(SkyBlockPlayer player, int slot, ForgeRecipe recipe) {
        if (slot >= unlockedSlots(player) || process(player, slot) != null
                || !recipe.isUnlockedBy(player) || !recipe.isAffordableFor(player)) return false;

        SkyBlockItem result = new SkyBlockItem(recipe.item());
        if (recipe.coins() > 0) player.removeCoins(recipe.coins());
        recipe.ingredients().forEach((item, amount) -> {
            List<SkyBlockItem> used = takeIngredient(player, item, amount);
            if (used.size() == 1 && isUpgrade(used.getFirst(), result)) result.copyModifiersFrom(used.getFirst());
        });
        processes(player).put(slot, new DatapointForge.Process(result,
                System.currentTimeMillis() + durationMillis(player, recipe)));
        return true;
    }

    /** Hands out the finished item. It stays in the forge as long as the inventory has no space for it. */
    public static boolean claim(SkyBlockPlayer player, int slot) {
        DatapointForge.Process process = process(player, slot);
        if (process == null || !process.isFinished()) return false;

        ItemStack stack = PlayerItemUpdater.playerUpdate(player, process.item().getItemStack(), true).build();
        if (!player.canFitItem(stack)) return false;

        processes(player).remove(slot);
        player.addAndUpdateItem(process.item());
        return true;
    }

    private static List<SkyBlockItem> takeIngredient(SkyBlockPlayer player, ItemType item, int amount) {
        int carried = Math.min(player.getAmountInInventory(item), amount);
        List<SkyBlockItem> used = player.takeItem(item, carried);
        if (carried < amount) player.getSackItems().decrease(item, amount - carried);
        return used;
    }

    private static boolean isUpgrade(SkyBlockItem ingredient, SkyBlockItem result) {
        return ingredient.hasComponent(AccessoryComponent.class) && result.hasComponent(AccessoryComponent.class);
    }

    private static Map<Integer, DatapointForge.Process> processes(SkyBlockPlayer player) {
        return player.getSkyblockDataHandler().get(SkyBlockDataHandler.Data.FORGE, DatapointForge.class)
                .getValue().processes();
    }
}
