package net.swofty.type.skyblockgeneric.foraging;

import net.minestom.server.coordinate.Point;
import net.minestom.server.item.Material;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.generic.HypixelConst;
import net.swofty.type.generic.event.HypixelEventHandler;
import net.swofty.type.skyblockgeneric.event.custom.CustomBlockBreakEvent;
import net.swofty.type.skyblockgeneric.hunting.AttributeEffectService;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.components.CustomDropComponent;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetEvent;
import net.swofty.type.skyblockgeneric.region.SkyBlockRegion;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.List;

/** Cuts the logs of a tree and hands them out, whether the axe hit it in the hand or thrown. */
public final class TreeCutting {
    private TreeCutting() {
    }

    public static void cut(SkyBlockPlayer player, SkyBlockItem tool, SkyBlockRegion region, Point log, boolean thrown) {
        ItemStatistics statistics = player.getStatistics().allStatistics();
        double sweep = statistics.getOverall(ItemStatistic.SWEEP);
        double fortune = statistics.getOverall(ItemStatistic.FORAGING_FORTUNE);
        if (thrown) {
            PetEvent.AxeThrow pets = player.getPetData().dispatch(new PetEvent.AxeThrow(player, null));
            sweep += pets.sweep() + AttributeEffectService.value(player, "U25");
            fortune += pets.foragingFortune();
        }
        for (ForagingTreeManager.HarvestedLog harvested : ForagingTreeManager.breakLogs(player, log, tool, sweep, thrown)) {
            handOut(player, tool, region, harvested, fortune + woodFortune(statistics, harvested.dropType()));
        }
    }

    private static double woodFortune(ItemStatistics statistics, ItemType log) {
        if (log == ItemType.FIG_LOG) return statistics.getOverall(ItemStatistic.FIG_FORTUNE);
        return log == ItemType.MANGROVE_LOG ? statistics.getOverall(ItemStatistic.MANGROVE_FORTUNE) : 0;
    }

    private static void handOut(SkyBlockPlayer player, SkyBlockItem tool, SkyBlockRegion region,
                                ForagingTreeManager.HarvestedLog harvested, double fortune) {
        Material originalMaterial = Material.fromKey(harvested.originalBlock().key());
        if (originalMaterial == null) return;

        SkyBlockItem brokenItem = harvested.dropType() == null
                ? new SkyBlockItem(originalMaterial)
                : new SkyBlockItem(harvested.dropType());
        List<SkyBlockItem> drops = CustomDropComponent.simulateDrop(
                brokenItem,
                player,
                tool,
                region,
                HypixelConst.getTypeLoader().getType(),
                false
        );

        double multiplier = 1 + fortune * 0.01;
        for (SkyBlockItem drop : drops) {
            drop.setAmount((int) Math.ceil(drop.getAmount() * multiplier));
        }

        // Fire after fortune is applied so collection gains match the items actually awarded.
        Material harvestedMaterial = Material.fromKey(brokenItem.getMaterial().key());
        HypixelEventHandler.callCustomEvent(new CustomBlockBreakEvent(
                player,
                harvestedMaterial == null ? originalMaterial : harvestedMaterial,
                harvested.position(),
                drops,
                false
        ));

        for (SkyBlockItem drop : drops) {
            AgathaContest.onLogs(player, drop.getAttributeHandler().getPotentialType(), drop.getAmount());
            player.giveLoot(drop, drop.getAmount(), harvested.position().asPos());
        }
    }
}
