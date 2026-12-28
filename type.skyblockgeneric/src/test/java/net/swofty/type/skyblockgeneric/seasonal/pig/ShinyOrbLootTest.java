package net.swofty.type.skyblockgeneric.seasonal.pig;

import net.minestom.server.MinecraftServer;
import net.minestom.server.entity.damage.Damage;
import net.minestom.server.entity.damage.DamageType;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.pigyear.MobShinyPig;
import net.swofty.type.skyblockgeneric.seasonal.SeasonalReward;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class ShinyOrbLootTest {
    @BeforeAll
    static void initialize() {
        MinecraftServer.init();
    }

    @Test
    void coinsAreTheRewardOfTwoOrbsInFive() {
        int rolls = 100_000;
        long coins = IntStream.range(0, rolls).filter(_ -> ShinyOrbLoot.roll() instanceof SeasonalReward.Coins).count();
        assertEquals(0.38, coins / (double) rolls, 0.02);
    }

    @Test
    void shinyPigsCannotBeHurt() {
        MobShinyPig pig = new MobShinyPig();
        assertFalse(pig.damage(new Damage(DamageType.PLAYER_ATTACK, null, null, null, 1_000F)));
        assertEquals(100, pig.getHealth());
    }
}
