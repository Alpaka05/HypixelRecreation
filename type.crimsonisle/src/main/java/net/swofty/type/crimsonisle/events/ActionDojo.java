package net.swofty.type.crimsonisle.events;

import net.minestom.server.entity.EntityProjectile;
import net.minestom.server.event.entity.EntityAttackEvent;
import net.minestom.server.event.entity.EntityDamageEvent;
import net.minestom.server.event.entity.projectile.ProjectileCollideWithBlockEvent;
import net.minestom.server.event.inventory.InventoryOpenEvent;
import net.minestom.server.event.inventory.InventoryPreClickEvent;
import net.minestom.server.event.item.PlayerCancelItemUseEvent;
import net.minestom.server.event.item.ItemDropEvent;
import net.minestom.server.event.player.PlayerBlockBreakEvent;
import net.minestom.server.event.player.PlayerBlockPlaceEvent;
import net.minestom.server.event.player.PlayerDisconnectEvent;
import net.minestom.server.event.player.PlayerSwapItemEvent;
import net.minestom.server.event.player.PlayerUseItemEvent;
import net.minestom.server.entity.Player;
import net.minestom.server.item.Material;
import net.swofty.type.crimsonisle.dojo.DojoManager;
import net.swofty.type.crimsonisle.dojo.DojoSession;
import net.swofty.type.crimsonisle.dojo.tests.MasterySession;
import net.swofty.type.crimsonisle.faction.RescueMission;
import net.swofty.type.generic.event.EventNodes;
import net.swofty.type.generic.event.HypixelEventClass;
import net.swofty.type.generic.event.phase.EventPhase;
import net.swofty.type.generic.event.phase.PhasedEvent;
import net.swofty.type.skyblockgeneric.event.actions.item.ActionUseBow;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

public class ActionDojo implements HypixelEventClass {
    private static final double MIN_BOW_POWER = 0.1;

    @PhasedEvent(node = EventNodes.ALL)
    public void onAttack(EntityAttackEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;
        DojoSession session = DojoManager.getSession(player.getUuid());
        if (session == null) return;
        synchronized (session) {
            if (!session.isFinished()) session.handleAttack(event.getTarget());
        }
    }

    @PhasedEvent(node = EventNodes.PLAYER)
    public void onBowRelease(PlayerCancelItemUseEvent event) {
        SkyBlockPlayer player = (SkyBlockPlayer) event.getPlayer();
        if (DojoManager.getSession(player.getUuid()) == null || event.getItemStack().material() != Material.BOW) return;
        double power = ActionUseBow.getBowPower(event.getUseDuration());
        if (power < MIN_BOW_POWER) return;

        MasterySession.shootArrow(player, power);
    }

    @PhasedEvent(node = EventNodes.ALL)
    public void onArrowHit(ProjectileCollideWithBlockEvent event) {
        if (!(event.getEntity() instanceof EntityProjectile arrow) || arrow.getShooter() == null) return;
        DojoSession session = DojoManager.getSession(arrow.getShooter().getUuid());
        if (session == null) return;
        synchronized (session) {
            if (!session.isFinished()) session.handleArrowHit(event.getCollisionPosition(), arrow.getVelocity());
        }
        arrow.remove();
    }

    @PhasedEvent(node = EventNodes.ENTITY)
    public void onDamage(EntityDamageEvent event) {
        if (event.getEntity() instanceof SkyBlockPlayer player && player.isInChallenge()) event.setCancelled(true);
    }

    @PhasedEvent(node = EventNodes.PLAYER)
    public void onUseItem(PlayerUseItemEvent event) {
        SkyBlockPlayer player = (SkyBlockPlayer) event.getPlayer();
        if (player.isInChallenge() && event.getItemStack().material() == Material.BARRIER) DojoManager.cancel(player);
    }

    @PhasedEvent(node = EventNodes.PLAYER)
    public void onBreak(PlayerBlockBreakEvent event) {
        if (((SkyBlockPlayer) event.getPlayer()).isInChallenge()) event.setCancelled(true);
    }

    @PhasedEvent(node = EventNodes.PLAYER)
    public void onPlace(PlayerBlockPlaceEvent event) {
        if (((SkyBlockPlayer) event.getPlayer()).isInChallenge()) event.setCancelled(true);
    }

    @PhasedEvent(node = EventNodes.PLAYER)
    public void onDrop(ItemDropEvent event) {
        if (((SkyBlockPlayer) event.getPlayer()).isInChallenge()) event.setCancelled(true);
    }

    @PhasedEvent(node = EventNodes.PLAYER)
    public void onSwap(PlayerSwapItemEvent event) {
        if (((SkyBlockPlayer) event.getPlayer()).isInChallenge()) event.setCancelled(true);
    }

    @PhasedEvent(node = EventNodes.ALL)
    public void onInventoryClick(InventoryPreClickEvent event) {
        if (((SkyBlockPlayer) event.getPlayer()).isInChallenge()) event.setCancelled(true);
    }

    @PhasedEvent(node = EventNodes.ALL)
    public void onInventoryOpen(InventoryOpenEvent event) {
        if (!(event.getPlayer() instanceof SkyBlockPlayer player) || !player.isInChallenge()) return;
        event.setCancelled(true);
        player.sendMessage("<c>You can't open this menu in a challenge!");
    }

    @PhasedEvent(node = EventNodes.PLAYER, requireDataLoaded = true)
    public void onDisconnect(PlayerDisconnectEvent event) {
        SkyBlockPlayer player = (SkyBlockPlayer) event.getPlayer();
        DojoManager.handleDisconnect(player);
        RescueMission.abandon(player);
    }
}
