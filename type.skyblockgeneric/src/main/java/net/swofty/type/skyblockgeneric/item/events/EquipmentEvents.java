package net.swofty.type.skyblockgeneric.item.events;

import net.minestom.server.event.entity.EntityDamageEvent;
import net.minestom.server.event.player.PlayerUseItemEvent;
import net.minestom.server.item.ItemStack;
import net.swofty.type.generic.event.EventNodes;
import net.swofty.type.generic.event.HypixelEventClass;
import net.swofty.type.generic.event.phase.EventPhase;
import net.swofty.type.generic.event.phase.PhasedEvent;
import net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler;
import net.swofty.type.skyblockgeneric.event.custom.PlayerKilledSkyBlockMobEvent;
import net.swofty.type.skyblockgeneric.hunting.AttributeCombat;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.components.InteractableComponent;
import net.swofty.type.skyblockgeneric.item.handlers.equipment.EquipmentEffects;
import net.swofty.type.skyblockgeneric.item.handlers.necromancy.Necromancy;
import net.swofty.type.skyblockgeneric.loadout.LoadoutManager;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

public final class EquipmentEvents implements HypixelEventClass {
    @PhasedEvent(node = EventNodes.CUSTOM, requireDataLoaded = true, phase = EventPhase.GAMEPLAY)
    public void onKill(PlayerKilledSkyBlockMobEvent event) {
        EquipmentEffects.onMobKill(event.getPlayer(), event.getKilledMob());
        Necromancy.onMobKilled(event.getPlayer(), event.getKilledMob());
    }

    @PhasedEvent(node = EventNodes.ENTITY, requireDataLoaded = false, phase = EventPhase.GAMEPLAY)
    public void onDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof SkyBlockPlayer player) || SkyBlockDataHandler.getUser(player) == null) return;
        event.getDamage().setAmount(EquipmentEffects.modifyFireDamage(player, event.getDamage().getType(),
                event.getDamage().getAmount()));
        AttributeCombat.onDamaged(player);
    }

    @PhasedEvent(node = EventNodes.PLAYER, requireDataLoaded = true, phase = EventPhase.GAMEPLAY)
    public void onUse(PlayerUseItemEvent event) {
        SkyBlockPlayer player = (SkyBlockPlayer) event.getPlayer();
        SkyBlockItem item = new SkyBlockItem(event.getItemStack());
        if (item.hasComponent(InteractableComponent.class) || player.getOpenInventory() != null
                || event.getItemStack().amount() != 1) return;
        SkyBlockItem previous = LoadoutManager.equipPiece(player, item);
        if (previous != null) player.setItemInMainHand(previous.isAir() ? ItemStack.AIR : previous.getItemStack());
    }
}
