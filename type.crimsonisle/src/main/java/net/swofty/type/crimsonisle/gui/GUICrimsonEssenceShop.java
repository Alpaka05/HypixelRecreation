package net.swofty.type.crimsonisle.gui;

import net.minestom.server.inventory.InventoryType;
import net.minestom.server.item.ItemStack;
import net.swofty.commons.StringUtility;
import net.swofty.commons.text.Text;
import net.swofty.type.generic.gui.inventory.ItemStacks;
import net.swofty.type.generic.gui.v2.Components;
import net.swofty.type.generic.gui.v2.DefaultState;
import net.swofty.type.generic.gui.v2.StatelessView;
import net.swofty.type.generic.gui.v2.ViewConfiguration;
import net.swofty.type.generic.gui.v2.ViewLayout;
import net.swofty.type.generic.gui.v2.context.ViewContext;
import net.swofty.type.skyblockgeneric.crimson.CrimsonEssencePerk;
import net.swofty.type.skyblockgeneric.item.upgrade.Essence;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class GUICrimsonEssenceShop extends StatelessView {
    private static final String ESSENCE_TEXTURE = "67c41930f8ff0f2b0430e169ae5f38e984df1244215705c6f173862844543e9d";
    private static final Map<Integer, CrimsonEssencePerk> PERKS = Map.of(
            20, CrimsonEssencePerk.STRONGARM,
            21, CrimsonEssencePerk.FRESH_TOOLS,
            23, CrimsonEssencePerk.FUNGUS_FORTUNA,
            24, CrimsonEssencePerk.HARENA_FORTUNA,
            29, CrimsonEssencePerk.HEADSTART,
            30, CrimsonEssencePerk.KUUDRA_MASTER,
            32, CrimsonEssencePerk.CRIMSON_TRAINING,
            33, CrimsonEssencePerk.WITHER_PIPER);

    @Override
    public ViewConfiguration<DefaultState> configuration() {
        return new ViewConfiguration<>("Crimson Essence Shop", InventoryType.CHEST_6_ROW);
    }

    @Override
    public void layout(ViewLayout<DefaultState> layout, DefaultState state, ViewContext ctx) {
        Components.fill(layout);
        Components.close(layout, 49);
        layout.slot(4, (_, context) -> ItemStacks.head(ESSENCE_TEXTURE, """
                <a>Crimson Essence Shop
                <7>Exchange <d>Crimson Essence <7>for
                <7>perks useful in the <c>Crimson Isle<7>,
                <c>Kuudra Boss Fight<7> and beyond!

                <7>Your Crimson Essence: <d>{:,}""", Essence.CRIMSON.get((SkyBlockPlayer) context.player())));
        PERKS.forEach((slot, perk) -> layout.slot(slot,
                (_, context) -> render((SkyBlockPlayer) context.player(), perk),
                (_, context) -> {
                    unlock((SkyBlockPlayer) context.player(), perk);
                    context.session(DefaultState.class).refresh();
                }));
    }

    private static ItemStack.Builder render(SkyBlockPlayer player, CrimsonEssencePerk perk) {
        int level = perk.getLevel(player);
        boolean maximum = level == perk.getMaximumLevel();
        int shown = maximum ? level : level + 1;
        String value = StringUtility.decimalify(perk.getValues()[shown - 1], 1);

        List<Text> lore = new ArrayList<>();
        perk.getDescription().forEach(line -> lore.add(Text.of(line.replace("{}", value))));
        lore.add(Text.empty());
        if (maximum) {
            lore.add(Text.of("<a>UNLOCKED"));
        } else {
            int cost = perk.getCosts()[level];
            lore.add(Text.of("<7>Cost"));
            lore.add(Text.of("<d>{:,} Crimson Essence", cost));
            lore.add(Text.empty());
            lore.add(Text.of(Essence.CRIMSON.get(player) >= cost
                    ? "<e>Click to unlock!" : "<c>Not enough Crimson Essence!"));
        }
        return ItemStacks.item(perk.getIcon(), 1,
                Text.of("<a>{} {}", perk.getDisplayName(), StringUtility.getAsRomanNumeral(shown)), lore);
    }

    private static void unlock(SkyBlockPlayer player, CrimsonEssencePerk perk) {
        if (perk.getLevel(player) == perk.getMaximumLevel()) return;
        if (perk.upgrade(player)) player.playSuccessSound();
        else player.sendMessage("<c>You don't have enough Crimson Essence!");
    }
}
