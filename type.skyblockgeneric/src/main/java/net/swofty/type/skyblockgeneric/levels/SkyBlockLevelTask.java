package net.swofty.type.skyblockgeneric.levels;

import lombok.Getter;
import net.minestom.server.item.Material;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointSkyBlockExperience.PlayerSkyBlockExperience;
import net.swofty.type.skyblockgeneric.levels.abstr.SkyBlockLevelCauseAbstr;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Supplier;

import static net.swofty.type.skyblockgeneric.levels.SkyBlockLevelCategory.*;

/** Every way to earn SkyBlock XP. Tasks whose system does not exist yet have steps that nothing can complete. */
@Getter
public enum SkyBlockLevelTask {
    SKILL_LEVEL_UP(CORE, "Skill Level Up", Material.DIAMOND_SWORD, "Level up your Skills.", SkyBlockLevelSteps::skills),
    MUSEUM_PROGRESSION(CORE, "Museum Progression", Material.LEATHER_CHESTPLATE, "Donate items to your Museum.",
            SkyBlockLevelCounter.MUSEUM_DONATIONS),
    FAIRY_SOULS(CORE, "Fairy Souls", Material.PLAYER_HEAD, "Exchange Fairy Souls with Tia the Fairy in the Hub.",
            SkyBlockLevelSteps::fairySouls),
    ACCESSORY_BAG(CORE, "Accessory Bag", Material.HOPPER, "Gain SkyBlock XP for every point of Magical Power in your Accessory Bag.",
            SkyBlockLevelCounter.MAGICAL_POWER),
    PET_SCORE(CORE, "Pet Score", Material.BONE, "Gain SkyBlock XP for every point of Pet Score.", SkyBlockLevelCounter.PET_SCORE),
    COLLECTIONS(CORE, "Collections", Material.PAINTING, "Unlock tiers of your Collections.", SkyBlockLevelSteps::collections),
    CRAFT_MINIONS(CORE, "Craft Minions", Material.CRAFTING_TABLE, "Craft unique Minions.", SkyBlockLevelSteps::minions),
    BANK_UPGRADES(CORE, "Bank Upgrades", Material.GOLD_BLOCK, "Upgrade your bank account.", SkyBlockLevelSteps::bankUpgrades),
    FAST_TRAVELS(CORE, "Fast Travels Unlocked", Material.MAP, "Consume Travel Scrolls to unlock Fast Travels.",
            SkyBlockLevelSteps::fastTravels),

    MINING_FIESTA(EVENT, "Mining Fiesta", Material.GOLDEN_PICKAXE, "Mine ores during a Mining Fiesta. Every 5,000 ores count.",
            SkyBlockLevelCounter.MINING_FIESTA_ORES),
    FISHING_FESTIVAL(EVENT, "Fishing Festival", Material.FISHING_ROD, "Kill sharks during a Fishing Festival. Every 50 sharks count.",
            SkyBlockLevelCounter.FISHING_FESTIVAL_SHARKS),
    JACOBS_CONTEST(EVENT, "Jacob's Farming Contest", Material.WHEAT, "Earn a gold medal or better in every crop.",
            SkyBlockLevelSteps::jacobsContest),
    SPOOKY_FESTIVAL(EVENT, "Spooky Festival", Material.JACK_O_LANTERN, "Reach the ranks of the Spooky Festival.",
            SkyBlockLevelSteps::spookyFestival),

    CATACOMBS_LEVEL_UP(DUNGEON, "Catacombs Level Up", Material.WITHER_SKELETON_SKULL, "Level up The Catacombs.",
            SkyBlockLevelSteps::catacombs),
    CLASS_LEVEL_UP(DUNGEON, "Class Level Up", Material.IRON_SWORD, "Level up your Dungeon Classes.", SkyBlockLevelSteps::classes),
    COMPLETE_DUNGEONS(DUNGEON, "Complete Dungeons", Material.TRIPWIRE_HOOK, "Complete the floors of The Catacombs.",
            SkyBlockLevelSteps::dungeonFloors),

