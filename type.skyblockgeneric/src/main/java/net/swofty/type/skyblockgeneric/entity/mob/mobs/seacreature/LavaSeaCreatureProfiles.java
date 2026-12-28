package net.swofty.type.skyblockgeneric.entity.mob.mobs.seacreature;

import lombok.experimental.UtilityClass;
import net.minestom.server.entity.EntityType;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentType;
import net.swofty.type.skyblockgeneric.entity.mob.MobType;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.seacreature.ability.LordJawbusAbility;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.seacreature.ability.MagmaSlugAbility;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.seacreature.ability.ThunderAbility;
import net.swofty.type.skyblockgeneric.loottable.BestiaryDropRarity;
import net.swofty.type.skyblockgeneric.loottable.MobLootTable;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

@UtilityClass
public class LavaSeaCreatureProfiles {

    public static final SeaCreatureProfile MAGMA_SLUG = SeaCreatureProfile.builder("MAGMA_SLUG")
            .displayName("Magma Slug")
            .level(186)
            .entityType(EntityType.MAGMA_CUBE)
            .health(500_000D).damage(6_000D).speed(50D)
            .behaviour(SeaCreatureBehaviour.aggressive(1.6, 20, 14))
            .mobTypes(MobType.MAGMATIC, MobType.CUBIC)
            .damageCooldownMs(400)
            .fishingXpReward(1860).xpOrbs(224).coins(186)
            .catchMessage("From beneath the lava appears a Magma Slug.")
            .ability(MagmaSlugAbility::new)
            .build();

    public static final SeaCreatureProfile MOOGMA = SeaCreatureProfile.builder("MOOGMA")
            .displayName("Moogma")
            .level(203)
            .entityType(EntityType.STRIDER)
            .health(750_000D).damage(7_000D).speed(75D)
            .behaviour(SeaCreatureBehaviour.aggressive(1.8, 22, 16))
            .mobTypes(MobType.MAGMATIC, MobType.ANIMAL)
            .damageCooldownMs(400)
            .fishingXpReward(2030).xpOrbs(243).coins(203)
            .catchMessage("You hear a faint Moo from the lava... A Moogma appears.")
            .lootTable(new MobLootTable("MOOGMA",
                    drop(ItemType.MAGMAFISH, 8, 100),
                    drop(ItemType.MOOGMA_PELT, 1, 100),
                    drop(ItemType.MOOGMA_LEGGINGS, 1, 2.5)))
            .build();

    public static final SeaCreatureProfile LAVA_LEECH = SeaCreatureProfile.builder("LAVA_LEECH")
            .displayName("Lava Leech")
            .level(215)
            .entityType(EntityType.SILVERFISH)
            .health(1_000_000D).damage(8_000D).speed(100D)
            .behaviour(SeaCreatureBehaviour.aggressive(2.4, 18, 14))
            .mobTypes(MobType.MAGMATIC, MobType.ARTHROPOD)
            .damageCooldownMs(350)
            .fishingXpReward(2687).xpOrbs(280).coins(268)
            .catchMessage("A small but fearsome Lava Leech emerges.")
            .lootTable(new MobLootTable("LAVA_LEECH",
                    drop(ItemType.MAGMAFISH, 16, 100),
                    drop(ItemType.CUP_OF_BLOOD, 1, 100),
                    drop(ItemType.BLADE_OF_THE_VOLCANO, 1, 2.5)))
            .build();

    public static final SeaCreatureProfile PYROCLASTIC_WORM = SeaCreatureProfile.builder("PYROCLASTIC_WORM")
            .displayName("Pyroclastic Worm")
            .level(221)
            .entityType(EntityType.MAGMA_CUBE)
            .health(1_200_000D).damage(8_000D).speed(95D)
            .behaviour(SeaCreatureBehaviour.aggressive(2.2, 18, 16))
            .mobTypes(MobType.MAGMATIC, MobType.CUBIC)
            .damageCooldownMs(350)
            .fishingXpReward(2762).xpOrbs(288).coins(276)
            .catchMessage("You feel the heat radiating as a Pyroclastic Worm surfaces.")
            .lootTable(new MobLootTable("PYROCLASTIC_WORM",
                    drop(ItemType.MAGMAFISH, 16, 100),
                    drop(ItemType.PYROCLASTIC_SCALE, 1, 100)))
            .build();

