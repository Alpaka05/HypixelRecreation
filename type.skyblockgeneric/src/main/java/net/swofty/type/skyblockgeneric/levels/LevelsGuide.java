package net.swofty.type.skyblockgeneric.levels;

import lombok.Getter;
import net.minestom.server.item.Material;
import net.swofty.commons.StringUtility;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.skyblockgeneric.skill.SkillCategories;
import net.swofty.type.skyblockgeneric.slayer.SlayerTier;
import net.swofty.type.skyblockgeneric.slayer.SlayerType;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Stream;

import static net.swofty.type.skyblockgeneric.skill.SkillCategories.*;
import static net.swofty.type.skyblockgeneric.slayer.SlayerType.*;

/** The stages of the SkyBlock Guide. Half of the tasks of a stage open the next one. */
@Getter
public enum LevelsGuide {
    STARTER("New Player", Material.LIME_STAINED_GLASS_PANE, List.of(
            skills(4, FARMING, MINING, COMBAT, FORAGING, FISHING, ENCHANTING, ALCHEMY, CARPENTRY, TAMING, HUNTING),
            slayers(slayer(REVENANT_HORROR, 1)),
            accessories("FARMING_TALISMAN", "ZOMBIE_TALISMAN", "SKELETON_TALISMAN", "VILLAGE_AFFINITY_TALISMAN",
                    "MINE_AFFINITY_TALISMAN", "POTION_AFFINITY_TALISMAN", "VACCINE_TALISMAN", "INTIMIDATION_TALISMAN",
                    "SCAVENGER_TALISMAN", "CAMPFIRE_TALISMAN_1", "YELLOW_ROCK", "WOLF_PAW"),
            pets("BEE_PET", "GRANDMA_WOLF_PET"),
            topic("Collections", Material.PAINTING,
                    collections(4, "SEEDS", "WHEAT", "COBBLESTONE"),
                    collections(3, "CARROT", "NETHER_WART", "POTATO", "OAK_LOG"),
                    collections(2, "FEATHER", "LEATHER", "CHICKEN", "COAL", "GOLD_INGOT", "GRAVEL", "IRON_INGOT", "ROTTEN_FLESH"),
                    collections(1, "MELON_SLICE", "PUMPKIN")),
            topic("Minions", Material.CRAFTING_TABLE,
                    minions(2, "COBBLESTONE"),
                    minions(1, "GRAVEL", "COAL", "IRON", "GOLD", "WHEAT", "MELON", "PUMPKIN", "CARROT", "POTATO", "NETHER_WART",
                            "ZOMBIE", "COW", "PIG", "CHICKEN", "OAK")))),
    AMATEUR("Very Early Game", Material.GREEN_STAINED_GLASS_PANE, List.of(
            skills(12, FARMING, MINING, COMBAT, FORAGING, FISHING, ENCHANTING, ALCHEMY, CARPENTRY, TAMING),
            slayers(slayer(REVENANT_HORROR, 3), slayer(TARANTULA_BROODFATHER, 3), slayer(SVEN_PACKMASTER, 2)),
            slayerBosses(boss(REVENANT_HORROR, SlayerTier.II)),
            topic("Arachne", Material.COBWEB, steps("arachne-1")),
            bestiary(1),
            topic("Rock Milestones", Material.COBBLESTONE, steps("rock-milestone-1")),
            topic("Harp Songs", Material.NOTE_BLOCK, steps("harp-song-1-4", "harp-song-2-4", "harp-song-3-4", "harp-song-4-4",
                    "harp-song-5-4", "harp-song-6-4", "harp-song-7-4", "harp-song-8-4", "harp-song-9-4", "harp-song-10-4",
                    "harp-song-11-4")))),
    INTERMEDIATE("Early Game", Material.YELLOW_STAINED_GLASS_PANE, List.of(
            skills(24, FARMING, MINING, COMBAT, FORAGING, FISHING, ENCHANTING, ALCHEMY, CARPENTRY, TAMING),
            slayers(slayer(REVENANT_HORROR, 6), slayer(TARANTULA_BROODFATHER, 6), slayer(SVEN_PACKMASTER, 5)),
            dungeons(12, 9),
            topic("Heart of the Mountain", Material.PRISMARINE_CRYSTALS, steps("heart-of-the-mountain-3")),
            bestiary(10),
            topic("Milestones", Material.COBBLESTONE, steps("rock-milestone-2", "dolphin-milestone-1")),
            accessories("WOOD_TALISMAN", "CHUMMING_TALISMAN", "BAT_PERSON_TALISMAN", "WOLF_TALISMAN", "GLACIAL_TALISMAN",
                    "CROPIE_TALISMAN", "VACCINE_RING", "SPEED_RING", "CANDY_RING", "EMERALD_RING", "RING_POTION_AFFINITY",
                    "FEATHER_RING", "HASTE_RING", "ANITA_RING", "CANDY_ARTIFACT", "BAT_ARTIFACT", "INTIMIDATION_ARTIFACT",
                    "VACCINE_ARTIFACT", "BEASTMASTER_CREST_COMMON", "BEASTMASTER_CREST_UNCOMMON", "BEASTMASTER_CREST_RARE",
                    "PIGS_FOOT", "HONED_SHARK_TOOTH_NECKLACE", "LUCKY_HOOF", "NEW_YEAR_CAKE_BAG", "PIGGY_BANK", "JAKE_PLUSHIE",
                    "GENERAL_MEDALLION"),
            pets("WOLF_PET", "HOUND_PET", "LION_PET", "OCELOT_PET", "MONKEY_PET", "GIRAFFE_PET", "ARMADILLO_PET", "REINDEER_PET",
                    "GRIFFIN_PET", "DOLPHIN_PET", "BLUE_WHALE_PET"),
            topic("Collections", Material.PAINTING,
                    collections(10, "COBBLESTONE", "BIRCH_LOG"),
                    collections(9, "WHEAT", "CHICKEN", "GRAVEL", "REDSTONE", "OAK_LOG", "DARK_OAK_LOG", "ACACIA_LOG", "JUNGLE_LOG"),
                    collections(8, "POTATO"),
                    collections(7, "CARROT", "SEEDS", "NETHER_WART", "FEATHER", "IRON_INGOT", "SAND", "STRING", "GUNPOWDER", "ROTTEN_FLESH"),
                    collections(6, "MELON_SLICE", "PUMPKIN", "LEATHER", "GOLD_INGOT", "DIAMOND", "LAPIS_LAZULI", "OBSIDIAN", "ICE", "RAW_FISH"),
                    collections(5, "COAL", "EMERALD", "CACTUS", "COCOA_BEANS", "RED_MUSHROOM", "RABBIT", "BONE", "SLIME_BALL", "SPIDER_EYE",
                            "RAW_SALMON", "TROPICAL_FISH", "PUFFERFISH", "INK_SAC", "LILY_PAD", "PRISMARINE_CRYSTALS"),
                    collections(4, "END_STONE", "PRISMARINE_SHARD"),
                    collections(3, "MITHRIL", "ENDER_PEARL"),
                    collections(2, "CLAY_BALL", "SPONGE")),
            topic("Minions", Material.CRAFTING_TABLE,
                    minions(9, "COBBLESTONE", "WHEAT"),
                    minions(7, "COAL", "GRAVEL", "CARROT", "POTATO", "SUGAR_CANE", "PIG", "CHICKEN", "ZOMBIE"),
                    minions(5, "IRON", "GOLD", "DIAMOND", "LAPIS", "REDSTONE", "EMERALD", "OBSIDIAN", "ENDSTONE", "SAND", "CLAY", "MELON",
                            "PUMPKIN", "MUSHROOM", "CACTUS", "COCOA_BEANS", "NETHER_WART", "FISHING", "SKELETON", "CREEPER", "SPIDER",
                            "CAVE_SPIDER", "ENDERMAN", "SLIME", "COW", "SHEEP", "RABBIT", "OAK", "SPRUCE", "BIRCH", "JUNGLE", "ACACIA",
                            "DARK_OAK"),
                    minions(3, "MITHRIL"),
                    minions(1, "SNOW")),
            topic("Essence Shops", Material.NETHER_WART, steps("essence-DRAGON-ONE_PUNCH-2", "essence-DRAGON-ZEALUCK-2",
                    "essence-DRAGON-ENDER_TRAINING-1", "essence-ICE-SEASON_OF_JOY-2", "essence-ICE-COOLED_FORGES-1",
                    "essence-SPIDER-EMPOWERED_AGILITY-2", "essence-SPIDER-VERMIN_CONTROL-1", "essence-SPIDER-BANE-1",
                    "essence-UNDEAD-BOSS_LUCK-1", "essence-WITHER-FORBIDDEN_HEALTH-1", "essence-WITHER-FORBIDDEN_DEFENSE-1",
                    "essence-WITHER-FORBIDDEN_SPEED-1", "essence-WITHER-FORBIDDEN_INTELLIGENCE-1", "essence-WITHER-FORBIDDEN_STRENGTH-1",
                    "essence-WITHER-FORBIDDEN_BLESSING-1", "essence-GOLD-TREASURE_OF_THE_EARTH-1", "essence-GOLD-EAGER_MINER-1",
                    "essence-GOLD-UNBREAKING-1", "essence-DIAMOND-UNDER_PRESSURE-1", "essence-DIAMOND-RETURN_TO_SENDER-1")))),
    SKILLED("Mid Game", Material.ORANGE_STAINED_GLASS_PANE, List.of(
            skills(32, FARMING, MINING, COMBAT, FORAGING, FISHING, ENCHANTING, ALCHEMY, CARPENTRY, TAMING),
            slayers(slayer(REVENANT_HORROR, 7), slayer(TARANTULA_BROODFATHER, 7), slayer(SVEN_PACKMASTER, 7),
                    slayer(VOIDGLOOM_SERAPH, 3), slayer(RIFTSTALKER_BLOODFIEND, 3)),
            slayerBosses(boss(REVENANT_HORROR, SlayerTier.V), boss(TARANTULA_BROODFATHER, SlayerTier.IV), boss(SVEN_PACKMASTER, SlayerTier.IV),
                    boss(VOIDGLOOM_SERAPH, SlayerTier.II), boss(RIFTSTALKER_BLOODFIEND, SlayerTier.II)),
            dungeons(19, 15, "dungeon-NORMAL-FLOOR_FIVE"))),
    EXPERT("Late Game", Material.RED_STAINED_GLASS_PANE, List.of(
            skills(40, FARMING, MINING, COMBAT, FORAGING, FISHING, ENCHANTING, ALCHEMY, CARPENTRY, TAMING),
            slayers(slayer(REVENANT_HORROR, 8), slayer(TARANTULA_BROODFATHER, 8), slayer(SVEN_PACKMASTER, 8),
                    slayer(VOIDGLOOM_SERAPH, 6), slayer(RIFTSTALKER_BLOODFIEND, 5), slayer(INFERNO_DEMONLORD, 2)),
            slayerBosses(boss(VOIDGLOOM_SERAPH, SlayerTier.IV), boss(RIFTSTALKER_BLOODFIEND, SlayerTier.IV), boss(INFERNO_DEMONLORD, SlayerTier.II)),
            dungeons(30, 25),
            topic("Heart of the Mountain", Material.PRISMARINE_CRYSTALS, steps("heart-of-the-mountain-6", "core-of-the-mountain-3")),
            bestiary(150),
            topic("Kuudra", Material.MAGMA_CREAM, steps("kuudra-BASIC", "kuudra-HOT")),
            topic("The Dojo", Material.STICK, steps("dojo-belt-BLUE", "dojo-belt-BROWN", "dojo-belt-BLACK")))),
    PROFESSIONAL("Very Late Game", Material.PURPLE_STAINED_GLASS_PANE, List.of(
            skills(50, FARMING, MINING, COMBAT, FORAGING, FISHING, ENCHANTING, ALCHEMY, CARPENTRY, TAMING),
            slayers(slayer(VOIDGLOOM_SERAPH, 9), slayer(INFERNO_DEMONLORD, 6)),
            slayerBosses(boss(INFERNO_DEMONLORD, SlayerTier.IV)),
            dungeons(40, 35, "dungeon-NORMAL-FLOOR_SEVEN", "dungeon-MASTER-FLOOR_THREE"),
            topic("Heart of the Mountain", Material.PRISMARINE_CRYSTALS, steps("heart-of-the-mountain-7")),
            topic("Kuudra", Material.MAGMA_CREAM, steps("kuudra-BURNING", "kuudra-FIERY")))),
    MASTER("End Game", Material.MAGENTA_STAINED_GLASS_PANE, List.of(
            skills(60, TAMING, FARMING, MINING, COMBAT, ENCHANTING),
            slayers(slayer(INFERNO_DEMONLORD, 9)),
            dungeons(50, 50, "dungeon-MASTER-FLOOR_SEVEN"),
            topic("Heart of the Mountain", Material.PRISMARINE_CRYSTALS, steps("core-of-the-mountain-7")),
            topic("Kuudra", Material.MAGMA_CREAM, steps("kuudra-INFERNAL"))));

