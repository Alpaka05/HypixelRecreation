package net.swofty.type.crimsonisle.events;

import net.minestom.server.entity.PlayerHand;
import net.minestom.server.event.entity.EntityAttackEvent;
import net.minestom.server.event.player.PlayerBlockBreakEvent;
import net.minestom.server.event.player.PlayerBlockInteractEvent;
import net.minestom.server.event.player.PlayerBlockPlaceEvent;
import net.minestom.server.event.player.PlayerCancelDiggingEvent;
import net.minestom.server.event.player.PlayerDisconnectEvent;
import net.minestom.server.event.player.PlayerEntityInteractEvent;
import net.minestom.server.event.player.PlayerHandAnimationEvent;
import net.minestom.server.event.player.PlayerSpawnEvent;
import net.minestom.server.event.player.PlayerStartDiggingEvent;
import net.minestom.server.event.player.PlayerUseItemEvent;
import net.minestom.server.event.trait.PlayerEvent;
import net.swofty.type.crimsonisle.kuudra.KuudraPlayer;
import net.swofty.type.crimsonisle.kuudra.KuudraRun;
import net.swofty.type.generic.event.EventNodes;
import net.swofty.type.generic.event.HypixelEventClass;
import net.swofty.type.generic.event.phase.EventPhase;
import net.swofty.type.generic.event.phase.PhasedEvent;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import org.jetbrains.annotations.Nullable;

/** Hands the input of players in a Kuudra run to the run. */
public class ActionKuudra implements HypixelEventClass {
    @PhasedEvent(node = EventNodes.PLAYER, requireDataLoaded = true, phase = EventPhase.GAMEPLAY)
    public void onSpawn(PlayerSpawnEvent event) {
        KuudraRun run = run(event);
        if (event.isFirstSpawn() && run != null) run.join((KuudraPlayer) event.getPlayer());
    }

    @PhasedEvent(node = EventNodes.PLAYER, requireDataLoaded = false, phase = EventPhase.GAMEPLAY)
    public void onDisconnect(PlayerDisconnectEvent event) {
        KuudraRun run = run(event);
        if (run != null) run.leave((KuudraPlayer) event.getPlayer());
    }

    @PhasedEvent(node = EventNodes.PLAYER, requireDataLoaded = true, phase = EventPhase.GAMEPLAY)
    public void onInteract(PlayerEntityInteractEvent event) {
        KuudraRun run = run(event);
        if (run != null && event.getHand() == PlayerHand.MAIN) run.onInteract((KuudraPlayer) event.getPlayer(), event.getTarget());
    }

    @PhasedEvent(node = EventNodes.ALL, requireDataLoaded = true, phase = EventPhase.GAMEPLAY)
    public void onPunch(EntityAttackEvent event) {
        if (!(event.getEntity() instanceof KuudraPlayer player)) return;
        KuudraRun run = player.getRun();
        if (run != null) run.onPunch(player, event.getTarget());
    }

    @PhasedEvent(node = EventNodes.PLAYER, requireDataLoaded = true, phase = EventPhase.GAMEPLAY)
    public void onSwing(PlayerHandAnimationEvent event) {
        KuudraRun run = run(event);
        if (run != null && event.getHand() == PlayerHand.MAIN) run.onSwing((KuudraPlayer) event.getPlayer());
    }

    @PhasedEvent(node = EventNodes.PLAYER, requireDataLoaded = true, phase = EventPhase.GAMEPLAY)
    public void onStartDigging(PlayerStartDiggingEvent event) {
        KuudraRun run = run(event);
        if (run != null) run.onStartDigging((KuudraPlayer) event.getPlayer(), event.getBlockPosition());
    }

    @PhasedEvent(node = EventNodes.PLAYER, requireDataLoaded = true, phase = EventPhase.GAMEPLAY)
    public void onStopDigging(PlayerCancelDiggingEvent event) {
        KuudraRun run = run(event);
        if (run != null) run.onStopDigging((KuudraPlayer) event.getPlayer());
    }

    @PhasedEvent(node = EventNodes.PLAYER, requireDataLoaded = true, phase = EventPhase.GAMEPLAY)
    public void onBlockClick(PlayerBlockInteractEvent event) {
        KuudraRun run = run(event);
        if (run == null || event.getHand() != PlayerHand.MAIN) return;
        KuudraPlayer player = (KuudraPlayer) event.getPlayer();
        if (run.onBlockClick(player, event.getBlockPosition())
                || run.onUseItem(player, new SkyBlockItem(player.getItemInMainHand()).getAttributeHandler().getPotentialType())) {
            event.setBlockingItemUse(true);
        }
    }

    @PhasedEvent(node = EventNodes.PLAYER, requireDataLoaded = true, phase = EventPhase.GAMEPLAY)
    public void onUseItem(PlayerUseItemEvent event) {
        KuudraRun run = run(event);
        if (run != null && event.getHand() == PlayerHand.MAIN) {
            run.onUseItem((KuudraPlayer) event.getPlayer(), new SkyBlockItem(event.getItemStack()).getAttributeHandler().getPotentialType());
        }
    }

    @PhasedEvent(node = EventNodes.PLAYER)
    public void onBreak(PlayerBlockBreakEvent event) {
        if (run(event) != null) event.setCancelled(true);
    }

    @PhasedEvent(node = EventNodes.PLAYER)
    public void onPlace(PlayerBlockPlaceEvent event) {
        if (run(event) != null) event.setCancelled(true);
    }

    private static @Nullable KuudraRun run(PlayerEvent event) {
        return event.getPlayer() instanceof KuudraPlayer player ? player.getRun() : null;
    }
}