    UNDEAD_ESSENCE_SHOP(ESSENCE_SHOP, "Undead Essence Shop", Material.ROTTEN_FLESH, "Buy perks with Undead Essence.",
            () -> SkyBlockLevelSteps.essenceShop("UNDEAD", "Boss Luck", 4, "Looting", 5, "Help of the Fairies", 1,
                    "Health Essence", 5, "Defense Essence", 5, "Strength Essence", 5, "Intelligence Essence", 5, "Critical Essence", 5)),
    WITHER_ESSENCE_SHOP(ESSENCE_SHOP, "Wither Essence Shop", Material.WITHER_SKELETON_SKULL, "Buy perks with Wither Essence.",
            () -> SkyBlockLevelSteps.essenceShop("WITHER", "Forbidden Health", 5, "Forbidden Defense", 5, "Forbidden Speed", 2,
                    "Forbidden Intelligence", 5, "Forbidden Strength", 5, "Forbidden Blessing", 10, "Echos of the Lost", 5)),
    DRAGON_ESSENCE_SHOP(ESSENCE_SHOP, "Dragon Essence Shop", Material.DRAGON_BREATH, "Buy perks with Dragon Essence.",
            () -> SkyBlockLevelSteps.essenceShop("DRAGON", "One Punch", 5, "Recharge", 10, "Rageborn", 5, "Zealuck", 5,
                    "Ender Training", 3, "Infused Dragon", 5, "Two-Headed Strike", 5, "Dragon Piper", 1, "Unbridled Rage", 5)),
    SPIDER_ESSENCE_SHOP(ESSENCE_SHOP, "Spider Essence Shop", Material.SPIDER_EYE, "Buy perks with Spider Essence.",
            () -> SkyBlockLevelSteps.essenceShop("SPIDER", "Empowered Agility", 10, "Vermin Control", 5, "Bane", 5,
                    "Spider Training", 3, "Toxophilite", 5)),
    ICE_ESSENCE_SHOP(ESSENCE_SHOP, "Ice Essence Shop", Material.ICE, "Buy perks with Ice Essence.",
            () -> SkyBlockLevelSteps.essenceShop("ICE", "Cold Efficiency", 5, "Cooled Forges", 5, "Frozen Skin", 5,
                    "Season of Joy", 10, "Drake Piper", 1)),
    CRIMSON_ESSENCE_SHOP(ESSENCE_SHOP, "Crimson Essence Shop", Material.BLAZE_POWDER, "Buy perks with Crimson Essence.",
            SkyBlockLevelSteps::crimsonEssenceShop),
    GOLD_ESSENCE_SHOP(ESSENCE_SHOP, "Gold Essence Shop", Material.GOLD_INGOT, "Buy perks with Gold Essence.",
            () -> SkyBlockLevelSteps.essenceShop("GOLD", "Heart of Gold", 5, "Treasure of the Earth", 5, "Dwarven Training", 3,
                    "Unbreaking", 5, "Eager Miner", 10, "Midas Lure", 10)),
    DIAMOND_ESSENCE_SHOP(ESSENCE_SHOP, "Diamond Essence Shop", Material.DIAMOND, "Buy perks with Diamond Essence.",
            () -> SkyBlockLevelSteps.essenceShop("DIAMOND", "Radiant Fisher", 10, "Diamond in the Rough", 5,
                    "Rhinestone Infusion", 10, "Under Pressure", 5, "High Roller", 1, "Return to Sender", 10)),

