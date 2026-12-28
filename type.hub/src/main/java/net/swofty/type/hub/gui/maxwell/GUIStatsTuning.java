package net.swofty.type.hub.gui.maxwell;

import net.minestom.server.inventory.InventoryType;
import net.minestom.server.inventory.click.Click;
import net.minestom.server.item.ItemStack;
import net.minestom.server.item.Material;
import net.swofty.commons.StringUtility;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.commons.text.Text;
import net.swofty.type.generic.gui.inventory.ItemStacks;
import net.swofty.type.generic.gui.v2.Components;
import net.swofty.type.generic.gui.v2.DefaultState;
import net.swofty.type.generic.gui.v2.StatelessView;
import net.swofty.type.generic.gui.v2.ViewConfiguration;
import net.swofty.type.generic.gui.v2.ViewLayout;
import net.swofty.type.generic.gui.v2.context.ViewContext;
import net.swofty.type.skyblockgeneric.accessory.AccessoryBagService;
import net.swofty.type.skyblockgeneric.accessory.AccessoryPower;
import net.swofty.type.skyblockgeneric.accessory.BagPowerText;
import net.swofty.type.skyblockgeneric.accessory.TuningStat;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointAccessoryPowers;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class GUIStatsTuning extends StatelessView {
    private static final int TEMPLATE_COST = 10_000;
    private static final int[] TEMPLATE_SLOTS = {15, 16, 24, 25, 33, 34, 42, 43};
    private static final Map<TuningStat, Integer> STAT_SLOTS = Map.of(
            TuningStat.HEALTH, 19, TuningStat.DEFENSE, 20, TuningStat.SPEED, 21, TuningStat.STRENGTH, 22,
            TuningStat.CRIT_DAMAGE, 28, TuningStat.CRIT_CHANCE, 29, TuningStat.ATTACK_SPEED, 30,
            TuningStat.INTELLIGENCE, 31);

    @Override
    public ViewConfiguration<DefaultState> configuration() {
        return new ViewConfiguration<>("Stats Tuning", InventoryType.CHEST_6_ROW);
    }

    @Override
    public void layout(ViewLayout<DefaultState> layout, DefaultState state, ViewContext ctx) {
        Components.fill(layout);
        Components.back(layout, 49, ctx);
        layout.slot(4, (_, c) -> BagPowerText.tuningItem((SkyBlockPlayer) c.player()));
        layout.slot(50, ItemStacks.item(Material.RED_DYE, """
                <c>Reset Tuning
                <7>Remove all <e>Tuning Points <7>from
                <7>your stats.

                <e>Click to reset!"""), (_, c) -> tune(c, Map.of()));

        STAT_SLOTS.forEach((stat, slot) -> layout.slot(slot,
                (_, c) -> statItem((SkyBlockPlayer) c.player(), stat),
                (click, c) -> changePoints(c, stat, click.click())));
        for (int i = 0; i < TEMPLATE_SLOTS.length; i++) {
            int template = i + 1;
            layout.slot(TEMPLATE_SLOTS[i], (_, c) -> templateItem((SkyBlockPlayer) c.player(), template),
                    (click, c) -> clickTemplate(c, template, click.click()));
        }
    }

    private static void changePoints(ViewContext ctx, TuningStat stat, Click click) {
        SkyBlockPlayer player = (SkyBlockPlayer) ctx.player();
        Map<TuningStat, Integer> tuning = new EnumMap<>(TuningStat.class);
        tuning.putAll(TuningStat.limit(player.getAccessoryPowers().getTuning(), points(player)));
        int current = tuning.getOrDefault(stat, 0);
        int changed = switch (click) {
            case Click.Right _ -> current + 1;
            case Click.RightShift _ -> current + 10;
            case Click.Left _ -> current - 1;
            case Click.LeftShift _ -> current - 10;
            default -> current;
        };
        int available = current + points(player) - TuningStat.points(tuning);
        int assigned = Math.clamp(changed, 0, available);
        if (assigned == current) return;
        tuning.put(stat, assigned);
        if (assigned == 0) tuning.remove(stat);
        tune(ctx, tuning);
    }

    private static void tune(ViewContext ctx, Map<TuningStat, Integer> tuning) {
        SkyBlockPlayer player = (SkyBlockPlayer) ctx.player();
        player.getAccessoryPowers().setTuning(tuning);
        AccessoryBagService.savePowers(player);
        ctx.session(DefaultState.class).refresh();
    }

    private static void clickTemplate(ViewContext ctx, int template, Click click) {
        SkyBlockPlayer player = (SkyBlockPlayer) ctx.player();
        DatapointAccessoryPowers.AccessoryPowers powers = player.getAccessoryPowers();
        Map<TuningStat, Integer> saved = powers.getTemplates().get(template);

        if (saved == null) {
            if (player.getBits() < TEMPLATE_COST) {
                player.sendMessage("<c>Not enough bits!");
                return;
            }
            player.removeBits(TEMPLATE_COST);
            powers.getTemplates().put(template, Map.of());
        } else if (click instanceof Click.Right || click instanceof Click.RightShift) {
            powers.getTemplates().put(template, powers.getTuning());
        } else if (saved.isEmpty()) {
            return;
        } else {
            powers.setTuning(TuningStat.limit(saved, points(player)));
        }
        AccessoryBagService.savePowers(player);
        player.playSuccessSound();
        ctx.session(DefaultState.class).refresh();
    }

    private static ItemStack.Builder statItem(SkyBlockPlayer player, TuningStat stat) {
        ItemStatistic statistic = stat.getStatistic();
        Map<TuningStat, Integer> tuning = TuningStat.limit(player.getAccessoryPowers().getTuning(), points(player));
        int assigned = tuning.getOrDefault(stat, 0);
        double bonus = assigned * stat.getPerPoint();
        double total = player.getStatistics().allStatistics().getOverall(statistic);

        List<Text> lore = new ArrayList<>();
        ItemStatistics.getDescription(statistic).forEach(line -> lore.add(Text.parse(line)));
        lore.add(Text.empty());
        lore.add(Text.of("<7>You have: <color:{}>{}", statistic.getDisplayColor(),
                StringUtility.commaify(Math.round(total - bonus)))
                .appendIf(bonus > 0, " <7>+ <color:{}>{}<glyph:'{}'>", statistic.getDisplayColor(),
                        BagPowerText.signed(bonus).substring(1), statistic.getSymbol().name()));
        lore.add(Text.of("<8><m>------------------------"));
        lore.add(Text.of("<7>Stat has: {} points", assigned == 0 ? Text.of("<c>0") : Text.of("<e>{}", assigned)));
        lore.add(Text.of("<7>Per point: <color:{}>{}", statistic.getDisplayColor(),
                BagPowerText.signed(stat.getPerPoint())));
        lore.add(Text.of("<7>Points left: {}", points(player) - TuningStat.points(tuning)));
        lore.add(Text.empty());
        lore.add(Text.of("<e>Right-Click to add a point!"));
        if (assigned > 0) lore.add(Text.of("<e>Left-Click to remove a point!"));
        lore.add(Text.of("<8>Hold sneak for 10 points!"));

        Text name = Text.of("<color:{}><glyph:'{}'> {}", statistic.getDisplayColor(), statistic.getSymbol().name(),
                statistic.getDisplayName());
        return statistic.getIconTexture() == null ? ItemStacks.item(statistic.getIconMaterial(), 1, name, lore)
                : ItemStacks.head(statistic.getIconTexture(), 1, name, lore);
    }

    private static ItemStack.Builder templateItem(SkyBlockPlayer player, int template) {
        Map<TuningStat, Integer> saved = player.getAccessoryPowers().getTemplates().get(template);
        if (saved == null) {
            return ItemStacks.item(Material.GRAY_DYE, """
                    <c>Tuning Template
                    <8>Tuning Template #{}

                    <7>Save and load your stats tuning
                    <7>in this convenient template
                    <7>slot!

                    <7>Cost: <b>10,000 Bits

                    {}""", template, player.getBits() < TEMPLATE_COST
                    ? Text.of("<c>Not enough bits!") : Text.of("<e>Click to purchase!"));
        }

        List<Text> lore = new ArrayList<>(List.of(Text.of("<8>Tuning Template #{}", template), Text.empty()));
        if (saved.isEmpty()) {
            lore.add(Text.of("<7>There is no template stored in this"));
            lore.add(Text.of("<7>slot."));
        } else {
            lore.addAll(BagPowerText.statistics(TuningStat.statistics(saved)));
        }
        lore.add(Text.empty());
        lore.add(Text.of("<e>Right-Click to save!"));
        lore.add(Text.of("<e>Left-Click to load!"));
        return ItemStacks.item(saved.isEmpty() ? Material.PAPER : Material.FILLED_MAP, 1,
                Text.of("<a>Tuning Template #{}", template), lore);
    }

    private static int points(SkyBlockPlayer player) {
        return player.getMagicalPower() / AccessoryPower.POWER_PER_TUNING_POINT;
    }
}
