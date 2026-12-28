package net.swofty.type.skyblockgeneric.gui.inventories;

import lombok.SneakyThrows;
import net.minestom.server.component.DataComponents;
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
import net.swofty.type.generic.gui.inventory.item.GUIClickableItem;
import net.swofty.type.generic.gui.inventory.item.GUIItem;
import net.swofty.type.generic.user.HypixelPlayer;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentType;
import net.swofty.type.skyblockgeneric.enchantment.SkyBlockEnchantment;
import net.swofty.type.skyblockgeneric.enchantment.abstr.ConflictingEnch;
import net.swofty.type.skyblockgeneric.enchantment.abstr.Ench;
import net.swofty.type.skyblockgeneric.item.ItemAttributeHandler;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.components.EnchantableComponent;
import net.swofty.type.skyblockgeneric.item.updater.PlayerItemUpdater;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.utility.groups.EnchantItemGroups;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.TreeSet;

public class GUIEnchantmentTable extends HypixelInventoryGUI {
    private static final int[] PAGINATED_SLOTS_LIST_ENCHANTS = new int[]{
            12, 13, 14, 15, 16,
            21, 22, 23, 24, 25,
            30, 31, 32, 33, 34,
    };
    private static final int[] PAGINATED_SLOTS_LIST_LEVELS = new int[]{
            21, 22, 23, 24, 25,
            30, 31, 32, 33, 34,
    };

    private static final int PREVIOUS_PAGE_SLOT = 17;
    private static final int NEXT_PAGE_SLOT = 35;

    private int page = 0;

    public GUIEnchantmentTable() {
        super(Text.key("gui_enchantment.title"), InventoryType.CHEST_6_ROW);
    }

    @Override
    public void onOpen(InventoryGUIOpenEvent e) {
        fill(Material.BLACK_STAINED_GLASS_PANE, "");
        set(GUIClickableItem.getCloseItem(49));

        set(new GUIItem(50) {
            @Override
            public ItemStack.Builder getItem(HypixelPlayer p) {
                return ItemStacks.item(Material.BOOK, 1, Text.key("gui_enchantment.enchantments_guide"),
                        Text.keyLines("gui_enchantment.enchantments_guide.lore"));
            }
        });

        set(new GUIItem(28) {
            @Override
            public ItemStack.Builder getItem(HypixelPlayer p) {
                return ItemStacks.item(Material.ENCHANTING_TABLE, 1, Text.key("gui_enchantment.enchant_item_label"),
                        Text.keyLines("gui_enchantment.enchant_item_label.lore"));
            }
        });

        updateFromItem(null, null);
    }

