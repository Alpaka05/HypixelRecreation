package net.swofty.type.skyblockgeneric.item.handlers.accessory;

import net.minestom.server.MinecraftServer;
import net.minestom.server.instance.Instance;
import net.minestom.server.network.packet.server.SendablePacket;
import net.minestom.server.network.player.GameProfile;
import net.minestom.server.network.player.PlayerConnection;
import net.swofty.commons.ServerType;
import net.swofty.commons.YamlFileUtils;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.item.attribute.ItemAttribute;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.type.generic.HypixelConst;
import net.swofty.type.generic.HypixelTypeLoader;
import net.swofty.type.generic.data.domain.PlayerDataService;
import net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler;
import net.swofty.type.skyblockgeneric.data.SkyBlockDomain;
import net.swofty.type.skyblockgeneric.entity.mob.MobType;
import net.swofty.type.skyblockgeneric.item.ItemConfigParser;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.components.AccessoryComponent;
import net.swofty.type.skyblockgeneric.item.components.CraftableComponent;
import net.swofty.type.skyblockgeneric.item.components.NotFinishedYetComponent;
import net.swofty.type.skyblockgeneric.item.crafting.ShapedRecipe;
import net.swofty.type.skyblockgeneric.item.updater.PlayerItemOrigin;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.lang.reflect.Proxy;
import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AccessoryPassivesTest {
    private static final Path CONFIGURATION = Path.of("..", "configuration", "skyblock");
    private HypixelTypeLoader originalTypeLoader;
    private ServerType server = ServerType.SKYBLOCK_HUB;
    private TestPlayer player;

    @BeforeAll
    static void loadAccessories() throws IOException {
        MinecraftServer.init();
        if (ItemAttribute.getPossibleAttributes().isEmpty()) ItemAttribute.registerItemAttributes();
        try (Stream<Path> files = Files.list(CONFIGURATION.resolve("items/accessories"))) {
            for (Path file : files.toList()) {
                for (Map<String, Object> item : entries(file, "items")) {
                    assertNotNull(ItemConfigParser.parseItem(item), String.valueOf(item.get("id")));
                }
            }
        }
    }

    @BeforeEach
    void createPlayer() {
        originalTypeLoader = HypixelConst.getTypeLoader();
        HypixelConst.setTypeLoader((HypixelTypeLoader) Proxy.newProxyInstance(getClass().getClassLoader(),
                new Class<?>[]{HypixelTypeLoader.class},
                (_, method, _) -> method.getName().equals("getType") ? server : null));
        player = new TestPlayer();
        PlayerDataService.store(SkyBlockDomain.KEY, player.getUuid(),
                SkyBlockDataHandler.initUserWithDefaultData(player.getUuid(), UUID.randomUUID()));
    }

    @AfterEach
    void cleanup() {
        PlayerItemOrigin.clearCache(player.getUuid());
        PlayerDataService.evict(SkyBlockDomain.KEY, player.getUuid());
        player.remove();
        HypixelConst.setTypeLoader(originalTypeLoader);
    }

    @Test
    void accessoriesInTheBagGrantTheirStatistics() {
        double strength = total(ItemStatistic.STRENGTH);
        double trueDefense = total(ItemStatistic.TRUE_DEFENSE);
        double magicFind = total(ItemStatistic.MAGIC_FIND);

        carry(ItemType.ANGUISH_ARTIFACT, ItemType.BLAZE_TALISMAN);

        assertEquals(strength, total(ItemStatistic.STRENGTH));
        assertEquals(trueDefense + 4.5, total(ItemStatistic.TRUE_DEFENSE), 0.0001);
        assertEquals(magicFind + 1.5, total(ItemStatistic.MAGIC_FIND), 0.0001);
    }

    @Test
    void unmetRequirementsDisableAnAccessory() {
        carry(ItemType.DWARVEN_METAL);
        assertEquals(0, total(ItemStatistic.DWARVEN_METAL_FORTUNE));
        assertFalse(player.getStatistics().getActiveAccessories().contains(ItemType.DWARVEN_METAL));
    }

    @Test
    void hasteGrantsItsPotionEffectOnTopOfTheItemStatistic() {
        double miningSpeed = total(ItemStatistic.MINING_SPEED);
        carry(ItemType.HASTE_ARTIFACT);
        assertEquals(miningSpeed + 25 + 150, total(ItemStatistic.MINING_SPEED));
    }

    @Test
    void mineAffinityOnlyWorksOnMiningIslands() {
        double speed = total(ItemStatistic.SPEED);
        carry(ItemType.MINE_AFFINITY_TALISMAN);
        assertEquals(speed, total(ItemStatistic.SPEED));

        server = ServerType.SKYBLOCK_DWARVEN_MINES;
        carry(ItemType.MINE_AFFINITY_TALISMAN);
        assertEquals(speed + 25, total(ItemStatistic.SPEED));
    }

    @Test
    void campfireBadgesHealWhileBurning() {
        double regeneration = total(ItemStatistic.HEALTH_REGENERATION);
        carry(ItemType.CAMPFIRE_TALISMAN_29);
        assertEquals(regeneration + 5, total(ItemStatistic.HEALTH_REGENERATION));

        player.burning = true;
        carry(ItemType.CAMPFIRE_TALISMAN_29);
        assertEquals(regeneration + 5 + 30, total(ItemStatistic.HEALTH_REGENERATION));
        carry(ItemType.CAMPFIRE_TALISMAN_1);
        assertEquals(regeneration + 2, total(ItemStatistic.HEALTH_REGENERATION));
    }

    @Test
    void dayLastsFromSixToTwenty() {
        assertFalse(AccessoryPassives.isDay(5));
        assertTrue(AccessoryPassives.isDay(6));
        assertTrue(AccessoryPassives.isDay(19));
        assertFalse(AccessoryPassives.isDay(20));
    }

    @Test
    void onlyTheHighestTierReducesIncomingDamage() {
        assertEquals(0.75, AccessoryPassives.incomingMultiplier(
                Set.of(ItemType.ENDER_RELIC, ItemType.ENDER_ARTIFACT), List.of(MobType.ENDER)));
        assertEquals(0.95, AccessoryPassives.incomingMultiplier(
                Set.of(ItemType.BLAZE_TALISMAN), List.of(MobType.INFERNAL)));
        assertEquals(1, AccessoryPassives.incomingMultiplier(
                Set.of(ItemType.BLAZE_TALISMAN, ItemType.ENDER_RELIC), List.of(MobType.UNDEAD)));
    }

    @Test
    void burststopperOnlyReactsToHitsOfHalfTheMaxHealth() {
        Set<ItemType> talisman = Set.of(ItemType.BURSTSTOPPER_TALISMAN);
        assertEquals(1, AccessoryPassives.burststopperMultiplier(talisman, 499, 1000));
        assertEquals(0.95, AccessoryPassives.burststopperMultiplier(talisman, 500, 1000));
        assertEquals(0.9, AccessoryPassives.burststopperMultiplier(Set.of(ItemType.BURSTSTOPPER_ARTIFACT), 500, 1000));
        assertEquals(1, AccessoryPassives.burststopperMultiplier(Set.of(), 1000, 1000));
    }

    @Test
    void feathersAllowDeeperFalls() {
        assertEquals(20, AccessoryPassives.modifyFallDamage(Set.of(), 20));
        assertEquals(10, AccessoryPassives.modifyFallDamage(Set.of(ItemType.FEATHER_TALISMAN), 20));
        assertEquals(0, AccessoryPassives.modifyFallDamage(Set.of(ItemType.FEATHER_TALISMAN), 8));
        assertEquals(17, AccessoryPassives.modifyFallDamage(Set.of(ItemType.FEATHER_ARTIFACT), 40), 0.0001);
    }

    @Test
    void collectionsOnlyUnlockAccessoriesThatHaveARecipe() throws IOException {
        for (String category : List.of("combat", "farming", "fishing", "foraging", "mining")) {
            for (Map<String, Object> collection : entries(CONFIGURATION.resolve("collections/" + category + ".yml"), "collections")) {
                for (Map<String, Object> tier : list(collection, "rewards")) {
                    if (tier.get("rewards") == null) continue;
                    for (Map<String, Object> reward : list(tier, "rewards")) {
                        if (!"RECIPE_UNLOCK".equals(reward.get("type"))) continue;
                        ItemType type = ItemType.valueOf(((Map<?, ?>) reward.get("data")).get("unlockedItemType").toString());
                        SkyBlockItem item = new SkyBlockItem(type);
                        if (!item.hasComponent(AccessoryComponent.class)) continue;
                        assertTrue(item.hasComponent(CraftableComponent.class), type + " is unlocked but has no recipe");
                    }
                }
            }
        }
    }

    @Test
    void theHotspotArtifactIsCraftedFromTheRingAndTheOrb() {
        SkyBlockItem artifact = new SkyBlockItem(ItemType.HOTSPOT_ARTIFACT);
        assertFalse(artifact.hasComponent(NotFinishedYetComponent.class));
        ShapedRecipe recipe = (ShapedRecipe) artifact.getComponent(CraftableComponent.class).getRecipes().getFirst();
        assertEquals(Set.of(ItemType.HOTSPOT_RING, ItemType.HOTSPOT_WATER_ORB),
                Arrays.stream(recipe.getIngredientByChar()).filter(Objects::nonNull)
                        .map(ingredient -> ingredient.getItem().getAttributeHandler().getPotentialType())
                        .filter(type -> type != ItemType.AIR)
                        .collect(Collectors.toSet()));
    }

    private void carry(ItemType... accessories) {
        player.getAccessoryBag().getAccessoryMap().clear();
        for (int slot = 0; slot < accessories.length; slot++) {
            player.getAccessoryBag().setInSlot(slot, new SkyBlockItem(accessories[slot]));
        }
        player.getStatistics().updateAccessoryStatistics();
    }

    private double total(ItemStatistic statistic) {
        return player.getStatistics().getAccessoryStatistics().getOverall(statistic);
    }

    private static List<Map<String, Object>> entries(Path file, String key) throws IOException {
        return list(YamlFileUtils.loadYaml(file.toFile()), key);
    }

    @SuppressWarnings("unchecked")
    private static List<Map<String, Object>> list(Map<String, Object> map, String key) {
        return (List<Map<String, Object>>) map.get(key);
    }

    private static final class TestPlayer extends SkyBlockPlayer {
        private final Instance testInstance = MinecraftServer.getInstanceManager().createInstanceContainer();
        private boolean burning;

        private TestPlayer() {
            super(new GameProfile(UUID.randomUUID(), "AccessoryTest"), new PlayerConnection() {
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
        public Instance getInstance() {
            return testInstance;
        }

        @Override
        public boolean isOnFire() {
            return burning;
        }
    }
}
