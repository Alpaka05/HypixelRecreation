package net.swofty.type.skyblockgeneric.event.actions.custom;

import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.generic.event.EventNodes;
import net.swofty.type.generic.event.HypixelEventClass;
import net.swofty.type.generic.event.phase.EventPhase;
import net.swofty.type.generic.event.phase.PhasedEvent;
import net.swofty.type.skyblockgeneric.event.custom.PlayerKilledSkyBlockMobEvent;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.user.statistics.TemporaryStatistic;

public class ActionReaperOrbMobKill implements HypixelEventClass {
    @PhasedEvent(node = EventNodes.CUSTOM, requireDataLoaded = true, phase = EventPhase.GAMEPLAY)
    public void run(PlayerKilledSkyBlockMobEvent event) {
        SkyBlockPlayer player = event.getPlayer();
        if (player.getStatistics().getActiveAccessories().contains(ItemType.REAPER_ORB)) {
            player.getStatistics().boostStatistic(TemporaryStatistic.builder()
                    .withStatistics(ItemStatistics.builder().withBase(ItemStatistic.STRENGTH, 2D).build())
                    .withExpirationInMs(5_000)
                    .build());
        }
    }
}