    @SneakyThrows
    public void updateFromItem(SkyBlockItem item, EnchantmentType selected) {
        setTitle(selected == null
            ? Text.key("gui_enchantment.title")
            : Text.key("gui_enchantment.title_selected", selected.getName()));

        Arrays.stream(PAGINATED_SLOTS_LIST_ENCHANTS).forEach(slot -> set(slot, ItemStacks.named(
                Material.BLACK_STAINED_GLASS_PANE, "<7> "
        )));
        for (int slot : new int[]{PREVIOUS_PAGE_SLOT, NEXT_PAGE_SLOT, 45}) {
            set(slot, ItemStacks.named(Material.BLACK_STAINED_GLASS_PANE, "<7> "));
        }

        if (item == null) {
            set(new GUIItem(23) {
                @Override
                public ItemStack.Builder getItem(HypixelPlayer p) {
                    return ItemStacks.item(Material.GRAY_DYE, 1, Text.key("gui_enchantment.place_item"),
                            Text.keyLines("gui_enchantment.place_item.lore"));
                }
            });

            set(new GUIClickableItem(19) {
                @Override
                public void run(InventoryPreClickEvent e, HypixelPlayer p) {
                    SkyBlockPlayer player = (SkyBlockPlayer) p;
                    ItemStack stack = player.getInventory().getCursorItem();

                    if (stack.get(DataComponents.CUSTOM_NAME) == null) return;

                    e.setCancelled(true);
                    SkyBlockItem item = new SkyBlockItem(stack);
                    player.getInventory().setCursorItem(ItemStack.AIR);
                    page = 0;
                    updateFromItem(item, null);
                }

                @Override
                public boolean canPickup() {
                    return true;
                }

                @Override
                public ItemStack.Builder getItem(HypixelPlayer p) {
                    return ItemStack.builder(Material.AIR);
                }
            });

            updateItemStacks(getInventory(), getPlayer());
            return;
        }

        set(new GUIClickableItem(19) {
            @Override
            public void run(InventoryPreClickEvent e, HypixelPlayer p) {
                SkyBlockPlayer player = (SkyBlockPlayer) p;
                ItemStack stack = player.getInventory().getCursorItem();

                if (stack == ItemStack.AIR) {
                    e.setCancelled(true);
                    player.getInventory().setCursorItem(PlayerItemUpdater.playerUpdate(player, item.getItemStack()).build());
                    updateFromItem(null, null);
                }
            }

            @Override
            public boolean canPickup() {
                return true;
            }

            @Override
            public ItemStack.Builder getItem(HypixelPlayer p) {
                SkyBlockPlayer player = (SkyBlockPlayer) p;
                return PlayerItemUpdater.playerUpdate(player, item.getItemStack());
            }
        });

        ItemType type = item.getAttributeHandler().getPotentialType();
        if (item.getItemStack().amount() > 1 || type == null || !(item.hasComponent(EnchantableComponent.class))) {
            set(new GUIItem(23) {
                @Override
                public ItemStack.Builder getItem(HypixelPlayer p) {
                    return ItemStacks.item(Material.RED_DYE, 1, Text.key("gui_enchantment.invalid_item"),
                            List.of(Text.key("gui_enchantment.invalid_item.lore")));
                }
            });

            updateItemStacks(getInventory(), getPlayer());
            return;
        }

        List<EnchantItemGroups> enchantItemGroups = item.getComponent(EnchantableComponent.class).getEnchantItemGroups();
        List<EnchantmentType> enchantments = Arrays.stream(EnchantmentType.values())
                .filter(enchantmentType -> enchantmentType.getEnch().getGroups().stream().anyMatch(enchantItemGroups::contains))
                .filter(enchantmentType -> enchantmentType.getEnchFromTable() != null
                        || item.getAttributeHandler().hasEnchantment(enchantmentType))
                .toList();

        if (enchantments.isEmpty()) {
            set(new GUIItem(23) {
                @Override
                public ItemStack.Builder getItem(HypixelPlayer p) {
                    return ItemStacks.item(Material.RED_DYE, 1, Text.key("gui_enchantment.cannot_enchant"),
                            List.of(Text.key("gui_enchantment.cannot_enchant.lore")));
                }
            });
            updateItemStacks(getInventory(), getPlayer());
            return;
        }

        if (selected == null) {
            int pageSize = PAGINATED_SLOTS_LIST_ENCHANTS.length;
            if (page > 0) setPageButton(PREVIOUS_PAGE_SLOT, "gui_common.previous_page", item, page - 1);
            if ((page + 1) * pageSize < enchantments.size()) {
                setPageButton(NEXT_PAGE_SLOT, "gui_common.next_page", item, page + 1);
            }

            int i = 0;
            for (EnchantmentType enchantmentType : enchantments.stream().skip((long) page * pageSize).limit(pageSize).toList()) {
                int requiredLevel = enchantmentType.getEnch().getRequiredEnchantingLevel();
                int finalI = i;
                set(new GUIClickableItem(PAGINATED_SLOTS_LIST_ENCHANTS[finalI]) {
                    @Override
                    public void run(InventoryPreClickEvent e, HypixelPlayer p) {
                        SkyBlockPlayer player = (SkyBlockPlayer) p;
                        if (!canUse(player, enchantmentType)) {
                            player.sendMessage(Text.key("gui_enchantment.requires_enchanting_level", requiredLevel));
                            return;
                        }

                        updateFromItem(item, enchantmentType);
                    }

                    @Override
                    public ItemStack.Builder getItem(HypixelPlayer p) {
                        SkyBlockPlayer player = (SkyBlockPlayer) p;
                        ItemAttributeHandler itemAttributeHandler = item.getAttributeHandler();

                        List<Text> lore = new ArrayList<>(Text.of("<7><wrap:30>{}</wrap>",
                                Text.parseLenient(enchantmentType.getDescription(
                                        enchantmentType.getEnch().getLevelsToApply(player).minimumLevel(), player))).lines());
                        lore.add(Text.of("<a> "));

                        if (itemAttributeHandler.hasEnchantment(enchantmentType)) {
                            lore.add(Text.of("<a>  {} {:roman} <l>✓",
                                    enchantmentType.getName(),
                                    itemAttributeHandler.getEnchantment(enchantmentType).level()));
                        } else {
                            lore.add(Text.of("<c>  {} <l>✖", enchantmentType.getName()));
                        }

                        lore.add(Text.of("<a> "));

                        if (!canUse(player, enchantmentType)) {
                            lore.add(Text.key("gui_enchantment.requires_enchanting_level", requiredLevel));
                        } else {
                            lore.add(Text.key("gui_enchantment.click_to_view"));
                        }

                        return ItemStacks.item(Material.ENCHANTED_BOOK, 1,
                                Text.of("<a>{}", enchantmentType.getName()),
                                lore
                        );
                    }
                });
                i++;
            }
            updateItemStacks(getInventory(), getPlayer());
            return;
        }

        Ench.ApplyLevels costs = selected.getEnch().getLevelsToApply((SkyBlockPlayer) getPlayer());
        int hasLevel = item.getAttributeHandler().hasEnchantment(selected)
                ? item.getAttributeHandler().getEnchantment(selected).level() : 0;
        TreeSet<Integer> levels = new TreeSet<>();
        if (selected.getEnchFromTable() != null) {
            levels.addAll(selected.getEnchFromTable().getLevelsFromTableToApply((SkyBlockPlayer) getPlayer())
                    .levelsFromTableToApply().keySet());
        }
        if (costs.levelsFromTableToApply().containsKey(hasLevel)) levels.add(hasLevel);

        for (int level : levels) {
            int finalLevel = level;
            int finalHasLevel = hasLevel;
            int levelCost = costs.get(level);
            set(new GUIClickableItem(PAGINATED_SLOTS_LIST_LEVELS[finalLevel - 1]) {

                @Override
                public ItemStack.Builder getItem(HypixelPlayer p) {
                    SkyBlockPlayer player = (SkyBlockPlayer) p;
                    List<Text> lore = new ArrayList<>(Text.of("<7><wrap:30>{}</wrap>",
                            Text.parseLenient(selected.getDescription(finalLevel, player))).lines());

                    lore.add(Text.of("<a> "));

                    if (selected.getEnch() instanceof ConflictingEnch conflictingEnch) {
                        for (EnchantmentType enchantmentType : conflictingEnch.getConflictingEnchantments()) {
                            if (item.getAttributeHandler().hasEnchantment(enchantmentType)) {
                                lore.add(Text.key("gui_enchantment.warning_remove_conflicting", enchantmentType.getName()));
                                break;
                            }
                        }
                    }

                    if (finalHasLevel == finalLevel) {
                        lore.addAll(Text.keyLines("gui_enchantment.already_present"));
                        lore.add(Text.of("<a> "));
                    }

                    lore.add(Text.key("gui_enchantment.cost_label"));

                    if (finalHasLevel > finalLevel) {
                        if (levelCost > player.getLevel())
                            lore.add(Text.key("gui_enchantment.cost_exp_levels_fail", levelCost));
                        else
                            lore.add(Text.key("gui_enchantment.cost_exp_levels_pass", levelCost));

                        lore.add(Text.of("<a> "));
                        lore.add(Text.key("gui_enchantment.higher_level_present"));
                        return ItemStacks.item(Material.GRAY_DYE, 1,
                                Text.of("<9>{} {:roman}", selected.getName(), finalLevel),
                                lore
                        );
                    }

                    if (levelCost > player.getLevel()) {
                        lore.add(Text.key("gui_enchantment.cost_exp_levels_fail", levelCost));
                        lore.add(Text.of("<a> "));
                        lore.add(Text.key("gui_enchantment.insufficient_levels"));
                    } else {
                        lore.add(Text.key("gui_enchantment.cost_exp_levels_pass", levelCost));
                        lore.add(Text.of("<a> "));
                        if (finalHasLevel >= finalLevel) {
                            lore.add(Text.key("gui_enchantment.click_to_remove"));
                        } else {
                            lore.add(Text.key("gui_enchantment.click_to_enchant"));
                        }
                    }

                    return ItemStacks.item(Material.ENCHANTED_BOOK, 1,
                            Text.of("<9>{} {:roman}", selected.getName(), finalLevel),
                            lore
                    );
                }

                @Override
                public void run(InventoryPreClickEvent e, HypixelPlayer p) {
                    SkyBlockPlayer player = (SkyBlockPlayer) p;
                    if (e.getClickedItem().material() == Material.GRAY_DYE)
                        return;

                    if (enchant(player, item, selected, finalLevel, levelCost)) updateFromItem(item, selected);
                }
            });
        }

        set(new GUIClickableItem(45) {
            @Override
            public void run(InventoryPreClickEvent e, HypixelPlayer p) {
                updateFromItem(item, null);
            }

            @Override
            public ItemStack.Builder getItem(HypixelPlayer p) {
                return ItemStacks.item(Material.ARROW, 1, Text.key("gui_enchantment.go_back"), List.of());
            }
        });

        updateItemStacks(getInventory(), getPlayer());
    }

