package net.swofty.type.skyblockgeneric.hex;

import net.minestom.server.item.ItemStack;
import net.minestom.server.item.Material;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.item.UnderstandableSkyBlockItem;
import net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointBackpacks;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointStorage;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.components.BackpackComponent;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntConsumer;
import java.util.function.Supplier;

/** A snapshot of everything The Hex may use up: the inventory, the sacks, the Ender Chest and the backpacks. */
public final class HexInventories {
    private final SkyBlockPlayer player;
    private final List<Holding> holdings = new ArrayList<>();

    public HexInventories(SkyBlockPlayer player) {
        this.player = player;
        addInventory();
        addEnderChest();
        addBackpacks();
    }

    public int count(HexIngredient ingredient) {
        int amount = ingredient.enchantment() == null ? player.getSackItems().getAmount(ingredient.type()) : 0;
        for (Holding holding : holdings) {
            if (holding.matches(ingredient)) amount += holding.amount();
        }
        return amount;
    }

    public boolean take(HexIngredient ingredient) {
        if (count(ingredient) < ingredient.amount()) return false;
        int left = ingredient.amount();
        for (int i = 0; i < holdings.size() && left > 0; i++) {
            Holding holding = holdings.get(i);
            if (!holding.matches(ingredient)) continue;
            int taken = Math.min(left, holding.amount());
            holding.setAmount().accept(holding.amount() - taken);
            holdings.set(i, holding.withAmount(holding.amount() - taken));
            left -= taken;
        }
        if (left > 0) player.getSackItems().decrease(ingredient.type(), left);
        return true;
    }

    private void addInventory() {
        for (int i = 0; i < 36; i++) {
            int slot = i;
            ItemStack stack = player.getInventory().getItemStack(slot);
            if (stack.isAir()) continue;
            SkyBlockItem item = new SkyBlockItem(stack);
            holdings.add(new Holding(item.getItemType(), stack.amount(), () -> item,
                    amount -> player.getInventory().setItemStack(slot, stack.withAmount(amount))));
        }
    }

    private void addEnderChest() {
        DatapointStorage.PlayerStorage storage = player.getSkyblockDataHandler()
                .get(SkyBlockDataHandler.Data.STORAGE, DatapointStorage.class).getValue();
        for (DatapointStorage.PlayerStorage.StorageSlot page : storage.slots) {
            SkyBlockItem[] items = page.getItems();
            for (int i = 0; i < items.length; i++) {
                int slot = i;
                SkyBlockItem item = items[slot];
                if (item == null) continue;
                holdings.add(new Holding(item.getItemType(), item.getAmount(), () -> item, amount -> {
                    if (amount == 0) items[slot] = null;
                    else item.setAmount(amount);
                }));
            }
        }
    }

    private void addBackpacks() {
        var backpacks = player.getSkyblockDataHandler()
                .get(SkyBlockDataHandler.Data.BACKPACKS, DatapointBackpacks.class).getValue().getBackpacks();
        for (int page : List.copyOf(backpacks.keySet())) {
            SkyBlockItem backpack = new SkyBlockItem(backpacks.get(page));
            if (!backpack.hasComponent(BackpackComponent.class)) continue;
            List<UnderstandableSkyBlockItem> items = backpack.getAttributeHandler().getBackpackData().items();
            for (int i = 0; i < items.size(); i++) {
                int slot = i;
                UnderstandableSkyBlockItem item = items.get(slot);
                holdings.add(new Holding(item.itemKey(), item.amount(), () -> new SkyBlockItem(item), amount -> {
                    items.set(slot, amount == 0 ? new SkyBlockItem(Material.AIR).toUnderstandable()
                            : new UnderstandableSkyBlockItem(item.itemKey(), item.attributes(), amount, item.material()));
                    backpacks.put(page, backpack.toUnderstandable());
                }));
            }
        }
    }

    private record Holding(ItemType type, int amount, Supplier<SkyBlockItem> item, IntConsumer setAmount) {
        private boolean matches(HexIngredient ingredient) {
            return amount > 0 && type == ingredient.type()
                    && (ingredient.enchantment() == null || ingredient.accepts(item.get()));
        }

        private Holding withAmount(int newAmount) {
            return new Holding(type, newAmount, item, setAmount);
        }
    }
}
