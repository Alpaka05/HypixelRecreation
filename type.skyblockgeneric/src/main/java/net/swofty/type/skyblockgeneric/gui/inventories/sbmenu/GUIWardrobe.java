package net.swofty.type.skyblockgeneric.gui.inventories.sbmenu;

import net.minestom.server.inventory.InventoryType;
import net.minestom.server.inventory.click.Click;
import net.minestom.server.item.ItemStack;
import net.minestom.server.item.Material;
import net.swofty.commons.text.Text;
import net.swofty.type.generic.gui.inventory.ItemStacks;
import net.swofty.type.generic.gui.v2.*;
import net.swofty.type.generic.gui.v2.context.ClickContext;
import net.swofty.type.generic.gui.v2.context.ViewContext;
import net.swofty.type.generic.user.categories.Rank;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointLoadouts;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointWardrobe;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.updater.PlayerItemUpdater;
import net.swofty.type.skyblockgeneric.loadout.LoadoutManager;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.wardrobe.WardrobeService;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.function.ToIntFunction;

public class GUIWardrobe implements StatefulView<GUIWardrobe.WardrobeState> {
    private final Integer selectingLoadout;

    public GUIWardrobe() {
        this.selectingLoadout = null;
    }

    public GUIWardrobe(int selectingLoadout) {
        this.selectingLoadout = selectingLoadout;
    }
    private static final Material[] EMPTY = {
        Material.RED_STAINED_GLASS_PANE, Material.ORANGE_STAINED_GLASS_PANE,
        Material.YELLOW_STAINED_GLASS_PANE, Material.LIME_STAINED_GLASS_PANE,
        Material.GREEN_STAINED_GLASS_PANE, Material.LIGHT_BLUE_STAINED_GLASS_PANE,
        Material.BLUE_STAINED_GLASS_PANE, Material.MAGENTA_STAINED_GLASS_PANE,
        Material.PURPLE_STAINED_GLASS_PANE
    };

    private static final List<Map.Entry<Rank, String>> RANK_NAMES = List.of(
            Map.entry(Rank.VIP, "<a>VIP"), Map.entry(Rank.VIP_PLUS, "<a>VIP<6>+"),
            Map.entry(Rank.MVP, "<b>MVP"), Map.entry(Rank.MVP_PLUS, "<b>MVP<c>+"));

    @Override
    public WardrobeState initialState() {
        return new WardrobeState(0);
    }

    @Override
    public ViewConfiguration<WardrobeState> configuration() {
        return ViewConfiguration.withText((state, _) -> Text.of("Wardrobe ({}/3)", state.page + 1), InventoryType.CHEST_6_ROW);
    }

