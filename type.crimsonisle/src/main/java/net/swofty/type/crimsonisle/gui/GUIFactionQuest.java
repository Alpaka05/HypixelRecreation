package net.swofty.type.crimsonisle.gui;

import lombok.RequiredArgsConstructor;
import net.minestom.server.inventory.InventoryType;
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
import net.swofty.type.skyblockgeneric.crimson.FactionQuestCategory;
import net.swofty.type.skyblockgeneric.crimson.FactionQuestPool;
import net.swofty.type.skyblockgeneric.crimson.FactionQuestRank;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.ArrayList;
import java.util.List;

@RequiredArgsConstructor
public class GUIFactionQuest extends StatelessView {
    private final FactionQuest quest;

    @Override
    public ViewConfiguration<DefaultState> configuration() {
        return new ViewConfiguration<>(quest.getCategory().getDisplayName(), InventoryType.CHEST_6_ROW);
    }

    @Override
    public void layout(ViewLayout<DefaultState> layout, DefaultState state, ViewContext ctx) {
        Components.fill(layout);
        Components.backOrClose(layout, 49, ctx);
        layout.slot(22,
                (_, _) -> ItemStacks.item(quest.getCategory().getIcon(), title(quest), lore(quest, action())),
                (_, context) -> {
                    SkyBlockPlayer player = (SkyBlockPlayer) context.player();
                    if (quest.isClaimed()) return;
                    if (quest.isComplete()) {
                        CrimsonIsleService.claim(player, quest);
                    } else if (quest.getCategory() == FactionQuestCategory.FETCH
                            && !CrimsonIsleService.deliverFetchItems(player, quest)) {
                        player.sendMessage("<c>You don't have the required items!");
                    }
                    context.session(DefaultState.class).refresh();
                });
    }

    private String action() {
        if (quest.isComplete()) return "<e>Click to claim rewards!";
        return quest.getCategory() == FactionQuestCategory.FETCH ? "<e>Click to deliver the items!" : null;
    }

    static Text title(FactionQuest quest) {
        String name = switch (quest.getCategory()) {
            case DOJO -> quest.getTargetName() + " Rank " + quest.getRank().name();
            case FISHING, FETCH, MINIBOSS, RESCUE -> quest.getTargetName();
        };
        return Text.of(quest.getRank().getColor() + "{} {}", quest.getRank().getSymbol(), name);
    }

    static List<Text> lore(FactionQuest quest, String action) {
        FactionQuestRank rank = quest.getRank();
        CrimsonFaction faction = quest.getFaction();
        String times = quest.getAmount() == 1 ? "time" : "times";

        List<Text> lore = new ArrayList<>();
        lore.add(switch (quest.getCategory()) {
            case FISHING -> Text.of("<7>Catch the <6>{} <7>Trophy Fish <a>{} <7>{}!", quest.getTargetName(), quest.getAmount(), times);
            case RESCUE -> Text.of("<7>Talk to the <e>Rescue Recruiter <7>and free the hostage!");
            case MINIBOSS -> Text.of("<7>Kill the <c>{} <7>miniboss <a>{} <7>{}!", quest.getTargetName(), quest.getAmount(), times);
            case FETCH -> Text.of("<7>Bring <a>{:,}x <f>{} <7>to the Town Board!", quest.getAmount(), quest.getTargetName());
            case DOJO -> Text.of("<7>Reach Rank <a>{} <7>in the <c>Test of {}<7>!", rank.name(), quest.getTargetName());
        });
        lore.add(Text.empty());
        lore.add(Text.of("<7>Progress: <e>{:,}<6>/<e>{:,}", quest.getProgress(), quest.getAmount()));
        lore.add(Text.empty());
        lore.add(Text.of("<7>Rewards:"));
        lore.add(Text.of("<8>+<a>{} " + faction.getColor() + "{} Reputation", rank.getReputation(), faction.getDisplayName()));
        lore.add(Text.of("<8>+<3>{:,} Combat XP", rank.getCombatXP()));
        lore.add(Text.of("<8>+<b>{} Bits", rank.getBits()));
        if (!FactionQuestPool.itemRewards(quest.getCategory(), rank).isEmpty()) {
            lore.add(Text.of("<8>+<7>Random item"));
        }
        if (quest.isClaimed()) {
            lore.add(Text.empty());
            lore.add(Text.of("<a><l>COMPLETE"));
        } else if (action != null) {
            lore.add(Text.empty());
            lore.add(Text.of(action));
        }
        return lore;
    }
}
