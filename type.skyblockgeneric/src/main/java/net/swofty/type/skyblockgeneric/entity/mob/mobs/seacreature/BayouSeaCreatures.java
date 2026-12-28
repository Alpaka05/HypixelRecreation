package net.swofty.type.skyblockgeneric.entity.mob.mobs.seacreature;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.minestom.server.color.Color;
import net.minestom.server.component.DataComponents;
import net.minestom.server.entity.EntityType;
import net.minestom.server.entity.EquipmentSlot;
import net.minestom.server.item.ItemStack;
import net.minestom.server.item.Material;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.generic.gui.inventory.ItemStacks;
import net.swofty.type.skyblockgeneric.entity.mob.MobType;
import net.swofty.type.skyblockgeneric.loottable.BestiaryDropRarity;
import net.swofty.type.skyblockgeneric.loottable.MobLootTable;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

import static net.swofty.type.skyblockgeneric.loottable.BestiaryDropRarity.COMMON;
import static net.swofty.type.skyblockgeneric.loottable.BestiaryDropRarity.LEGENDARY;
import static net.swofty.type.skyblockgeneric.loottable.BestiaryDropRarity.RARE;
import static net.swofty.type.skyblockgeneric.loottable.BestiaryDropRarity.RNGESUS;
import static net.swofty.type.skyblockgeneric.loottable.BestiaryDropRarity.UNCOMMON;

