package net.swofty.type.skyblockgeneric.levels;

import lombok.experimental.UtilityClass;
import net.swofty.commons.StringUtility;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.dungeons.catacombs.CatacombsFloor;
import net.swofty.dungeons.catacombs.CatacombsLevels;
import net.swofty.dungeons.catacombs.CatacombsMode;
import net.swofty.dungeons.catacombs.classes.DungeonClassType;
import net.swofty.type.generic.data.datapoints.DatapointInteger;
import net.swofty.type.generic.data.datapoints.DatapointStringList;
import net.swofty.type.skyblockgeneric.accessory.AccessoryBagService;
import net.swofty.type.skyblockgeneric.accessory.BagPower;
import net.swofty.type.skyblockgeneric.bank.BankAccountTier;
import net.swofty.type.skyblockgeneric.bank.PersonalBankService;
import net.swofty.type.skyblockgeneric.collection.CollectionCategories;
import net.swofty.type.skyblockgeneric.collection.CollectionCategory;
import net.swofty.type.skyblockgeneric.community.CommunityUpgrade;
import net.swofty.type.skyblockgeneric.community.CommunityUpgrades;
import net.swofty.type.skyblockgeneric.crimson.CrimsonEssencePerk;
import net.swofty.type.skyblockgeneric.crimson.CrimsonFaction;
import net.swofty.type.skyblockgeneric.crimson.CrimsonIsleService;
import net.swofty.type.skyblockgeneric.crimson.DojoBelt;
import net.swofty.type.skyblockgeneric.crimson.KuudraCollection;
import net.swofty.type.skyblockgeneric.crimson.KuudraProgress;
import net.swofty.type.skyblockgeneric.crimson.ReputationTier;
import net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointCommissions;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointExperimentation;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointGardenCore;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointGardenGreenhouse;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointHOTM;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointMinionData;
import net.swofty.type.skyblockgeneric.entity.mob.MobType;
import net.swofty.type.skyblockgeneric.farming.contest.ContestBracket;
import net.swofty.type.skyblockgeneric.farming.contest.JacobContests;
import net.swofty.type.skyblockgeneric.fishing.bayou.BayouChapter;
import net.swofty.type.skyblockgeneric.fishing.bayou.BayouChapterService;
import net.swofty.type.skyblockgeneric.fishing.catches.TrophyTier;
import net.swofty.type.skyblockgeneric.fishing.registry.FishingRegistry;
import net.swofty.type.skyblockgeneric.fishing.registry.TrophyFishDefinition;
import net.swofty.type.skyblockgeneric.garden.GardenData;
import net.swofty.type.skyblockgeneric.item.set.KuudraTier;
import net.swofty.type.skyblockgeneric.levels.causes.CollectionLevelCause;
import net.swofty.type.skyblockgeneric.levels.causes.MissionLevelCause;
import net.swofty.type.skyblockgeneric.levels.causes.SkillLevelCause;
import net.swofty.type.skyblockgeneric.minion.MinionRegistry;
import net.swofty.type.skyblockgeneric.mission.MissionData;
import net.swofty.type.skyblockgeneric.skilltree.HotmService;
import net.swofty.type.skyblockgeneric.skill.SkillCategories;
import net.swofty.type.skyblockgeneric.slayer.SlayerDefinition;
import net.swofty.type.skyblockgeneric.slayer.SlayerLevelReward;
import net.swofty.type.skyblockgeneric.slayer.SlayerRegistry;
import net.swofty.type.skyblockgeneric.slayer.SlayerTier;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.user.fairysouls.FairySoulExchangeLevels;
import net.swofty.type.skyblockgeneric.warps.TravelScrollType;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Predicate;
import java.util.function.ToIntFunction;
import java.util.function.ToLongFunction;

