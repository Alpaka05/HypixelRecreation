package net.swofty.type.skyblockgeneric.potion;

import java.io.File;
import java.lang.reflect.Proxy;
import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Supplier;
import net.minestom.server.MinecraftServer;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.entity.Player;
import net.minestom.server.instance.Instance;
import net.minestom.server.instance.InstanceContainer;
import net.minestom.server.network.packet.server.SendablePacket;
import net.minestom.server.network.player.GameProfile;
import net.minestom.server.network.player.PlayerConnection;
import net.minestom.server.world.DimensionType;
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
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointSkills;
import net.swofty.type.skyblockgeneric.item.ItemConfigParser;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.skill.SkillCategories;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.user.statistics.PlayerStatistics;

/** Players with real data and the real statistics pipeline, on a server of any type. */
public final class BuffTestWorld {
    private static final List<String> FAMILIES = List.of("brewing", "potions", "compactedItems", "miscellaneous/cake",
            "communitycenter/communitycenter", "combat/deployables", "mining/vanilla", "vanilla/items/others",
            "vanilla/items/hostileMobDrops");
    private static boolean itemsLoaded;
    private static volatile ServerType serverType = ServerType.SKYBLOCK_CRIMSON_ISLE;

    public static synchronized void initialize() throws Exception {
        MinecraftServer.init();
        if (ItemAttribute.getPossibleAttributes().isEmpty()) ItemAttribute.registerItemAttributes();
        if (itemsLoaded) return;
        for (String family : FAMILIES) {
            Map<String, Object> data = YamlFileUtils.loadYaml(new File("../configuration/skyblock/items/" + family + ".yml"));
            @SuppressWarnings("unchecked") List<Map<String, Object>> items = (List<Map<String, Object>>) data.get("items");
            items.forEach(ItemConfigParser::parseItem);
        }
        itemsLoaded = true;
    }

    public static HypixelTypeLoader enter(ServerType type) {
        HypixelTypeLoader original = HypixelConst.getTypeLoader();
        serverType = type;
        HypixelConst.setTypeLoader((HypixelTypeLoader) Proxy.newProxyInstance(BuffTestWorld.class.getClassLoader(),
                new Class<?>[]{HypixelTypeLoader.class},
                (_, method, _) -> method.getName().equals("getType") ? serverType : null));
        return original;
    }

    public static TestPlayer player(Instance instance, Pos position) {
        TestPlayer player = new TestPlayer(instance, position);
        SkyBlockDataHandler data = SkyBlockDataHandler.initUserWithDefaultData(player.getUuid(), UUID.randomUUID());
        PlayerDataService.store(SkyBlockDomain.KEY, player.getUuid(), data);
        // Without an owner nothing is written through to Redis
        for (SkyBlockDataHandler.Data key : SkyBlockDataHandler.Data.values()) {
            data.get(key, key.getType()).setUser(null);
        }
        return player;
    }

    public static InstanceContainer instance() {
        return instance(Set::of);
    }

    /** An instance that knows its players without them having to spawn. */
    public static InstanceContainer instance(Supplier<Set<Player>> players) {
        InstanceContainer instance = new InstanceContainer(UUID.randomUUID(), DimensionType.OVERWORLD) {
            @Override
            public Set<Player> getPlayers() {
                return players.get();
            }
        };
        MinecraftServer.getInstanceManager().registerInstance(instance);
        return instance;
    }

    public static double stat(SkyBlockPlayer player, ItemStatistic statistic) {
        return player.getStatistics().allStatistics().getOverall(statistic);
    }

    public static SkyBlockItem item(ItemType type) {
        return new SkyBlockItem(type);
    }

    public static final class TestPlayer extends SkyBlockPlayer {
        private final Instance world;
        private final Pos position;
        private PlayerStatistics statistics;

        private TestPlayer(Instance world, Pos position) {
            super(new GameProfile(UUID.randomUUID(), "BuffTest"), new PlayerConnection() {
                @Override
                public void sendPacket(SendablePacket packet) {
                }

                @Override
                public SocketAddress getRemoteAddress() {
                    return new InetSocketAddress(0);
                }
            });
            this.world = world;
            this.position = position;
        }

        @Override
        public Instance getInstance() {
            return world;
        }

        @Override
        public Pos getPosition() {
            return position == null ? Pos.ZERO : position;
        }

        @Override
        public DatapointSkills.PlayerSkills getSkills() {
            return new DatapointSkills.PlayerSkills(new HashMap<>(), ItemStatistics.empty()) {
                @Override
                public Integer getCurrentLevel(SkillCategories category) {
                    return 0;
                }
            };
        }

        /** Without skills, levels and collections, whose configuration is not loaded here. */
        @Override
        public PlayerStatistics getStatistics() {
            if (statistics == null) {
                statistics = new PlayerStatistics(this) {
                    @Override
                    public ItemStatistics spareStatistics() {
                        return ItemStatistics.empty();
                    }
                };
            }
            return statistics;
        }

        @Override
        public void setHealth(float health) {
            this.health = health;
        }
    }

    private BuffTestWorld() {
    }
}
