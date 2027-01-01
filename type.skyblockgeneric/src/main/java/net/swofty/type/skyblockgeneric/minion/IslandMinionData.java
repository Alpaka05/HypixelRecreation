package net.swofty.type.skyblockgeneric.minion;

import net.swofty.type.skyblockgeneric.beacon.IslandBeacon;
import lombok.AccessLevel;
import net.swofty.type.skyblockgeneric.item.components.InfernoFuelComponent;
import lombok.Getter;
import lombok.Setter;
import net.minestom.server.coordinate.Point;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.instance.SharedInstance;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.item.UnderstandableSkyBlockItem;
import net.swofty.commons.skyblock.item.attribute.attributes.ItemAttributeMinionData;
import net.swofty.type.generic.event.HypixelEventHandler;
import net.swofty.type.skyblockgeneric.commands.MinionGenerationCommand;
import net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointCollection;
import net.swofty.type.skyblockgeneric.entity.MinionEntityImpl;
import net.swofty.type.skyblockgeneric.event.custom.CollectionUpdateEvent;
import net.swofty.type.skyblockgeneric.item.ItemQuantifiable;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.components.MinionFuelComponent;
import net.swofty.type.skyblockgeneric.item.components.MinionUpgradeComponent;
import net.swofty.type.skyblockgeneric.minion.extension.MinionExtensionData;
import net.swofty.type.skyblockgeneric.minion.extension.MinionExtensions;
import net.swofty.type.skyblockgeneric.minion.extension.extensions.MinionFuelExtension;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.user.island.SkyBlockIsland;
import org.jetbrains.annotations.Nullable;
import org.tinylog.Logger;

import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;

@Getter
public class IslandMinionData {
    private final SkyBlockIsland island;
    private final List<IslandMinion> minions = new CopyOnWriteArrayList<>();
    @Setter
    private volatile IslandBeacon beacon = IslandBeacon.NONE;

    public IslandMinionData(SkyBlockIsland island) {
        this.island = island;
    }

    public IslandMinion initializeMinion(
            Pos position, MinionRegistry minion, ItemAttributeMinionData.MinionData previousData, boolean mithrilInfusion) {
        IslandMinion islandMinion = new IslandMinion(
                UUID.randomUUID(), position, minion,
                previousData.tier(), new ArrayList<>(),
                previousData.generatedResources(),
                System.currentTimeMillis(), null,
                new MinionHandler.InternalMinionTags(),
                new MinionExtensionData(),
                mithrilInfusion);
        islandMinion.siblings = this;
        minions.add(islandMinion);
        return islandMinion;
    }

    private int getInfernoMinionCount() {
        return (int) minions.stream().filter(minion -> minion.getMinion() == MinionRegistry.INFERNO).count();
    }

    public void spawn(IslandMinion minion) {
        minion.spawnMinion(getIsland().getSharedInstance().join());
    }

    public @Nullable IslandMinion getByStorage(Point position) {
        return minions.stream()
                .filter(minion -> minion.getStorage() != null && minion.getStorage().position().sameBlock(position))
                .findFirst().orElse(null);
    }

    public @Nullable IslandMinion getAt(Point position) {
        return minions.stream().filter(minion -> minion.getPosition().sameBlock(position)).findFirst().orElse(null);
    }

    public record Storage(MinionStorage type, Pos position) {
    }

    @Getter
    public static class IslandMinion {
        private static final int STACK_SIZE = 64;
        private static final int RISING_CELSIUS_PERCENTAGE = 18;
        private static final int RISING_CELSIUS_MAXIMUM = 180;

        private final UUID minionUUID;
        private final Pos position;
        private final MinionRegistry minion;
        private volatile int tier;
        private final List<ItemQuantifiable> itemsInMinion = new ArrayList<>();
        private int generatedItems;
        @Setter
        private long lastAction;
        @Setter
        private MinionEntityImpl minionEntity;
        private final MinionHandler.InternalMinionTags internalMinionTags;
        private final MinionExtensionData extensionData;
        private final boolean mithrilInfusion;
        @Setter
        private volatile @Nullable Storage storage;
        @Setter
        private volatile long eyedropsUntil;
        @Setter
        private volatile long nextBerberis;
        @Getter(AccessLevel.NONE)
        private @Nullable IslandMinionData siblings;

