package net.swofty.type.dwarvenmines.events;

import net.swofty.type.dwarvenmines.commission.Commission;
import net.swofty.type.dwarvenmines.commission.Commissions;
import net.swofty.type.dwarvenmines.commission.EventType;
import net.swofty.type.dwarvenmines.commission.Objective;
import net.swofty.type.dwarvenmines.commission.ObjectiveType;
import net.swofty.type.dwarvenmines.event.GoblinRaid;
import net.swofty.type.dwarvenmines.event.MiningEvent;
import net.swofty.type.dwarvenmines.event.MiningEventManager;
import net.swofty.type.generic.event.EventNodes;
import net.swofty.type.generic.event.HypixelEventClass;
import net.swofty.type.generic.event.phase.EventPhase;
import net.swofty.type.generic.event.phase.PhasedEvent;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointCommissions;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.entity.mob.impl.OwnedGoblin;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.dwarvenmines.MobGlaciteWalker;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.dwarvenmines.goblin.MobGoblin;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.dwarvenmines.goblin.MobGoblinRaider;
import net.swofty.type.skyblockgeneric.event.custom.CustomBlockBreakEvent;
import net.swofty.type.skyblockgeneric.event.custom.PlayerKilledSkyBlockMobEvent;
import net.swofty.type.skyblockgeneric.event.custom.PowderGainEvent;
import net.swofty.type.skyblockgeneric.region.RegionType;
import net.swofty.type.skyblockgeneric.region.SkyBlockRegion;
import net.swofty.type.skyblockgeneric.region.mining.MineableBlock;
import net.swofty.type.skyblockgeneric.skilltree.HotmService;
import net.swofty.type.skyblockgeneric.skilltree.TreePowder;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

public class ActionPlayerCommissions implements HypixelEventClass {

	@PhasedEvent(node = EventNodes.CUSTOM, requireDataLoaded = true, phase = EventPhase.GAMEPLAY)
	public void onBlockMined(CustomBlockBreakEvent event) {
		MineableBlock block = MineableBlock.get(event.getMaterial().block());
		if (block == null || !block.isMithril() && block != MineableBlock.TITANIUM) return;

		SkyBlockRegion region = SkyBlockRegion.getRegionOfPosition(event.getPoint());
		Objective.BlockTarget target = block == MineableBlock.TITANIUM
				? Objective.BlockTarget.TITANIUM : Objective.BlockTarget.MITHRIL;
		updateCommissionProgress(event.getPlayer(), ObjectiveType.MINE, target, 1, region == null ? null : region.getType());
	}

	@PhasedEvent(node = EventNodes.CUSTOM, requireDataLoaded = true, phase = EventPhase.GAMEPLAY)
	public void onMobKilled(PlayerKilledSkyBlockMobEvent event) {
		SkyBlockPlayer player = event.getPlayer();
		SkyBlockMob mob = event.getKilledMob();
		SkyBlockRegion region = player.getRegion();
		RegionType regionType = region == null ? null : region.getType();

		switch (mob) {
			case OwnedGoblin goblin -> {
				HotmService.addPowder(player, TreePowder.MITHRIL, goblin.isDiamond() ? 1000 : 500, false);
				if (goblin.isDiamond()) HotmService.addPowder(player, TreePowder.GEMSTONE, 1000, false);
				updateCommissionProgress(player, ObjectiveType.SLAY, Objective.BlockTarget.GOLDEN_GOBLIN, 1, regionType);
			}
			case MobGoblin goblin -> {
				if (goblin instanceof MobGoblinRaider && MiningEventManager.isActive(MiningEvent.GOBLIN_RAID)) {
					GoblinRaid.onKill(player);
					updateCommissionProgress(player, ObjectiveType.PARTICIPATE, Objective.BlockTarget.NONE, 1, regionType);
				}
				updateCommissionProgress(player, ObjectiveType.SLAY, Objective.BlockTarget.GOBLIN, 1, regionType);
			}
			case MobGlaciteWalker _ ->
					updateCommissionProgress(player, ObjectiveType.SLAY, Objective.BlockTarget.GLACITE_WALKER, 1, regionType);
			default -> {
			}
		}
	}

	@PhasedEvent(node = EventNodes.CUSTOM, requireDataLoaded = true, phase = EventPhase.GAMEPLAY)
	public void onPowderGained(PowderGainEvent event) {
		if (event.powder() != TreePowder.MITHRIL) return;
		updateCommissionProgress(event.player(), ObjectiveType.COLLECT, Objective.BlockTarget.MITHRIL,
				(int) event.amount(), null);
	}

	public static void updateCommissionProgress(SkyBlockPlayer player, ObjectiveType type, Objective.BlockTarget target,
												int amount, RegionType regionType) {
		DatapointCommissions.PlayerCommissionData commissionData = Commissions.getCommissionData(player);
		boolean anyUpdated = false;

		for (DatapointCommissions.ActiveCommission activeCommission : commissionData.getActiveCommissions()) {
			if (activeCommission.isCompleted()) continue;

			Commission commission = Commissions.getCommissionByName(activeCommission.getCommissionName());
			if (commission == null) continue;
			if (commission.objective.type != type || commission.objective.target != target) continue;
			if (!commission.objective.location.allows(regionType)) continue;
			if (!isEventActive(commission.objective.event)) continue;

			int newProgress = activeCommission.getProgress() + amount;
			activeCommission.setProgress(newProgress);
			anyUpdated = true;

			if (newProgress >= commission.objective.amount) {
				activeCommission.setCompleted(true);
				player.sendMessage("<a><l>{} </l><e>Commission Complete! Visit the King to claim your rewards!",
						commission.name.toUpperCase());
			}
		}

		if (anyUpdated) {
			Commissions.saveCommissionData(player, commissionData);
		}
	}

	private static boolean isEventActive(EventType event) {
		return switch (event) {
			case NONE -> true;
			case GOBLIN_RAID -> MiningEventManager.isActive(MiningEvent.GOBLIN_RAID);
			case DOUBLE_POWDER -> MiningEventManager.isActive(MiningEvent.DOUBLE_POWDER);
			case RAFFLE -> false;
		};
	}
}
