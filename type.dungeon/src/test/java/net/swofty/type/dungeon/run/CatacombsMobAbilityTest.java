package net.swofty.type.dungeon.run;

import net.kyori.adventure.key.Key;
import net.minestom.server.MinecraftServer;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.entity.Entity;
import net.minestom.server.entity.EntityType;
import net.minestom.server.entity.attribute.Attribute;
import net.minestom.server.entity.damage.Damage;
import net.minestom.server.entity.damage.DamageType;
import net.minestom.server.entity.metadata.avatar.MannequinMeta;
import net.minestom.server.event.EventListener;
import net.minestom.server.event.entity.EntityAttackEvent;
import net.minestom.server.instance.EntityTracker;
import net.minestom.server.network.player.ResolvableProfile;
import net.minestom.server.world.DimensionType;
import net.swofty.commons.YamlFileUtils;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.item.attribute.ItemAttribute;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.dungeons.catacombs.CatacombsAPI;
import net.swofty.dungeons.catacombs.CatacombsFloor;
import net.swofty.dungeons.catacombs.CatacombsMode;
import net.swofty.dungeons.catacombs.classes.DungeonClassType;
import net.swofty.dungeons.catacombs.mob.CatacombsMobStats;
import net.swofty.dungeons.catacombs.mob.CatacombsMobStats.Stats;
import net.swofty.type.dungeon.TypeDungeonLoader;
import net.swofty.type.dungeon.entity.AngryArchaeologist;
import net.swofty.type.dungeon.entity.CatacombsHumanMob;
import net.swofty.type.dungeon.entity.CatacombsMob;
import net.swofty.type.dungeon.entity.LostAdventurer;
import net.swofty.type.dungeon.entity.LostAdventurer.Armor;
import net.swofty.type.dungeon.entity.ShadowAssassin;
import net.swofty.type.dungeon.entity.WatcherUndead;
import net.swofty.type.dungeon.entity.WatcherUndead.Kind;
import net.swofty.type.dungeon.run.CatacombsRunTest.TestPlayer;
import net.swofty.type.dungeon.world.CatacombsWorld;
import net.swofty.type.generic.HypixelConst;
import net.swofty.type.generic.data.domain.PlayerDataService;
import net.swofty.type.skyblockgeneric.data.SkyBlockDomain;
import net.swofty.type.skyblockgeneric.hunting.AttributeRegistry;
import net.swofty.type.skyblockgeneric.item.ConfigurableSkyBlockItem;
import net.swofty.type.skyblockgeneric.item.ItemConfigParser;
import net.swofty.type.skyblockgeneric.item.components.InteractableComponent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CatacombsMobAbilityTest {
    /** The tests run in the temporary directory of their Gradle task. */
    private static final Path CONFIGURATION = Path.of("..", "..", "..", "..", "configuration", "skyblock");
    private static final Pos SPOT = CatacombsWorld.ARENA_CENTER;
    private static final double LEVEL_26_XP = 911_640;

    private final List<TestPlayer> players = new ArrayList<>();
    private CatacombsGame game;

    @BeforeAll
    static void initialize() {
        MinecraftServer.init();
        MinecraftServer.getDimensionTypeRegistry().register(Key.key("skyblock:island"),
                DimensionType.builder().ambientLight(1).build());
        HypixelConst.setTypeLoader(new TypeDungeonLoader());
        HypixelConst.setEventHandler(MinecraftServer.getGlobalEventHandler());
        if (ItemAttribute.getPossibleAttributes().isEmpty()) ItemAttribute.registerItemAttributes();
        AttributeRegistry.load(CONFIGURATION.resolve("shards.yml"));
    }

    @AfterEach
    void unload() {
        players.forEach(player -> PlayerDataService.evict(SkyBlockDomain.KEY, player.getUuid()));
    }

    @ParameterizedTest
    @ValueSource(strings = {"BONZO", "WATCHER_BONZO", "SCARF", "PROFESSOR", "ANGRY_ARCHAEOLOGIST", "SHADOW_ASSASSIN"})
    void playerShapedMobsWearTheirUnsignedSkin(String id) throws Exception {
        load(CatacombsFloor.FLOOR_TWO, CatacombsMode.NORMAL);
        CatacombsMob mob = new CatacombsHumanMob(game, new Stats(id, id, 1, 100, 1, 0, 0, 0, 0), id,
                CatacombsMob.Behaviour.MELEE, () -> {
        });
        assertEquals(EntityType.MANNEQUIN, mob.getEntityType());
        assertNotEquals(ResolvableProfile.EMPTY, assertInstanceOf(MannequinMeta.class, mob.getEntityMeta()).getProfile());
    }

    @Test
    void undeadOnlyHaveAbilitiesFromFloorTwoOn() throws Exception {
        load(CatacombsFloor.FLOOR_ONE, CatacombsMode.NORMAL);
        assertEquals(14_000, undead(Kind.OOZE).getHealth());
        load(CatacombsFloor.FLOOR_TWO, CatacombsMode.NORMAL);
        assertEquals(40_000, undead(Kind.OOZE).getHealth());
        assertEquals(3_120, undead(Kind.FREAK).getBaseStatistics().getOverall(ItemStatistic.DAMAGE));
        assertEquals(32_000, undead(Kind.TEAR).getHealth());
    }

    @Test
    void theLeechRegenerates() throws Exception {
        load(CatacombsFloor.FLOOR_TWO, CatacombsMode.NORMAL);
        WatcherUndead leech = undead(Kind.LEECH);
        leech.setHealth(10_000);
        for (int tick = 0; tick < 40; tick++) leech.tick(0);
        assertEquals(10_000 + 2 * 640, leech.getHealth());
    }

    @ParameterizedTest
    @EnumSource(CatacombsMode.class)
    void theParasiteLeavesThreeSilverfish(CatacombsMode mode) throws Exception {
        load(CatacombsFloor.FLOOR_TWO, mode);
        undead(Kind.PARASITE).kill();
        List<CatacombsMob> silverfish = game.instance().getEntities().stream()
                .filter(entity -> entity.getEntityType() == EntityType.SILVERFISH).map(CatacombsMob.class::cast).toList();
        assertEquals(3, silverfish.size());
        assertEquals(mode == CatacombsMode.MASTER ? 999_999 : 33_333, silverfish.getFirst().getHealth());
    }

    @Test
    void thePsychoAppearsBehindItsAttacker() throws Exception {
        TestPlayer player = play(CatacombsMode.NORMAL).getFirst();
        place(player, SPOT.withYaw(0));
        WatcherUndead psycho = undead(Kind.PSYCHO);
        psycho.teleport(SPOT.add(0, 0, 2)).join();
        for (int hit = 0; hit < 200 && psycho.getPosition().z() > SPOT.z(); hit++) hit(psycho, player);
        assertEquals(SPOT.z() - 1.5, psycho.getPosition().z(), 0.001);
    }

    @Test
    void theFlamerExplodesAndClassHuntersGoForTheirClass() throws Exception {
        List<TestPlayer> party = play(CatacombsMode.NORMAL);
        TestPlayer near = party.getFirst();
        TestPlayer far = party.getLast();
        game.member(near).setDungeonClass(DungeonClassType.TANK);
        game.member(far).setDungeonClass(DungeonClassType.MAGE);
        place(near, SPOT.add(2, 0, 0));
        place(far, SPOT.add(8, 0, 0));

        assertEquals(far, undead(Kind.FROST).getTargetSelectors().getFirst().findTarget());
        assertEquals(near, undead(Kind.VADER).getTargetSelectors().getFirst().findTarget());
        assertNull(undead(Kind.PUTRID).getTargetSelectors().getFirst().findTarget());

        undead(Kind.FLAMER).kill();
        assertEquals(99, near.getHealth());
        assertEquals(100, far.getHealth());
    }

    @Test
    void theLostAdventurerBreathesFireFromAfar() throws Exception {
        List<TestPlayer> party = play(CatacombsMode.NORMAL);
        place(party.getFirst(), SPOT.add(5, 0, 0));
        place(party.getLast(), SPOT.add(-6, 0, 0));
        LostAdventurer adventurer = adventurer(Armor.HOLY);
        for (int tick = 0; tick < 99; tick++) adventurer.aiTick(0);
        assertFalse(party.getFirst().isGhost());
        adventurer.aiTick(0);
        assertTrue(party.getFirst().isGhost());
        assertFalse(party.getLast().isGhost(), "stands behind it");
    }

    @Test
    void theUnstableAdventurerStrikesForATenthOfTheHealth() throws Exception {
        TestPlayer player = play(CatacombsMode.NORMAL).getFirst();
        place(player, SPOT.add(7.8, 0, 0));
        LostAdventurer adventurer = adventurer(Armor.UNSTABLE);
        for (int tick = 0; tick < 300; tick++) adventurer.aiTick(0);
        assertEquals(90, player.getHealth());
    }

    @Test
    void theShadowAssassinAmbushesFromBehind() throws Exception {
        List<TestPlayer> party = play(CatacombsFloor.FLOOR_THREE, CatacombsMode.NORMAL);
        ShadowAssassin assassin = assassin();
        place(party.getLast(), SPOT.add(12, 0, 0));
        assassin.aiTick(0);
        assertFalse(assassin.isAutoViewable(), "nobody is close enough");
        assertEquals(SPOT.x(), assassin.getPosition().x());

        Pos near = SPOT.add(5, 0, 0).withYaw(0);
        place(party.getFirst(), near);
        assassin.aiTick(0);
        assertTrue(assassin.isAutoViewable());
        assertEquals(near.x(), assassin.getPosition().x(), 0.001);
        assertEquals(near.z() - 1.5, assassin.getPosition().z(), 0.001);

        AtomicReference<Double> multiplier = new AtomicReference<>();
        EventListener<EntityAttackEvent> listener = EventListener.of(EntityAttackEvent.class, event -> {
            if (event.getEntity() == assassin) multiplier.set(assassin.getDamageMultiplier());
        });
        MinecraftServer.getGlobalEventHandler().addListener(listener);
        try {
            assassin.attack(party.getFirst(), true);
            assertEquals(2, multiplier.get());
            assassin.teleport(near.add(0, 0, 1.5)).join();
            assassin.attack(party.getFirst(), true);
            assertEquals(1, multiplier.get());
        } finally {
            MinecraftServer.getGlobalEventHandler().removeListener(listener);
        }
        assertEquals(1, assassin.getDamageMultiplier());
    }

    @Test
    void aHitGivesTheShadowAssassinAway() throws Exception {
        TestPlayer player = play(CatacombsFloor.FLOOR_THREE, CatacombsMode.NORMAL).getFirst();
        ShadowAssassin assassin = assassin();
        hit(assassin, player);
        assertTrue(assassin.isAutoViewable());
    }

    @Test
    void theWatchersBonzoOnlyThrowsBalloonsBelowHalfHealth() throws Exception {
        List<TestPlayer> party = play(CatacombsFloor.FLOOR_THREE, CatacombsMode.NORMAL);
        place(party.getFirst(), SPOT.add(4, 0, 0));
        WatcherBonzo bonzo = new WatcherBonzo(game, () -> {
        });
        bonzo.setInstance(game.instance(), SPOT).join();
        assertEquals(295_000, bonzo.getHealth());
        for (int tick = 0; tick < 100; tick++) bonzo.aiTick(0);
        assertEquals(1, balloons().size());
        balloons().forEach(Entity::remove);

        bonzo.setHealth(140_000);
        bonzo.teleport(SPOT).join();
        for (int tick = 0; tick < 10; tick++) bonzo.aiTick(0);
        assertEquals(16, balloons().size());
        bonzo.setLastAttack(0);
        for (int tick = 0; tick < 20; tick++) balloons().forEach(balloon -> balloon.update(0));
        assertTrue(party.getFirst().isGhost(), "the balloons fly over nobody's head");
    }

    @Test
    void goldenApplesHealLessEachTimeAndRunOut() throws Exception {
        load(CatacombsFloor.FLOOR_TWO, CatacombsMode.NORMAL);
        LostAdventurer adventurer = adventurer(Armor.YOUNG);
        double maximum = adventurer.getAttributeValue(Attribute.MAX_HEALTH);
        for (double share : new double[]{0.2, 0.1, 0.05, 0.025, 0}) {
            adventurer.setHealth(1);
            for (int tick = 0; tick < 60; tick++) adventurer.aiTick(0);
            assertEquals(1 + maximum * share, adventurer.getHealth(), 1);
        }
    }

    @Test
    void theArchaeologistSplashesThreeHealingPotionsAndDropsEssence() throws Exception {
        load(CatacombsFloor.FLOOR_TWO, CatacombsMode.NORMAL);
        AngryArchaeologist archaeologist = new AngryArchaeologist(game, miniboss("ANGRY_ARCHAEOLOGIST"), () -> {
        });
        archaeologist.setInstance(game.instance(), SPOT).join();
        for (int tick = 0; tick < 50; tick++) archaeologist.aiTick(0);
        assertEquals(35_000, archaeologist.getHealth());
        archaeologist.setHealth(1_000);
        for (int tick = 0; tick < 100; tick++) archaeologist.aiTick(0);
        assertEquals(1_000 + 3 * 125, archaeologist.getHealth());

        for (int roll = 0; roll < 100; roll++) {
            int essence = archaeologist.getLootTable().roll(null, archaeologist).stream()
                    .filter(record -> record.getItemType() == ItemType.DIAMOND_ESSENCE).mapToInt(record -> record.getAmount()).sum();
            assertTrue(essence >= 3 && essence <= 5, "dropped " + essence);
        }
    }

    @Test
    @SuppressWarnings("unchecked")
    void theReviveStoneCanBeUsed() throws Exception {
        Path items = CONFIGURATION.resolve(Path.of("items", "miscellaneous", "dungeon.yml"));
        Map<String, Object> config = ((List<Map<String, Object>>) YamlFileUtils.loadYaml(items.toFile()).get("items")).stream()
                .filter(item -> item.get("id").equals("REVIVE_STONE")).findFirst().orElseThrow();
        ConfigurableSkyBlockItem stone = ItemConfigParser.parseItem(config);
        TestPlayer player = play(CatacombsMode.NORMAL).getFirst();
        stone.getComponent(InteractableComponent.class).onRightClick(player, null);
        assertEquals(1, player.count("There are no players available to revive right now!"));
    }

    private void load(CatacombsFloor floor, CatacombsMode mode) throws Exception {
        game = new CatacombsGame(CatacombsAPI.floor(floor, mode), 2);
        game.getReady().get(20, TimeUnit.SECONDS);
    }

    private List<TestPlayer> play(CatacombsMode mode) throws Exception {
        return play(CatacombsFloor.FLOOR_TWO, mode);
    }

    private List<TestPlayer> play(CatacombsFloor floor, CatacombsMode mode) throws Exception {
        load(floor, mode);
        for (String name : List.of("First", "Second")) {
            TestPlayer player = new TestPlayer(name, game);
            player.getDungeonData().complete(CatacombsFloor.ENTRANCE, player.getDungeonData().getSelectedClass(), LEVEL_26_XP, 0);
            players.add(player);
            game.join(player);
            game.toggleReady(player);
        }
        for (int tick = 0; tick < 100; tick++) game.tick();
        assertTrue(game.isRunning());
        return players;
    }

    private void place(TestPlayer player, Pos position) {
        player.position = position;
        game.instance().getEntityTracker().register(player, position, EntityTracker.Target.PLAYERS, null);
        player.setHealth(100);
    }

    private WatcherUndead undead(Kind kind) {
        CatacombsMobStats.FloorMobs stats = CatacombsMobStats.floor(game.getFloor().floor(), game.getFloor().mode());
        WatcherUndead undead = new WatcherUndead(game, kind, stats.bloodMob(), () -> {
        });
        undead.setInstance(game.instance(), SPOT).join();
        return undead;
    }

    private LostAdventurer adventurer(Armor armor) {
        LostAdventurer adventurer = new LostAdventurer(game, miniboss("LOST_ADVENTURER"), armor, () -> {
        });
        adventurer.setInstance(game.instance(), SPOT).join();
        return adventurer;
    }

    private ShadowAssassin assassin() {
        ShadowAssassin assassin = new ShadowAssassin(game, miniboss("SHADOW_ASSASSIN"), () -> {
        });
        assassin.setInstance(game.instance(), SPOT).join();
        return assassin;
    }

    private List<Entity> balloons() {
        return game.instance().getEntities().stream().filter(entity -> entity.getEntityType() == EntityType.EGG).toList();
    }

    private Stats miniboss(String id) {
        return CatacombsMobStats.floor(game.getFloor().floor(), game.getFloor().mode()).minibosses().stream()
                .filter(stats -> stats.id().equals(id)).findFirst().orElseThrow();
    }

    private static void hit(CatacombsMob mob, TestPlayer player) {
        mob.damage(new Damage(DamageType.PLAYER_ATTACK, null, player, null, 1));
    }
}