/**
 * Sea creatures native to the Backwater Bayou. Levels, health, damage, rewards and drops follow Hypixel's
 * 0.28 values. Hypixel publishes neither movement speeds nor Bayou Sludgling health and damage.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class BayouSeaCreatures {
    private static final Color SWAMP_GREEN = new Color(0x01, 0x32, 0x20);

    public static final SeaCreatureProfile TRASH_GOBBLER = SeaCreatureProfile.builder("TRASH_GOBBLER")
            .displayName("Trash Gobbler")
            .catchMessage("The Trash Gobbler is hungry for you!")
            .level(6)
            .entityType(EntityType.ENDERMITE)
            .health(250D).damage(40D).speed(80D)
            .behaviour(SeaCreatureBehaviour.aggressive(1.6, 20, 16))
            .mobTypes(MobType.AQUATIC, MobType.ARTHROPOD)
            .damageCooldownMs(400)
            .fishingXpReward(45).coins(4).xpOrbs(6)
            .lootTable(new MobLootTable("TRASH_GOBBLER",
                    drop(ItemType.PUFFERFISH, 1, 100, COMMON),
                    drop(ItemType.LILY_PAD, 1, 100, COMMON),
                    drop(ItemType.CAN_OF_WORMS, 1, 20, UNCOMMON),
                    drop(ItemType.AQUAMARINE_DYE, 1, 0.00001, RNGESUS)))
            .build();

    public static final SeaCreatureProfile DUMPSTER_DIVER = SeaCreatureProfile.builder("DUMPSTER_DIVER")
            .displayName("Dumpster Diver")
            .catchMessage("A Dumpster Diver has emerged from the swamp!")
            .level(8)
            .entityType(EntityType.ZOMBIE)
            .equipment(Map.of(
                    EquipmentSlot.HELMET, ItemStacks.head("f5c5eb5ee072c06580986d12a029e28010c1290875534810c53140bc76dabfeb", "").build(),
                    EquipmentSlot.CHESTPLATE, dyed(Material.LEATHER_CHESTPLATE),
                    EquipmentSlot.LEGGINGS, dyed(Material.LEATHER_LEGGINGS),
                    EquipmentSlot.BOOTS, dyed(Material.LEATHER_BOOTS)))
            .health(350D).damage(50D).speed(80D)
            .behaviour(SeaCreatureBehaviour.aggressive(1.6, 20, 16))
            .mobTypes(MobType.AQUATIC, MobType.HUMANOID)
            .damageCooldownMs(400)
            .fishingXpReward(80).coins(8).xpOrbs(9)
            .lootTable(new MobLootTable("DUMPSTER_DIVER",
                    drop(ItemType.PUFFERFISH, 2, 100, COMMON),
                    drop(ItemType.LILY_PAD, 2, 100, COMMON),
                    drop(ItemType.BRONZE_BOWL, 1, 5, RARE),
                    drop(ItemType.OVERFLOWING_TRASH_CAN, 1, 1, RARE),
                    drop(ItemType.AQUAMARINE_DYE, 1, 0.00002, RNGESUS)))
            .build();

    public static final SeaCreatureProfile BANSHEE = SeaCreatureProfile.builder("BANSHEE")
            .displayName("Banshee")
            .catchMessage("The desolate wail of a Banshee breaks the silence.")
            .level(10)
            .entityType(EntityType.MANNEQUIN)
            .skin(BayouSeaCreatureSkins.BANSHEE)
            .health(500D).damage(60D).speed(85D)
            .behaviour(SeaCreatureBehaviour.aggressive(1.7, 20, 18))
            .mobTypes(MobType.AQUATIC, MobType.HUMANOID)
            .damageCooldownMs(400)
            .fishingXpReward(125).coins(12).xpOrbs(13)
            .lootTable(new MobLootTable("BANSHEE",
                    drop(ItemType.PUFFERFISH, 8, 100, COMMON),
                    drop(ItemType.LILY_PAD, 8, 100, COMMON),
                    drop(ItemType.ENCHANTED_PUFFERFISH, 1, 5, UNCOMMON),
                    drop(ItemType.TORN_CLOTH, 1, 5, RARE),
                    drop(ItemType.ENCHANTED_LILY_PAD, 1, 5, UNCOMMON),
                    drop(ItemType.CALCIFIED_HEART, 1, 2.5, RARE),
                    drop(ItemType.AQUAMARINE_DYE, 1, 0.00004, RNGESUS)))
            .build();

    public static final SeaCreatureProfile BAYOU_SLUDGLING = SeaCreatureProfile.builder("BAYOU_SLUDGLING")
            .displayName("Bayou Sludgling")
            .level(1)
            .entityType(EntityType.SLIME)
            .slimeSize(1)
            .health(60D).damage(7D).speed(70D)
            .behaviour(SeaCreatureBehaviour.aggressive(1.6, 20, 14))
            .mobTypes(MobType.AQUATIC, MobType.CUBIC)
            .damageCooldownMs(400)
            .fishingXpReward(25).coins(1).xpOrbs(1)
            .lootTable(sludgeLoot("BAYOU_SLUDGLING"))
            .build();

    public static final SeaCreatureProfile BAYOU_SLUDGE = SeaCreatureProfile.builder("BAYOU_SLUDGE")
            .displayName("Bayou Sludge")
            .catchMessage("A swampy mass of slime emerges, the Bayou Sludge!")
            .level(12)
            .entityType(EntityType.SLIME)
            .slimeSize(4)
            .ability(() -> splitsInto(BAYOU_SLUDGLING, 2, 3))
            .health(600D).damage(70D).speed(70D)
            .behaviour(SeaCreatureBehaviour.aggressive(1.6, 20, 16))
            .mobTypes(MobType.AQUATIC, MobType.CUBIC)
            .damageCooldownMs(400)
            .fishingXpReward(180).coins(18).xpOrbs(18)
            .lootTable(sludgeLoot("BAYOU_SLUDGE", drop(ItemType.AQUAMARINE_DYE, 1, 0.0002, RNGESUS)))
            .build();

    public static final SeaCreatureProfile ALLIGATOR = SeaCreatureProfile.builder("ALLIGATOR")
            .displayName("Alligator")
            .catchMessage("A long snout breaks the surface of the water. It's an Alligator!")
            .level(15)
            .entityType(EntityType.MANNEQUIN)
            .skin(BayouSeaCreatureSkins.ALLIGATOR)
            .health(1000D).damage(80D).speed(90D)
            .behaviour(SeaCreatureBehaviour.aggressive(1.8, 20, 20))
            .mobTypes(MobType.AQUATIC, MobType.ANIMAL, MobType.ELUSIVE)
            .damageCooldownMs(400)
            .fishingXpReward(262).coins(30).xpOrbs(39)
            .lootTable(new MobLootTable("ALLIGATOR",
                    drop(ItemType.ENCHANTED_PUFFERFISH, 1, 100, COMMON),
                    drop(ItemType.ENCHANTED_LILY_PAD, 1, 100, COMMON),
                    drop(ItemType.ALLIGATOR_SKIN, 1, 75, UNCOMMON),
                    drop(ItemType.BOX_OF_JUNK, 1, 20, RARE),
                    drop(ItemType.ENCHANTED_COOKED_PUFFERFISH, 1, 1, RARE),
                    drop(ItemType.CONDENSED_LILY_PAD, 1, 1, RARE),
                    drop(ItemType.AQUAMARINE_DYE, 1, 0.002, RNGESUS)))
            .build();

    public static final SeaCreatureProfile TITANOBOA = SeaCreatureProfile.builder("TITANOBOA")
            .displayName("Titanoboa")
            .catchMessage("A massive Titanoboa surfaces. Its body stretches as far as the eye can see.")
            .level(176)
            .entityType(EntityType.ARMOR_STAND)
            .invisible(true)
            .equipment(Map.of(EquipmentSlot.HELMET, ItemStacks.head("645f2c0bbfe3b8b19b7452072db69a5f59da38ff61415545156e5701e1be756d", "").build()))
            .health(20D).damage(90D).speed(100D)
            .behaviour(SeaCreatureBehaviour.aggressive(2.0, 20, 24))
            .mobTypes(MobType.AQUATIC, MobType.SHIELDED, MobType.ELUSIVE)
            .damageCooldownMs(400)
            .fishingXpReward(4400).coins(880).xpOrbs(881)
            .lootTable(new MobLootTable("TITANOBOA",
                    drop(ItemType.ENCHANTED_PUFFERFISH, 4, 100, COMMON),
                    drop(ItemType.ENCHANTED_LILY_PAD, 4, 100, COMMON),
                    drop(ItemType.BOX_OF_JUNK, 1, 100, COMMON),
                    drop(ItemType.ENCHANTED_COOKED_PUFFERFISH, 1, 5, RARE),
                    drop(ItemType.CONDENSED_LILY_PAD, 1, 5, RARE),
                    drop(ItemType.BOBBIN_SCRIPTURES, 1, 2.5, RARE),
                    drop(ItemType.SNAKE_EYES, 1, 1.1, LEGENDARY),
                    drop(ItemType.TITANOBOA_SHED, 1, 0.5, LEGENDARY),
                    drop(ItemType.AQUAMARINE_DYE, 1, 0.004, RNGESUS)))
            .build();

    public static final List<SeaCreatureProfile> ALL = List.of(
            TRASH_GOBBLER, DUMPSTER_DIVER, BANSHEE, BAYOU_SLUDGE, BAYOU_SLUDGLING, ALLIGATOR, TITANOBOA);

    private static MobLootTable sludgeLoot(String mobId, MobLootTable.Drop... extra) {
        return MobLootTable.withPools(mobId,
                MobLootTable.Pool.independent("drops",
                        drop(ItemType.PUFFERFISH, 32, 100, COMMON),
                        drop(ItemType.SLIME_BALL, 32, 100, COMMON),
                        drop(ItemType.LILY_PAD, 32, 100, COMMON),
                        drop(ItemType.ENCHANTED_PUFFERFISH, 1, 20, UNCOMMON),
                        drop(ItemType.ENCHANTED_SLIME_BALL, 1, 20, UNCOMMON),
                        drop(ItemType.ENCHANTED_LILY_PAD, 1, 20, UNCOMMON),
                        drop(ItemType.POISON_SAMPLE, 1, 2.5, RARE)),
                MobLootTable.Pool.independent("extra", extra));
    }

    private static MobLootTable.Drop drop(ItemType item, int amount, double chance, BestiaryDropRarity rarity) {
        return new MobLootTable.Drop(item, amount, chance, rarity);
    }

    private static SeaCreatureAbility splitsInto(SeaCreatureProfile offspring, int minimum, int maximum) {
        return new SeaCreatureAbility() {
            @Override
            public void onKilled(SeaCreatureMob mob) {
                int amount = ThreadLocalRandom.current().nextInt(minimum, maximum + 1);
                for (int i = 0; i < amount; i++) {
                    SeaCreatureSpawner.summon(mob, offspring, mob.getPosition());
                }
            }
        };
    }

    private static ItemStack dyed(Material material) {
        return ItemStack.of(material).with(DataComponents.DYED_COLOR, SWAMP_GREEN);
    }
}