    private static final double SHARE_TO_OPEN_NEXT = 0.5;

    private final String gamePhase;
    private final Material glassMaterial;
    private final List<Topic> topics;

    LevelsGuide(String gamePhase, Material glassMaterial, List<Topic> topics) {
        this.gamePhase = gamePhase;
        this.glassMaterial = glassMaterial;
        this.topics = topics.stream().filter(topic -> !topic.tasks().isEmpty()).toList();
    }

    @Override
    public String toString() {
        return StringUtility.toNormalCase(name());
    }

    public int getTaskCount() {
        return topics.stream().mapToInt(topic -> topic.tasks().size()).sum();
    }

    public int countCompleted(SkyBlockPlayer player) {
        return topics.stream().mapToInt(topic -> topic.countCompleted(player)).sum();
    }

    public boolean isUnlocked(SkyBlockPlayer player) {
        if (ordinal() == 0) return true;
        LevelsGuide previous = values()[ordinal() - 1];
        return previous.isUnlocked(player) && previous.countCompleted(player) >= previous.getTaskCount() * SHARE_TO_OPEN_NEXT;
    }

    public static LevelsGuide currentStage(SkyBlockPlayer player) {
        LevelsGuide current = STARTER;
        for (LevelsGuide stage : values()) {
            if (stage.isUnlocked(player)) current = stage;
        }
        return current;
    }

