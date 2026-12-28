package net.swofty.type.skyblockgeneric.item.events;

import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.generic.event.EventNodes;
import net.swofty.type.generic.event.HypixelEventClass;
import net.swofty.type.generic.event.phase.EventPhase;
import net.swofty.type.generic.event.phase.PhasedEvent;
import net.swofty.type.skyblockgeneric.elections.ElectionManager;
import net.swofty.type.skyblockgeneric.elections.SkyBlockMayor;
import net.swofty.type.skyblockgeneric.event.custom.CustomBlockBreakEvent;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.loottable.LootAnnouncement;
import net.swofty.type.skyblockgeneric.region.mining.MineableBlock;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.ThreadLocalRandom;

public final class MiningFiestaEvents implements HypixelEventClass {
    private static final double BREAKING_POWER_DIVISOR = 2_000;

    @PhasedEvent(node = EventNodes.CUSTOM, requireDataLoaded = true, phase = EventPhase.GAMEPLAY)
    public void onBreak(CustomBlockBreakEvent event) {
        if (event.getPlayerPlaced() || !ElectionManager.isPerkActive(SkyBlockMayor.Perk.MINING_FIESTA)) return;
        MineableBlock block = MineableBlock.get(event.getMaterial().block());
        ItemType drop = drop(block);
        if (drop == null || ThreadLocalRandom.current().nextDouble() >= chance(block)) return;
        event.getPlayer().giveLoot(new SkyBlockItem(drop), 1, event.getPoint().asPos());
        LootAnnouncement.RARE.announce(event.getPlayer(), drop.getDisplayName());
    }

    static @Nullable ItemType drop(@Nullable MineableBlock block) {
        if (block == null) return null;
        if (block.isGemstone()) return ItemType.GLOSSY_GEMSTONE;
        return block.isOre() || block.isDwarvenMetal() ? ItemType.REFINED_MINERAL : null;
    }

    static double chance(MineableBlock block) {
        return block.getMiningPowerRequirement() / BREAKING_POWER_DIVISOR;
    }
}
