package net.swofty.type.garden.greenhouse;

import net.swofty.commons.skyblock.item.Rarity;
import net.swofty.type.garden.config.GardenConfigRegistry;
import net.swofty.type.skyblockgeneric.garden.GardenData;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;

public class GardenGreenhouseService {
    private static final Set<String> INGREDIENTS = Set.of(Greenhouse.DEAD_PLANT, "FERMENTO", "FIRE");

    private Map<String, Object> greenhouse = Map.of();
    private final Map<String, GreenhouseCrop> crops = new LinkedHashMap<>();
    private final Map<String, Double> vineChances = new HashMap<>();
    private final Map<Integer, Integer> greenhouseUnlockCosts = new HashMap<>();
    private List<Map<String, Object>> dnaMilestones = List.of();

    public void reload() {
        greenhouse = GardenConfigRegistry.getConfig("greenhouse.yml");
        dnaMilestones = GardenConfigRegistry.getMapList(greenhouse, "dna_milestones");

        crops.clear();
        INGREDIENTS.forEach(id -> crops.put(id, GreenhouseCrop.ingredient(id)));
        GardenConfigRegistry.getMapList(greenhouse, "crops").forEach(this::loadBaseCrop);
        loadMutations(GardenConfigRegistry.getConfig("mutations.yml"));

        vineChances.clear();
        GardenConfigRegistry.getSection(greenhouse, "ethereal_vine_chances")
            .forEach((key, value) -> vineChances.put(key, Double.parseDouble(String.valueOf(value))));

        greenhouseUnlockCosts.clear();
        for (Map<String, Object> unlock : GardenConfigRegistry.getMapList(greenhouse, "greenhouse_unlock_costs")) {
            greenhouseUnlockCosts.put(
                GardenConfigRegistry.getInt(unlock, "greenhouse", 1),
                GardenConfigRegistry.getInt(unlock, "ethereal_vines", 0)
            );
        }
    }

    private void loadBaseCrop(Map<String, Object> entry) {
        String id = GardenConfigRegistry.getString(entry, "id", "");
        crops.put(id, new GreenhouseCrop(id, net.swofty.commons.StringUtility.toNormalCase(id), Rarity.COMMON, false, 1,
            GardenConfigRegistry.getInt(entry, "growth_cycles", 8), GardenConfigRegistry.getString(entry, "surface", Greenhouse.DEFAULT_SOIL),
            true, Map.of(), null, 0, amounts(entry, "base_yield"), effects(entry), 0, 0, 0));
    }

    private void loadMutations(Map<String, Object> config) {
        double defaultChance = GardenConfigRegistry.getDouble(config, "mutation_chance", 0);
        Map<String, Object> firstCopper = GardenConfigRegistry.getSection(config, "first_analysis_copper");
        for (Map<String, Object> entry : GardenConfigRegistry.getMapList(config, "mutations")) {
            String id = GardenConfigRegistry.getString(entry, "id", "");
            String rarity = GardenConfigRegistry.getString(entry, "rarity", "COMMON");
            String condition = GardenConfigRegistry.getString(entry, "condition", "");
            crops.put(id, new GreenhouseCrop(id, GardenConfigRegistry.getString(entry, "display_name", id), Rarity.valueOf(rarity), true,
                GardenConfigRegistry.getInt(entry, "size", 1), GardenConfigRegistry.getInt(entry, "stages", 0),
                GardenConfigRegistry.getString(entry, "surface", Greenhouse.DEFAULT_SOIL), GardenConfigRegistry.getBoolean(entry, "water", false),
                amounts(entry, "spread"), condition.isEmpty() ? null : GreenhouseCrop.Condition.valueOf(condition),
                GardenConfigRegistry.getDouble(entry, "chance", defaultChance), amounts(entry, "drops"), effects(entry),
                GardenConfigRegistry.getLong(entry, "analysis_coins", 0), GardenConfigRegistry.getInt(entry, "analysis_copper", 0),
                GardenConfigRegistry.getInt(entry, "first_analysis_copper", GardenConfigRegistry.getInt(firstCopper, rarity, 0))));
        }
    }

    private static Map<String, Integer> amounts(Map<String, Object> entry, String key) {
        Map<String, Integer> amounts = new LinkedHashMap<>();
        GardenConfigRegistry.getSection(entry, key).forEach((id, amount) -> amounts.put(id, ((Number) amount).intValue()));
        return amounts;
    }

    private static Set<GreenhouseEffect> effects(Map<String, Object> entry) {
        Set<GreenhouseEffect> effects = EnumSet.noneOf(GreenhouseEffect.class);
        GardenConfigRegistry.getList(entry, "effects").forEach(effect -> effects.add(GreenhouseEffect.valueOf(String.valueOf(effect))));
        return effects;
    }

    public Map<String, GreenhouseCrop> getCrops() {
        return crops;
    }

    public @Nullable GreenhouseCrop getCrop(String id) {
        return crops.get(id);
    }

    public List<GreenhouseCrop> getMutations() {
        return crops.values().stream().filter(GreenhouseCrop::mutation).toList();
    }

    public int getUnlockCostForGreenhouse(int greenhouseIndex) {
        return greenhouseUnlockCosts.getOrDefault(greenhouseIndex, 0);
    }

    public int getMaxGreenhouses() {
        return greenhouseUnlockCosts.keySet().stream().mapToInt(Integer::intValue).max().orElse(1);
    }

    public double getVineChance(Rarity rarity) {
        return vineChances.getOrDefault(rarity.name(), 0D);
    }

    public List<Map<String, Object>> getDnaMilestones() {
        return dnaMilestones;
    }

    public int getStartingSlots() {
        return GardenConfigRegistry.getInt(greenhouse, "starting_slots", 16);
    }

    public long getDecayMillis() {
        return TimeUnit.HOURS.toMillis(GardenConfigRegistry.getLong(greenhouse, "decay_hours", 72));
    }

    /** Different base crops anywhere in the Greenhouses raise the yield and the growth speed. */
    public double getUniqueCropBonus(GardenData.GardenGreenhouseData data) {
        Map<String, Object> bonus = GardenConfigRegistry.getSection(greenhouse, "unique_crop_bonus");
        long unique = data.getGreenhouses().stream().flatMap(plot -> plot.getPlants().values().stream())
            .map(plant -> crops.get(plant.getId())).filter(crop -> crop != null && !crop.mutation() && !crop.isIngredient())
            .distinct().count();
        return Math.min(unique, GardenConfigRegistry.getInt(bonus, "maximum_crops", 10))
            * GardenConfigRegistry.getDouble(bonus, "per_crop_percent", 0) / 100;
    }

    public long getCycleMillis(GardenData.GardenGreenhouseData data) {
        long cycle = TimeUnit.HOURS.toMillis(GardenConfigRegistry.getLong(greenhouse, "growth_cycle_hours", 4));
        return Math.round(cycle / (1 + getUniqueCropBonus(data)));
    }
}
