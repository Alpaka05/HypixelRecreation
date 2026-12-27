package net.swofty.type.skyblockgeneric.entity.mob.impl;

import net.minestom.server.entity.EntityType;
import net.minestom.server.item.Material;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.generic.gui.inventory.item.GUIMaterial;
import net.swofty.type.skyblockgeneric.entity.mob.MobType;
import net.swofty.type.skyblockgeneric.loottable.BestiaryDropRarity;
import net.swofty.type.skyblockgeneric.loottable.MobLootTable;
import net.swofty.type.skyblockgeneric.region.RegionType;

/** The Crimson Isle's regular mobs with Hypixel's values after the 2026 mob level rework. */
public final class CrimsonIsleMobDefinitions {
    private static final double COMMON_DYE = 0.00002;
    private static final double GHAST_DYE = 0.00008;
    private static final double RARE_MOB_DYE = 0.0008;
    private static final double BONE_DYE = 100D / 3_000_000;

    public static final MobDefinition WITHER_SKELETON = mob("WITHER_SKELETON", "Wither Skeleton",
            EntityType.WITHER_SKELETON, 144, 300_000, 2_000)
            .rewards(216, 48, 158).types(MobType.WITHER, MobType.SKELETAL)
            .gui(new GUIMaterial(Material.WITHER_SKELETON_SKULL)).bestiary(20, 5)
            .behaviour(RegionType.STRONGHOLD, true, true)
            .loot(new MobLootTable("WITHER_SKELETON",
                    new MobLootTable.Drop(ItemType.COAL, 8, 9, 100, BestiaryDropRarity.COMMON),
                    drop(ItemType.BONE, 8, 100), drop(ItemType.WITHER_SOUL, 1, 20),
                    drop(ItemType.ENCHANTED_COAL, 2, 5), drop(ItemType.ENCHANTED_BONE, 1, 5),
                    drop(ItemType.RAMPART_CHESTPLATE, 1, 2.5), drop(ItemType.ENCHANTED_CHARCOAL, 1, 1),
                    drop(ItemType.CYCLAMEN_DYE, 1, COMMON_DYE), drop(ItemType.BONE_DYE, 1, BONE_DYE)))
            .build();

    public static final MobDefinition WITHER_SPECTRE = mob("WITHER_SPECTRE", "Wither Spectre",
            EntityType.CREEPER, 144, 300_000, 2_000)
            .rewards(216, 48, 158).types(MobType.WITHER, MobType.ARCANE)
            .gui(new GUIMaterial(Material.GUNPOWDER)).bestiary(20, 4)
            .behaviour(RegionType.STRONGHOLD, true, true)
            .loot(new MobLootTable("WITHER_SPECTRE",
                    drop(ItemType.GUNPOWDER, 1, 100), drop(ItemType.SPECTRE_DUST, 1, 20),
                    drop(ItemType.ENCHANTED_GUNPOWDER, 1, 5), drop(ItemType.RAMPART_HELMET, 1, 2.5),
                    drop(ItemType.CYCLAMEN_DYE, 1, COMMON_DYE), drop(ItemType.BONE_DYE, 1, BONE_DYE)))
            .build();

    public static final MobDefinition MAGMA_CUBE = mob("MAGMA_CUBE", "Magma Cube",
            EntityType.MAGMA_CUBE, 151, 400_000, 2_000)
            .rewards(226, 50, 166).types(MobType.CUBIC, MobType.INFERNAL)
            .gui(new GUIMaterial(Material.MAGMA_CREAM)).bestiary(20, 4)
            .behaviour(RegionType.CRIMSON_FIELDS, true, true)
            .loot(new MobLootTable("MAGMA_CUBE",
                    drop(ItemType.MAGMA_CREAM, 1, 100), drop(ItemType.MAGMA_CHUNK, 1, 20),
                    drop(ItemType.RAMPART_LEGGINGS, 1, 2.5), drop(ItemType.ENCHANTED_MAGMA_CREAM, 1, 1),
                    drop(ItemType.CYCLAMEN_DYE, 1, COMMON_DYE)))
            .build();

    public static final MobDefinition PACK_MAGMA_CUBE = mob("PACK_MAGMA_CUBE", "Pack Magma Cube",
            EntityType.MAGMA_CUBE, 170, 600_000, 2_750)
            .rewards(255, 56, 187).types(MobType.CUBIC, MobType.INFERNAL)
            .gui(new GUIMaterial(Material.MAGMA_CREAM)).bestiary(20, 4)
            .behaviour(RegionType.MAGMA_CHAMBER, true, true)
            .loot(new MobLootTable("PACK_MAGMA_CUBE",
                    drop(ItemType.MAGMA_CREAM, 8, 100), drop(ItemType.MAGMAG, 1, 10),
                    drop(ItemType.ENCHANTED_MAGMA_CREAM, 1, 5), drop(ItemType.CYCLAMEN_DYE, 1, COMMON_DYE)))
            .build();

