package net.swofty.type.skyblockgeneric.item.events;

import net.minestom.server.event.player.PlayerInputEvent;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.type.generic.event.EventNodes;
import net.swofty.type.generic.event.HypixelEventClass;
import net.swofty.type.generic.event.phase.EventPhase;
import net.swofty.type.generic.event.phase.PhasedEvent;
import net.swofty.type.skyblockgeneric.event.custom.CustomBlockBreakEvent;
import net.swofty.type.skyblockgeneric.event.custom.PlayerKilledSkyBlockMobEvent;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.handlers.reforge.ReforgeBonuses;
import net.swofty.type.skyblockgeneric.region.mining.MineableBlock;
import net.swofty.type.skyblockgeneric.skilltree.HotmService;
import net.swofty.type.skyblockgeneric.skilltree.TreePowder;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.concurrent.ThreadLocalRandom;

public final class ReforgeBonusEvents implements HypixelEventClass {
    private static final double ENCHANTED_FORM_CHANCE = 0.0025;

    @PhasedEvent(node = EventNodes.PLAYER, requireDataLoaded = true, phase = EventPhase.GAMEPLAY)
    public void onSneak(PlayerInputEvent event) {
        if (event.hasPressedShiftKey()) ReforgeBonuses.onSneak((SkyBlockPlayer) event.getPlayer());
    }

    @PhasedEvent(node = EventNodes.CUSTOM, requireDataLoaded = true, phase = EventPhase.GAMEPLAY)
    public void onKill(PlayerKilledSkyBlockMobEvent event) {
        ReforgeBonuses.onMobKilled(event.getPlayer(), event.getKilledMob());
    }

    @PhasedEvent(node = EventNodes.CUSTOM, requireDataLoaded = true, phase = EventPhase.GAMEPLAY)
    public void onBreak(CustomBlockBreakEvent event) {
        MineableBlock block = MineableBlock.get(event.getMaterial());
        if (block == null || event.getPlayerPlaced()) return;
        SkyBlockPlayer player = event.getPlayer();
        SkyBlockItem tool = new SkyBlockItem(player.getItemInMainHand());

        if (block.isMiningBlock()) {
            ReforgeBonuses.onBlockMined(player);
            if (block.isOre() && ReforgeBonuses.has(tool, "Refined")) rollEnchantedForm(event, ENCHANTED_FORM_CHANCE);
            int dimensional = block == MineableBlock.TITANIUM ? ReforgeBonuses.worn(player, "Dimensional") : 0;
            if (dimensional > 0) HotmService.addPowder(player, TreePowder.MITHRIL, 10D * dimensional, false);
        } else if (block.getBlockType().baseSkillFortune() == ItemStatistic.FARMING_FORTUNE) {
            if (ReforgeBonuses.has(tool, "Bountiful")) player.addCoins(0.2);
            if (ReforgeBonuses.has(tool, "Blessed")) rollEnchantedForm(event, ENCHANTED_FORM_CHANCE);
        }
    }

    static void rollEnchantedForm(CustomBlockBreakEvent event, double chance) {
        if (ThreadLocalRandom.current().nextDouble() >= chance) return;
        for (SkyBlockItem drop : event.getDrops()) {
            ItemType enchanted = ItemType.get("ENCHANTED_" + drop.getAttributeHandler().getTypeAsString());
            if (enchanted != null) {
                event.getPlayer().giveLoot(new SkyBlockItem(enchanted), 1, event.getPoint().asPos());
                return;
            }
        }
    }
}
