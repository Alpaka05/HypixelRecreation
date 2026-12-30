package net.swofty.type.skyblockgeneric.fishing;

import net.minestom.server.MinecraftServer;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.entity.Entity;
import net.minestom.server.entity.EntityType;
import net.minestom.server.instance.Instance;
import net.minestom.server.instance.InstanceContainer;
import net.minestom.server.instance.block.Block;
import net.minestom.server.item.Material;
import net.minestom.server.network.packet.server.SendablePacket;
import net.minestom.server.network.player.GameProfile;
import net.minestom.server.network.player.PlayerConnection;
import net.swofty.commons.ServerType;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.item.attribute.ItemAttribute;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.generic.HypixelConst;
import net.swofty.type.generic.HypixelTypeLoader;
import net.swofty.type.generic.data.datapoints.DatapointToggles;
import net.swofty.type.generic.data.domain.PlayerDataService;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler;
import net.swofty.type.skyblockgeneric.data.SkyBlockDomain;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointCollection;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointSkills;
import net.swofty.type.skyblockgeneric.entity.FishingHook;
import net.swofty.type.skyblockgeneric.fishing.registry.FishingRegistry;
import net.swofty.type.skyblockgeneric.item.ConfigurableSkyBlockItem;
import net.swofty.type.skyblockgeneric.item.ItemConfigParser;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.updater.PlayerItemOrigin;
import net.swofty.type.skyblockgeneric.skill.SkillCategories;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.user.statistics.PlayerStatistics;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.lang.reflect.Proxy;
import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FishingCastTest {
    private static final int LONGEST_WAIT_TICKS = 400;
    private HypixelTypeLoader originalTypeLoader;
    private ConfigurableSkyBlockItem originalBait;
    private InstanceContainer lake;
    private TestPlayer player;
    private SkyBlockItem rod;
    private FishingHook hook;

    private static boolean restoreRegistry;

    /** Without tables every catch is a plain fish, no matter which tests loaded them before. */
    @BeforeAll
    static void initialize(@TempDir Path emptyDirectory) {
        MinecraftServer.init();
        if (ItemAttribute.getPossibleAttributes().isEmpty()) ItemAttribute.registerItemAttributes();
        restoreRegistry = !FishingRegistry.getTables().isEmpty();
        FishingRegistry.loadAll(emptyDirectory.toFile());
    }

    @AfterAll
    static void restoreRegistry() {
        if (restoreRegistry) FishingRegistry.loadAll();
    }

    @BeforeEach
    void castIntoTheLake() {
        originalTypeLoader = HypixelConst.getTypeLoader();
        HypixelConst.setTypeLoader((HypixelTypeLoader) Proxy.newProxyInstance(getClass().getClassLoader(),
            new Class<?>[]{HypixelTypeLoader.class},
            (_, method, _) -> method.getName().equals("getType") ? ServerType.SKYBLOCK_DEEP_CAVERNS : null));
        originalBait = ConfigurableSkyBlockItem.getFromID(ItemType.FISH_BAIT.name());
        ItemConfigParser.parseItem(Map.of("id", ItemType.FISH_BAIT.name(), "material", "PLAYER_HEAD", "rarity", "COMMON",
            "components", List.of(Map.of("id", "FISHING_BAIT", "mediums", List.of("WATER"))))).register();

        lake = MinecraftServer.getInstanceManager().createInstanceContainer();
        lake.setGenerator(unit -> unit.modifier().fillHeight(0, 40, Block.WATER));
        lake.loadChunk(0, 0).join();
        player = new TestPlayer(lake);
        PlayerDataService.store(SkyBlockDomain.KEY, player.getUuid(),
            SkyBlockDataHandler.initUserWithDefaultData(player.getUuid(), UUID.randomUUID()));
        // Without an owner the collection is not written through to Redis
        player.getSkyblockDataHandler().get(SkyBlockDataHandler.Data.COLLECTION, DatapointCollection.class).setUser(null);
        rod = new SkyBlockItem(ItemType.FISHING_ROD);
        player.setItemInMainHand(rod.getItemStack());
        player.getInventory().setItemStack(5, new SkyBlockItem(ItemType.FISH_BAIT).getItemStack());
        hook = new FishingHook(player, rod);
        hook.spawn(lake, new Pos(8, 41, 8));
    }

    @AfterEach
    void cleanup() {
        FishingHook.removeAll(player);
        PlayerItemOrigin.clearCache(player.getUuid());
        PlayerDataService.evict(SkyBlockDomain.KEY, player.getUuid());
        player.remove();
        if (originalBait != null) originalBait.register();
        else new ConfigurableSkyBlockItem(ItemType.FISH_BAIT.name(), Material.PLAYER_HEAD, List.of(), Map.of()).register();
        HypixelConst.setTypeLoader(originalTypeLoader);
        MinecraftServer.getInstanceManager().unregisterInstance(lake);
    }

    @RepeatedTest(5)
    void reelingInOnTheBiteGivesTheCatchAndConsumesOneBait() {
        waitForBite();
        assertEquals(40, hook.getSpawnPosition().y(), 0.5);

        hook.tryRetrieve(rod);
        hook.tryRetrieve(rod);

        assertEquals(List.of(ItemType.RAW_FISH), player.received);
        assertEquals(0, player.countItem(ItemType.FISH_BAIT));
        assertEquals(1, player.getCollection().get(ItemType.RAW_FISH));
        assertEquals(5, player.fishingXp);
    }

    @Test
    void reelingInTooEarlyCatchesNothingAndKeepsTheBait() {
        for (int i = 0; i < 20; i++) tick();
        assertNotNull(FishingService.getSession(player.getUuid()));

        hook.tryRetrieve(rod);

        assertTrue(player.received.isEmpty());
        assertEquals(1, player.countItem(ItemType.FISH_BAIT));
    }

    @Test
    void aMissedBiteIsFollowedByAnother() {
        waitForBite();
        for (int i = 0; i < 20; i++) tick();
        assertFalse(FishingService.getSession(player.getUuid()).biteReady());

        waitForBite();
    }

    @Test
    void takingItemsFromTheSacksOnlyTakesTheRequestedAmount() {
        player.getSackItems().increase(ItemType.RAW_FISH, 10);

        assertTrue(player.removeItemFromPlayer(ItemType.RAW_FISH, 3));
        assertEquals(7, player.getSackItems().getAmount(ItemType.RAW_FISH));
        assertFalse(player.removeItemFromPlayer(ItemType.RAW_FISH, 8));
        assertEquals(7, player.getSackItems().getAmount(ItemType.RAW_FISH));
    }

    @Test
    void switchingTheHeldSlotRemovesTheHook() {
        tick();
        player.setHeldItemSlot((byte) 1);
        tick();

        assertRemoved();
    }

    @Test
    void walkingAwayRemovesTheHook() {
        tick();
        player.position = new Pos(8, 41, 60);
        tick();

        assertRemoved();
    }

    @Test
    void disconnectingRemovesTheHook() {
        tick();
        FishingHook.removeAll(player);

        assertRemoved();
    }

    private void assertRemoved() {
        assertTrue(hook.isRemoved());
        assertNull(FishingHook.getFishingHookForOwner(player));
        assertNull(FishingService.getSession(player.getUuid()));
    }

    private void waitForBite() {
        for (int i = 0; i < LONGEST_WAIT_TICKS; i++) {
            tick();
            FishingSession session = FishingService.getSession(player.getUuid());
            if (session != null && session.biteReady()) return;
        }
        throw new AssertionError("nothing bit within " + LONGEST_WAIT_TICKS + " ticks");
    }

    private void tick() {
        for (Entity entity : lake.getEntities()) {
            if (entity.getEntityType() == EntityType.TEXT_DISPLAY) entity.tick(System.currentTimeMillis());
        }
    }

    private static final class TestPlayer extends SkyBlockPlayer {
        private final Instance lake;
        private final List<ItemType> received = new ArrayList<>();
        private double fishingXp;
        private Pos position = new Pos(8, 41, 4);

        private TestPlayer(Instance lake) {
            super(new GameProfile(UUID.randomUUID(), "FishingTest"), new PlayerConnection() {
                @Override
                public void sendPacket(SendablePacket packet) {
                }

                @Override
                public SocketAddress getRemoteAddress() {
                    return new InetSocketAddress(0);
                }
            });
            this.lake = lake;
        }

        @Override
        public Instance getInstance() {
            return lake;
        }

        @Override
        public void addAndUpdateItem(SkyBlockItem item) {
            received.add(item.getAttributeHandler().getPotentialType());
        }

        @Override
        public DatapointToggles.Toggles getToggles() {
            return new DatapointToggles.Toggles(new HashMap<>());
        }

        @Override
        public DatapointSkills.PlayerSkills getSkills() {
            return new DatapointSkills.PlayerSkills(new HashMap<>(), ItemStatistics.empty()) {
                @Override
                public void increase(SkyBlockPlayer player, SkillCategories category, Double value,
                                     double bonusWisdom, SkyBlockMob source) {
                    if (category == SkillCategories.FISHING) fishingXp += value;
                }
            };
        }

        @Override
        public PlayerStatistics getStatistics() {
            return new PlayerStatistics(this) {
                @Override
                public ItemStatistics allStatistics() {
                    return ItemStatistic.getOfAllBaseValues();
                }
            };
        }

        @Override
        public Pos getPosition() {
            return position == null ? Pos.ZERO : position;
        }
    }
}
