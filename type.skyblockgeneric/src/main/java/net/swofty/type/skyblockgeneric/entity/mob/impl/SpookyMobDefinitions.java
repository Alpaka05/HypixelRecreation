package net.swofty.type.skyblockgeneric.entity.mob.impl;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.minestom.server.entity.EntityType;
import net.minestom.server.item.Material;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.generic.gui.inventory.item.GUIMaterial;
import net.swofty.type.skyblockgeneric.entity.mob.MobType;
import net.swofty.type.skyblockgeneric.loottable.BestiaryDropRarity;
import net.swofty.type.skyblockgeneric.loottable.MobLootTable;
import net.swofty.type.skyblockgeneric.region.RegionType;

import java.util.ArrayList;
import java.util.List;

import static net.swofty.type.skyblockgeneric.loottable.BestiaryDropRarity.COMMON;
import static net.swofty.type.skyblockgeneric.loottable.BestiaryDropRarity.RARE;
import static net.swofty.type.skyblockgeneric.loottable.BestiaryDropRarity.RNGESUS;
import static net.swofty.type.skyblockgeneric.loottable.BestiaryDropRarity.UNCOMMON;

/**
 * Levels, rewards and drops are Hypixel's. Health and damage are not published: the festival mobs, which are
 * shielded, fight like the Hub Guardian and the Headless Horseman like the Grim Reaper.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class SpookyMobDefinitions {
    private static final int SHIELDED_HITS = 15;
    private static final double DAMAGE = 30;
    private static final int POPULATION = 4;

    public static final MobDefinition TRICK_OR_TREATER = festivalMob("TRICK_OR_TREATER", "Trick or Treater",
            EntityType.ZOMBIE, 92, 138, 30, 101,
            "d7cbe061b445b88cb2df59accc8d2c1c12118fe0b2127e6e75813550adac67cf", 50);
    public static final MobDefinition SCARY_JERRY = festivalMob("SCARY_JERRY", "Scary Jerry",
            EntityType.ZOMBIE, 95, 142, 31, 104,
            "df202dc24d15f7ce36e02fb4b3e8153b146ab9c1724aaa5d484c741da0eeb6fd", 50);
    public static final MobDefinition PHANTOM_SPIRIT = festivalMob("PHANTOM_SPIRIT", "Phantom Spirit",
            EntityType.ZOMBIE, 92, 138, 30, 101,
            "653b2f7c5e177bd67cead30d0ee53425c7684c975c8c2a5273a09ca49a1f6cdd", 50,
            drop(ItemType.ECTOPLASM, 10, UNCOMMON));
    public static final MobDefinition WRAITH = festivalMob("WRAITH", "Wraith",
            EntityType.ZOMBIE, 99, 148, 33, 108,
            "aeabc3075cf41f38e6df1236b95caafcba1bee22c49d804b9427488c2f6e0efc", 50,
            drop(ItemType.ECTOPLASM, 10, UNCOMMON));
    public static final MobDefinition WITHER_GOURD = festivalMob("WITHER_GOURD", "Wither Gourd",
            EntityType.WITHER_SKELETON, 94, 141, 31, 103,
            "68f2ffc6fb4e9959b9a7a317f51a6775a159ddc2241dbd6c774d3ac08b6", 50,
            drop(ItemType.BLAST_O_LANTERN, 100, COMMON), drop(ItemType.PUMPKIN_GUTS, 10, UNCOMMON),
            drop(ItemType.BONE_DYE, 0.000033, RNGESUS));
    public static final MobDefinition CRAZY_WITCH = festivalMob("CRAZY_WITCH", "Crazy Witch",
            EntityType.WITCH, 102, 153, 34, 112,
            "fce6604157fc4ab5591e4bcf507a749918ee9c41e357d47376e0ee7342074c90", 5);

    public static final MobDefinition BAT_PINATA = MobDefinition.builder("BAT_PINATA", "Bat Piñata", EntityType.BAT)
            .level(29).stats(5, 0, 100).rewards(43, 9, 31)
            .types(MobType.SPOOKY, MobType.AIRBORNE, MobType.SHIELDED)
            .loot(new MobLootTable("BAT_PINATA",
                    drop(ItemType.GREEN_CANDY, 90, COMMON), drop(ItemType.PURPLE_CANDY, 10, UNCOMMON)))
            .gui(new GUIMaterial(Material.BAT_SPAWN_EGG))
            .behaviour(RegionType.VILLAGE, false, false).population(3).build();

    public static final MobDefinition HEADLESS_HORSEMAN = MobDefinition.builder("HEADLESS_HORSEMAN",
                    "Headless Horseman", EntityType.SKELETON_HORSE)
            .level(259).stats(3_000_000, 2100, 100).rewards(1942, 645, 777)
            .types(MobType.SPOOKY, MobType.SKELETAL, MobType.ANIMAL)
            .loot(new MobLootTable("HEADLESS_HORSEMAN",
                    drop(ItemType.GREEN_CANDY, 100, COMMON), drop(ItemType.PURPLE_CANDY, 100, COMMON),
                    drop(ItemType.SPOOKY_SHARD, 100, COMMON), drop(ItemType.MIDNIGHT_DYE, 0.01, RNGESUS)))
            .gui(new GUIMaterial("4c6570f1242992f6eba23ee582598c39e3e745383273deef8b3977583fe3cf5"))
            .bestiary(15, 7).behaviour(null, true, false).build();

    private static MobDefinition festivalMob(String id, String name, EntityType entityType, int level, long xp,
                                             int coins, int orbs, String head, double purpleCandyChance,
                                             MobLootTable.Drop... extraDrops) {
        List<MobLootTable.Drop> drops = new ArrayList<>(List.of(
                new MobLootTable.Drop(ItemType.PUMPKIN, 8, 100, COMMON),
                new MobLootTable.Drop(ItemType.GREEN_CANDY, 8, 100, COMMON),
                drop(ItemType.PURPLE_CANDY, purpleCandyChance, purpleCandyChance < 10 ? RARE : UNCOMMON),
                drop(ItemType.ENCHANTED_PUMPKIN, 5, RARE),
                drop(ItemType.MIDNIGHT_DYE, 0.001, RNGESUS)));
        drops.addAll(List.of(extraDrops));
        return MobDefinition.builder(id, name, entityType).level(level).stats(SHIELDED_HITS, DAMAGE, 100)
                .rewards(xp, coins, orbs).types(MobType.SPOOKY, MobType.SHIELDED)
                .loot(new MobLootTable(id, drops.toArray(MobLootTable.Drop[]::new)))
                .gui(new GUIMaterial(head)).bestiary(15, 6)
                .behaviour(RegionType.WILDERNESS, true, true).population(POPULATION).build();
    }

    private static MobLootTable.Drop drop(ItemType item, double chance, BestiaryDropRarity rarity) {
        return new MobLootTable.Drop(item, 1, chance, rarity);
    }
}