/** The steps of every {@link SkyBlockLevelTask}, with the amounts Hypixel gives for them. */
@UtilityClass
class SkyBlockLevelSteps {
    private static final int[] MINION_TIERS = {1, 1, 1, 1, 1, 1, 2, 3, 4, 6, 12, 24};
    private static final int[] BANK_UPGRADES = {20, 25, 30, 35, 40, 50};
    private static final int[] PERSONAL_BANK = {25, 35, 50};
    private static final int[] ESSENCE_PERK = {2, 2, 3, 5, 7, 8, 8, 8, 9, 10};
    private static final int[] SLAYER_BOSSES = {25, 25, 50, 50, 75};
    private static final int[] BOSS_COLLECTION = {15, 15, 15, 25, 25, 25, 25};
    private static final int[] CORE_OF_THE_MOUNTAIN = {25, 35, 50, 65, 75, 100, 125, 150, 175, 200};
    private static final int[] COMMISSION_MILESTONES = {20, 30, 30, 50, 50, 75};
    private static final int[] HEART_OF_THE_FOREST = {35, 45, 60, 75, 90, 110, 130};
    private static final int[] DOJO_BELTS = {20, 30, 50, 75, 100, 150};
    private static final int[] ROCK_MILESTONES = {2_500, 7_500, 20_000, 100_000, 250_000};
    private static final int[] DOLPHIN_MILESTONES = {250, 1_000, 2_500, 5_000, 10_000};
    private static final List<String> PET_RARITIES = List.of("Common", "Uncommon", "Rare", "Epic", "Legendary");
    private static final List<String> CONTEST_CROPS = List.of("Wheat", "Carrot", "Potato", "Pumpkin", "Sugar Cane", "Melon",
            "Cactus", "Cocoa Beans", "Mushroom", "Nether Wart", "Sunflower", "Moonflower", "Wild Rose");
    private static final List<String> GARDEN_CROPS = List.of("WHEAT", "CARROT", "POTATO", "PUMPKIN", "SUGAR_CANE", "MELON_SLICE",
            "CACTUS", "COCOA_BEANS", "MUSHROOM", "NETHER_WART", "MOONFLOWER", "SUNFLOWER", "WILD_ROSE");

    static List<SkyBlockLevelStep> skills() {
        List<SkyBlockLevelStep> steps = new ArrayList<>();
        for (SkillCategories skill : SkillCategories.values()) {
            for (int level = 1; level <= skill.asCategory().getHighestLevel(); level++) {
                int required = level;
                steps.add(new SkyBlockLevelStep("skill-" + skill.name() + "-" + level, new SkillLevelCause(skill, level),
                        skill.toString(), skill + " Skill " + roman(level),
                        player -> player.getSkills().getCurrentLevel(skill) >= required));
            }
        }
        steps.removeIf(step -> step.cause().xpReward() <= 0);
        return steps;
    }

    /** Fairy soul exchanges have always been stored counting from zero. */
    static List<SkyBlockLevelStep> fairySouls() {
        return levels("fairy-soul-exchange", "Fairy Souls", 0,
                Arrays.stream(FairySoulExchangeLevels.values()).mapToInt(level -> (int) level.getSkyBlockXP()).toArray(),
                player -> player.getFairySouls().getExchangedFairySouls().size() / 5);
    }

    static List<SkyBlockLevelStep> collections() {
        List<SkyBlockLevelStep> steps = new ArrayList<>();
        for (CollectionCategory category : CollectionCategories.getCategories()) {
            for (CollectionCategory.ItemCollection collection : category.getCollections()) {
                for (CollectionCategory.ItemCollectionReward reward : collection.rewards()) {
                    ItemType type = collection.type();
                    int tier = collection.getPlacementOf(reward);
                    steps.add(new SkyBlockLevelStep("collection-" + type.name() + "-" + tier, new CollectionLevelCause(type, tier),
                            type.getDisplayName(), type.getDisplayName() + " " + roman(tier + 1),
                            player -> player.getCollection().get(type) >= reward.requirement()));
                }
            }
        }
        return steps;
    }

    static List<SkyBlockLevelStep> minions() {
        List<SkyBlockLevelStep> steps = new ArrayList<>();
        for (MinionRegistry minion : MinionRegistry.values()) {
            String name = minion.getItemType().getDisplayName();
            for (int tier = 1; tier <= Math.min(minion.asSkyBlockMinion().getTiers().size(), MINION_TIERS.length); tier++) {
                // The Cobblestone Minion the tutorial hands out is the one craft Hypixel gives nothing for.
                if (minion == MinionRegistry.COBBLESTONE && tier == 1) continue;
                int crafted = tier;
                steps.add(SkyBlockLevelStep.of("minion-" + minion.name() + "-" + tier, MINION_TIERS[tier - 1],
                        name, name + " " + roman(tier), player -> hasCrafted(player, minion, crafted)));
            }
        }
        return steps;
    }

