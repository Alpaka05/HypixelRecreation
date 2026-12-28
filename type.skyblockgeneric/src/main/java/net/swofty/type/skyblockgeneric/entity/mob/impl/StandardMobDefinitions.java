package net.swofty.type.skyblockgeneric.entity.mob.impl;

import net.minestom.server.entity.EntityType;
import net.minestom.server.item.Material;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.generic.gui.inventory.item.GUIMaterial;
import net.swofty.type.skyblockgeneric.entity.mob.MobType;
import net.swofty.type.skyblockgeneric.loottable.BestiaryDropRarity;
import net.swofty.type.skyblockgeneric.loottable.MobLootTable;
import net.swofty.type.skyblockgeneric.region.RegionType;

import static net.swofty.type.skyblockgeneric.loottable.BestiaryDropRarity.COMMON;
import static net.swofty.type.skyblockgeneric.loottable.BestiaryDropRarity.LEGENDARY;
import static net.swofty.type.skyblockgeneric.loottable.BestiaryDropRarity.RARE;
import static net.swofty.type.skyblockgeneric.loottable.BestiaryDropRarity.RNGESUS;
import static net.swofty.type.skyblockgeneric.loottable.BestiaryDropRarity.UNCOMMON;

public final class StandardMobDefinitions {
    /** "x0-2" and "x0-6" drops, written as the chance to get any with the amount from one up. */
    private static final double NOT_ZERO_OF_TWO = 200D / 3;
    private static final double NOT_ZERO_OF_SIX = 600D / 7;

    public static final MobDefinition ZOMBIE_VILLAGER = hostile("ZOMBIE_VILLAGER", "Zombie Villager",
            EntityType.ZOMBIE_VILLAGER, 1, 120, 24, 7, 1, 2, RegionType.GRAVEYARD, 1,
            Material.ZOMBIE_VILLAGER_SPAWN_EGG, 15, 4, new MobType[]{MobType.UNDEAD},
            drop(ItemType.ROTTEN_FLESH, 1, 100, COMMON),
            drop(ItemType.POISONOUS_POTATO, 1, 2, UNCOMMON));

    public static final MobDefinition CRYPT_GHOUL = hostile("CRYPT_GHOUL", "Crypt Ghoul", EntityType.ZOMBIE,
            30, 2_000, 350, 36, 13, 30, RegionType.CRYPTS, 20, Material.ZOMBIE_HEAD, 15, 1,
            new MobType[]{MobType.UNDEAD}, drop(ItemType.ROTTEN_FLESH, 1, 100, COMMON),
            drop(ItemType.ROTTEN_FLESH, 1, 50, COMMON));

    public static final MobDefinition GOLDEN_GHOUL = hostile("GOLDEN_GHOUL", "Golden Ghoul", EntityType.ZOMBIE,
            60, 45_000, 800, 50, 100, 30, RegionType.CRYPTS, 2, Material.ZOMBIE_HEAD, 15, 3,
            new MobType[]{MobType.UNDEAD}, drop(ItemType.ROTTEN_FLESH, 2, 100, COMMON),
            drop(ItemType.GOLD_INGOT, 1, 100, COMMON), drop(ItemType.GOLD_INGOT, 9, 35, COMMON),
            drop(ItemType.GOLDEN_POWDER, 1, 0.05, RNGESUS));

    public static final MobDefinition GRAVEL_SKELETON = hostile("RESPAWNING_SKELETON", "Gravel Skeleton",
            EntityType.SKELETON, 2, 100, 35, 0, 1, 1, RegionType.SPIDERS_DEN, 15,
            Material.SKELETON_SKULL, 15, 3, new MobType[]{MobType.SKELETAL},
            drop(ItemType.BONE, 3, 100, COMMON), drop(ItemType.BONE, 1, 50, COMMON),
            drop(ItemType.BONE, 1, 50, COMMON), drop(ItemType.BONE, 1, 50, COMMON),
            drop(ItemType.BONE_DYE, 1, 0.000033, RNGESUS));

