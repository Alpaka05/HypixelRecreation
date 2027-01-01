package net.swofty.type.skyblockgeneric.region.mining;

import net.minestom.server.coordinate.BlockVec;
import net.minestom.server.coordinate.Point;
import net.minestom.server.instance.Instance;
import net.minestom.server.instance.SharedInstance;
import net.minestom.server.instance.block.Block;
import net.minestom.server.instance.block.BlockFace;
import net.minestom.server.item.Material;
import net.minestom.server.tag.Tag;
import net.swofty.commons.StringUtility;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.generic.HypixelConst;
import net.swofty.type.generic.event.HypixelEventHandler;
import net.swofty.type.skyblockgeneric.enchantment.impl.EnchantmentFlowstate;
import net.swofty.type.skyblockgeneric.event.custom.CustomBlockBreakEvent;
import net.swofty.type.skyblockgeneric.gems.GemRarity;
import net.swofty.type.skyblockgeneric.gems.Gemstone;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.components.CustomDropComponent;
import net.swofty.type.skyblockgeneric.item.components.ReforgeStoneComponent;
import net.swofty.type.skyblockgeneric.item.handlers.reforge.ReforgeBonuses;
import net.swofty.type.skyblockgeneric.item.upgrade.EssencePerk;
import net.swofty.type.skyblockgeneric.region.SkyBlockRegenConfiguration;
import net.swofty.type.skyblockgeneric.region.SkyBlockRegion;
import net.swofty.type.skyblockgeneric.region.mining.handler.SkyBlockMiningHandler;
import net.swofty.type.skyblockgeneric.skilltree.HotmAbilityService;
import net.swofty.type.skyblockgeneric.skilltree.HotmPerks;
import net.swofty.type.skyblockgeneric.skilltree.HotmService;
import net.swofty.type.skyblockgeneric.skilltree.SkyMallBuff;
import net.swofty.type.skyblockgeneric.skilltree.TreePowder;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Queue;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

public final class RegionMining {
    private static final int MAX_SPREAD_SEARCH = 512;
    private static final double FACING_DOWN_PITCH = 45;

    private RegionMining() {
    }

    public static boolean canBreak(SkyBlockPlayer player, SkyBlockItem tool, Point position) {
        Instance instance = player.getInstance();
        if (instance == null || !instance.isChunkLoaded(position)) return false;
        SkyBlockRegion region = SkyBlockRegion.getRegionOfPosition(position);
        if (region == null) return false;
        SkyBlockRegenConfiguration mining = region.getType().getMiningHandler();
        Block block = instance.getBlock(position);
        Material material = MineableBlock.materialOf(block);
        if (mining == null || material == null) return false;
        if (!mining.getMineableBlocks(instance, position).contains(material)) return false;

        MineableBlock mineable = MineableBlock.get(block);
        if (mineable == null) return false;
        SkyBlockMiningHandler handler = mineable.getMiningHandler();
        return handler.breaksInstantly() || handler.canToolBreak(tool)
                && HotmAbilityService.breakingPower(player, tool) >= handler.getMiningPowerRequirement();
    }

    /**
     * Breaks a block the player finished mining, together with the blocks their Mining Spread reaches.
     */
    public static void mine(SkyBlockPlayer player, SkyBlockItem tool, Point position) {
        MineableBlock mined = MineableBlock.get(player.getInstance().getBlock(position));
        ItemStatistics statistics = player.getStatistics().allStatistics();
        harvest(player, tool, statistics, position);
        if (mined == null || !mined.isMiningBlock()) return;

        double spread = statistics.getOverall(mined.isGemstone() ? ItemStatistic.GEMSTONE_SPREAD : ItemStatistic.MINING_SPREAD)
                + ReforgeBonuses.miningSpread(tool, mined);
        int extraBlocks = MiningFormulas.rollPercentage(spread, ThreadLocalRandom.current().nextDouble());
        for (Point extra : spreadTargets(player, tool, position, mined, extraBlocks)) {
            harvest(player, tool, statistics, extra);
        }
    }

    public static void harvest(SkyBlockPlayer player, SkyBlockItem tool, ItemStatistics statistics, Point position) {
        SkyBlockRegion region = SkyBlockRegion.getRegionOfPosition(position);
        if (region == null || region.getType().getMiningHandler() == null) return;
        Instance instance = player.getInstance();
        Block block = instance.getBlock(position);

        region.getType().getMiningHandler().addToQueue(player, position.asPos(), (SharedInstance) instance);
        awardDrops(player, tool, statistics, region, block, position);

        MineableBlock mineable = MineableBlock.get(block);
        if (mineable != null && mineable.isOre() && ReforgeBonuses.has(tool, "Lively")) {
            region.getType().getMiningHandler().regenerateTwiceAsFast(position.asPos());
        }
        if (mineable == null || !mineable.isMiningBlock()) return;
        HotmAbilityService.onBlockMined(player);
        EnchantmentFlowstate.onBlockMined(player, tool);
        if (mineable.getMithrilPowder() > 0) {
            HotmService.claimDailyPowder(player, TreePowder.MITHRIL);
            HotmService.addPowder(player, TreePowder.MITHRIL,
                    mineable.getMithrilPowder() + HotmPerks.bonusMithrilPowder(HotmService.activeTree(player)), true);
        }
    }