    SLAYER_LEVEL_UP(SLAYING, "Slayer Level Up", Material.ROTTEN_FLESH, "Level up your Slayers.", SkyBlockLevelSteps::slayerLevels),
    BOSS_COLLECTIONS(SLAYING, "Boss Collections", Material.WITHER_SKELETON_SKULL, "Unlock tiers of your Boss Collections.",
            SkyBlockLevelSteps::bossCollections),
    BESTIARY_PROGRESS(SLAYING, "Bestiary Progress", Material.WRITTEN_BOOK, "Unlock tiers of the families in your Bestiary.",
            SkyBlockLevelCounter.BESTIARY_TIERS),
    MYTHOLOGICAL_KILLS(SLAYING, "Mythological Kills", Material.FILLED_MAP, "Defeat Mythological Creatures. Every 100 kills count.",
            () -> SkyBlockLevelSteps.pending("mythological-kills", "Mythological Kills", 100, 1)),
    SLAY_DRAGONS(SLAYING, "Slay Dragons", Material.DRAGON_EGG, "Defeat every type of dragon in The End.", SkyBlockLevelSteps::dragons),
    DEFEAT_SLAYERS(SLAYING, "Defeat Slayers", Material.DIAMOND_SWORD, "Defeat every tier of the Slayer bosses.",
            SkyBlockLevelSteps::slayerBosses),
    DEFEAT_KUUDRA(SLAYING, "Defeat Kuudra", Material.MAGMA_CREAM, "Defeat every tier of Kuudra.", SkyBlockLevelSteps::kuudra),
    DEFEAT_ARACHNE(SLAYING, "Defeat Arachne", Material.COBWEB, "Defeat both tiers of Arachne.", SkyBlockLevelSteps::arachne),

    HEART_OF_THE_MOUNTAIN(MINING, "Heart of the Mountain", Material.PRISMARINE_CRYSTALS,
            "Unlock tiers of the Heart of the Mountain and collect powder.", SkyBlockLevelSteps::heartOfTheMountain,
            SkyBlockLevelCounter.MITHRIL_POWDER, SkyBlockLevelCounter.GEMSTONE_POWDER, SkyBlockLevelCounter.GLACITE_POWDER),
    CORE_OF_THE_MOUNTAIN(MINING, "Core of the Mountain", Material.REDSTONE_BLOCK, "Upgrade the Core of the Mountain.",
            SkyBlockLevelSteps::coreOfTheMountain),
    COMMISSION_MILESTONES(MINING, "Commission Milestones", Material.PAPER, "Claim Commission Milestones.",
            SkyBlockLevelSteps::commissionMilestones),
    CRYSTAL_NUCLEUS(MINING, "Crystal Nucleus", Material.AMETHYST_CLUSTER, "Complete the Crystal Nucleus.",
            () -> SkyBlockLevelSteps.pending("crystal-nucleus", "Crystal Nucleus", 50, 4)),
    FOSSIL_RESEARCH(MINING, "Fossil Research", Material.BONE_BLOCK, "Donate Fossils.",
            () -> SkyBlockLevelSteps.pending("fossil-research", "Fossils", 8, 10)),
    ROCK_MILESTONES(MINING, "Rock Milestones", Material.COBBLESTONE, "Mine ores.",
            SkyBlockLevelSteps::rockMilestones, SkyBlockLevelCounter.ORES_MINED),

    GARDEN_LEVEL(FARMING, "Garden Level", Material.GRASS_BLOCK, "Level up your Garden.", SkyBlockLevelSteps::gardenLevels),
    CROP_MILESTONES(FARMING, "Crop Milestones", Material.WHEAT, "Reach Crop Milestones on your Garden.",
            SkyBlockLevelSteps::cropMilestones),
    CROP_UPGRADES(FARMING, "Crop Upgrades", Material.HAY_BLOCK, "Upgrade the crops of your Garden.", SkyBlockLevelSteps::cropUpgrades),
    VISITOR_MILESTONES(FARMING, "Visitor Milestones", Material.EMERALD, "Serve the visitors of your Garden.",
            SkyBlockLevelSteps::visitorMilestones),
    GARDEN_PLOTS(FARMING, "Unlocked Plots", Material.OAK_FENCE, "Unlock the plots of your Garden.", SkyBlockLevelSteps::gardenPlots),
    ANITA_SHOP_UPGRADES(FARMING, "Anita's Shop Upgrades", Material.GOLD_NUGGET, "Buy the upgrades in Anita's shop.",
            SkyBlockLevelSteps::anitaUpgrades),