    private static boolean hasCrafted(SkyBlockPlayer player, MinionRegistry minion, int tier) {
        return player.getSkyblockDataHandler().get(SkyBlockDataHandler.Data.MINION_DATA, DatapointMinionData.class).getValue()
                .craftedMinions().stream().anyMatch(crafted -> crafted.getKey().equals(minion.name()) && crafted.getValue().contains(tier));
    }

    static List<SkyBlockLevelStep> bankUpgrades() {
        List<SkyBlockLevelStep> steps = new ArrayList<>();
        for (BankAccountTier tier : BankAccountTier.values()) {
            if (tier == BankAccountTier.STARTER) continue;
            steps.add(SkyBlockLevelStep.of("bank-upgrade-" + tier.name(), BANK_UPGRADES[tier.ordinal() - 1],
                    StringUtility.toNormalCase(tier.name()) + " Account",
                    player -> PersonalBankService.data(player).getAccountTier().compareTo(tier) >= 0));
        }
        return steps;
    }

    static List<SkyBlockLevelStep> personalBank() {
        return levels("personal-bank-upgrade", "Personal Bank Upgrade", 1, PERSONAL_BANK,
                player -> PersonalBankService.data(player).getPersonalBankLevel());
    }

    static List<SkyBlockLevelStep> fastTravels() {
        return Arrays.stream(TravelScrollType.values())
                .map(scroll -> SkyBlockLevelStep.of("fast-travel-" + scroll.name(), 15, StringUtility.toNormalCase(scroll.name()),
                        player -> player.getSkyblockDataHandler().get(SkyBlockDataHandler.Data.USED_SCROLLS, DatapointStringList.class)
                                .getValue().contains(scroll.getInternalName()))).toList();
    }

    static List<SkyBlockLevelStep> jacobsContest() {
        return CONTEST_CROPS.stream().map(crop -> SkyBlockLevelStep.of("jacobs-contest-" + key(crop), 10, crop,
                player -> JacobContests.hasReached(player, crop.equals("Melon") ? "MELON_SLICE" : key(crop), ContestBracket.GOLD))).toList();
    }

    static List<SkyBlockLevelStep> spookyFestival() {
        return List.of(
                SkyBlockLevelStep.of("spooky-festival-wood", 10, "Wood Rank", null),
                SkyBlockLevelStep.of("spooky-festival-stone", 20, "Stone Rank", null),
                SkyBlockLevelStep.of("spooky-festival-iron", 30, "Iron Rank", null),
                SkyBlockLevelStep.of("spooky-festival-gold", 40, "Gold Rank", null),
                SkyBlockLevelStep.of("spooky-festival-diamond", 50, "Diamond Rank", null),
                SkyBlockLevelStep.of("spooky-festival-emerald", 75, "Emerald Rank", null));
    }

    static List<SkyBlockLevelStep> catacombs() {
        int[] xp = new int[CatacombsLevels.MAX_LEVEL];
        for (int level = 1; level <= xp.length; level++) xp[level - 1] = level < 40 ? 20 : 40;
        return levels("catacombs-level", "The Catacombs", 1, xp, player -> player.getDungeonData().catacombsLevel());
    }

    static List<SkyBlockLevelStep> classes() {
        int[] xp = new int[CatacombsLevels.MAX_LEVEL];
        Arrays.fill(xp, 4);
        return Arrays.stream(DungeonClassType.values())
                .flatMap(type -> levels("class-" + type.name(), type.displayName(), 1, xp,
                        player -> player.getDungeonData().classLevel(type)).stream()).toList();
    }

