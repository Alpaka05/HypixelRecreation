package net.swofty.type.skyblockgeneric.item.pet;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import net.minestom.server.instance.Instance;
import net.minestom.server.network.packet.server.SendablePacket;
import net.minestom.server.network.player.GameProfile;
import net.minestom.server.network.player.PlayerConnection;
import net.swofty.commons.YamlFileUtils;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.item.Rarity;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.generic.data.domain.PlayerDataService;
import net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler;
import net.swofty.type.skyblockgeneric.data.SkyBlockDomain;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointSkills;
import net.swofty.type.skyblockgeneric.item.ItemConfigParser;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.potion.BuffTestWorld;
import net.swofty.type.skyblockgeneric.skill.SkillCategories;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.io.File;
import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** A player with an empty profile that is not written anywhere, and with any Taming and Combat level. */
public final class PetTestPlayer extends SkyBlockPlayer {
    private static final List<String> FAMILIES = List.of("pets", "pets/petitems", "pets/petcandy", "pets/petupgrades",
            "communitycenter/katitems");

    public final List<Component> messages = new ArrayList<>();
    public int taming;
    public int combat;
    private final Instance world = BuffTestWorld.instance();

    @SuppressWarnings("unchecked")
    public static void loadItems() throws Exception {
        BuffTestWorld.initialize();
        for (String family : FAMILIES) {
            Map<String, Object> root = YamlFileUtils.loadYaml(new File("../configuration/skyblock/items/" + family + ".yml"));
            ((List<Map<String, Object>>) root.get("items")).forEach(ItemConfigParser::parseItem);
        }
    }

    public PetTestPlayer() {
        super(new GameProfile(UUID.randomUUID(), "PetTest"), new PlayerConnection() {
            @Override
            public void sendPacket(SendablePacket packet) {
            }

            @Override
            public SocketAddress getRemoteAddress() {
                return new InetSocketAddress(0);
            }
        });
        SkyBlockDataHandler data = SkyBlockDataHandler.initUserWithDefaultData(getUuid(), UUID.randomUUID());
        PlayerDataService.store(SkyBlockDomain.KEY, getUuid(), data);
        // Without an owner nothing is written through to Redis
        for (SkyBlockDataHandler.Data key : SkyBlockDataHandler.Data.values()) data.get(key).setUser(null);
    }

    public void leave() {
        getPetData().updatePetEntityImpl(null);
        PlayerDataService.evict(SkyBlockDomain.KEY, getUuid());
        remove();
    }

    public SkyBlockItem own(ItemType type, Rarity rarity, int level) {
        SkyBlockItem pet = pet(type, rarity, level);
        getPetData().addPet(pet);
        return pet;
    }

    public static SkyBlockItem pet(ItemType type, Rarity rarity, int level) {
        SkyBlockItem pet = new SkyBlockItem(type);
        pet.getAttributeHandler().setRarity(rarity);
        pet.getAttributeHandler().getPetData().setLevel(level, rarity);
        return pet;
    }

    public List<String> plainMessages() {
        return messages.stream().map(PlainTextComponentSerializer.plainText()::serialize).toList();
    }

    @Override
    public void sendMessage(Component message) {
        if (messages != null) messages.add(message);
    }

    @Override
    public Instance getInstance() {
        return world;
    }

    @Override
    public DatapointSkills.PlayerSkills getSkills() {
        return new DatapointSkills.PlayerSkills(new HashMap<>(), ItemStatistics.empty()) {
            @Override
            public Integer getCurrentLevel(SkillCategories category) {
                return category == SkillCategories.TAMING ? taming : category == SkillCategories.COMBAT ? combat : 0;
            }
        };
    }
}