    public static void awardDrops(SkyBlockPlayer player, SkyBlockItem tool, ItemStatistics statistics,
                                  @Nullable SkyBlockRegion region, Block block, Point position) {
        Material material = MineableBlock.materialOf(block);
        if (material == null) return;

        List<SkyBlockItem> drops = CustomDropComponent.simulateDrop(
                MineableBlock.asBrokenItem(material),
                player,
                tool,
                region,
                HypixelConst.getTypeLoader().getType(),
                HypixelConst.isIslandServer()
        );

        MineableBlock mineable = MineableBlock.get(block);
        if (mineable != null) {
            if (mineable.isGemstone()) refineGemstones(drops, statistics.getOverall(ItemStatistic.PRISTINE));
            double fortune = fortune(player, tool, statistics, mineable);
            int titaniumMultiplier = mineable == MineableBlock.TITANIUM
                    && HotmPerks.hasSkyMallBuff(player, SkyMallBuff.TITANIUM) ? 5 : 1;
            for (SkyBlockItem drop : drops) {
                if (drop.hasComponent(ReforgeStoneComponent.class)) continue;
                int sets = 1 + MiningFormulas.rollPercentage(fortune, ThreadLocalRandom.current().nextDouble());
                drop.setAmount(drop.getAmount() * sets * titaniumMultiplier);
                announceFlawedGemstone(player, drop);
            }
        }

        // Fired after fortune is applied so collection gains match the items actually awarded.
        boolean playerPlaced = Boolean.TRUE.equals(block.getTag(Tag.Boolean("player_placed")));
        HypixelEventHandler.callCustomEvent(new CustomBlockBreakEvent(player, material, position, drops, playerPlaced));

        for (SkyBlockItem drop : drops) {
            player.giveLoot(drop, drop.getAmount(), position.asPos());
        }
    }

    /**
     * Pristine rolls once for every rough gemstone, before fortune multiplies them.
     */
    static void refineGemstones(List<SkyBlockItem> drops, double pristine) {
        List<SkyBlockItem> refined = new ArrayList<>();
        for (SkyBlockItem drop : drops) {
            ItemType type = drop.getAttributeHandler().getPotentialType();
            Gemstone gemstone = Gemstone.getFromItemType(type);
            if (gemstone == null || gemstone.getQuality(type) != GemRarity.ROUGH) continue;

            int flawed = 0;
            for (int gem = 0; gem < drop.getAmount(); gem++) {
                if (ThreadLocalRandom.current().nextDouble(100) < pristine) flawed++;
            }
            if (flawed == 0) continue;
            drop.setAmount(drop.getAmount() - flawed);
            refined.add(new SkyBlockItem(gemstone.getItem().get(GemRarity.FLAWED.ordinal()), flawed));
        }
        drops.removeIf(drop -> drop.getAmount() == 0);
        drops.addAll(refined);
    }

    private static void announceFlawedGemstone(SkyBlockPlayer player, SkyBlockItem drop) {
        ItemType type = drop.getAttributeHandler().getPotentialType();
        Gemstone gemstone = Gemstone.getFromItemType(type);
        if (gemstone == null || gemstone.getQuality(type) != GemRarity.FLAWED) return;
        player.sendMessage("<d><l>PRISTINE!</l> <f>You found <a>{} Flawed {} Gemstone <8>x{}<f>!",
                gemstone.getCorrespondingStatistic().getSymbol().getSprite(),
                StringUtility.toNormalCase(gemstone.name()), drop.getAmount());
    }

    private static double fortune(SkyBlockPlayer player, SkyBlockItem tool, ItemStatistics statistics, MineableBlock block) {
        if (block.isMiningBlock() && HypixelConst.isIslandServer()) return 0;
        MiningBlockClassification type = block.getBlockType();
        return statistics.getOverall(type.baseSkillFortune())
                + statistics.getOverall(type.specificBlockFortune())
                + (block == MineableBlock.TITANIUM ? HotmPerks.titaniumToolFortune(tool) : 0)
                + EssencePerk.miningFortune(player, block)
                + ReforgeBonuses.miningFortune(player, tool, block);
    }

    private static List<Point> spreadTargets(SkyBlockPlayer player, SkyBlockItem tool, Point origin,
                                             MineableBlock mined, int amount) {
        List<Point> targets = new ArrayList<>();
        if (amount <= 0) return targets;

        boolean facingDown = player.getPosition().pitch() >= FACING_DOWN_PITCH;
        BlockVec start = origin.asBlockVec();
        Set<BlockVec> seen = new HashSet<>(Set.of(start));
        Queue<BlockVec> queue = new ArrayDeque<>(List.of(start));
        while (!queue.isEmpty() && targets.size() < amount && seen.size() < MAX_SPREAD_SEARCH) {
            BlockVec current = queue.remove();
            for (BlockFace face : BlockFace.values()) {
                BlockVec next = current.relative(face);
                if (targets.size() >= amount || !seen.add(next)) continue;
                if (!facingDown && next.blockY() < player.getPosition().blockY()) continue;
                if (!player.getInstance().isChunkLoaded(next)) continue;

                MineableBlock block = MineableBlock.get(player.getInstance().getBlock(next));
                if (block == null || !block.getBlockType().equals(mined.getBlockType())) continue;
                if (!canBreak(player, tool, next)) continue;
                targets.add(next);
                queue.add(next);
            }
        }
        return targets;
    }
}
