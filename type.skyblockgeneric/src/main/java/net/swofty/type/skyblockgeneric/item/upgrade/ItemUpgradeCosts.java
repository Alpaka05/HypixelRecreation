package net.swofty.type.skyblockgeneric.item.upgrade;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.swofty.commons.YamlFileUtils;
import net.swofty.type.skyblockgeneric.item.ConfigurableSkyBlockItem;
import net.swofty.type.skyblockgeneric.item.ItemConfigParser;
import net.swofty.type.skyblockgeneric.item.components.DungeonConvertibleComponent;
import net.swofty.type.skyblockgeneric.item.components.SalvageableComponent;
import net.swofty.type.skyblockgeneric.item.components.UpgradesComponent;
import org.tinylog.Logger;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Adds the star, dungeon conversion and salvage values of item_upgrades.yml to the items that are registered. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class ItemUpgradeCosts {
    @SuppressWarnings("unchecked")
    public static void load(File file) throws IOException {
        Map<String, Map<String, Object>> upgrades =
                (Map<String, Map<String, Object>>) YamlFileUtils.loadYaml(file).get("item_upgrades");
        upgrades.forEach((id, config) -> {
            ConfigurableSkyBlockItem item = ConfigurableSkyBlockItem.getFromID(id);
            if (item == null) return;
            try {
                addTo(item, config);
                item.register();
            } catch (IllegalArgumentException exception) {
                Logger.warn("Skipped the upgrades of {}: {}", id, exception.getMessage());
            }
        });
    }

    @SuppressWarnings("unchecked")
    private static void addTo(ConfigurableSkyBlockItem item, Map<String, Object> config) {
        if (config.containsKey("dungeon_conversion")) {
            item.addComponent(new DungeonConvertibleComponent(ItemConfigParser.parseUpgradeRequirements(
                    List.of((Map<String, Object>) config.get("dungeon_conversion"))).getFirst()), true);
        }
        if (config.containsKey("stars") && !item.hasComponent(UpgradesComponent.class)) {
            List<UpgradesComponent.UpgradeLevel> levels = new ArrayList<>();
            for (List<Map<String, Object>> requirements : (List<List<Map<String, Object>>>) config.get("stars")) {
                levels.add(new UpgradesComponent.UpgradeLevel(levels.size() + 1,
                        ItemConfigParser.parseUpgradeRequirements(requirements)));
            }
            item.addComponent(new UpgradesComponent(levels, null), true);
        }
        if (config.containsKey("salvage") && !item.hasComponent(SalvageableComponent.class)) {
            item.addComponent(new SalvageableComponent(ItemConfigParser.parseUpgradeRequirements(
                    (List<Map<String, Object>>) config.get("salvage"))), true);
        }
    }
}
