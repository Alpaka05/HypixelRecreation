package net.swofty.type.skyblockgeneric.item.events;

import net.swofty.commons.skyblock.item.PotatoType;
import net.swofty.type.generic.event.EventNodes;
import net.swofty.type.generic.event.HypixelEventClass;
import net.swofty.type.generic.event.phase.EventPhase;
import net.swofty.type.generic.event.phase.PhasedEvent;
import net.swofty.type.skyblockgeneric.event.custom.CustomBlockBreakEvent;
import net.swofty.type.skyblockgeneric.event.custom.PlayerKilledSkyBlockMobEvent;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.components.HotPotatoableComponent;
import net.swofty.type.skyblockgeneric.item.components.SkillableMineComponent;
import net.swofty.type.skyblockgeneric.item.upgrade.ItemModifier;
import net.swofty.type.skyblockgeneric.skill.SkillCategories;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

/** Counts the kills of a weapon or the crops of a farming tool that carries a Book of Stats. */
public final class BookOfStatsEvents implements HypixelEventClass {
    @PhasedEvent(node = EventNodes.CUSTOM, requireDataLoaded = true, phase = EventPhase.GAMEPLAY)
    public void onKill(PlayerKilledSkyBlockMobEvent event) {
        count(event.getPlayer(), true);
    }

    @PhasedEvent(node = EventNodes.CUSTOM, requireDataLoaded = true, phase = EventPhase.GAMEPLAY)
    public void onHarvest(CustomBlockBreakEvent event) {
        if (event.getPlayerPlaced()) return;
        SkyBlockItem block = new SkyBlockItem(event.getMaterial());
        if (block.hasComponent(SkillableMineComponent.class)
                && block.getComponent(SkillableMineComponent.class).getCategory() == SkillCategories.FARMING) {
            count(event.getPlayer(), false);
        }
    }

    private static void count(SkyBlockPlayer player, boolean kill) {
        SkyBlockItem held = new SkyBlockItem(player.getItemInMainHand());
        boolean weapon = held.hasComponent(HotPotatoableComponent.class)
                && held.getComponent(HotPotatoableComponent.class).getPotatoType() == PotatoType.WEAPONS;
        if (weapon != kill || ItemModifier.BOOK_OF_STATS.countOn(held) == 0) return;
        player.updateItemInSlot(player.getHeldSlot(), item -> item.getAttributeHandler()
                .setStatsBookCount(item.getAttributeHandler().getStatsBookCount() + 1));
    }
}
