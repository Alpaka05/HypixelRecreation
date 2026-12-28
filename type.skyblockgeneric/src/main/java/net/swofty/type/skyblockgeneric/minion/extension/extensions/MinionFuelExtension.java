package net.swofty.type.skyblockgeneric.minion.extension.extensions;

import net.swofty.type.skyblockgeneric.minion.MinionRegistry;
import net.swofty.type.skyblockgeneric.item.components.InfernoFuelComponent;
import lombok.Setter;
import lombok.Getter;
import lombok.NonNull;
import net.minestom.server.event.inventory.InventoryPreClickEvent;
import net.minestom.server.inventory.click.Click;
import net.minestom.server.item.ItemStack;
import net.minestom.server.item.Material;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.text.Text;
import net.swofty.type.generic.gui.inventory.ItemStacks;
import net.swofty.type.generic.gui.inventory.item.GUIClickableItem;
import net.swofty.type.generic.user.HypixelPlayer;
import net.swofty.type.skyblockgeneric.gui.inventories.GUIMinion;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.components.MinionFuelComponent;
import net.swofty.type.skyblockgeneric.item.updater.NonPlayerItemUpdater;
import net.swofty.type.skyblockgeneric.minion.IslandMinionData;
import net.swofty.type.skyblockgeneric.minion.extension.MinionExtension;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class MinionFuelExtension extends MinionExtension {
    private static final int MAX_STACK = 64;

    private long insertionTime = 0;
    private int count = 0;
    @Getter
    @Setter
    private int ceramics;

    public MinionFuelExtension(@Nullable ItemType itemTypeLinker, @Nullable Object data) {
        super(itemTypeLinker, data);

        if (data != null) {
            insertionTime = (long) data;
        }
    }

    /**
     * Advances a finite fuel stack based on wall-clock time. This is deliberately
     * called from the minion tick as well as the GUI: fuel must expire while nobody
     * has the menu open.
     */
    public synchronized boolean refresh(long now) {
        if (getItemTypePassedIn() == null) return false;

        long duration = getDuration();
        if (duration == 0) return true;

        long consumed = Math.max(0, now - insertionTime) / duration;
        if (consumed == 0) return count > 0;

        int burnt = (int) Math.min(consumed, count);
        InfernoFuelComponent infernoFuel = InfernoFuelComponent.of(getItemTypePassedIn());
        if (infernoFuel != null && infernoFuel.isHypergolic()) ceramics += burnt;
        count -= burnt;
        if (count == 0) {
            setItemTypePassedIn(null);
            return false;
        }
        insertionTime += consumed * duration;
        return true;
    }

    /** When the inserted fuel runs out, or Long.MAX_VALUE if it lasts forever. */
    public synchronized long getExpiry() {
        if (getItemTypePassedIn() == null) return 0;
        long duration = getDuration();
        return duration == 0 ? Long.MAX_VALUE : insertionTime + count * duration;
    }

    private long getDuration() {
        return new SkyBlockItem(getItemTypePassedIn()).getComponent(MinionFuelComponent.class).getFuelLastTimeInMS();
    }

    /** Empties the slot. A fuel item that has started burning is lost, everything else is returned. */
    public synchronized @Nullable SkyBlockItem takeFuel() {
        ItemType type = refresh(System.currentTimeMillis()) ? getItemTypePassedIn() : null;
        if (type == null) return null;

        int refunded = getDuration() == 0 ? 1 : count - 1;
        setItemTypePassedIn(null);
        count = 0;
        return refunded == 0 ? null : new SkyBlockItem(type, refunded);
    }

    @Override
    public @NonNull GUIClickableItem getDisplayItem(IslandMinionData.IslandMinion minion, int slot) {
        boolean shouldDisplayItem = true;

        if (getItemTypePassedIn() == null) {
            shouldDisplayItem = false;
        } else {
            if (!refresh(System.currentTimeMillis())) {
                shouldDisplayItem = false;
            }
        }

        if (!shouldDisplayItem)
            return new GUIClickableItem(slot) {
                @Override
                public void run(InventoryPreClickEvent e, HypixelPlayer p) {
                    SkyBlockPlayer player = (SkyBlockPlayer) p;
                    SkyBlockItem fuelItem = new SkyBlockItem(p.getInventory().getCursorItem());
                    e.setCancelled(true);

                    if (isWrongMinion(minion, fuelItem)) {
                        player.sendMessage("<c>This fuel can only be used in Inferno Minions.");
                    } else if (fuelItem.hasComponent(MinionFuelComponent.class)) {
                        insertFromCursor(player, fuelItem);
                    } else {
                        player.sendMessage("<c>This item is not a valid Minion Fuel item.");
                    }

                    new GUIMinion(minion).open(player);
                }

                @Override
                public boolean canPickup() {
                    return true;
                }

                @Override
                public ItemStack.Builder getItem(HypixelPlayer p) {
                    return ItemStacks.item(Material.ORANGE_STAINED_GLASS_PANE, 1, """
                            <a>Fuel
                            <7>Increase the speed of your
                            <7>minion by adding minion fuel
                            <7>items here.

                            <c>Note: <7>You can't take fuel
                            <7>back out after you place it
                            <7>here.""");
                }
            };

        return new GUIClickableItem(slot) {

            @Override
            public void run(InventoryPreClickEvent e, HypixelPlayer p) {
                SkyBlockPlayer player = (SkyBlockPlayer) p;
                e.setCancelled(true);
                SkyBlockItem fuelItem = new SkyBlockItem(p.getInventory().getCursorItem());

                if (p.getInventory().getCursorItem().isAir()) {
                    if (getItemTypePassedIn() != null && (getDuration() == 0 || e.getClick() instanceof Click.Right)) {
                        player.addAndUpdateItem(takeFuel());
                    }
                } else if (!fuelItem.hasComponent(MinionFuelComponent.class)) {
                    player.sendMessage("<c>You can only put fuel in this slot.");
                    return;
                } else if (isWrongMinion(minion, fuelItem)) {
                    player.sendMessage("<c>This fuel can only be used in Inferno Minions.");
                    return;
                } else {
                    if (getItemTypePassedIn() != null
                            && getItemTypePassedIn() != fuelItem.getAttributeHandler().getPotentialType()) {
                        player.addAndUpdateItem(takeFuel());
                        player.sendMessage("<a>Replaced your old fuel!");
                    }
                    insertFromCursor(player, fuelItem);
                }

                new GUIMinion(minion).open(player);
            }

            @Override
            public ItemStack.Builder getItem(HypixelPlayer p) {
                long timeFuelLasts = new SkyBlockItem(getItemTypePassedIn()).getComponent(MinionFuelComponent.class).getFuelLastTimeInMS();

                ItemStack.Builder itemBuilder = new NonPlayerItemUpdater(new SkyBlockItem(getItemTypePassedIn(), count)).getUpdatedItem();

                List<Text> additionalLore = new ArrayList<>();

                if (timeFuelLasts > 0) {
                    additionalLore.add(Text.empty());
                    additionalLore.add(Text.of("<7>Time Remaining: <b>{:time}",
                            timeFuelLasts * count - (System.currentTimeMillis() - insertionTime)));
                    additionalLore.add(Text.empty());
                    additionalLore.add(Text.of("<c>Right Click to destroy this fuel."));
                } else {
                    additionalLore.add(Text.empty());
                    additionalLore.add(Text.of("<e>Click to take fuel out."));
                }

                return ItemStacks.appendLore(itemBuilder, additionalLore);
            }
        };
    }

    private static boolean isWrongMinion(IslandMinionData.IslandMinion minion, SkyBlockItem fuelItem) {
        return fuelItem.hasComponent(InfernoFuelComponent.class) && minion.getMinion() != MinionRegistry.INFERNO;
    }

    private void insertFromCursor(SkyBlockPlayer player, SkyBlockItem fuelItem) {
        int left = fuelItem.getAmount() - addFuel(fuelItem);
        player.getInventory().setCursorItem(player.getInventory().getCursorItem().withAmount(left));
    }

    /** Returns how many of the items were used, one at most for fuel that lasts forever. */
    public synchronized int addFuel(SkyBlockItem fuelItem) {
        ItemType type = fuelItem.getAttributeHandler().getPotentialType();
        if (!refresh(System.currentTimeMillis()) || getItemTypePassedIn() != type) {
            setItemTypePassedIn(type);
            insertionTime = System.currentTimeMillis();
            count = 0;
        }

        int added = Math.min(fuelItem.getAmount(), (getDuration() == 0 ? 1 : MAX_STACK) - count);
        count += added;
        return added;
    }

    @Override
    public synchronized String toString() {
        if (getItemTypePassedIn() == null) {
            return "null";
        }
        return getItemTypePassedIn() + ":" + insertionTime + ":" + count;
    }

    @Override
    public void fromString(String string) {
        if (string.equals("null")) {
            setItemTypePassedIn(null);
            return;
        }
        String[] split = string.split(":");
        setItemTypePassedIn(ItemType.valueOf(split[0]));
        insertionTime = Long.parseLong(split[1]);
        if (split.length > 2)
            count = Integer.parseInt(split[2]);
    }
}