    public static final SeaCreatureProfile LAVA_FLAME = SeaCreatureProfile.builder("LAVA_FLAME")
            .displayName("Lava Flame")
            .level(219)
            .entityType(EntityType.BLAZE)
            .health(1_000_000D).damage(9_000D).speed(90D)
            .behaviour(SeaCreatureBehaviour.aggressive(2.5, 20, 20))
            .mobTypes(MobType.MAGMATIC, MobType.INFERNAL)
            .damageCooldownMs(350)
            .fishingXpReward(2737).xpOrbs(285).coins(273)
            .catchMessage("A Lava Flame flies out from beneath the lava.")
            .lootTable(new MobLootTable("LAVA_FLAME",
                    drop(ItemType.MAGMAFISH, 32, 100),
                    drop(ItemType.BLAZE_ROD, 32, 100),
                    drop(ItemType.FLAMING_HEART, 1, 100),
                    drop(ItemType.FLAMING_CHESTPLATE, 1, 2.5)))
            .build();

    public static final SeaCreatureProfile FIRE_EEL = SeaCreatureProfile.builder("FIRE_EEL")
            .displayName("Fire Eel")
            .level(243)
            .entityType(EntityType.PHANTOM)
            .health(2_000_000D).damage(9_500D).speed(100D)
            .behaviour(SeaCreatureBehaviour.aggressive(2.5, 18, 18))
            .mobTypes(MobType.MAGMATIC, MobType.ANIMAL)
            .damageCooldownMs(350)
            .fishingXpReward(3037).xpOrbs(316).coins(303)
            .catchMessage("A Fire Eel slithers out from the depths.")
            .lootTable(new MobLootTable("FIRE_EEL",
                    drop(ItemType.MAGMAFISH, 32, 100),
                    drop(ItemType.ORB_OF_ENERGY, 1, 100),
                    drop(ItemType.STAFF_OF_THE_VOLCANO, 1, 2.5)))
            .build();

    public static final SeaCreatureProfile TAURUS = SeaCreatureProfile.builder("TAURUS")
            .displayName("Taurus")
            .level(262)
            .entityType(EntityType.HOGLIN)
            .health(3_000_000D).damage(11_000D).speed(85D)
            .behaviour(SeaCreatureBehaviour.aggressive(2.4, 22, 22))
            .mobTypes(MobType.MAGMATIC, MobType.HUMANOID, MobType.ANIMAL)
            .damageCooldownMs(400)
            .fishingXpReward(3930).xpOrbs(393).coins(393)
            .catchMessage("Taurus and his steed emerge.")
            .lootTable(new MobLootTable("TAURUS",
                    drop(ItemType.SILVER_MAGMAFISH, 1, 100),
                    drop(ItemType.HORN_OF_TAURUS, 1, 100),
                    drop(ItemType.TAURUS_HELMET, 1, 2.5)))
            .build();

    public static final SeaCreatureProfile THUNDER = SeaCreatureProfile.builder("THUNDER")
            .displayName("Thunder")
            .level(324)
            .entityType(EntityType.ELDER_GUARDIAN)
            .health(35_000_000D).damage(5_000D).speed(70D)
            .behaviour(SeaCreatureBehaviour.aggressive(2.0, 25, 30))
            .mobTypes(MobType.MAGMATIC, MobType.ARCANE, MobType.ELUSIVE)
            .damageCooldownMs(400)
            .fishingXpReward(6480).xpOrbs(811).coins(648)
            .catchMessage("<c><l>You hear a massive rumble as Thunder emerges.")
            .lootTable(new MobLootTable("THUNDER",
                    drop(ItemType.SILVER_MAGMAFISH, 4, 100),
                    drop(ItemType.THUNDER_SHARDS, 1, 50),
                    drop(ItemType.ENCHANTED_BOOK, 1, 4)))
            .ability(ThunderAbility::new)
            .build();

