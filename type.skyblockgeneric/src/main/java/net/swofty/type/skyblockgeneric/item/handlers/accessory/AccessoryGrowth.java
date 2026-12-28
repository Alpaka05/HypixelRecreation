package net.swofty.type.skyblockgeneric.item.handlers.accessory;

import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.minestom.server.item.ItemStack;
import net.swofty.commons.StringUtility;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.item.Rarity;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.updater.PlayerItemUpdater;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.Nullable;

import static net.swofty.commons.skyblock.item.ItemType.*;

/** Accessories that count something or gain rarity with the progress of their owner. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class AccessoryGrowth {
    public static final Set<ItemType> KILL_COUNTERS = Set.of(BLOOD_GOD_CREST, BLOOD_GOD_SIGIL);
    public static final Set<ItemType> SECRET_COUNTERS = Set.of(GENERAL_MEDALLION);
    private static final Set<ItemType> GROWS_IN_RARITY = Set.of(BOOK_OF_PROGRESSION, BEASTSLAYERS_CODEX);
    private static final String COUNTER = "accessory_counter";
    private static final int INVENTORY_SLOTS = 36;
    private static final int BLOOD_GOD_MAX_DIGITS = 7;
    private static final int MEDALLION_MAX_DIGITS = 5;
    private static final int LEVELS_PER_RARITY = 100;
    private static final int MILESTONES_PER_RARITY = 50;

    public static void count(SkyBlockPlayer player, Set<ItemType> counters) {
        forEachOwned(player, counters, item -> item.getAttribute(COUNTER).setValue(counter(item) + 1));
    }

    public static void updateRarities(SkyBlockPlayer player) {
        forEachOwned(player, GROWS_IN_RARITY, item -> item.getAttributeHandler()
                .setRarity(rarity(player, item.getAttributeHandler().getPotentialType())));
    }

    public static ItemStatistics statistics(SkyBlockItem item) {
        return switch (item.getAttributeHandler().getPotentialType()) {
            case BLOOD_GOD_CREST -> strength(Math.min(digits(item), BLOOD_GOD_MAX_DIGITS));
            case BLOOD_GOD_SIGIL -> strength(2 * Math.min(digits(item), BLOOD_GOD_MAX_DIGITS));
            case BEASTSLAYERS_CODEX -> strength(item.getAttributeHandler().getRarity().ordinal());
            case null, default -> ItemStatistics.empty();
        };
    }

    /** How much the General's Medallion raises the base statistics of Dungeon items. */
    public static double dungeonBasePercent(SkyBlockPlayer player) {
        return player.getStatistics().getActiveAccessoryItems().stream()
                .filter(item -> item.getAttributeHandler().getPotentialType() == GENERAL_MEDALLION)
                .mapToInt(item -> Math.min(digits(item), MEDALLION_MAX_DIGITS)).max().orElse(0);
    }

    public static List<String> lore(SkyBlockItem item, @Nullable SkyBlockPlayer viewer) {
        int counter = counter(item);
        return List.of("<7>Counter: " + (counter == 0 ? "<c>None yet!" : "<e>" + StringUtility.commaify(counter)));
    }

    static Rarity rarity(SkyBlockPlayer player, ItemType type) {
        int steps = type == BOOK_OF_PROGRESSION
                ? player.getSkyBlockExperience().getLevel().asInt() / LEVELS_PER_RARITY
                : player.getBestiaryData().getMilestone() / MILESTONES_PER_RARITY - 1;
        return Rarity.values()[Math.clamp(steps, 0, Rarity.MYTHIC.ordinal())];
    }

    private static int counter(SkyBlockItem item) {
        return (Integer) item.getAttribute(COUNTER).getValue();
    }

    private static int digits(SkyBlockItem item) {
        int counter = counter(item);
        return counter == 0 ? 0 : String.valueOf(counter).length();
    }

    private static ItemStatistics strength(double amount) {
        return ItemStatistics.builder().withBase(ItemStatistic.STRENGTH, amount).build();
    }

    private static void forEachOwned(SkyBlockPlayer player, Set<ItemType> types, Consumer<SkyBlockItem> update) {
        for (SkyBlockItem accessory : player.getAccessoryBag().getAllAccessories()) {
            if (types.contains(accessory.getAttributeHandler().getPotentialType())) update.accept(accessory);
        }
        for (int slot = 0; slot < INVENTORY_SLOTS; slot++) {
            ItemStack stack = player.getInventory().getItemStack(slot);
            if (stack.isAir()) continue;
            SkyBlockItem item = new SkyBlockItem(stack);
            if (!types.contains(item.getAttributeHandler().getPotentialType())) continue;
            update.accept(item);
            ItemStack updated = PlayerItemUpdater.playerUpdate(player, item.getItemStack()).build();
            if (!updated.equals(stack)) player.getInventory().setItemStack(slot, updated);
        }
    }
}
