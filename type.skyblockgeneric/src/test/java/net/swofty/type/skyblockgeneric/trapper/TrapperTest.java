package net.swofty.type.skyblockgeneric.trapper;

import net.minestom.server.MinecraftServer;
import net.minestom.server.entity.EntityType;
import net.minestom.server.entity.damage.Damage;
import net.minestom.server.entity.damage.DamageType;
import net.minestom.server.instance.Instance;
import net.minestom.server.instance.InstanceContainer;
import net.minestom.server.instance.block.Block;
import net.minestom.server.network.packet.server.SendablePacket;
import net.minestom.server.network.player.GameProfile;
import net.minestom.server.network.player.PlayerConnection;
import net.swofty.commons.ServerType;
import net.swofty.commons.YamlFileUtils;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.item.Rarity;
import net.swofty.commons.skyblock.item.attribute.ItemAttribute;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.type.generic.HypixelConst;
import net.swofty.type.generic.HypixelTypeLoader;
import net.swofty.type.generic.data.domain.PlayerDataService;
import net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler;
import net.swofty.type.skyblockgeneric.data.SkyBlockDomain;
import net.swofty.type.skyblockgeneric.item.ItemConfigParser;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.handlers.accessory.AccessoryGrowth;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Proxy;
import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class TrapperTest {
    private static HypixelTypeLoader originalTypeLoader;
    private static InstanceContainer desert;
    private static InstanceContainer empty;
    private TestPlayer player;

    @BeforeAll
    @SuppressWarnings("unchecked")
    static void initialize() throws IOException {
        MinecraftServer.init();
        if (ItemAttribute.getPossibleAttributes().isEmpty()) ItemAttribute.registerItemAttributes();
        for (Map<String, Object> item : (List<Map<String, Object>>) YamlFileUtils.loadYaml(
                new File("../configuration/skyblock/items/accessories/missing.yml")).get("items")) {
            if (List.of("TRAPPER_CREST", "RUNEBOOK").contains(String.valueOf(item.get("id")))) ItemConfigParser.parseItem(item);
        }
        desert = MinecraftServer.getInstanceManager().createInstanceContainer();
        desert.setGenerator(unit -> unit.modifier().fillHeight(0, 77, Block.SAND));
        empty = MinecraftServer.getInstanceManager().createInstanceContainer();
    }

    @BeforeEach
    void createPlayer() {
        originalTypeLoader = HypixelConst.getTypeLoader();
        HypixelConst.setTypeLoader((HypixelTypeLoader) Proxy.newProxyInstance(getClass().getClassLoader(),
                new Class<?>[]{HypixelTypeLoader.class}, (_, method, _) ->
                        method.getName().equals("getType") ? ServerType.SKYBLOCK_THE_FARMING_ISLANDS : null));
        player = new TestPlayer();
        SkyBlockDataHandler handler = SkyBlockDataHandler.initUserWithDefaultData(player.getUuid(), UUID.randomUUID());
        // Without an owner nothing is written through to Redis
        for (SkyBlockDataHandler.Data data : SkyBlockDataHandler.Data.values()) handler.get(data).setUser(null);
        PlayerDataService.store(SkyBlockDomain.KEY, player.getUuid(), handler);
    }

    @AfterEach
    void cleanup() {
        PlayerDataService.evict(SkyBlockDomain.KEY, player.getUuid());
        player.remove();
        HypixelConst.setTypeLoader(originalTypeLoader);
    }

    @Test
    void rarerAnimalsAreAsRareAsOnHypixel() {
        Map<AnimalRarity, Integer> rolled = new EnumMap<>(AnimalRarity.class);
        Random random = new Random(1);
        for (int i = 0; i < 100_000; i++) rolled.merge(AnimalRarity.roll(random), 1, Integer::sum);

        assertEquals(39_600, rolled.get(AnimalRarity.TRACKABLE), 700);
        assertEquals(29_700, rolled.get(AnimalRarity.UNTRACKABLE), 700);
        assertEquals(19_800, rolled.get(AnimalRarity.UNDETECTED), 700);
        assertEquals(9_900, rolled.get(AnimalRarity.ENDANGERED), 500);
        assertEquals(990, rolled.get(AnimalRarity.ELUSIVE), 150);
    }

    @Test
    void noHuntStartsWhereTheMapHasNoGround() {
        player.world = empty;
        assertNull(Trapper.start(player).join());
        assertNull(Trapper.huntOf(player));
        assertEquals(0, Trapper.cooldownSeconds(player));
    }

    @Test
    void theOwnerGetsThePeltsHoweverTheAnimalDies() {
        TrapperAnimal animal = hunt();
        assertSame(animal, Trapper.huntOf(player).animal());
        assertTrue(Trapper.cooldownSeconds(player) > 15);
        assertNull(Trapper.start(player).join(), "only one hunt at a time");
        assertEquals(animal.getRarity().getHealth(), animal.getHealth());
        assertTrue(animal.getDisplayName().startsWith(animal.getRarity().getDisplayName() + " "));

        animal.damage(new Damage(DamageType.FALL, null, null, null, 1_000_000));

        assertTrue(animal.isDead());
        assertEquals(animal.getRarity().getPelts(), Pelts.get(player));
        assertNull(Trapper.huntOf(player));
        Trapper.onDeath(animal, true);
        assertEquals(animal.getRarity().getPelts(), Pelts.get(player), "paid out once");
    }

    @Test
    void theHuntEndsWhenItsOwnerLeaves() {
        TrapperAnimal animal = hunt();
        player.world = empty;
        assertFalse(Trapper.isStillHunted(animal));
        assertNull(Trapper.huntOf(player));
        assertEquals(0, Pelts.get(player));
    }

    @Test
    void theCrestGrowsWithThePeltsItsOwnerEarns() {
        SkyBlockItem crest = new SkyBlockItem(ItemType.TRAPPER_CREST);
        player.getAccessoryBag().add(crest);
        assertCrest(crest, Rarity.COMMON, 1.1);
        assertTrue(AccessoryGrowth.crestLore(crest, null).contains("<7>Collected: <5>0 pelts"));

        AccessoryGrowth.collectPelts(player, 100);
        assertCrest(crest, Rarity.UNCOMMON, 1.25);
        AccessoryGrowth.collectPelts(player, 399);
        assertCrest(crest, Rarity.UNCOMMON, 1.25);
        AccessoryGrowth.collectPelts(player, 1);
        assertCrest(crest, Rarity.EPIC, 1.5);
        assertEquals(24, Trapper.pelts(player, AnimalRarity.ELUSIVE));
    }

    @Test
    void theRunebookGainsWisdomAndRarityWithEveryDigit() {
        SkyBlockItem book = new SkyBlockItem(ItemType.RUNEBOOK);
        player.getAccessoryBag().add(book);
        assertEquals(0, AccessoryGrowth.statistics(book).getOverall(ItemStatistic.RUNE_CRAFTING_WISDOM));

        for (int kill = 0; kill < 10; kill++) AccessoryGrowth.count(player, AccessoryGrowth.RUNIC_COUNTERS);
        AccessoryGrowth.updateRarities(player);

        assertEquals(2, AccessoryGrowth.statistics(book).getOverall(ItemStatistic.RUNE_CRAFTING_WISDOM));
        assertEquals(Rarity.RARE, book.getAttributeHandler().getRarity());
    }

    @Test
    void runicMobsHaveFourTimesTheHealth() {
        TrapperAnimal animal = new TrapperAnimal(player, EntityType.COW, AnimalRarity.UNTRACKABLE, TrapperLocation.OASIS);
        animal.makeRunic();
        assertEquals(2_000, animal.getHealth());
        assertEquals(0, animal.getStatistics().getOverall(ItemStatistic.HEALTH), "nothing is missing yet");
        assertTrue(animal.buildNameTag().plain().contains("2,000/2,000"));
    }

    @Test
    void aVanishedCowCanStillBeHit() {
        TrapperAnimal cow = new TrapperAnimal(player, EntityType.COW, AnimalRarity.TRACKABLE, TrapperLocation.OASIS);
        cow.setInvisible(true);
        assertTrue(cow.isAutoViewable());
        assertTrue(cow.damage(new Damage(DamageType.PLAYER_ATTACK, null, null, null, 10)));
        assertEquals(90, cow.getHealth());
    }

    private TrapperAnimal hunt() {
        // The deepest caves lie below the flat ground of the test
        for (int attempt = 0; attempt < 200; attempt++) {
            TrapperAnimal animal = Trapper.start(player).join();
            if (animal != null) return animal;
        }
        return fail("no location has ground at the height of the test map");
    }

    private void assertCrest(SkyBlockItem crest, Rarity rarity, double multiplier) {
        AccessoryGrowth.updateRarities(player);
        player.getStatistics().updateAccessoryStatistics();
        assertEquals(rarity, crest.getAttributeHandler().getRarity());
        assertEquals(multiplier, AccessoryGrowth.peltMultiplier(player));
    }

    private static final class TestPlayer extends SkyBlockPlayer {
        private Instance world = desert;

        private TestPlayer() {
            super(new GameProfile(UUID.randomUUID(), "TrapperTest"), new PlayerConnection() {
                @Override
                public void sendPacket(SendablePacket packet) {
                }

                @Override
                public SocketAddress getRemoteAddress() {
                    return new InetSocketAddress(0);
                }
            });
        }

        @Override
        public boolean isOnline() {
            return true;
        }

        @Override
        public Instance getInstance() {
            return world;
        }
    }
}
