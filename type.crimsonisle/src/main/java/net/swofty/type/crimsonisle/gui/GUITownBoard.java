package net.swofty.type.crimsonisle.gui;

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
import net.swofty.type.skyblockgeneric.crimson.CrimsonFaction;
import net.swofty.type.skyblockgeneric.crimson.CrimsonIsleService;
import net.swofty.type.skyblockgeneric.crimson.FactionQuest;
import net.swofty.type.skyblockgeneric.crimson.ReputationTier;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointCrimsonIsle.CrimsonIsleData;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.ArrayList;
import java.util.List;

public class GUITownBoard extends StatelessView {
    private static final int FIRST_QUEST_SLOT = 20;

    @Override
    public ViewConfiguration<DefaultState> configuration() {
        return new ViewConfiguration<>("Town Board", InventoryType.CHEST_6_ROW);
    }

    @Override
    public void layout(ViewLayout<DefaultState> layout, DefaultState state, ViewContext ctx) {
        SkyBlockPlayer player = (SkyBlockPlayer) ctx.player();
        Components.fill(layout);
        Components.close(layout, 49);

        List<FactionQuest> quests = CrimsonIsleService.refreshDaily(player);
        layout.slot(4, ItemStacks.item(Material.GOLDEN_HELMET, Text.of("<a>Reputation"), reputationLore(player)));
        for (int index = 0; index < quests.size(); index++) {
            FactionQuest quest = quests.get(index);
            layout.slot(FIRST_QUEST_SLOT + index,
                    ItemStacks.item(quest.getCategory().getIcon(), GUIFactionQuest.title(quest),
                            GUIFactionQuest.lore(quest, "<e>Click to view!")),
                    (_, context) -> context.player().openView(new GUIFactionQuest(quest)));
        }
    }

    private static List<Text> reputationLore(SkyBlockPlayer player) {
        CrimsonIsleData data = CrimsonIsleService.getData(player);
        CrimsonFaction faction = data.getFaction();
        List<Text> lore = new ArrayList<>();
        if (faction == null) return lore;

        int reputation = data.getReputation(faction);
        lore.add(Text.of("<7>Faction: " + faction.getColor() + "{}", faction.getDisplayName()));
        lore.add(Text.of("<7>Reputation: <e>{:,}", reputation));
        lore.add(Text.empty());
        for (ReputationTier tier : ReputationTier.values()) {
            boolean reached = reputation >= tier.getRequiredReputation();
            lore.add(Text.of((reached ? "<a>✔ " : "<c>✖ ") + "<7>{} <8>({:,})",
                    tier.getDisplayName(), tier.getRequiredReputation()));
        }
        return lore;
    }
}
