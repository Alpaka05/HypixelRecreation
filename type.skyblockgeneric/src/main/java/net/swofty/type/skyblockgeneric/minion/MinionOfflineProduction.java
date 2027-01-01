package net.swofty.type.skyblockgeneric.minion;

import java.util.Arrays;
import net.swofty.type.skyblockgeneric.beacon.IslandBeacon;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.instance.Instance;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.generic.utility.MathUtility;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.components.MinionFuelComponent;
import net.swofty.type.skyblockgeneric.minion.extension.extensions.MinionFuelExtension;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

/** Catches a minion up on the time its island was not loaded, at the rate it works at while loaded. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class MinionOfflineProduction {
    /** A minion collects on every second action, the one in between restores its field. */
    private static final int ACTIONS_PER_HARVEST = 2;
    private static final int SAMPLED_HARVESTS = 1000;
    private static final int ITEMS_PER_BATCH = 64;

    public static void simulate(IslandMinionData.IslandMinion minion, Instance island, long from, long to) {
        if (to <= from) return;
        loadField(minion, island);

        SkyBlockMinion type = minion.getMinion().asSkyBlockMinion();
        if (!type.getExpectations().stream().allMatch(expectation -> expectation.meetsExpectation(island, minion))) return;

        MinionAction action = type.getAction();
        MinionFuelExtension fuel = minion.getFuelExtension();
        ItemType fuelType = fuel.getItemTypePassedIn();
        long fuelEnd = Math.clamp(fuel.getExpiry(), from, to);

        IslandBeacon beacon = minion.getBeacon();
        long[] changes = {from, fuelEnd, Math.clamp(beacon.scorchedUntil(), from, to), Math.clamp(beacon.poweredUntil(), from, to), to};
        Arrays.sort(changes);
        for (int i = 1; i < changes.length; i++) {
            work(minion, island, action, changes[i - 1], changes[i], changes[i - 1] < fuelEnd ? fuelType : null);
        }
        BerberisInjector.produceOffline(minion, to - from);
        fuel.refresh(to);
        minion.collectCeramics();
    }

    private static void work(IslandMinionData.IslandMinion minion, Instance island, MinionAction action,
                             long from, long to, @Nullable ItemType fuel) {
        if (to <= from) return;
        long duration = to - from;
        List<Map<ItemType, Integer>> samples = new ArrayList<>();
        for (int i = 0; i < SAMPLED_HARVESTS; i++) samples.add(action.rollDrops(minion, fuel, from));

        ItemType speedFuel = fuel == ItemType.SOLAR_PANEL ? null : fuel;
        long actions = duration / minion.getMillisBetweenActions(minion.getSpeedPercentage(speedFuel, from));
        while (actions > 0 && action.fillGap(minion, island)) actions--;

        double itemsPerHarvest = samples.stream().flatMap(drops -> drops.values().stream())
                .mapToInt(Integer::intValue).sum() / (double) samples.size();
        double outputMultiplier = fuel == null ? 1
                : new SkyBlockItem(fuel).getComponent(MinionFuelComponent.class).getOutputMultiplier();
        int batchSize = Math.max(1, (int) (ITEMS_PER_BATCH / Math.max(1, itemsPerHarvest * outputMultiplier)));

        long harvests = actions / ACTIONS_PER_HARVEST;
        long rolled = 0;
        long millisPerHarvest = duration / Math.max(1, harvests);
        while (harvests > 0) {
            if (minion.isStorageFull()) {
                if (minion.getExtensionData().getAutomatedShipping() != null) {
                    collect(minion, scale(samples, harvests), fuel);
                }
                return;
            }

            Map<ItemType, Integer> drops = new EnumMap<>(ItemType.class);
            int batch = (int) Math.min(batchSize, harvests);
            for (int i = 0; i < batch; i++) {
                Map<ItemType, Integer> harvest = action.canBeSampled() ? MathUtility.getRandomElement(samples)
                        : action.rollDrops(minion, fuel, from + rolled++ * millisPerHarvest);
                harvest.forEach((item, amount) -> drops.merge(item, amount, Integer::sum));
            }
            collect(minion, drops, fuel);
            harvests -= batch;
        }
    }

    private static void collect(IslandMinionData.IslandMinion minion, Map<ItemType, Integer> drops, @Nullable ItemType fuel) {
        MinionAction.onMinionIteration(minion, MinionAction.toItems(drops), fuel);
    }

    private static Map<ItemType, Integer> scale(List<Map<ItemType, Integer>> samples, long harvests) {
        Map<ItemType, Integer> total = new EnumMap<>(ItemType.class);
        samples.forEach(drops -> drops.forEach((item, amount) -> total.merge(item, amount, Integer::sum)));
        total.replaceAll((item, amount) -> (int) Math.min(Integer.MAX_VALUE / 64, amount * harvests / samples.size()));
        total.values().removeIf(amount -> amount == 0);
        return total;
    }

    private static void loadField(IslandMinionData.IslandMinion minion, Instance island) {
        int range = 3 + minion.getBonusRange();
        Pos corner = minion.getPosition().sub(range, 0, range);
        Pos opposite = minion.getPosition().add(range, 0, range);
        List<CompletableFuture<?>> chunks = new ArrayList<>();
        for (int x = corner.chunkX(); x <= opposite.chunkX(); x++) {
            for (int z = corner.chunkZ(); z <= opposite.chunkZ(); z++) {
                chunks.add(island.loadChunk(x, z));
            }
        }
        chunks.forEach(CompletableFuture::join);
    }
}