    static List<SkyBlockLevelStep> dungeonFloors() {
        List<SkyBlockLevelStep> steps = new ArrayList<>();
        for (CatacombsMode mode : CatacombsMode.values()) {
            for (CatacombsFloor floor : CatacombsFloor.values()) {
                if (!floor.supports(mode)) continue;
                boolean master = mode == CatacombsMode.MASTER;
                steps.add(SkyBlockLevelStep.of("dungeon-" + mode.name() + "-" + floor.name(),
                        master ? 50 : floor.compareTo(CatacombsFloor.FLOOR_FIVE) >= 0 ? 30 : 20,
                        master ? "Master Mode" : "The Catacombs", (master ? "Master Mode " : "") + floor.displayName(),
                        player -> player.getDungeonData().completions(floor, mode) > 0));
            }
        }
        return steps;
    }

    /** @param perks the name of every perk followed by its highest level */
    static List<SkyBlockLevelStep> essenceShop(String essence, Object... perks) {
        List<SkyBlockLevelStep> steps = new ArrayList<>();
        for (int index = 0; index < perks.length; index += 2) {
            steps.addAll(essencePerk(essence, (String) perks[index], (int) perks[index + 1], null));
        }
        return steps;
    }

    static List<SkyBlockLevelStep> crimsonEssenceShop() {
        return Arrays.stream(CrimsonEssencePerk.values())
                .flatMap(perk -> essencePerk("CRIMSON", perk.getDisplayName(), perk.getMaximumLevel(), perk::getLevel).stream()).toList();
    }

    private static List<SkyBlockLevelStep> essencePerk(String essence, String perk, int maximumLevel,
                                                       @Nullable ToIntFunction<SkyBlockPlayer> level) {
        return levels("essence-" + essence + "-" + key(perk), perk, 1, Arrays.copyOf(ESSENCE_PERK, maximumLevel), level);
    }

    static List<SkyBlockLevelStep> slayerLevels() {
        List<SkyBlockLevelStep> steps = new ArrayList<>();
        for (SlayerDefinition slayer : SlayerRegistry.all()) {
            for (SlayerLevelReward reward : slayer.levels()) {
                if (reward.skyblockXp() <= 0) continue;
                String name = slayer.type().categoryName() + " Slayer";
                steps.add(SkyBlockLevelStep.of(SkyBlockLevelCause.slayerKey(slayer.type(), reward.level()), reward.skyblockXp(),
                        name, name + " " + roman(reward.level()),
                        player -> slayer.levelForXp(player.getSlayerData().progress(slayer.type()).getXp()) >= reward.level()));
            }
        }
        return steps;
    }

    static List<SkyBlockLevelStep> slayerBosses() {
        List<SkyBlockLevelStep> steps = new ArrayList<>();
        for (SlayerDefinition slayer : SlayerRegistry.all()) {
            for (SlayerTier tier : SlayerTier.values()) {
                if (!slayer.tiers().containsKey(tier)) continue;
                steps.add(SkyBlockLevelStep.of("slayer-boss-" + slayer.type().name() + "-" + tier.name(), SLAYER_BOSSES[tier.ordinal()],
                        slayer.type().displayName(), slayer.type().displayName() + " " + tier.numeral(),
                        player -> player.getSlayerData().progress(slayer.type()).completions(tier) > 0));
            }
        }
        return steps;
    }

    static List<SkyBlockLevelStep> bossCollections() {
        List<SkyBlockLevelStep> steps = new ArrayList<>();
        for (CatacombsFloor floor : CatacombsFloor.values()) {
            int[] kills = switch (floor) {
                case ENTRANCE -> new int[0];
                case FLOOR_ONE, FLOOR_TWO, FLOOR_THREE -> new int[]{25, 50, 100, 150, 250, 1_000};
                case FLOOR_FOUR -> new int[]{25, 50, 150, 250, 400, 1_000};
                case FLOOR_FIVE, FLOOR_SIX, FLOOR_SEVEN -> new int[]{50, 100, 150, 250, 500, 750, 1_000};
            };
            for (int tier = 0; tier < kills.length; tier++) {
                int required = kills[tier];
                steps.add(SkyBlockLevelStep.of("boss-collection-" + floor.name() + "-" + (tier + 1), BOSS_COLLECTION[tier],
                        floor.bossName(), floor.bossName() + " " + roman(tier + 1),
                        player -> bossKills(player, floor) >= required));
            }
        }
        for (KuudraCollection tier : KuudraCollection.values()) {
            steps.add(SkyBlockLevelStep.of("kuudra-collection-" + tier.name(), tier.getSkyBlockXp(), "Kuudra", "Kuudra " + tier.name(),
                    player -> KuudraProgress.collection(player) >= tier.getRequired()));
        }
        return steps;
    }

