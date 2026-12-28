package net.swofty.type.skyblockgeneric.gui.inventories.sbmenu;

import net.minestom.server.inventory.InventoryType;
import net.minestom.server.inventory.click.Click;
import net.minestom.server.item.ItemStack;
import net.minestom.server.item.Material;
import net.swofty.commons.text.Text;
import net.swofty.type.generic.gui.inventory.ItemStacks;
import net.swofty.type.generic.gui.v2.Components;
import net.swofty.type.generic.gui.v2.StatefulView;
import net.swofty.type.generic.gui.v2.ViewConfiguration;
import net.swofty.type.generic.gui.v2.ViewLayout;
import net.swofty.type.generic.gui.v2.context.ClickContext;
import net.swofty.type.generic.gui.v2.context.ViewContext;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointLoadouts;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.updater.PlayerItemUpdater;
import net.swofty.type.skyblockgeneric.loadout.LoadoutManager;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.wardrobe.WardrobeService;

import java.util.List;

public class GUIEquipmentSets implements StatefulView<GUIEquipmentSets.EquipmentState> {
    private static final Material[] COLORS = {
            Material.RED_STAINED_GLASS_PANE, Material.ORANGE_STAINED_GLASS_PANE,
            Material.YELLOW_STAINED_GLASS_PANE, Material.LIME_STAINED_GLASS_PANE,
            Material.GREEN_STAINED_GLASS_PANE, Material.LIGHT_BLUE_STAINED_GLASS_PANE,
            Material.BLUE_STAINED_GLASS_PANE, Material.MAGENTA_STAINED_GLASS_PANE,
            Material.PURPLE_STAINED_GLASS_PANE
    };
    private static final String[] COMPONENTS = {"Necklace", "Cloak", "Belt", "Gloves/Bracelet"};
    private final Integer selectingLoadout;

    public GUIEquipmentSets() {
        this.selectingLoadout = null;
    }

    public GUIEquipmentSets(int selectingLoadout) {
        this.selectingLoadout = selectingLoadout;
    }

    @Override
    public EquipmentState initialState() {
        return new EquipmentState(0);
    }

    @Override
    public ViewConfiguration<EquipmentState> configuration() {
        return ViewConfiguration.withText((state, _) -> Text.of("Equipment Sets ({}/2)", state.page + 1), InventoryType.CHEST_6_ROW);
    }

    @Override
    public void layout(ViewLayout<EquipmentState> layout, EquipmentState state, ViewContext ctx) {
        Components.close(layout, 49);
        SkyBlockPlayer player = (SkyBlockPlayer) ctx.player();
        int start = state.page * 9;
        int unlocked = LoadoutManager.unlockedEquipmentSets(player);

        for (int column = 0; column < 9; column++) {
            int setIndex = start + column;
            boolean available = setIndex < unlocked;
            for (int row = 0; row < 4; row++) {
                int guiSlot = row * 9 + column;
                int equipmentComponent = row;
                if (!available) {
                    layout.slot(guiSlot, GUIWardrobe.lockedSlot(Material.BLACK_STAINED_GLASS_PANE, setIndex,
                            WardrobeService::equipmentRankSlots));
                } else {
                    layout.slot(guiSlot, (s, c) -> equipmentPiece((SkyBlockPlayer) c.player(), setIndex, equipmentComponent),
                            (click, c) -> editPiece((SkyBlockPlayer) c.player(), setIndex, equipmentComponent, click.click(), c));
                }
            }
            if (available) {
                layout.slot(36 + column, (s, c) -> control((SkyBlockPlayer) c.player(), setIndex),
                        (_, c) -> clickControl((SkyBlockPlayer) c.player(), setIndex, c));
            } else {
                layout.slot(36 + column, GUIWardrobe.lockedSlot(Material.RED_DYE, setIndex,
                        WardrobeService::equipmentRankSlots));
            }
        }

        if (state.page > 0) {
            layout.slot(45, ItemStacks.item(Material.ARROW, 1, """
                            <a>Previous Page
                            <e>Page 1"""),
                    (_, c) -> c.session(EquipmentState.class).update(s -> new EquipmentState(0)));
        }
        if (state.page < 1) {
            layout.slot(53, ItemStacks.item(Material.ARROW, 1, """
                            <a>Next Page
                            <e>Page 2"""),
                    (_, c) -> c.session(EquipmentState.class).update(s -> new EquipmentState(1)));
        }
        if (selectingLoadout == null) {
            Components.back(layout, 48, ctx);
            return;
        }
        layout.slot(48, ItemStacks.item(Material.ARROW, 1, """
                <a>Go Back
                <7>To Loadout {}""", selectingLoadout + 1), (_, c) -> c.pop());
        layout.slot(50, ItemStacks.item(Material.LAVA_BUCKET, 1, """
                        <c>Clear Selection
                        <7>Clears your current selection for
                        <7>this component of your loadout.

                        <e>Click to clear!"""),
                (_, c) -> select((SkyBlockPlayer) c.player(), -1));
    }

