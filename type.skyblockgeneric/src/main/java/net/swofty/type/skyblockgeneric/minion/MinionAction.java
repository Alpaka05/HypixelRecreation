package net.swofty.type.skyblockgeneric.minion;

import lombok.Getter;
import lombok.NonNull;
import lombok.Setter;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.instance.Instance;
import net.minestom.server.instance.block.Block;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.components.MinionFuelComponent;
import net.swofty.type.skyblockgeneric.item.components.MinionShippingComponent;
import net.swofty.type.skyblockgeneric.item.components.SellableComponent;
import net.swofty.type.skyblockgeneric.item.crafting.FurnaceRecipeRegistry;
import net.swofty.type.skyblockgeneric.loottable.SkyBlockLootTable;
import net.swofty.type.skyblockgeneric.minion.extension.MinionExtensionData;
import net.swofty.type.skyblockgeneric.minion.extension.extensions.MinionShippingExtension;
import org.jetbrains.annotations.Nullable;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

public abstract class MinionAction {
    private static final double DIAMOND_SPREADING_CHANCE = 0.1;

    /** One block or mob the minion turns to, and what happens once it faces it. */
    public record Work(Pos target, Runnable task) {
    }

    /** The next thing missing from the minion's field, or null once the field is complete. */
    protected abstract @Nullable Work findPlacement(IslandMinionData.IslandMinion minion, Instance island);

    protected abstract @NonNull Work findHarvest(IslandMinionData.IslandMinion minion, Instance island);

    public abstract @NonNull Map<ItemType, Integer> rollDrops();

    /** What the minion harvests at that time while it burns the fuel. */
    public @NonNull Map<ItemType, Integer> rollDrops(IslandMinionData.IslandMinion minion, @Nullable ItemType activeFuel, long time) {
        return rollDrops();
    }

    /** Whether the time offline may repeat a sample of harvests instead of rolling each one. */
    public boolean canBeSampled() {
        return true;
    }

    /** The block the ideal layout menu shows at this offset from the minion, air if the minion fills it itself. */
    public @NonNull Block getIdealBlock(int offsetX, int offsetZ) {
        return Block.AIR;
    }

    /** Completes one missing part of the field at once, returns false if nothing is missing. */
    public boolean fillGap(IslandMinionData.IslandMinion minion, Instance island) {
        Work placement = findPlacement(minion, island);
        if (placement == null) return false;
        placement.task().run();
        return true;
    }

    public @NonNull List<SkyBlockItem> onAction(MinionActionEvent event, IslandMinionData.IslandMinion minion, Instance island) {
        Work placement = findPlacement(minion, island);
        if (placement != null) {
            event.setToLook(placement.target());
            event.setAction(() -> {
                minion.getMinionEntity().placeAnimation();
                placement.task().run();
            });
            return List.of();
        }

        Work harvest = findHarvest(minion, island);
        event.setToLook(harvest.target());
        event.setAction(() -> {
            minion.getMinionEntity().swingAnimation();
            harvest.task().run();
        });
        return toItems(rollDrops(minion, minion.getFuelExtension().getItemTypePassedIn(), System.currentTimeMillis()));
    }

    @Getter
    @Setter
    public static class MinionActionEvent {
        private Pos toLook;
        private Runnable action;
    }

    protected static Map<ItemType, Integer> roll(@Nullable SkyBlockLootTable table) {
        Map<ItemType, Integer> drops = new EnumMap<>(ItemType.class);
        if (table != null) {
            table.roll(null, null).forEach(record -> drops.merge(record.getItemType(), record.getAmount(), Integer::sum));
        }
        return drops;
    }

    public static List<SkyBlockItem> toItems(Map<ItemType, Integer> drops) {
        return drops.entrySet().stream().map(drop -> new SkyBlockItem(drop.getKey(), drop.getValue())).toList();
    }

    public static void onMinionIteration(IslandMinionData.IslandMinion islandMinion,
                                         SkyBlockMinion minion,
                                         List<SkyBlockItem> items) {
        onMinionIteration(islandMinion, items, islandMinion.getFuelExtension().getItemTypePassedIn());
    }

    public static void onMinionIteration(IslandMinionData.IslandMinion islandMinion,
                                         List<SkyBlockItem> items,
                                         @Nullable ItemType activeFuel) {
        MinionExtensionData extensionData = islandMinion.getExtensionData();
        double outputMultiplier = activeFuel == null ? 1.0
                : new SkyBlockItem(activeFuel).getComponent(MinionFuelComponent.class).getOutputMultiplier();

        int harvested = 0;
        for (SkyBlockItem item : items) {
            if (extensionData.hasMinionUpgrade(ItemType.AUTO_SMELTER)) {
                item = FurnaceRecipeRegistry.smelt(item).orElse(item);
            }
            if (outputMultiplier > 1.0) {
                item.setAmount((int) Math.floor(item.getAmount() * outputMultiplier));
            }
            harvested += item.getAmount();
            store(islandMinion, item);
        }

        if (extensionData.hasMinionUpgrade(ItemType.DIAMOND_SPREADING)) {
            int diamonds = rollDiamonds(harvested);
            if (diamonds > 0) store(islandMinion, new SkyBlockItem(ItemType.DIAMOND, diamonds));
        }

        MinionCompactor.compact(islandMinion);
    }

    private static int rollDiamonds(int harvested) {
        int diamonds = 0;
        for (int i = 0; i < harvested; i++) {
            if (ThreadLocalRandom.current().nextDouble() < DIAMOND_SPREADING_CHANCE) diamonds++;
        }
        return diamonds;
    }

    private static void store(IslandMinionData.IslandMinion islandMinion, SkyBlockItem item) {
        int overflow = islandMinion.addItem(item);
        if (overflow == 0 || !item.hasComponent(SellableComponent.class)) return;

        MinionShippingExtension shippingExtension = (MinionShippingExtension)
                islandMinion.getExtensionData().getOfType(MinionShippingExtension.class);
        if (shippingExtension.getItemTypePassedIn() == null) return;

        double percentage = new SkyBlockItem(shippingExtension.getItemTypePassedIn())
                .getComponent(MinionShippingComponent.class).getPercentageOfOriginalPrice();
        double sellValue = item.getComponent(SellableComponent.class).getSellValue();
        shippingExtension.addCoins(sellValue * overflow * (percentage / 100), overflow);
    }
}
