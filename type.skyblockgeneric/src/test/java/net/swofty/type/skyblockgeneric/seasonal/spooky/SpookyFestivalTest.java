package net.swofty.type.skyblockgeneric.seasonal.spooky;

import net.minestom.server.MinecraftServer;
import net.minestom.server.entity.damage.Damage;
import net.minestom.server.entity.damage.DamageType;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.skyblockgeneric.calendar.SkyBlockCalendar;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.spooky.MobBatPinata;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.spooky.MobCrazyWitch;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.spooky.MobPhantomSpirit;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.spooky.MobScaryJerry;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.spooky.MobTrickOrTreater;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.spooky.MobWitherGourd;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.spooky.MobWraith;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SpookyFestivalTest {
    private static final int AUTUMN = 7;

    @BeforeAll
    static void initialize() {
        MinecraftServer.init();
    }

    @AfterEach
    void resetCalendar() {
        SkyBlockCalendar.setElapsed(0);
    }

    @ParameterizedTest
    @CsvSource({"28,23999,false", "29,0,true", "30,12000,true", "31,23999,true", "32,0,false"})
    void runsOnTheLastThreeDaysOfAutumn(int day, int time, boolean expected) {
        for (int year = 0; year < 2; year++) {
            SkyBlockCalendar.setElapsed((long) year * SkyBlockCalendar.YEAR + (long) AUTUMN * SkyBlockCalendar.MONTH
                    + (day - 1L) * SkyBlockCalendar.DAY + time);
            assertEquals(expected, SpookyFestival.isActive());
        }
    }

    @Test
    void mobsOnlyComeInFestivalNights() {
        long festival = (long) AUTUMN * SkyBlockCalendar.MONTH + 28L * SkyBlockCalendar.DAY;
        SkyBlockCalendar.setElapsed(festival + 22 * SkyBlockCalendar.HOUR);
        assertTrue(new MobWraith().canPopulate(null));
        SkyBlockCalendar.setElapsed(festival + 12 * SkyBlockCalendar.HOUR);
        assertFalse(new MobWraith().canPopulate(null));
        assertTrue(new MobBatPinata().canPopulate(null));
        SkyBlockCalendar.setElapsed(22 * SkyBlockCalendar.HOUR);
        assertFalse(new MobWraith().canPopulate(null));
    }

    @Test
    void onlyTheBestAccessoryOfALineCounts() {
        assertEquals(1, CandyDrops.chanceMultiplier(Set.of()));
        assertEquals(1.05, CandyDrops.chanceMultiplier(Set.of(ItemType.CANDY_TALISMAN)));
        assertEquals(1.1, CandyDrops.chanceMultiplier(Set.of(ItemType.CANDY_TALISMAN, ItemType.CANDY_RING)));
        assertEquals(1.15, CandyDrops.chanceMultiplier(Set.of(ItemType.CANDY_ARTIFACT)));
        assertEquals(1.2, CandyDrops.chanceMultiplier(Set.of(ItemType.CANDY_ARTIFACT, ItemType.CANDY_RELIC)));
        assertEquals(1, TrickOrTreat.chestChanceMultiplier(Set.of()));
        assertEquals(2, TrickOrTreat.chestChanceMultiplier(Set.of(ItemType.LUCKY_HOOF)));
        assertEquals(3, TrickOrTreat.chestChanceMultiplier(Set.of(ItemType.LUCKY_HOOF, ItemType.ETERNAL_HOOF)));
    }

    @Test
    void festivalMobsDropCandyAndTakeOnePointOfDamagePerHit() {
        for (SkyBlockMob mob : List.of(new MobTrickOrTreater(), new MobScaryJerry(), new MobPhantomSpirit(),
                new MobWraith(), new MobWitherGourd(), new MobCrazyWitch(), new MobBatPinata())) {
            assertTrue(mob.getLootTable().getLootTableItems()
                    .containsAll(List.of(ItemType.GREEN_CANDY, ItemType.PURPLE_CANDY)), mob.getDisplayName());
            float health = mob.getHealth();
            mob.damage(new Damage(DamageType.PLAYER_ATTACK, null, null, null, 1_000_000F));
            assertEquals(health - 1, mob.getHealth(), mob.getDisplayName());
        }
    }

    @Test
    void chestsHoldCandyAndRarelyTheBatPersonTalismanOrACupcake() {
        assertEquals(Set.of(ItemType.GREEN_CANDY, ItemType.PURPLE_CANDY, ItemType.CANDY_CORN, ItemType.BAT_PERSON_TALISMAN,
                        ItemType.PET_ITEM_SPOOKY_CUPCAKE),
                Set.copyOf(TrickOrTreat.CONTENTS.getLootTableItems()));
    }
}
