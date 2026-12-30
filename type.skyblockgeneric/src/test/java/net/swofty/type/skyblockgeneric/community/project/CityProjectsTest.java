package net.swofty.type.skyblockgeneric.community.project;

import net.swofty.commons.YamlFileUtils;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.generic.data.HypixelDataHandler;
import net.swofty.type.generic.data.domain.AccountDomain;
import net.swofty.type.generic.data.domain.PlayerDataService;
import net.swofty.type.skyblockgeneric.community.CommunityShop;
import net.swofty.type.skyblockgeneric.data.SkyBlockDomain;
import net.swofty.type.skyblockgeneric.item.ItemConfigParser;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.levels.LevelTestServer;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.bson.Document;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CityProjectsTest {
    private static final long NOW = 1_800_000_000_000L;
    private static final long DAY = 86_400_000L;
    private SkyBlockPlayer player;

    @BeforeAll
    @SuppressWarnings("unchecked")
    static void load() throws IOException {
        LevelTestServer.load();
        CityProjectRegistry.load();
        Set<String> used = CityProjectRegistry.getProjects().stream().flatMap(project -> project.components().stream())
                .flatMap(component -> component.items().keySet().stream()).map(Enum::name).collect(Collectors.toSet());
        for (File file : YamlFileUtils.getYamlFiles(new File("./configuration/skyblock/items"))) {
            List<Map<String, Object>> items = (List<Map<String, Object>>) YamlFileUtils.loadYaml(file).get("items");
            if (items == null) continue;
            boolean mementos = file.getName().equals("mementos.yml");
            items.stream().filter(item -> mementos || used.contains((String) item.get("id"))).forEach(ItemConfigParser::parseItem);
        }
    }

    @AfterAll
    static void unload() {
        CityProjects.setProgress(null);
    }

    @BeforeEach
    void createPlayer() {
        player = LevelTestServer.player();
        HypixelDataHandler account = HypixelDataHandler.initUserWithDefaultData(player.getUuid());
        for (HypixelDataHandler.Data data : HypixelDataHandler.Data.values()) account.get(data).setUser(null);
        PlayerDataService.store(AccountDomain.KEY, player.getUuid(), account);
        CityProjects.setProgress(Map.of());
    }

    @AfterEach
    void cleanup() {
        PlayerDataService.evict(SkyBlockDomain.KEY, player.getUuid());
        PlayerDataService.evict(AccountDomain.KEY, player.getUuid());
    }

    private static CityProject project(String id) {
        return CityProjectRegistry.getProjects().stream().filter(project -> project.id().equals(id)).findFirst().orElseThrow();
    }

    /** Every project before this one counts as released long ago. */
    private static CityProject makeCurrent(String id) {
        Map<String, CityProjectProgress> progress = new HashMap<>();
        for (CityProject project : CityProjectRegistry.getProjects()) {
            if (project.id().equals(id)) break;
            progress.put(project.id(), new CityProjectProgress(project.goal(), Map.of(), 1));
        }
        CityProjects.setProgress(progress);
        return project(id);
    }

    private void pay(CityProject.Component component) {
        component.items().forEach((item, amount) -> {
            SkyBlockItem stack = new SkyBlockItem(item);
            for (int left = amount; left > 0; left -= 64) {
                stack.setAmount(Math.min(64, left));
                player.addAndUpdateItem(stack.getItemStack());
            }
        });
        player.setBits(player.getBits() + component.bits());
    }

    @Test
    void theConfigurationHoldsEveryProjectWithItsRealGoal() {
        assertEquals(11, CityProjectRegistry.getProjects().size());
        assertEquals(500_000, project("BUILDERS_HOUSE").goal());
        assertEquals(263_000, project("PET_CARE_EXPANSION").goal());
        for (CityProject project : CityProjectRegistry.getProjects()) {
            assertEquals(4, project.components().size(), project.id());
            assertFalse(project.bonuses().isEmpty(), project.id());
        }
    }

    @Test
    void aContributionCostsTheComponentAndWaitsADay() {
        CityProject project = project("BUILDERS_HOUSE");
        assertEquals(project, CityProjects.getCurrent(NOW));
        CityProject.Component labor = project.components().get(3);
        assertFalse(CityProjects.contribute(player, project, 3, NOW));

        pay(labor);
        assertTrue(CityProjects.contribute(player, project, 3, NOW));
        assertEquals(0, player.getBits());
        assertEquals(0, player.countItem(ItemType.ENCHANTED_PUMPKIN));
        assertEquals(700, CommunityShop.getFame(player));
        assertEquals(1, CityProjects.getContributions(player, project));
        assertEquals(1, CityProjects.getProgress(project).contributions());
        assertEquals(1, CityProjects.getProgress(project).components().get(3));

        pay(labor);
        assertFalse(CityProjects.contribute(player, project, 3, NOW + DAY - 1));
        assertEquals(100, player.getBits());
        assertTrue(CityProjects.contribute(player, project, 3, NOW + DAY));
        assertEquals(2, CityProjects.getContributions(player, project));
    }

    @Test
    void theNextProjectStartsOnceTheLastOneIsBuilt() {
        CityProject first = CityProjectRegistry.getProjects().get(0);
        long buildingTime = CityProjectRegistry.getBuildingTime().toMillis();
        CityProjects.setProgress(Map.of(first.id(), new CityProjectProgress(first.goal(), Map.of(), NOW)));

        assertEquals(first, CityProjects.getCurrent(NOW));
        pay(first.components().get(3));
        assertFalse(CityProjects.contribute(player, first, 3, NOW));
        assertTrue(CityProjects.getReleased(NOW).isEmpty());

        assertEquals(CityProjectRegistry.getProjects().get(1), CityProjects.getCurrent(NOW + buildingTime));
        assertEquals(List.of(first), CityProjects.getReleased(NOW + buildingTime));

        CityProjects.setProgress(CityProjectRegistry.getProjects().stream().collect(Collectors.toMap(CityProject::id,
                project -> new CityProjectProgress(project.goal(), Map.of(), 1))));
        assertNull(CityProjects.getCurrent(NOW));
        CityProjects.setProgress(null);
        assertNull(CityProjects.getCurrent(NOW));
    }

    @Test
    void theDiscountFollowsTheContributionsAfterTheRelease() {
        CityProject project = project("BUILDERS_HOUSE");
        for (int day = 0; day < 2; day++) {
            pay(project.components().get(3));
            assertTrue(CityProjects.contribute(player, project, 3, NOW + day * DAY));
        }
        assertEquals(1, CityProjects.getPriceMultiplier(player, CityProject.Shop.BUILDER, NOW));
        makeCurrent("BLACKSMITH_WORKSPACE");
        assertEquals(0.9, CityProjects.getPriceMultiplier(player, CityProject.Shop.BUILDER, NOW), 1e-9);
        assertEquals(1, CityProjects.getPriceMultiplier(player, CityProject.Shop.JAX, NOW));
    }

    @Test
    void enoughContributionsEarnAMementoOnce() {
        CityProject project = makeCurrent("REPAIR_WIZARD_PORTAL");
        for (int day = 0; day < 11; day++) {
            assertEquals(day < 10 ? 0 : 1, player.countItem(ItemType.WIZARD_PORTAL_MEMENTO));
            pay(project.components().get(0));
            assertTrue(CityProjects.contribute(player, project, 0, NOW + day * DAY));
        }
        assertEquals(1, player.countItem(ItemType.WIZARD_PORTAL_MEMENTO));

        SkyBlockItem memento = player.getAllOfTypeInInventory(ItemType.WIZARD_PORTAL_MEMENTO).keySet().stream()
                .map(slot -> new SkyBlockItem(player.getInventory().getItemStack(slot))).findFirst().orElseThrow();
        assertNotNull(Memento.of(memento));
        assertEquals(10, Memento.of(memento).contributions());
        assertTrue(Memento.lore(memento, player).stream().anyMatch(line -> line.contains("Earned by")));
        assertFalse(Memento.lore(memento, null).stream().anyMatch(line -> line.contains("Earned by")));
    }

    @Test
    void databaseDocumentsAreRead() {
        CityProjectProgress progress = CityProjectDatabase.read(new Document("_id", "HUB_REVAMP")
                .append("contributions", 5L).append("components", new Document("0", 3).append("3", 2L)));
        assertEquals(new CityProjectProgress(5, Map.of(0, 3L, 3, 2L), 0), progress);
        assertEquals(CityProjectProgress.NONE, CityProjectDatabase.read(new Document("_id", "HUB_REVAMP")));
    }
}