    /** Applies an enchantment, or takes it off if the item already has that level. Both cost the experience levels. */
    public static boolean enchant(SkyBlockPlayer player, SkyBlockItem item, EnchantmentType selected, int level, int levelCost) {
        ItemAttributeHandler handler = item.getAttributeHandler();
        String itemName = StringUtility.toNormalCase(handler.getTypeAsString());

        if (player.getLevel() < levelCost) {
            player.sendMessage(Text.key("gui_enchantment.insufficient_levels_message"));
            return false;
        }

        SkyBlockEnchantment present = handler.getEnchantment(selected);
        if (present == null || present.level() < level) {
            handler.applyEnchantment(new SkyBlockEnchantment(selected, level));
            player.sendMessage(Text.key("gui_enchantment.enchanted_message", itemName, selected.getName(), StringUtility.getAsRomanNumeral(level)));
        } else {
            handler.removeEnchantment(selected);
            player.sendMessage(Text.key("gui_enchantment.removed_message", selected.getName(), itemName));
        }
        player.getEnchantmentHandler().spendLevels(levelCost);
        return true;
    }

    @Override
    public boolean allowHotkeying() {
        return false;
    }

    @Override
    public void onClose(InventoryCloseEvent e, CloseReason reason) {
        ((SkyBlockPlayer) e.getPlayer()).addAndUpdateItem(new SkyBlockItem(e.getInventory().getItemStack(19)));
    }

    @Override
    public void suddenlyQuit(Inventory inventory, HypixelPlayer p) {
        SkyBlockPlayer player = (SkyBlockPlayer) p;
        player.addAndUpdateItem(new SkyBlockItem(inventory.getItemStack(19)));
    }

    @Override
    public void onBottomClick(InventoryPreClickEvent e) {
    }

    private void setPageButton(int slot, String nameKey, SkyBlockItem item, int targetPage) {
        set(new GUIClickableItem(slot) {
            @Override
            public void run(InventoryPreClickEvent e, HypixelPlayer p) {
                page = targetPage;
                updateFromItem(item, null);
            }

            @Override
            public ItemStack.Builder getItem(HypixelPlayer p) {
                return ItemStacks.item(Material.ARROW, 1, Text.key(nameKey), List.of());
            }
        });
    }

    private static boolean canUse(SkyBlockPlayer player, EnchantmentType type) {
        return new SkyBlockEnchantment(type, 1).isUsableBy(player);
    }
}