    public static final SeaCreatureProfile LORD_JAWBUS = SeaCreatureProfile.builder("LORD_JAWBUS")
            .displayName("Lord Jawbus")
            .level(597)
            .entityType(EntityType.IRON_GOLEM)
            .health(100_000_000D).damage(10_000D).speed(70D)
            .behaviour(SeaCreatureBehaviour.aggressive(2.0, 25, 30))
            .mobTypes(MobType.MAGMATIC, MobType.CONSTRUCT, MobType.ELUSIVE)
            .damageCooldownMs(350)
            .fishingXpReward(14925).xpOrbs(2985).coins(2985)
            .catchMessage("<c><l>You have angered a legendary creature... Lord Jawbus has arrived.")
            .lootTable(new MobLootTable("LORD_JAWBUS",
                    drop(ItemType.SILVER_MAGMAFISH, 16, 100),
                    drop(ItemType.MAGMA_LORD_FRAGMENT, 1, 50),
                    drop(ItemType.BOBBIN_SCRIPTURES, 1, 2.5),
                    drop(ItemType.RADIOACTIVE_VIAL, 1, 1.25)))
            .ability(LordJawbusAbility::new)
            .build();

    public static final SeaCreatureProfile PLHLEGBLAST = SeaCreatureProfile.builder("PLHLEGBLAST")
            .displayName("Plhlegblast")
            .level(210)
            .entityType(EntityType.SQUID)
            .health(500_000_000D).damage(0D).speed(30D)
            .behaviour(SeaCreatureBehaviour.passive(8))
            .mobTypes(MobType.MAGMATIC, MobType.ELUSIVE, MobType.ANIMAL)
            .damageCooldownMs(400)
            .fishingXpReward(5250).xpOrbs(1053).coins(1050)
            .catchMessage("WOAH! A Plhlegblast appeared.")
            .lootTable(new MobLootTable("PLHLEGBLAST",
                    drop(ItemType.INK_SAC, 1, 100),
                    drop(ItemType.RAW_FISH, 1, 100),
                    drop(ItemType.ENCHANTED_INK_SAC, 1, 100),
                    drop(ItemType.SILVER_MAGMAFISH, 8, 100)))
            .build();

    public static final SeaCreatureProfile FRIED_CHICKEN = SeaCreatureProfile.builder("FRIED_CHICKEN")
            .displayName("Fried Chicken")
            .level(86)
            .entityType(EntityType.CHICKEN)
            .health(65_000D).damage(550D).speed(80D)
            .behaviour(SeaCreatureBehaviour.aggressive(1.8, 20, 16))
            .mobTypes(MobType.MAGMATIC, MobType.ANIMAL)
            .damageCooldownMs(400)
            .fishingXpReward(645).xpOrbs(94).coins(64)
            .catchMessage("Smells of burning. Must be a Fried Chicken.")
            .lootTable(new MobLootTable("FRIED_CHICKEN",
                    drop(ItemType.COAL, 1, 100),
                    drop(ItemType.MAGMA_CREAM, 1, 100),
                    drop(ItemType.RAW_CHICKEN, 1, 100),
                    drop(ItemType.FEATHER, 1, 100),
                    drop(ItemType.FRIED_FEATHER, 1, 10)))
            .build();

    public static final SeaCreatureProfile VOLCANIC_SNAIL = SeaCreatureProfile.builder("VOLCANIC_SNAIL")
            .displayName("Volcanic Snail")
            .level(90)
            .entityType(EntityType.SILVERFISH)
            .health(100_000D).damage(450D).speed(20D)
            .behaviour(SeaCreatureBehaviour.aggressive(0.6, 20, 16))
            .mobTypes(MobType.MAGMATIC, MobType.ANIMAL)
            .damageCooldownMs(400)
            .fishingXpReward(900).xpOrbs(108).coins(90)
            .catchMessage("You feel a burning sensation as you reel in a Volcanic Snail!")
            .lootTable(new MobLootTable("VOLCANIC_SNAIL",
                    drop(ItemType.COAL, 2, 100),
                    drop(ItemType.MAGMA_CREAM, 2, 100),
                    drop(ItemType.SEARED_ESCARGOT, 1, 5),
                    drop(ItemType.ENCHANTED_COAL, 1, 1),
                    drop(ItemType.ENCHANTED_MAGMA_CREAM, 1, 1)))
            .build();

