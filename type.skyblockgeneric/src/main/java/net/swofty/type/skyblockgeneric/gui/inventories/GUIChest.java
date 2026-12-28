package net.swofty.type.skyblockgeneric.gui.inventories;


import net.kyori.adventure.sound.Sound;
import net.kyori.adventure.text.Component;
import net.minestom.server.event.inventory.InventoryCloseEvent;
import net.minestom.server.event.inventory.InventoryPreClickEvent;
import net.minestom.server.inventory.AbstractInventory;
import net.minestom.server.inventory.Inventory;
import net.minestom.server.inventory.InventoryType;
import net.minestom.server.item.ItemStack;
import net.minestom.server.sound.SoundEvent;
import net.swofty.commons.text.Text;
import net.swofty.type.generic.gui.inventory.HypixelInventoryGUI;
import net.swofty.type.generic.gui.inventory.ItemStacks;
import net.swofty.type.generic.gui.inventory.item.GUIItem;
import net.swofty.type.generic.user.HypixelPlayer;
import net.swofty.type.skyblockgeneric.chest.Chest;
import net.swofty.type.skyblockgeneric.chest.ChestAnimationType;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.Arrays;
import java.util.stream.IntStream;

public class GUIChest extends HypixelInventoryGUI {

    private final Chest chest;

    public GUIChest(Chest chest) {
        super(Text.literal(chest.getName()), chest.getSize());
        this.chest = chest;
    }

    @Override
    public void setItems(InventoryGUIOpenEvent e) {
        IntStream.range(0, chest.getItems().size()).forEach(index -> {
            set(new GUIItem(index) {
                @Override
                public ItemStack.Builder getItem(HypixelPlayer p) {
                    SkyBlockPlayer player = (SkyBlockPlayer) p;
                    return ItemStacks.copy(chest.getItem(index));
                }

                @Override
                public boolean canPickup() {
                    return true;
                }
            });
        });

    }

    /** Everyone looking into the same chest shares one inventory, otherwise each viewer owns a copy of its items. */
    @Override
    protected Inventory createInventory(InventoryType size, Component title) {
        for (HypixelInventoryGUI open : GUI_MAP.values()) {
            if (open != this && open instanceof GUIChest other && other.isSameChest(chest)
                    && !other.getInventory().getViewers().isEmpty()) {
                return other.getInventory();
            }
        }
        Inventory inventory = super.createInventory(size, title);
        IntStream.range(0, chest.getItems().size()).forEach(slot -> inventory.setItemStack(slot, chest.getItem(slot)));
        return inventory;
    }

    /** The inventory is filled when it is created; writing the stored items again later would undo clicks. */
    @Override
    public void updateItemStacks(Inventory inventory, HypixelPlayer player) {
    }

    private boolean isSameChest(Chest other) {
        return chest.getInstance() == other.getInstance()
                && Arrays.stream(chest.getPosition()).anyMatch(position ->
                Arrays.stream(other.getPosition()).anyMatch(position::sameBlock));
    }

    @Override
    public void onClose(InventoryCloseEvent e, CloseReason reason) {
        e.getPlayer().playSound(Sound.sound(SoundEvent.BLOCK_CHEST_CLOSE, Sound.Source.RECORD, 1f, 1f));
        ChestAnimationType.CLOSE.play(chest.getInstance(), chest.getPosition());
        store(e.getInventory());
    }

    @Override
    public void suddenlyQuit(Inventory inventory, HypixelPlayer player) {
        store(inventory);
    }

    private void store(AbstractInventory inventory) {
        IntStream.range(0, inventory.getItemStacks().length).forEach(i -> chest.setItem(i, inventory.getItemStack(i)));
    }

    @Override
    public boolean allowHotkeying() {
        return true;
    }

    @Override
    public void onBottomClick(InventoryPreClickEvent e) {
    }
}
