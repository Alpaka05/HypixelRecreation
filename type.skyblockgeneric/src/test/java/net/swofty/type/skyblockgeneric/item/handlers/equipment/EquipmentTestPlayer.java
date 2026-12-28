package net.swofty.type.skyblockgeneric.item.handlers.equipment;

import net.minestom.server.instance.Instance;
import net.minestom.server.network.packet.server.SendablePacket;
import net.minestom.server.network.player.GameProfile;
import net.minestom.server.network.player.PlayerConnection;
import net.swofty.commons.ServerType;
import net.swofty.commons.YamlFileUtils;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.item.attribute.ItemAttribute;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.generic.HypixelConst;
import net.swofty.type.generic.HypixelTypeLoader;
import net.swofty.type.generic.data.domain.PlayerDataService;
import net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler;
import net.swofty.type.skyblockgeneric.data.SkyBlockDomain;
import net.swofty.type.skyblockgeneric.hunting.AttributeRegistry;
import net.swofty.type.skyblockgeneric.item.ItemConfigParser;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.updater.PlayerItemOrigin;
import net.swofty.type.skyblockgeneric.loadout.LoadoutManager;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.user.statistics.PlayerStatistics;

import java.io.IOException;
import java.lang.reflect.Proxy;
import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertNotNull;

/** A player with real statistics whose equipment comes from the shipped configuration. */
public final class EquipmentTestPlayer extends SkyBlockPlayer {
    private final Instance testInstance;
    /** Skills, levels and slayers need their own configuration and grant nothing here. */
    private final PlayerStatistics statistics = new PlayerStatistics(this) {
        @Override
        public ItemStatistics spareStatistics() {
            return ItemStatistics.empty();
        }
    };

    public EquipmentTestPlayer(Instance instance) {
        super(new GameProfile(UUID.randomUUID(), "EquipmentTest"), new PlayerConnection() {
            @Override
            public void sendPacket(SendablePacket packet) {
            }

            @Override
            public SocketAddress getRemoteAddress() {
                return new InetSocketAddress(0);
            }
        });
        testInstance = instance;
        joined = 0;
        SkyBlockDataHandler handler = SkyBlockDataHandler.initUserWithDefaultData(getUuid(), UUID.randomUUID());
        // Without an owner the data is not written through to Redis
        for (SkyBlockDataHandler.Data data : SkyBlockDataHandler.Data.values()) handler.get(data).setUser(null);
        PlayerDataService.store(SkyBlockDomain.KEY, getUuid(), handler);
    }

    public static void loadConfiguration() throws IOException {
        if (ItemAttribute.getPossibleAttributes().isEmpty()) ItemAttribute.registerItemAttributes();
        AttributeRegistry.load(Path.of("../configuration/skyblock/shards.yml"));
        try (Stream<Path> files = Files.list(Path.of("../configuration/skyblock/items/equipment"))) {
            for (Path file : files.toList()) parse(file);
        }
    }

    @SuppressWarnings("unchecked")
    private static void parse(Path file) throws IOException {
        for (Map<String, Object> item : (List<Map<String, Object>>) YamlFileUtils.loadYaml(file.toFile()).get("items")) {
            assertNotNull(ItemConfigParser.parseItem(item), String.valueOf(item.get("id")));
        }
    }

    public static void setServer(ServerType server) {
        HypixelConst.setTypeLoader((HypixelTypeLoader) Proxy.newProxyInstance(EquipmentTestPlayer.class.getClassLoader(),
                new Class<?>[]{HypixelTypeLoader.class},
                (_, method, _) -> method.getName().equals("getType") ? server : null));
    }

    public void wear(ItemType... pieces) {
        for (ItemType piece : pieces) wear(new SkyBlockItem(piece));
    }

    public void wear(SkyBlockItem piece) {
        for (int slot = 0; slot < 4; slot++) {
            if (!LoadoutManager.acceptsEquipment(slot, piece)) continue;
            var inventory = getSkyblockDataHandler().get(SkyBlockDataHandler.Data.INVENTORY,
                    net.swofty.type.skyblockgeneric.data.datapoints.DatapointInventory.class).getValue();
            switch (slot) {
                case 0 -> inventory.setNecklace(piece.toUnderstandable());
                case 1 -> inventory.setCloak(piece.toUnderstandable());
                case 2 -> inventory.setBelt(piece.toUnderstandable());
                default -> inventory.setGloves(piece.toUnderstandable());
            }
            return;
        }
        throw new IllegalArgumentException("Not a piece of equipment: " + piece.getDisplayName());
    }

    public double stat(ItemStatistic statistic) {
        return getStatistics().allStatistics().getOverall(statistic);
    }

    public void forget() {
        PlayerItemOrigin.clearCache(getUuid());
        PlayerDataService.evict(SkyBlockDomain.KEY, getUuid());
    }

    @Override
    public PlayerStatistics getStatistics() {
        return statistics;
    }

    @Override
    public Instance getInstance() {
        return testInstance;
    }
}
