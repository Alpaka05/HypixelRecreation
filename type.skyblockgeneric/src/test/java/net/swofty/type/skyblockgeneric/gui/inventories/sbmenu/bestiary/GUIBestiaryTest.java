package net.swofty.type.skyblockgeneric.gui.inventories.sbmenu.bestiary;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import net.minestom.server.MinecraftServer;
import net.minestom.server.component.DataComponents;
import net.minestom.server.instance.Instance;
import net.minestom.server.inventory.Inventory;
import net.minestom.server.item.ItemStack;
import net.minestom.server.item.Material;
import net.minestom.server.network.packet.server.SendablePacket;
import net.minestom.server.network.player.GameProfile;
import net.minestom.server.network.player.PlayerConnection;
import net.swofty.commons.ServerType;
import net.swofty.commons.skyblock.item.attribute.ItemAttribute;
import net.swofty.commons.text.Text;
import net.swofty.type.generic.HypixelConst;
import net.swofty.type.generic.HypixelTypeLoader;
import net.swofty.type.generic.data.domain.PlayerDataService;
import net.swofty.type.generic.data.datapoints.DatapointToggles;
import net.swofty.type.generic.data.datapoints.DatapointToggles.Toggles.ToggleType;
import net.swofty.type.generic.gui.v2.StatelessView;
import net.swofty.type.generic.gui.v2.ViewNavigator;
import net.swofty.type.skyblockgeneric.bestiary.BestiaryCategory;
import net.swofty.type.skyblockgeneric.bestiary.BestiaryFamily;
import net.swofty.type.skyblockgeneric.bestiary.BestiaryMilestones;
import net.swofty.type.skyblockgeneric.bestiary.BestiaryRegistry;
import net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler;
import net.swofty.type.skyblockgeneric.data.SkyBlockDomain;
import net.swofty.type.skyblockgeneric.item.updater.PlayerItemOrigin;
import net.swofty.type.skyblockgeneric.skill.SkillCategories;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GUIBestiaryTest {
    private static Instance instance;

    private TestPlayer player;

    @BeforeAll
    static void initialize() {
        MinecraftServer.init();
        if (ItemAttribute.getPossibleAttributes().isEmpty()) ItemAttribute.registerItemAttributes();
        BestiaryRegistry.loadAll();
        instance = MinecraftServer.getInstanceManager().createInstanceContainer();
        instance.loadChunk(0, 0).join();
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
        ViewNavigator.remove(player);
        PlayerItemOrigin.clearCache(player.getUuid());
        PlayerDataService.evict(SkyBlockDomain.KEY, player.getUuid());
    }

    @Test
    void theMenuShowsEveryCategory() {
        Inventory menu = open(new GUIBestiary());

        List<String> names = BestiaryRegistry.categories().stream().map(BestiaryCategory::name).toList();
        assertEquals(21, names.size());
        assertEquals("Your Island", name(menu.getItemStack(10)));
        assertEquals("Kuudra", name(menu.getItemStack(34)));
        assertTrue(lore(menu.getItemStack(34)).contains("Families Found: 0%"));
        assertEquals("Bestiary Milestone 0", name(menu.getItemStack(53)));
    }

    @Test
    void everyCategoryOpensWithEveryFamilyDiscoveredAndWithout() {
        for (boolean discovered : List.of(false, true)) {
            if (discovered) {
                BestiaryRegistry.families().forEach(family ->
                        family.mobIds().forEach(mobId -> player.getBestiaryData().getMobs().put(mobId, 3)));
            }
            for (BestiaryCategory category : BestiaryRegistry.categories()) {
                if (!category.subcategories().isEmpty()) open(new GUIBestiary(category));
                for (BestiaryCategory page : category.subcategories().isEmpty() ? List.of(category) : category.subcategories()) {
                    Inventory menu = open(GUIBestiaryFamilies.of(category == page ? null : category, page));
                    boolean exists = !page.families().getFirst().mobIds().isEmpty();
                    assertEquals(discovered && exists, menu.getItemStack(10).material() != Material.GRAY_DYE, page.id());
                }
            }
        }
    }

    @Test
    void everyFamilyThatExistsHasAPage() {
        HypixelTypeLoader original = HypixelConst.getTypeLoader();
        HypixelConst.setTypeLoader((HypixelTypeLoader) Proxy.newProxyInstance(getClass().getClassLoader(),
                new Class<?>[]{HypixelTypeLoader.class},
                (_, method, _) -> method.getName().equals("getType") ? ServerType.SKYBLOCK_HUB : null));
        try {
            for (BestiaryFamily family : BestiaryRegistry.families()) {
                if (family.mobIds().isEmpty()) continue;
                Inventory menu = open(new GUIBestiaryMob(family));
                assertEquals(family.name(), name(menu.getItemStack(4)));
            }
        } finally {
            HypixelConst.setTypeLoader(original);
        }
    }

    @Test
    void aFamilyShowsItsKillsAndProgress() {
        player.getBestiaryData().getMobs().put("CRYPT_GHOUL", 12);
        BestiaryFamily ghoul = BestiaryRegistry.family("CRYPT_GHOUL");

        List<String> lore = plain(BestiaryLore.family(player, ghoul));
        assertTrue(lore.contains("Kills: 12"), lore.toString());
        assertTrue(lore.contains("Progress to Tier III: 40%"), lore.toString());
        assertTrue(lore.contains("Overall Progress: 0%"), lore.toString());
        assertTrue(lore.contains("Capped at Tier XX"), lore.toString());

        player.getToggles().set(ToggleType.BESTIARY_OVERALL_PROGRESS, false);
        assertFalse(plain(BestiaryLore.family(player, ghoul)).toString().contains("Overall Progress"));
        player.getToggles().set(ToggleType.BESTIARY_OVERALL_PROGRESS, true);

        player.getBestiaryData().getMobs().put("CRYPT_GHOUL", 30_000);
        lore = plain(BestiaryLore.family(player, ghoul));
        assertTrue(lore.contains("Overall Progress: 100% (MAX!)"), lore.toString());
        assertFalse(lore.toString().contains("Progress to Tier"), lore.toString());
    }

    @Test
    void searchAndMilestonesOpen() {
        assertEquals("Arachne", name(open(GUIBestiaryFamilies.search("arachne")).getItemStack(10)));
        assertEquals("Milestone 1", name(open(new GUIBestiaryMilestones(0)).getItemStack(10)));
    }

    @Test
    void aMilestoneIsPaidOnce() {
        for (String mobId : List.of("CRYPT_GHOUL", "ZEALOT", "VOIDLING_FANATIC")) {
            player.getBestiaryData().getMobs().put(mobId, 25_000);
        }
        assertEquals(7, player.getBestiaryData().getMilestone());

        BestiaryMilestones.claim(player);
        BestiaryMilestones.claim(player);

        assertEquals(5_000, player.getSkills().getRaw(SkillCategories.COMBAT));
        assertEquals(7, player.getBestiaryData().getClaimedMilestone());
    }

    private Inventory open(StatelessView view) {
        player.openView(view);
        return (Inventory) player.getOpenInventory();
    }

    private static List<String> plain(List<Text> lines) {
        return lines.stream().map(Text::plain).toList();
    }

    private static String name(ItemStack item) {
        return PlainTextComponentSerializer.plainText().serialize(item.get(DataComponents.CUSTOM_NAME));
    }

    private static List<String> lore(ItemStack item) {
        List<Component> lore = item.get(DataComponents.LORE);
        return lore.stream().map(PlainTextComponentSerializer.plainText()::serialize).toList();
    }

    private static final class TestPlayer extends SkyBlockPlayer {
        private final DatapointToggles.Toggles toggles = new DatapointToggles.Toggles(new HashMap<>());

        private TestPlayer() {
            super(new GameProfile(UUID.randomUUID(), "BestiaryTest"), new PlayerConnection() {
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
            return instance;
        }

        @Override
        public DatapointToggles.Toggles getToggles() {
            return toggles;
        }
    }
}
