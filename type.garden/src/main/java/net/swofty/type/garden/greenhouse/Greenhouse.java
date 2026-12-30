package net.swofty.type.garden.greenhouse;

import lombok.RequiredArgsConstructor;
import net.swofty.type.skyblockgeneric.garden.GardenData.GreenhousePlant;
import net.swofty.type.skyblockgeneric.garden.GardenData.GreenhousePlot;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.random.RandomGenerator;

/** The rules of one Greenhouse. Slots are numbered row by row, a large plant is stored at its north-western slot. */
@RequiredArgsConstructor
public final class Greenhouse {
    public static final int WIDTH = 10;
    public static final double MAXIMUM_WATER = 100;
    static final String DEFAULT_SOIL = "FARMLAND";
    static final String DEAD_PLANT = "DEAD_PLANT";
    private static final String TURTLELLINI = "TURTLELLINI";
    private static final String BLASTBERRY = "BLASTBERRY";
    private static final String SHELLFRUIT = "SHELLFRUIT";
    private static final int EXPLOSIONS_FOR_SHELLFRUIT = 2;
    private static final double MINIMUM_DRAIN = 2;
    private static final double MAXIMUM_DRAIN = 3;

    private final GreenhousePlot plot;
    private final Map<String, GreenhouseCrop> crops;

    public static int slot(int x, int z) {
        return z * WIDTH + x;
    }

    static List<Integer> startingSlots(int amount) {
        int side = (int) Math.sqrt(amount);
        int first = (WIDTH - side) / 2;
        List<Integer> slots = new ArrayList<>();
        for (int z = first; z < first + side; z++) {
            for (int x = first; x < first + side; x++) slots.add(slot(x, z));
        }
        return slots;
    }

    static boolean isAdjacent(Set<Integer> unlocked, int slot) {
        int x = slot % WIDTH;
        int z = slot / WIDTH;
        return x > 0 && unlocked.contains(slot - 1) || x < WIDTH - 1 && unlocked.contains(slot + 1)
                || z > 0 && unlocked.contains(slot - WIDTH) || z < WIDTH - 1 && unlocked.contains(slot + WIDTH);
    }

    public String soil(int slot) {
        return plot.getSoils().getOrDefault(slot, DEFAULT_SOIL);
    }

    /** @return the slot the plant covering this one is stored at */
    public @Nullable Integer anchor(int slot) {
        return occupied().get(slot);
    }

    public @Nullable GreenhouseCrop crop(GreenhousePlant plant) {
        return crops.get(plant.getId());
    }

    public boolean isRipe(GreenhousePlant plant) {
        GreenhouseCrop crop = crop(plant);
        return crop != null && plant.getStage() >= crop.stages();
    }

    private Map<Integer, Integer> occupied() {
        Map<Integer, Integer> occupied = new HashMap<>();
        plot.getPlants().forEach((anchor, plant) -> {
            GreenhouseCrop crop = crop(plant);
            covered(anchor, crop == null ? 1 : crop.size()).forEach(slot -> occupied.put(slot, anchor));
        });
        return occupied;
    }

    /** The slots of a plant, empty if it does not fit into the Greenhouse there. */
    public static List<Integer> covered(int anchor, int size) {
        int x = anchor % WIDTH;
        int z = anchor / WIDTH;
        if (x + size > WIDTH || z + size > WIDTH) return List.of();
        List<Integer> slots = new ArrayList<>();
        for (int dz = 0; dz < size; dz++) {
            for (int dx = 0; dx < size; dx++) slots.add(slot(x + dx, z + dz));
        }
        return slots;
    }

    private static List<Integer> around(int anchor, int size) {
        int x = anchor % WIDTH;
        int z = anchor / WIDTH;
        List<Integer> slots = new ArrayList<>();
        for (int nz = Math.max(0, z - 1); nz <= Math.min(WIDTH - 1, z + size); nz++) {
            for (int nx = Math.max(0, x - 1); nx <= Math.min(WIDTH - 1, x + size); nx++) {
                boolean inside = nx >= x && nx < x + size && nz >= z && nz < z + size;
                if (!inside) slots.add(slot(nx, nz));
            }
        }
        return slots;
    }

    public boolean canPlant(GreenhouseCrop crop, int anchor) {
        return fits(crop, anchor, occupied());
    }

    private boolean fits(GreenhouseCrop crop, int anchor, Map<Integer, Integer> occupied) {
        List<Integer> covered = covered(anchor, crop.size());
        return !covered.isEmpty() && covered.stream().allMatch(slot -> plot.getSlots().contains(slot) && !occupied.containsKey(slot)
                && (crop.surface() == null || crop.surface().equals(soil(slot))));
    }

    public void plant(GreenhouseCrop crop, int anchor, long now) {
        GreenhousePlant plant = new GreenhousePlant();
        plant.setId(crop.id());
        plant.setPlaced(true);
        if (crop.mutation()) plant.setStage(crop.stages());
        if (plant.getStage() >= crop.stages()) plant.setRipeAt(now);
        plot.getPlants().put(anchor, plant);
    }