    @Override
    public boolean onBottomClick(ClickContext<EquipmentState> click, ViewContext ctx) {
        if (!(click.click() instanceof Click.LeftShift) && !(click.click() instanceof Click.RightShift)) return true;

        SkyBlockPlayer player = (SkyBlockPlayer) ctx.player();
        ItemStack clicked = player.getInventory().getItemStack(click.slot());
        SkyBlockItem item = new SkyBlockItem(clicked);
        for (int piece = 0; piece < 4; piece++) {
            if (!LoadoutManager.acceptsEquipment(piece, item)) continue;
            DatapointLoadouts.EquipmentSet target = freeSet(player, click.state().page, piece);
            if (target == null) break;
            target.getPieces()[piece] = new SkyBlockItem(clicked.withAmount(1));
            player.getInventory().setItemStack(click.slot(), clicked.withAmount(clicked.amount() - 1));
            LoadoutManager.save(player);
            ctx.session(EquipmentState.class).refresh();
            break;
        }
        return false;
    }

    private static DatapointLoadouts.EquipmentSet freeSet(SkyBlockPlayer player, int page, int piece) {
        DatapointLoadouts.LoadoutsData data = LoadoutManager.data(player);
        int end = Math.min(LoadoutManager.unlockedEquipmentSets(player), page * 9 + 9);
        for (int i = page * 9; i < end; i++) {
            if (i != data.getEquippedEquipmentSet() && !WardrobeService.present(data.getEquipmentSets()[i].getPieces()[piece])) {
                return data.getEquipmentSets()[i];
            }
        }
        return null;
    }

    private ItemStack.Builder control(SkyBlockPlayer player, int setIndex) {
        DatapointLoadouts.LoadoutsData data = LoadoutManager.data(player);
        boolean equipped = data.getEquippedEquipmentSet() == setIndex;
        if (selectingLoadout != null) {
            if (data.getLoadouts()[selectingLoadout].getEquipmentSet() == setIndex) {
                return ItemStacks.item(Material.LIME_DYE, 1, "<7>Slot {}: <a>Selected", setIndex + 1);
            }
            if (equipped || !data.getEquipmentSets()[setIndex].isEmpty()) {
                return ItemStacks.item(Material.GRAY_DYE, 1, """
                        Slot {}:<a> Ready
                        <7>This slot is ready to be selected.

                        <e>Click to equip to loadout!""", setIndex + 1);
            }
        }
        if (equipped) {
            return ItemStacks.item(Material.LIME_DYE, 1, """
                    <7>Slot {}: <a>Equipped
                    <7>This wardrobe slot contains your
                    <7>current equipment set.

                    <e>Click to unequip this equipment set""", setIndex + 1);
        }
        if (data.getEquipmentSets()[setIndex].isEmpty()) {
            return ItemStacks.item(Material.GRAY_DYE, 1, """
                    <7>Slot {}: <c>Empty
                    <7>This wardrobe slot contains no
                    <7>equipment.

                    <e>Click to add the set you're
                    <e>wearing""", setIndex + 1);
        }
        return ItemStacks.item(Material.PINK_DYE, 1, """
                <7>Slot {}: <a>Ready
                <7>This wardrobe slot is ready to be
                <7>equipped.

                <e>Click to equip this equipment set""", setIndex + 1);
    }