    TROPHY_FISH(FISHING, "Trophy Fish", Material.TROPICAL_FISH, "Catch every tier of every Trophy Fish.", SkyBlockLevelSteps::trophyFish),
    DOLPHIN_MILESTONES(FISHING, "Dolphin Milestones", Material.COD, "Kill Sea Creatures.", SkyBlockLevelSteps::dolphinMilestones),

    HEART_OF_THE_FOREST(FORAGING, "Heart of the Forest", Material.OAK_SAPLING, "Unlock tiers of the Heart of the Forest and collect Forest Whispers.",
            SkyBlockLevelSteps::heartOfTheForest, SkyBlockLevelCounter.FOREST_WHISPERS),
    CENTER_OF_THE_FOREST(FORAGING, "Center of the Forest", Material.MANGROVE_WOOD, "Upgrade the Center of the Forest.",
            SkyBlockLevelSteps::centerOfTheForest),

    ACCESSORY_BAG_UPGRADES(MISCELLANEOUS, "Accessory Bag Upgrades", Material.REDSTONE_BLOCK, "Buy slots for your Accessory Bag from Jacobus.",
            SkyBlockLevelSteps::accessoryBagUpgrades),
    CONSUMABLE_ITEMS(MISCELLANEOUS, "Consumable Items", Material.POTION, "Consume items with permanent effects.",
            SkyBlockLevelSteps::consumables),
    TIMECHARMS(MISCELLANEOUS, "Timecharms", Material.CLOCK, "Secure Timecharms in the Rift Gallery.",
            () -> SkyBlockLevelSteps.pending("timecharm", "Timecharms", 8, 100)),
    UNLOCKING_POWERS(MISCELLANEOUS, "Unlocking Powers", Material.BLAZE_POWDER, "Learn Stone Powers from Maxwell.", SkyBlockLevelSteps::powers),
    THE_DOJO(MISCELLANEOUS, "The Dojo", Material.STICK, "Earn the belts of the Dojo.", SkyBlockLevelSteps::dojo),
    HARP_SONGS(MISCELLANEOUS, "Harp Songs", Material.NOTE_BLOCK, "Play songs on Melody's Harp.", SkyBlockLevelSteps::harpSongs),
    ABIPHONE_CONTACTS(MISCELLANEOUS, "Abiphone Contacts", Material.BELL, "Add contacts to your Abiphone.",
            SkyBlockLevelCounter.ABIPHONE_CONTACTS),
    COMMUNITY_SHOP_UPGRADES(MISCELLANEOUS, "Community Shop Upgrades", Material.EMERALD, "Buy profile upgrades in the Community Shop.",
            SkyBlockLevelSteps::communityUpgrades),
    PERSONAL_BANK_UPGRADES(MISCELLANEOUS, "Personal Bank Upgrades", Material.GOLD_INGOT, "Upgrade your Personal Bank.",
            SkyBlockLevelSteps::personalBank),
    UPGRADED_RELAYS(MISCELLANEOUS, "Upgraded Relays", Material.REPEATER, "Repair the relays for the Operator Chip.",
            () -> SkyBlockLevelSteps.pending("relay", "Relays", 9, 5)),
    COLLECT_MOB_TYPES(MISCELLANEOUS, "Collect Mob Types", Material.ZOMBIE_HEAD, "Collect every Mob Type.", SkyBlockLevelSteps::mobTypes),
    FACTION_REPUTATION(MISCELLANEOUS, "Faction Reputation", Material.NETHERRACK, "Gain reputation with a faction of the Crimson Isle.",
            SkyBlockLevelSteps::factionReputation),

    COMPLETE_OBJECTIVES(STORY, "Complete Objectives", Material.WRITABLE_BOOK, "Complete objectives and quests.",
            SkyBlockLevelSteps::objectives),
    BAYOU_CHAPTERS(STORY, "Backwater Bayou Chapters", Material.LILY_PAD, "Complete the chapters of the Backwater Bayou.",
            SkyBlockLevelSteps::bayouChapters),
    RIFT_GUIDE(STORY, "Rift Guide", Material.MYCELIUM, "Complete the tasks of the Rift Guide.",
            () -> SkyBlockLevelSteps.pending("rift-guide", "Rift Guide", 119, 3));

