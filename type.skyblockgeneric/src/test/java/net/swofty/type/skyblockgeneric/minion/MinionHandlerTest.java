package net.swofty.type.skyblockgeneric.minion;

import net.minestom.server.MinecraftServer;
import net.minestom.server.color.Color;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.instance.Instance;
import net.minestom.server.item.Material;
import net.minestom.server.timer.Scheduler;
import net.swofty.type.skyblockgeneric.entity.MinionEntityImpl;
import net.swofty.type.skyblockgeneric.minion.extension.MinionExtensionData;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MinionHandlerTest {
    private static final int LOOP_INTERVAL_TICKS = 3;
    private static Instance instance;

    @BeforeAll
    static void initialize() {
        MinecraftServer.init();
        instance = MinecraftServer.getInstanceManager().createInstanceContainer();
    }

    @AfterEach
    void cleanup() {
        MinionEntityImpl.getActiveMinions().clear();
    }

    @Test
    void failingMinionIsPausedWhileOthersKeepTicking() {
        StubMinion failing = new StubMinion(true);
        StubMinion healthy = new StubMinion(false);
        activate(failing);
        activate(healthy);

        Scheduler scheduler = Scheduler.newScheduler();
        new MinionHandler(scheduler).start();
        int loopsAfterStart = 4;
        for (int tick = 0; tick < loopsAfterStart * LOOP_INTERVAL_TICKS; tick++) {
            scheduler.processTick();
            scheduler.processTickEnd();
        }

        assertEquals(1, failing.ticks);
        assertEquals(1 + loopsAfterStart, healthy.ticks);
    }

    private static void activate(StubMinion minion) {
        IslandMinionData.IslandMinion islandMinion = new IslandMinionData.IslandMinion(
                UUID.randomUUID(), Pos.ZERO, MinionRegistry.COBBLESTONE, 1, new ArrayList<>(), 0,
                System.currentTimeMillis(), null, new MinionHandler.InternalMinionTags(),
                new MinionExtensionData(), false);
        MinionEntityImpl.getActiveMinions().add(new MinionEntityImpl(islandMinion, minion) {
            @Override
            public Instance getInstance() {
                return MinionHandlerTest.instance;
            }
        });
    }

    private static final class StubMinion extends SkyBlockMinion {
        private final boolean fails;
        private int ticks;

        private StubMinion(boolean fails) {
            this.fails = fails;
        }

        @Override
        public List<MinionTier> getTiers() {
            return List.of(new MinionTier(1, 1, 64, "", Material.STICK, true));
        }

        @Override
        public Color getBootColour() {
            return new Color(255, 255, 255);
        }

        @Override
        public Color getLeggingsColour() {
            return new Color(255, 255, 255);
        }

        @Override
        public Color getChestplateColour() {
            return new Color(255, 255, 255);
        }

        @Override
        public List<MinionExpectation> getExpectations() {
            return List.of();
        }

        @Override
        public MinionAction getAction() {
            ticks++;
            if (fails) throw new RuntimeException("Unfinished minion");
            return null;
        }
    }
}
