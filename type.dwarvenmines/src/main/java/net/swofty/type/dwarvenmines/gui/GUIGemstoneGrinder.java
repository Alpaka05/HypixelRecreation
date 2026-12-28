package net.swofty.type.dwarvenmines.gui;

import net.minestom.server.component.DataComponents;
import net.minestom.server.event.inventory.InventoryCloseEvent;
import net.minestom.server.event.inventory.InventoryPreClickEvent;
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
import net.minestom.server.inventory.Inventory;
import net.swofty.type.generic.user.HypixelPlayer;
import net.swofty.type.skyblockgeneric.gems.Gemstone;
import net.swofty.type.skyblockgeneric.gems.GemstoneSlots;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.components.GemstoneComponent;
import net.swofty.type.skyblockgeneric.item.updater.PlayerItemUpdater;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class GUIGemstoneGrinder extends HypixelInventoryGUI {
    private final static int[] PRE_SLOTS = {28, 29, 30, 31, 32, 33, 34, 38, 39, 40, 41, 42};
    private static final Map<Integer, int[]> SLOTS = Map.of(
            1, new int[]{31},
            2, new int[]{30, 32},
            3, new int[]{30, 31, 32},
            4, new int[]{29, 30, 32, 33},
            5, new int[]{29, 30, 31, 32, 33}
    );
    private SkyBlockItem item = null;

    public GUIGemstoneGrinder() {
        super("Gemstone Grinder", InventoryType.CHEST_6_ROW);
    }

    @Override
    public void onOpen(InventoryGUIOpenEvent e) {
        fill(FILLER_ITEM);
        set(GUIClickableItem.getCloseItem(49));

        set(new GUIClickableItem(50) {
            @Override
            public void run(InventoryPreClickEvent e, HypixelPlayer player) {
                new GUIGemstoneGuide().open(player);
            }

            @Override
            public ItemStack.Builder getItem(HypixelPlayer player) {
                return ItemStacks.item(Material.REDSTONE_TORCH, """
                        <a>Gemstone Guide
                        <7>Many items can have <d>Gemstones
                        <7>applied to them. Gemstones increase
                        <7>the stats of an item based on the
                        <7>type of Gemstone used.

                        <7>There are several <a>qualities <7>of
                        <7>Gemstones, ranging from <f>Rough <7>to
                        <6>Perfect<7>. The higher the quality, the
                        <7>better the stat!

                        <7>This guide shows the items that can
                        <7>have Gemstones applied to them.

                        <e>Click to view!""");
            }
        });

        updateFromItem(null);
    }

    public void updateFromItem(SkyBlockItem item) {
        this.item = item;

        if (item == null) {
            set(new GUIClickableItem(13) {
                @Override
                public void run(InventoryPreClickEvent e, HypixelPlayer p) {
                    e.setCancelled(true);
                    SkyBlockPlayer player = (SkyBlockPlayer) p;
                    ItemStack stack = player.getInventory().getCursorItem();
                    SkyBlockItem item = new SkyBlockItem(stack);

                    if (stack.get(DataComponents.CUSTOM_NAME) == null) return;
                    if (!item.hasComponent(GemstoneComponent.class)) {
                        player.sendMessage("<c>Only items that can have Gemstones applied to them can be put in the Grinder!");
                        return;
                    }

                    player.getInventory().setCursorItem(ItemStack.AIR);
                    updateFromItem(item);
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

            for (int slot : PRE_SLOTS) {
                set(new GUIItem(slot) {
                    @Override
                    public ItemStack.Builder getItem(HypixelPlayer p) {
                        return ItemStacks.item(Material.GRAY_STAINED_GLASS_PANE, """
                                <d>Gemstone Slot
                                <7>Place an item above to apply
                                <7>Gemstones to it!""");
                    }
                });
            }

            updateItemStacks(getInventory(), getPlayer());
            return;
        }

        clearGemstoneSlots();

        set(new GUIClickableItem(13) {
            @Override
            public void run(InventoryPreClickEvent e, HypixelPlayer p) {
                e.setCancelled(true);
                SkyBlockPlayer player = (SkyBlockPlayer) p;
                ItemStack stack = player.getInventory().getCursorItem();

                if (stack.isAir()) {
                    player.getInventory().setCursorItem(PlayerItemUpdater.playerUpdate(player, item.getItemStack()).build());
                    updateFromItem(null);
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

        List<GemstoneComponent.GemstoneSlot> gemstoneSlots = GemstoneSlots.of(item);
        int[] slotsToPlaceGems = SLOTS.getOrDefault(gemstoneSlots.size(), PRE_SLOTS);
        for (int index = 0; index < gemstoneSlots.size(); index++) {
            int slot = slotsToPlaceGems[index];
            GemstoneComponent.GemstoneSlot gemstoneSlot = gemstoneSlots.get(index);
            ItemType gem = GemstoneSlots.getGem(item, index);

            if (gem != null) {
                set(filledSlot(slot, index, gem));
            } else if (GemstoneSlots.isUnlocked(item, index)) {
                set(emptySlot(slot, gemstoneSlot.slot()));
            } else {
                set(lockedSlot(slot, index, gemstoneSlot));
            }
        }

        updateItemStacks(getInventory(), getPlayer());
    }

    private void clearGemstoneSlots() {
        for (int slot : PRE_SLOTS) {
            set(slot, FILLER_ITEM);
        }
    }

    private GUIItem filledSlot(int slot, int index, ItemType gem) {
        return new GUIClickableItem(slot) {
            @Override
            public void run(InventoryPreClickEvent e, HypixelPlayer player) {
                confirmRemoval(index, gem);
            }

            @Override
            public ItemStack.Builder getItem(HypixelPlayer player) {
                SkyBlockItem appliedGem = new SkyBlockItem(gem);
                List<Text> lore = appliedGem.getLoreText();
                lore.add(Text.empty());
                lore.add(Text.of("<7>Cost to Remove"));
                lore.add(Text.of("<6>{:,} Coins", GemstoneSlots.removalCost(gem)));
                lore.add(Text.empty());
                lore.add(Text.of("<e>Click to remove!"));
                return ItemStacks.lore(PlayerItemUpdater.playerUpdate((SkyBlockPlayer) player, appliedGem.getItemStack()), lore);
            }
        };
    }

    private void confirmRemoval(int index, ItemType gem) {
        clearGemstoneSlots();
        set(new GUIClickableItem(30) {
            @Override
            public void run(InventoryPreClickEvent e, HypixelPlayer player) {
                if (!GemstoneSlots.remove((SkyBlockPlayer) player, item, index)) {
                    player.sendMessage("<c>You don't have enough coins to remove this!");
                }
                updateFromItem(item);
            }

            @Override
            public ItemStack.Builder getItem(HypixelPlayer player) {
                return ItemStacks.item(Material.LIME_TERRACOTTA, 1, Text.of("<a>Confirm"), List.of(
                        Text.of("<7>Removing: {}", new SkyBlockItem(gem).getDisplayNameText()),
                        Text.of("<7>Cost: <6>{:,} Coins", GemstoneSlots.removalCost(gem))));
            }
        });
        set(new GUIClickableItem(32) {
            @Override
            public void run(InventoryPreClickEvent e, HypixelPlayer player) {
                updateFromItem(item);
            }

            @Override
            public ItemStack.Builder getItem(HypixelPlayer player) {
                return ItemStacks.item(Material.RED_TERRACOTTA, 1, Text.of("<c>Cancel"), List.of());
            }
        });
        updateItemStacks(getInventory(), getPlayer());
    }

    private static GUIItem emptySlot(int slot, Gemstone.Slots gemSlot) {
        return new GUIItem(slot) {
            @Override
            public ItemStack.Builder getItem(HypixelPlayer player) {
                List<Text> lore = new ArrayList<>();
                if (gemSlot.getValidGemstones().size() > 1) {
                    lore.add(Text.of("<7>Click <a>any Gemstone <7>of any quality in"));
                    lore.add(Text.of("<7>your inventory to apply it to this item!"));
                    lore.add(Text.empty());
                    lore.add(Text.of("<7>Applicable Gemstones"));
                    lore.addAll(applicableGemstones(gemSlot));
                } else {
                    Gemstone gemstone = gemSlot.getValidGemstones().getFirst();
                    lore.add(Text.of("<7>Click a <color:{}>{} Gemstone <7>of any",
                            gemstone.getColor(), StringUtility.toNormalCase(gemstone.name())));
                    lore.add(Text.of("<7>quality in your inventory to apply it"));
                    lore.add(Text.of("<7>to this item!"));
                }
                return ItemStacks.item(gemSlot.paneColor, 1, slotTitle(gemSlot), lore);
            }
        };
    }

    private GUIItem lockedSlot(int slot, int index, GemstoneComponent.GemstoneSlot gemstoneSlot) {
        Gemstone.Slots gemSlot = gemstoneSlot.slot();
        return new GUIClickableItem(slot) {
            @Override
            public void run(InventoryPreClickEvent e, HypixelPlayer player) {
                if (!GemstoneSlots.unlock((SkyBlockPlayer) player, item, index)) {
                    player.sendMessage("<c>You don't have the required items!");
                    return;
                }
                updateFromItem(item);
            }

            @Override
            public ItemStack.Builder getItem(HypixelPlayer player) {
                List<Text> lore = new ArrayList<>();
                lore.add(Text.of("<7>This slot is locked! Purchasing this"));
                lore.add(Text.of("<7>slot allows you to apply a"));
                lore.add(Text.of("<color:{}>{} {} Gemstone <7>to it!",
                        gemSlot.getColor(), gemSlot.getSymbol(), gemSlot.getName()));
                lore.add(Text.empty());

                if (gemSlot.getValidGemstones().size() > 1) {
                    lore.addAll(applicableGemstones(gemSlot));
                    lore.add(Text.empty());
                }

                lore.add(Text.of("<7>Cost"));
                if (gemstoneSlot.unlockPrice() > 0) {
                    lore.add(Text.of("<6>{:,} Coins", gemstoneSlot.unlockPrice()));
                }
                for (GemstoneComponent.ItemRequirement requirement : gemstoneSlot.itemRequirements()) {
                    lore.add(Text.of("{} <8>x{}",
                            new SkyBlockItem(requirement.itemId()).getDisplayNameText(), requirement.amount()));
                }
                lore.add(Text.empty());
                lore.add(Text.of("<e>Click to unlock!"));

                return ItemStacks.item(Material.GRAY_STAINED_GLASS_PANE, 1, slotTitle(gemSlot), lore);
            }
        };
    }

    private static Text slotTitle(Gemstone.Slots gemSlot) {
        return Text.of("<color:{}>{} {} Gemstone Slot", gemSlot.getColor(), gemSlot.getSymbol(), gemSlot.getName());
    }

    private static List<Text> applicableGemstones(Gemstone.Slots gemSlot) {
        return gemSlot.getValidGemstones().stream()
                .map(gemstone -> Text.of("<color:{}>{} Gemstone", gemstone.getColor(),
                        StringUtility.toNormalCase(gemstone.name())))
                .toList();
    }

    @Override
    public boolean allowHotkeying() {
        return false;
    }

    @Override
    public void onBottomClick(InventoryPreClickEvent e) {
        if (item == null) return;
        e.setCancelled(true);
        ItemStack stack = e.getClickedItem();
        if (stack.isAir()) return;

        SkyBlockPlayer player = (SkyBlockPlayer) e.getPlayer();
        ItemType gem = new SkyBlockItem(stack).getAttributeHandler().getPotentialType();
        int index = GemstoneSlots.findEmptySlot(item, gem);
        if (index == -1 || !GemstoneSlots.apply(player, item, index, gem)) {
            player.sendMessage("<c>You cannot apply that to this item!");
            return;
        }
        player.getInventory().setItemStack(e.getSlot(), stack.consume(1));
        updateFromItem(item);
    }

    @Override
    public void onClose(InventoryCloseEvent e, CloseReason reason) {
        SkyBlockPlayer player = (SkyBlockPlayer) e.getPlayer();
        if (item != null) player.addAndUpdateItem(item);
    }

    @Override
    public void suddenlyQuit(Inventory inventory, HypixelPlayer player) {
        if (item != null) ((SkyBlockPlayer) player).addAndUpdateItem(item);
    }
}
