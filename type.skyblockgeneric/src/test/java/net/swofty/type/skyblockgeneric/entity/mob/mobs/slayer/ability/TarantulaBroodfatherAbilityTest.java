package net.swofty.type.skyblockgeneric.entity.mob.mobs.slayer.ability;

import java.lang.reflect.Field;
import java.util.List;
import net.minestom.server.MinecraftServer;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.entity.damage.DamageType;
import net.minestom.server.instance.block.Block;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.type.skyblockgeneric.slayer.SlayerTier;
import net.swofty.type.skyblockgeneric.slayer.SlayerType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TarantulaBroodfatherAbilityTest {
    private static final int UNTIL_WEB = LeapingSlayerAbility.LEAP_TICKS + 3;

    private BossFight fight;

    @BeforeAll
    static void initialize() {
        MinecraftServer.init();
    }

    @AfterEach
    void end() {
        fight.end();
    }

    @Test
    void breakingTheEggSacsEndsWebOfLies() {
        fight = new BossFight(SlayerType.TARANTULA_BROODFATHER, SlayerTier.III, 1_000_000, 300);
        fight.hit(900_000);
        assertEquals(660_000F, fight.boss.getHealth(), 1F);

        fight.ticks(UNTIL_WEB);
        List<EggSacMob> sacs = List.copyOf(web().sacs());
        assertEquals(2, sacs.size());
        assertTrue(webCount() > 0);
        fight.hit(100_000);
        assertEquals(660_000F, fight.boss.getHealth(), 1F);

        for (EggSacMob sac : sacs) {
            for (int hit = 0; hit < 3; hit++) {
                assertFalse(sac.isRemoved());
                BossFight.hit(sac, 1_000_000, DamageType.PLAYER_ATTACK);
            }
            assertTrue(sac.isRemoved());
        }
        fight.ticks(21);
        assertFalse(ability().isWebbing());
        assertFalse(fight.boss.isFrozen());
        assertEquals(0, webCount());

        float before = fight.boss.getHealth();
        fight.hit(100_000);
        assertTrue(fight.boss.getHealth() < before);
    }

    @Test
    void unbrokenSacsHatchAndShieldTheBossUntilTheHatchlingsDie() {
        fight = new BossFight(SlayerType.TARANTULA_BROODFATHER, SlayerTier.IV, 2_500_000, 600);
        fight.hit(1_000_000);
        fight.ticks(UNTIL_WEB + 13 * 20);

        assertTrue(web().sacs().isEmpty());
        assertEquals(3, web().hatchlings().size());
        assertTrue(ability().isWebbing());
        web().hatchlings().forEach(hatchling -> {
            assertEquals(250_000F, hatchling.getHealth());
            BossFight.hit(hatchling, 250_000, DamageType.PLAYER_ATTACK);
        });
        fight.ticks(21);
        assertFalse(ability().isWebbing());
    }

    @Test
    void tierFiveBecomesTheConjoinedBroodInsteadOfDying() {
        fight = new BossFight(SlayerType.TARANTULA_BROODFATHER, SlayerTier.V, 10_000_000, 2_200);
        BossFight.hit(fight.boss, 5_000_000, DamageType.MAGIC);
        assertEquals(10_000_000F, fight.boss.getHealth());

        for (int phase = 0; phase < 2; phase++) {
            fight.hit(20_000_000);
            fight.ticks(UNTIL_WEB);
            assertEquals(4, web().sacs().size());
            for (EggSacMob sac : List.copyOf(web().sacs())) {
                for (int hit = 0; hit < 9; hit++) {
                    BossFight.hit(sac, 1, DamageType.PLAYER_ATTACK);
                }
            }
            fight.ticks(21);
        }

        fight.hit(20_000_000);
        assertFalse(fight.boss.isDead());
        assertEquals(20_000_000F, fight.boss.getHealth());
        assertEquals(446, fight.boss.getLevel());
        assertEquals(4_400D, fight.boss.getBaseStatistics().getOverall(ItemStatistic.DAMAGE));
        assertEquals("[Lv446] ☠ Conjoined Brood 20M/20M❤", fight.boss.buildNameTag().plain());

        fight.hit(20_000_000);
        assertTrue(fight.boss.isDead());
    }

    private TarantulaBroodfatherAbility ability() {
        return (TarantulaBroodfatherAbility) fight.boss.getAbility();
    }

    private WebOfLies web() {
        try {
            Field field = TarantulaBroodfatherAbility.class.getDeclaredField("web");
            field.setAccessible(true);
            return (WebOfLies) field.get(ability());
        } catch (ReflectiveOperationException exception) {
            throw new AssertionError(exception);
        }
    }

    private int webCount() {
        int webs = 0;
        Pos start = BossFight.START;
        for (int x = -12; x <= 12; x++) {
            for (int y = -1; y <= 4; y++) {
                for (int z = -12; z <= 12; z++) {
                    if (fight.instance.getBlock(start.add(x, y, z)).compare(Block.COBWEB)) webs++;
                }
            }
        }
        return webs;
    }
}