    public static final SeaCreatureProfile FIREPROOF_WITCH = SeaCreatureProfile.builder("FIREPROOF_WITCH")
            .displayName("Fireproof Witch")
            .level(150)
            .entityType(EntityType.WITCH)
            .health(1_000_000D).damage(750D).speed(60D)
            .behaviour(SeaCreatureBehaviour.aggressive(1.5, 30, 16))
            .mobTypes(MobType.MAGMATIC, MobType.HUMANOID, MobType.ARCANE)
            .damageCooldownMs(450)
            .fishingXpReward(1875).xpOrbs(195).coins(187)
            .catchMessage("Trouble's brewing, it's a Fireproof Witch!")
            .lootTable(new MobLootTable("FIREPROOF_WITCH",
                    drop(ItemType.MAGMA_CREAM, 8, 100),
                    drop(ItemType.GLOWSTONE_DUST, 8, 100),
                    drop(ItemType.REDSTONE, 8, 100),
                    drop(ItemType.COAL, 8, 100),
                    drop(ItemType.GUNPOWDER, 8, 100),
                    drop(ItemType.ENCHANTED_REDSTONE, 1, 5),
                    drop(ItemType.ENCHANTED_GLOWSTONE_DUST, 1, 5),
                    drop(ItemType.ENCHANTED_MAGMA_CREAM, 1, 5),
                    drop(ItemType.ENCHANTED_GUNPOWDER, 1, 5),
                    drop(ItemType.ENCHANTED_COAL, 1, 5),
                    drop(ItemType.SINGED_POWDER, 1, 2.5)))
            .build();

    public static final SeaCreatureProfile MAGMA_PILLAR = SeaCreatureProfile.builder("MAGMA_PILLAR")
            .displayName("Magma Pillar")
            .level(220)
            .entityType(EntityType.MAGMA_CUBE)
            .health(1_250_000D).damage(7_500D).speed(50D)
            .behaviour(SeaCreatureBehaviour.aggressive(1.6, 20, 14))
            .mobTypes(MobType.MAGMATIC, MobType.CUBIC)
            .damageCooldownMs(400)
            .fishingXpReward(3300).xpOrbs(331).coins(330)
            .catchMessage("A Magma Pillar rises from the lava.")
            .lootTable(new MobLootTable("MAGMA_PILLAR",
                    drop(ItemType.MAGMA_CREAM, 32, 100),
                    drop(ItemType.COAL, 32, 100),
                    drop(ItemType.ENCHANTED_COAL, 1, 20),
                    drop(ItemType.ENCHANTED_MAGMA_CREAM, 1, 20),
                    MobLootTable.Drop.enchantedBook(EnchantmentType.PYROCLASM, 6, 0.5, BestiaryDropRarity.LEGENDARY),
                    drop(ItemType.WHIPPED_MAGMA_CREAM, 1, 0.2),
                    drop(ItemType.ENCHANTED_COAL_BLOCK, 1, 0.2)))
            .build();

    public static final SeaCreatureProfile FIERY_SCUTTLER = SeaCreatureProfile.builder("FIERY_SCUTTLER")
            .displayName("Fiery Scuttler")
            .level(291)
            .entityType(EntityType.SPIDER)
            .health(10_000_000D).damage(7_500D).speed(90D)
            .behaviour(SeaCreatureBehaviour.aggressive(2.0, 20, 20))
            .mobTypes(MobType.MAGMATIC, MobType.ANIMAL, MobType.ELUSIVE)
            .damageCooldownMs(400)
            .fishingXpReward(5820).xpOrbs(729).coins(582)
            .catchMessage("<c>A Fiery Scuttler inconspicuously waddles up to you, friends in tow.")
            .lootTable(new MobLootTable("FIERY_SCUTTLER",
                    drop(ItemType.ENCHANTED_MAGMA_CREAM, 1, 100),
                    drop(ItemType.ENCHANTED_COAL, 1, 100),
                    drop(ItemType.SCORCHED_CRAB_STICK, 1, 100),
                    drop(ItemType.WHIPPED_MAGMA_CREAM, 1, 1),
                    drop(ItemType.ENCHANTED_COAL_BLOCK, 1, 1),
                    drop(ItemType.SEVERED_PINCER, 1, 0.5),
                    drop(ItemType.SCUTTLER_SHELL, 1, 0.3)))
            .build();