    /** A boss defeated in Master Mode counts twice for its collection. */
    private static int bossKills(SkyBlockPlayer player, CatacombsFloor floor) {
        return player.getDungeonData().completions(floor) + 2 * player.getDungeonData().completions(floor, CatacombsMode.MASTER);
    }

    static List<SkyBlockLevelStep> dragons() {
        return List.of("PROTECTOR", "OLD", "WISE", "UNSTABLE", "YOUNG", "STRONG", "SUPERIOR").stream()
                .map(dragon -> SkyBlockLevelStep.of(SkyBlockLevelCause.dragonKey(dragon), dragon.equals("SUPERIOR") ? 50 : 25,
                        StringUtility.toNormalCase(dragon) + " Dragon", null)).toList();
    }

    static List<SkyBlockLevelStep> kuudra() {
        return Arrays.stream(KuudraTier.values())
                .map(tier -> SkyBlockLevelStep.of("kuudra-" + tier.name(), tier.getSkyBlockXp(), tier.getDisplayName() + " Tier",
                        player -> tier.countCompletions(player) > 0)).toList();
    }

    static List<SkyBlockLevelStep> arachne() {
        return List.of(
                SkyBlockLevelStep.of("arachne-1", 20, "Tier I Arachne", player -> player.getBestiaryData().getAmount("ARACHNE_300") > 0),
                SkyBlockLevelStep.of("arachne-2", 40, "Tier II Arachne", player -> player.getBestiaryData().getAmount("ARACHNE_500") > 0));
    }

    static List<SkyBlockLevelStep> heartOfTheMountain() {
        int[] xp = HotmService.definition().tiers().stream().mapToInt(tier -> tier.skyBlockExperienceReward()).toArray();
        return levels("heart-of-the-mountain", "Heart of the Mountain", 1, xp, player -> {
            DatapointHOTM.PlayerHOTMData data = HotmService.data(player);
            return data.getExperience() > 0 ? data.getTier() : 0;
        });
    }

    static List<SkyBlockLevelStep> coreOfTheMountain() {
        return levels("core-of-the-mountain", "Core of the Mountain", 1, CORE_OF_THE_MOUNTAIN, HotmService::coreLevel);
    }

    static List<SkyBlockLevelStep> commissionMilestones() {
        return levels("commission-milestone", "Commission Milestone", 1, COMMISSION_MILESTONES, player -> {
            DatapointCommissions.PlayerCommissionData data = player.getSkyblockDataHandler()
                    .get(SkyBlockDataHandler.Data.COMMISSIONS, DatapointCommissions.class).getValue();
            int claimed = 0;
            while (data.isMilestoneClaimed(claimed + 1)) claimed++;
            return claimed;
        });
    }

    static List<SkyBlockLevelStep> rockMilestones() {
        return petMilestones("rock-milestone", "Ores Mined", ROCK_MILESTONES,
                player -> player.getSkyBlockExperience().getCounter(SkyBlockLevelCounter.ORES_MINED));
    }

    static List<SkyBlockLevelStep> dolphinMilestones() {
        return petMilestones("dolphin-milestone", "Sea Creatures Killed", DOLPHIN_MILESTONES,
                player -> FishingRegistry.getSeaCreatures().stream()
                        .mapToLong(creature -> player.getBestiaryData().getAmount(creature.id())).sum());
    }

    private static List<SkyBlockLevelStep> petMilestones(String key, String unit, int[] required,
                                                         ToLongFunction<SkyBlockPlayer> amount) {
        List<SkyBlockLevelStep> steps = new ArrayList<>();
        for (int index = 0; index < required.length; index++) {
            int needed = required[index];
            steps.add(SkyBlockLevelStep.of(key + "-" + (index + 1), 20,
                    PET_RARITIES.get(index) + ": " + StringUtility.commaify(needed) + " " + unit,
                    player -> amount.applyAsLong(player) >= needed));
        }
        return steps;
    }