    private void clickControl(SkyBlockPlayer player, int setIndex, ViewContext ctx) {
        DatapointLoadouts.LoadoutsData data = LoadoutManager.data(player);
        if (selectingLoadout != null) {
            if (data.getEquippedEquipmentSet() != setIndex && data.getEquipmentSets()[setIndex].isEmpty()) {
                player.sendMessage("<c>You cannot select an empty wardrobe slot!");
                return;
            }
            select(player, setIndex);
            return;
        }
        if (data.getEquippedEquipmentSet() == setIndex) {
            LoadoutManager.unequipEquipmentSet(player);
        } else if (!LoadoutManager.equipEquipmentSet(player, setIndex)) {
            player.sendMessage("<c>You cannot equip an empty wardrobe slot!");
        }
        ctx.session(EquipmentState.class).refresh();
    }

    private ItemStack.Builder equipmentPiece(SkyBlockPlayer player, int setIndex, int equipmentComponent) {
        DatapointLoadouts.LoadoutsData data = LoadoutManager.data(player);
        SkyBlockItem item = data.getEquippedEquipmentSet() == setIndex
                ? LoadoutManager.currentEquipment(player, equipmentComponent)
                : data.getEquipmentSets()[setIndex].getPieces()[equipmentComponent];
        if (WardrobeService.present(item)) return PlayerItemUpdater.playerUpdate(player, item.getItemStack());
        List<Text> lore = switch (equipmentComponent) {
            case 0 -> List.of(Text.of("<7>Place a necklace here to add it to"), Text.of("<7>this set."));
            case 1 -> List.of(Text.of("<7>Place a cloak here to add it to this"), Text.of("<7>set."));
            case 2 -> List.of(Text.of("<7>Place a belt here to add it to this set."));
            default -> List.of(Text.of("<7>Place a pair of gloves or a bracelet"), Text.of("<7>here to add it to this set."));
        };
        return ItemStacks.item(COLORS[setIndex % 9], 1,
                Text.of("<a>Slot {} {}", setIndex + 1, COMPONENTS[equipmentComponent]), lore);
    }

    private void editPiece(SkyBlockPlayer player, int setIndex, int equipmentComponent, Click click, ViewContext ctx) {
        DatapointLoadouts.LoadoutsData data = LoadoutManager.data(player);
        if (data.getEquippedEquipmentSet() == setIndex) {
            player.sendMessage("<c>You cannot modify your equipped equipment set!");
            return;
        }
        SkyBlockItem[] pieces = data.getEquipmentSets()[setIndex].getPieces();
        SkyBlockItem stored = pieces[equipmentComponent];
        ItemStack cursor = player.getInventory().getCursorItem();
        if (click instanceof Click.LeftShift || click instanceof Click.RightShift) {
            if (!WardrobeService.present(stored)) return;
            pieces[equipmentComponent] = null;
            player.addAndUpdateItem(stored);
        } else if (!(click instanceof Click.Left) && !(click instanceof Click.Right)) {
            return;
        } else if (cursor.isAir()) {
            if (!WardrobeService.present(stored)) return;
            pieces[equipmentComponent] = null;
            player.getInventory().setCursorItem(stored.getItemStack());
        } else {
            if (!LoadoutManager.acceptsEquipment(equipmentComponent, new SkyBlockItem(cursor))) {
                player.sendMessage("<c>That item does not fit in this equipment slot!");
                return;
            }
            pieces[equipmentComponent] = new SkyBlockItem(cursor.withAmount(1));
            player.getInventory().setCursorItem(cursor.withAmount(cursor.amount() - 1));
            if (WardrobeService.present(stored)) player.addAndUpdateItem(stored);
        }
        LoadoutManager.save(player);
        ctx.session(EquipmentState.class).refresh();
    }

    private void select(SkyBlockPlayer player, int setIndex) {
        LoadoutManager.data(player).getLoadouts()[selectingLoadout].setEquipmentSet(setIndex);
        LoadoutManager.save(player);
        player.openView(new GUILoadoutEdit(selectingLoadout));
    }

    public record EquipmentState(int page) {
    }
}
