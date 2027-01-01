package net.swofty.type.skyblockgeneric.item.set.effects;

import net.minestom.server.MinecraftServer;
import net.minestom.server.entity.EntityType;
import net.minestom.server.entity.ai.GoalSelector;
import net.minestom.server.entity.ai.TargetSelector;
import net.minestom.server.instance.InstanceContainer;
import net.swofty.commons.ServerType;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.generic.HypixelConst;
import net.swofty.type.generic.HypixelTypeLoader;
import net.swofty.type.skyblockgeneric.entity.mob.MobType;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.event.actions.custom.loot.CoinDropHandler;
import net.swofty.type.skyblockgeneric.event.custom.PlayerKilledSkyBlockMobEvent;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.handlers.equipment.EquipmentTestPlayer;
import net.swofty.type.skyblockgeneric.item.set.ArmorSetEffectDispatcher;
import net.swofty.type.skyblockgeneric.item.set.ArmorSetRegistry;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetContext;
import net.swofty.type.skyblockgeneric.loottable.OtherLoot;
import net.swofty.type.skyblockgeneric.loottable.SkyBlockLootTable;
import net.swofty.type.skyblockgeneric.skill.SkillCategories;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class CrownOfAvariceTest {
    private HypixelTypeLoader originalTypeLoader;
    private InstanceContainer instance;
    private EquipmentTestPlayer player;
    private final StubMob minotaur = new StubMob(MobType.MYTHOLOGICAL);
    private final StubMob zombie = new StubMob(MobType.UNDEAD);

    @BeforeAll
    static void initialize() throws Exception {
        MinecraftServer.init();
        EquipmentTestPlayer.loadConfiguration();
        EquipmentTestPlayer.parse(Path.of("../configuration/skyblock/items/weapons.yml"));
    }

    @BeforeEach
    void join() {
        originalTypeLoader = HypixelConst.getTypeLoader();
        EquipmentTestPlayer.setServer(ServerType.SKYBLOCK_HUB);
        instance = MinecraftServer.getInstanceManager().createInstanceContainer();
        player = new EquipmentTestPlayer(instance);
        player.setCoins(0);
    }

    @AfterEach
    void leave() {
        player.forget();
        MinecraftServer.getInstanceManager().unregisterInstance(instance);
        HypixelConst.setTypeLoader(originalTypeLoader);
    }

    @Test
    void theCrownSwallowsFiveTimesTheCoinsOfMythologicalMobs() {
        wear(ItemType.CROWN_OF_AVARICE, 0);
        kill(minotaur);
        assertEquals(0, player.getCoins());
        assertEquals(500, consumed());
        kill(zombie);
        assertEquals(100, player.getCoins());
        assertEquals(500, consumed());
    }

    @Test
    void aFullCrownDoublesTheCoinsInstead() {
        wear(ItemType.CROWN_OF_AVARICE, 999_999_900);
        kill(minotaur);
        assertEquals(0, player.getCoins());
        assertEquals(1_000_000_000, consumed());
        kill(minotaur);
        assertEquals(200, player.getCoins());
        assertEquals(1_000_000_000, consumed());
    }

    @Test
    void everyDigitAddsDamageAndMagicFindAgainstMythologicalMobs() {
        assertAgainstMinotaur(ItemType.CROWN_OF_AVARICE, 0, 0, 100);
        assertAgainstMinotaur(ItemType.CROWN_OF_AVARICE, 1_234, 4, 106);
        assertAgainstMinotaur(ItemType.CROWN_OF_AVARICE, 1_000_000_000, 10, 115);
        assertAgainstMinotaur(ItemType.CROWN_OF_AVARICE_CELEBRATION, 0, 10, 115);

        assertEquals(0, ArmorSetEffectDispatcher.getStatisticsAgainst(player, zombie).getOverall(ItemStatistic.MAGIC_FIND));
        assertEquals(115, ArmorSetEffectDispatcher.modifyOutgoingDamage(player, zombie, 100), 1e-3);
        assertEquals(100, ArmorSetEffectDispatcher.modifyIncomingDamage(player, zombie, 100), 1e-3);
    }

    @Test
    void theLoreShowsTheCoinsAndTheChangedPerk() {
        String fresh = lore(ItemType.CROWN_OF_AVARICE);
        assertTrue(fresh.contains("consumed by this helmet"));
        assertTrue(fresh.contains("<6>0") && fresh.contains("+1x"), fresh);
        String full = lore(ItemType.CROWN_OF_AVARICE_CELEBRATION);
        assertFalse(full.contains("consumed by this helmet"));
        assertTrue(full.contains("1,000,000,000") && full.contains("+1.15x") && full.contains("+10✯"), full);
    }

    private void assertAgainstMinotaur(ItemType crown, long consumed, double magicFind, float damage) {
        wear(crown, consumed);
        assertEquals(magicFind, ArmorSetEffectDispatcher.getStatisticsAgainst(player, minotaur).getOverall(ItemStatistic.MAGIC_FIND));
        assertEquals(damage, ArmorSetEffectDispatcher.modifyOutgoingDamage(player, minotaur, 100), 1e-3);
        assertEquals(150, ArmorSetEffectDispatcher.modifyIncomingDamage(player, minotaur, 100), 1e-3);
    }

    private static String lore(ItemType type) {
        ArmorSetRegistry set = ArmorSetRegistry.valueOf(type.name());
        return String.join("\n", new CrownOfAvariceOverindulgenceEffect()
                .getDescription(ArmorSetContext.preview(set, Set.of(type)), new SkyBlockItem(type)));
    }

    private void wear(ItemType type, long consumed) {
        SkyBlockItem crown = new SkyBlockItem(type);
        crown.getAttributeHandler().setCoinsConsumed(consumed);
        player.setHelmet(crown.getItemStack());
    }

    private long consumed() {
        return new SkyBlockItem(player.getHelmet()).getAttributeHandler().getCoinsConsumed();
    }

    private void kill(SkyBlockMob mob) {
        new CoinDropHandler().run(new PlayerKilledSkyBlockMobEvent(player, mob));
    }

    private static final class StubMob extends SkyBlockMob {
        private final MobType type;

        private StubMob(MobType type) {
            super(EntityType.ZOMBIE);
            this.type = type;
        }

        @Override public String getDisplayName() { return "Stub"; }
        @Override public Integer getLevel() { return 1; }
        @Override public List<GoalSelector> getGoalSelectors() { return List.of(); }
        @Override public List<TargetSelector> getTargetSelectors() { return List.of(); }
        @Override public ItemStatistics getBaseStatistics() {
            return ItemStatistics.builder().withBase(ItemStatistic.HEALTH, 100D).build();
        }
        @Override public SkyBlockLootTable getLootTable() { return null; }
        @Override public SkillCategories getSkillCategory() { return SkillCategories.COMBAT; }
        @Override public long damageCooldown() { return 500; }
        @Override public OtherLoot getOtherLoot() { return new OtherLoot(0, 100, 0); }
        @Override public List<MobType> getMobTypes() { return type == null ? List.of() : List.of(type); }
    }
}