    static List<SkyBlockLevelStep> gardenLevels() {
        List<SkyBlockLevelStep> steps = new ArrayList<>();
        for (int level = 2; level <= 15; level++) {
            int required = level;
            steps.add(SkyBlockLevelStep.of("garden-level-" + level, 10, "Garden Level", "Garden Level " + roman(level),
                    player -> garden(player).getLevel() >= required));
        }
        return steps;
    }

    static List<SkyBlockLevelStep> cropMilestones() {
        return GARDEN_CROPS.stream().flatMap(crop -> levels("crop-milestone-" + crop, StringUtility.toNormalCase(crop), 1, repeat(1, 46),
                player -> garden(player).getCropMilestones().getOrDefault(crop, 0)).stream()).toList();
    }

    static List<SkyBlockLevelStep> cropUpgrades() {
        return GARDEN_CROPS.stream().flatMap(crop -> levels("crop-upgrade-" + crop, StringUtility.toNormalCase(crop), 1, repeat(1, 9),
                player -> garden(player).getCropUpgrades().getOrDefault(crop, 0)).stream()).toList();
    }

    static List<SkyBlockLevelStep> visitorMilestones() {
        List<SkyBlockLevelStep> steps = new ArrayList<>(levels("visitor-milestone-UNIQUE_SERVED", "Unique Visitors Served", 1,
                repeat(3, 32), player -> garden(player).getVisitorMilestones().getOrDefault("UNIQUE_SERVED", 0)));
        steps.addAll(levels("visitor-milestone-OFFERS_ACCEPTED", "Offers Accepted", 1,
                repeat(3, 30), player -> garden(player).getVisitorMilestones().getOrDefault("OFFERS_ACCEPTED", 0)));
        return steps;
    }

    static List<SkyBlockLevelStep> dnaMilestones() {
        return levels("dna-milestone", "DNA Milestone", 1, repeat(15, 6), player -> player.getSkyblockDataHandler()
                .get(SkyBlockDataHandler.Data.GARDEN_GREENHOUSE, DatapointGardenGreenhouse.class).getValue().getDnaMilestone());
    }

    static List<SkyBlockLevelStep> gardenPlots() {
        return levels("garden-plot", "Plot", 1, repeat(5, 24),
                player -> (int) garden(player).getUnlockedPlots().stream().filter(plot -> !plot.equals("central")).count());
    }

    private static GardenData.GardenCoreData garden(SkyBlockPlayer player) {
        return player.getSkyblockDataHandler().get(SkyBlockDataHandler.Data.GARDEN_CORE, DatapointGardenCore.class).getValue();
    }

    static List<SkyBlockLevelStep> anitaUpgrades() {
        List<SkyBlockLevelStep> steps = new ArrayList<>(levels("anita-double-drops", "Extra Farming Fortune", 1, repeat(10, 15),
                player -> JacobContests.personal(player).getExtraFarmingFortune()));
        steps.addAll(levels("anita-farming-cap", "Farming Level Cap", 1, repeat(10, 10),
                player -> JacobContests.personal(player).getFarmingLevelCap()));
        return steps;
    }

    static List<SkyBlockLevelStep> trophyFish() {
        List<SkyBlockLevelStep> steps = new ArrayList<>();
        for (TrophyFishDefinition fish : FishingRegistry.getTrophyFish()) {
            for (TrophyTier tier : TrophyTier.values()) {
                steps.add(SkyBlockLevelStep.of(SkyBlockLevelCause.trophyFishKey(fish.id(), tier), 4 << tier.ordinal(),
                        fish.displayName(), fish.displayName() + " " + StringUtility.toNormalCase(tier.name()),
                        player -> Arrays.stream(TrophyTier.values()).filter(caught -> caught.compareTo(tier) >= 0)
                                .anyMatch(caught -> player.getTrophyFishData().getProgress(fish.id()).count(caught) > 0)));
            }
        }
        return steps;
    }

