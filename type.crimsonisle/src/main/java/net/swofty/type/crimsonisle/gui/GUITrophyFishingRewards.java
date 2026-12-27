package net.swofty.type.crimsonisle.gui;

import net.minestom.server.inventory.InventoryType;
import net.minestom.server.item.ItemStack;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.text.Text;
import net.swofty.type.generic.gui.inventory.ItemStacks;
import net.swofty.type.generic.gui.v2.Components;
import net.swofty.type.generic.gui.v2.DefaultState;
import net.swofty.type.generic.gui.v2.StatelessView;
import net.swofty.type.generic.gui.v2.ViewConfiguration;
import net.swofty.type.generic.gui.v2.ViewLayout;
import net.swofty.type.generic.gui.v2.context.ViewContext;
import net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointTrophyFish;
import net.swofty.type.skyblockgeneric.fishing.trophy.TrophyFisherRank;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.ArrayList;
import java.util.List;

public class GUITrophyFishingRewards extends StatelessView {
    private static final int[] SLOTS = {19, 21, 23, 25};

    @Override
    public ViewConfiguration<DefaultState> configuration() {
        return new ViewConfiguration<>("Trophy Fishing Rewards", InventoryType.CHEST_6_ROW);
    }

    @Override
    public void layout(ViewLayout<DefaultState> layout, DefaultState state, ViewContext ctx) {
        Components.fill(layout);
        Components.back(layout, 48, ctx);
        Components.close(layout, 49);

        for (TrophyFisherRank rank : TrophyFisherRank.values()) {
            layout.slot(SLOTS[rank.ordinal()], (_, c) -> render((SkyBlockPlayer) c.player(), rank), (_, c) -> {
                if (claim((SkyBlockPlayer) c.player(), rank)) c.session(DefaultState.class).refresh();
            });
        }
    }

    private static ItemStack.Builder render(SkyBlockPlayer player, TrophyFisherRank rank) {
        DatapointTrophyFish.TrophyFishData data = player.getTrophyFishData();
        boolean reached = rank.isReached(data);

        List<Text> lore = new ArrayList<>(Text.of(switch (rank) {
            case NOVICE -> "<7>Catch 15 Bronze tier or above\n<7>Trophy Fish.";
            case ADEPT -> "<7>Catch Silver tier or above of\n<7>all Trophy Fish.";
            case EXPERT -> "<7>Catch Gold tier or above of all\n<7>Trophy Fish.";
            case MASTER -> "<7>Catch all tiers of all Trophy\n<7>Fish.";
        }).lines());
        lore.add(Text.empty());
        lore.add(Text.of("<e>Rewards:"));
        rank.getItems().forEach(item -> lore.add(Text.of("  <color:{}>{}{}", item.rarity.getColor(), item.getDisplayName(),
                isUpgrade(rank, item) ? " Upgrade" : "")));
        lore.add(Text.of("  <color:{}>{} <7>x{}", rank.getMagmafish().rarity.getColor(),
                rank.getMagmafish().getDisplayName(), TrophyFisherRank.MAGMAFISH_REWARD));
        if (rank.getSeaCreature() != null) lore.add(Text.of("  " + rank.getSeaCreature() + " Sea Creature"));
        lore.add(Text.empty());
        if (data.hasClaimed(rank)) {
            lore.add(Text.of("<a>Already claimed!"));
        } else if (reached) {
            lore.add(Text.of("<e>Click to claim!"));
        } else {
            lore.add(Text.of("<c>You do not meet the requirements"));
            lore.add(Text.of("<c>Caught {} / {}", rank.caught(data), rank.required()));
        }
        return ItemStacks.item(rank.getIcon(), Text.of(reached ? "<a>{}" : "<c>{}", rank.getDisplayName()), lore);
    }

    private static boolean isUpgrade(TrophyFisherRank rank, ItemType item) {
        return rank != TrophyFisherRank.NOVICE && (item.name().contains("_HUNTER_") || item.name().startsWith("ODGERS_"));
    }

    private static boolean claim(SkyBlockPlayer player, TrophyFisherRank rank) {
        DatapointTrophyFish.TrophyFishData data = player.getTrophyFishData();
        if (!rank.isReached(data) || !data.getClaimedRanks().add(rank)) return false;
        player.getSkyblockDataHandler().get(SkyBlockDataHandler.Data.TROPHY_FISH, DatapointTrophyFish.class).setValue(data);
        rank.rewards().forEach((item, amount) -> player.addAndUpdateItem(new SkyBlockItem(item, amount)));
        player.playSuccessSound();
        return true;
    }
}
