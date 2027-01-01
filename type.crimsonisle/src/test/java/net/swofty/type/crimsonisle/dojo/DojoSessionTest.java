package net.swofty.type.crimsonisle.dojo;

import net.swofty.commons.skyblock.item.attribute.ItemAttribute;
import net.minestom.server.MinecraftServer;
import net.minestom.server.coordinate.BlockVec;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.entity.Entity;
import net.minestom.server.entity.EntityProjectile;
import net.minestom.server.event.EventListener;
import net.minestom.server.event.entity.projectile.ProjectileCollideWithBlockEvent;
import net.minestom.server.instance.InstanceContainer;
import net.minestom.server.instance.block.Block;
import net.minestom.server.item.ItemStack;
import net.minestom.server.item.Material;
import net.swofty.type.crimsonisle.dojo.tests.ControlSession;
import net.swofty.type.crimsonisle.dojo.tests.DisciplineSession;
import net.swofty.type.crimsonisle.dojo.tests.ForceSession;
import net.swofty.type.crimsonisle.dojo.tests.MasterySession;
import net.swofty.type.crimsonisle.dojo.tests.StaminaSession;
import net.swofty.type.crimsonisle.dojo.tests.SwiftnessSession;
import net.swofty.type.crimsonisle.dojo.tests.TenacitySession;
import net.swofty.type.generic.data.domain.PlayerDataService;
import net.swofty.type.generic.gui.inventory.ItemStacks;
import net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler;
import net.swofty.type.skyblockgeneric.data.SkyBlockDomain;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;

