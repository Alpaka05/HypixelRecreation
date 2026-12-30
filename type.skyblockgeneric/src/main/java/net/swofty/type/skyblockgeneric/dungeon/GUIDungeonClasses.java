package net.swofty.type.skyblockgeneric.dungeon;

import net.swofty.type.skyblockgeneric.autopet.Autopet;
import net.swofty.type.skyblockgeneric.autopet.AutopetTrigger;
import net.minestom.server.inventory.InventoryType;
import net.minestom.server.item.ItemStack;
import net.minestom.server.item.Material;
import net.swofty.commons.text.Text;
import net.swofty.dungeons.catacombs.CatacombsAPI;
import net.swofty.dungeons.catacombs.classes.DungeonClassType;
import net.swofty.type.generic.gui.inventory.ItemStacks;
import net.swofty.type.generic.gui.v2.Components;
import net.swofty.type.generic.gui.v2.DefaultState;
import net.swofty.type.generic.gui.v2.StatelessView;
import net.swofty.type.generic.gui.v2.ViewConfiguration;
import net.swofty.type.generic.gui.v2.ViewLayout;
import net.swofty.type.generic.gui.v2.context.ViewContext;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointDungeons;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.List;

public class GUIDungeonClasses extends StatelessView {
    @Override
    public ViewConfiguration<DefaultState> configuration() {
        return new ViewConfiguration<>("Dungeon Classes", InventoryType.CHEST_4_ROW);
    }

    @Override
    public void layout(ViewLayout<DefaultState> layout, DefaultState state, ViewContext ctx) {
        Components.fill(layout);
        Components.backOrClose(layout, 31, ctx);
        classSlots(layout, 11);
    }

    /** The five class buttons, shared with the ready-up menu inside a dungeon. */
    public static void classSlots(ViewLayout<DefaultState> layout, int firstSlot) {
        for (DungeonClassType type : DungeonClassType.values()) {
            layout.slot(firstSlot + type.ordinal(), (_, c) -> classItem((SkyBlockPlayer) c.player(), type), (_, c) -> {
                SkyBlockPlayer player = (SkyBlockPlayer) c.player();
                DatapointDungeons.DungeonData data = player.getDungeonData();
                if (data.getSelectedClass() == type) return;
                data.setSelectedClass(type);
                player.setDungeonData(data);
                c.player().sendMessage("<a>You have selected the <b>{} <a>Dungeon Class!", type.displayName());
                Autopet.fire(player, AutopetTrigger.SELECT_CLASS, type.name());
                c.session(DefaultState.class).refresh();
            });
        }
    }

    private static ItemStack.Builder classItem(SkyBlockPlayer player, DungeonClassType type) {
        DatapointDungeons.DungeonData data = player.getDungeonData();
        boolean selected = data.getSelectedClass() == type;
        ItemStack.Builder item = ItemStacks.item(icon(type), Text.of("<a>[Lvl {}] {}", data.classLevel(type), type.displayName()), List.of(
                Text.of("<7>{}", CatacombsAPI.dungeonClass(type).role()),
                Text.literal(" "),
                Text.of(selected ? "<a>SELECTED" : "<e>Click to select!")));
        return selected ? ItemStacks.enchanted(item) : item;
    }

    private static Material icon(DungeonClassType type) {
        return switch (type) {
            case HEALER -> Material.SPLASH_POTION;
            case MAGE -> Material.BLAZE_ROD;
            case BERSERK -> Material.IRON_SWORD;
            case ARCHER -> Material.BOW;
            case TANK -> Material.LEATHER_CHESTPLATE;
        };
    }
}
