package net.swofty.type.dungeon.gui;

import lombok.RequiredArgsConstructor;
import net.minestom.server.inventory.InventoryType;
import net.minestom.server.item.Material;
import net.swofty.commons.StringUtility;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.text.Text;
import net.swofty.dungeons.catacombs.loot.CatacombsRewardChest;
import net.swofty.dungeons.catacombs.loot.FloorOneLoot;
import net.swofty.type.dungeon.run.CatacombsGame;
import net.swofty.type.dungeon.run.DungeonMember;
import net.swofty.type.generic.gui.inventory.ItemStacks;
import net.swofty.type.generic.gui.v2.Components;
import net.swofty.type.generic.gui.v2.DefaultState;
import net.swofty.type.generic.gui.v2.StatelessView;
import net.swofty.type.generic.gui.v2.ViewConfiguration;
import net.swofty.type.generic.gui.v2.ViewLayout;
import net.swofty.type.generic.gui.v2.context.ViewContext;

import java.util.ArrayList;
import java.util.List;

@RequiredArgsConstructor
public class GUIRewardChest extends StatelessView {
    private static final int FIRST_REWARD_SLOT = 9;

    private final CatacombsGame game;
    private final DungeonMember member;
    private final CatacombsRewardChest chest;

    @Override
    public ViewConfiguration<DefaultState> configuration() {
        return new ViewConfiguration<>(StringUtility.toNormalCase(chest.name()) + " Chest", InventoryType.CHEST_6_ROW);
    }

    @Override
    public void layout(ViewLayout<DefaultState> layout, DefaultState state, ViewContext ctx) {
        Components.fill(layout);
        Components.close(layout, 49);
        List<FloorOneLoot.Reward> rewards = member.getChests().get(chest);
        List<Text> lore = new ArrayList<>();
        lore.add(Text.of("<7>Purchase this chest to receive the"));
        lore.add(Text.of("<7>rewards above. You can only open one"));
        lore.add(Text.of("<7>chest per Dungeons run!"));
        lore.add(Text.literal(" "));
        lore.add(Text.of("<7>Contents"));
        int slot = FIRST_REWARD_SLOT;
        for (FloorOneLoot.Reward reward : rewards) {
            Text text = CatacombsGame.rewardText(reward);
            if (text == null) continue;
            lore.add(text);
            layout.slot(slot++, ItemStacks.item(icon(reward), text, List.of()));
        }
        int cost = game.cost(chest, rewards);
        lore.add(Text.literal(" "));
        lore.add(Text.of("<7>Cost"));
        lore.add(cost == 0 ? Text.of("<a>FREE") : Text.of("<6>{} Coins", StringUtility.commaify(cost)));
        lore.add(Text.literal(" "));
        lore.add(Text.of(member.isChestClaimed() ? "<c>Can't open another chest!" : "<e>Click to open!"));
        layout.slot(31, ItemStacks.item(Material.CHEST, Text.of("<a>Open Reward Chest"), lore), (_, c) -> {
            c.player().closeInventory();
            game.claim(member, chest);
        });
    }

    private static Material icon(FloorOneLoot.Reward reward) {
        return switch (reward.id()) {
            case FloorOneLoot.UNDEAD_ESSENCE, FloorOneLoot.WITHER_ESSENCE -> Material.WITHER_SKELETON_SKULL;
            default -> ItemType.valueOf(reward.id()).material;
        };
    }
}