        public IslandMinion(UUID minionUUID, Pos position, MinionRegistry minion, int tier,
                            List<ItemQuantifiable> itemsInMinion, int generatedItems, long lastAction,
                            @Nullable MinionEntityImpl minionEntity, MinionHandler.InternalMinionTags internalMinionTags,
                            MinionExtensionData extensionData, boolean mithrilInfusion) {
            this.minionUUID = minionUUID;
            this.position = position;
            this.minion = minion;
            this.tier = tier;
            this.generatedItems = generatedItems;
            this.lastAction = lastAction;
            this.minionEntity = minionEntity;
            this.internalMinionTags = internalMinionTags;
            this.extensionData = extensionData;
            this.mithrilInfusion = mithrilInfusion;
            setItemsInMinion(itemsInMinion);
        }

        public void spawnMinion(SharedInstance instance) {
            minionEntity = new MinionEntityImpl(this, minion.asSkyBlockMinion());
            minionEntity.setInstance(instance, position.add(0.5, 0, 0.5));
        }

        public void removeMinion() {
            internalMinionTags.onMinionDespawn(this);
            minionEntity.remove();
        }

        public SkyBlockMinion.MinionTier getMinionTier() {
            return minion.asSkyBlockMinion().getTiers().get(tier - 1);
        }

        public int getOwnSlots() {
            return getMinionTier().getSlots();
        }

        public int getSlots() {
            Storage chest = storage;
            return getOwnSlots() + (chest == null ? 0 : chest.type().getSlots());
        }

        public synchronized boolean isStorageFull() {
            return itemsInMinion.size() >= getSlots()
                    && itemsInMinion.stream().allMatch(stack -> stack.getAmount() >= STACK_SIZE);
        }

        public synchronized List<ItemQuantifiable> getItemsInMinion() {
            return itemsInMinion.stream().map(ItemQuantifiable::clone).toList();
        }

        public final synchronized void setItemsInMinion(List<ItemQuantifiable> items) {
            itemsInMinion.clear();
            items.forEach(item -> addStacks(item.getItem(), item.getAmount()));
        }

        public synchronized List<ItemQuantifiable> takeAllItems() {
            List<ItemQuantifiable> taken = List.copyOf(itemsInMinion);
            itemsInMinion.clear();
            return taken;
        }

        /** Removes the storage chest and returns what the minion can no longer hold. */
        public synchronized List<ItemQuantifiable> detachStorage() {
            storage = null;
            List<ItemQuantifiable> outside = itemsInMinion.subList(Math.min(getSlots(), itemsInMinion.size()), itemsInMinion.size());
            List<ItemQuantifiable> taken = List.copyOf(outside);
            outside.clear();
            return taken;
        }

        /** Hands an item that was taken out of the storage to the player and credits their collection. */
        public void collect(SkyBlockPlayer player, ItemQuantifiable item) {
            player.addAndUpdateItem(item.getItem());

            ItemQuantifiable collected = MinionCompactor.toCollected(item.getType(), item.getAmount());
            int oldAmount = player.getCollection().get(collected.getType());
            player.getCollection().increase(collected.getType(), collected.getAmount());
            player.getSkyblockDataHandler().get(SkyBlockDataHandler.Data.COLLECTION, DatapointCollection.class)
                    .setValue(player.getCollection());
            HypixelEventHandler.callCustomEvent(new CollectionUpdateEvent(player, collected.getType(), oldAmount));
        }

        public void upgradeTo(int newTier) {
            tier = newTier;
            minionEntity.updateMinionDisplay(this);
        }

        public synchronized @Nullable ItemQuantifiable takeStack(int index) {
            return index < itemsInMinion.size() ? itemsInMinion.remove(index) : null;
        }

        /** Stores as much of the item as fits and returns the amount that did not. */
        public synchronized int addItem(SkyBlockItem item) {
            if (item.getAttributeHandler().getPotentialType() == null) {
                throw new NullPointerException("Item type is null for " + item.getAttributeHandler().getTypeAsString());
            }
            int stored = Math.min(item.getAmount(), getFreeSpace(item));
            addStacks(item, stored);
            generatedItems += stored;
            return item.getAmount() - stored;
        }

        /** Turns every full set of the input into the output, unless that would leave no room to collect more input. */
        public synchronized void compact(MinionCompactor.Compaction compaction) {
            SkyBlockItem input = new SkyBlockItem(compaction.input());
            int total = itemsInMinion.stream().filter(stack -> stack.matchesType(input))
                    .mapToInt(ItemQuantifiable::getAmount).sum();
            int crafted = total / compaction.amount();
            if (crafted == 0) return;

            List<ItemQuantifiable> before = itemsInMinion.stream().map(ItemQuantifiable::clone).toList();
            itemsInMinion.removeIf(stack -> stack.matchesType(input));
            addStacks(input, total % compaction.amount());
            addStacks(new SkyBlockItem(compaction.output()), crafted);

            if (itemsInMinion.size() > getSlots() || getFreeSpace(input) == 0) {
                itemsInMinion.clear();
                itemsInMinion.addAll(before);
            }
        }

