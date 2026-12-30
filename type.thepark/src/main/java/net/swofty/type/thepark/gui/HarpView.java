package net.swofty.type.thepark.gui;

import net.kyori.adventure.sound.Sound;
import net.minestom.server.inventory.Inventory;
import net.minestom.server.inventory.InventoryType;
import net.minestom.server.inventory.click.Click;
import net.minestom.server.item.ItemStack;
import net.minestom.server.item.Material;
import net.minestom.server.sound.SoundEvent;
import net.minestom.server.timer.Task;
import net.minestom.server.timer.TaskSchedule;
import net.swofty.type.generic.gui.inventory.ItemStacks;
import net.swofty.type.generic.gui.v2.Components;
import net.swofty.type.generic.gui.v2.DefaultState;
import net.swofty.type.generic.gui.v2.StatelessView;
import net.swofty.type.generic.gui.v2.ViewConfiguration;
import net.swofty.type.generic.gui.v2.ViewLayout;
import net.swofty.type.generic.gui.v2.ViewSession;
import net.swofty.type.generic.gui.v2.context.ClickContext;
import net.swofty.type.generic.gui.v2.context.ViewContext;
import net.swofty.type.generic.text.HypixelTextRenderer;
import net.swofty.type.generic.text.RenderContext;
import net.swofty.type.skyblockgeneric.harp.HarpGame;
import net.swofty.type.skyblockgeneric.harp.HarpSong;
import net.swofty.type.skyblockgeneric.harp.HarpSongs;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.concurrent.atomic.AtomicReference;

/**
 * Plays one song. The items of the seven strings are built once, a step of the song then only sends the slots that
 * changed instead of rendering the whole menu again.
 */
public class HarpView extends StatelessView {
    private static final int MILLIS_PER_TICK = 50;
    private static final AtomicReference<SkyBlockPlayer> OCCUPANT = new AtomicReference<>();

    private enum HarpString {
        PINK("d", Material.PINK_STAINED_GLASS_PANE, Material.PINK_WOOL, Material.PINK_TERRACOTTA),
        YELLOW("e", Material.YELLOW_STAINED_GLASS_PANE, Material.YELLOW_WOOL, Material.YELLOW_TERRACOTTA),
        LIME("a", Material.LIME_STAINED_GLASS_PANE, Material.LIME_WOOL, Material.LIME_TERRACOTTA),
        GREEN("2", Material.GREEN_STAINED_GLASS_PANE, Material.GREEN_WOOL, Material.GREEN_TERRACOTTA),
        PURPLE("5", Material.PURPLE_STAINED_GLASS_PANE, Material.PURPLE_WOOL, Material.PURPLE_TERRACOTTA),
        BLUE("9", Material.BLUE_STAINED_GLASS_PANE, Material.BLUE_WOOL, Material.BLUE_TERRACOTTA),
        LIGHT_BLUE("b", Material.LIGHT_BLUE_STAINED_GLASS_PANE, Material.LIGHT_BLUE_WOOL, Material.LIGHT_BLUE_TERRACOTTA);

        private final ItemStack.Builder background;
        private final ItemStack.Builder note;
        private final ItemStack.Builder button;
        private final ItemStack.Builder readyButton;

        HarpString(String color, Material background, Material note, Material button) {
            String name = "<" + color + ">| <7>Click!";
            this.background = ItemStacks.filler(background);
            this.note = ItemStacks.filler(note);
            this.button = ItemStacks.named(button, name);
            this.readyButton = ItemStacks.named(Material.QUARTZ_BLOCK, name);
        }

        private ItemStack.Builder item(int row, HarpGame.Cell cell) {
            if (row < HarpGame.ROWS - 1) return cell == HarpGame.Cell.EMPTY ? background : note;
            return cell == HarpGame.Cell.EMPTY ? button : readyButton;
        }
    }

    private final HarpGame game;
    private final ItemStack[][][] items = new ItemStack[HarpGame.ROWS][HarpSong.STRINGS][HarpGame.Cell.values().length];
    private Task task;

    public HarpView(HarpSong song) {
        this.game = new HarpGame(song);
    }

    /**
     * Only one player at a time can play the harp.
     *
     * @return who plays it now, the player themselves if it was free
     */
    static SkyBlockPlayer occupy(SkyBlockPlayer player) {
        return OCCUPANT.updateAndGet(occupant -> occupant == null || !occupant.isOnline() ? player : occupant);
    }

    @Override
    public ViewConfiguration<DefaultState> configuration() {
        return new ViewConfiguration<>("Harp - {}", InventoryType.CHEST_6_ROW, game.getSong().getDisplayName());
    }

    @Override
    public void layout(ViewLayout<DefaultState> layout, DefaultState state, ViewContext ctx) {
        Components.fill(layout);
        RenderContext context = RenderContext.of(ctx.player());
        for (int row = 0; row < HarpGame.ROWS; row++) {
            for (HarpString string : HarpString.values()) {
                int column = string.ordinal();
                for (HarpGame.Cell cell : HarpGame.Cell.values()) {
                    items[row][column][cell.ordinal()] = HypixelTextRenderer.renderStack(string.item(row, cell).build(), context);
                }
                if (row == HarpGame.ROWS - 1) {
                    layout.slot(slot(row, column), string.button, (click, c) -> click(click, c, column));
                } else {
                    layout.slot(slot(row, column), string.background);
                }
            }
        }
    }

    @Override
    public void onOpen(DefaultState state, ViewContext ctx) {
        if (task != null) return;
        task = ctx.player().scheduler().buildTask(() -> tick(ctx)).repeat(TaskSchedule.tick(1)).schedule();
    }

    private void tick(ViewContext ctx) {
        if (ctx.session().isClosed()) return;
        if (game.tick()) showNotes(ctx.inventory());
        if (!game.isFinished()) return;
        task.cancel();
        HarpSongs.complete((SkyBlockPlayer) ctx.player(), game.getSong(), game.getScore());
        ctx.replace(new MelodyView(), new MelodyView.State(game.getSong()));
    }

    private void click(ClickContext<DefaultState> click, ViewContext ctx, int string) {
        // The client adds one of these to two quick clicks on the same slot
        if (click.click() instanceof Click.Double || game.isFinished()) return;
        SkyBlockPlayer player = (SkyBlockPlayer) ctx.player();
        int note = game.play(string, Math.ceilDiv(player.getLatency(), MILLIS_PER_TICK));
        if (note < 0) return;
        player.playSound(Sound.sound(SoundEvent.BLOCK_NOTE_BLOCK_HARP, Sound.Source.RECORD, 1, game.getSong().getPitch(note, string)));
        showNotes(ctx.inventory());
    }

    private void showNotes(Inventory inventory) {
        for (int row = 0; row < HarpGame.ROWS; row++) {
            for (int string = 0; string < HarpSong.STRINGS; string++) {
                ItemStack item = items[row][string][game.getCell(row, string).ordinal()];
                int slot = slot(row, string);
                if (!inventory.getItemStack(slot).equals(item)) inventory.setItemStack(slot, item);
            }
        }
    }

    private static int slot(int row, int string) {
        return row * 9 + 1 + string;
    }

    @Override
    public void onClose(DefaultState state, ViewContext ctx, ViewSession.CloseReason reason) {
        if (task != null) task.cancel();
        OCCUPANT.compareAndSet((SkyBlockPlayer) ctx.player(), null);
        if (!game.isFinished()) ctx.player().sendMessage("<d>[Harp] <c>Song canceled!");
    }
}
