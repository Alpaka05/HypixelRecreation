package net.swofty.type.skyblockgeneric.bestiary;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.minestom.server.item.Material;
import net.swofty.commons.YamlFileUtils;
import net.swofty.commons.text.Text;
import net.swofty.type.generic.gui.inventory.item.GUIMaterial;
import net.swofty.type.skyblockgeneric.entity.mob.BestiaryMob;
import net.swofty.type.skyblockgeneric.entity.mob.MobRegistry;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.seacreature.SeaCreatureMob;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.seacreature.SeaCreatureProfile;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.seacreature.SeaCreatureSpawner;
import org.jetbrains.annotations.Nullable;
import org.tinylog.Logger;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class BestiaryRegistry {
    private static final File BESTIARY_FILE = new File("./configuration/skyblock/bestiary.yml");

    private static List<BestiaryCategory> categories = List.of();
    private static List<BestiaryFamily> families = List.of();
    private static Map<String, BestiaryFamily> familyByMobId = Map.of();

    public static void loadAll() {
        try {
            loadAll(BESTIARY_FILE);
        } catch (IOException | RuntimeException exception) {
            Logger.error(exception, "Failed to load the bestiary");
        }
    }

    static void loadAll(File file) throws IOException {
        Map<String, Object> root = YamlFileUtils.loadYaml(file);
        Map<Integer, List<Integer>> brackets = (Map<Integer, List<Integer>>) root.get("brackets");
        Map<Integer, List<Integer>> critterBrackets = (Map<Integer, List<Integer>>) root.get("critter_brackets");

        List<BestiaryCategory> loaded = ((List<Map<String, Object>>) root.get("categories")).stream()
                .map(entry -> category(entry, brackets, critterBrackets)).toList();
        List<BestiaryFamily> loadedFamilies = loaded.stream()
                .flatMap(category -> category.allFamilies().stream()).toList();
        Map<String, BestiaryFamily> byMobId = new HashMap<>();
        for (BestiaryFamily family : loadedFamilies) {
            for (String mobId : family.mobIds()) {
                if (byMobId.put(mobId, family) != null) {
                    throw new IllegalArgumentException(mobId + " belongs to more than one family");
                }
            }
        }

        categories = loaded;
        families = loadedFamilies;
        familyByMobId = Map.copyOf(byMobId);
    }

    public static List<BestiaryCategory> categories() {
        return categories;
    }

    public static List<BestiaryFamily> families() {
        return families;
    }

    /** The family kills of {@code mobId} count for, or null for mobs the Bestiary does not list. */
    public static @Nullable BestiaryFamily family(String mobId) {
        return familyByMobId.get(mobId);
    }

    public static List<BestiaryFamily> search(String query) {
        String needle = query.trim().toLowerCase(Locale.ROOT);
        return families.stream().filter(family -> family.name().toLowerCase(Locale.ROOT).contains(needle)).toList();
    }

    /** A mob to read level, stats and drops from, or null for pests and mobs that only exist inside of a run. */
    public static @Nullable BestiaryMob mob(String mobId) {
        SeaCreatureProfile seaCreature = SeaCreatureSpawner.getProfile(mobId);
        return seaCreature == null ? MobRegistry.getMobById(mobId) : SeaCreatureMob.create(seaCreature);
    }

    private static BestiaryCategory category(Map<String, Object> entry, Map<Integer, List<Integer>> brackets,
                                             Map<Integer, List<Integer>> critterBrackets) {
        String id = (String) entry.get("id");
        String name = (String) entry.get("name");
        List<BestiaryFamily> families = entries(entry, "families").stream()
                .map(family -> family(id, Text.of(name).plain(), entry.containsKey("pests"), family, brackets, critterBrackets)).toList();
        List<BestiaryCategory> subcategories = entries(entry, "subcategories").stream()
                .map(subcategory -> category(subcategory, brackets, critterBrackets)).toList();
        return new BestiaryCategory(id, name, icon(entry), (List<String>) entry.getOrDefault("lore", List.of()),
                families, subcategories);
    }

    private static BestiaryFamily family(String categoryId, String categoryName, boolean pest,
                                         Map<String, Object> entry, Map<Integer, List<Integer>> brackets,
                                         Map<Integer, List<Integer>> critterBrackets) {
        String name = (String) entry.get("name");
        int cap = (int) entry.get("cap");
        List<Integer> tierKills = new ArrayList<>(
                (entry.containsKey("critter") ? critterBrackets : brackets).get((int) entry.get("bracket")));
        tierKills.removeIf(kills -> kills > cap);
        return new BestiaryFamily(categoryId + "_" + name.toUpperCase(Locale.ROOT).replaceAll("[^A-Z0-9]+", "_"),
                categoryName, name, (String) entry.getOrDefault("color", "<a>"), icon(entry), tierKills,
                (String) entry.get("description"), (List<String>) entry.getOrDefault("mobs", List.of()), pest);
    }

    private static GUIMaterial icon(Map<String, Object> entry) {
        return entry.containsKey("texture") ? new GUIMaterial((String) entry.get("texture"))
                : new GUIMaterial(Material.fromKey((String) entry.get("material")));
    }

    private static List<Map<String, Object>> entries(Map<String, Object> entry, String key) {
        return (List<Map<String, Object>>) entry.getOrDefault(key, List.of());
    }
}
