package net.swofty.type.skyblockgeneric.event.actions.player;

import net.swofty.type.skyblockgeneric.item.components.WispUpgradeComponent;
import net.swofty.type.skyblockgeneric.item.components.PetFoodComponent;
import net.swofty.type.skyblockgeneric.item.components.PetItemComponent;
import net.minestom.server.entity.PlayerHand;
import net.minestom.server.event.player.PlayerEntityInteractEvent;
import net.swofty.type.generic.event.EventNodes;
import net.swofty.type.generic.event.HypixelEventClass;
import net.swofty.type.generic.event.phase.EventPhase;
import net.swofty.type.generic.event.phase.PhasedEvent;
import net.swofty.type.skyblockgeneric.entity.PetEntityImpl;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.components.PetSkinComponent;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

public class ActionPlayerInteractPet implements HypixelEventClass {
    @PhasedEvent(node = EventNodes.PLAYER, requireDataLoaded = true, phase = EventPhase.GAMEPLAY)
    public void run(PlayerEntityInteractEvent event) {
        if (event.getHand() != PlayerHand.MAIN) return;
        if (!(event.getTarget() instanceof PetEntityImpl target)) return;

        SkyBlockPlayer player = (SkyBlockPlayer) event.getPlayer();
        SkyBlockItem heldItem = new SkyBlockItem(player.getItemInMainHand());
        if (heldItem.hasComponent(PetSkinComponent.class)) {
            heldItem.getComponent(PetSkinComponent.class).apply(player, heldItem, target);
        } else if (heldItem.hasComponent(PetItemComponent.class)) {
            heldItem.getComponent(PetItemComponent.class).apply(player, heldItem, target);
        } else if (heldItem.hasComponent(WispUpgradeComponent.class)) {
            heldItem.getComponent(WispUpgradeComponent.class).apply(player, target);
        } else if (heldItem.hasComponent(PetFoodComponent.class)) {
            heldItem.getComponent(PetFoodComponent.class).offer(player, heldItem, target);
        }
    }
}
