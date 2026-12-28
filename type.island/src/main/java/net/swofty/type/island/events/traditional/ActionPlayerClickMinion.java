package net.swofty.type.island.events.traditional;

import net.swofty.type.skyblockgeneric.minion.MinionRegistry;
import net.swofty.type.skyblockgeneric.minion.IslandMinionData;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.commons.skyblock.item.ItemType;
import net.minestom.server.item.ItemStack;
import net.minestom.server.entity.PlayerHand;
import net.minestom.server.event.player.PlayerEntityInteractEvent;
import net.swofty.type.generic.event.EventNodes;
import net.swofty.type.generic.event.HypixelEventClass;
import net.swofty.type.generic.event.phase.EventPhase;
import net.swofty.type.generic.event.phase.PhasedEvent;
import net.swofty.type.skyblockgeneric.entity.MinionEntityImpl;
import net.swofty.type.skyblockgeneric.gui.inventories.GUIMinion;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.time.Duration;

public class ActionPlayerClickMinion implements HypixelEventClass {
    private static final long EYEDROPS_DURATION = Duration.ofDays(1).toMillis();

    @PhasedEvent(node = EventNodes.PLAYER, requireDataLoaded = true, phase = EventPhase.GAMEPLAY)
    public void run(PlayerEntityInteractEvent event) {
        if (event.getHand() != PlayerHand.MAIN) return;
        SkyBlockPlayer player = (SkyBlockPlayer) event.getPlayer();

        if (player.isGuest()) return;

        if (event.getTarget() instanceof MinionEntityImpl minion) {
            IslandMinionData.IslandMinion islandMinion = minion.getIslandMinion();
            ItemStack held = player.getItemInMainHand();
            if (islandMinion.getMinion() == MinionRegistry.INFERNO
                    && new SkyBlockItem(held).getAttributeHandler().getPotentialType() == ItemType.CAPSAICIN_EYEDROPS_NO_CHARGES
                    && System.currentTimeMillis() >= islandMinion.getEyedropsUntil()) {
                islandMinion.setEyedropsUntil(System.currentTimeMillis() + EYEDROPS_DURATION);
                player.setItemInMainHand(held.consume(1));
                player.playSuccessSound();
                return;
            }
            new GUIMinion(islandMinion).open(player);
        }
    }
}
