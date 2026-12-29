package net.swofty.type.skyblockgeneric.event.actions.custom.levels;

import net.swofty.commons.text.Text;
import net.swofty.type.generic.event.EventNodes;
import net.swofty.type.generic.event.HypixelEventClass;
import net.swofty.type.generic.event.phase.EventPhase;
import net.swofty.type.generic.event.phase.PhasedEvent;
import net.swofty.type.skyblockgeneric.event.actions.player.ActionAddSkyBlockXPToNametag;
import net.swofty.type.skyblockgeneric.event.custom.SkyBlockXPModificationEvent;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.levels.SkyBlockLevelRanking;
import net.swofty.type.skyblockgeneric.levels.SkyBlockLevelRequirement;
import net.swofty.type.skyblockgeneric.levels.SkyBlockLevelUnlock;
import net.swofty.type.skyblockgeneric.levels.unlocks.SkyBlockLevelStatisticUnlock;
import net.swofty.type.skyblockgeneric.user.SkyBlockActionBar;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.ArrayList;
import java.util.List;

public class ActionChangeHypixelXP implements HypixelEventClass {
    private static final int ACTION_BAR_TICKS = 60;
    private static final int ACTION_BAR_PRIORITY = 5;
    private static final String SEPARATOR = "<3><l>▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬";

    @PhasedEvent(node = EventNodes.CUSTOM, requireDataLoaded = true, phase = EventPhase.GAMEPLAY)
    public void run(SkyBlockXPModificationEvent event) {
        SkyBlockPlayer player = event.getPlayer();
        SkyBlockLevelRanking.update(player);

        SkyBlockLevelRequirement oldLevel = SkyBlockLevelRequirement.getFromTotalXP(event.getOldXP());
        SkyBlockLevelRequirement newLevel = SkyBlockLevelRequirement.getFromTotalXP(event.getNewXP());

        if (event.getTask() != null) {
            SkyBlockActionBar.getFor(player).addReplacement(SkyBlockActionBar.BarSection.DEFENSE,
                    Text.of("<b>+{} SkyBlock XP <7>({}<7>)<b> ({}/{})", Math.round(event.getNewXP() - event.getOldXP()),
                            event.getTask().getDisplayName(), player.getSkyBlockExperience().getLevelXP(),
                            newLevel.getExperienceToNextLevel()),
                    ACTION_BAR_TICKS, ACTION_BAR_PRIORITY);
        }
        if (oldLevel == newLevel) return;

        ActionAddSkyBlockXPToNametag.updatePlayerNametag(player);
        player.sendMessage(SEPARATOR);
        player.sendMessage("  <3><l>SKYBLOCK LEVEL UP </l><b>Level <8>{}➜<3>{}", oldLevel.asInt(), newLevel.asInt());
        player.sendMessage(" ");
        player.sendMessage("  <a><l>REWARDS");
        for (SkyBlockLevelUnlock unlock : unlocksBetween(oldLevel, newLevel)) {
            unlock.getDisplay(player, newLevel.asInt()).forEach(line -> player.sendMessage(Text.of("   ").append(line)));
        }
        player.sendMessage(SEPARATOR);
    }

    /** The statistics of all levels that were gained are added up. */
    static List<SkyBlockLevelUnlock> unlocksBetween(SkyBlockLevelRequirement oldLevel, SkyBlockLevelRequirement newLevel) {
        List<SkyBlockLevelUnlock> unlocks = new ArrayList<>();
        ItemStatistics statistics = ItemStatistics.empty();
        for (int level = oldLevel.asInt() + 1; level <= newLevel.asInt(); level++) {
            for (SkyBlockLevelUnlock unlock : SkyBlockLevelRequirement.getLevel(level).getUnlocks()) {
                if (unlock instanceof SkyBlockLevelStatisticUnlock statistic) {
                    statistics = ItemStatistics.add(statistics, statistic.getStatistics());
                } else {
                    unlocks.add(unlock);
                }
            }
        }
        unlocks.add(new SkyBlockLevelStatisticUnlock(statistics));
        return unlocks;
    }
}
