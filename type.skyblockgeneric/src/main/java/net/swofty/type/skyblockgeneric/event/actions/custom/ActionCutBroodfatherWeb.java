package net.swofty.type.skyblockgeneric.event.actions.custom;

import net.minestom.server.network.packet.client.play.ClientPlayerActionPacket;
import net.swofty.type.generic.event.EventNodes;
import net.swofty.type.generic.event.HypixelEventClass;
import net.swofty.type.generic.event.phase.EventPhase;
import net.swofty.type.generic.event.phase.PhasedEvent;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.slayer.ability.WebOfLies;
import net.swofty.type.skyblockgeneric.event.custom.PlayerDamageSkyBlockBlockEvent;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.slayer.gear.SlayerSword;

public class ActionCutBroodfatherWeb implements HypixelEventClass {
    @PhasedEvent(node = EventNodes.CUSTOM, requireDataLoaded = true, phase = EventPhase.GAMEPLAY)
    public void run(PlayerDamageSkyBlockBlockEvent event) {
        if (event.getStatus() != ClientPlayerActionPacket.Status.STARTED_DIGGING) return;
        SlayerSword sword = SlayerSword.of(new SkyBlockItem(event.getPlayer().getItemInMainHand()));
        if (sword != null && sword.cutsWebs()) {
            WebOfLies.cutWeb(event.getPlayer().getInstance(), event.getBlockPosition());
        }
    }
}