    public static final MobDefinition SPLITTER_SPIDER = hostile("SPLITTER_SPIDER_02", "Splitter Spider",
            EntityType.SPIDER, 2, 180, 30, 9, 2, 3, RegionType.SPIDERS_DEN, 20, Material.SPIDER_EYE, 15, 2,
            new MobType[]{MobType.ARTHROPOD}, drop(ItemType.STRING, 1, 100, COMMON),
            drop(ItemType.SPIDER_EYE, 1, 10, COMMON));

    public static final MobDefinition DASHER_SPIDER = hostile("DASHER_SPIDER_04", "Dasher Spider",
            EntityType.SPIDER, 4, 170, 55, 10, 2, 8, RegionType.SPIDERS_DEN, 20, Material.SPIDER_EYE, 15, 2,
            new MobType[]{MobType.ARTHROPOD}, drop(ItemType.STRING, 1, 100, COMMON),
            drop(ItemType.SPIDER_EYE, 1, 50, COMMON));

    public static final MobDefinition WEAVER_SPIDER = hostile("WEAVER_SPIDER_03", "Weaver Spider",
            EntityType.SPIDER, 3, 160, 35, 9, 2, 6, RegionType.SPIDERS_DEN, 20, Material.SPIDER_EYE, 15, 2,
            new MobType[]{MobType.ARTHROPOD}, drop(ItemType.STRING, 1, 100, COMMON),
            drop(ItemType.SPIDER_EYE, 1, 50, COMMON));

    public static final MobDefinition SILVERFISH = hostile("SILVERFISH", "Silverfish", EntityType.SILVERFISH,
            2, 50, 20, 5, 0, 1, RegionType.SPIDERS_DEN, 10, Material.STRING, 15, 2,
            new MobType[]{MobType.ARTHROPOD}, drop(ItemType.STRING, 1, 80, COMMON));

    public static final MobDefinition VORACIOUS_SPIDER = hostile("VORACIOUS_SPIDER_10", "Voracious Spider",
            EntityType.SPIDER, 10, 300, 80, 10, 2, 3, RegionType.SPIDERS_DEN, 3, Material.SPIDER_EYE, 15, 2,
            new MobType[]{MobType.ARTHROPOD}, drop(ItemType.STRING, 1, 100, COMMON),
            drop(ItemType.SPIDER_EYE, 1, 10, COMMON));

    public static final MobDefinition RAIN_SLIME = hostile("RAIN_SLIME", "Rain Slime", EntityType.SLIME,
            8, 400, 100, 12, 5, 5, RegionType.SPIDERS_DEN, 1, Material.SLIME_BALL, 15, 4,
            new MobType[]{MobType.CUBIC}, drop(ItemType.SLIME_BALL, 3, 100, COMMON),
            drop(ItemType.SLIME_BALL, 1, 50, COMMON), drop(ItemType.SLIME_BALL, 1, 50, COMMON));

    public static final MobDefinition BROODMOTHER = hostile("BROOD_MOTHER_SPIDER_12", "Broodmother", EntityType.SPIDER,
            41, 3_000, 125, 307, 102, 123, RegionType.SPIDERS_DEN, 1, Material.SPIDER_EYE, 15, 7,
            new MobType[]{MobType.ARTHROPOD}, drop(ItemType.ENCHANTED_STRING, 1, 100, COMMON),
            drop(ItemType.ENCHANTED_SPIDER_EYE, 1, 100, COMMON), drop(ItemType.SPIDER_TALISMAN, 1, 100, COMMON),
            drop(ItemType.LUXURIOUS_SPOOL, 1, 10, UNCOMMON));

    public static final MobDefinition ENDERMAN_42 = enderman(42, 15, 4_500, 500, 40, 10, 12);
    public static final MobDefinition ENDERMAN_45 = enderman(45, 10, 6_000, 600, 42, 12, 12);
    public static final MobDefinition ENDERMAN_50 = enderman(50, 10, 9_000, 700, 44, 15, 12);

    public static final MobDefinition ENDERMITE_37 = endermite(37, 5, 2_000, 400, 10, 8,
            drop(ItemType.END_STONE, 1, 100, COMMON), drop(ItemType.END_STONE, 1, 50, COMMON),
            drop(ItemType.PEARLESCENT_DYE, 1, 0.00001, RNGESUS));
    public static final MobDefinition ENDERMITE_40 = endermite(40, 5, 2_300, 475, 11, 12,
            drop(ItemType.END_STONE, 1, 100, COMMON), drop(ItemType.END_STONE, 1, 80, COMMON),
            drop(ItemType.PEARLESCENT_DYE, 1, 0.00001, RNGESUS));