    static List<SkyBlockLevelStep> heartOfTheForest() {
        return levels("heart-of-the-forest", "Heart of the Forest", 1, HEART_OF_THE_FOREST, null);
    }

    static List<SkyBlockLevelStep> accessoryBagUpgrades() {
        return levels("accessory-bag-upgrade", "Accessory Bag Upgrades", 1, repeat(2, AccessoryBagService.MAX_JACOBUS_UPGRADES),
                player -> player.getAccessoryPowers().getJacobusUpgrades());
    }

    static List<SkyBlockLevelStep> consumables() {
        List<SkyBlockLevelStep> steps = new ArrayList<>(levels("reaper-pepper", "Reaper Pepper", 1, repeat(10, 5),
                player -> player.getSkyblockDataHandler().get(SkyBlockDataHandler.Data.REAPER_PEPPERS_EATEN, DatapointInteger.class).getValue()));
        steps.addAll(levels("metaphysical-serum", "Metaphysical Serum", 1, repeat(5, 3),
                player -> player.getSkyblockDataHandler().get(SkyBlockDataHandler.Data.EXPERIMENTATION, DatapointExperimentation.class)
                        .getValue().metaphysicalSerums()));
        steps.addAll(levels("mcgrubbers-burger", "McGrubber's Burger", 1, repeat(5, 5), null));
        steps.addAll(levels("wriggling-larva", "Wriggling Larva", 1, repeat(5, 5), null));
        steps.addAll(levels("refined-jyrre", "Refined Bottle of Jyrre", 1, repeat(2, 5), null));
        steps.addAll(levels("refined-dark-cacao-truffle", "Refined Dark Cacao Truffle", 1, repeat(2, 5), null));
        return steps;
    }

    static List<SkyBlockLevelStep> powers() {
        return Arrays.stream(BagPower.values()).filter(power -> power.getStone() != null)
                .map(power -> SkyBlockLevelStep.of("power-" + power.name(), 15, power.getDisplayName(),
                        player -> player.getAccessoryPowers().getLearned().contains(power))).toList();
    }

    static List<SkyBlockLevelStep> dojo() {
        return Arrays.stream(DojoBelt.values())
                .map(belt -> SkyBlockLevelStep.of("dojo-belt-" + belt.name(), DOJO_BELTS[belt.ordinal()], belt.getDisplayName(),
                        player -> CrimsonIsleService.getData(player).getClaimedBelts().contains(belt))).toList();
    }

    /** Every song pays out in four equal parts, the last one for playing it perfectly. */
    static List<SkyBlockLevelStep> harpSongs() {
        List<SkyBlockLevelStep> steps = new ArrayList<>();
        Object[] songs = {"Hymn to the Joy", 1, "Frère Jacques", 1, "Amazing Grace", 1, "Brahms' Lullaby", 2, "Happy Birthday to You", 2,
                "Greensleeves", 2, "Geothermy?", 4, "Minuet", 4, "Joy to the World", 4, "Godly Imagination", 7, "La Vie en Rose", 7,
                "Through the Campfire", 12, "Pachelbel", 12};
        for (int index = 0; index < songs.length; index += 2) {
            steps.addAll(levels("harp-song-" + (index / 2 + 1), (String) songs[index], 1, repeat((int) songs[index + 1], 4), null));
        }
        return steps;
    }

    /** Only the tiers that cost no Gems are worth SkyBlock XP. */
    static List<SkyBlockLevelStep> communityUpgrades() {
        List<SkyBlockLevelStep> steps = new ArrayList<>();
        for (CommunityUpgrade upgrade : CommunityUpgrade.values()) {
            if (upgrade.getScope() != CommunityUpgrade.Scope.PROFILE) continue;
            for (int tier = 1; tier <= upgrade.getTiers().size(); tier++) {
                if (upgrade.getTiers().get(tier - 1).gems() > 0) continue;
                int required = tier;
                steps.add(SkyBlockLevelStep.of(SkyBlockLevelCause.communityUpgradeKey(upgrade, tier), 10, upgrade.getDisplayName(),
                        upgrade.getDisplayName() + " " + roman(tier), player -> CommunityUpgrades.getLevel(player, upgrade) >= required));
            }
        }
        return steps;
    }

