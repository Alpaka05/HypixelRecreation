package net.swofty.type.skyblockgeneric.gui.inventories;

import net.minestom.server.event.inventory.InventoryCloseEvent;
import net.minestom.server.event.inventory.InventoryPreClickEvent;
import net.minestom.server.inventory.Inventory;
import net.minestom.server.inventory.InventoryType;
import net.minestom.server.item.ItemStack;
import net.minestom.server.item.Material;
import net.swofty.commons.StringUtility;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.text.Text;
import net.swofty.type.generic.gui.inventory.HypixelInventoryGUI;
import net.swofty.type.generic.gui.inventory.ItemStacks;
import net.swofty.type.generic.gui.inventory.RefreshingGUI;
import net.swofty.type.generic.gui.inventory.item.GUIClickableItem;
import net.swofty.type.generic.gui.inventory.item.GUIItem;
import net.swofty.type.generic.user.HypixelPlayer;
import net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointMinionData;
import net.swofty.type.skyblockgeneric.gui.inventories.sbmenu.recipe.GUIRecipe;
import net.swofty.type.skyblockgeneric.item.ItemQuantifiable;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.components.MinionComponent;
import net.swofty.type.skyblockgeneric.item.crafting.SkyBlockRecipe;
import net.swofty.type.skyblockgeneric.item.updater.NonPlayerItemUpdater;
import net.swofty.type.skyblockgeneric.item.updater.PlayerItemUpdater;
import net.swofty.type.skyblockgeneric.minion.IslandMinionData;
import net.swofty.type.skyblockgeneric.minion.SkyBlockMinion;
import net.swofty.type.skyblockgeneric.minion.extension.MinionExtension;
import net.swofty.type.skyblockgeneric.minion.extension.MinionExtensionData;
import net.swofty.type.skyblockgeneric.minion.extension.MinionExtensions;
import net.swofty.type.skyblockgeneric.minion.extension.extensions.MinionShippingExtension;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.Nullable;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class GUIMinion extends HypixelInventoryGUI implements RefreshingGUI {
    private static final int[] SLOTS = new int[]{
            21, 22, 23, 24, 25,
            30, 31, 32, 33, 34,
            39, 40, 41, 42, 43
    };
    private final IslandMinionData.IslandMinion minion;

    public GUIMinion(IslandMinionData.IslandMinion minion) {
        super(Text.key("gui_minion.title", minion.getMinion().getDisplay(), StringUtility.getAsRomanNumeral(minion.getTier())), InventoryType.CHEST_6_ROW);

        this.minion = minion;
    }

    @Override
    public void open(HypixelPlayer player) {
        boolean openElsewhere = GUI_MAP.entrySet().stream()
                .filter(entry -> !entry.getKey().equals(player.getUuid()))
                .anyMatch(entry -> entry.getValue() instanceof GUIMinion other && other.minion == minion);
        if (openElsewhere) {
            player.sendMessage(Text.key("gui_minion.coop_member_open"));
            return;
        }
        super.open(player);
    }

    @Override
    public void onOpen(InventoryGUIOpenEvent e) {
        fill(Material.BLACK_STAINED_GLASS_PANE, "");

        set(new GUIClickableItem(53) {
            @Override
            public void run(InventoryPreClickEvent e, HypixelPlayer p) {
                SkyBlockPlayer player = (SkyBlockPlayer) p;
                player.closeInventory();
                if (!player.getSkyBlockIsland().getMinionData().getMinions().remove(minion)) return;

                minion.removeMinion();
                player.addAndUpdateItem(minion.asSkyBlockItem());
                minion.takeAllItems().forEach(item -> minion.collect(player, item));

                MinionExtensionData extensions = minion.getExtensionData();
                for (SkyBlockItem item : extensions.getMinionUpgrades()) {
                    player.addAndUpdateItem(item);
                }
                player.addAndUpdateItem(extensions.getMinionSkin());
                player.addAndUpdateItem(extensions.getAutomatedShipping());
                ((MinionShippingExtension) extensions.getOfType(MinionShippingExtension.class)).claimCoins(player);
                player.addAndUpdateItem(minion.getFuelExtension().takeFuel());

                player.sendMessage(Text.key("gui_minion.pickup_message",
                        player.getSkyBlockIsland().getMinionData().getMinions().size(),
                        player.getSkyblockDataHandler().get(
                                SkyBlockDataHandler.Data.MINION_DATA,
                                DatapointMinionData.class).getValue().getSlots()));
            }

            @Override
            public ItemStack.Builder getItem(HypixelPlayer p) {
                return ItemStacks.item(Material.BEDROCK, 1, Text.key("gui_minion.pickup_button"),
                        List.of(Text.key("gui_minion.pickup_button.lore")));
            }
        });

        set(new GUIClickableItem(48) {
            @Override
            public void run(InventoryPreClickEvent e, HypixelPlayer p) {
                SkyBlockPlayer player = (SkyBlockPlayer) p;
                List<ItemQuantifiable> collected = minion.takeAllItems();
                if (collected.isEmpty()) {
                    player.sendMessage(Text.key("gui_minion.no_items_stored"));
                    return;
                }
                collected.forEach(item -> minion.collect(player, item));

                refreshItems(player);
            }

            @Override
            public ItemStack.Builder getItem(HypixelPlayer p) {
                return ItemStacks.item(Material.CHEST, 1, Text.key("gui_minion.collect_all_button"),
                        List.of(Text.key("gui_minion.collect_all_button.lore")));
            }
        });

        set(new GUIClickableItem(3) {
            @Override
            public void run(InventoryPreClickEvent e, HypixelPlayer p) {
                p.openView(new GUIMinionIdealLayout(minion));
            }

            @Override
            public ItemStack.Builder getItem(HypixelPlayer p) {
                return ItemStacks.item(Material.REDSTONE_TORCH, 1, Text.key("gui_minion.ideal_layout"),
                        Text.keyLines("gui_minion.ideal_layout.lore"));
            }
        });

        set(new GUIItem(4) {
            @Override
            public ItemStack.Builder getItem(HypixelPlayer p) {
                SkyBlockPlayer player = (SkyBlockPlayer) p;
                List<Text> lore = new ArrayList<>();
                MinionComponent.getLore(minion.asSkyBlockItem(), minion.getSpeedPercentage())
                        .forEach(line -> lore.add(Text.parseLenient(line)));

                return ItemStacks.lines(
                        PlayerItemUpdater.playerUpdate(player, minion.asSkyBlockItem().getItemStack()), lore);
            }
        });

        set(new GUIClickableItem(5) {
            @Override
            public void run(InventoryPreClickEvent e, HypixelPlayer p) {
                SkyBlockRecipe<?> recipe = getUpgradeRecipe();
                if (recipe == null) return;
                if (!recipe.getCanCraft().apply((SkyBlockPlayer) p).allowed()) {
                    p.sendMessage(Text.key("gui_minion.recipe_locked"));
                    return;
                }
                int index = SkyBlockRecipe.getFromType(minion.getMinion().getItemType()).indexOf(recipe);
                p.openView(new GUIRecipe(recipe.getResult(), index));
            }

            @Override
            public ItemStack.Builder getItem(HypixelPlayer p) {
                if (getUpgradeRecipe() == null) {
                    return ItemStacks.item(Material.GOLD_INGOT, 1, Text.key("gui_minion.next_tier"),
                            List.of(Text.key("gui_minion.max_tier.lore")));
                }
                List<SkyBlockMinion.MinionTier> minionTiers = minion.getMinion().asSkyBlockMinion().getTiers();

                int speedPercentage = minion.getSpeedPercentage();
                final DecimalFormat formatter = new DecimalFormat("#.##");

                return ItemStacks.item(Material.GOLD_INGOT, 1, Text.key("gui_minion.next_tier"),
                    Text.keyLines("gui_minion.next_tier.lore",
                        formatter.format(minionTiers.get(minion.getTier() - 1).timeBetweenActions() / (1. + speedPercentage / 100.)),
                        formatter.format(minionTiers.get(minion.getTier()).timeBetweenActions() / (1. + speedPercentage / 100.)),
                        minionTiers.get(minion.getTier() - 1).storage(),
                        minionTiers.get(minion.getTier()).storage()));
            }
        });

        set(new GUIClickableItem(50) {
            @Override
            public void run(InventoryPreClickEvent e, HypixelPlayer p) {
                upgrade((SkyBlockPlayer) p);
            }

            @Override
            public ItemStack.Builder getItem(HypixelPlayer p) {
                SkyBlockRecipe<?> recipe = getUpgradeRecipe();
                if (recipe == null) {
                    return ItemStacks.item(Material.DIAMOND, 1, Text.key("gui_minion.quick_upgrade"),
                            List.of(Text.key("gui_minion.max_tier.lore")));
                }

                List<Text> lore = new ArrayList<>(Text.keyLines("gui_minion.quick_upgrade.lore"));
                lore.add(Text.empty());
                Map<ItemType, Integer> missing = getMissingMaterials((SkyBlockPlayer) p, recipe);
                missing.forEach((type, amount) ->
                        lore.add(Text.key("gui_minion.quick_upgrade.missing", amount, type.getDisplayName())));
                if (missing.isEmpty()) lore.add(Text.key("gui_minion.quick_upgrade.ready"));
                return ItemStacks.item(Material.DIAMOND, 1, Text.key("gui_minion.quick_upgrade"), lore);
            }
        });

        refreshItems(e.player());
    }

    private @Nullable SkyBlockRecipe<?> getUpgradeRecipe() {
        return SkyBlockRecipe.getFromType(minion.getMinion().getItemType()).stream()
                .filter(recipe -> recipe.getResult().getAttributeHandler().getMinionData().tier() == minion.getTier() + 1)
                .findFirst().orElse(null);
    }

    /** What the recipe needs besides the minion itself. */
    private Map<ItemType, Integer> getMaterials(SkyBlockRecipe<?> recipe) {
        Map<ItemType, Integer> materials = new EnumMap<>(ItemType.class);
        for (SkyBlockItem ingredient : recipe.getRecipeDisplay()) {
            if (ingredient == null || ingredient.hasComponent(MinionComponent.class)) continue;
            materials.merge(ingredient.getAttributeHandler().getPotentialType(), ingredient.getAmount(), Integer::sum);
        }
        return materials;
    }

    private Map<ItemType, Integer> getMissingMaterials(SkyBlockPlayer player, SkyBlockRecipe<?> recipe) {
        Map<ItemType, Integer> missing = getMaterials(recipe);
        missing.replaceAll((type, amount) ->
                amount - player.getAmountInInventory(type) - player.getSackItems().getAmount(type));
        missing.values().removeIf(amount -> amount <= 0);
        return missing;
    }

    private void upgrade(SkyBlockPlayer player) {
        SkyBlockRecipe<?> recipe = getUpgradeRecipe();
        if (recipe == null) return;
        if (!recipe.getCanCraft().apply(player).allowed()) {
            player.sendMessage(Text.key("gui_minion.quick_upgrade.locked"));
            return;
        }
        Map<ItemType, Integer> missing = getMissingMaterials(player, recipe);
        if (!missing.isEmpty()) {
            missing.forEach((type, amount) ->
                    player.sendMessage(Text.key("gui_minion.quick_upgrade.missing", amount, type.getDisplayName())));
            return;
        }
        if (!player.removeItemsFromPlayer(getMaterials(recipe))) return;

        minion.upgradeTo(minion.getTier() + 1);
        player.getSkyblockDataHandler().get(SkyBlockDataHandler.Data.MINION_DATA, DatapointMinionData.class)
                .recordCraft(minion.getMinion().name(), minion.getTier());
        player.sendMessage(Text.key("gui_minion.quick_upgrade.success", StringUtility.getAsRomanNumeral(minion.getTier())));
        new GUIMinion(minion).open(player);
    }

    @Override
    public void refreshItems(HypixelPlayer p) {
        SkyBlockPlayer player = (SkyBlockPlayer) p;
        if (!player.getSkyBlockIsland().getMinionData().getMinions().contains(minion)) {
            player.closeInventory();
            return;
        }

        MinionExtensionData extensionData = minion.getExtensionData();
        Arrays.stream(MinionExtensions.values()).forEach(extensionValue -> {
            for (int slot : extensionValue.getSlots()) {
                MinionExtension minionExtension = extensionData.getMinionExtension(slot);
                set(minionExtension.getDisplayItem(minion, slot));
            }
        });

        List<ItemQuantifiable> storedItems = minion.getItemsInMinion();
        int i = 0;
        for (int slot : SLOTS) {
            i++;
            boolean unlocked = minion.getOwnSlots() >= i;

            int finalI = i;
            set(new GUIClickableItem(slot) {
                @Override
                public void run(InventoryPreClickEvent e, HypixelPlayer p) {
                    SkyBlockPlayer player = (SkyBlockPlayer) p;
                    if (!p.getInventory().getCursorItem().isAir()) {
                        player.sendMessage(Text.key("gui_minion.cant_put_items"));

                        e.setCancelled(true);
                        return;
                    }

                    if (!unlocked) {
                        e.setCancelled(true);
                        return;
                    }

                    ItemQuantifiable item = minion.takeStack(finalI - 1);
                    if (item == null) return;

                    minion.collect(player, item);
                    refreshItems(player);
                }

                @Override
                public ItemStack.Builder getItem(HypixelPlayer p) {
                    if (!unlocked) return ItemStacks.named(Material.WHITE_STAINED_GLASS_PANE, "");

                    if (storedItems.size() < finalI) return ItemStack.builder(Material.AIR);

                    return new NonPlayerItemUpdater(storedItems.get(finalI - 1).getItem()).getUpdatedItem();
                }
            });
        }
    }

    @Override
    public int refreshRate() {
        return 5;
    }

    @Override
    public boolean allowHotkeying() {
        return false;
    }

    @Override
    public void onClose(InventoryCloseEvent e, CloseReason reason) {

    }

    @Override
    public void suddenlyQuit(Inventory inventory, HypixelPlayer player) {

    }

    @Override
    public void onBottomClick(InventoryPreClickEvent e) {

    }
}
