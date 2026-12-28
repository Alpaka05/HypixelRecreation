package net.swofty.type.skyblockgeneric.gui.inventories.slayer;

import java.util.ArrayList;
import java.util.List;
import net.kyori.adventure.text.Component;
import net.minestom.server.inventory.InventoryType;
import net.minestom.server.item.ItemStack;
import net.minestom.server.item.Material;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.text.Text;
import net.swofty.type.generic.gui.inventory.ItemStacks;
import net.swofty.type.generic.gui.v2.Components;
import net.swofty.type.generic.gui.v2.DefaultState;
import net.swofty.type.generic.gui.v2.StatelessView;
import net.swofty.type.generic.gui.v2.ViewConfiguration;
import net.swofty.type.generic.gui.v2.ViewLayout;
import net.swofty.type.generic.gui.v2.context.ViewContext;
import net.swofty.type.skyblockgeneric.slayer.SlayerDefinition;
import net.swofty.type.skyblockgeneric.slayer.SlayerFormat;
import net.swofty.type.skyblockgeneric.slayer.SlayerLevelReward;
import net.swofty.type.skyblockgeneric.slayer.SlayerRegistry;
import net.swofty.type.skyblockgeneric.slayer.SlayerType;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

public class GUISlayerLevels extends StatelessView {
    private static final int[] SLOTS = {10, 11, 12, 13, 14, 15, 16, 21, 23};
    private static final int BAR_LENGTH = 20;

    private final SlayerType type;

    public GUISlayerLevels(SlayerType type) {
        this.type = type;
    }

    @Override
    public ViewConfiguration<DefaultState> configuration() {
        return new ViewConfiguration<>(type.categoryName() + " Slayer LVL Rewards", InventoryType.CHEST_4_ROW);
    }

    @Override
    public void layout(ViewLayout<DefaultState> layout, DefaultState state, ViewContext ctx) {
        Components.fill(layout);
        Components.back(layout, 31, ctx);
        SlayerDefinition definition = SlayerRegistry.get(type);
        if (definition == null) {
            return;
        }
        for (int i = 0; i < Math.min(definition.levels().size(), SLOTS.length); i++) {
            SlayerLevelReward reward = definition.levels().get(i);
            layout.slot(SLOTS[i], (s, c) -> levelItem((SkyBlockPlayer) c.player(), definition, reward));
        }
    }

    private ItemStack.Builder levelItem(SkyBlockPlayer player, SlayerDefinition definition, SlayerLevelReward reward) {
        int xp = player.getSlayerData().progress(type).getXp();
        int level = definition.levelForXp(xp);
        List<Text> lore = new ArrayList<>(List.of(Text.of("<8>{}", reward.title()), Text.empty()));
        Text name = Text.of("<6>{} Slayer LVL {}", type.categoryName(), reward.level());
        // Hypixel only shows the rewards up to three levels ahead of a fresh player, then one at a time.
        if (reward.level() > Math.max(3, level + 1)) {
            lore.add(Text.of("<7>Reward is secret!"));
            lore.add(Text.of("<e>Reach LVL {} to reveal!", reward.level() - 1));
            return ItemStacks.item(Material.COAL_BLOCK, name, lore);
        }

        lore.add(Text.of("<7>Rewards:"));
        reward.statistics().forEach((statistic, amount) -> {
            Component display = statistic.getCompleteDisplayName();
            lore.add(Text.of("  <a>+{} {}", Math.round(amount), display));
        });
        if (reward.bossMagicFind() > 0) {
            lore.add(Text.of("  <b>+{} Magic Find <7>on <c>{}", reward.bossMagicFind(), type.displayName()));
        }
        for (ItemType item : reward.items()) {
            lore.add(Text.of("  <color:{}>{}", item.rarity.getColor().asHexString(), item.getDisplayName()));
        }
        for (ItemType item : reward.recipes()) {
            lore.add(Text.of("  <color:{}>{} <7>Recipe", item.rarity.getColor().asHexString(), item.getDisplayName()));
        }
        lore.add(Text.of("  <8>+<b>{} SkyBlock XP", reward.skyblockXp()));
        lore.add(Text.empty());
        if (reward.level() <= level) {
            lore.add(Text.of("<a>Level reached!"));
        } else {
            lore.add(Text.of("<7>Progress:"));
            lore.add(progressLine(xp, reward.requiredXp()));
            lore.add(Text.empty());
            lore.add(Text.of("<c>Level not reached!"));
        }
        return ItemStacks.item(reward.level() <= level ? Material.EXPERIENCE_BOTTLE : type.menuMaterial(), name, lore);
    }

    static Text progressLine(int xp, int requiredXp) {
        int filled = (int) Math.min(BAR_LENGTH, (long) xp * BAR_LENGTH / requiredXp);
        return Text.of("<d><m>" + " ".repeat(filled) + "<f><m>" + " ".repeat(BAR_LENGTH - filled) + "</m> <d>{}<5>/<d>{}",
            SlayerFormat.commas(xp), SlayerFormat.commas(requiredXp));
    }
}