    @Override
    public void layout(ViewLayout<WardrobeState> layout, WardrobeState state, ViewContext ctx) {
        Components.fill(layout);

        SkyBlockPlayer player = (SkyBlockPlayer) ctx.player();
        DatapointWardrobe.WardrobeData data = WardrobeService.data(player);
        int selectedForLoadout = selectingLoadout == null ? -1
                : LoadoutManager.data(player).getLoadouts()[selectingLoadout].getArmorSet();
        int start = state.page * 9;

        for (int column = 0; column < 9; column++) {
            int setIndex = start + column;
            boolean unlocked = WardrobeService.isUnlocked(setIndex, player.getRank(), data);
            DatapointWardrobe.ArmorSet set = data.getSets()[setIndex];
            for (int piece = 0; piece < 4; piece++) {
                int guiSlot = piece * 9 + column;
                if (!unlocked) {
                    layout.slot(guiSlot, lockedSlot(Material.BLACK_STAINED_GLASS_PANE, setIndex,
                            WardrobeService::rankSlots));
                    continue;
                }
                SkyBlockItem item = set.getPieces()[piece];
                if (data.getEquippedSlot() == setIndex) {
                    int pieceIndex = piece;
                    layout.slot(guiSlot, (s, c) -> {
                            SkyBlockItem worn = ((SkyBlockPlayer) c.player()).getArmor()[pieceIndex];
                            return !WardrobeService.present(worn)
                                ? ItemStack.AIR.builder()
                                : PlayerItemUpdater.playerUpdate((SkyBlockPlayer) c.player(), worn.getItemStack());
                        },
                        (_, c) -> c.player().sendMessage("<c>You cannot modify your equipped armor set!"));
                } else if (selectingLoadout != null && selectedForLoadout == setIndex) {
                    if (!WardrobeService.present(item)) {
                        layout.slot(guiSlot, emptyPiece(setIndex, column, piece));
                    } else {
                        layout.slot(guiSlot,
                                (s, c) -> PlayerItemUpdater.playerUpdate((SkyBlockPlayer) c.player(), item.getItemStack()),
                                (_, c) -> c.player().sendMessage("<c>You cannot modify the armor set selected for this loadout!"));
                    }
                } else if (!WardrobeService.present(item)) {
                    int pieceIndex = piece;
                    layout.slot(guiSlot, emptyPiece(setIndex, column, piece),
                        (_, c) -> placeStoredPiece((SkyBlockPlayer) c.player(), setIndex, pieceIndex, c));
                } else {
                    int pieceIndex = piece;
                    layout.slot(guiSlot,
                        (s, c) -> PlayerItemUpdater.playerUpdate((SkyBlockPlayer) c.player(), item.getItemStack()),
                        (click, c) -> handleStoredPiece(
                            (SkyBlockPlayer) c.player(), setIndex, pieceIndex, click.click(), c));
                }
            }

            int controlSlot = 36 + column;
            if (!unlocked) {
                layout.slot(controlSlot, lockedSlot(Material.RED_DYE, setIndex, WardrobeService::rankSlots));
            } else {
                layout.slot(controlSlot, (s, c) -> selectingLoadout != null && selectedForLoadout == setIndex
                        ? selectedControl(setIndex) : control(setIndex, set, data), (_, c) -> {
                    if (selectingLoadout != null) {
                        if (selectedForLoadout == setIndex) {
                            c.player().sendMessage("<c>This armor set is already selected for the loadout!");
                            return;
                        }
                        selectForLoadout((SkyBlockPlayer) c.player(), setIndex);
                        return;
                    }
                    toggle((SkyBlockPlayer) c.player(), setIndex);
                    c.session(WardrobeState.class).refresh();
                });
            }
        }

        if (state.page > 0) {
            layout.slot(45, ItemStacks.item(Material.ARROW, 1, """
                    <a>Previous Page
                    <e>Page {}""", state.page),
                (_, c) -> {
                    c.session(WardrobeState.class).update(s -> new WardrobeState(s.page - 1));
                });
        }
        Components.back(layout, 48, ctx);
        if (selectingLoadout != null) {
            layout.slot(50, ItemStacks.item(Material.LAVA_BUCKET, 1, """
                            <c>Clear Selection
                            <7>Clears your current selection for
                            <7>this component of your loadout.

                            <e>Click to clear!"""),
                    (_, c) -> clearLoadoutArmor((SkyBlockPlayer) c.player()));
        }
        Components.close(layout, 49);
        if (state.page < 2) {
            layout.slot(53, ItemStacks.item(Material.ARROW, 1, """
                    <a>Next Page
                    <e>Page {}""", state.page + 2),
                (_, c) -> {
                    c.session(WardrobeState.class).update(s -> new WardrobeState(s.page + 1));
                });
        }
        layout.allowHotkey(true);
    }

    @Override
    public boolean onBottomClick(ClickContext<WardrobeState> click, ViewContext ctx) {
        if (!(click.click() instanceof Click.LeftShift) && !(click.click() instanceof Click.RightShift)) {
            return true;
        }

        SkyBlockPlayer player = (SkyBlockPlayer) ctx.player();
        ItemStack clickedStack = player.getInventory().getItemStack(click.slot());
        SkyBlockItem clickedItem = new SkyBlockItem(clickedStack);

        if (!WardrobeService.present(clickedItem)) {
            return false;
        }

        int piece = armorPiece(clickedItem);
        if (piece == -1) {
            player.sendMessage("<c>Only armor can be placed in the Wardrobe!");
            return false;
        }

        DatapointWardrobe.WardrobeData data = WardrobeService.data(player);
        int targetSet = findClosestAvailableSet(player, data, click.state().page, piece);

        if (targetSet == -1) {
            player.sendMessage("<c>There are no available Wardrobe slots for that item!");
            return false;
        }

        ItemStack one = clickedStack.withAmount(1);
        SkyBlockItem stored = new SkyBlockItem(one);

        data.getSets()[targetSet].getPieces()[piece] = stored;

        player.getInventory().setItemStack(click.slot(),
            clickedStack.amount() == 1 ? ItemStack.AIR : clickedStack.withAmount(clickedStack.amount() - 1)
        );

        int pageStart = click.state().page * 9;
        if (targetSet >= pageStart && targetSet < pageStart + 9) {
            int column = targetSet - pageStart;
            int guiSlot = piece * 9 + column;

            ctx.inventory().setItemStack(guiSlot,
                PlayerItemUpdater.playerUpdate(player, one).build()
            );
        }

        WardrobeService.save(player);
        ctx.session(WardrobeState.class).refresh();
        return false;
    }

