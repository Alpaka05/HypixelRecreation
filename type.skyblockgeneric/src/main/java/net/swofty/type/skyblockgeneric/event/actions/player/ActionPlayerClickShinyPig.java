package net.swofty.type.skyblockgeneric.event.actions.player;

import net.minestom.server.entity.PlayerHand;
import net.minestom.server.event.player.PlayerEntityInteractEvent;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.generic.event.EventNodes;
import net.swofty.type.generic.event.HypixelEventClass;
import net.swofty.type.generic.event.phase.EventPhase;
import net.swofty.type.generic.event.phase.PhasedEvent;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.pigyear.MobShinyPig;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.seasonal.pig.ShinyOrb;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

public class ActionPlayerClickShinyPig implements HypixelEventClass {

    @PhasedEvent(node = EventNodes.PLAYER, requireDataLoaded = true, phase = EventPhase.GAMEPLAY)
    public void run(PlayerEntityInteractEvent event) {
        if (event.getHand() != PlayerHand.MAIN || !(event.getTarget() instanceof MobShinyPig pig)) return;

        SkyBlockPlayer player = (SkyBlockPlayer) event.getPlayer();
        if (new SkyBlockItem(player.getItemInMainHand()).getAttributeHandler().getPotentialType() == ItemType.SHINY_ORB) {
            ShinyOrb.place(player, pig);
        }
    }
}
