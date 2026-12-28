package net.swofty.type.garden.pest;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.swofty.type.garden.config.GardenConfigRegistry;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.random.RandomGenerator;

/** Rolls the configured drops of a pest. Of an exclusive group at most one entry drops. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
final class PestDrops {
    private static final double FORTUNE_PER_RARE_DOUBLING = 600;

    record Drop(String item, int amount, boolean rare) {
    }

    static List<Drop> roll(Map<String, Object> config, String pestId, double fortune, RandomGenerator random) {
        Map<String, Object> pest = GardenConfigRegistry.getMapList(config, "drops").stream()
                .filter(entry -> GardenConfigRegistry.getString(entry, "pest", "").equals(pestId))
                .findFirst().orElse(Map.of());
        String universal = pestId.equals("FIELD_MOUSE") ? "field_mouse" : "regular";

        List<Drop> drops = new ArrayList<>(roll(GardenConfigRegistry.getMapList(pest, "guaranteed"), fortune, 1, false, random));
        drops.addAll(roll(GardenConfigRegistry.getMapList(GardenConfigRegistry.getSection(config, "universal_drops"), universal),
                0, 1, false, random));
        drops.addAll(roll(GardenConfigRegistry.getMapList(pest, "rare"), 0, 1 + fortune / FORTUNE_PER_RARE_DOUBLING, true, random));
        return drops;
    }

    private static List<Drop> roll(List<Map<String, Object>> entries, double fortune, double chanceMultiplier, boolean rare,
                                   RandomGenerator random) {
        Map<String, Double> groupTotals = new HashMap<>();
        for (Map<String, Object> entry : entries) {
            groupTotals.merge(group(entry), chance(entry) * chanceMultiplier, Double::sum);
        }
        Map<String, Double> groupRolls = new HashMap<>();
        List<Drop> drops = new ArrayList<>();
        for (Map<String, Object> entry : entries) {
            double chance = chance(entry) * chanceMultiplier;
            String group = group(entry);
            double roll = group.isEmpty() ? random.nextDouble()
                    : groupRolls.computeIfAbsent(group, _ -> random.nextDouble(Math.max(1, groupTotals.get(group))));
            if (!group.isEmpty()) groupRolls.put(group, roll < 0 ? roll : roll - chance);
            if (roll < 0 || roll >= chance) continue;

            double scaling = GardenConfigRegistry.getDouble(entry, "scaling_per_fortune", 0);
            int amount = GardenConfigRegistry.getInt(entry, "amount", 1) + (scaling > 0 ? (int) (fortune / scaling) : 0);
            drops.add(new Drop(GardenConfigRegistry.getString(entry, "item", ""), amount, rare));
        }
        return drops;
    }

    private static double chance(Map<String, Object> entry) {
        return GardenConfigRegistry.getDouble(entry, "chance", 1);
    }

    private static String group(Map<String, Object> entry) {
        return GardenConfigRegistry.getString(entry, "exclusive_group", "");
    }
}
