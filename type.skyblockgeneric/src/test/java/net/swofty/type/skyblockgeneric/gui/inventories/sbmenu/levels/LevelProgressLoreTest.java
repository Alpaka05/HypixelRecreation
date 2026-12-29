package net.swofty.type.skyblockgeneric.gui.inventories.sbmenu.levels;

import net.swofty.commons.text.Text;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointSkyBlockExperience.PlayerSkyBlockExperience;
import net.swofty.type.skyblockgeneric.levels.SkyBlockLevelStep;
import net.swofty.type.skyblockgeneric.levels.SkyBlockLevelTask;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LevelProgressLoreTest {
    private static List<String> plain(List<Text> lore) {
        return lore.stream().map(Text::plain).toList();
    }

    @Test
    void percentagesOnlyShowADecimalWhenThereIsOne() {
        assertEquals("0", LevelProgressLore.percent(0));
        assertEquals("50", LevelProgressLore.percent(0.5));
        assertEquals("33.3", LevelProgressLore.percent(1 / 3D));
        assertEquals("99.9", LevelProgressLore.percent(0.9999));
        assertEquals("100", LevelProgressLore.percent(1));
    }

    @Test
    void barsStopAtTheEnd() {
        assertTrue(LevelProgressLore.bar(1_500, 1_000, " XP").plain().endsWith("1,500/1,000 XP"));
        assertTrue(LevelProgressLore.bar(0, 0, "").plain().endsWith("0/0"));
    }

    @Test
    void uncappedTasksShowWhatTheyGave() {
        List<String> lore = plain(GUILevelTasks.lore(SkyBlockLevelTask.PET_SCORE, new PlayerSkyBlockExperience()));
        assertTrue(lore.contains("XP Gained from Task: 0 XP"), lore.toString());
        assertTrue(lore.contains("This task is worth 0% of your"), lore.toString());
    }

    @Test
    void stepsTellWhatIsNext() {
        SkyBlockLevelStep first = SkyBlockLevelStep.of("test-1", 20, "Boss", "Boss I", null);
        SkyBlockLevelStep second = SkyBlockLevelStep.of("test-2", 30, "Boss", "Boss II", null);
        PlayerSkyBlockExperience experience = new PlayerSkyBlockExperience(List.of(first.cause()), null);

        List<String> open = plain(GUILevelTaskSteps.lore(List.of(first, second), experience));
        assertTrue(open.contains("Total Progress: 40%"), open.toString());
        assertTrue(open.contains("Boss II") && open.contains("+30 SkyBlock XP"), open.toString());
        assertTrue(plain(GUILevelTaskSteps.lore(List.of(first), experience)).contains("COMPLETED!"));
        assertTrue(plain(GUILevelTaskSteps.lore(List.of(second), experience)).contains("This task can only be completed once!"));
    }
}
