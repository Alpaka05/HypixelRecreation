package net.swofty.type.skyblockgeneric.community;

import net.minestom.server.MinecraftServer;
import net.minestom.server.network.packet.server.SendablePacket;
import net.minestom.server.network.player.GameProfile;
import net.minestom.server.network.player.PlayerConnection;
import net.swofty.commons.ServerType;
import net.swofty.commons.skyblock.item.attribute.ItemAttribute;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.type.generic.data.domain.PlayerDataService;
import net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler;
import net.swofty.type.skyblockgeneric.data.SkyBlockDomain;
import net.swofty.type.skyblockgeneric.hunting.AttributeRegistry;
import net.swofty.type.skyblockgeneric.item.handlers.equipment.EquipmentTestPlayer;
import net.swofty.type.skyblockgeneric.loadout.LoadoutManager;
import net.swofty.type.skyblockgeneric.skilltree.SkillTreeType;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CommunityCenterTest {
    private static final long DAY = Duration.ofDays(1).toMillis();
    private static final long HALF_HOUR = Duration.ofMinutes(30).toMillis();
    private final long now = System.currentTimeMillis();
    private SkyBlockPlayer player;

    @BeforeAll
    static void initialize() {
        MinecraftServer.init();
        if (ItemAttribute.getPossibleAttributes().isEmpty()) ItemAttribute.registerItemAttributes();
    }

    @BeforeEach
    void createPlayer() {
        player = new SkyBlockPlayer(new GameProfile(UUID.randomUUID(), "CommunityTest"), new PlayerConnection() {
            @Override
            public void sendPacket(SendablePacket packet) {
            }

            @Override
            public SocketAddress getRemoteAddress() {
                return new InetSocketAddress(0);
            }
        });
        SkyBlockDataHandler handler = SkyBlockDataHandler.initUserWithDefaultData(player.getUuid(), UUID.randomUUID());
        // Without an owner nothing is written through to Redis
        for (SkyBlockDataHandler.Data data : SkyBlockDataHandler.Data.values()) handler.get(data).setUser(null);
        PlayerDataService.store(SkyBlockDomain.KEY, player.getUuid(), handler);
    }

    @AfterEach
    void removePlayer() {
        PlayerDataService.evict(SkyBlockDomain.KEY, player.getUuid());
        player.remove();
    }

    @Test
    void cookiesAddUpAndPayTheirBitsOverTime() {
        BoosterCookies.consume(player, now);
        BoosterCookies.consume(player, now);
        assertEquals(now + 8 * DAY, player.getBoosterCookieExpirationDate());
        assertEquals(9600, BoosterCookies.getAvailable(player));
        assertEquals(0, player.getBits());

        BoosterCookies.payOut(player, now + HALF_HOUR - 1);
        assertEquals(0, player.getBits());
        BoosterCookies.payOut(player, now + HALF_HOUR);
        assertEquals(250, player.getBits());
        assertEquals(9350, BoosterCookies.getAvailable(player));
    }

    @Test
    void bitsNeedAnActiveCookieAndNeverExceedThePool() {
        assertEquals(0, BoosterCookies.earn(player, 50));
        BoosterCookies.consume(player, now);
        assertEquals(4800, BoosterCookies.earn(player, 100_000));
        assertEquals(0, BoosterCookies.earn(player, 50));
    }

    @Test
    void theCookieBuffAddsMagicFindAndWisdom() {
        assertEquals(0, BoosterCookies.getStatistics(player).getOverall(ItemStatistic.MAGIC_FIND));
        BoosterCookies.consume(player, now);
        var buffed = BoosterCookies.getStatistics(player);
        assertEquals(10, buffed.getOverall(ItemStatistic.MAGIC_FIND));
        assertEquals(25, buffed.getOverall(ItemStatistic.COMBAT_WISDOM));
    }

    @Test
    void spendingRaisesFameAndTheBitsMultiplier() {
        player.setBits(20_000);
        BoosterCookies.consume(player, now);
        assertFalse(CommunityShop.spendBits(player, 20_001));
        assertTrue(CommunityShop.spendBits(player, 20_000));
        assertEquals(FameRank.SETTLER, CommunityShop.getRank(player));
        assertEquals(5280, BoosterCookies.getAvailable(player));

        player.setGems(300);
        assertTrue(CommunityShop.spendGems(player, 300));
        assertEquals(FameRank.CITIZEN, CommunityShop.getRank(player));
    }

    @Test
    void upgradesTakeTheirTimeAndRunOneAtATime() {
        int slots = player.getMinionSlots();
        assertTrue(CommunityUpgrades.start(player, CommunityUpgrade.MINION_SLOTS, now));
        assertFalse(CommunityUpgrades.start(player, CommunityUpgrade.ISLAND_SIZE, now));
        assertTrue(CommunityUpgrades.start(player, CommunityUpgrade.MAGIC_FIND, now));

        assertFalse(CommunityUpgrades.claim(player, CommunityUpgrade.MINION_SLOTS, now + DAY - 1));
        assertEquals(slots, player.getMinionSlots());
        assertTrue(CommunityUpgrades.claim(player, CommunityUpgrade.MINION_SLOTS, now + DAY));
        assertFalse(CommunityUpgrades.claim(player, CommunityUpgrade.MINION_SLOTS, now + DAY));
        assertEquals(slots + 1, player.getMinionSlots());
        assertTrue(CommunityUpgrades.start(player, CommunityUpgrade.ISLAND_SIZE, now));
    }

    @Test
    void skippingCostsSixGemsForEveryStartedHour() {
        CommunityUpgrades.start(player, CommunityUpgrade.MAGIC_FIND, now);
        assertEquals(144, CommunityUpgrades.getSkipPrice(player, CommunityUpgrade.MAGIC_FIND, now));
        assertFalse(CommunityUpgrades.skip(player, CommunityUpgrade.MAGIC_FIND, now));
        player.setGems(150);
        assertTrue(CommunityUpgrades.skip(player, CommunityUpgrade.MAGIC_FIND, now));
        assertEquals(6, player.getGems());
        assertEquals(1, CommunityUpgrades.getLevel(player, CommunityUpgrade.MAGIC_FIND));
    }

    @Test
    void theAllowanceIsPaidOnceADay() {
        assertEquals(0, CommunityUpgrades.collectAllowance(player, now));
        CommunityUpgrades.start(player, CommunityUpgrade.COINS_ALLOWANCE, now - 5 * DAY);
        CommunityUpgrades.claim(player, CommunityUpgrade.COINS_ALLOWANCE, now);
        double coins = player.getCoins();
        assertEquals(10_000, CommunityUpgrades.collectAllowance(player, now));
        assertEquals(0, CommunityUpgrades.collectAllowance(player, now));
        assertEquals(10_000, CommunityUpgrades.collectAllowance(player, now + DAY));
        assertEquals(coins + 20_000, player.getCoins());
    }

    @Test
    void someUpgradesAreCheaperToSkip() {
        CommunityUpgrades.start(player, CommunityUpgrade.ISLAND_SIZE, now);
        assertEquals(144, CommunityUpgrades.getSkipPrice(player, CommunityUpgrade.ISLAND_SIZE, now));
        CommunityUpgrades.start(player, CommunityUpgrade.SACK_OF_SACKS, now);
        assertEquals(360, CommunityUpgrades.getSkipPrice(player, CommunityUpgrade.SACK_OF_SACKS, now));
    }

    @Test
    void coopSlotsAreActiveAtOnce() {
        assertFalse(CommunityUpgrades.start(player, CommunityUpgrade.COOP_SLOTS, now));
        player.setGems(1200);
        assertTrue(CommunityUpgrades.start(player, CommunityUpgrade.COOP_SLOTS, now));
        assertTrue(CommunityUpgrades.start(player, CommunityUpgrade.COOP_SLOTS, now));
        assertEquals(2, CommunityUpgrades.getLevel(player, CommunityUpgrade.COOP_SLOTS));
        assertNull(CommunityUpgrades.getUnderway(player, CommunityUpgrade.Scope.PROFILE));
        assertEquals(0, player.getGems());
    }

    @Test
    void elizabethGivesHerGemsOnlyOnce() {
        CommunityUpgrades.collectWelcomeGems(player);
        CommunityUpgrades.collectWelcomeGems(player);
        assertEquals(75, player.getGems());
    }

    @Test
    void treeSlotsAreUnlockedPerTree() {
        assertEquals(2, LoadoutManager.unlockedTreeSlots(player, SkillTreeType.HOTM));
        assertFalse(LoadoutManager.switchTree(player, SkillTreeType.HOTM, 2));
        player.setGems(150);
        CommunityUpgrades.start(player, CommunityUpgrade.HOTM_SLOTS, now - 6 * DAY);
        CommunityUpgrades.claim(player, CommunityUpgrade.HOTM_SLOTS, now);
        assertEquals(3, LoadoutManager.unlockedTreeSlots(player, SkillTreeType.HOTM));
        assertEquals(2, LoadoutManager.unlockedTreeSlots(player, SkillTreeType.HOTF));
        assertTrue(LoadoutManager.switchTree(player, SkillTreeType.HOTM, 2));
    }

    @Test
    void theOldUpgradesCostSixThousandAndFiftyGems() {
        int gems = EnumSet.range(CommunityUpgrade.ISLAND_SIZE, CommunityUpgrade.GARDEN_FARMING_FORTUNE).stream()
                .flatMap(upgrade -> upgrade.getTiers().stream()).mapToInt(CommunityUpgrade.Tier::gems).sum();
        assertEquals(6050, gems);
    }

    @Test
    void twelveProfileTiersAreFree() {
        long free = Arrays.stream(CommunityUpgrade.values())
                .filter(upgrade -> upgrade.getScope() == CommunityUpgrade.Scope.PROFILE)
                .flatMap(upgrade -> upgrade.getTiers().stream()).filter(tier -> tier.gems() == 0).count();
        assertEquals(12, free);
    }

    @Test
    void theGardenUpgradeOnlyWorksInTheGarden() {
        CommunityUpgrades.start(player, CommunityUpgrade.GARDEN_FARMING_FORTUNE, now - 3 * DAY);
        CommunityUpgrades.claim(player, CommunityUpgrade.GARDEN_FARMING_FORTUNE, now);
        EquipmentTestPlayer.setServer(ServerType.SKYBLOCK_HUB);
        assertEquals(0, BoosterCookies.getStatistics(player).getOverall(ItemStatistic.FARMING_FORTUNE));
        EquipmentTestPlayer.setServer(ServerType.SKYBLOCK_GARDEN);
        assertEquals(4, BoosterCookies.getStatistics(player).getOverall(ItemStatistic.FARMING_FORTUNE));
        EquipmentTestPlayer.setServer(ServerType.SKYBLOCK_HUB);
    }

    @Test
    void cookieEaterPaysAShareOfTheBitsUpFront() throws IOException {
        AttributeRegistry.load(Path.of("../configuration/skyblock/shards.yml"));
        player.getHuntingData().getSyphoned().put("R25", 1);
        BoosterCookies.consume(player, now);
        assertEquals(240, player.getBits());
        assertEquals(4560, BoosterCookies.getAvailable(player));
    }
}
