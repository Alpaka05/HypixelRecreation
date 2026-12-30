package net.swofty.type.skyblockgeneric.community.project;

import lombok.Getter;
import lombok.experimental.UtilityClass;
import net.minestom.server.item.Material;
import net.swofty.commons.YamlFileUtils;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.generic.gui.inventory.item.GUIMaterial;
import org.tinylog.Logger;

import java.io.File;
import java.io.IOException;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@UtilityClass
public class CityProjectRegistry {
    private static final File FILE = new File("./configuration/skyblock/city_projects.yml");

    @Getter
    private static List<CityProject> projects = List.of();
    @Getter
    private static Duration buildingTime = Duration.ZERO;

    public static void load() {
        try {
            load(YamlFileUtils.loadYaml(FILE));
        } catch (IOException | RuntimeException exception) {
            Logger.error(exception, "Failed to load the city projects");
        }
    }

    @SuppressWarnings("unchecked")
    static void load(Map<String, Object> root) {
        double multiplier = ((Number) root.get("goal_multiplier")).doubleValue();
        List<CityProject> loaded = ((List<Map<String, Object>>) root.get("projects")).stream()
                .map(project -> parse(project, multiplier)).toList();
        buildingTime = Duration.ofHours(((Number) root.get("building_hours")).longValue());
        projects = loaded;
    }

    @SuppressWarnings("unchecked")
    private static CityProject parse(Map<String, Object> project, double multiplier) {
        GUIMaterial icon = project.containsKey("texture")
                ? new GUIMaterial((String) project.get("texture"))
                : new GUIMaterial(Material.fromKey(((String) project.get("material")).toLowerCase()));
        return new CityProject((String) project.get("id"), (String) project.get("name"), icon,
                Math.max(1, Math.round(number(project, "goal") * multiplier)),
                (List<String>) project.getOrDefault("description", List.of()),
                ((List<Map<String, Object>>) project.get("components")).stream().map(CityProjectRegistry::component).toList(),
                ((List<Map<String, Object>>) project.get("bonuses")).stream().map(CityProjectRegistry::bonus).toList());
    }

    @SuppressWarnings("unchecked")
    private static CityProject.Component component(Map<String, Object> component) {
        Map<ItemType, Integer> items = new LinkedHashMap<>();
        ((Map<String, Integer>) component.get("items")).forEach((item, amount) -> items.put(ItemType.valueOf(item), amount));
        return new CityProject.Component((String) component.get("name"), items, number(component, "bits"), number(component, "fame"));
    }

    private static CityProject.Bonus bonus(Map<String, Object> bonus) {
        String shop = (String) bonus.get("shop");
        String memento = (String) bonus.get("memento");
        return new CityProject.Bonus(number(bonus, "contributions"), shop == null ? null : CityProject.Shop.valueOf(shop),
                number(bonus, "discount"), number(bonus, "headstart_days"), memento == null ? null : ItemType.valueOf(memento));
    }

    private static int number(Map<String, Object> values, String key) {
        return ((Number) values.getOrDefault(key, 0)).intValue();
    }
}
