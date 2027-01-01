package net.swofty.type.skyblockgeneric.gui.inventories.centauri;

import net.minestom.server.MinecraftServer;
import net.minestom.server.instance.Instance;
import net.minestom.server.network.packet.server.SendablePacket;
import net.minestom.server.network.player.GameProfile;
import net.minestom.server.network.player.PlayerConnection;
import net.minestom.server.world.DimensionType;
import net.swofty.commons.ServerType;
import net.swofty.commons.YamlFileUtils;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.item.reforge.ReforgeLoader;
import net.swofty.type.generic.HypixelConst;
import net.swofty.type.generic.HypixelTypeLoader;
import net.swofty.type.generic.data.domain.PlayerDataService;
import net.swofty.type.skyblockgeneric.accessory.AccessoryRegistry;
import net.swofty.type.skyblockgeneric.accessory.BagPower;
import net.swofty.type.skyblockgeneric.bank.PersonalBankService;
import net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler;
import net.swofty.type.skyblockgeneric.data.SkyBlockDomain;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointHOTM;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentType;
import net.swofty.type.skyblockgeneric.hunting.AttributeRegistry;
import net.swofty.type.skyblockgeneric.item.ItemConfigParser;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.components.NotFinishedYetComponent;
import net.swofty.type.skyblockgeneric.item.upgrade.EssencePerk;
import net.swofty.type.skyblockgeneric.levels.LevelTestServer;
import net.swofty.type.skyblockgeneric.loadout.LoadoutManager;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.user.fairysouls.FairySoul;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Proxy;
import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class CentauriBlazeSetupTest {
    private TestPlayer player;

    @BeforeAll
    @SuppressWarnings("unchecked")
    static void initialize() throws IOException {
        LevelTestServer.load();
        HypixelConst.setTypeLoader((HypixelTypeLoader) Proxy.newProxyInstance(CentauriBlazeSetupTest.class.getClassLoader(),
                new Class<?>[]{HypixelTypeLoader.class},
                (_, method, _) -> method.getName().equals("getType") ? ServerType.SKYBLOCK_HUB : null));
        AccessoryRegistry.load(new File("../configuration/skyblock/accessories.yml"));
        for (File file : YamlFileUtils.getYamlFiles(new File("../configuration/skyblock/items"))) {
            if (!(YamlFileUtils.loadYaml(file).get("items") instanceof List<?> items)) continue;
            for (Object item : items) ItemConfigParser.parseItem((Map<String, Object>) item);
        }
        ReforgeLoader.loadAllReforges(new File("../configuration/skyblock/reforges"));
        FairySoul.cacheFairySouls();
    }

    @BeforeEach
    void createPlayer() {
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
    }

    @Test
    void wearsTheSetupAndGivesBackWhatWasWorn() {
        player.setHelmet(new SkyBlockItem(ItemType.WARDEN_HELMET).getItemStack());
        CentauriProgress.maxCatacombs(player);
        LoadoutManager.equipPiece(player, new SkyBlockItem(ItemType.BONE_NECKLACE));
        assertEquals(ItemType.BONE_NECKLACE, LoadoutManager.currentEquipment(player, 0).getAttributeHandler().getPotentialType());

        CentauriBlazeSetup.apply(player);

        assertTrue(player.received.containsAll(List.of(ItemType.WARDEN_HELMET, ItemType.BONE_NECKLACE,
                ItemType.STARRED_HEARTFIRE_DAGGER, ItemType.STARRED_HEARTMAW_DAGGER)), player.received.toString());
        for (SkyBlockItem piece : player.getArmor()) {
            assertEquals("Ancient", piece.getAttributeHandler().getReforge().getId());
            assertTrue(piece.getAttributeHandler().hasEnchantment(EnchantmentType.HABANERO_TACTICS));
            assertFalse(piece.hasComponent(NotFinishedYetComponent.class));
        }
        player.getArmor()[1].getAttributeHandler().getGemData().slots
                .forEach(slot -> assertEquals(ItemType.PERFECT_OPAL_GEM, slot.filledWith));
        assertEquals(1_000_000_000, player.getArmor()[0].getAttributeHandler().getCoinsConsumed());
        for (int slot = 0; slot < 4; slot++) {
            SkyBlockItem piece = LoadoutManager.currentEquipment(player, slot);
            assertNotNull(piece.getAttributeHandler().getReforge(), "slot " + slot);
            assertFalse(piece.hasComponent(NotFinishedYetComponent.class));
        }
        assertEquals(ItemType.GOLDEN_DRAGON_PET, player.getPetData().getEnabledPet().getAttributeHandler().getPotentialType());
        assertEquals(BagPower.STRONG, player.getAccessoryPowers().getSelected());
    }

    @Test
    void raisesEverythingOnTheProfileOnlyOnce() {
        CentauriBlazeSetup.apply(player);
        AttributeRegistry.values().forEach(attribute -> assertEquals(10, player.getHuntingData().level(attribute.id())));
        for (EssencePerk perk : EssencePerk.values()) {
            assertEquals(perk.isFinished() ? perk.getMaximumLevel() : 0, perk.getLevel(player), perk.name());
        }
        assertEquals(1_000_000_000, PersonalBankService.data(player).getAmount());
        assertNull(player.getFairySouls().getNextExchangeLevel());
        assertEquals(5, player.getSkyblockDataHandler().get(SkyBlockDataHandler.Data.HOTM, DatapointHOTM.class).getValue().getTier());
        assertFalse(player.getFairySoulHandler().canExchange());
        int souls = player.getFairySouls().getAllFairySouls().size();
        assertEquals(FairySoul.getFairySouls().size(), souls);

        CentauriProgress.maxFairySouls(player);
        CentauriProgress.maxBank(player);
        assertEquals(souls, player.getFairySouls().getAllFairySouls().size());
        assertEquals(1_000_000_000, PersonalBankService.data(player).getAmount());
    }

    @Test
    void maxItemsKeepsTheChosenReforgeAndGemstones() {
        CentauriBlazeSetup.apply(player);
        SkyBlockItem chestplate = player.getArmor()[1];
        assertEquals(0, CentauriItemMaximizer.maximize(player, chestplate));
        chestplate.getAttributeHandler().getGemData().slots.forEach(slot -> assertEquals(ItemType.PERFECT_OPAL_GEM, slot.filledWith));
    }

    private static final class TestPlayer extends SkyBlockPlayer {
        private final Instance testInstance = MinecraftServer.getInstanceManager().createInstanceContainer(DimensionType.OVERWORLD);
        private final List<ItemType> received = new ArrayList<>();

        private TestPlayer() {
            super(new GameProfile(UUID.randomUUID(), "BlazeSetupTest"), new PlayerConnection() {
                @Override
                public void sendPacket(SendablePacket packet) {
                }

                @Override
                public SocketAddress getRemoteAddress() {
                    return new InetSocketAddress(0);
                }
            });
        }

        /** The lore an item is given on the way needs the loaded collections. */
        @Override
        public void addAndUpdateItem(SkyBlockItem item) {
            received.add(item.getAttributeHandler().getPotentialType());
            getInventory().addItemStack(item.getItemStack());
        }

        @Override
        public Instance getInstance() {
            return testInstance;
        }
    }
}