    private int findClosestAvailableSet(SkyBlockPlayer player, DatapointWardrobe.WardrobeData data,
                                        int page, int piece) {
        int pageStart = page * 9;
        for (int distance = 0; distance < data.getSets().length; distance++) {
            int setIndex = (pageStart + distance) % data.getSets().length;
            if (!WardrobeService.isUnlocked(setIndex, player.getRank(), data)
                    || data.getEquippedSlot() == setIndex || isSelectedForLoadout(player, setIndex)) {
                continue;
            }

            SkyBlockItem stored = data.getSets()[setIndex].getPieces()[piece];
            if (!WardrobeService.present(stored)) {
                return setIndex;
            }
        }
        return -1;
    }

    private int armorPiece(SkyBlockItem item) {
        for (int piece = 0; piece < 4; piece++) {
            if (WardrobeService.accepts(piece, item)) {
                return piece;
            }
        }
        return -1;
    }

    private void toggle(SkyBlockPlayer player, int slot) {
        if (WardrobeService.data(player).getEquippedSlot() == slot) {
            WardrobeService.unequip(player);
        } else if (!WardrobeService.equip(player, slot)) {
            player.sendMessage("<c>You cannot equip an empty wardrobe slot!");
        }
    }

    private void selectForLoadout(SkyBlockPlayer player, int slot) {
        DatapointWardrobe.WardrobeData wardrobe = WardrobeService.data(player);
        DatapointWardrobe.ArmorSet source = wardrobe.getSets()[slot];
        if (source.isEmpty() && wardrobe.getEquippedSlot() != slot) {
            player.sendMessage("<c>You cannot select an empty wardrobe slot!");
            return;
        }
        DatapointLoadouts.Loadout loadout = LoadoutManager.data(player).getLoadouts()[selectingLoadout];
        loadout.setArmorSet(slot);
        LoadoutManager.save(player);
        player.openView(new GUILoadoutEdit(selectingLoadout));
    }

    private void clearLoadoutArmor(SkyBlockPlayer player) {
        DatapointLoadouts.Loadout loadout = LoadoutManager.data(player).getLoadouts()[selectingLoadout];
        loadout.setArmorSet(-1);
        LoadoutManager.save(player);
        player.openView(new GUILoadoutEdit(selectingLoadout));
    }

    private void handleStoredPiece(SkyBlockPlayer player, int setIndex, int piece, Click click, ViewContext ctx) {
        DatapointWardrobe.WardrobeData data = WardrobeService.data(player);
        SkyBlockItem stored = data.getSets()[setIndex].getPieces()[piece];
        if (!WardrobeService.present(stored)) {
            ctx.session(WardrobeState.class).refresh();
            return;
        }

        if (click instanceof Click.LeftShift || click instanceof Click.RightShift) {
            player.addAndUpdateItem(stored);
            data.getSets()[setIndex].getPieces()[piece] = null;
            WardrobeService.save(player);
            ctx.session(WardrobeState.class).refresh();
            return;
        }

        if (!(click instanceof Click.Left) && !(click instanceof Click.Right)) {
            return;
        }

        ItemStack cursor = player.getInventory().getCursorItem();
        if (cursor.isAir()) {
            player.getInventory().setCursorItem(stored.getItemStack());
            data.getSets()[setIndex].getPieces()[piece] = null;
            WardrobeService.save(player);
            ctx.session(WardrobeState.class).refresh();
            return;
        }

        SkyBlockItem cursorItem = new SkyBlockItem(cursor);
        if (!WardrobeService.accepts(piece, cursorItem)) {
            player.sendMessage("<c>That item does not fit in this Wardrobe slot!");
            return;
        }

        data.getSets()[setIndex].getPieces()[piece] = new SkyBlockItem(cursor.withAmount(1));
        if (cursor.amount() == 1) {
            player.getInventory().setCursorItem(stored.getItemStack());
        } else {
            player.getInventory().setCursorItem(cursor.withAmount(cursor.amount() - 1));
            player.addAndUpdateItem(stored);
        }

        WardrobeService.save(player);
        ctx.session(WardrobeState.class).refresh();
    }