        private int getFreeSpace(SkyBlockItem item) {
            int partialStacks = itemsInMinion.stream().filter(stack -> stack.matchesType(item))
                    .mapToInt(stack -> STACK_SIZE - stack.getAmount()).sum();
            return partialStacks + Math.max(0, getSlots() - itemsInMinion.size()) * STACK_SIZE;
        }

        private void addStacks(SkyBlockItem item, int amount) {
            for (ItemQuantifiable stack : itemsInMinion) {
                if (amount == 0) return;
                if (!stack.matchesType(item)) continue;
                int added = Math.min(amount, STACK_SIZE - stack.getAmount());
                stack.setAmount(stack.getAmount() + added);
                amount -= added;
            }
            while (amount > 0) {
                int added = Math.min(amount, STACK_SIZE);
                itemsInMinion.add(new ItemQuantifiable(item, added));
                amount -= added;
            }
        }

        public SkyBlockItem asSkyBlockItem() {
            SkyBlockItem toReturn = new SkyBlockItem(getMinion().getItemType());
            toReturn.getAttributeHandler().setMinionData(new ItemAttributeMinionData.MinionData(
                    getTier(),
                    getGeneratedItems()
            ));
            toReturn.getAttributeHandler().setMithrilInfused(mithrilInfusion);
            return toReturn;
        }

        public int getSpeedPercentage() {
            ItemType fuel = getFuelExtension().refresh(System.currentTimeMillis())
                    ? getFuelExtension().getItemTypePassedIn() : null;
            return getSpeedPercentage(fuel == ItemType.SOLAR_PANEL && !isDaytime() ? null : fuel, System.currentTimeMillis());
        }

        public IslandBeacon getBeacon() {
            return siblings == null ? IslandBeacon.NONE : siblings.beacon;
        }

        public int getSpeedPercentage(@Nullable ItemType activeFuel, long time) {
            int percentageSpeedIncrease = (isMithrilInfusion() ? 10 : 0) + getBeacon().minionSpeed(time);

            if (activeFuel != null) {
                percentageSpeedIncrease += (int) new SkyBlockItem(activeFuel).getComponent(MinionFuelComponent.class).getFuelPercentage();
            }

            for (SkyBlockItem item : extensionData.getMinionUpgrades()) {
                if (item.hasComponent(MinionUpgradeComponent.class)) {
                    percentageSpeedIncrease += (int) item.getComponent(MinionUpgradeComponent.class).getSpeedIncrease();
                }
            }

            if (minion != MinionRegistry.INFERNO) return percentageSpeedIncrease;

            int infernoMinions = siblings == null ? 1 : siblings.getInfernoMinionCount();
            percentageSpeedIncrease += Math.min(RISING_CELSIUS_MAXIMUM, infernoMinions * RISING_CELSIUS_PERCENTAGE);
            InfernoFuelComponent infernoFuel = InfernoFuelComponent.of(activeFuel);
            return infernoFuel == null ? percentageSpeedIncrease
                    : (100 + percentageSpeedIncrease) * (1 + infernoFuel.getSpeedMultiplier()) - 100;
        }

        /** Hypergolic fuel leaves ceramics behind once it has burnt down, they wait until the storage has room. */
        public synchronized void collectCeramics() {
            int ceramics = getFuelExtension().getCeramics();
            if (ceramics == 0) return;
            int left = addItem(new SkyBlockItem(ItemType.HYPERGOLIC_IONIZED_CERAMICS, ceramics));
            getFuelExtension().setCeramics(left);
        }

        public long getMillisBetweenActions(double speedPercentage) {
            return (long) (getMinionTier().timeBetweenActions() * 1000D
                    / MinionGenerationCommand.divisionFactor / (1 + speedPercentage / 100D));
        }

        public MinionFuelExtension getFuelExtension() {
            return (MinionFuelExtension) extensionData.getMinionExtension(MinionExtensions.FUEL_SLOT.getSlots()[0]);
        }