    public record Topic(String name, Material icon, List<Task> tasks) {
        public int countCompleted(SkyBlockPlayer player) {
            return (int) tasks.stream().filter(task -> task.completed().test(player)).count();
        }
    }

    public record Task(String name, Predicate<SkyBlockPlayer> completed) {
    }

    @SafeVarargs
    private static Topic topic(String name, Material icon, List<Task>... tasks) {
        return new Topic(name, icon, Arrays.stream(tasks).flatMap(List::stream).toList());
    }

    private static Topic skills(int level, SkillCategories... skills) {
        return topic("Skills", Material.DIAMOND_SWORD, steps(Arrays.stream(skills).map(skill -> "skill-" + skill.name() + "-" + level)));
    }

    private static Topic slayers(String... levels) {
        return topic("Slayer", Material.ROTTEN_FLESH, steps(levels));
    }

    private static String slayer(SlayerType type, int level) {
        return SkyBlockLevelCause.slayerKey(type, level);
    }

    private static Topic slayerBosses(String... bosses) {
        return topic("Slayer Bosses", Material.IRON_SWORD, steps(bosses));
    }

    private static String boss(SlayerType type, SlayerTier tier) {
        return "slayer-boss-" + type.name() + "-" + tier.name();
    }

    private static Topic dungeons(int catacombs, int classes, String... floors) {
        return topic("Dungeons", Material.WITHER_SKELETON_SKULL, steps("catacombs-level-" + catacombs),
                steps(Stream.of("HEALER", "MAGE", "BERSERK", "ARCHER", "TANK").map(type -> "class-" + type + "-" + classes)), steps(floors));
    }