    public static final MobDefinition NEST_ENDERMITE = hostile("NEST_ENDERMITE", "Nest Endermite",
            EntityType.ENDERMITE, 50, 4_500, 750, 38, 22, 24, RegionType.THE_END, 1,
            Material.ENDERMITE_SPAWN_EGG, 25, 5, new MobType[]{MobType.ARTHROPOD, MobType.ENDER},
            drop(ItemType.ENCHANTED_END_STONE, 1, 100, UNCOMMON), drop(ItemType.MITE_GEL, 1, 100, UNCOMMON),
            drop(ItemType.PEARLESCENT_DYE, 1, 0.00002, RNGESUS));

    public static final MobDefinition PACK_SPIRIT = hostile("PACK_SPIRIT", "Pack Spirit", EntityType.WOLF,
            30, 6_000, 300, 22, 11, 10, RegionType.HOWLING_CAVE, 10, Material.BONE, 15, 2,
            new MobType[]{MobType.ANIMAL, MobType.SPOOKY}, drop(ItemType.BONE, 1, 50, COMMON),
            drop(ItemType.BIRCH_LOG, 1, 15, UNCOMMON), drop(ItemType.OAK_LOG, 1, 15, UNCOMMON));

    public static final MobDefinition HOWLING_SPIRIT = hostile("HOWLING_SPIRIT", "Howling Spirit",
            EntityType.WOLF, 35, 7_000, 500, 22, 11, 10, RegionType.HOWLING_CAVE, 10, Material.BONE, 15, 2,
            new MobType[]{MobType.ANIMAL, MobType.SPOOKY}, drop(ItemType.ACACIA_LOG, 1, 15, UNCOMMON),
            drop(ItemType.SPRUCE_LOG, 1, 15, UNCOMMON), drop(ItemType.DARK_OAK_LOG, 1, 15, UNCOMMON));

    public static final MobDefinition SOUL_OF_THE_ALPHA = hostile("SOUL_OF_THE_ALPHA", "Soul of the Alpha",
            EntityType.WOLF, 55, 31_150, 1_425, 135, 30, 99, RegionType.HOWLING_CAVE, 4, Material.BONE, 15, 5,
            new MobType[]{MobType.ANIMAL, MobType.ARCANE}, drop(ItemType.ACACIA_LOG, 32, 100, COMMON),
            drop(ItemType.DARK_OAK_LOG, 32, 100, COMMON), drop(ItemType.JUNGLE_LOG, 32, 100, COMMON),
            drop(ItemType.ENCHANTED_ACACIA_LOG, 1, 25, UNCOMMON), drop(ItemType.ENCHANTED_DARK_OAK_LOG, 1, 25, UNCOMMON),
            drop(ItemType.ENCHANTED_JUNGLE_LOG, 1, 25, UNCOMMON), drop(ItemType.WEAK_WOLF_CATALYST, 1, 0.5, LEGENDARY),
            drop(ItemType.HOUND_PET, 1, 0.05, RNGESUS));

    public static final MobDefinition POOCHTERGEIST = hostile("POOCHTERGEIST", "Poochtergeist",
            EntityType.WOLF, 120, 31_150, 1_425, 240, 53, 176, RegionType.RESTLESS_CAVE, 4, Material.BONE, 15, 5,
            new MobType[]{MobType.ANIMAL, MobType.ARCANE}, drop(ItemType.FIG_LOG, 8, 100, COMMON),
            drop(ItemType.MANGROVE_LOG, 4, 100, COMMON), drop(ItemType.ENCHANTED_FIG_LOG, 1, 25, UNCOMMON),
            drop(ItemType.ENCHANTED_MANGROVE_LOG, 1, 15, UNCOMMON), drop(ItemType.STRONG_WOLF_CATALYST, 1, 0.5, LEGENDARY),
            drop(ItemType.HOUND_PET, 1, 0.1, RNGESUS));

