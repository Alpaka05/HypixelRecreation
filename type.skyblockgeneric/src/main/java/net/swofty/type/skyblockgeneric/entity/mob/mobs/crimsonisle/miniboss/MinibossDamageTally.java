package net.swofty.type.skyblockgeneric.entity.mob.mobs.crimsonisle.miniboss;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** Damage each player dealt to a miniboss, for the kill summary and the loot requirement. */
public final class MinibossDamageTally {
    public static final double LOOT_REQUIREMENT = 250_000;

    private final Map<UUID, Double> damage = new ConcurrentHashMap<>();

    public void add(UUID player, double amount) {
        if (amount > 0) damage.merge(player, amount, Double::sum);
    }

    public double of(UUID player) {
        return damage.getOrDefault(player, 0D);
    }

    public double total() {
        return damage.values().stream().mapToDouble(Double::doubleValue).sum();
    }

    public boolean qualifiesForLoot(UUID player) {
        return of(player) >= LOOT_REQUIREMENT;
    }

    public List<Entry> ranking() {
        return damage.entrySet().stream()
                .map(entry -> new Entry(entry.getKey(), entry.getValue()))
                .sorted(Comparator.comparingDouble(Entry::damage).reversed())
                .toList();
    }

    public record Entry(UUID player, double damage) {
    }
}
