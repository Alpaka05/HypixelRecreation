package net.swofty.type.skyblockgeneric.levels;

import net.minestom.server.MinecraftServer;
import net.minestom.server.network.packet.server.SendablePacket;
import net.minestom.server.network.player.GameProfile;
import net.minestom.server.network.player.PlayerConnection;
import net.swofty.commons.YamlFileUtils;
import net.swofty.commons.skyblock.item.attribute.ItemAttribute;
import net.swofty.type.generic.data.domain.PlayerDataService;
import net.swofty.type.skyblockgeneric.bestiary.BestiaryRegistry;
import net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler;
import net.swofty.type.skyblockgeneric.data.SkyBlockDomain;
import net.swofty.type.skyblockgeneric.fishing.registry.FishingRegistry;
import net.swofty.type.skyblockgeneric.item.ItemConfigParser;
import net.swofty.type.skyblockgeneric.slayer.SlayerRegistry;
import net.swofty.type.skyblockgeneric.slayer.SlayerTestRegistry;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.io.File;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** The part of the server the SkyBlock levels need, loaded from its own configuration. */
public final class LevelTestServer {
    private static boolean loaded;

    private LevelTestServer() {
    }

    @SuppressWarnings("unchecked")
    public static void load() throws IOException {
        if (loaded) return;
        loaded = true;
        MinecraftServer.init();
        if (ItemAttribute.getPossibleAttributes().isEmpty()) ItemAttribute.registerItemAttributes();
        List<Map<String, Object>> pets = (List<Map<String, Object>>) YamlFileUtils.loadYaml(new File("./configuration/skyblock/items/pets.yml")).get("items");
        pets.stream().filter(pet -> "BEE_PET".equals(pet.get("id"))).forEach(ItemConfigParser::parseItem);
        SkyBlockLevelRequirement.loadFromYaml();
        SlayerRegistry.loadAll();
        FishingRegistry.loadAll();
        BestiaryRegistry.loadAll();
        SkyBlockLevelCause.initializeCauses();
        SlayerTestRegistry.unload();
    }

    /** A player with an empty profile that is not written anywhere. */
    public static SkyBlockPlayer player() {
        SkyBlockPlayer player = new SkyBlockPlayer(new GameProfile(UUID.randomUUID(), "LevelTest"), new PlayerConnection() {
            @Override
            public void sendPacket(SendablePacket packet) {
            }

            @Override
            public SocketAddress getRemoteAddress() {
                return new InetSocketAddress(0);
            }
        });
        SkyBlockDataHandler handler = SkyBlockDataHandler.initUserWithDefaultData(player.getUuid(), UUID.randomUUID());
        for (SkyBlockDataHandler.Data data : SkyBlockDataHandler.Data.values()) handler.get(data).setUser(null);
        PlayerDataService.store(SkyBlockDomain.KEY, player.getUuid(), handler);
        return player;
    }
}
