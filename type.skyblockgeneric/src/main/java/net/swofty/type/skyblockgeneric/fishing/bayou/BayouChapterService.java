package net.swofty.type.skyblockgeneric.fishing.bayou;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.item.Rarity;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.generic.data.datapoints.DatapointStringList;
import net.swofty.type.skyblockgeneric.collection.CollectionCategories;
import net.swofty.type.skyblockgeneric.collection.CollectionCategory;
import net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointShipState;
import net.swofty.type.skyblockgeneric.fishing.catches.CatchPayload;
import net.swofty.type.skyblockgeneric.fishing.hotspot.HotspotDefinition;
import net.swofty.type.skyblockgeneric.fishing.registry.FishingRegistry;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.levels.SkyBlockLevelCause;
import net.swofty.type.skyblockgeneric.skill.SkillCategories;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class BayouChapterService {
    private static final String CLAIMED_PREFIX = "CHAPTER_";
    private static final Map<BayouTask, Integer> LILY_PAD_TIERS = Map.of(
        BayouTask.LILY_PAD_COLLECTION_1, 1,
        BayouTask.LILY_PAD_COLLECTION_3, 3,
        BayouTask.LILY_PAD_COLLECTION_5, 5,
        BayouTask.LILY_PAD_COLLECTION_7, 7,
        BayouTask.LILY_PAD_COLLECTION_8, 8,
        BayouTask.LILY_PAD_COLLECTION_9, 9
    );
    private static final Map<BayouTask, Rarity> HERMIT_CRAB_RARITIES = Map.of(
        BayouTask.UNCOMMON_HERMIT_CRAB, Rarity.UNCOMMON,
        BayouTask.RARE_HERMIT_CRAB, Rarity.RARE,
        BayouTask.EPIC_HERMIT_CRAB, Rarity.EPIC,
        BayouTask.LEGENDARY_HERMIT_CRAB, Rarity.LEGENDARY
    );
    private static final Map<String, BayouTask> CATCH_TASKS = Map.of(
        "RUSTY_COIN", BayouTask.CATCH_RUSTY_COIN,
        "BUSTED_BELT_BUCKLE", BayouTask.CATCH_BUSTED_BELT_BUCKLE,
        "OLD_LEATHER_BOOT", BayouTask.CATCH_OLD_LEATHER_BOOT,
        "TRASH_GOBBLER", BayouTask.CATCH_TRASH_GOBBLER,
        "DUMPSTER_DIVER", BayouTask.CATCH_DUMPSTER_DIVER,
        "BANSHEE", BayouTask.CATCH_BANSHEE,
        "BAYOU_SLUDGE", BayouTask.CATCH_BAYOU_SLUDGE,
        "ALLIGATOR", BayouTask.CATCH_ALLIGATOR,
        "TITANOBOA", BayouTask.CATCH_TITANOBOA
    );

    public static boolean isCompleted(SkyBlockPlayer player, BayouTask task) {
        return progress(player).getValue().contains(task.name());
    }

    public static boolean isClaimed(SkyBlockPlayer player, BayouChapter chapter) {
        return progress(player).getValue().contains(CLAIMED_PREFIX + chapter.name());
    }

    public static boolean isUnlocked(SkyBlockPlayer player, BayouChapter chapter) {
        return chapter.ordinal() == 0 || isClaimed(player, BayouChapter.values()[chapter.ordinal() - 1]);
    }

    public static boolean canClaim(SkyBlockPlayer player, BayouChapter chapter) {
        return isUnlocked(player, chapter) && !isClaimed(player, chapter)
            && chapter.getTasks().stream().allMatch(task -> isCompleted(player, task));
    }

    public static void complete(SkyBlockPlayer player, BayouTask task) {
        if (isCompleted(player, task)) {
            return;
        }
        record(player, task.name());

        BayouChapter chapter = BayouChapter.of(task);
        player.getSkills().increase(player, SkillCategories.FISHING, (double) chapter.getFishingXpPerTask());
        player.sendMessage("<2><l>BACKWATER BAYOU! </l><a>{} <7>- {} <8>(<3>+{:,} Fishing XP<8>)",
            chapter.getDisplayName(), task.getDisplayName(), chapter.getFishingXpPerTask());
        if (canClaim(player, chapter)) {
            player.sendMessage("<a>Talk to <2>Jonesy <a>to claim your {} rewards!", chapter.getDisplayName());
        }
    }

    public static boolean claim(SkyBlockPlayer player, BayouChapter chapter) {
        if (!canClaim(player, chapter)) {
            return false;
        }
        record(player, CLAIMED_PREFIX + chapter.name());
        chapter.getItemRewards().forEach((type, amount) -> {
            int remaining = amount;
            while (remaining > 0) {
                int stack = Math.min(64, remaining);
                player.addAndUpdateItem(new SkyBlockItem(type, stack));
                remaining -= stack;
            }
        });
        player.getSkyBlockExperience().addExperience(SkyBlockLevelCause.getBayouChapterCause(chapter));
        return true;
    }

    /** Completes the tasks that follow from the player's profile rather than from a single action. */
    public static void refresh(SkyBlockPlayer player) {
        int lilyPadTier = getLilyPadTier(player);
        LILY_PAD_TIERS.forEach((task, tier) -> {
            if (lilyPadTier >= tier) complete(player, task);
        });

        SkyBlockItem hermitCrab = player.getPetData().getPet(ItemType.HERMIT_CRAB_PET);
        if (hermitCrab != null) {
            Rarity rarity = hermitCrab.getAttributeHandler().getRarity();
            HERMIT_CRAB_RARITIES.forEach((task, required) -> {
                if (rarity.ordinal() >= required.ordinal()) complete(player, task);
            });
        }

        onShipPartInstalled(player);
        if (player.getAmountInInventory(ItemType.BAYOU_WATER_ORB) > 0) {
            complete(player, BayouTask.CRAFT_BAYOU_WATER_ORB);
        }
    }

    public static void onCatch(SkyBlockPlayer player, CatchPayload payload) {
        switch (payload) {
            case CatchPayload.Multi multi -> multi.payloads().forEach(entry -> onCatch(player, entry));
            case CatchPayload.Item item -> completeCatch(player, item.itemId());
            case CatchPayload.SeaCreature creature -> {
                completeCatch(player, creature.seaCreatureId());
                if (isHotspotCreature(creature.seaCreatureId())) {
                    complete(player, BayouTask.CATCH_HOTSPOT_SEA_CREATURE);
                }
            }
            default -> {
            }
        }
    }

    public static void onPurchase(SkyBlockPlayer player, ItemType type) {
        switch (type) {
            case TREASURE_BAIT -> complete(player, BayouTask.PURCHASE_TREASURE_BAIT);
            case JUNK_TALISMAN -> complete(player, BayouTask.PURCHASE_JUNK_TALISMAN);
            case JUNK_RING -> complete(player, BayouTask.PURCHASE_JUNK_RING);
            case JUNK_ARTIFACT -> complete(player, BayouTask.PURCHASE_JUNK_ARTIFACT);
            case CHALLENGE_ROD -> complete(player, BayouTask.PURCHASE_CHALLENGING_ROD);
            case BACKWATER_HELMET, BACKWATER_CHESTPLATE, BACKWATER_LEGGINGS, BACKWATER_BOOTS ->
                complete(player, BayouTask.PURCHASE_BACKWATER_ARMOR);
            case HERMIT_CRAB_PET -> complete(player, BayouTask.PURCHASE_HERMIT_CRAB);
            case GOLD_BOTTLE_CAP -> complete(player, BayouTask.PURCHASE_GOLD_BOTTLE_CAP);
            default -> {
            }
        }
    }

    public static void onRodPartApplied(SkyBlockPlayer player, String partId) {
        complete(player, BayouTask.APPLY_ROD_PART);
        switch (partId) {
            case "STINGY_SINKER" -> complete(player, BayouTask.APPLY_STINGY_SINKER);
            case "SPEEDY_LINE" -> complete(player, BayouTask.APPLY_SPEEDY_LINE);
            case "TREASURE_HOOK" -> complete(player, BayouTask.APPLY_TREASURE_HOOK);
            default -> {
            }
        }
    }

    public static void onShipPartInstalled(SkyBlockPlayer player) {
        DatapointShipState.ShipState ship = player.getShipState();
        if ("BRONZE_SHIP_HELM".equals(ship.getHelm())) complete(player, BayouTask.APPLY_BRONZE_SHIP_HELM);
        if ("BRONZE_SHIP_ENGINE".equals(ship.getEngine())) complete(player, BayouTask.APPLY_BRONZE_SHIP_ENGINE);
        if ("BRONZE_SHIP_HULL".equals(ship.getHull())) complete(player, BayouTask.APPLY_BRONZE_SHIP_HULL);
    }

    /** The Pearl of the Swamp, awarded for the final chapter. */
    public static ItemStatistics getStatistics(SkyBlockPlayer player) {
        return isClaimed(player, BayouChapter.VII)
            ? ItemStatistics.builder().withBase(ItemStatistic.TREASURE_CHANCE, 1D).build()
            : ItemStatistics.empty();
    }

    private static void completeCatch(SkyBlockPlayer player, String id) {
        BayouTask task = CATCH_TASKS.get(id);
        if (task != null) {
            complete(player, task);
        }
    }

    private static boolean isHotspotCreature(String seaCreatureId) {
        return FishingRegistry.getHotspots().stream()
            .map(HotspotDefinition::seaCreatureIds)
            .anyMatch(ids -> ids.contains(seaCreatureId));
    }

    private static int getLilyPadTier(SkyBlockPlayer player) {
        CollectionCategory category = CollectionCategories.getCategory(ItemType.LILY_PAD);
        if (category == null) {
            return 0;
        }
        int collected = player.getCollection().get(ItemType.LILY_PAD);
        return (int) Arrays.stream(category.getCollection(ItemType.LILY_PAD).rewards())
            .filter(reward -> collected >= reward.requirement())
            .count();
    }

    private static void record(SkyBlockPlayer player, String entry) {
        DatapointStringList datapoint = progress(player);
        List<String> entries = datapoint.getValue();
        entries.add(entry);
        datapoint.setValue(entries);
    }

    private static DatapointStringList progress(SkyBlockPlayer player) {
        return player.getSkyblockDataHandler().get(SkyBlockDataHandler.Data.BAYOU_CHAPTERS, DatapointStringList.class);
    }
}
