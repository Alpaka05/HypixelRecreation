package net.swofty.type.skyblockgeneric.gui.inventories.centauri;

import net.minestom.server.inventory.InventoryType;
import net.minestom.server.item.Material;
import net.swofty.type.generic.gui.HypixelSignGUI;
import net.swofty.type.generic.gui.inventory.ItemStacks;
import net.swofty.type.generic.gui.v2.Components;
import net.swofty.type.generic.gui.v2.View;
import net.swofty.type.generic.gui.v2.ViewConfiguration;
import net.swofty.type.generic.gui.v2.ViewLayout;
import net.swofty.type.generic.gui.v2.context.ViewContext;
import net.swofty.type.skyblockgeneric.gui.inventories.GUICreative;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.function.DoubleConsumer;

public final class GUICentauri implements View<GUICentauri.State> {
    @Override
    public ViewConfiguration<State> configuration() {
        return ViewConfiguration.withString((state, ctx) -> "Centauri", InventoryType.CHEST_4_ROW);
    }

    @Override
    public void layout(ViewLayout<State> layout, State state, ViewContext ctx) {
        Components.fill(layout);
        layout.slot(11, (s, c) -> item("<a>Item List", Material.STICK,
                "<7>Claim any item, sorted and filtered", "<7>by category, rarity or name.", " ", "<e>Click to view!"),
                (click, c) -> c.push(new GUICreative(), GUICreative.createInitialState((SkyBlockPlayer) c.player())));
        layout.slot(13, (s, c) -> item("<a>Coin Generator", Material.GOLD_BLOCK,
                "<7>Generate Coins at the click of a", "<7>button!", " ", "<e>Click to view!"),
                (click, c) -> c.push(new GUICentauriCoinGenerator(), new GUICentauriCoinGenerator.State()));
        layout.slot(15, (s, c) -> item("<a>Toy Box", Material.CHEST,
                "<7>A variety of useful and cheaty", "<7>utilities to make your life easier!", " ", "<e>Click to view!"),
                (click, c) -> c.push(new GUICentauriToyBox(), new GUICentauriToyBox.State()));
        Components.close(layout, 31);
    }

    static net.minestom.server.item.ItemStack.Builder item(String name, Material material, String... lore) {
        StringBuilder block = new StringBuilder(name);
        for (String line : lore) {
            block.append('\n').append(line);
        }
        return ItemStacks.item(material, 1, block.toString());
    }

    static void askAmount(SkyBlockPlayer player, DoubleConsumer onAmount) {
        new HypixelSignGUI(player).open(new String[]{"Enter amount", ""}).thenAccept(input -> {
            if (input == null) return;
            try {
                double amount = Double.parseDouble(input.replace(",", ""));
                if (!Double.isFinite(amount) || amount < 0) throw new NumberFormatException();
                onAmount.accept(amount);
            } catch (NumberFormatException ignored) {
                player.sendMessage("<c>Please enter a valid positive number.");
            }
        });
    }

    public record State() {}
}