    public static final SeaCreatureProfile RAGNAROK = SeaCreatureProfile.builder("RAGNAROK")
            .displayName("Ragnarok")
            .level(612)
            .entityType(EntityType.WITHER_SKELETON)
            .health(125_000_000D).damage(10_000D).speed(90D)
            .behaviour(SeaCreatureBehaviour.aggressive(2.2, 20, 30))
            .mobTypes(MobType.MAGMATIC, MobType.SKELETAL, MobType.ELUSIVE)
            .damageCooldownMs(350)
            .fishingXpReward(15300).xpOrbs(3061).coins(3060)
            .catchMessage("<c><l>The sky darkens and the air thickens. The end times are upon us: Ragnarok is here.")
            .lootTable(new MobLootTable("RAGNAROK",
                    drop(ItemType.ENCHANTED_MAGMA_CREAM, 8, 100),
                    drop(ItemType.ENCHANTED_COAL, 8, 100),
                    drop(ItemType.ENCHANTED_BONE, 8, 100),
                    drop(ItemType.WHIPPED_MAGMA_CREAM, 1, 5),
                    drop(ItemType.ENCHANTED_COAL_BLOCK, 1, 5),
                    drop(ItemType.ENCHANTED_BONE_BLOCK, 1, 5),
                    drop(ItemType.CHAIN_OF_THE_END_TIMES, 1, 2),
                    drop(ItemType.BRIMSTONE_HANDLE, 1, 1.5)))
            .build();

    public static final List<SeaCreatureProfile> ALL = List.of(
            MAGMA_SLUG, MOOGMA, LAVA_LEECH, PYROCLASTIC_WORM,
            LAVA_FLAME, FIRE_EEL, TAURUS, THUNDER,
            LORD_JAWBUS, PLHLEGBLAST, FRIED_CHICKEN, VOLCANIC_SNAIL,
            FIREPROOF_WITCH, MAGMA_PILLAR, FIERY_SCUTTLER, RAGNAROK
    );

    public static final List<SeaCreatureProfile> JAWBUS_FOLLOWERS = List.of(
            MAGMA_SLUG, MOOGMA, LAVA_LEECH, PYROCLASTIC_WORM, LAVA_FLAME, FIRE_EEL, TAURUS
    );

    public static SeaCreatureProfile babyMagmaSlug(AtomicInteger alive) {
        return SeaCreatureProfile.builder("BABY_MAGMA_SLUG")
                .displayName("Baby Magma Slug")
                .level(124)
                .entityType(EntityType.MAGMA_CUBE)
                .health(100_000D).damage(2_500D).speed(50D)
                .behaviour(SeaCreatureBehaviour.aggressive(1.6, 20, 14))
                .mobTypes(MobType.MAGMATIC, MobType.CUBIC)
                .damageCooldownMs(400)
                .fishingXpReward(730).xpOrbs(136).coins(124)
                .lootTable(new MobLootTable("BABY_MAGMA_SLUG",
                        drop(ItemType.MAGMAFISH, 8, 100),
                        drop(ItemType.LUMP_OF_MAGMA, 1, 100),
                        drop(ItemType.SLUG_BOOTS, 1, 2.5)))
                .ability(() -> new MagmaSlugAbility.Baby(alive))
                .build();
    }

    private static MobLootTable.Drop drop(ItemType item, int amount, double chance) {
        BestiaryDropRarity rarity = chance >= 100 ? BestiaryDropRarity.COMMON
                : chance > 5 ? BestiaryDropRarity.UNCOMMON
                : chance >= 1 ? BestiaryDropRarity.RARE
                : BestiaryDropRarity.LEGENDARY;
        return new MobLootTable.Drop(item, amount, chance, rarity);
    }
}
