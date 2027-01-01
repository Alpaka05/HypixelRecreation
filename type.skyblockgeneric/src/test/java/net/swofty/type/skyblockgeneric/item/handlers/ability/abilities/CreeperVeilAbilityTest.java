package net.swofty.type.skyblockgeneric.item.handlers.ability.abilities;

import net.minestom.server.entity.damage.Damage;
import net.minestom.server.entity.damage.DamageType;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.dungeons.catacombs.CatacombsFloor;
import net.swofty.dungeons.catacombs.CatacombsMode;
import net.swofty.dungeons.catacombs.classes.DungeonClassType;
import net.swofty.type.generic.data.domain.PlayerDataService;
import net.swofty.type.skyblockgeneric.data.SkyBlockDomain;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.levels.LevelTestServer;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

class CreeperVeilAbilityTest {
    private final CreeperVeilAbility ability = new CreeperVeilAbility();
    private SkyBlockItem sword;
    private SkyBlockPlayer player;

    @BeforeAll
    static void load() throws IOException {
        LevelTestServer.load();
    }

    @BeforeEach
    void raiseTheVeil() {
        sword = new SkyBlockItem(ItemType.WITHER_CLOAK);
        player = LevelTestServer.player();
        var dungeons = player.getDungeonData();
        dungeons.complete(CatacombsFloor.FLOOR_SEVEN, CatacombsMode.NORMAL, DungeonClassType.BERSERK, 0, 0, 0);
        player.setDungeonData(dungeons);
        player.getAbilityHandler().cast(sword, ability, null, null);
    }

    @AfterEach
    void cleanup() {
        PlayerDataService.evict(SkyBlockDomain.KEY, player.getUuid());
    }

    @Test
    void everyStartedThousandDamageCostsALayer() {
        assertEquals(30, CreeperVeilAbility.vitalityFor(1, 0));
        assertEquals(30, CreeperVeilAbility.vitalityFor(1_000, 0));
        assertEquals(60, CreeperVeilAbility.vitalityFor(1_001, 0));
        assertEquals(30, CreeperVeilAbility.vitalityFor(2_000, 100));
    }

    @Test
    void blocksHitsUntilTheVitalityIsGone() {
        assertEquals(70, player.getVitality());
        float health = player.getHealth();
        assertFalse(player.damage(new Damage(DamageType.PLAYER_ATTACK, null, null, null, 1_500)));
        assertEquals(10, player.getVitality());
        assertTrue(CreeperVeilAbility.isVeiled(player));
        player.regenerateVitality(100);
        assertEquals(10, player.getVitality());

        assertFalse(player.damage(new Damage(DamageType.PLAYER_ATTACK, null, null, null, 900)));
        assertEquals(0, player.getVitality());
        assertEquals(health, player.getHealth());
        assertFalse(CreeperVeilAbility.isVeiled(player));
    }

    @Test
    void takingItDownHalvesTheCooldown() {
        player.getAbilityHandler().cast(sword, ability, null, null);
        assertFalse(CreeperVeilAbility.isVeiled(player));
        assertEquals(5_000, player.getAbilityHandler().getRemainingCooldown(sword, ability), 100);
    }
}
