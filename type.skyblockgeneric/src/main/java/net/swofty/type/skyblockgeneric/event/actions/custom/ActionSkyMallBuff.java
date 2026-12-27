package net.swofty.type.skyblockgeneric.event.actions.custom;

import net.swofty.commons.text.Text;
import net.swofty.type.generic.event.EventNodes;
import net.swofty.type.generic.event.HypixelEventClass;
import net.swofty.type.generic.event.phase.EventPhase;
import net.swofty.type.generic.event.phase.PhasedEvent;
import net.swofty.type.skyblockgeneric.SkyBlockGenericLoader;
import net.swofty.type.skyblockgeneric.calendar.SkyBlockCalendar;
import net.swofty.type.skyblockgeneric.event.custom.CalenderHourlyUpdateEvent;
import net.swofty.type.skyblockgeneric.skilltree.HotmPerks;
import net.swofty.type.skyblockgeneric.skilltree.HotmService;

public class ActionSkyMallBuff implements HypixelEventClass {
    private long announcedDay = -1;

    @PhasedEvent(node = EventNodes.CUSTOM, requireDataLoaded = true, phase = EventPhase.GAMEPLAY)
    public void run(CalenderHourlyUpdateEvent event) {
        if (!HotmPerks.onMiningIsland()) return;
        long day = SkyBlockCalendar.getElapsed() / SkyBlockCalendar.DAY;
        if (day == announcedDay) return;
        boolean firstCheck = announcedDay == -1;
        announcedDay = day;
        if (firstCheck) return;

        SkyBlockGenericLoader.getLoadedPlayers().forEach(player -> {
            if (!HotmPerks.has(HotmService.activeTree(player), "sky_mall")) return;
            player.sendMessage("<e>New buff<f>: {}", Text.of("<f>" + HotmPerks.skyMallBuff(player).getDescription()));
        });
    }
}
