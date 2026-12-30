package net.swofty.type.skyblockgeneric.event.actions.player.region;

import net.minestom.server.event.player.PlayerBlockBreakEvent;
import net.minestom.server.instance.block.Block;
import net.minestom.server.item.ItemStack;
import net.minestom.server.item.Material;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.generic.HypixelConst;
import net.swofty.type.generic.event.EventNodes;
import net.swofty.type.generic.event.HypixelEventClass;
import net.swofty.type.generic.event.HypixelEventHandler;
import net.swofty.type.generic.event.phase.EventPhase;
import net.swofty.type.generic.event.phase.PhasedEvent;
import net.swofty.type.skyblockgeneric.block.blocks.BlockMinionStorage;
import net.swofty.type.skyblockgeneric.event.custom.CustomBlockBreakEvent;
import net.swofty.type.skyblockgeneric.garden.SkyBlockEditableWorldHandle;
import net.swofty.type.skyblockgeneric.foraging.AgathaContest;
import net.swofty.type.skyblockgeneric.foraging.ForagingTreeManager;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.components.CustomDropComponent;
import net.swofty.type.skyblockgeneric.item.components.RegionSelectorComponent;
import net.swofty.type.skyblockgeneric.region.RegionType;
import net.swofty.type.skyblockgeneric.region.SkyBlockRegenConfiguration;
import net.swofty.type.skyblockgeneric.region.SkyBlockRegion;
import net.swofty.type.skyblockgeneric.region.mining.MineableBlock;
import net.swofty.type.skyblockgeneric.region.mining.RegionMining;
import net.swofty.type.skyblockgeneric.region.mining.handler.SkyBlockMiningHandler;
import net.swofty.type.skyblockgeneric.skilltree.HotmAbilityService;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.List;

public class ActionRegionBlockBreak implements HypixelEventClass {

