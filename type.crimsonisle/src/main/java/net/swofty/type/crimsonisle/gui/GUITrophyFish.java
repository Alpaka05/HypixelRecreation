package net.swofty.type.crimsonisle.gui;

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
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointTrophyFish;
import net.swofty.type.skyblockgeneric.fishing.catches.TrophyTier;
import net.swofty.type.skyblockgeneric.fishing.registry.FishingRegistry;
import net.swofty.type.skyblockgeneric.fishing.registry.TrophyFishDefinition;
import net.swofty.type.skyblockgeneric.fishing.trophy.TrophyFishFilleting;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.updater.PlayerItemUpdater;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.ArrayList;
import java.util.List;

public class GUITrophyFish extends StatelessView {
    private static final int[] FISH_SLOTS = {
            10, 11, 12, 13, 14, 15, 16,
            19, 20, 21, 22, 23, 24, 25,
            28, 29, 30, 31
    };

    @Override
    public ViewConfiguration<DefaultState> configuration() {
        return new ViewConfiguration<>("Trophy Fish", InventoryType.CHEST_6_ROW);
    }

    @Override
    public void layout(ViewLayout<DefaultState> layout, DefaultState state, ViewContext ctx) {
        Components.fill(layout);
        Components.close(layout, 49);

        List<TrophyFishDefinition> fish = FishingRegistry.getTrophyFish();
        for (int i = 0; i < Math.min(FISH_SLOTS.length, fish.size()); i++) {
            TrophyFishDefinition definition = fish.get(i);
            layout.slot(FISH_SLOTS[i], (_, c) -> renderFish((SkyBlockPlayer) c.player(), definition));
        }

        layout.slot(47, (_, c) -> {
            ItemStack.Builder magmafish = PlayerItemUpdater.playerUpdate((SkyBlockPlayer) c.player(),
                    new SkyBlockItem(ItemType.MAGMAFISH).getItemStack());
            return ItemStacks.text(magmafish, """
                    <a>Fillet Trophy Fish
                    <7>Fillets all the <6>Trophy Fish <7>in your
                    <7>inventory, giving you <9>MagmaFish <7>as a
                    <7>reward!

                    <e>Click to Fillet""");
        }, (_, c) -> {
            SkyBlockPlayer player = (SkyBlockPlayer) c.player();
            if (TrophyFishFilleting.filletInventory(player) > 0) player.playSuccessSound();
        });
        layout.slot(51, ItemStacks.item(Material.GOLD_BLOCK, """
                <a>Trophy Fishing Rewards
                <7>Catch all Trophy Fish at a tier
                <7>to gain unique rewards!

                <e>Click to view!"""), (_, c) -> c.push(new GUITrophyFishingRewards()));
        layout.slot(52, ItemStacks.item(Material.CHEST, """
                <a>Lost Rewards Shop
                <7>Buy back any rewards you may
                <7>have lost!

                <e>Click to view!"""), (_, c) -> c.push(new GUILostRewardsShop()));
    }

    private static ItemStack.Builder renderFish(SkyBlockPlayer player, TrophyFishDefinition fish) {
        DatapointTrophyFish.FishProgress progress = player.getTrophyFishData().getProgress(fish.id());
        TrophyTier best = null;
        for (TrophyTier tier : TrophyTier.values()) {
            if (progress.hasTier(tier.name())) best = tier;
        }

        List<Text> lore = new ArrayList<>();
        lore.add(Text.empty());
        lore.add(Text.of("<9>How to catch"));
        if (best == null) {
            lore.add(Text.of("<7>  {}", fish.hint() == null ? "???" : fish.hint()));
            lore.add(Text.empty());
            lore.add(Text.of("<c>Undiscovered"));
            return ItemStacks.item(Material.GRAY_DYE, Text.of("<c><k>{}", "x".repeat(fish.displayName().length())), lore);
        }

        lore.add(Text.of("<7>  {}", fish.description()));
        lore.add(Text.empty());
        for (TrophyTier tier : List.of(TrophyTier.values()).reversed()) {
            int caught = progress.count(tier);
            lore.add(caught > 0
                    ? Text.of("<color:{}>{} <a>✔ <7>({})", tier.colour(), tier.displayName(), caught)
                    : Text.of("<color:{}>{} <c>✖", tier.colour(), tier.displayName()));
        }
        lore.add(Text.empty());
        lore.add(Text.of("<a>Discovered"));
        ItemStack.Builder icon = PlayerItemUpdater.playerUpdate(player, new SkyBlockItem(fish.itemType(best)).getItemStack());
        return ItemStacks.text(icon, fish.coloredName(), lore);
    }
}
