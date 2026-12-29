package net.swofty.type.skyblockgeneric.dungeon;

import lombok.RequiredArgsConstructor;
import net.minestom.server.inventory.InventoryType;
import net.minestom.server.item.ItemStack;
import net.minestom.server.item.Material;
import net.swofty.commons.StringUtility;
import net.swofty.commons.text.Text;
import net.swofty.dungeons.catacombs.CatacombsAPI;
import net.swofty.dungeons.catacombs.CatacombsFloorDefinition;
import net.swofty.dungeons.catacombs.CatacombsLevels;
import net.swofty.dungeons.catacombs.CatacombsMode;
import net.swofty.type.generic.gui.inventory.ItemStacks;
import net.swofty.type.generic.gui.v2.Components;
import net.swofty.type.generic.gui.v2.DefaultState;
import net.swofty.type.generic.gui.v2.StatelessView;
import net.swofty.type.generic.gui.v2.ViewConfiguration;
import net.swofty.type.generic.gui.v2.ViewLayout;
import net.swofty.type.generic.gui.v2.context.ViewContext;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointDungeons;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.ArrayList;
import java.util.List;

@RequiredArgsConstructor
public class GUICatacombsGate extends StatelessView {
    private static final int[] FLOOR_SLOTS = {10, 11, 12, 13, 14, 15, 16, 22};
    private static final Material[] ICONS = {
            Material.WITHER_SKELETON_SKULL, Material.RED_TULIP, Material.SHIELD, Material.PRISMARINE_SHARD,
            Material.BOW, Material.BLACK_DYE, Material.GOLDEN_HELMET, Material.NETHER_STAR
    };

    private final CatacombsMode mode;

    @Override
    public ViewConfiguration<DefaultState> configuration() {
        return new ViewConfiguration<>("Catacombs Gate", InventoryType.CHEST_6_ROW);
    }

    @Override
    public void layout(ViewLayout<DefaultState> layout, DefaultState state, ViewContext ctx) {
        Components.fill(layout);
        Components.close(layout, 49);
        for (CatacombsFloorDefinition floor : CatacombsAPI.floors()) {
            if (floor.mode() != mode) continue;
            layout.slot(FLOOR_SLOTS[floor.floor().ordinal()], (_, c) -> floorItem((SkyBlockPlayer) c.player(), floor), (_, c) -> {
                c.player().closeInventory();
                CatacombsQueue.start((SkyBlockPlayer) c.player(), floor);
            });
        }
        layout.slot(47, (_, c) -> profileItem((SkyBlockPlayer) c.player()));
        CatacombsMode other = mode == CatacombsMode.NORMAL ? CatacombsMode.MASTER : CatacombsMode.NORMAL;
        layout.slot(50, ItemStacks.item(Material.WITHER_SKELETON_SKULL, """
                        <c>{}

                        <e>Click to view floors!""", other.displayName()),
                (_, c) -> c.replace(new GUICatacombsGate(other)));
        layout.slot(51, (_, c) -> ItemStacks.item(Material.NETHER_STAR, """
                        <a>Dungeon Classes
                        <7>Currently Selected: <b>{}

                        <e>Click to view classes!""",
                ((SkyBlockPlayer) c.player()).getDungeonData().getSelectedClass().displayName()),
                (_, c) -> c.push(new GUIDungeonClasses()));
    }

    private static ItemStack.Builder floorItem(SkyBlockPlayer player, CatacombsFloorDefinition floor) {
        List<Text> lore = new ArrayList<>();
        lore.add(Text.of("<7>Boss: <c>{}", floor.floor().bossName()));
        lore.add(Text.of("<7>Completions: <e>{}", player.getDungeonData().completions(floor.floor(), floor.mode())));
        lore.add(Text.literal(" "));
        String missing = CatacombsQueue.missingRequirement(player, floor);
        if (!floor.playable()) {
            lore.add(Text.of("<c>Coming soon!"));
        } else if (missing != null) {
            lore.add(Text.of("<c>Requires {}!", missing));
        } else {
            lore.add(Text.of("<e>Click to enter!"));
        }
        return ItemStacks.item(ICONS[floor.floor().ordinal()], Text.of("<a>{} <8>- <e>{}",
                floor.mode().displayName(), floor.floor().displayName()), lore);
    }

    private static ItemStack.Builder profileItem(SkyBlockPlayer player) {
        DatapointDungeons.DungeonData data = player.getDungeonData();
        int level = data.catacombsLevel();
        long required = CatacombsLevels.required(level);
        return ItemStacks.item(Material.PLAYER_HEAD, """
                        <a>Catacombs Profile
                        <7>Catacombs Level: <e>{}
                        <7>Progress: <e>{}<6>/<e>{}""", level,
                StringUtility.commaify((long) CatacombsLevels.progress(data.getCatacombsXp())),
                required == 0 ? "MAX" : StringUtility.commaify(required));
    }
}
