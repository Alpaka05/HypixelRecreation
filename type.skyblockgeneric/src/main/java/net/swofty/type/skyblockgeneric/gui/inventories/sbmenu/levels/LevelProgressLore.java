package net.swofty.type.skyblockgeneric.gui.inventories.sbmenu.levels;

import lombok.experimental.UtilityClass;
import net.swofty.commons.StringUtility;
import net.swofty.commons.text.Text;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointSkyBlockExperience.PlayerSkyBlockExperience;
import net.swofty.type.skyblockgeneric.levels.SkyBlockLevelTask;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** The progress lines the menus around SkyBlock XP share. */
@UtilityClass
class LevelProgressLore {
    private static final String BAR = "─────────────────";
    private static final int LINE_LENGTH = 34;

    static String percent(double share) {
        double percent = Math.floor(share * 1_000) / 10;
        return percent == Math.floor(percent) ? String.valueOf((int) percent) : String.format(Locale.US, "%.1f", percent);
    }

    static Text bar(double done, double total, String unit) {
        int filled = total <= 0 ? 0 : (int) Math.min(BAR.length(), done / total * BAR.length());
        return Text.of("<3><m>{}<f>{}<r> <b>{:,}<3>/<b>{:,}{}", BAR.substring(0, filled), BAR.substring(filled),
                Math.round(done), Math.round(total), unit);
    }

    static List<Text> wrap(String description) {
        return StringUtility.splitByWordAndLength(description, LINE_LENGTH).stream().map(line -> Text.of("<7>{}", line)).toList();
    }

    static List<Text> totalProgress(SkyBlockLevelTask task, PlayerSkyBlockExperience experience) {
        if (!task.isCapped()) return List.of(Text.of("<7>XP Gained from Task: <b>{:,} XP", Math.round(task.getXp(experience))));
        return List.of(Text.of("<7>Total Progress: <3>{}%", percent(task.getProgress(experience))),
                bar(task.getXp(experience), task.getMaximumXp(), " XP"));
    }

    static List<Text> shareOfTotal(SkyBlockLevelTask task, PlayerSkyBlockExperience experience) {
        double total = experience.getTotalXP();
        return List.of(Text.of("<7>This task is worth <b>{}% <7>of your", percent(total == 0 ? 0 : task.getXp(experience) / total)),
                Text.of("<7>Total SkyBlock XP!"));
    }

    static List<Text> spaced(List<List<Text>> sections) {
        List<Text> lore = new ArrayList<>();
        for (List<Text> section : sections) {
            if (!lore.isEmpty()) lore.add(Text.empty());
            lore.addAll(section);
        }
        return lore;
    }
}
