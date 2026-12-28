package net.swofty.type.skyblockgeneric.entity.mob.mobs.seacreature;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.minestom.server.entity.EntityType;
import net.minestom.server.item.Material;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.item.Rarity;
import net.swofty.type.skyblockgeneric.entity.mob.MobType;
import net.swofty.type.skyblockgeneric.loottable.BestiaryDropRarity;
import net.swofty.type.skyblockgeneric.loottable.MobLootTable;

/** Every sea creature that comes out of water outside the Backwater Bayou. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class WaterSeaCreatures {

    /* ---------- basic water ---------- */

    static final SeaCreatureProfile SQUID = SeaCreatureProfile.builder("SQUID")
            .displayName("Squid").level(1).rarity(Rarity.COMMON)
            .entityType(EntityType.SQUID)
            .health(50D).damage(0D)
            .mobTypes(MobType.AQUATIC, MobType.ANIMAL)
            .fishingXpReward(25).coins(1).xpOrbs(1)
            .bestiary(15, 4)
            .behaviour(SeaCreatureBehaviour.passive(8))
            .headTexture("32581d564f01d712255125e1f101e534217f76e3599dab7f4ae0ffe328f729eb")
            .catchMessage("A Squid appeared.")
            .lootTable(new MobLootTable("SQUID",
                    drop(ItemType.INK_SAC, 1, 100),
                    drop(ItemType.RAW_FISH, 1, 100),
                    drop(ItemType.AQUAMARINE_DYE, 1, 0.00001)))
            .build();

    static final SeaCreatureProfile SEA_WITCH = SeaCreatureProfile.builder("SEA_WITCH")
            .displayName("Sea Witch").level(35).rarity(Rarity.UNCOMMON)
            .entityType(EntityType.WITCH)
            .health(6000D).damage(150D)
            .mobTypes(MobType.AQUATIC, MobType.HUMANOID, MobType.ARCANE)
            .fishingXpReward(350).coins(35).xpOrbs(42)
            .bestiary(15, 4)
            .behaviour(SeaCreatureBehaviour.passive(8))
            .headTexture("fce6604157fc4ab5591e4bcf507a749918ee9c41e357d47376e0ee7342074c90")
            .ability(SeaCreatureAbilities.shoot(Material.SPLASH_POTION, 20, 0))
            .catchMessage("It looks like you've disrupted the Sea Witch's brewing session. Watch out, she's furious!")
            .lootTable(MobLootTable.withPools("SEA_WITCH",
                    MobLootTable.Pool.independent("drops",
                            drop(ItemType.RAW_FISH, 2, 100),
                            drop(ItemType.GLOWSTONE_DUST, 2, 100),
                            drop(ItemType.REDSTONE, 2, 100),
                            drop(ItemType.ENCHANTED_GLOWSTONE_DUST, 1, 1),
                            drop(ItemType.ENCHANTED_REDSTONE, 1, 1),
                            drop(ItemType.ENCHANTED_RAW_FISH, 1, 1),
                            drop(ItemType.AQUAMARINE_DYE, 1, 0.00002)),
                    MobLootTable.Pool.weighted("fairy_armor", 0.96,
                            drop(ItemType.FAIRY_HELMET, 1, 1),
                            drop(ItemType.FAIRY_CHESTPLATE, 1, 1),
                            drop(ItemType.FAIRY_LEGGINGS, 1, 1),
                            drop(ItemType.FAIRY_BOOTS, 1, 1))))
            .build();

    static final SeaCreatureProfile RIDER_OF_THE_DEEP = SeaCreatureProfile.builder("RIDER_OF_THE_DEEP")
            .displayName("Rider of the Deep").level(54).rarity(Rarity.UNCOMMON)
            .entityType(EntityType.ZOMBIE)
            .health(20000D).damage(225D)
            .mobTypes(MobType.AQUATIC, MobType.UNDEAD, MobType.ANIMAL)
            .fishingXpReward(540).coins(54).xpOrbs(65)
            .bestiary(15, 4)
            .behaviour(SeaCreatureBehaviour.aggressive(1.6, 20, 16))
            .headTexture("cfb7dbbe002f69463768113c1e925848197f59b62694ce105792dd5a52dc17a1")
            .catchMessage("The Rider of the Deep has emerged.")
            .lootTable(new MobLootTable("RIDER_OF_THE_DEEP",
                    drop(ItemType.RAW_FISH, 2, 100),
                    drop(ItemType.ROTTEN_FLESH, 2, 100),
                    drop(ItemType.FEATHER, 2, 100),
                    drop(ItemType.RAW_CHICKEN, 2, 100),
                    drop(ItemType.ENCHANTED_ROTTEN_FLESH, 1, 1),
                    drop(ItemType.ENCHANTED_FEATHER, 1, 1),
                    drop(ItemType.ENCHANTED_RAW_CHICKEN, 1, 1),
                    drop(ItemType.ENCHANTED_RAW_FISH, 1, 1),
                    drop(ItemType.AQUAMARINE_DYE, 1, 0.00002)))
            .build();

    static final SeaCreatureProfile CATFISH = SeaCreatureProfile.builder("CATFISH")
            .displayName("Catfish").level(59).rarity(Rarity.RARE)
            .entityType(EntityType.OCELOT)
            .health(26000D).damage(250D)
            .mobTypes(MobType.AQUATIC, MobType.ANIMAL)
            .fishingXpReward(737).coins(73).xpOrbs(77)
            .bestiary(20, 6)
            .behaviour(SeaCreatureBehaviour.aggressive(1.8, 20, 24))
            .headTexture("e18f77331b2cab64e2b430fa8e4273e4db7f78fcdfa4b1a9a418af47375056eb")
            .catchMessage("Huh? A Catfish!")
            .lootTable(new MobLootTable("CATFISH",
                    drop(ItemType.RAW_FISH, 8, 100),
                    drop(ItemType.PUFFERFISH, 8, 100),
                    drop(ItemType.TROPICAL_FISH, 8, 100),
                    drop(ItemType.RAW_SALMON, 8, 100),
                    drop(ItemType.ENCHANTED_RAW_FISH, 1, 5),
                    drop(ItemType.ENCHANTED_RAW_SALMON, 1, 5),
                    drop(ItemType.ENCHANTED_TROPICAL_FISH, 1, 5),
                    drop(ItemType.ENCHANTED_PUFFERFISH, 1, 5),
                    drop(ItemType.AQUAMARINE_DYE, 1, 0.00004)))
            .build();

    /* ---------- hub ---------- */

    static final SeaCreatureProfile SEA_WALKER = SeaCreatureProfile.builder("SEA_WALKER")
            .displayName("Sea Walker").level(1).rarity(Rarity.COMMON)
            .entityType(EntityType.ZOMBIE)
            .health(50D).damage(5D)
            .mobTypes(MobType.AQUATIC, MobType.UNDEAD)
            .fishingXpReward(25).coins(1).xpOrbs(1)
            .bestiary(15, 4)
            .behaviour(SeaCreatureBehaviour.aggressive(1.8, 20, 24))
            .headTexture("d88ba8bb50b79e441e47b7e452764d5fff6693779d2dadd9f7f52f98d7ea0").wearsHead()
            .speed(110D).heldItem(Material.DIAMOND_SWORD)
            .ability(SeaCreatureAbilities.shoot(Material.ARROW, 60, 5))
            .catchMessage("You caught a Sea Walker.")
            .lootTable(new MobLootTable("SEA_WALKER",
                    drop(ItemType.ROTTEN_FLESH, 1, 100),
                    drop(ItemType.RAW_FISH, 1, 100),
                    drop(ItemType.WALKER_SCUTE, 1, 5),
                    drop(ItemType.AQUAMARINE_DYE, 1, 0.00001)))
            .build();

    static final SeaCreatureProfile SEA_ARCHER = SeaCreatureProfile.builder("SEA_ARCHER")
            .displayName("Sea Archer").level(1).rarity(Rarity.UNCOMMON)
            .entityType(EntityType.SKELETON)
            .health(75D).damage(10D)
            .mobTypes(MobType.AQUATIC, MobType.SKELETAL)
            .fishingXpReward(25).coins(1).xpOrbs(1)
            .bestiary(15, 4)
            .behaviour(SeaCreatureBehaviour.aggressive(1.6, 20, 16))
            .catchMessage("You reeled in a Sea Archer.")
            .lootTable(new MobLootTable("SEA_ARCHER",
                    drop(ItemType.BONE, 2, 100),
                    drop(ItemType.RAW_FISH, 2, 100),
                    drop(ItemType.SOGGY_SKULL, 1, 10),
                    drop(ItemType.BONE_DYE, 1, 0.00003333),
                    drop(ItemType.AQUAMARINE_DYE, 1, 0.00002)))
            .build();

    static final SeaCreatureProfile SEA_LEECH = SeaCreatureProfile.builder("SEA_LEECH")
            .displayName("Sea Leech").level(1).rarity(Rarity.RARE)
            .entityType(EntityType.SILVERFISH)
            .health(100D).damage(15D)
            .mobTypes(MobType.AQUATIC, MobType.ARTHROPOD)
            .fishingXpReward(25).coins(1).xpOrbs(1)
            .bestiary(20, 6)
            .behaviour(SeaCreatureBehaviour.aggressive(1.6, 20, 16))
            .headTexture("811a1173af3bead305e6339f555662e990d5faadb87e07299fa68ca828a6d2fb")
            .catchMessage("Gross! A Sea Leech!")
            .lootTable(new MobLootTable("SEA_LEECH",
                    drop(ItemType.RAW_FISH, 8, 100),
                    drop(ItemType.ENCHANTED_RAW_FISH, 1, 5),
                    drop(ItemType.LEECH_SUCKER, 1, 25),
                    drop(ItemType.AQUAMARINE_DYE, 1, 0.00004)))
            .build();

    static final SeaCreatureProfile OUTPOST_PROTECTOR = SeaCreatureProfile.builder("OUTPOST_PROTECTOR")
            .displayName("Outpost Protector").level(2).rarity(Rarity.EPIC)
            .entityType(EntityType.IRON_GOLEM)
            .health(150D).damage(20D)
            .mobTypes(MobType.AQUATIC, MobType.CONSTRUCT)
            .fishingXpReward(30).coins(3).xpOrbs(4)
            .bestiary(20, 7)
            .behaviour(SeaCreatureBehaviour.aggressive(1.6, 20, 16))
            .headTexture("22bcaceeb4162f400d44743315932ac820d3119ac8986a0161a726161ccc93fc")
            .ability(SeaCreatureAbilities.toss(60, 4))
            .catchMessage("You have awoken the Outpost Protector, prepare for a battle!")
            .lootTable(new MobLootTable("OUTPOST_PROTECTOR",
                    drop(ItemType.RAW_FISH, 32, 100),
                    drop(ItemType.ENCHANTED_RAW_FISH, 1, 20),
                    drop(ItemType.WILTED_ROSE, 1, 50),
                    drop(ItemType.AQUAMARINE_DYE, 1, 0.0002)))
            .build();

    static final SeaCreatureProfile HUB_GUARDIAN = SeaCreatureProfile.builder("HUB_GUARDIAN")
            .displayName("Hub Guardian").level(83).rarity(Rarity.LEGENDARY)
            .entityType(EntityType.GUARDIAN)
            .health(15D).damage(30D)
            .mobTypes(MobType.AQUATIC, MobType.SHIELDED, MobType.ELUSIVE)
            .fishingXpReward(1452).coins(166).xpOrbs(208)
            .bestiary(15, 6)
            .behaviour(SeaCreatureBehaviour.aggressive(2.5, 20, 28))
            .headTexture("221025434045bda7025b3e514b316a4b770c6faa4ba9adb4be3809526db77f9d")
            .catchMessage("You've discovered a Hub Guardian of the sea.")
            .lootTable(new MobLootTable("HUB_GUARDIAN",
                    drop(ItemType.PRISMARINE_SHARD, 32, 100),
                    drop(ItemType.PRISMARINE_CRYSTALS, 32, 100),
                    drop(ItemType.ENCHANTED_RAW_FISH, 8, 100),
                    drop(ItemType.GLISTENING_SCALE, 1, 100),
                    drop(ItemType.ENCHANTED_COOKED_FISH, 1, 5),
                    drop(ItemType.AQUAMARINE_DYE, 1, 0.002)))
            .build();

    static final SeaCreatureProfile WATER_HYDRA = SeaCreatureProfile.builder("WATER_HYDRA")
            .displayName("Water Hydra").level(124).rarity(Rarity.MYTHIC)
            .entityType(EntityType.ZOMBIE)
            .health(10D).damage(30D)
            .mobTypes(MobType.AQUATIC, MobType.SHIELDED, MobType.ELUSIVE)
            .fishingXpReward(3100).coins(620).xpOrbs(624)
            .bestiary(15, 8)
            .behaviour(SeaCreatureBehaviour.aggressive(1.8, 20, 24))
            .speed(180D)
            .ability(SeaCreatureAbilities.splitInTwo(() -> WaterSeaCreatures.WATER_HYDRA_HALF,
                    "<7><i>The <d>Water Hydra <7>split itself in two! Watch out!"))
            .catchMessage("The Water Hydra has come to test your strength.")
            .lootTable(new MobLootTable("WATER_HYDRA",
                    drop(ItemType.SPONGE, 32, 100),
                    drop(ItemType.ENCHANTED_RAW_FISH, 8, 100),
                    drop(ItemType.HYDRA_HEART, 1, 100),
                    drop(ItemType.WATER_HYDRA_HEAD, 1, 25),
                    drop(ItemType.ENCHANTED_COOKED_FISH, 1, 5),
                    drop(ItemType.AQUAMARINE_DYE, 1, 0.004)))
            .build();

    private static final SeaCreatureProfile WATER_HYDRA_HALF = SeaCreatureProfile.builder("WATER_HYDRA_HALF")
            .displayName("Water Hydra").level(124).rarity(Rarity.MYTHIC)
            .entityType(EntityType.ZOMBIE)
            .health(5D).damage(30D).speed(180D)
            .mobTypes(MobType.AQUATIC, MobType.SHIELDED, MobType.ELUSIVE)
            .bestiary(15, 7)
            .behaviour(SeaCreatureBehaviour.aggressive(1.8, 20, 24))
            .build();

    /* ---------- jerry's workshop ---------- */

    static final SeaCreatureProfile FROZEN_STEVE = SeaCreatureProfile.builder("FROZEN_STEVE")
            .displayName("Frozen Steve").level(1).rarity(Rarity.COMMON)
            .entityType(EntityType.ZOMBIE)
            .health(150D).damage(10D)
            .mobTypes(MobType.AQUATIC, MobType.FROZEN, MobType.HUMANOID)
            .fishingXpReward(25).coins(1).xpOrbs(1)
            .bestiary(15, 4)
            .behaviour(SeaCreatureBehaviour.aggressive(1.6, 20, 16))
            .headTexture("54690f5aa6d0e800f9b8d1890fc158b921819a81dfd7342a2170e7efc46b9ed7").wearsHead()
            .catchMessage("Frozen Steve fell into the pond long ago, never to resurface...until now!")
            .lootTable(new MobLootTable("FROZEN_STEVE",
                    drop(ItemType.ICE_ESSENCE, 1, 100),
                    drop(ItemType.ICE, 4, 100),
                    drop(ItemType.SNOW_BLOCK, 1, 100),
                    drop(ItemType.WHITE_GIFT, 1, 10),
                    drop(ItemType.ICY_SINKER, 1, 0.5),
                    drop(ItemType.ICEBERG_DYE, 1, 0.00004),
                    drop(ItemType.AQUAMARINE_DYE, 1, 0.00001)))
            .build();

    static final SeaCreatureProfile FROSTY = SeaCreatureProfile.builder("FROSTY")
            .displayName("Frosty").level(3).rarity(Rarity.UNCOMMON)
            .entityType(EntityType.SNOW_GOLEM)
            .health(250D).damage(15D)
            .mobTypes(MobType.AQUATIC, MobType.FROZEN, MobType.CONSTRUCT)
            .fishingXpReward(30).coins(3).xpOrbs(3)
            .bestiary(15, 4)
            .behaviour(SeaCreatureBehaviour.passive(8))
            .ability(SeaCreatureAbilities.frosty())
            .catchMessage("It's a snowman! He looks harmless.")
            .lootTable(new MobLootTable("FROSTY",
                    drop(ItemType.ICE_ESSENCE, 2, 100),
                    drop(ItemType.ICE, 8, 100),
                    drop(ItemType.SNOW_BLOCK, 4, 100),
                    drop(ItemType.ICE_HUNK, 1, 100),
                    drop(ItemType.WHITE_GIFT, 1, 50),
                    drop(ItemType.GREEN_GIFT, 1, 10),
                    drop(ItemType.ICEBERG_DYE, 1, 0.0001),
                    drop(ItemType.AQUAMARINE_DYE, 1, 0.00002)))
            .build();

    static final SeaCreatureProfile GRINCH = SeaCreatureProfile.builder("GRINCH")
            .displayName("Grinch").level(25).rarity(Rarity.RARE)
            .entityType(EntityType.ZOMBIE)
            .health(3D).damage(1D)
            .mobTypes(MobType.AQUATIC, MobType.FROZEN, MobType.SHIELDED)
            .fishingXpReward(312).coins(31).xpOrbs(33)
            .bestiary(20, 6)
            .behaviour(SeaCreatureBehaviour.passive(8))
            .headTexture("2508e4a2f88502c019652b2437b76c82fedff9091389d88118ecc673f628b547").wearsHead()
            .speed(200D).ability(SeaCreatureAbilities.stealGifts())
            .catchMessage("The Grinch stole Jerry's gifts... Get them back!")
            .lootTable(new MobLootTable("GRINCH",
                    drop(ItemType.ICE_ESSENCE, 8, 100),
                    drop(ItemType.ICE, 16, 100),
                    drop(ItemType.SNOW_BLOCK, 8, 100),
                    drop(ItemType.WHITE_GIFT, 1, 100),
                    drop(ItemType.GREEN_GIFT, 1, 100),
                    drop(ItemType.RED_GIFT, 1, 10),
                    drop(ItemType.ENCHANTED_ICE, 1, 10),
                    drop(ItemType.ENCHANTED_SNOW_BLOCK, 1, 5),
                    drop(ItemType.ICEBERG_DYE, 1, 0.0002),
                    drop(ItemType.AQUAMARINE_DYE, 1, 0.00004)))
            .build();

    static final SeaCreatureProfile NUTCRACKER = SeaCreatureProfile.builder("NUTCRACKER")
            .displayName("Nutcracker").level(115).rarity(Rarity.EPIC)
            .entityType(EntityType.ZOMBIE)
            .health(400000D).damage(400D).defense(100D)
            .mobTypes(MobType.AQUATIC, MobType.FROZEN, MobType.HUMANOID)
            .fishingXpReward(1725).coins(172).xpOrbs(172)
            .bestiary(20, 7)
            .behaviour(SeaCreatureBehaviour.aggressive(1.6, 20, 16))
            .speed(50D)
            .ability(SeaCreatureAbilities.summon(400, () -> WaterSeaCreatures.TOY_SOLDIER,
                    "<6><l>CRACK! </l><r>A <c>Toy Soldier <f>has come to protect the <c>Nutcracker<f>!"))
            .catchMessage("You found a forgotten Nutcracker laying beneath the ice.")
            .lootTable(new MobLootTable("NUTCRACKER",
                    drop(ItemType.ICE_ESSENCE, 32, 100),
                    drop(ItemType.ICE, 32, 100),
                    drop(ItemType.SNOW_BLOCK, 32, 100),
                    drop(ItemType.WHITE_GIFT, 1, 100),
                    drop(ItemType.GREEN_GIFT, 1, 100),
                    drop(ItemType.RED_GIFT, 1, 25),
                    drop(ItemType.ENCHANTED_ICE, 1, 20),
                    drop(ItemType.ENCHANTED_SNOW_BLOCK, 1, 20),
                    drop(ItemType.WALNUT, 1, 10),
                    drop(ItemType.ENCHANTED_PACKED_ICE, 1, 0.2),
                    drop(ItemType.ICEBERG_DYE, 1, 0.001),
                    drop(ItemType.AQUAMARINE_DYE, 1, 0.0002)))
            .build();

    private static final SeaCreatureProfile TOY_SOLDIER = SeaCreatureProfile.builder("TOY_SOLDIER")
            .displayName("Toy Soldier").level(25).rarity(Rarity.EPIC)
            .entityType(EntityType.ZOMBIE)
            .health(500000D).damage(400D)
            .mobTypes(MobType.AQUATIC, MobType.FROZEN)
            .behaviour(SeaCreatureBehaviour.aggressive(1.6, 20, 16))
            .build();

    static final SeaCreatureProfile YETI = SeaCreatureProfile.builder("YETI")
            .displayName("Yeti").level(175).rarity(Rarity.LEGENDARY)
            .entityType(EntityType.ZOMBIE)
            .health(2000000D).damage(1000D)
            .mobTypes(MobType.AQUATIC, MobType.FROZEN, MobType.ELUSIVE)
            .fishingXpReward(3500).coins(350).xpOrbs(439)
            .bestiary(15, 6)
            .behaviour(SeaCreatureBehaviour.passive(8))
            .speed(20D).ability(SeaCreatureAbilities.shoot(Material.PACKED_ICE, 200, 0))
            .catchMessage("What is this creature!?")
            .lootTable(new MobLootTable("YETI",
                    drop(ItemType.ICE_ESSENCE, 64, 100),
                    drop(ItemType.ENCHANTED_ICE, 4, 100),
                    drop(ItemType.ENCHANTED_SNOW_BLOCK, 8, 100),
                    drop(ItemType.BLUE_ICE_HUNK, 1, 100),
                    drop(ItemType.WHITE_GIFT, 1, 100),
                    drop(ItemType.GREEN_GIFT, 1, 100),
                    drop(ItemType.RED_GIFT, 1, 100),
                    drop(ItemType.ENCHANTED_PACKED_ICE, 1, 50),
                    drop(ItemType.BABY_YETI_PET, 1, 3.5),
                    drop(ItemType.TRUE_ICE, 1, 5),
                    drop(ItemType.ICEBERG_DYE, 1, 0.004),
                    drop(ItemType.AQUAMARINE_DYE, 1, 0.002)))
            .build();

    static final SeaCreatureProfile REINDRAKE = SeaCreatureProfile.builder("REINDRAKE")
            .displayName("Reindrake").level(186).rarity(Rarity.MYTHIC)
            .entityType(EntityType.ENDER_DRAGON)
            .health(2500D).damage(0D)
            .mobTypes(MobType.FROZEN, MobType.SHIELDED, MobType.ELUSIVE)
            .fishingXpReward(4650).coins(930).xpOrbs(934)
            .bestiary(15, 8)
            .behaviour(SeaCreatureBehaviour.of(List.of(), List.of()))
            .ability(SeaCreatureAbilities.flyInCircles())
            .catchMessage("A Reindrake forms from the depths.")
            .lootTable(new MobLootTable("REINDRAKE",
                    drop(ItemType.BOBBIN_SCRIPTURES, 1, 1),
                    drop(ItemType.ICEBERG_DYE, 1, 0.01),
                    drop(ItemType.AQUAMARINE_DYE, 1, 0.004)))
            .build();

    /* ---------- spooky festival ---------- */

    static final SeaCreatureProfile JUMPIN_JACK = SeaCreatureProfile.builder("JUMPIN_JACK")
            .displayName("Jumpin' Jack").level(28).rarity(Rarity.COMMON)
            .entityType(EntityType.MAGMA_CUBE)
            .health(3500D).damage(125D)
            .mobTypes(MobType.AQUATIC, MobType.SPOOKY)
            .fishingXpReward(210).coins(21).xpOrbs(31)
            .bestiary(15, 4)
            .behaviour(SeaCreatureBehaviour.aggressive(1.6, 20, 16))
            .ability(SeaCreatureAbilities.explodeOnContact(2))
            .catchMessage("Watch out! It's Jumpin' Jack.")
            .lootTable(new MobLootTable("JUMPIN_JACK",
                    drop(ItemType.PUMPKIN, 1, 100),
                    drop(ItemType.GREEN_CANDY, 1, 100),
                    drop(ItemType.PURPLE_CANDY, 1, 10),
                    drop(ItemType.ENCHANTED_PUMPKIN, 1, 1),
                    drop(ItemType.PUMPKIN_GUTS, 1, 0.5),
                    drop(ItemType.MIDNIGHT_DYE, 1, 0.0001),
                    drop(ItemType.AQUAMARINE_DYE, 1, 0.00001)))
            .build();

    static final SeaCreatureProfile SCARECROW = SeaCreatureProfile.builder("SCARECROW")
            .displayName("Scarecrow").level(32).rarity(Rarity.UNCOMMON)
            .entityType(EntityType.SKELETON)
            .health(4500D).damage(150D)
            .mobTypes(MobType.AQUATIC, MobType.SPOOKY)
            .fishingXpReward(320).coins(32).xpOrbs(39)
            .bestiary(15, 4)
            .behaviour(SeaCreatureBehaviour.aggressive(1.6, 20, 16))
            .ability(SeaCreatureAbilities.shoot(Material.WHEAT, 30, 4))
            .catchMessage("Phew! It's only a Scarecrow.")
            .lootTable(new MobLootTable("SCARECROW",
                    drop(ItemType.PUMPKIN, 8, 100),
                    drop(ItemType.GREEN_CANDY, 2, 100),
                    drop(ItemType.PURPLE_CANDY, 1, 25),
                    drop(ItemType.ENCHANTED_PUMPKIN, 1, 2.5),
                    drop(ItemType.MIDNIGHT_DYE, 1, 0.0001),
                    drop(ItemType.AQUAMARINE_DYE, 1, 0.00002)))
            .build();

    static final SeaCreatureProfile NIGHTMARE = SeaCreatureProfile.builder("NIGHTMARE")
            .displayName("Nightmare").level(77).rarity(Rarity.RARE)
            .entityType(EntityType.SKELETON_HORSE)
            .health(35000D).damage(600D)
            .mobTypes(MobType.AQUATIC, MobType.SPOOKY, MobType.UNDEAD)
            .fishingXpReward(962).coins(96).xpOrbs(100)
            .bestiary(20, 6)
            .behaviour(SeaCreatureBehaviour.aggressive(1.8, 20, 24))
            .headTexture("578211e1b4d99d1c7bfda4838e48fc884c3eae376f58d932bc2f78b0a919f8e7")
            .ability(SeaCreatureAbilities.toss(100, 4))
            .catchMessage("You hear trotting from beneath the waves, you caught a Nightmare.")
            .lootTable(new MobLootTable("NIGHTMARE",
                    drop(ItemType.PUMPKIN, 16, 100),
                    drop(ItemType.GREEN_CANDY, 4, 100),
                    drop(ItemType.PURPLE_CANDY, 1, 50),
                    drop(ItemType.ENCHANTED_PUMPKIN, 1, 5),
                    drop(ItemType.LUCKY_HOOF, 1, 1),
                    drop(ItemType.MIDNIGHT_DYE, 1, 0.0001),
                    drop(ItemType.AQUAMARINE_DYE, 1, 0.00004)))
            .build();

    static final SeaCreatureProfile WEREWOLF = SeaCreatureProfile.builder("WEREWOLF")
            .displayName("Werewolf").level(69).rarity(Rarity.EPIC)
            .entityType(EntityType.ZOMBIE)
            .health(50000D).damage(250D)
            .mobTypes(MobType.AQUATIC, MobType.SPOOKY, MobType.ANIMAL)
            .fishingXpReward(1035).coins(103).xpOrbs(103)
            .bestiary(20, 7)
            .behaviour(SeaCreatureBehaviour.aggressive(1.8, 20, 24))
            .headTexture("ce4606c6d973a999aec1687c7e075f7d37db8185e88b844507f16b3e2b3eb690").wearsHead()
            .speed(120D).ability(SeaCreatureAbilities.fullMoonRage())
            .catchMessage("It must be a full moon, a Werewolf appears.")
            .lootTable(new MobLootTable("WEREWOLF",
                    drop(ItemType.PUMPKIN, 64, 100),
                    drop(ItemType.WEREWOLF_SKIN, 1, 100),
                    drop(ItemType.PURPLE_CANDY, 1, 100),
                    drop(ItemType.GREEN_CANDY, 8, 100),
                    drop(ItemType.ENCHANTED_PUMPKIN, 1, 15),
                    drop(ItemType.DEEP_SEA_ORB, 1, 0.2),
                    drop(ItemType.MIDNIGHT_DYE, 1, 0.001),
                    drop(ItemType.AQUAMARINE_DYE, 1, 0.0002)))
            .build();

    static final SeaCreatureProfile PHANTOM_FISHER = SeaCreatureProfile.builder("PHANTOM_FISHER")
            .displayName("Phantom Fisher").level(157).rarity(Rarity.LEGENDARY)
            .entityType(EntityType.ZOMBIE)
            .health(1000000D).damage(1000D)
            .mobTypes(MobType.AQUATIC, MobType.SPOOKY, MobType.ELUSIVE)
            .fishingXpReward(3140).coins(314).xpOrbs(393)
            .bestiary(15, 6)
            .behaviour(SeaCreatureBehaviour.passive(8))
            .heldItem(Material.FISHING_ROD)
            .ability(SeaCreatureAbilities.shoot(Material.PHANTOM_MEMBRANE, 40, 0))
            .catchMessage("The spirit of a long lost Phantom Fisher has come to haunt you.")
            .lootTable(new MobLootTable("PHANTOM_FISHER",
                    drop(ItemType.ENCHANTED_PUMPKIN, 1, 100),
                    drop(ItemType.GREEN_CANDY, 32, 100),
                    drop(ItemType.PURPLE_CANDY, 8, 100),
                    drop(ItemType.PHANTOM_HOOK, 1, 2),
                    drop(ItemType.POLISHED_PUMPKIN, 1, 1),
                    drop(ItemType.DEEP_SEA_ORB, 1, 1),
                    drop(ItemType.MIDNIGHT_DYE, 1, 0.002),
                    drop(ItemType.AQUAMARINE_DYE, 1, 0.002)))
            .build();

    static final SeaCreatureProfile GRIM_REAPER = SeaCreatureProfile.builder("GRIM_REAPER")
            .displayName("Grim Reaper").level(312).rarity(Rarity.MYTHIC)
            .entityType(EntityType.WITHER_SKELETON)
            .health(3000000D).damage(2100D)
            .mobTypes(MobType.AQUATIC, MobType.SPOOKY, MobType.ELUSIVE)
            .fishingXpReward(7800).coins(1560).xpOrbs(1564)
            .bestiary(15, 8)
            .behaviour(SeaCreatureBehaviour.aggressive(1.6, 20, 16))
            .heldItem(Material.DIAMOND_HOE)
            .ability(SeaCreatureAbilities.shoot(Material.BLUE_ICE, 30, 0))
            .catchMessage("This can't be! The manifestation of death himself!")
            .lootTable(new MobLootTable("GRIM_REAPER",
                    drop(ItemType.ENCHANTED_PUMPKIN, 8, 100),
                    drop(ItemType.GREEN_CANDY, 64, 100),
                    drop(ItemType.PURPLE_CANDY, 32, 100),
                    drop(ItemType.SOUL_FRAGMENT, 1, 100),
                    drop(ItemType.VAMPIRE_FANG, 1, 5),
                    drop(ItemType.DEEP_SEA_ORB, 1, 4),
                    drop(ItemType.POLISHED_PUMPKIN, 1, 2.5),
                    drop(ItemType.BOBBIN_SCRIPTURES, 1, 1),
                    drop(ItemType.SHREDDED_LINE, 1, 2.5),
                    drop(ItemType.MIDNIGHT_DYE, 1, 0.01),
                    drop(ItemType.AQUAMARINE_DYE, 1, 0.004)))
            .build();

    /* ---------- fishing festival ---------- */

    static final SeaCreatureProfile NURSE_SHARK = SeaCreatureProfile.builder("NURSE_SHARK")
            .displayName("Nurse Shark").level(22).rarity(Rarity.UNCOMMON)
            .entityType(EntityType.ZOMBIE)
            .health(2500D).damage(80D)
            .mobTypes(MobType.AQUATIC, MobType.ANIMAL)
            .fishingXpReward(220).coins(22).xpOrbs(26)
            .bestiary(15, 4)
            .behaviour(SeaCreatureBehaviour.aggressive(1.8, 20, 24))
            .headTexture("2067ccefba5d811f47e3e18438556b704393aafcafccedd5d0981999286f598a").wearsHead()
            .speed(130D).ability(SeaCreatureAbilities.shoot(Material.ARROW, 80, 5))
            .catchMessage("A tiny fin emerges from the water, you've caught a Nurse Shark.")
            .lootTable(new MobLootTable("NURSE_SHARK",
                    drop(ItemType.SHARK_FIN, 1, 100),
                    drop(ItemType.NURSE_SHARK_TOOTH, 1, 5),
                    drop(ItemType.CARNIVAL_TICKET, 1, 0.1),
                    drop(ItemType.AQUAMARINE_DYE, 1, 0.00002)))
            .build();

    static final SeaCreatureProfile BLUE_SHARK = SeaCreatureProfile.builder("BLUE_SHARK")
            .displayName("Blue Shark").level(52).rarity(Rarity.RARE)
            .entityType(EntityType.ZOMBIE)
            .health(25000D).damage(150D)
            .mobTypes(MobType.AQUATIC, MobType.ANIMAL)
            .fishingXpReward(650).coins(65).xpOrbs(67)
            .bestiary(20, 6)
            .behaviour(SeaCreatureBehaviour.aggressive(1.8, 20, 24))
            .headTexture("381e1d06e5f0654a682a3264905b5dc4b8e7b613ab6697ac45f2e0da3bc9b4fd").wearsHead()
            .speed(120D)
            .catchMessage("You spot a fin as blue as the water it came from, it's a Blue Shark.")
            .lootTable(new MobLootTable("BLUE_SHARK",
                    drop(ItemType.SHARK_FIN, 2, 100),
                    drop(ItemType.BLUE_SHARK_TOOTH, 1, 5),
                    drop(ItemType.CARNIVAL_TICKET, 1, 0.5),
                    drop(ItemType.AQUAMARINE_DYE, 1, 0.00004)))
            .build();

    static final SeaCreatureProfile TIGER_SHARK = SeaCreatureProfile.builder("TIGER_SHARK")
            .displayName("Tiger Shark").level(99).rarity(Rarity.EPIC)
            .entityType(EntityType.ZOMBIE)
            .health(250000D).damage(300D)
            .mobTypes(MobType.AQUATIC, MobType.ANIMAL)
            .fishingXpReward(1485).coins(148).xpOrbs(149)
            .bestiary(20, 7)
            .behaviour(SeaCreatureBehaviour.aggressive(1.8, 20, 24))
            .headTexture("ea575977e6bd0c7add94e2d8fdcc2af77e36c44d6b4c67788862a94000be6399").wearsHead()
            .speed(120D).ability(SeaCreatureAbilities.shoot(Material.GHAST_TEAR, 60, 3))
            .catchMessage("A striped beast bounds from the depths, the wild Tiger Shark!")
            .lootTable(new MobLootTable("TIGER_SHARK",
                    drop(ItemType.SHARK_FIN, 4, 100),
                    drop(ItemType.TIGER_SHARK_TOOTH, 1, 5),
                    drop(ItemType.CARNIVAL_TICKET, 1, 1),
                    drop(ItemType.AQUAMARINE_DYE, 1, 0.0002)))
            .build();

    static final SeaCreatureProfile GREAT_WHITE_SHARK = SeaCreatureProfile.builder("GREAT_WHITE_SHARK")
            .displayName("Great White Shark").level(160).rarity(Rarity.LEGENDARY)
            .entityType(EntityType.ZOMBIE)
            .health(1500000D).damage(750D)
            .mobTypes(MobType.AQUATIC, MobType.ANIMAL, MobType.ELUSIVE)
            .fishingXpReward(3200).coins(320).xpOrbs(401)
            .bestiary(15, 6)
            .behaviour(SeaCreatureBehaviour.aggressive(1.8, 20, 24))
            .speed(120D).ability(SeaCreatureAbilities.shoot(Material.GHAST_TEAR, 60, 3))
            .catchMessage("Hide no longer, a Great White Shark has tracked your scent and thirsts for your blood!")
            .lootTable(new MobLootTable("GREAT_WHITE_SHARK",
                    drop(ItemType.SHARK_FIN, 16, 100),
                    drop(ItemType.GREAT_WHITE_SHARK_TOOTH, 1, 7.5),
                    drop(ItemType.CARNIVAL_TICKET, 1, 5),
                    drop(ItemType.ENCHANTED_SHARK_FIN, 1, 5),
                    drop(ItemType.MEGALODON_PET, 1, 2.5),
                    drop(ItemType.AQUAMARINE_DYE, 1, 0.002)))
            .build();

    /* ---------- hotspots ---------- */

    static final SeaCreatureProfile FROG_MAN = SeaCreatureProfile.builder("FROG_MAN")
            .displayName("Frog Man").level(24).rarity(Rarity.COMMON)
            .entityType(EntityType.ZOMBIE)
            .health(2500D).damage(100D)
            .mobTypes(MobType.AQUATIC, MobType.ANIMAL, MobType.HUMANOID)
            .fishingXpReward(180).coins(18).xpOrbs(26)
            .bestiary(15, 4)
            .behaviour(SeaCreatureBehaviour.aggressive(1.6, 20, 16))
            .headTexture("6157f19da077a3df49b2925fb6e8b400222ba6e559e86815f9b296d9e9667dd7").wearsHead()
            .ability(SeaCreatureAbilities.shoot(Material.ARROW, 60, 6))
            .catchMessage("Is it a frog? Is it a man? Well, yes, sorta, IT'S FROG MAN!!!!!!")
            .lootTable(new MobLootTable("FROG_MAN",
                    drop(ItemType.HALF_EATEN_MUSHROOM, 1, 100),
                    drop(ItemType.CLAY_BALL, 1, 100),
                    drop(ItemType.RAW_FISH, 1, 100),
                    drop(ItemType.AQUAMARINE_DYE, 1, 0.00001)))
            .build();

    static final SeaCreatureProfile INKLING = SeaCreatureProfile.builder("INKLING")
            .displayName("Inkling").level(38).rarity(Rarity.UNCOMMON)
            .entityType(EntityType.GLOW_SQUID)
            .health(6500D).damage(175D)
            .mobTypes(MobType.AQUATIC, MobType.ANIMAL)
            .fishingXpReward(380).coins(38).xpOrbs(45)
            .bestiary(15, 4)
            .behaviour(SeaCreatureBehaviour.passive(8))
            .ability(SeaCreatureAbilities.inkling())
            .catchMessage("You get an inkling that you've caught... an Inkling!")
            .lootTable(new MobLootTable("INKLING",
                    drop(ItemType.INK_SAC, 2, 100),
                    drop(ItemType.CLAY_BALL, 2, 100),
                    drop(ItemType.RAW_FISH, 2, 100),
                    drop(ItemType.INK_SPLAT, 1, 5),
                    drop(ItemType.ENCHANTED_INK_SAC, 1, 1),
                    drop(ItemType.ENCHANTED_CLAY_BALL, 1, 1),
                    drop(ItemType.ENCHANTED_RAW_FISH, 1, 1),
                    drop(ItemType.SQUID_BOOTS, 1, 0.5),
                    drop(ItemType.SQUID_PET, 1, 0.5),
                    drop(ItemType.AQUAMARINE_DYE, 1, 0.00002)))
            .build();

    static final SeaCreatureProfile SNAPPING_TURTLE = SeaCreatureProfile.builder("SNAPPING_TURTLE")
            .displayName("Snapping Turtle").level(60).rarity(Rarity.RARE)
            .entityType(EntityType.TURTLE)
            .health(35000D).damage(200D)
            .mobTypes(MobType.AQUATIC, MobType.ANIMAL)
            .fishingXpReward(750).coins(75).xpOrbs(78)
            .bestiary(20, 6)
            .behaviour(SeaCreatureBehaviour.aggressive(1.6, 20, 16))
            .headTexture("e08fc1ae87a7035d32b0b0da58de4801463aaf8b238618024aacb0c515ae3bba")
            .catchMessage("A Snapping Turtle is coming your way, and it's ANGRY!")
            .lootTable(new MobLootTable("SNAPPING_TURTLE",
                    drop(ItemType.CLAY_BALL, 8, 100),
                    drop(ItemType.RAW_FISH, 8, 100),
                    drop(ItemType.ENCHANTED_CLAY_BALL, 1, 5),
                    drop(ItemType.ENCHANTED_RAW_FISH, 1, 5),
                    drop(ItemType.BROKEN_RADAR, 1, 2.5),
                    drop(ItemType.EDIBLE_SEAWEED, 1, 1),
                    drop(ItemType.AQUAMARINE_DYE, 1, 0.00004)))
            .build();

    static final SeaCreatureProfile MANTA_RAY = SeaCreatureProfile.builder("MANTA_RAY")
            .displayName("Manta Ray").level(124).rarity(Rarity.EPIC)
            .entityType(EntityType.PHANTOM)
            .health(500000D).damage(500D)
            .mobTypes(MobType.AQUATIC, MobType.ANIMAL)
            .fishingXpReward(1860).coins(186).xpOrbs(186)
            .bestiary(20, 7)
            .behaviour(SeaCreatureBehaviour.aggressive(2.5, 20, 28))
            .catchMessage("A majestic creature rises from the water. It's a Manta Ray.")
            .lootTable(new MobLootTable("MANTA_RAY",
                    drop(ItemType.CLAY_BALL, 32, 100),
                    drop(ItemType.RAW_FISH, 32, 100),
                    drop(ItemType.ENCHANTED_CLAY_BALL, 1, 20),
                    drop(ItemType.ENCHANTED_RAW_FISH, 1, 20),
                    drop(ItemType.ENCHANTED_COOKED_FISH, 1, 0.2),
                    drop(ItemType.ENCHANTED_CLAY_BLOCK, 1, 0.2),
                    drop(ItemType.AQUAMARINE_DYE, 1, 0.0002)))
            .build();

    static final SeaCreatureProfile BLUE_RINGED_OCTOPUS = SeaCreatureProfile.builder("BLUE_RINGED_OCTOPUS")
            .displayName("Blue Ringed Octopus").level(237).rarity(Rarity.LEGENDARY)
            .entityType(EntityType.GLOW_SQUID)
            .health(4000000D).damage(4000D)
            .mobTypes(MobType.AQUATIC, MobType.ANIMAL, MobType.ELUSIVE)
            .fishingXpReward(4740).coins(474).xpOrbs(594)
            .bestiary(15, 6)
            .behaviour(SeaCreatureBehaviour.aggressive(2.2, 5, 24))
            .catchMessage("A garish set of tentacles arise. It's a Blue Ringed Octopus!")
            .lootTable(new MobLootTable("BLUE_RINGED_OCTOPUS",
                    drop(ItemType.ENCHANTED_CLAY_BALL, 1, 100),
                    drop(ItemType.ENCHANTED_RAW_FISH, 1, 100),
                    drop(ItemType.BLUE_RING, 1, 100),
                    drop(ItemType.OCTOPUS_TENDRIL, 1, 1),
                    drop(ItemType.ENCHANTED_CLAY_BLOCK, 1, 1),
                    drop(ItemType.ENCHANTED_COOKED_FISH, 1, 1),
                    drop(ItemType.AQUAMARINE_DYE, 1, 0.002)))
            .build();

    static final SeaCreatureProfile WIKI_TIKI = SeaCreatureProfile.builder("WIKI_TIKI")
            .displayName("Wiki Tiki").level(592).rarity(Rarity.MYTHIC)
            .entityType(EntityType.IRON_GOLEM)
            .health(75000000D).damage(12500D)
            .mobTypes(MobType.AQUATIC, MobType.CONSTRUCT, MobType.ELUSIVE)
            .fishingXpReward(14800).coins(2960).xpOrbs(2964)
            .bestiary(15, 8)
            .behaviour(SeaCreatureBehaviour.aggressive(1.6, 20, 16))
            .ability(SeaCreatureAbilities.laserTotems(() -> WaterSeaCreatures.WIKI_TIKI_LASER_TOTEM))
            .catchMessage("The water bubbles and froths. A massive form emerges- you have disturbed the Wiki Tiki! You shall pay the price.")
            .lootTable(new MobLootTable("WIKI_TIKI",
                    drop(ItemType.ENCHANTED_CLAY_BALL, 8, 100),
                    drop(ItemType.ENCHANTED_RAW_FISH, 8, 100),
                    drop(ItemType.ENCHANTED_JUNGLE_LOG, 8, 100),
                    drop(ItemType.ENCHANTED_CLAY_BLOCK, 1, 5),
                    drop(ItemType.ENCHANTED_COOKED_FISH, 1, 5),
                    drop(ItemType.BOBBIN_SCRIPTURES, 1, 2.5),
                    drop(ItemType.TROUBLED_BUBBLE, 1, 2),
                    drop(ItemType.TIKI_MASK, 1, 0.66),
                    drop(ItemType.AQUAMARINE_DYE, 1, 0.004)))
            .build();

    private static final SeaCreatureProfile WIKI_TIKI_LASER_TOTEM = SeaCreatureProfile.builder("WIKI_TIKI_LASER_TOTEM")
            .displayName("Wiki Tiki Laser Totem").level(100).rarity(Rarity.MYTHIC)
            .entityType(EntityType.SHULKER)
            .health(5D).damage(8000D)
            .mobTypes(MobType.AQUATIC, MobType.SHIELDED)
            .behaviour(SeaCreatureBehaviour.of(List.of(), List.of()))
            .ability(SeaCreatureAbilities.shoot(Material.BLAZE_POWDER, 40, 0))
            .build();

    /* ---------- special ---------- */

    static final SeaCreatureProfile MITHRIL_GRUBBER = SeaCreatureProfile.builder("MITHRIL_GRUBBER")
            .displayName("Mithril Grubber").level(29).rarity(Rarity.UNCOMMON)
            .entityType(EntityType.SILVERFISH)
            .health(6000D).damage(75D)
            .mobTypes(MobType.AQUATIC, MobType.ARTHROPOD)
            .fishingXpReward(290).coins(29).xpOrbs(34)
            .bestiary(10, 3)
            .behaviour(SeaCreatureBehaviour.aggressive(1.6, 20, 16))
            .headTexture("811a1173af3bead305e6339f555662e990d5faadb87e07299fa68ca828a6d2fb")
            .catchMessage("A leech of the mines surfaces... you've caught a Mithril Grubber.")
            .lootTable(new MobLootTable("MITHRIL_GRUBBER",
                    drop(ItemType.MITHRIL, 8, 100),
                    drop(ItemType.RAW_FISH, 1, 100),
                    drop(ItemType.ENCHANTED_MITHRIL, 1, 5),
                    drop(ItemType.PLASMA, 1, 2.5),
                    drop(ItemType.AQUAMARINE_DYE, 1, 0.00002)))
            .build();

    static final SeaCreatureProfile MEDIUM_MITHRIL_GRUBBER = SeaCreatureProfile.builder("MEDIUM_MITHRIL_GRUBBER")
            .displayName("Medium Mithril Grubber").level(33).rarity(Rarity.UNCOMMON)
            .entityType(EntityType.SILVERFISH)
            .health(7500D).damage(100D)
            .mobTypes(MobType.AQUATIC, MobType.ARTHROPOD)
            .fishingXpReward(330).coins(33).xpOrbs(39)
            .bestiary(10, 3)
            .behaviour(SeaCreatureBehaviour.aggressive(1.6, 20, 16))
            .headTexture("811a1173af3bead305e6339f555662e990d5faadb87e07299fa68ca828a6d2fb")
            .catchMessage("A leech of the mines surfaces... you've caught a Medium Mithril Grubber.")
            .lootTable(new MobLootTable("MEDIUM_MITHRIL_GRUBBER",
                    drop(ItemType.MITHRIL, 16, 100),
                    drop(ItemType.RAW_FISH, 2, 100),
                    drop(ItemType.ENCHANTED_MITHRIL, 1, 10),
                    drop(ItemType.PLASMA, 2, 2.5),
                    drop(ItemType.AQUAMARINE_DYE, 1, 0.00002)))
            .build();

    static final SeaCreatureProfile LARGE_MITHRIL_GRUBBER = SeaCreatureProfile.builder("LARGE_MITHRIL_GRUBBER")
            .displayName("Large Mithril Grubber").level(41).rarity(Rarity.UNCOMMON)
            .entityType(EntityType.SILVERFISH)
            .health(10000D).damage(150D)
            .mobTypes(MobType.AQUATIC, MobType.ARTHROPOD)
            .fishingXpReward(410).coins(41).xpOrbs(49)
            .bestiary(10, 3)
            .behaviour(SeaCreatureBehaviour.aggressive(1.6, 20, 16))
            .headTexture("811a1173af3bead305e6339f555662e990d5faadb87e07299fa68ca828a6d2fb")
            .catchMessage("A leech of the mines surfaces... you've caught a Large Mithril Grubber.")
            .lootTable(new MobLootTable("LARGE_MITHRIL_GRUBBER",
                    drop(ItemType.MITHRIL, 32, 100),
                    drop(ItemType.RAW_FISH, 4, 100),
                    drop(ItemType.ENCHANTED_MITHRIL, 1, 20),
                    drop(ItemType.PLASMA, 4, 2.5),
                    drop(ItemType.AQUAMARINE_DYE, 1, 0.00002)))
            .build();

    static final SeaCreatureProfile BLOATED_MITHRIL_GRUBBER = SeaCreatureProfile.builder("BLOATED_MITHRIL_GRUBBER")
            .displayName("Bloated Mithril Grubber").level(49).rarity(Rarity.UNCOMMON)
            .entityType(EntityType.SILVERFISH)
            .health(15000D).damage(200D)
            .mobTypes(MobType.AQUATIC, MobType.ARTHROPOD)
            .fishingXpReward(490).coins(49).xpOrbs(58)
            .bestiary(10, 3)
            .behaviour(SeaCreatureBehaviour.aggressive(1.6, 20, 16))
            .headTexture("811a1173af3bead305e6339f555662e990d5faadb87e07299fa68ca828a6d2fb")
            .catchMessage("A leech of the mines surfaces... you've caught a Bloated Mithril Grubber.")
            .lootTable(new MobLootTable("BLOATED_MITHRIL_GRUBBER",
                    drop(ItemType.ENCHANTED_MITHRIL, 1, 100),
                    drop(ItemType.ENCHANTED_MITHRIL, 1, 40),
                    drop(ItemType.RAW_FISH, 16, 100),
                    drop(ItemType.PLASMA, 12, 2.5),
                    drop(ItemType.AQUAMARINE_DYE, 1, 0.00002)))
            .build();

    static final SeaCreatureProfile OASIS_SHEEP = SeaCreatureProfile.builder("OASIS_SHEEP")
            .displayName("Oasis Sheep").level(4).rarity(Rarity.UNCOMMON)
            .entityType(EntityType.SHEEP)
            .health(6000D).damage(0D)
            .mobTypes(MobType.AQUATIC, MobType.ANIMAL)
            .fishingXpReward(40).coins(4).xpOrbs(5)
            .bestiary(10, 3)
            .behaviour(SeaCreatureBehaviour.passive(8))
            .headTexture("292df216ecd27624ac771bacfbfe006e1ed84a79e9270be0f88e9c8791d1ece4")
            .catchMessage("An Oasis Sheep appears from the water.")
            .lootTable(new MobLootTable("OASIS_SHEEP",
                    drop(ItemType.MUTTON, 8, 100),
                    drop(ItemType.WHITE_WOOL, 8, 100),
                    drop(ItemType.ENCHANTED_MUTTON, 1, 5),
                    drop(ItemType.ENCHANTED_WOOL, 1, 5),
                    drop(ItemType.AQUAMARINE_DYE, 1, 0.00002)))
            .build();

    static final SeaCreatureProfile OASIS_RABBIT = SeaCreatureProfile.builder("OASIS_RABBIT")
            .displayName("Oasis Rabbit").level(4).rarity(Rarity.UNCOMMON)
            .entityType(EntityType.RABBIT)
            .health(6000D).damage(0D)
            .mobTypes(MobType.AQUATIC, MobType.ANIMAL)
            .fishingXpReward(40).coins(4).xpOrbs(5)
            .bestiary(10, 3)
            .behaviour(SeaCreatureBehaviour.passive(8))
            .headTexture("b50459bcb08db5ce93e021079c1cfc038c9ebe7ad9a149516efe4d5ee8afb59f")
            .catchMessage("An Oasis Rabbit appears from the water.")
            .lootTable(new MobLootTable("OASIS_RABBIT",
                    drop(ItemType.RAW_RABBIT, 8, 100),
                    drop(ItemType.RABBIT_HIDE, 8, 100),
                    drop(ItemType.RABBIT_FOOT, 8, 100),
                    drop(ItemType.ENCHANTED_RAW_RABBIT, 1, 5),
                    drop(ItemType.ENCHANTED_RABBIT_HIDE, 1, 5),
                    drop(ItemType.ENCHANTED_RABBIT_FOOT, 1, 5),
                    drop(ItemType.AQUAMARINE_DYE, 1, 0.00002)))
            .build();

    static final SeaCreatureProfile CARROT_KING = SeaCreatureProfile.builder("CARROT_KING")
            .displayName("Carrot King").level(63).rarity(Rarity.RARE)
            .entityType(EntityType.RABBIT)
            .health(32000D).damage(275D)
            .mobTypes(MobType.AQUATIC, MobType.ANIMAL)
            .fishingXpReward(787).coins(78).xpOrbs(82)
            .bestiary(15, 6)
            .behaviour(SeaCreatureBehaviour.aggressive(1.8, 20, 24))
            .headTexture("b50459bcb08db5ce93e021079c1cfc038c9ebe7ad9a149516efe4d5ee8afb59f")
            .catchMessage("Is that even a fish? It's the Carrot King!")
            .lootTable(new MobLootTable("CARROT_KING",
                    drop(ItemType.ENCHANTED_CARROT, 1, 100),
                    drop(ItemType.ENCHANTED_RAW_RABBIT, 1, 100),
                    drop(ItemType.ENCHANTED_RAW_FISH, 1, 100),
                    drop(ItemType.ENCHANTED_RABBIT_FOOT, 1, 100),
                    drop(ItemType.ENCHANTED_RABBIT_HIDE, 1, 100),
                    drop(ItemType.RABBIT_HAT, 1, 5),
                    drop(ItemType.LUCKY_CLOVER_CORE, 1, 1),
                    drop(ItemType.AQUAMARINE_DYE, 1, 0.00004)))
            .build();

    /* ---------- galatea ---------- */

    static final SeaCreatureProfile BOGGED = SeaCreatureProfile.builder("BOGGED")
            .displayName("Bogged").level(25).rarity(Rarity.COMMON)
            .entityType(EntityType.BOGGED)
            .health(3000D).damage(100D)
            .mobTypes(MobType.AQUATIC, MobType.SKELETAL)
            .fishingXpReward(187).coins(18).xpOrbs(28)
            .bestiary(15, 4)
            .behaviour(SeaCreatureBehaviour.aggressive(1.6, 20, 16))
            .headTexture("a3b9003ba2d05562c75119b8a62185c67130e9282f7acbac4bc2824c21eb95d9")
            .heldItem(Material.BOW).ability(SeaCreatureAbilities.shoot(Material.ARROW, 40, 4))
            .catchMessage("You've hooked a Bogged!")
            .lootTable(new MobLootTable("BOGGED",
                    drop(ItemType.SEA_LUMIES, 1, 100),
                    drop(ItemType.MANGROVE_LOG, 8, 100),
                    drop(ItemType.ENCHANTED_MANGROVE_LOG, 1, 5),
                    drop(ItemType.AQUAMARINE_DYE, 1, 0.00001)))
            .build();

    static final SeaCreatureProfile WETWING = SeaCreatureProfile.builder("WETWING")
            .displayName("Wetwing").level(46).rarity(Rarity.UNCOMMON)
            .entityType(EntityType.CHICKEN)
            .health(8000D).damage(300D)
            .mobTypes(MobType.AQUATIC, MobType.UNDEAD, MobType.ANIMAL)
            .fishingXpReward(460).coins(46).xpOrbs(55)
            .bestiary(15, 4)
            .behaviour(SeaCreatureBehaviour.aggressive(1.6, 20, 16))
            .headTexture("dbc0f7c9e926c320ba472d4a88763ef932a660c470f786ac0c04c15a78fd505f")
            .catchMessage("Look! A Wetwing emerges!")
            .lootTable(new MobLootTable("WETWING",
                    drop(ItemType.SEA_LUMIES, 4, 100),
                    drop(ItemType.MANGROVE_LOG, 16, 100),
                    drop(ItemType.ENCHANTED_MANGROVE_LOG, 1, 10),
                    drop(ItemType.WET_WATER, 1, 2.5),
                    drop(ItemType.AQUAMARINE_DYE, 1, 0.00002)))
            .build();

    static final SeaCreatureProfile TADGANG = SeaCreatureProfile.builder("TADGANG")
            .displayName("Tadgang").level(29).rarity(Rarity.RARE)
            .entityType(EntityType.FROG)
            .health(5000D).damage(100D)
            .mobTypes(MobType.AQUATIC, MobType.ANIMAL)
            .fishingXpReward(362).coins(36).xpOrbs(37)
            .bestiary(20, 6)
            .behaviour(SeaCreatureBehaviour.aggressive(1.6, 20, 16))
            .headTexture("1608d86ffb297bf93b7190d24bc3b2dc094f8086740f7541a752fbe661f175fc")
            .catchMessage("A gang of Liltads!")
            .lootTable(new MobLootTable("TADGANG",
                    drop(ItemType.SEA_LUMIES, 8, 100),
                    drop(ItemType.MANGROVE_LOG, 32, 100),
                    drop(ItemType.ENCHANTED_MANGROVE_LOG, 1, 20),
                    drop(ItemType.GILL_MEMBRANE, 1, 20),
                    drop(ItemType.ENCHANTED_SEA_LUMIES, 1, 5),
                    drop(ItemType.AQUAMARINE_DYE, 1, 0.00004)))
            .build();

    /** One tadpole of a gang; {@code gang} counts the ones still alive. */
    static SeaCreatureProfile liltad(AtomicInteger gang) {
        return SeaCreatureProfile.builder("LILTAD")
                .displayName("Liltad").level(29).rarity(Rarity.RARE)
                .entityType(EntityType.TADPOLE)
                .health(1D).damage(0D)
                .mobTypes(MobType.AQUATIC, MobType.ANIMAL)
                .behaviour(SeaCreatureBehaviour.passive(8))
                .ability(SeaCreatureAbilities.turnIntoWhenLastOfGang(gang, () -> WaterSeaCreatures.TADGANG))
                .build();
    }

    static final SeaCreatureProfile ENT = SeaCreatureProfile.builder("ENT")
            .displayName("Ent").level(60).rarity(Rarity.EPIC)
            .entityType(EntityType.ZOMBIE)
            .health(25000D).damage(275D)
            .mobTypes(MobType.WOODLAND, MobType.AQUATIC)
            .fishingXpReward(900).coins(90).xpOrbs(90)
            .bestiary(20, 7)
            .behaviour(SeaCreatureBehaviour.aggressive(1.6, 20, 16))
            .headTexture("30519f79e5829136c3df10b6bd727db255717c87e5c102892ef67e7f46929515").wearsHead()
            .ability(SeaCreatureAbilities.shoot(Material.ARROW, 80, 6))
            .catchMessage("You've hooked an Ent, as ancient as the forest itself.")
            .lootTable(new MobLootTable("ENT",
                    drop(ItemType.SEA_LUMIES, 16, 100),
                    drop(ItemType.ENCHANTED_MANGROVE_LOG, 1, 100),
                    drop(ItemType.ENCHANTED_SEA_LUMIES, 1, 10),
                    drop(ItemType.MANGCORE, 1, 0.5),
                    drop(ItemType.AQUAMARINE_DYE, 1, 0.0002)))
            .build();

    static final SeaCreatureProfile THE_LOCH_EMPEROR = SeaCreatureProfile.builder("THE_LOCH_EMPEROR")
            .displayName("The Loch Emperor").level(101).rarity(Rarity.LEGENDARY)
            .entityType(EntityType.ELDER_GUARDIAN)
            .health(800000D).damage(100D)
            .mobTypes(MobType.AQUATIC, MobType.SKELETAL, MobType.ELUSIVE)
            .fishingXpReward(1767).coins(202).xpOrbs(252)
            .bestiary(15, 6)
            .behaviour(SeaCreatureBehaviour.aggressive(2.5, 20, 28))
            .catchMessage("The Loch Emperor arises from the depths.")
            .lootTable(new MobLootTable("THE_LOCH_EMPEROR",
                    drop(ItemType.ENCHANTED_SEA_LUMIES, 1, 100),
                    drop(ItemType.ENCHANTED_MANGROVE_LOG, 8, 100),
                    drop(ItemType.EMPERORS_SKULL, 1, 20),
                    drop(ItemType.FLYING_FISH_PET, 1, 5),
                    drop(ItemType.MANGCORE, 1, 2.5),
                    drop(ItemType.AQUAMARINE_DYE, 1, 0.002)))
            .build();

    static final SeaCreatureProfile NESSIE = SeaCreatureProfile.builder("NESSIE")
            .displayName("Nessie").level(292).rarity(Rarity.MYTHIC)
            .entityType(EntityType.ELDER_GUARDIAN)
            .health(2000000D).damage(2000D)
            .mobTypes(MobType.AQUATIC, MobType.ELUSIVE, MobType.ANIMAL)
            .fishingXpReward(7300).coins(1460).xpOrbs(1463)
            .bestiary(15, 8)
            .behaviour(SeaCreatureBehaviour.aggressive(5, 20, 28))
            .catchMessage("You've caused a disturbance in the loch. Could it be... Nessie?")
            .lootTable(new MobLootTable("NESSIE",
                    drop(ItemType.ENCHANTED_SEA_LUMIES, 4, 100),
                    drop(ItemType.ENCHANTED_MANGROVE_LOG, 32, 100),
                    drop(ItemType.MANGCORE, 1, 10),
                    drop(ItemType.MOUND_OF_SEAGRASS, 1, 2.5),
                    drop(ItemType.VIBRANT_CORAL, 1, 1),
                    drop(ItemType.AQUAMARINE_DYE, 1, 0.004)))
            .build();

    public static final List<SeaCreatureProfile> ALL = List.of(
            SQUID, SEA_WITCH, RIDER_OF_THE_DEEP, CATFISH,
            SEA_WALKER, SEA_ARCHER, SEA_LEECH, OUTPOST_PROTECTOR,
            HUB_GUARDIAN, WATER_HYDRA, FROZEN_STEVE, FROSTY,
            GRINCH, NUTCRACKER, YETI, REINDRAKE,
            JUMPIN_JACK, SCARECROW, NIGHTMARE, WEREWOLF,
            PHANTOM_FISHER, GRIM_REAPER, NURSE_SHARK, BLUE_SHARK,
            TIGER_SHARK, GREAT_WHITE_SHARK, FROG_MAN, INKLING,
            SNAPPING_TURTLE, MANTA_RAY, BLUE_RINGED_OCTOPUS, WIKI_TIKI,
            MITHRIL_GRUBBER, MEDIUM_MITHRIL_GRUBBER, LARGE_MITHRIL_GRUBBER, BLOATED_MITHRIL_GRUBBER,
            OASIS_SHEEP, OASIS_RABBIT, CARROT_KING, BOGGED,
            WETWING, TADGANG, ENT, THE_LOCH_EMPEROR,
            NESSIE);

    private static MobLootTable.Drop drop(ItemType type, int amount, double chancePercent) {
        return drop(type, amount, amount, chancePercent);
    }

    private static MobLootTable.Drop drop(ItemType type, int minimum, int maximum, double chancePercent) {
        return new MobLootTable.Drop(type, minimum, maximum, chancePercent, rarityOf(chancePercent));
    }

    private static BestiaryDropRarity rarityOf(double chancePercent) {
        if (chancePercent >= 100) return BestiaryDropRarity.COMMON;
        if (chancePercent >= 10) return BestiaryDropRarity.UNCOMMON;
        if (chancePercent >= 1) return BestiaryDropRarity.RARE;
        if (chancePercent >= 0.05) return BestiaryDropRarity.LEGENDARY;
        return BestiaryDropRarity.RNGESUS;
    }
}