import java.util.ArrayDeque;
import java.util.Collection;
import java.util.Deque;
import java.util.List;
import java.util.UUID;
import java.util.function.BiFunction;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DojoSessionTest {
    private static final int SCAN_RADIUS = 30;
    private static InstanceContainer instance;

    private DojoTestPlayer player;
    private DojoArena arena;

    @BeforeAll
    static void initialize() {
        MinecraftServer.init();
        if (ItemAttribute.getPossibleAttributes().isEmpty()) ItemAttribute.registerItemAttributes();
        instance = MinecraftServer.getInstanceManager().createInstanceContainer();
    }

    @BeforeEach
    void setUp() {
        player = new DojoTestPlayer(instance);
        PlayerDataService.store(SkyBlockDomain.KEY, player.getUuid(),
                SkyBlockDataHandler.initUserWithDefaultData(player.getUuid(), UUID.randomUUID()));
        arena = DojoArena.acquire(instance);
        arena.load().join();
    }

    @AfterEach
    void tearDown() {
        arena.release();
        player.remove();
        PlayerDataService.evict(SkyBlockDomain.KEY, player.getUuid());
    }

    private <S extends DojoSession> S start(BiFunction<DojoTestPlayer, DojoArena, S> factory) {
        S session = factory.apply(player, arena);
        session.build();
        player.moveTo(session.getSpawn());
        session.begin();
        return session;
    }

    private static void run(DojoSession session, int ticks) {
        for (int tick = 0; tick < ticks && !session.isFinished(); tick++) session.tick();
    }

    private static int fullLength(DojoSession session) {
        return session.getTest().getDurationSeconds() * DojoSession.TICKS_PER_SECOND;
    }

    @Test
    void everyTestEndsWithinItsTimeLimitAndLeavesNothingBehind() {
        List<BiFunction<DojoTestPlayer, DojoArena, DojoSession>> tests = List.of(ForceSession::new,
                StaminaSession::new, MasterySession::new, DisciplineSession::new, SwiftnessSession::new,
                ControlSession::new, TenacitySession::new);
        for (BiFunction<DojoTestPlayer, DojoArena, DojoSession> factory : tests) {
            DojoSession session = start(factory);
            List<Entity> spawned = session.getEntities();
            run(session, fullLength(session));

            assertTrue(session.isFinished(), session.getTest() + " did not end");
            List<Entity> remaining = List.copyOf(spawned);
            session.removeEntities();
            assertTrue(remaining.stream().allMatch(Entity::isRemoved));
            arena.release();
            assertArenaIsEmpty(session);
            arena = DojoArena.acquire(instance);
            arena.load().join();
        }
    }

    private void assertArenaIsEmpty(DojoSession session) {
        for (int x = -SCAN_RADIUS; x <= SCAN_RADIUS; x++) {
            for (int y = -DojoArena.LAVA_DEPTH; y <= 8; y++) {
                for (int z = -SCAN_RADIUS; z <= SCAN_RADIUS; z++) {
                    assertTrue(instance.getBlock(arena.at(x, y, z)).air(), session.getTest() + " left a block behind");
                }
            }
        }
    }

    @Test
    void challengeItemsAreStillRecognisedAfterTheInventoryRefreshCopiesThem() {
        ItemStack bow = DojoSession.item(Material.BOW, "Bow");

        assertTrue(DojoSession.isChallengeItem(ItemStacks.copy(bow).build()));
        assertFalse(DojoSession.isChallengeItem(ItemStack.of(Material.BOW)));
    }

    @Test
    void simultaneousArenasDoNotOverlap() {
        DojoArena second = DojoArena.acquire(instance);
        try {
            assertTrue(Math.abs(second.getCenter().blockX() - arena.getCenter().blockX()) > SCAN_RADIUS * 2);
        } finally {
            second.release();
        }
    }

    @Test
    void fallingEndsSurvivalTestsButNotForce() {
        DojoSession stamina = start(StaminaSession::new);
        player.moveTo(stamina.getSpawn().sub(0, DojoArena.LAVA_DEPTH, 0));
        stamina.tick();
        assertTrue(stamina.isFinished());

        DojoSession force = start(ForceSession::new);
        player.moveTo(force.getSpawn().sub(0, DojoArena.LAVA_DEPTH, 0));
        force.tick();
        assertFalse(force.isFinished());
        assertEquals(force.getSpawn(), player.getPosition());
        force.removeEntities();
    }

    @Test
    void forceScoresAnyZombieThatFallsIntoTheLava() {
        DojoSession session = start(ForceSession::new);
        run(session, 1);
        Entity zombie = session.getEntities().getFirst();
        zombie.teleport(session.getSpawn().sub(0, DojoArena.LAVA_DEPTH, 0)).join();
        int before = session.getPoints();
        session.tick();

        assertTrue(zombie.isRemoved());
        assertTrue(List.of(10, 20, 30, -30).contains(session.getLastGain()), "gained " + session.getLastGain());
        assertEquals(Math.max(0, before + session.getLastGain()), session.getPoints());
    }

    @Test
    void masteryAwardsPointsByTargetColour() {
        DojoSession session = start(MasterySession::new);
        run(session, 1);
        BlockVec target = findBlock(Block.LIME_WOOL, List.of());
        session.onArrowHit(target);
        assertEquals(8, session.getPoints());
        assertTrue(arena.get(target).air());

        session.onArrowHit(target);
        assertEquals(8, session.getPoints());
    }

    @Test
    void arrowsShotFromTheBowHitTheTargetTheyFlyInto() {
        DojoSession session = start(MasterySession::new);
        run(session, 1);
        BlockVec target = findBlock(Block.LIME_WOOL, List.of());
        Pos eyes = player.getPosition().add(0, player.getEyeHeight() - 0.1, 0);
        player.moveTo(player.getPosition().withDirection(target.asPos().add(0.5, 0.9, 0.5).sub(eyes).asVec()));

        EventListener<ProjectileCollideWithBlockEvent> listener = EventListener.of(ProjectileCollideWithBlockEvent.class,
                event -> session.handleArrowHit(event.getCollisionPosition(), event.getEntity().getVelocity()));
        MinecraftServer.getGlobalEventHandler().addListener(listener);
        try {
            EntityProjectile arrow = MasterySession.shootArrow(player, 1);
            for (int tick = 0; tick < 40 && session.getPoints() == 0; tick++) {
                arrow.tick(tick * 50L);
            }
            arrow.remove();
        } finally {
            MinecraftServer.getGlobalEventHandler().removeListener(listener);
        }
        assertEquals(8, session.getPoints());
    }

    @Test
    void disciplineRewardsTheMatchingSwordAndPunishesTheWrongOne() {
        DojoSession session = start(DisciplineSession::new);
        run(session, 10);
        assertEquals(Material.WOODEN_SWORD, player.getItemInMainHand().material());
        session.handleAttack(session.getEntities().getFirst());
        session.handleAttack(session.getEntities().getFirst());
        assertEquals(16, session.getPoints());

        run(session, 10);
        player.getInventory().setItemStack(0, DojoSession.item(Material.IRON_SWORD, "Iron Sword"));
        session.handleAttack(session.getEntities().getFirst());
        assertEquals(0, session.getPoints());
        session.removeEntities();
    }

    @RepeatedTest(50)
    void swiftnessKeepsPlacingTheNextBlockWhileThePlayerFollows() {
        DojoSession session = start(SwiftnessSession::new);
        Deque<BlockVec> recentlyVisited = new ArrayDeque<>();
        for (int step = 0; step < 100; step++) {
            session.tick();
            BlockVec next = findBlock(Block.LIME_WOOL, recentlyVisited);
            recentlyVisited.add(next);
            if (recentlyVisited.size() > 20) recentlyVisited.removeFirst();
            player.moveTo(next.asPos().add(0.5, 1, 0.5));
        }
        assertFalse(session.isFinished());
        assertTrue(session.getPoints() > 480, "only " + session.getPoints() + " points");
    }

    private BlockVec findBlock(Block block, Collection<BlockVec> ignored) {
        BlockVec standing = player.getPosition().sub(0, 0.5, 0).asBlockVec();
        BlockVec reused = null;
        for (int x = -SCAN_RADIUS; x <= SCAN_RADIUS; x++) {
            for (int y = 0; y <= 8; y++) {
                for (int z = -SCAN_RADIUS; z <= SCAN_RADIUS; z++) {
                    BlockVec position = arena.at(x, y, z);
                    if (!arena.get(position).equals(block) || position.equals(standing)) continue;
                    if (!ignored.contains(position)) return position;
                    reused = position;
                }
            }
        }
        if (reused != null) return reused;
        throw new AssertionError("No " + block.name() + " in the arena");
    }
}
