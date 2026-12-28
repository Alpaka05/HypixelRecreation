package net.swofty.type.crimsonisle.matriarch;

import net.minestom.server.MinecraftServer;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.coordinate.Vec;
import net.minestom.server.entity.Entity;
import net.minestom.server.entity.EntityType;
import net.minestom.server.entity.damage.Damage;
import net.minestom.server.instance.InstanceContainer;
import net.minestom.server.network.packet.server.SendablePacket;
import net.minestom.server.network.player.GameProfile;
import net.minestom.server.network.player.PlayerConnection;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.item.attribute.ItemAttribute;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.generic.data.domain.PlayerDataService;
import net.swofty.type.skyblockgeneric.crimson.CrimsonIsleService;
import net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler;
import net.swofty.type.skyblockgeneric.data.SkyBlockDomain;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointSkills;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.skill.SkillCategories;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StomachRunTest {
    private InstanceContainer island;
    private Victim player;
    private StomachRun run;

    @BeforeAll
    static void initialize() {
        MinecraftServer.init();
        if (ItemAttribute.getPossibleAttributes().isEmpty()) ItemAttribute.registerItemAttributes();
    }

    @BeforeEach
    void getSwallowed() {
        island = MinecraftServer.getInstanceManager().createInstanceContainer();
        for (int x = -558 >> 4; x <= -526 >> 4; x++) {
            for (int z = -904 >> 4; z <= -873 >> 4; z++) island.loadChunk(x, z).join();
        }
        player = new Victim(island);
        PlayerDataService.store(SkyBlockDomain.KEY, player.getUuid(),
                SkyBlockDataHandler.initUserWithDefaultData(player.getUuid(), UUID.randomUUID()));
        assertTrue(Matriarch.isEdible(player));
        run = new StomachRun(player, island) {
            @Override
            boolean findsSecondPearl() {
                return false;
            }
        };
        run.start(CrimsonIsleService.getAvailablePearls(player));
    }

    @AfterEach
    void cleanup() {
        if (!run.isFinished()) run.finish();
        PlayerDataService.evict(SkyBlockDomain.KEY, player.getUuid());
        MinecraftServer.getInstanceManager().unregisterInstance(island);
    }

    @Test
    void everyPileTakesThreeHitsAndHoldsOnePearl() {
        List<Entity> piles = entities(EntityType.INTERACTION);
        assertEquals(3, piles.size());

        run.hit(piles.getFirst());
        run.hit(piles.getFirst());
        assertEquals(List.of(), player.received);
        for (Entity pile : piles) for (int i = 0; i < 3; i++) run.hit(pile);

        assertEquals(List.of(ItemType.HEAVY_PEARL, ItemType.HEAVY_PEARL, ItemType.HEAVY_PEARL), player.received);
        assertEquals(0, CrimsonIsleService.getAvailablePearls(player));
    }

    @Test
    void punchingTheTonsilsLeadsOutsideAndBringsTheStatisticsBack() {
        assertTrue(player.isReducedToBaseStatistics());
        Entity pig = entities(EntityType.PIG).getFirst();
        for (int i = 0; i < 3; i++) run.hit(pig);

        assertTrue(run.isFinished());
        assertEquals(StomachRun.EXIT, player.getPosition());
        assertFalse(player.isReducedToBaseStatistics());
        assertTrue(entities(EntityType.PIG).isEmpty());
        assertTrue(StomachRun.EXIT.distance(Matriarch.MOUTH) > 10, "the exit must be out of her reach");
    }

    @Test
    void theRisingAcidDigestsWhoeverStaysBelow() {
        for (int i = 0; i < 99; i++) run.tick();
        assertEquals(0, player.acidDamage);

        for (int i = 0; i < 600 && !run.isFinished(); i++) run.tick();

        assertTrue(run.isFinished());
        assertEquals(100, player.acidDamage);
        assertFalse(player.isReducedToBaseStatistics());
        assertTrue(CrimsonIsleService.getAvailablePearls(player) > 0);
    }

    @Test
    void theTopStaysAboveTheAcidForAWhile() {
        player.position = StomachRun.TONSILS.getFirst();
        for (int i = 0; i < 1_000; i++) run.tick();

        assertEquals(0, player.acidDamage);
    }

    @Test
    void leavingAnyOtherWayEndsTheRun() {
        player.position = new Pos(0, 80, 0);
        run.tick();

        assertTrue(run.isFinished());
        assertFalse(player.isReducedToBaseStatistics());
    }

    private List<Entity> entities(EntityType type) {
        return island.getEntities().stream().filter(entity -> entity.getEntityType() == type).toList();
    }

    private static final class Victim extends SkyBlockPlayer {
        private final InstanceContainer island;
        private final List<ItemType> received = new ArrayList<>();
        private Pos position = Matriarch.MOUTH;
        private float acidDamage;

        private Victim(InstanceContainer island) {
            super(new GameProfile(UUID.randomUUID(), "Victim"), new PlayerConnection() {
                @Override
                public void sendPacket(SendablePacket packet) {
                }

                @Override
                public SocketAddress getRemoteAddress() {
                    return new InetSocketAddress(0);
                }
            });
            this.island = island;
        }

        @Override
        public InstanceContainer getInstance() {
            return island;
        }

        @Override
        public Pos getPosition() {
            return position == null ? Pos.ZERO : position;
        }

        @Override
        public CompletableFuture<Void> teleport(Pos position, Vec velocity, long[] chunks, int flags, boolean shouldConfirm) {
            this.position = position;
            return CompletableFuture.completedFuture(null);
        }

        @Override
        public boolean damage(Damage damage) {
            acidDamage += damage.getAmount();
            health -= damage.getAmount();
            return true;
        }

        @Override
        public void addAndUpdateItem(SkyBlockItem item) {
            received.add(item.getAttributeHandler().getPotentialType());
        }

        @Override
        public DatapointSkills.PlayerSkills getSkills() {
            return new DatapointSkills.PlayerSkills(new HashMap<>(), ItemStatistics.empty()) {
                @Override
                public Integer getCurrentLevel(SkillCategories category) {
                    return 60;
                }
            };
        }
    }
}