    private static Topic bestiary(int milestone) {
        return topic("Bestiary", Material.WRITTEN_BOOK, List.of(new Task("Bestiary Milestone " + milestone,
                player -> player.getSkyBlockExperience().getCounter(SkyBlockLevelCounter.BESTIARY_TIERS) >= milestone * 10L)));
    }

    private static List<Task> collections(int tier, String... items) {
        return steps(Arrays.stream(items).map(item -> "collection-" + item + "-" + (tier - 1)));
    }

    private static List<Task> minions(int tier, String... minions) {
        return steps(Arrays.stream(minions).map(minion -> "minion-" + minion + "-" + tier));
    }

    private static Topic accessories(String... accessories) {
        return topic("Accessories", Material.HOPPER, Arrays.stream(accessories).map(ItemType::valueOf)
                .map(type -> new Task(type.getDisplayName(), player -> player.getAccessoryBag().hasDiscoveredAccessory(type))).toList());
    }

    private static Topic pets(String... pets) {
        return topic("Pets", Material.BONE, Arrays.stream(pets).map(ItemType::valueOf)
                .map(type -> new Task(type.getDisplayName(), player -> player.getPetData().getPet(type) != null)).toList());
    }

    private static List<Task> steps(String... keys) {
        return steps(Arrays.stream(keys));
    }

    /** Tasks for things the server does not have are left out. */
    private static List<Task> steps(Stream<String> keys) {
        List<Task> tasks = new ArrayList<>();
        keys.map(SkyBlockLevelTask::getStep).forEach(step -> {
            if (step == null) return;
            tasks.add(new Task(step.name(), player -> player.getSkyBlockExperience().hasExperienceFor(step.cause())));
        });
        return tasks;
    }
}
