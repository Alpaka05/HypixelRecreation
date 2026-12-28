package net.swofty.type.skyblockgeneric.entity.mob.mobs.crimsonisle;

import net.minestom.server.MinecraftServer;
import net.minestom.server.entity.EntityType;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.entity.Entity;
import net.minestom.server.instance.InstanceContainer;
import net.minestom.server.instance.block.Block;
import net.swofty.commons.ServerType;
import net.swofty.commons.skyblock.item.attribute.ItemAttribute;
import net.swofty.type.skyblockgeneric.data.regions.RegionCatalog;
import net.swofty.type.skyblockgeneric.entity.NameTagStand;
import net.swofty.type.skyblockgeneric.entity.mob.BestiaryMob;
import net.swofty.type.skyblockgeneric.entity.mob.MobPart;
import net.swofty.type.skyblockgeneric.entity.mob.MobType;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.entity.mob.impl.RegionPopulator;
import net.swofty.type.skyblockgeneric.gui.inventories.sbmenu.bestiary.BestiaryCategories;
import net.swofty.type.skyblockgeneric.region.RegionType;
import net.swofty.type.skyblockgeneric.slayer.SlayerDefinition;
import net.swofty.type.skyblockgeneric.slayer.SlayerType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

@Timeout(30)
class CrimsonIsleMobTest {
    private final List<SkyBlockMob> spawned = new ArrayList<>();
    private InstanceContainer instance;

    @BeforeAll
    static void initialize() {
        MinecraftServer.init();
        if (ItemAttribute.getPossibleAttributes().isEmpty()) ItemAttribute.registerItemAttributes();
    }

    @AfterEach
    void cleanup() {
        spawned.forEach(Entity::remove);
        if (instance != null) MinecraftServer.getInstanceManager().unregisterInstance(instance);
    }

    @Test
    void everyMobHasASpawnRegionOnTheIsland() {
        Set<RegionType> island = RegionCatalog.getAllRegions().stream()
                .filter(region -> region.getServerType() == ServerType.SKYBLOCK_CRIMSON_ISLE)
                .map(region -> region.getType()).collect(Collectors.toSet());

        for (SkyBlockMob mob : regularMobs()) {
            List<RegionPopulator.Populator> populators = ((RegionPopulator) mob).getPopulators();
            assertFalse(populators.isEmpty(), mob.getDisplayName());
            for (RegionPopulator.Populator populator : populators) {
                assertTrue(island.contains(populator.regionType()), mob.getDisplayName());
                assertTrue(populator.minimumAmountToPopulate() > 0, mob.getDisplayName());
            }
        }
    }

    @Test
    void onlyBlazesFillTheBlazeSlayerQuest() {
        SlayerDefinition inferno = new SlayerDefinition(SlayerType.INFERNO_DEMONLORD, true, Optional.empty(),
                List.of(MobType.INFERNAL), List.of(MobType.INFERNAL, MobType.MAGMATIC), Set.of(EntityType.BLAZE),
                List.of(), Map.of(), List.of());

        for (SkyBlockMob blaze : List.of(new MobCrimsonBlaze(), new MobMutatedBlaze(), new MobBezal(),
                new MobSmolderingBlaze(), new MobMillenniaAgedBlaze())) {
            assertTrue(inferno.accepts(blaze), blaze.getDisplayName());
        }
        for (SkyBlockMob other : List.of(new MobMagmaCube(), new MobFlamingSpider(), new MobMagmaCubeRider(),
                new MobMatcho(), new MobFireMage(), new MobGhast())) {
            assertFalse(inferno.accepts(other), other.getDisplayName());
        }
    }

    @Test
    void bestiaryCoversTheBlazesAndLeavesOutTheFactionMobs() {
        Set<String> ids = BestiaryCategories.CRIMSON_ISLE.getAllMobs().stream()
                .map(BestiaryMob::getMobID).collect(Collectors.toSet());

        assertTrue(ids.containsAll(Set.of("CRIMSON_BLAZE", "MUTATED_BLAZE", "BEZAL", "SMOLDERING_BLAZE",
                "MILLENNIA_AGED_BLAZE", "GHAST", "DIVE_GHAST", "MAGMA_CUBE", "PACK_MAGMA_CUBE")));
        assertFalse(ids.contains("BARBARIAN"));
        assertFalse(ids.contains("FIRE_MAGE"));
    }

    @Test
    void aFlareIsThreeStackedBlazesAndHitsOnAnyOfThemReachIt() {
        MobFlare flare = spawn(new MobFlare());

        MobPart middle = assertInstanceOf(MobPart.class, flare.getPassengers().getFirst());
        MobPart top = assertInstanceOf(MobPart.class, middle.getPassengers().getFirst());
        assertInstanceOf(NameTagStand.class, top.getPassengers().getFirst());
        assertSame(flare, MobPart.resolve(top));
        assertSame(flare, MobPart.resolve(middle));
        assertSame(flare, MobPart.resolve(flare));

        flare.remove();
        assertTrue(middle.isRemoved());
        assertTrue(top.isRemoved());
    }

    @Test
    void killingARiderMobAlsoRemovesItsRider() {
        MobKadaKnight knight = spawn(new MobKadaKnight());
        Entity rider = knight.getPassengers().getFirst();

        knight.kill();

        assertTrue(rider.isRemoved());
    }

    @ParameterizedTest
    @CsvSource({"18,false", "19,true", "23,true", "0,true", "5,true", "6,false", "12,false"})
    void ghastsAreOutFromSevenPmToSixAm(int hour, boolean out) {
        assertEquals(out, CrimsonGhastMob.isGhastHour(hour));
    }

    private static List<SkyBlockMob> regularMobs() {
        return List.of(new MobCrimsonBlaze(), new MobMutatedBlaze(), new MobBezal(), new MobSmolderingBlaze(),
                new MobMillenniaAgedBlaze(), new MobWitherSkeleton(), new MobWitherSpectre(), new MobMagmaCube(),
                new MobPackMagmaCube(), new MobMagmaCubeRider(), new MobFlamingSpider(), new MobFlare(),
                new MobKadaKnight(), new MobMushroomBull(), new MobGhast(), new MobDiveGhast(), new MobMatcho(),
                new MobBarbarian(), new MobGoliathBarbarian(), new MobFireMage(), new MobKrondorNecromancer());
    }

    private <T extends SkyBlockMob> T spawn(T mob) {
        instance = MinecraftServer.getInstanceManager().createInstanceContainer();
        instance.setGenerator(unit -> unit.modifier().fillHeight(0, 40, Block.STONE));
        instance.loadChunk(0, 0).join();
        mob.setInstance(instance, new Pos(8, 40, 8)).join();
        spawned.add(mob);
        return mob;
    }
}
