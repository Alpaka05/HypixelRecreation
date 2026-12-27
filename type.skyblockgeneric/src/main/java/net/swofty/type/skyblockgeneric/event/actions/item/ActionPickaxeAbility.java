package net.swofty.type.skyblockgeneric.event.actions.item;

import net.minestom.server.entity.PlayerHand;
import net.minestom.server.event.player.PlayerUseItemEvent;
import net.swofty.type.generic.event.EventNodes;
import net.swofty.type.generic.event.HypixelEventClass;
import net.swofty.type.generic.event.phase.EventPhase;
import net.swofty.type.generic.event.phase.PhasedEvent;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.skilltree.HotmAbilityService;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

public class ActionPickaxeAbility implements HypixelEventClass {

    @PhasedEvent(node = EventNodes.PLAYER, requireDataLoaded = true, phase = EventPhase.GAMEPLAY)
    public void run(PlayerUseItemEvent event) {
        if (event.getHand() != PlayerHand.MAIN) return;
        HotmAbilityService.use((SkyBlockPlayer) event.getPlayer(), new SkyBlockItem(event.getItemStack()));
    }
}
