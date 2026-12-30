package net.swofty.type.skyblockgeneric.bestiary;

import net.minestom.server.MinecraftServer;
import net.swofty.commons.YamlFileUtils;
import net.swofty.commons.skyblock.item.attribute.ItemAttribute;
import net.swofty.dungeons.catacombs.CatacombsFloor;
import net.swofty.dungeons.catacombs.CatacombsMode;
import net.swofty.dungeons.catacombs.mob.CatacombsMobStats;
import net.swofty.type.skyblockgeneric.SkyBlockGenericLoader;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointBestiary;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointBestiary.PlayerBestiary;
import net.swofty.type.skyblockgeneric.entity.mob.BestiaryMob;
import net.swofty.type.skyblockgeneric.entity.mob.MobRegistry;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.TreeSet;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BestiaryTest {
    /** Mobs without a Bestiary family on Hypixel. */
    private static final Set<String> UNLISTED = Set.of("HORSE", "BAT_PINATA", "BARBARIAN", "GOLIATH_BARBARIAN",
            "FIRE_MAGE", "KRONDOR_NECROMANCER");
    /** Dungeon, Kuudra and Garden mobs are defined in the modules of their servers. */
    private static final Set<String> CATEGORIES_OF_OTHER_MODULES = Set.of("CATACOMBS", "KUUDRA", "GARDEN");

    private final DatapointBestiary datapoint = new DatapointBestiary("bestiary");

    @BeforeAll
    static void initialize() {
        MinecraftServer.init();
        if (ItemAttribute.getPossibleAttributes().isEmpty()) ItemAttribute.registerItemAttributes();
        BestiaryRegistry.loadAll();
        if (MobRegistry.REGISTERED_MOBS.isEmpty()) {
            SkyBlockGenericLoader.loopThroughPackage("net.swofty.type.skyblockgeneric.entity.mob.mobs", SkyBlockMob.class)
                    .forEach(mob -> MobRegistry.registerExtraMob(mob.getClass()));
        }
    }

    @Test
    void theWholeBestiaryIsListed() {
        assertEquals(21, BestiaryRegistry.categories().size());
        assertEquals(360, BestiaryRegistry.families().size());
        assertEquals(360, BestiaryRegistry.families().stream().map(BestiaryFamily::id).distinct().count());
        for (BestiaryFamily family : BestiaryRegistry.families()) {
            assertEquals(family.tierKills().stream().sorted().distinct().toList(), family.tierKills(), family.id());
        }
    }

    @Test
    void everyMobCountsForAFamily() {
        Set<String> missing = new TreeSet<>();
        for (MobRegistry registry : MobRegistry.REGISTERED_MOBS) {
            if (registry.getMobCache() instanceof BestiaryMob mob && !UNLISTED.contains(mob.getMobID())
                    && BestiaryRegistry.family(mob.getMobID()) == null) missing.add(mob.getMobID());
        }
        assertEquals(Set.of(), missing);
    }

    @Test
    void everyPestAndDungeonMobCountsForAFamily() throws IOException {
        List<Map<String, Object>> pests = (List<Map<String, Object>>) YamlFileUtils
                .loadYaml(new File("configuration/skyblock/garden/pests.yml")).get("registry");
        assertFalse(pests.isEmpty());
        for (Map<String, Object> pest : pests) {
            assertTrue(BestiaryRegistry.family("PEST_" + pest.get("id")).pest(), pest.toString());
        }
        for (CatacombsFloor floor : List.of(CatacombsFloor.ENTRANCE, CatacombsFloor.FLOOR_ONE, CatacombsFloor.FLOOR_TWO, CatacombsFloor.FLOOR_THREE)) {
            CatacombsMobStats.FloorMobs mobs = CatacombsMobStats.floor(floor, CatacombsMode.NORMAL);
            mobs.roomMobs().forEach(mob -> assertNotNull(BestiaryRegistry.family(mob.id()), mob.id()));
            mobs.minibosses().forEach(mob -> assertNotNull(BestiaryRegistry.family(mob.id()), mob.id()));
            assertNotNull(BestiaryRegistry.family(mobs.bloodMob().id()));
        }
    }

    @Test
    void everyListedMobExists() {
        for (BestiaryCategory category : BestiaryRegistry.categories()) {
            if (CATEGORIES_OF_OTHER_MODULES.contains(category.id())) continue;
            for (BestiaryFamily family : category.allFamilies()) {
                family.mobIds().forEach(mobId -> assertNotNull(BestiaryRegistry.mob(mobId), mobId));
            }
        }
    }

    @Test
    void tiersEndAtTheCapOfTheFamily() {
        BestiaryFamily ghoul = BestiaryRegistry.family("CRYPT_GHOUL");
        assertEquals(20, ghoul.maxTier());
        assertEquals(0, ghoul.tier(4));
        assertEquals(1, ghoul.tier(5));
        assertEquals(19, ghoul.tier(24_999));
        assertEquals(20, ghoul.tier(1_000_000));

        assertEquals(15, BestiaryRegistry.family("WRAITH").maxTier());
        assertEquals(12, BestiaryRegistry.family("WRAITH").tierKills().get(6));
        assertEquals(10, BestiaryRegistry.family("CHILLBLADE").maxTier());
    }

    @Test
    void savedKillsOfAllVariantsAddUp() {
        PlayerBestiary bestiary = datapoint.getSerializer()
                .deserialize("{\"ENDERMAN_42\":3,\"ENDERMAN_50\":2,\"BARBARIAN\":7}");

        assertEquals(5, bestiary.getKills(BestiaryRegistry.family("ENDERMAN_45")));
        assertEquals(4, bestiary.getTotalTiers());
        assertEquals(0, bestiary.getMilestone());
        assertEquals(7, bestiary.getAmount("BARBARIAN"));
        assertEquals(0, bestiary.getClaimedMilestone());
    }

    @Test
    void theClaimedMilestoneIsSavedNextToTheKills() {
        PlayerBestiary bestiary = new PlayerBestiary();
        bestiary.set("CRYPT_GHOUL", 25_000);
        bestiary.setClaimedMilestone(2);

        PlayerBestiary loaded = datapoint.getSerializer().deserialize(datapoint.getSerializer().serialize(bestiary));

        assertEquals(bestiary.getMobs(), loaded.getMobs());
        assertEquals(2, loaded.getClaimedMilestone());
        assertEquals(2, loaded.getMilestone());
    }

    @Test
    void tierBonusesGrowEvenly() {
        assertEquals(45, BestiaryData.magicFind(15));
        assertEquals(75, BestiaryData.strength(25));
        assertEquals(50, BestiaryData.coinPercentage(25));
        assertEquals(6, BestiaryData.farmingFortune(15), 0.001);
        assertEquals(2, BestiaryData.rollExtraOrbs(4, new Random()));
        assertEquals(0, BestiaryData.rollExtraOrbs(0, new Random()));
    }

    @Test
    void milestonesGiveCombatExperienceEveryFifthAndSkyBlockExperienceEveryTenth() {
        assertEquals(List.of(0, 5_000, 10_000, 1_000_000, 1_000_000),
                List.of(4, 5, 10, 100, 105).stream().map(BestiaryMilestones::combatXp).toList());
        assertEquals(0, BestiaryMilestones.skyBlockXp(5));
        assertEquals(10, BestiaryMilestones.skyBlockXp(20));
    }

    @Test
    void onlyMilestonesWithCombatExperienceWaitToBeClaimed() {
        PlayerBestiary bestiary = new PlayerBestiary();
        bestiary.set("CRYPT_GHOUL", 25_000);
        assertFalse(BestiaryMilestones.hasRewardToClaim(bestiary));

        bestiary.set("ZEALOT", 10_000);
        bestiary.set("VOIDLING_FANATIC", 10_000);
        assertEquals(7, bestiary.getMilestone());
        assertTrue(BestiaryMilestones.hasRewardToClaim(bestiary));

        bestiary.setClaimedMilestone(7);
        assertFalse(BestiaryMilestones.hasRewardToClaim(bestiary));
    }

    @Test
    void searchFindsFamiliesByPartOfTheirName() {
        assertEquals(List.of("Arachne", "Arachne's Brood", "Arachne's Keeper"),
                BestiaryRegistry.search(" arachne").stream().map(BestiaryFamily::name).toList());
        assertNull(BestiaryRegistry.family("BARBARIAN"));
    }
}
