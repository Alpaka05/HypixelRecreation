package net.swofty.type.skyblockgeneric.event.actions.custom;

import net.swofty.type.generic.event.EventNodes;
import net.swofty.type.generic.event.HypixelEventClass;
import net.swofty.type.generic.event.phase.EventPhase;
import net.swofty.type.generic.event.phase.PhasedEvent;
import net.swofty.type.skyblockgeneric.event.custom.PlayerKilledSkyBlockMobEvent;
import net.swofty.type.skyblockgeneric.seasonal.WitchIngredients;
import net.swofty.type.skyblockgeneric.seasonal.ZodiacYear;
import net.swofty.type.skyblockgeneric.seasonal.spooky.CandyDrops;
import net.swofty.type.skyblockgeneric.seasonal.spooky.SpookyFestival;
import net.swofty.type.skyblockgeneric.seasonal.spooky.TrickOrTreat;

public class ActionSeasonalMobKill implements HypixelEventClass {

    @PhasedEvent(node = EventNodes.CUSTOM, requireDataLoaded = true, phase = EventPhase.GAMEPLAY)
    public void run(PlayerKilledSkyBlockMobEvent event) {
        if (SpookyFestival.isActive()) {
            CandyDrops.roll(event.getPlayer(), event.getKilledMob());
            TrickOrTreat.roll(event.getPlayer(), event.getKilledMob().getPosition());
        }
        if (ZodiacYear.WITCH.isActive()) WitchIngredients.roll(event.getPlayer(), event.getKilledMob());
    }
}