        private boolean isDaytime() {
            if (minionEntity == null || minionEntity.getInstance() == null) return false;
            long time = Math.floorMod(minionEntity.getInstance().getTime(), 24000);
            return time < 12000;
        }

        public int getBonusRange() {
            int range = 0;
            range += extensionData.getMinionUpgradeCount(ItemType.MINION_EXPANDER);
            return range;
        }

        public Map<String, Object> serialize() {
            List<String> itemsInMinionAsString = new ArrayList<>();
            getItemsInMinion().forEach(item -> {
                itemsInMinionAsString.add(item.getItem().toUnderstandable().serialize() + "," + item.getAmount());
            });

            Map<String, Object> data = new HashMap<>();
            data.put("position", serializePosition(position));
            data.put("itemsInMinion", itemsInMinionAsString);
            data.put("minion", minion.name());
            data.put("lastAction", lastAction);
            data.put("tier", tier);
            data.put("generatedItems", generatedItems);
            data.put("minionUUID", minionUUID.toString());
            data.put("extensionData", extensionData.toString());
            data.put("mithrilInfusion", mithrilInfusion);
            if (eyedropsUntil > 0) data.put("eyedropsUntil", eyedropsUntil);
            Storage chest = storage;
            if (chest != null) {
                data.put("storageType", chest.type().name());
                data.put("storagePosition", serializePosition(chest.position()));
            }
            return data;
        }

        public static IslandMinion deserialize(Map<String, Object> data) {
            List<ItemQuantifiable> itemsInMinion = new ArrayList<>();
            ((List<String>) data.get("itemsInMinion")).forEach(item -> {
                int splitIndex = item.lastIndexOf(",");
                if (splitIndex != -1) {
                    String itemJson = item.substring(0, splitIndex);
                    int amount;
                    try {
                        amount = Integer.parseInt(item.substring(splitIndex + 1));
                    } catch (NumberFormatException e) {
                        Logger.error("Failed to parse item amount: {}", item);
                        throw new RuntimeException("Failed to parse item amount: " + item, e);
                    }
                    itemsInMinion.add(new ItemQuantifiable(
                            new SkyBlockItem(UnderstandableSkyBlockItem.deserialize(itemJson)),
                            amount
                    ));
                } else {
                    Logger.error("Invalid item format: {}", item);
                    throw new RuntimeException("Invalid item format: " + item);
                }
            });

            MinionExtensionData extensionData;
            if (data.containsKey("extensionData"))
                extensionData = MinionExtensionData.fromString(data.get("extensionData").toString());
            else
                extensionData = new MinionExtensionData();

            IslandMinion islandMinion = new IslandMinion(
                    UUID.fromString(data.get("minionUUID").toString()),
                    deserializePosition(data.get("position").toString()),
                    MinionRegistry.valueOf(data.get("minion").toString()),
                    (int) data.get("tier"),
                    itemsInMinion,
                    (int) data.get("generatedItems"),
                    System.currentTimeMillis(),
                    null,
                    new MinionHandler.InternalMinionTags(),
                    extensionData,
                    data.containsKey("mithrilInfusion") && (boolean) data.get("mithrilInfusion")
            );
            if (data.get("eyedropsUntil") instanceof Number until) islandMinion.setEyedropsUntil(until.longValue());
            if (data.containsKey("storageType")) {
                islandMinion.setStorage(new Storage(
                        MinionStorage.valueOf(data.get("storageType").toString()),
                        deserializePosition(data.get("storagePosition").toString())));
            }
            return islandMinion;
        }

        private static String serializePosition(Pos position) {
            return position.blockX() + "," + position.blockY() + "," + position.blockZ();
        }

        private static Pos deserializePosition(String position) {
            String[] coordinates = position.split(",");
            return new Pos(Integer.parseInt(coordinates[0]), Integer.parseInt(coordinates[1]), Integer.parseInt(coordinates[2]));
        }
    }

    public Map<String, Object> serialize() {
        Map<String, Object> data = new HashMap<>();

        minions.forEach(minion -> {
            data.put(minion.minionUUID.toString(), minion.serialize());
        });

        return data;
    }

    public static IslandMinionData deserialize(Map<String, Object> data, SkyBlockIsland island) {
        IslandMinionData islandMinionData = new IslandMinionData(island);
        data.forEach((uuid, minionData) -> {
            IslandMinion minion = IslandMinion.deserialize((Map<String, Object>) minionData);
            minion.siblings = islandMinionData;
            islandMinionData.minions.add(minion);
        });
        return islandMinionData;
    }
}