    public static final MobDefinition MAGMA_CUBE_RIDER = mob("MAGMA_CUBE_RIDER", "Magma Cube Rider",
            EntityType.MAGMA_CUBE, 160, 750_000, 1_500)
            .rewards(240, 53, 176).types(MobType.UNDEAD, MobType.CUBIC, MobType.INFERNAL)
            .gui(new GUIMaterial(Material.MAGMA_CREAM)).bestiary(20, 4)
            .behaviour(RegionType.BURNING_DESERT, true, true)
            .loot(new MobLootTable("MAGMA_CUBE_RIDER",
                    drop(ItemType.RAW_PORKCHOP, 8, 100), drop(ItemType.MAGMA_CREAM, 8, 100),
                    drop(ItemType.MAGMA_CHUNK, 1, 20), drop(ItemType.ENCHANTED_PORK, 1, 5),
                    drop(ItemType.ENCHANTED_MAGMA_CREAM, 1, 5), drop(ItemType.SWORD_OF_BAD_HEALTH, 1, 2.5),
                    drop(ItemType.CYCLAMEN_DYE, 1, COMMON_DYE)))
            .build();

    public static final MobDefinition FLAMING_SPIDER = mob("FLAMING_SPIDER", "Flaming Spider",
            EntityType.SPIDER, 140, 500_000, 1_000)
            .rewards(125, 46, 154).types(MobType.ARTHROPOD, MobType.INFERNAL)
            .gui(new GUIMaterial(Material.SPIDER_EYE)).bestiary(20, 3)
            .behaviour(RegionType.BURNING_DESERT, true, true)
            .loot(new MobLootTable("FLAMING_SPIDER",
                    drop(ItemType.STRING, 8, 100), drop(ItemType.SPIDER_EYE, 8, 100),
                    drop(ItemType.BURNING_EYE, 1, 20), drop(ItemType.ENCHANTED_STRING, 1, 5),
                    drop(ItemType.ENCHANTED_SPIDER_EYE, 1, 5), drop(ItemType.CYCLAMEN_DYE, 1, COMMON_DYE)))
            .build();

    public static final MobDefinition FLARE = mob("FLARE", "Flare", EntityType.BLAZE, 240, 5_000_000, 3_500)
            .rewards(360, 80, 264).types(MobType.INFERNAL)
            .gui(new GUIMaterial(Material.BLAZE_POWDER)).bestiary(20, 3)
            .behaviour(RegionType.MAGMA_CHAMBER, true, true)
            .loot(new MobLootTable("FLARE",
                    drop(ItemType.BLAZE_ROD, 8, 100), drop(ItemType.GAZING_PEARL, 1, 5),
                    drop(ItemType.ENCHANTED_BLAZE_POWDER, 1, 5), drop(ItemType.CYCLAMEN_DYE, 1, COMMON_DYE)))
            .build();

    public static final MobDefinition KADA_KNIGHT = mob("KADA_KNIGHT", "Kada Knight",
            EntityType.CHICKEN, 178, 800_000, 2_750)
            .rewards(267, 59, 195).types(MobType.ANIMAL, MobType.UNDEAD)
            .gui(new GUIMaterial(Material.LEAD)).bestiary(20, 4)
            .behaviour(RegionType.MAGMA_CHAMBER, true, true)
            .loot(new MobLootTable("KADA_KNIGHT",
                    drop(ItemType.RAW_PORKCHOP, 1, 100), drop(ItemType.FEATHER, 1, 100),
                    drop(ItemType.RAW_CHICKEN, 1, 100), drop(ItemType.KADA_LEAD, 1, 20),
                    drop(ItemType.ENCHANTED_PORK, 1, 5), drop(ItemType.ENCHANTED_FEATHER, 1, 5),
                    drop(ItemType.ENCHANTED_RAW_CHICKEN, 1, 5), drop(ItemType.CYCLAMEN_DYE, 1, COMMON_DYE)))
            .build();

    public static final MobDefinition MUSHROOM_BULL = mob("CHARGING_MUSHROOM_COW", "Mushroom Bull",
            EntityType.MOOSHROOM, 167, 1_000_000, 1_500)
            .rewards(250, 55, 183).types(MobType.ANIMAL)
            .gui(new GUIMaterial(Material.RED_MUSHROOM)).bestiary(20, 4)
            .behaviour(RegionType.MYSTIC_MARSH, true, true)
            .loot(new MobLootTable("CHARGING_MUSHROOM_COW",
                    drop(ItemType.RAW_BEEF, 8, 100), drop(ItemType.RED_MUSHROOM, 8, 100),
                    drop(ItemType.LEATHER, 8, 100), drop(ItemType.DIGESTED_MUSHROOMS, 1, 10),
                    drop(ItemType.ENCHANTED_RAW_BEEF, 1, 5), drop(ItemType.ENCHANTED_RED_MUSHROOM, 1, 5),
                    drop(ItemType.ENCHANTED_LEATHER, 1, 5), drop(ItemType.CYCLAMEN_DYE, 1, COMMON_DYE)))
            .build();

