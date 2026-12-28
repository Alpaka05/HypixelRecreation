package net.swofty.type.skyblockgeneric.accessory;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.minestom.server.item.ItemStack;
import net.minestom.server.item.Material;
import net.swofty.commons.StringUtility;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.commons.text.Text;
import net.swofty.type.generic.gui.inventory.ItemStacks;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import static net.swofty.commons.skyblock.statistics.ItemStatistic.*;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class BagPowerText {
    private static final List<ItemStatistic> ORDER = List.of(HEALTH, DEFENSE, TRUE_DEFENSE, STRENGTH,
            CRITICAL_CHANCE, CRITICAL_DAMAGE, BONUS_ATTACK_SPEED, FEROCITY, ABILITY_DAMAGE, INTELLIGENCE, SPEED,
            COMBAT_WISDOM);

    public static List<Text> statistics(ItemStatistics statistics) {
        return ORDER.stream().filter(statistic -> statistics.getBase(statistic) != 0)
                .map(statistic -> Text.of("<color:{}>{} {}", statistic.getDisplayColor(),
                        signed(statistics.getBase(statistic)), statistic.getDisplayName()))
                .toList();
    }

    public static ItemStack.Builder tuningItem(SkyBlockPlayer player) {
        int accessoryPower = player.getMagicalPower();
        int points = accessoryPower / AccessoryPower.POWER_PER_TUNING_POINT;
        Map<TuningStat, Integer> tuning = TuningStat.limit(player.getAccessoryPowers().getTuning(), points);
        ItemStack.Builder item = ItemStacks.item(Material.COMPARATOR, """
                <a>Stats Tuning
                <7>Optimize your build to your liking by
                <7>using <e>Tuning Points<7>.

                <7>Every <6>10 AP <7>grants <e>1 Tuning Point<7>.

                <7>Accessory Power: <6>{}
                <7>Tuning Points: <e>{}""", StringUtility.commaify(accessoryPower), points);
        int unassigned = points - TuningStat.points(tuning);
        if (unassigned > 0) ItemStacks.appendLore(item, "<7>Unassigned Points: <c>{}!!!", unassigned);
        if (!tuning.isEmpty()) {
            List<Text> lines = new ArrayList<>(List.of(Text.empty(), Text.of("<7>Your tuning:")));
            lines.addAll(BagPowerText.statistics(TuningStat.statistics(tuning)));
            ItemStacks.appendLore(item, lines);
        }
        return item;
    }

    public static String signed(double amount) {
        DecimalFormat format = new DecimalFormat("+#,##0.##;-#,##0.##", DecimalFormatSymbols.getInstance(Locale.ROOT));
        format.setRoundingMode(RoundingMode.HALF_UP);
        return format.format(amount);
    }
}