    private static final Map<SkyBlockLevelCauseAbstr, SkyBlockLevelTask> BY_CAUSE = new IdentityHashMap<>();
    private static final Map<String, SkyBlockLevelStep> STEPS = new HashMap<>();

    private final SkyBlockLevelCategory category;
    private final String displayName;
    private final Material icon;
    private final String description;
    private final Supplier<List<SkyBlockLevelStep>> stepSupplier;
    private final List<SkyBlockLevelCounter> counters;
    private List<SkyBlockLevelStep> steps = List.of();
    private double maximumXp;

    SkyBlockLevelTask(SkyBlockLevelCategory category, String displayName, Material icon, String description,
                      SkyBlockLevelCounter counter) {
        this(category, displayName, icon, description, List::of, counter);
    }

    SkyBlockLevelTask(SkyBlockLevelCategory category, String displayName, Material icon, String description,
                      Supplier<List<SkyBlockLevelStep>> stepSupplier, SkyBlockLevelCounter... counters) {
        this.category = category;
        this.displayName = displayName;
        this.icon = icon;
        this.description = description;
        this.stepSupplier = stepSupplier;
        this.counters = List.of(counters);
    }

    /** Builds the steps from the registries of the server, which have to be loaded by now. */
    static void registerAll(BiConsumer<String, SkyBlockLevelCauseAbstr> causes) {
        BY_CAUSE.clear();
        STEPS.clear();
        for (SkyBlockLevelTask task : values()) {
            task.steps = List.copyOf(task.stepSupplier.get());
            task.steps.forEach(step -> {
                causes.accept(step.key(), step.cause());
                BY_CAUSE.put(step.cause(), task);
                STEPS.put(step.key(), step);
            });
            task.maximumXp = task.steps.stream().mapToDouble(step -> step.cause().xpReward()).sum()
                    + task.counters.stream().mapToDouble(SkyBlockLevelCounter::getMaximumXp).sum();
        }
    }

    public static @Nullable SkyBlockLevelTask of(SkyBlockLevelCauseAbstr cause) {
        return BY_CAUSE.get(cause);
    }

    static @Nullable SkyBlockLevelStep getStep(String key) {
        return STEPS.get(key);
    }

    /** Whether there is a point at which nothing is left to gain. */
    public boolean isCapped() {
        return counters.stream().allMatch(SkyBlockLevelCounter::isCapped);
    }

    public double getXp(PlayerSkyBlockExperience experience) {
        return steps.stream().filter(step -> experience.hasExperienceFor(step.cause()))
                .mapToDouble(step -> step.cause().xpReward()).sum()
                + counters.stream().mapToDouble(counter -> counter.xp(experience.getCounter(counter))).sum();
    }

    /** How much of the task is done, from 0 to 1. Uncapped tasks have no such share. */
    public double getProgress(PlayerSkyBlockExperience experience) {
        return isCapped() && maximumXp > 0 ? Math.min(1, getXp(experience) / maximumXp) : 0;
    }

    /** How much of all capped tasks the player has done, from 0 to 1. */
    public static double getTotalProgress(PlayerSkyBlockExperience experience) {
        double done = 0, total = 0;
        for (SkyBlockLevelTask task : values()) {
            if (!task.isCapped()) continue;
            done += Math.min(task.maximumXp, task.getXp(experience));
            total += task.maximumXp;
        }
        return total == 0 ? 0 : done / total;
    }

    public List<String> getGroups() {
        return steps.stream().map(SkyBlockLevelStep::group).distinct().toList();
    }

    public List<SkyBlockLevelStep> getSteps(String group) {
        return steps.stream().filter(step -> step.group().equals(group)).toList();
    }
}
