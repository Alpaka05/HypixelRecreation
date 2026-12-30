package net.swofty.type.skyblockgeneric.event.actions.custom;

import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.generic.event.EventNodes;
import net.swofty.type.generic.event.HypixelEventClass;
import net.swofty.type.generic.event.phase.EventPhase;
import net.swofty.type.generic.event.phase.PhasedEvent;
import net.swofty.type.skyblockgeneric.event.custom.PlayerKilledSkyBlockMobEvent;
import net.swofty.type.skyblockgeneric.item.handlers.ability.abilities.ShadowstepAbility;

/** Any kill makes Silent Death's Shadowstep ready again. */
public class ActionShadowstepKill implements HypixelEventClass {
    @PhasedEvent(node = EventNodes.CUSTOM, requireDataLoaded = true, phase = EventPhase.GAMEPLAY)
    public void run(PlayerKilledSkyBlockMobEvent event) {
        event.getPlayer().getAbilityHandler().resetCooldown(ItemType.SILENT_DEATH, ShadowstepAbility.ID);
    }
}