    public static final MobDefinition ARACHNES_KEEPER = hostile("ARACHNE_KEEPER", "Arachne's Keeper",
            EntityType.SPIDER, 100, 3_000, 200, 46, 10, 34, RegionType.ARACHNES_SANCTUARY, 1, Material.SPIDER_EYE, 15, 6,
            new MobType[]{MobType.ARTHROPOD}, drop(ItemType.STRING, 8, 100, COMMON),
            drop(ItemType.SPIDER_EYE, 8, 100, COMMON), drop(ItemType.ARACHNE_KEEPER_FRAGMENT, 1, 100, UNCOMMON),
            drop(ItemType.ARACHNE_GLOVES, 1, 5, RARE), drop(ItemType.ARACHNE_BELT, 1, 5, RARE),
            drop(ItemType.ARACHNE_NECKLACE, 1, 5, RARE), drop(ItemType.ARACHNE_CLOAK, 1, 5, RARE),
            drop(ItemType.ENCHANTED_SPIDER_EYE, 1, 5, UNCOMMON), drop(ItemType.ENCHANTED_STRING, 1, 5, UNCOMMON));

    public static final MobDefinition ARACHNES_BROOD = brood(100, 4_000, 51, 11, 37);
    public static final MobDefinition ARACHNES_BROOD_CRYSTAL = brood(200, 20_000, 93, 20, 68);

    public static final MobDefinition ARACHNE = hostile("ARACHNE_300", "Arachne", EntityType.SPIDER,
            300, 20_000, 300, 652, 217, 261, RegionType.ARACHNES_SANCTUARY, 1, Material.SPIDER_EYE, 15, 7,
            new MobType[]{MobType.ARTHROPOD, MobType.ARCANE}, drop(ItemType.STRING, 10, 20, 100, COMMON),
            drop(ItemType.ENCHANTED_STRING, 1, 2, NOT_ZERO_OF_TWO, UNCOMMON), drop(ItemType.SPIDER_EYE, 1, 2, NOT_ZERO_OF_TWO, COMMON),
            drop(ItemType.ENCHANTED_SPIDER_EYE, 1, 2, NOT_ZERO_OF_TWO, UNCOMMON), drop(ItemType.ARACHNE_FRAGMENT, 1, 100, RARE),
            drop(ItemType.SOUL_STRING, 5, 6, 100, RARE), drop(ItemType.LUXURIOUS_SPOOL, 1, 100, UNCOMMON),
            drop(ItemType.ARACHNE_FANG, 1, 10, RARE), drop(ItemType.ARACHNE_HELMET, 1, 10, RARE),
            drop(ItemType.ARACHNE_CHESTPLATE, 1, 10, RARE), drop(ItemType.ARACHNE_LEGGINGS, 1, 10, RARE),
            drop(ItemType.ARACHNE_BOOTS, 1, 10, RARE), drop(ItemType.TARANTULA_PET, 1, 2.5, LEGENDARY));

    public static final MobDefinition ARACHNE_CRYSTAL = hostile("ARACHNE_500", "Arachne", EntityType.SPIDER,
            500, 100_000, 600, 1_072, 357, 429, RegionType.ARACHNES_SANCTUARY, 1, Material.SPIDER_EYE, 15, 7,
            new MobType[]{MobType.ARTHROPOD, MobType.ARCANE}, drop(ItemType.STRING, 10, 60, 100, COMMON),
            drop(ItemType.ENCHANTED_STRING, 1, 6, NOT_ZERO_OF_SIX, UNCOMMON), drop(ItemType.SPIDER_EYE, 10, 60, 100, COMMON),
            drop(ItemType.ENCHANTED_SPIDER_EYE, 1, 6, NOT_ZERO_OF_SIX, UNCOMMON), drop(ItemType.SOUL_STRING, 30, 32, 100, RARE),
            drop(ItemType.DARK_QUEENS_SOUL_DROP, 1, 100, RARE), drop(ItemType.ARACK, 1, 25, RARE),
            drop(ItemType.ARACHNE_HELMET, 1, 25, RARE), drop(ItemType.ARACHNE_CHESTPLATE, 1, 25, RARE),
            drop(ItemType.ARACHNE_LEGGINGS, 1, 25, RARE), drop(ItemType.ARACHNE_BOOTS, 1, 25, RARE),
            drop(ItemType.TARANTULA_PET, 1, 5, LEGENDARY));