    private void placeStoredPiece(SkyBlockPlayer player, int setIndex, int piece, ViewContext ctx) {
        ItemStack cursor = player.getInventory().getCursorItem();
        SkyBlockItem item = new SkyBlockItem(cursor);
        if (!WardrobeService.present(item)) return;

        if (!WardrobeService.accepts(piece, item)) {
            player.sendMessage("<c>That item does not fit in this Wardrobe slot!");
            return;
        }

        ItemStack one = cursor.withAmount(1);
        SkyBlockItem stored = new SkyBlockItem(one);

        WardrobeService.data(player).getSets()[setIndex].getPieces()[piece] = stored;

        int guiSlot = piece * 9 + (setIndex % 9);

        ctx.inventory().setItemStack(guiSlot,
            PlayerItemUpdater.playerUpdate(player, one).build()
        );

        int remaining = cursor.amount() - 1;
        player.getInventory().setCursorItem(
            remaining <= 0 ? ItemStack.AIR : cursor.withAmount(remaining)
        );

        WardrobeService.save(player);
        ctx.session(WardrobeState.class).refresh();
    }

    private ItemStack.Builder control(int index, DatapointWardrobe.ArmorSet set, DatapointWardrobe.WardrobeData data) {
        if (data.getEquippedSlot() == index) {
            return ItemStacks.item(Material.LIME_DYE, 1, """
                    <7>Slot {}: <a>Equipped
                    <7>This wardrobe slot contains your
                    <7>current armor set.

                    <e>Click to unequip this armor set""", index + 1);
        }
        if (set.isEmpty()) {
            return ItemStacks.item(Material.GRAY_DYE, 1, """
                    <7>Slot {}: <c>Empty
                    <7>This wardrobe slot contains no
                    <7>armor.

                    <e>Click to add the set you're
                    <e>wearing""", index + 1);
        }
        if (set.getFirstWorn() > 0) {
            return ItemStacks.item(Material.PINK_DYE, 1, """
                    <7>Slot {}: <a>Ready
                    <7>This wardrobe slot is ready to be
                    <7>equipped.

                    <b>Full Set First Worn
                    <7>{}

                    <e>Click to equip this armor set""",
                    index + 1, new SimpleDateFormat("MMM d, yyyy").format(new Date(set.getFirstWorn())));
        }
        return ItemStacks.item(Material.PINK_DYE, 1, """
                <7>Slot {}: <a>Ready
                <7>This wardrobe slot is ready to be
                <7>equipped.

                <e>Click to equip this armor set""", index + 1);
    }

    static ItemStack.Builder lockedSlot(Material material, int index, ToIntFunction<Rank> slotsOfRank) {
        for (Map.Entry<Rank, String> rank : RANK_NAMES) {
            if (index >= slotsOfRank.applyAsInt(rank.getKey())) continue;
            return ItemStacks.item(material, 1, """
                    <7>Slot {}: <c>Locked
                    <7>This wardrobe slot is locked and
                    <7>cannot be used

                    <c>Requires """ + rank.getValue(), index + 1);
        }
        return ItemStacks.item(material, 1, """
                <7>Slot {}: <c>Locked
                <7>Unlock more slots from:
                <8>▶ <a>Account Upgrades <8>- <6>9 Slots

                <c>Unlock more slots from <d>Elizabeth <c>at
                <c>the <b>Community Center""", index + 1);
    }

    private ItemStack.Builder selectedControl(int index) {
        return ItemStacks.item(Material.LIME_DYE, 1, """
                <7>Slot {}: <a>Selected
                <7>This armor set is selected for the
                <7>loadout you are editing.

                <c>Change the loadout selection before
                <c>modifying this armor set.""", index + 1);
    }

    private ItemStack.Builder emptyPiece(int setIndex, int column, int piece) {
        return ItemStacks.item(EMPTY[column], 1,
                Text.of("<a>Slot {} {}", setIndex + 1, pieceName(piece)),
                List.of(
                        Text.of(piece < 2 ? "<7>Place a {} here to add it to the" : "<7>Place a pair of {} here to add",
                                pieceName(piece).toLowerCase()),
                        Text.of(piece < 2 ? "<7>armor set" : "<7>them to the armor set")));
    }

    private boolean isSelectedForLoadout(SkyBlockPlayer player, int setIndex) {
        return selectingLoadout != null
                && LoadoutManager.data(player).getLoadouts()[selectingLoadout].getArmorSet() == setIndex;
    }

    private static String pieceName(int piece) {
        return switch (piece) {
            case 0 -> "Helmet";
            case 1 -> "Chestplate";
            case 2 -> "Leggings";
            default -> "Boots";
        };
    }

    public record WardrobeState(int page) {
    }
}