    /** What the surrounding plants do to a plant. Effect Spread also hands on what reaches the plant that has it. */
    public Set<GreenhouseEffect> effects(int anchor, int size) {
        Map<Integer, Integer> occupied = occupied();
        Set<GreenhouseEffect> effects = EnumSet.noneOf(GreenhouseEffect.class);
        for (int neighbor : neighbors(anchor, size, occupied)) {
            GreenhouseCrop crop = crop(plot.getPlants().get(neighbor));
            if (crop == null) continue;
            effects.addAll(crop.effects());
            if (!crop.effects().contains(GreenhouseEffect.EFFECT_SPREAD)) continue;
            for (int source : neighbors(neighbor, crop.size(), occupied)) {
                GreenhouseCrop sourceCrop = crop(plot.getPlants().get(source));
                if (source != anchor && sourceCrop != null) effects.addAll(GreenhouseEffect.withoutNegative(sourceCrop.effects()));
            }
        }
        return effects.contains(GreenhouseEffect.IMMUNITY) ? GreenhouseEffect.withoutNegative(effects) : effects;
    }

    private static List<Integer> neighbors(int anchor, int size, Map<Integer, Integer> occupied) {
        return around(anchor, size).stream().map(occupied::get).filter(java.util.Objects::nonNull).distinct().toList();
    }

    /** One growth cycle: everything with water grows, old plants die and new mutations appear. */
    public void grow(long now, long decayMillis, double mutationMultiplier, RandomGenerator random) {
        for (Map.Entry<Integer, GreenhousePlant> entry : List.copyOf(plot.getPlants().entrySet())) {
            GreenhousePlant plant = entry.getValue();
            GreenhouseCrop crop = crop(plant);
            if (crop == null || crop.isIngredient()) continue;
            if (isRipe(plant)) {
                if (now - plant.getRipeAt() >= decayMillis) decay(entry.getKey());
                continue;
            }
            if (crop.needsWater()) {
                if (plant.getWater() <= 0) continue;
                double drain = random.nextDouble(MINIMUM_DRAIN, MAXIMUM_DRAIN)
                        / GreenhouseEffect.waterRetention(effects(entry.getKey(), crop.size()));
                plant.setWater(Math.max(0, plant.getWater() - drain));
            }
            plant.setStage(plant.getStage() + 1);
            if (isRipe(plant)) plant.setRipeAt(now);
        }
        spreadMutations(now, mutationMultiplier, random);
    }

    private void decay(int anchor) {
        GreenhousePlant dead = new GreenhousePlant();
        dead.setId(DEAD_PLANT);
        plot.getPlants().put(anchor, dead);
    }

    private void spreadMutations(long now, double multiplier, RandomGenerator random) {
        List<GreenhouseCrop> mutations = crops.values().stream().filter(GreenhouseCrop::mutation)
                .sorted(Comparator.comparing((GreenhouseCrop crop) -> crop.condition() != GreenhouseCrop.Condition.ALL_POSITIVE_EFFECTS)
                        .thenComparing(GreenhouseCrop::rarity, Comparator.reverseOrder()).thenComparing(GreenhouseCrop::id)).toList();
        Map<Integer, Integer> before = occupied();
        for (GreenhouseCrop mutation : mutations) {
            for (int anchor = 0; anchor < WIDTH * WIDTH; anchor++) {
                if (!fits(mutation, anchor, occupied()) || !isSpreading(mutation, anchor, before)) continue;
                if (random.nextDouble() < mutation.chance() * multiplier) appear(mutation, anchor, now);
            }
        }
    }

    /** Only plants that stood there before the cycle count, so nothing builds on a mutation of the same cycle. */
    private boolean isSpreading(GreenhouseCrop mutation, int anchor, Map<Integer, Integer> occupied) {
        if (mutation.condition() != null) {
            return switch (mutation.condition()) {
                case ALONE -> around(anchor, mutation.size()).stream().noneMatch(occupied()::containsKey);
                case ALL_POSITIVE_EFFECTS -> GreenhouseEffect.coversAllPositive(effects(anchor, mutation.size()));
                case EXPLOSION, UNAVAILABLE -> false;
            };
        }
        Map<String, Integer> surrounding = new HashMap<>();
        for (int slot : around(anchor, mutation.size())) {
            Integer neighbor = occupied.get(slot);
            GreenhousePlant plant = neighbor == null ? null : plot.getPlants().get(neighbor);
            if (plant != null) surrounding.merge(plant.getId(), 1, Integer::sum);
        }
        return mutation.spread().entrySet().stream()
                .allMatch(needed -> surrounding.getOrDefault(needed.getKey(), 0) >= needed.getValue());
    }

    private void appear(GreenhouseCrop mutation, int anchor, long now) {
        GreenhousePlant plant = new GreenhousePlant();
        plant.setId(mutation.id());
        if (mutation.stages() == 0) plant.setRipeAt(now);
        plot.getPlants().put(anchor, plant);
    }

    /** Removes the plant. A harvested Blastberry explodes, which cracks the Turtlellinis around it. */
    public void remove(int anchor, long now) {
        GreenhousePlant removed = plot.getPlants().get(anchor);
        List<Integer> neighbors = neighbors(anchor, 1, occupied());
        plot.getPlants().remove(anchor);
        if (!BLASTBERRY.equals(removed.getId()) || removed.isPlaced() || !isRipe(removed)) return;
        for (int neighbor : neighbors) {
            GreenhousePlant plant = plot.getPlants().get(neighbor);
            if (!TURTLELLINI.equals(plant.getId())) continue;
            plant.setExplosions(plant.getExplosions() + 1);
            if (plant.getExplosions() >= EXPLOSIONS_FOR_SHELLFRUIT) appear(crops.get(SHELLFRUIT), neighbor, now);
        }
    }
}