    public static final MobDefinition CHILLBLADE = hostile("CHILLBLADE", "Chillblade", EntityType.STRAY,
            15, 400, 200, 16, 5, 22, RegionType.WYRMGROVE_TOMB, 10, Material.BONE, 15, 2,
            new MobType[]{MobType.WOODLAND, MobType.SKELETAL}, drop(ItemType.BONE, 2, 3, 100, COMMON),
            drop(ItemType.RUNEBLADE_TALISMAN, 1, 5, UNCOMMON));
    public static final MobDefinition CHILLSHOT = hostile("CHILLSHOT", "Chillshot", EntityType.STRAY,
            14, 400, 150, 15, 4, 21, RegionType.WYRMGROVE_TOMB, 10, Material.BONE, 15, 2,
            new MobType[]{MobType.WOODLAND, MobType.SKELETAL}, drop(ItemType.BONE, 2, 3, 100, COMMON),
            drop(ItemType.RUNEBLADE_TALISMAN, 1, 5, UNCOMMON));

    private StandardMobDefinitions() {
    }

    private static MobDefinition brood(int level, double health, long xp, int coins, int orbs) {
        return hostile("ARACHNE_BROOD_" + level, "Arachne's Brood", EntityType.CAVE_SPIDER, level, health, 200, xp, coins, orbs,
                RegionType.ARACHNES_SANCTUARY, 1, Material.SPIDER_EYE, 15, 4, new MobType[]{MobType.ARTHROPOD},
                drop(ItemType.SPIDER_EYE, 8, 100, COMMON), drop(ItemType.STRING, 8, 100, COMMON));
    }

    private static MobDefinition enderman(int level, int population, double health, double damage, long xp, int coins, int orbs) {
        String id = "ENDERMAN_" + level;
        return MobDefinition.builder(id, "Enderman", EntityType.ENDERMAN).level(level).stats(health, damage, 100)
                .rewards(xp, coins, orbs).types(MobType.ENDER)
                .loot(new MobLootTable(id,
                        drop(ItemType.ENDER_PEARL, 1, 100, COMMON),
                        drop(ItemType.ENDER_PEARL, 1, 75, COMMON),
                        drop(ItemType.ENDER_PEARL, 1, 25, COMMON),
                        drop(ItemType.ENCHANTED_ENDER_PEARL, 1, 1, UNCOMMON),
                        drop(ItemType.PEARLESCENT_DYE, 1, 0.00001, RNGESUS)))
                .gui(new GUIMaterial(Material.ENDER_PEARL)).bestiary(25, 4)
                .behaviour(RegionType.THE_END, true, false).population(population).build();
    }

    private static MobDefinition endermite(int level, int population, double health, double damage, int coins, int orbs,
                                            MobLootTable.Drop... drops) {
        return hostile("ENDERMITE_" + level, "Endermite", EntityType.ENDERMITE, level, health, damage,
                40, coins, orbs, RegionType.THE_END, population, Material.ENDERMITE_SPAWN_EGG, 25, 5,
                new MobType[]{MobType.ARTHROPOD, MobType.ENDER}, drops);
    }

    private static MobDefinition hostile(String id, String name, EntityType entityType, int level,
                                          double health, double damage, long xp, int coins, int orbs,
                                          RegionType region, int population, Material material, int tier, int bracket,
                                          MobType[] types, MobLootTable.Drop... drops) {
        return MobDefinition.builder(id, name, entityType).level(level).stats(health, damage, 100)
                .rewards(xp, coins, orbs).types(types).loot(new MobLootTable(id, drops))
                .gui(new GUIMaterial(material)).bestiary(tier, bracket).behaviour(region, true, true).population(population).build();
    }

    private static MobLootTable.Drop drop(ItemType item, int amount, double chance, BestiaryDropRarity rarity) {
        return new MobLootTable.Drop(item, amount, chance, rarity);
    }

    private static MobLootTable.Drop drop(ItemType item, int minimum, int maximum, double chance,
                                           BestiaryDropRarity rarity) {
        return new MobLootTable.Drop(item, minimum, maximum, chance, rarity);
    }
}
