package net.swofty.type.dwarvenmines.commission;

import net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointCommissions;
import net.swofty.type.skyblockgeneric.region.RegionType;
import net.swofty.type.skyblockgeneric.region.SkyBlockRegion;
import net.swofty.type.skyblockgeneric.skilltree.HotmPerks;
import net.swofty.type.skyblockgeneric.skilltree.HotmService;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class Commissions {
	public static List<Commission> CONSISTENT = List.of(

			new Commission("Mithril Miner", CommissionCategory.CONSISTENT,
					new Objective(ObjectiveType.MINE, Objective.BlockTarget.MITHRIL, 350, LocationSelector.any(), EventType.NONE),
					false
			),

			new Commission("Lava Springs Mithril", CommissionCategory.CONSISTENT,
					new Objective(ObjectiveType.MINE, Objective.BlockTarget.MITHRIL, 250, LocationSelector.of(RegionType.LAVA_SPRINGS), EventType.NONE),
					false
			),

			new Commission("Royal Mines Mithril", CommissionCategory.CONSISTENT,
					new Objective(ObjectiveType.MINE, Objective.BlockTarget.MITHRIL, 250, LocationSelector.of(RegionType.ROYAL_MINES), EventType.NONE),
					false
			),

			new Commission("Cliffside Veins Mithril", CommissionCategory.CONSISTENT,
					new Objective(ObjectiveType.MINE, Objective.BlockTarget.MITHRIL, 250, LocationSelector.of(RegionType.CLIFFSIDE_VEINS), EventType.NONE),
					false
			),

			new Commission("Rampart's Quarry Mithril", CommissionCategory.CONSISTENT,
					new Objective(ObjectiveType.MINE, Objective.BlockTarget.MITHRIL, 250, LocationSelector.of(RegionType.RAMPARTS_QUARRY), EventType.NONE),
					false
			),

			new Commission("Upper Mines Mithril", CommissionCategory.CONSISTENT,
					new Objective(ObjectiveType.MINE, Objective.BlockTarget.MITHRIL, 250, LocationSelector.of(RegionType.UPPER_MINES), EventType.NONE),
					false
			),

			new Commission("Titanium Miner", CommissionCategory.CONSISTENT,
					new Objective(ObjectiveType.MINE, Objective.BlockTarget.TITANIUM, 15, LocationSelector.any(), EventType.NONE),
					false
			),

			new Commission("Lava Springs Titanium", CommissionCategory.CONSISTENT,
					new Objective(ObjectiveType.MINE, Objective.BlockTarget.TITANIUM, 10, LocationSelector.of(RegionType.LAVA_SPRINGS), EventType.NONE),
					false
			),

			new Commission("Royal Mines Titanium", CommissionCategory.CONSISTENT,
					new Objective(ObjectiveType.MINE, Objective.BlockTarget.TITANIUM, 10, LocationSelector.of(RegionType.ROYAL_MINES), EventType.NONE),
					false
			),

			new Commission("Cliffside Veins Titanium", CommissionCategory.CONSISTENT,
					new Objective(ObjectiveType.MINE, Objective.BlockTarget.TITANIUM, 10, LocationSelector.of(RegionType.CLIFFSIDE_VEINS), EventType.NONE),
					false
			),

			new Commission("Rampart's Quarry Titanium", CommissionCategory.CONSISTENT,
					new Objective(ObjectiveType.MINE, Objective.BlockTarget.TITANIUM, 10, LocationSelector.of(RegionType.RAMPARTS_QUARRY), EventType.NONE),
					false
			),

			new Commission("Upper Mines Titanium", CommissionCategory.CONSISTENT,
					new Objective(ObjectiveType.MINE, Objective.BlockTarget.TITANIUM, 10, LocationSelector.of(RegionType.UPPER_MINES), EventType.NONE),
					false
			),

			new Commission("Goblin Slayer", CommissionCategory.CONSISTENT,
					new Objective(ObjectiveType.SLAY, Objective.BlockTarget.GOBLIN, 100, LocationSelector.any(), EventType.NONE),
					false
			),

			new Commission("Glacite Walker Slayer", CommissionCategory.CONSISTENT,
					new Objective(ObjectiveType.SLAY, Objective.BlockTarget.GLACITE_WALKER, 50, LocationSelector.any(), EventType.NONE),
					false
			),

			new Commission("Treasure Hoarder Puncher", CommissionCategory.CONSISTENT,
					new Objective(ObjectiveType.DAMAGE, Objective.BlockTarget.TREASURE_HOARDER, 10, LocationSelector.any(), EventType.NONE),
					false
			)
	);

	public static List<Commission> SITUATIONAL = List.of(
			new Commission("Goblin Raid Slayer", CommissionCategory.SITUATIONAL,
					new Objective(ObjectiveType.SLAY, Objective.BlockTarget.GOBLIN, 20, LocationSelector.any(), EventType.GOBLIN_RAID),
					false
			),

			new Commission("Goblin Raid", CommissionCategory.SITUATIONAL,
					new Objective(ObjectiveType.PARTICIPATE, Objective.BlockTarget.NONE, 1, LocationSelector.any(), EventType.GOBLIN_RAID),
					false
			),

			new Commission("Raffle", CommissionCategory.SITUATIONAL,
					new Objective(ObjectiveType.PARTICIPATE, Objective.BlockTarget.NONE, 1, LocationSelector.any(), EventType.RAFFLE),
					false
			),

			new Commission("Elusive Goblin Slayer", CommissionCategory.SITUATIONAL,
					new Objective(ObjectiveType.SLAY, Objective.BlockTarget.GOLDEN_GOBLIN, 1, LocationSelector.any(), EventType.NONE),
					false
			),

			new Commission("Star Sentry Puncher", CommissionCategory.SITUATIONAL,
					new Objective(ObjectiveType.DAMAGE, Objective.BlockTarget.STAR_SENTRY, 10, LocationSelector.any(), EventType.NONE),
					false
			),

			new Commission("Lucky Raffle", CommissionCategory.SITUATIONAL,
					new Objective(ObjectiveType.DEPOSIT, Objective.BlockTarget.NONE, 20, LocationSelector.any(), EventType.RAFFLE),
					false
			),

			new Commission("2x Mithril Powder Collector", CommissionCategory.SITUATIONAL,
					new Objective(ObjectiveType.COLLECT, Objective.BlockTarget.MITHRIL, 500, LocationSelector.any(), EventType.DOUBLE_POWDER),
					false
			)
	);

	public static List<Commission> TUTORIAL = List.of(

			new Commission("Mithril Miner", CommissionCategory.TUTORIAL,
					new Objective(ObjectiveType.MINE, Objective.BlockTarget.MITHRIL, 50, LocationSelector.any(), EventType.NONE),
					true
			),

			new Commission("First Event", CommissionCategory.TUTORIAL,
					new Objective(ObjectiveType.PARTICIPATE,  Objective.BlockTarget.NONE, 1, LocationSelector.any(), EventType.NONE),
					true
			),

			new Commission("Titanium Miner", CommissionCategory.TUTORIAL,
					new Objective(ObjectiveType.MINE, Objective.BlockTarget.TITANIUM, 2, LocationSelector.any(), EventType.NONE),
					true
			),

			new Commission("Mithril Miner II", CommissionCategory.TUTORIAL,
					new Objective(ObjectiveType.MINE, Objective.BlockTarget.MITHRIL, 150, LocationSelector.any(), EventType.NONE),
					true
			)
	);

	public static int getCommissionSlots(SkyBlockPlayer player) {
		DatapointCommissions.PlayerCommissionData data = getCommissionData(player);
		return data.getCommissionSlots() + HotmPerks.bonusCommissionSlots(HotmService.activeTree(player));
	}

	public static DatapointCommissions.PlayerCommissionData getCommissionData(SkyBlockPlayer player) {
		SkyBlockDataHandler dataHandler = player.getSkyblockDataHandler();
		return dataHandler.get(SkyBlockDataHandler.Data.COMMISSIONS, DatapointCommissions.class).getValue();
	}

	public static void saveCommissionData(SkyBlockPlayer player, DatapointCommissions.PlayerCommissionData data) {
		SkyBlockDataHandler dataHandler = player.getSkyblockDataHandler();
		dataHandler.get(SkyBlockDataHandler.Data.COMMISSIONS, DatapointCommissions.class).setValue(data);
	}

	/**
	 * Fills every slot and swaps out commissions that cannot be completed on this server.
	 */
	public static void fillSlots(SkyBlockPlayer player) {
		DatapointCommissions.PlayerCommissionData data = getCommissionData(player);
		List<DatapointCommissions.ActiveCommission> active = data.getActiveCommissions();
		boolean changed = false;

		for (int i = active.size() - 1; i >= 0; i--) {
			DatapointCommissions.ActiveCommission current = active.get(i);
			Commission commission = getCommissionByName(current.getCommissionName());
			if (current.isClaimed() || !current.isCompleted() && (commission == null || !isAvailable(commission))) {
				active.remove(i);
				changed = true;
			}
		}
		while (active.size() < getCommissionSlots(player)) {
			Commission commission = nextCommission(active);
			if (commission == null) break;
			active.add(new DatapointCommissions.ActiveCommission(commission.name));
			changed = true;
		}
		if (changed) saveCommissionData(player, data);
	}

	/**
	 * There is always at least one commission of each group.
	 */
	private static Commission nextCommission(List<DatapointCommissions.ActiveCommission> active) {
		List<String> usedNames = active.stream().map(DatapointCommissions.ActiveCommission::getCommissionName).toList();
		boolean hasConsistent = CONSISTENT.stream().anyMatch(commission -> usedNames.contains(commission.name));
		boolean hasSituational = SITUATIONAL.stream().anyMatch(commission -> usedNames.contains(commission.name));
		List<Commission> preferred = !hasConsistent ? CONSISTENT
				: !hasSituational || ThreadLocalRandom.current().nextBoolean() ? SITUATIONAL : CONSISTENT;
		Commission commission = selectRandomCommission(preferred, usedNames);
		return commission != null ? commission
				: selectRandomCommission(preferred == CONSISTENT ? SITUATIONAL : CONSISTENT, usedNames);
	}

	static boolean isAvailable(Commission commission) {
		Objective objective = commission.objective;
		if (objective.event == EventType.RAFFLE) return false;
		if (!objective.location.getRegion().map(Commissions::isOnMap).orElse(true)) return false;
		return switch (objective.target) {
			case GOBLIN -> isOnMap(RegionType.GOBLIN_BURROWS);
			case GLACITE_WALKER -> isOnMap(RegionType.GREAT_ICE_WALL);
			case TREASURE_HOARDER, STAR_SENTRY -> false;
			case NONE, GOLDEN_GOBLIN, MITHRIL, TITANIUM -> true;
		};
	}

	private static boolean isOnMap(RegionType type) {
		return SkyBlockRegion.getRandomRegionOfType(type) != null;
	}

	private static Commission selectRandomCommission(List<Commission> pool, List<String> usedNames) {
		List<Commission> available = new ArrayList<>();
		for (Commission commission : pool) {
			if (!usedNames.contains(commission.name) && isAvailable(commission)) {
				available.add(commission);
			}
		}

		if (available.isEmpty()) {
			return null;
		}

		return available.get(ThreadLocalRandom.current().nextInt(available.size()));
	}

	public static Commission getCommissionByName(String name) {
		for (Commission c : CONSISTENT) {
			if (c.name.equals(name)) return c;
		}
		for (Commission c : SITUATIONAL) {
			if (c.name.equals(name)) return c;
		}
		for (Commission c : TUTORIAL) {
			if (c.name.equals(name)) return c;
		}
		return null;
	}

	public static int[] getGuiSlots(int slotCount) {
		return switch (slotCount) {
			case 2 -> new int[]{12, 14};
			case 3 -> new int[]{11, 13, 15};
			case 4 -> new int[]{11, 12, 14, 15};
			default -> new int[]{};
		};
	}
}
