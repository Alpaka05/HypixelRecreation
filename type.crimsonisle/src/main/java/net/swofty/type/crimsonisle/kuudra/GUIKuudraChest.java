package net.swofty.type.crimsonisle.kuudra;

import lombok.RequiredArgsConstructor;
import net.minestom.server.inventory.InventoryType;
import net.minestom.server.item.Material;
import net.swofty.commons.text.Text;
import net.swofty.type.generic.gui.inventory.ItemStacks;
import net.swofty.type.generic.gui.v2.Components;
import net.swofty.type.generic.gui.v2.DefaultState;
import net.swofty.type.generic.gui.v2.StatelessView;
import net.swofty.type.generic.gui.v2.ViewConfiguration;
import net.swofty.type.generic.gui.v2.ViewLayout;
import net.swofty.type.generic.gui.v2.context.ViewContext;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;

import java.util.ArrayList;
import java.util.List;

/** The free or the paid reward chest after a fight. */
@RequiredArgsConstructor
public class GUIKuudraChest extends StatelessView {
    private static final int FIRST_REWARD_SLOT = 9;

    private final KuudraRun run;
    private final KuudraMember member;
    private final boolean paid;

    @Override
    public ViewConfiguration<DefaultState> configuration() {
        return new ViewConfiguration<>(paid ? "Paid Chest" : "Free Chest", InventoryType.CHEST_6_ROW);
    }

    @Override
    public void layout(ViewLayout<DefaultState> layout, DefaultState state, ViewContext ctx) {
        Components.fill(layout);
        Components.close(layout, 49);
        List<KuudraLoot.Reward> rewards = paid ? member.getPaidChest() : member.getFreeChest();
        for (int index = 0; index < rewards.size(); index++) {
            int reward = index;
            layout.slot(FIRST_REWARD_SLOT + index, (_, _) -> {
                KuudraLoot.Reward shown = (paid ? member.getPaidChest() : member.getFreeChest()).get(reward);
                SkyBlockItem item = shown.item();
                Material icon = item != null ? item.getMaterial()
                        : shown.shard() != null ? Material.PRISMARINE_SHARD : Material.WITHER_SKELETON_SKULL;
                return ItemStacks.item(icon, shown.text(), List.of());
            });
        }
        layout.slot(31, (_, _) -> ItemStacks.item(Material.CHEST, Text.of("<a>Open Reward Chest"), openLore()), (_, c) -> {
            c.player().closeInventory();
            run.claim(member, paid);
        });
        if (!paid) return;
        layout.slot(50, (_, _) -> ItemStacks.item(Material.FEATHER, "<a>Reroll Chest\n<7>Reroll the contents of this chest\n<7>with a <9>Kismet Feather<7>.\n\n{}",
                member.isChestRerolled() ? Text.of("<c>You already rerolled this chest!") : Text.of("<e>Click to reroll!")), (_, c) -> {
            run.rerollChest(member);
            c.session(DefaultState.class).refresh();
        });
        layout.slot(51, (_, _) -> ItemStacks.item(Material.PRISMARINE_CRYSTALS, "<a>Reroll Shard\n<7>Reroll the Shard inside into a\n<7>higher rarity one with a\n<9>Wheel of Fate<7>.\n\n{}",
                member.isShardRerolled() ? Text.of("<c>You already rerolled this shard!") : Text.of("<e>Click to reroll!")), (_, c) -> {
            run.rerollShards(member);
            c.session(DefaultState.class).refresh();
        });
    }

    private List<Text> openLore() {
        List<Text> lore = new ArrayList<>();
        lore.add(Text.of("<7>Contents"));
        (paid ? member.getPaidChest() : member.getFreeChest()).forEach(reward -> lore.add(reward.text()));
        lore.add(Text.literal(" "));
        lore.add(Text.of("<7>Cost"));
        lore.add(paid ? Text.of("<color:{}>{}", run.getTier().getKey().rarity.getColor(), run.getTier().getKey().getDisplayName())
                : Text.of("<a>FREE"));
        lore.add(Text.literal(" "));
        lore.add(Text.of(member.isChestClaimed() ? "<c>Can't open another chest!" : "<e>Click to open!"));
        return lore;
    }
}
