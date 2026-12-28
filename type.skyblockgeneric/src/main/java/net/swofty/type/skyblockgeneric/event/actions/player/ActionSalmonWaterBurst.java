package net.swofty.type.skyblockgeneric.event.actions.player;

import net.minestom.server.coordinate.Vec;
import net.minestom.server.event.player.PlayerInputEvent;
import net.minestom.server.instance.block.Block;
import net.swofty.type.generic.event.EventNodes;
import net.swofty.type.generic.event.HypixelEventClass;
import net.swofty.type.generic.event.phase.EventPhase;
import net.swofty.type.generic.event.phase.PhasedEvent;
import net.swofty.type.skyblockgeneric.item.set.ArmorSetRegistry;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

/** Salmon Armor: sneaking in water bursts the wearer forward. */
public class ActionSalmonWaterBurst implements HypixelEventClass {
    private static final int MANA_COST = 20;
    private static final double BURST_SPEED = 20D;

    @PhasedEvent(node = EventNodes.PLAYER, requireDataLoaded = true, phase = EventPhase.GAMEPLAY)
    public void run(PlayerInputEvent event) {
        if (!event.hasPressedShiftKey()) return;
        SkyBlockPlayer player = (SkyBlockPlayer) event.getPlayer();
        if (player.getArmorSet() != ArmorSetRegistry.SALMON || player.getMana() < MANA_COST) return;
        if (!player.getInstance().getBlock(player.getPosition()).compare(Block.WATER)) return;

        player.setMana(player.getMana() - MANA_COST);
        Vec direction = player.getPosition().direction();
        player.setVelocity(direction.mul(BURST_SPEED));
    }
}
