package net.swofty.type.skyblockgeneric.gui.inventories.slayer;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import net.minestom.server.inventory.InventoryType;
import net.minestom.server.item.ItemStack;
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
import net.swofty.type.skyblockgeneric.item.updater.PlayerItemUpdater;
import net.swofty.type.skyblockgeneric.slayer.SlayerDefinition;
import net.swofty.type.skyblockgeneric.slayer.SlayerDrop;
import net.swofty.type.skyblockgeneric.slayer.SlayerRegistry;
import net.swofty.type.skyblockgeneric.slayer.SlayerRewards;
import net.swofty.type.skyblockgeneric.slayer.SlayerTier;
import net.swofty.type.skyblockgeneric.slayer.SlayerTierDefinition;
import net.swofty.type.skyblockgeneric.slayer.SlayerType;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

public class GUISlayerDrops extends StatelessView {
    private static final int[] SLOTS = {
        10, 11, 12, 13, 14, 15, 16,
        19, 20, 21, 22, 23, 24, 25,
        28, 29, 30, 31, 32, 33, 34,
        37, 38, 39, 40, 41, 42, 43
    };

    private final SlayerType type;

    public GUISlayerDrops(SlayerType type) {
        this.type = type;
    }

    @Override
    public ViewConfiguration<DefaultState> configuration() {
        return new ViewConfiguration<>(type.displayName() + " Drops", InventoryType.CHEST_6_ROW);
    }

    @Override
    public void layout(ViewLayout<DefaultState> layout, DefaultState state, ViewContext ctx) {
        Components.fill(layout);
        Components.close(layout, 49);
        Components.back(layout, 48, ctx);
        SlayerDefinition definition = SlayerRegistry.get(type);
        if (definition == null) {
            return;
        }
        layout.slot(SLOTS[0], (s, c) -> tokenItem((SkyBlockPlayer) c.player(), definition));
        for (int i = 0; i < Math.min(definition.drops().size(), SLOTS.length - 1); i++) {
            SlayerDrop drop = definition.drops().get(i);
            layout.slot(SLOTS[i + 1], (s, c) -> dropItem((SkyBlockPlayer) c.player(), drop));
        }
    }

    private ItemStack.Builder tokenItem(SkyBlockPlayer player, SlayerDefinition definition) {
        List<Text> lore = new ArrayList<>();
        SkyBlockItem token = null;
        for (SlayerTierDefinition tier : definition.tiers().values()) {
            if (tier.tokenItem().isEmpty()) {
                continue;
            }
            token = new SkyBlockItem(tier.tokenItem().get());
            lore.add(amountLine(tier.tier(), tier.tokenDrops(), tier.tokenDropsMax()));
        }
        if (token == null) {
            return ItemStacks.named(Material.COAL_BLOCK, "<c>???");
        }
        lore.add(Text.empty());
        lore.add(Text.of("<7>Minimum: <a>Tier I"));
        lore.add(Text.of("<7>Odds: <a>Guaranteed"));
        return ItemStacks.lore(PlayerItemUpdater.playerUpdate(player, token.getItemStack()), lore);
    }

    private ItemStack.Builder dropItem(SkyBlockPlayer player, SlayerDrop drop) {
        if (SlayerRewards.level(player.getSlayerData(), type) < drop.requiredLevel()) {
            return ItemStacks.item(Material.COAL_BLOCK, Text.of("<c>???"), List.of(
                Text.of("<7>Requires <5>{} Slayer {}<7>!", type.categoryName(), drop.requiredLevel())));
        }
        return ItemStacks.lore(PlayerItemUpdater.playerUpdate(player, drop.createItem(1).getItemStack()), dropLore(drop));
    }

    static List<Text> dropLore(SlayerDrop drop) {
        List<Text> lore = new ArrayList<>();
        drop.rolls().forEach((tier, roll) -> lore.add(amountLine(tier, roll.minimum(), roll.maximum())));
        SlayerTier minimum = drop.minimumTier();
        double chance = drop.bestChance(SlayerTier.V);
        lore.add(Text.empty());
        lore.add(Text.of("<7>Minimum: " + minimum.colourTag() + "Tier {}", minimum.numeral()));
        lore.add(Text.of("<7>Odds: {} <7>({}%)", SlayerDrop.rarity(chance).displayName(),
            BigDecimal.valueOf(chance).stripTrailingZeros().toPlainString()));
        return lore;
    }

    private static Text amountLine(SlayerTier tier, int minimum, int maximum) {
        return Text.of("<7>Tier {} amount: <a>{}", tier.numeral(),
            minimum == maximum ? String.valueOf(minimum) : minimum + " to " + maximum);
    }
}