    @PhasedEvent(node = EventNodes.PLAYER, requireDataLoaded = false, phase = EventPhase.GAMEPLAY)
    public void run(PlayerBlockBreakEvent event) {
        final SkyBlockPlayer player = (SkyBlockPlayer) event.getPlayer();
        final ItemStack stack = event.getPlayer().getItemInMainHand();
        final SkyBlockItem item = new SkyBlockItem(stack);

        if (item.hasComponent(RegionSelectorComponent.class)) {
            RegionSelectorComponent.SelectedRegion region = RegionSelectorComponent.getPlayerRegionSelection().get(player);
            if (region == null) {
                region = new RegionSelectorComponent.SelectedRegion(null, null);
            }
            region.setPos1(event.getBlockPosition());
            RegionSelectorComponent.getPlayerRegionSelection().put(player, region);
            player.sendMessage("<a>Position 1 set to <e>{}<a>.", event.getBlockPosition());
            event.setCancelled(true);
            return;
        }

        // Skip if player has build bypass
        if (player.isBypassBuild()) return;

        event.setCancelled(true);
        SkyBlockRegion region = SkyBlockRegion.getRegionOfPosition(event.getBlockPosition());

        Block block = event.getBlock();
        Material material = MineableBlock.materialOf(block);

        // Leaves on public foraging islands are authored parts of their tree. Handle them before
        // region mineability validation so players can remove them and the tree can restore them.
        if (!HypixelConst.isIslandServer() && ForagingTreeManager.isTreeLeaf(block)
                && ForagingTreeManager.breakLeaf(player, event.getBlockPosition())) {
            return;
        }

        // Handle island server block breaks
        if (HypixelConst.isIslandServer() || HypixelConst.isGarden()) {
            SkyBlockEditableWorldHandle editableWorld = player.getEditableWorldHandle();
            if (editableWorld != null && editableWorld.breakBlock(player, item, event.getBlockPosition(), block)) return;
            if (editableWorld == null || !editableWorld.canEdit(event.getBlockPosition())) {
                if (editableWorld != null) {
                    editableWorld.getDeniedBuildMessage(event.getBlockPosition()).ifPresent(player::sendMessage);
                }
                return;
            }
            event.getInstance().setBlock(event.getBlockPosition(), Block.AIR);
            if (BlockMinionStorage.getStorage(block) == null) {
                RegionMining.awardDrops(player, item, player.getStatistics().allStatistics(), region, block, event.getBlockPosition());
            }
        }

        // Handle region-specific block breaks
        else if (region != null) {
            // Someone else may have finished this block first.
            if (!event.getInstance().getBlock(event.getBlockPosition()).key().equals(block.key())) return;
            RegionType type = region.getType();
            SkyBlockRegenConfiguration mining = type.getMiningHandler();

            // Validate if block can be mined in this region
            if (material != null && mining != null && !mining.getMineableBlocks(player.getInstance(), event.getBlockPosition()).contains(material)) {
                event.setCancelled(true);
                return;
            }

            // Check if player's tool can break this block using the handler system
            MineableBlock mineableBlock = MineableBlock.get(block);
            SkyBlockItem heldItem = new SkyBlockItem(player.getItemInMainHand());
            if (mineableBlock != null) {
                SkyBlockMiningHandler handler = mineableBlock.getMiningHandler();

                // Check if tool can break this block (unless it breaks instantly)
                if (!handler.breaksInstantly() && !handler.canToolBreak(heldItem)) {
                    event.setCancelled(true);
                    return;
                }

                // Check breaking power requirement
                int playerBreakingPower = HotmAbilityService.breakingPower(player, heldItem);
                if (playerBreakingPower < handler.getMiningPowerRequirement()) {
                    event.setCancelled(true);
                    return;
                }
            }

            // Authored Park/Galatea trees are handled as a single tracked structure so Sweep can
            // harvest connected logs and the exact original blocks can grow back bottom-up.
            if (ForagingTreeManager.isTreeLog(block)) {
                List<ForagingTreeManager.HarvestedLog> harvested = ForagingTreeManager.breakLogs(
                        player, event.getBlockPosition(), heldItem
                );
                for (ForagingTreeManager.HarvestedLog log : harvested) {
                    processTreeLog(player, heldItem, region, log);
                }
                return;
            }

            // Queue block for mining if in valid region
            if (mining != null && material != null) {
                RegionMining.mine(player, heldItem, event.getBlockPosition());
            }
        }
        // Cancel if not in a region at all
        else {
            event.setCancelled(true);
            return;
        }
    }

    private void processTreeLog(SkyBlockPlayer player, SkyBlockItem heldItem, SkyBlockRegion region,
                                ForagingTreeManager.HarvestedLog harvested) {
        Material originalMaterial = Material.fromKey(harvested.originalBlock().key());
        if (originalMaterial == null) return;

        SkyBlockItem brokenItem = harvested.dropType() == null
                ? new SkyBlockItem(originalMaterial)
                : new SkyBlockItem(harvested.dropType());
        List<SkyBlockItem> drops = CustomDropComponent.simulateDrop(
                brokenItem,
                player,
                heldItem,
                region,
                HypixelConst.getTypeLoader().getType(),
                false
        );

        double fortune = player.getStatistics().allStatistics().getOverall(
                net.swofty.commons.skyblock.statistics.ItemStatistic.FORAGING_FORTUNE
        );
        if (harvested.dropType() == ItemType.FIG_LOG) {
            fortune += player.getStatistics().allStatistics().getOverall(
                    net.swofty.commons.skyblock.statistics.ItemStatistic.FIG_FORTUNE
            );
        } else if (harvested.dropType() == ItemType.MANGROVE_LOG) {
            fortune += player.getStatistics().allStatistics().getOverall(
                    net.swofty.commons.skyblock.statistics.ItemStatistic.MANGROVE_FORTUNE
            );
        }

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