    public static final MobDefinition GHAST = ghast("GHAST", "Ghast", 140, 5_000, 210, 46, 154);
    public static final MobDefinition DIVE_GHAST = ghast("DIVE_GHAST", "Dive Ghast", 157, 10_000, 235, 52, 172);

    public static final MobDefinition MATCHO = mob("MATCHO", "Matcho", EntityType.PLAYER, 203, 750_000, 7_000)
            .rewards(304, 67, 223).types(MobType.HUMANOID, MobType.INFERNAL)
            .gui(new GUIMaterial(Material.COAL_BLOCK)).bestiary(15, 6)
            .behaviour(null, true, false)
            .loot(new MobLootTable("MATCHO",
                    drop(ItemType.MATCH_STICKS, 1, 100), drop(ItemType.SULPHUR, 1, 100),
                    drop(ItemType.ENCHANTED_SULPHUR, 1, 5), drop(ItemType.CYCLAMEN_DYE, 1, RARE_MOB_DYE)))
            .build();

    public static final MobDefinition VANQUISHER = mob("VANQUISHER", "Vanquisher",
            EntityType.WITHER, 235, 5_000_000, 3_000)
            .rewards(352, 78, 258).types(MobType.WITHER, MobType.ELUSIVE)
            .gui(new GUIMaterial(Material.NETHER_STAR)).bestiary(15, 6)
            .behaviour(null, true, false)
            .loot(new MobLootTable("VANQUISHER",
                    drop(ItemType.CORRUPTED_NETHER_STAR, 2, 100), drop(ItemType.CYCLAMEN_DYE, 1, RARE_MOB_DYE)))
            .build();

    public static final MobDefinition BARBARIAN = mob("BARBARIAN", "Barbarian",
            EntityType.PIGLIN, 211, 2_000_000, 3_500)
            .rewards(316, 70, 232).types(MobType.HUMANOID, MobType.ANIMAL)
            .gui(new GUIMaterial(Material.PIGLIN_SPAWN_EGG))
            .behaviour(RegionType.BARBARIAN_OUTPOST, true, true).build();

    public static final MobDefinition GOLIATH_BARBARIAN = mob("GOLIATH_BARBARIAN", "Goliath Barbarian",
            EntityType.PIGLIN_BRUTE, 245, 5_000_000, 4_000)
            .rewards(367, 81, 269).types(MobType.HUMANOID, MobType.ANIMAL)
            .gui(new GUIMaterial(Material.PIGLIN_BRUTE_SPAWN_EGG))
            .behaviour(RegionType.BARBARIAN_OUTPOST, true, true).build();

    public static final MobDefinition FIRE_MAGE = mob("FIRE_MAGE", "Fire Mage",
            EntityType.PLAYER, 207, 2_000_000, 3_000)
            .rewards(310, 69, 227).types(MobType.HUMANOID, MobType.ARCANE, MobType.INFERNAL)
            .gui(new GUIMaterial(Material.BLAZE_POWDER))
            .behaviour(RegionType.MAGE_OUTPOST, true, true).build();

    public static final MobDefinition KRONDOR_NECROMANCER = mob("KRONDOR_NECROMANCER", "Krondor Necromancer",
            EntityType.PLAYER, 245, 5_000_000, 4_000)
            .rewards(367, 81, 269).types(MobType.HUMANOID, MobType.ARCANE, MobType.INFERNAL)
            .gui(new GUIMaterial(Material.BONE))
            .behaviour(RegionType.MAGE_OUTPOST, true, true).build();

    private CrimsonIsleMobDefinitions() {
    }

    private static MobDefinition.Builder mob(String id, String name, EntityType entityType, int level,
                                             double health, double damage) {
        return MobDefinition.builder(id, name, entityType).level(level).stats(health, damage, 100);
    }

    private static MobDefinition ghast(String id, String name, int level, double damage, long xp, int coins, int orbs) {
        return mob(id, name, EntityType.GHAST, level, 100_000, damage)
                .rewards(xp, coins, orbs).types(MobType.CUBIC, MobType.AIRBORNE)
                .gui(new GUIMaterial(Material.GHAST_TEAR)).bestiary(20, 5)
                .behaviour(RegionType.THE_WASTELAND, true, true)
                .loot(new MobLootTable(id,
                        drop(ItemType.GHAST_TEAR, 1, 100), drop(ItemType.TENTACLE_MEAT, 1, 20),
                        drop(ItemType.CYCLAMEN_DYE, 1, GHAST_DYE)))
                .build();
    }

    private static MobLootTable.Drop drop(ItemType item, int amount, double chance) {
        return new MobLootTable.Drop(item, amount, chance, rarityOf(chance));
    }

    private static BestiaryDropRarity rarityOf(double chance) {
        if (chance >= 100) return BestiaryDropRarity.COMMON;
        if (chance >= 5) return BestiaryDropRarity.UNCOMMON;
        if (chance >= 1) return BestiaryDropRarity.RARE;
        return chance >= 0.1 ? BestiaryDropRarity.LEGENDARY : BestiaryDropRarity.RNGESUS;
    }
}
