package net.swofty.type.skyblockgeneric.item.events;

import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.type.generic.event.EventNodes;
import net.swofty.type.generic.event.HypixelEventClass;
import net.swofty.type.generic.event.phase.EventPhase;
import net.swofty.type.generic.event.phase.PhasedEvent;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentType;
import net.swofty.type.skyblockgeneric.enchantment.SkyBlockEnchantment;
import net.swofty.type.skyblockgeneric.enchantment.impl.EnchantmentCompact;
import net.swofty.type.skyblockgeneric.event.custom.CustomBlockBreakEvent;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.updater.PlayerItemOrigin;
import net.swofty.type.skyblockgeneric.region.mining.MineableBlock;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

/** Compact counts the mined blocks of a tool, Cultivating the crops harvested with it. */
public final class StackingToolEvents implements HypixelEventClass {
    @PhasedEvent(node = EventNodes.CUSTOM, requireDataLoaded = true, phase = EventPhase.GAMEPLAY)
    public void onBreak(CustomBlockBreakEvent event) {
        MineableBlock block = MineableBlock.get(event.getMaterial());
        if (block == null || event.getPlayerPlaced()) return;
        SkyBlockPlayer player = event.getPlayer();
        SkyBlockItem tool = new SkyBlockItem(player.getItemInMainHand());

        if (block.isMiningBlock()) {
            SkyBlockEnchantment compact = tool.getAttributeHandler().getEnchantment(EnchantmentType.COMPACT);
            if (compact == null || !compact.isUsableBy(player)) return;
            ReforgeBonusEvents.rollEnchantedForm(event, EnchantmentCompact.enchantedItemChance(compact.level()) / 100);
            count(player, EnchantmentType.COMPACT, 1);
        } else if (block.getBlockType().baseSkillFortune() == ItemStatistic.FARMING_FORTUNE) {
            SkyBlockEnchantment cultivating = tool.getAttributeHandler().getEnchantment(EnchantmentType.CULTIVATING);
            int harvested = event.getDrops().stream().mapToInt(SkyBlockItem::getAmount).sum();
            if (cultivating == null || harvested == 0 || !cultivating.isUsableBy(player)) return;
            count(player, EnchantmentType.CULTIVATING, harvested);
        }
    }

    private static void count(SkyBlockPlayer player, EnchantmentType type, int amount) {
        player.updateItem(PlayerItemOrigin.MAIN_HAND, item -> item.getAttributeHandler().addStackingProgress(type, amount));
    }
}