    static List<SkyBlockLevelStep> mobTypes() {
        List<SkyBlockLevelStep> steps = new ArrayList<>();
        for (MobType type : MobType.values()) {
            steps.add(SkyBlockLevelStep.of("mob-type-" + type.name(), 1, type.getDisplayName(),
                    player -> player.getCollectedMobTypesData().hasClaimed(type.name())));
        }
        steps.add(SkyBlockLevelStep.of("mob-types-all", 10, "Every Mob Type",
                player -> Arrays.stream(MobType.values()).allMatch(type -> player.getCollectedMobTypesData().hasClaimed(type.name()))));
        return steps;
    }

    static List<SkyBlockLevelStep> factionReputation() {
        return Arrays.stream(ReputationTier.values()).filter(tier -> tier.getSkyBlockXP() > 0)
                .map(tier -> SkyBlockLevelStep.of("crimson-reputation-" + tier.name(), tier.getSkyBlockXP(), tier.getDisplayName(),
                        player -> Arrays.stream(CrimsonFaction.values()).anyMatch(faction ->
                                CrimsonIsleService.getData(player).getReputation(faction) >= tier.getRequiredReputation()))).toList();
    }

    static List<SkyBlockLevelStep> objectives() {
        List<SkyBlockLevelStep> steps = new ArrayList<>();
        for (String mission : MissionData.getAllMissionIDs()) {
            MissionLevelCause cause = new MissionLevelCause(mission);
            if (cause.xpReward() <= 0) continue;
            String name = MissionData.getMissionClass(mission).getName();
            steps.add(new SkyBlockLevelStep("mission-" + mission, cause, name, name, player -> player.getMissionData().hasCompleted(mission)));
        }
        steps.add(objective("increase_farming_skill_5", "Reach Farming Skill V", player -> player.getSkills().getCurrentLevel(SkillCategories.FARMING) >= 5));
        steps.add(objective("increase_foraging_skill_5", "Reach Foraging Skill V", player -> player.getSkills().getCurrentLevel(SkillCategories.FORAGING) >= 5));
        steps.add(objective("unlock_crop_plot", "Unlock a Garden Plot", player -> garden(player).getUnlockedPlots().size() > 1));
        steps.add(objective("serve_first_customer", "Serve your first Visitor", player -> !garden(player).getServedUniqueVisitors().isEmpty()));
        return steps;
    }

    private static SkyBlockLevelStep objective(String id, String name, Predicate<SkyBlockPlayer> completed) {
        return SkyBlockLevelStep.of("objective-" + id, 5, name, completed);
    }

    static List<SkyBlockLevelStep> bayouChapters() {
        return Arrays.stream(BayouChapter.values()).map(chapter -> SkyBlockLevelStep.of("bayou-chapter-" + chapter.name(),
                chapter.getSkyBlockXp(), "Chapter " + chapter.name(),
                player -> BayouChapterService.isClaimed(player, chapter))).toList();
    }

    /** Steps of a system the server does not have yet. */
    static List<SkyBlockLevelStep> pending(String key, String name, int amount, int xp) {
        return levels(key, name, 1, repeat(xp, amount), null);
    }

    /** @param first the number the stored keys start with */
    private static List<SkyBlockLevelStep> levels(String key, String group, int first, int[] xp,
                                                  @Nullable ToIntFunction<SkyBlockPlayer> reached) {
        List<SkyBlockLevelStep> steps = new ArrayList<>();
        for (int index = 0; index < xp.length; index++) {
            int level = index + 1;
            steps.add(SkyBlockLevelStep.of(key + "-" + (index + first), xp[index], group, group + " " + roman(level),
                    reached == null ? null : player -> reached.applyAsInt(player) >= level));
        }
        return steps;
    }

    private static int[] repeat(int xp, int amount) {
        int[] repeated = new int[amount];
        Arrays.fill(repeated, xp);
        return repeated;
    }

    private static String key(String name) {
        return name.toUpperCase().replaceAll("[^A-Z]+", "_");
    }

    private static String roman(int number) {
        return StringUtility.getAsRomanNumeral(number);
    }
}
