package net.swofty.type.skyblockgeneric.gui.inventories;

import net.minestom.server.event.inventory.InventoryPreClickEvent;
import net.minestom.server.inventory.InventoryType;
import net.minestom.server.inventory.click.Click;
import net.minestom.server.item.ItemStack;
import net.minestom.server.item.Material;
import net.minestom.server.tag.Tag;
import net.swofty.commons.StringUtility;
import net.swofty.commons.text.Text;
import net.swofty.type.generic.gui.inventory.HypixelInventoryGUI;
import net.swofty.type.generic.gui.inventory.ItemStacks;
import net.swofty.type.generic.gui.inventory.item.GUIClickableItem;
import net.swofty.type.generic.user.HypixelPlayer;
import net.swofty.type.skyblockgeneric.furniture.FurniturePlacement;
import net.swofty.type.skyblockgeneric.furniture.HologramSettings;
import net.swofty.type.skyblockgeneric.furniture.IslandFurnitureManager;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.UUID;
import java.util.function.UnaryOperator;

/** Edits a placed Hologram. The text of a line is typed with /hgl after choosing it here. */
public class GUIHologram extends HypixelInventoryGUI {
    private static final Tag<EditedLine> EDITED_LINE = Tag.Transient("hologram_edited_line");
    private static final int FIRST_LINE_SLOT = 10;

    private record EditedLine(UUID placement, int line) {
    }

    private final UUID placement;

    public GUIHologram(UUID placement) {
        super("Hologram", InventoryType.CHEST_4_ROW);
        this.placement = placement;
    }

    @Override
    public void onOpen(InventoryGUIOpenEvent e) {
        FurniturePlacement placed = manager((SkyBlockPlayer) e.player()).getPlacement(placement);
        if (placed == null) return;
        HologramSettings settings = HologramSettings.of(placed);
        fill(ItemStacks.filler(Material.BLACK_STAINED_GLASS_PANE));
        set(GUIClickableItem.getCloseItem(31));

        for (int index = 0; index < HologramSettings.LINES; index++) {
            int line = index;
            set(new GUIClickableItem(FIRST_LINE_SLOT + line) {
                @Override
                public ItemStack.Builder getItem(HypixelPlayer p) {
                    String text = settings.lines().get(line);
                    return ItemStacks.item(Material.NAME_TAG, """
                            <a>Line {}
                            <7>Text: <f>{}

                            <e>Left-click to edit!
                            <e>Right-click to clear!""", line + 1, text.isEmpty() ? "None" : Text.literal(text));
                }

                @Override
                public void run(InventoryPreClickEvent event, HypixelPlayer p) {
                    SkyBlockPlayer player = (SkyBlockPlayer) p;
                    if (event.getClick() instanceof Click.Right) {
                        change(player, placement, current -> current.withLine(line, ""));
                        return;
                    }
                    player.setTag(EDITED_LINE, new EditedLine(placement, line));
                    player.closeInventory();
                    player.sendMessage("<e>Type <a>/hgl [text] <e>in chat to set line {}!", line + 1);
                }
            });
        }
        set(new GUIClickableItem(14) {
            @Override
            public ItemStack.Builder getItem(HypixelPlayer p) {
                return ItemStacks.item(Material.REDSTONE, """
                        <a>Particle Color
                        <7>Currently: <f>{}

                        <e>Click to change!""", settings.particles() == null ? "Off"
                        : StringUtility.toNormalCase(settings.particles().name()));
            }

            @Override
            public void run(InventoryPreClickEvent event, HypixelPlayer p) {
                change((SkyBlockPlayer) p, placement, HologramSettings::withNextParticles);
            }
        });
        set(new GUIClickableItem(16) {
            @Override
            public ItemStack.Builder getItem(HypixelPlayer p) {
                return ItemStacks.item(settings.modelHidden() ? Material.GRAY_DYE : Material.LIME_DYE, """
                        <a>Hologram Model
                        <7>Currently: {}

                        {}""", Text.of(settings.modelHidden() ? "<c>Hidden" : "<a>Visible"),
                        Text.of(settings.hasText() ? "<e>Click to toggle!" : "<c>Add some text first!"));
            }

            @Override
            public void run(InventoryPreClickEvent event, HypixelPlayer p) {
                change((SkyBlockPlayer) p, placement, current -> current.hasText()
                        ? current.withModelHidden(!current.modelHidden()) : current);
            }
        });
        updateItemStacks(getInventory(), getPlayer());
    }

    /** The text of a /hgl command. */
    public static void setText(SkyBlockPlayer player, String text) {
        EditedLine edited = player.getTag(EDITED_LINE);
        if (edited == null || player.isGuest() || !player.isOnIsland()) {
            player.sendMessage("<c>Click a line of a Hologram on your island first!");
            return;
        }
        if (text.length() > HologramSettings.MAX_LINE_LENGTH) {
            player.sendMessage("<c>A line can't be longer than {} characters!", HologramSettings.MAX_LINE_LENGTH);
            return;
        }
        player.removeTag(EDITED_LINE);
        change(player, edited.placement(), settings -> settings.withLine(edited.line(), text));
    }

    private static void change(SkyBlockPlayer player, UUID placement, UnaryOperator<HologramSettings> change) {
        if (player.isGuest()) return;
        FurniturePlacement placed = manager(player).getPlacement(placement);
        if (placed == null) {
            player.closeInventory();
            return;
        }
        manager(player).updateSettings(placement, change.apply(HologramSettings.of(placed)).serialize());
        new GUIHologram(placement).open(player);
    }

    private static IslandFurnitureManager manager(SkyBlockPlayer player) {
        return player.getSkyBlockIsland().getFurnitureManager();
    }

    @Override
    public boolean allowHotkeying() {
        return false;
    }

    @Override
    public void onBottomClick(InventoryPreClickEvent e) {
        e.setCancelled(true);
    }
}
