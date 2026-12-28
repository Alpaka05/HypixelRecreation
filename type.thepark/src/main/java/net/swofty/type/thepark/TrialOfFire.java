package net.swofty.type.thepark;

import net.minestom.server.instance.block.Block;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.item.Rarity;
import net.swofty.type.skyblockgeneric.campfire.CampfireTrial;
import net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler;
import net.swofty.type.skyblockgeneric.mission.missions.thepark.darkthicket.MissionCompleteTrialOfFireOne;
import net.swofty.type.skyblockgeneric.mission.missions.thepark.darkthicket.MissionGiveRyanDarkOakLogs;

import java.util.Map;

public class TrialOfFire {
	public static final CampfireTrial TRIAL = CampfireTrial.builder()
			.name("Trial of Fire")
			.color("<6>")
			.damagePerSecond(new int[]{
					1, 6, 11, 21, 31, 46, 61, 81, 101, 126, 151, 201, 251, 326, 401, 501, 651, 851, 1_101, 1_401, 1_751,
					2_151, 2_601, 3_101, 3_651, 4_251, 4_901, 5_601, 6_351, 7_151
			})
			.campfire(Block.CAMPFIRE)
			.level(() -> SkyBlockDataHandler.Data.TRIAL_OF_FIRE_LEVEL)
			.badgePrefix("CAMPFIRE_TALISMAN_")
			.rarityUpgrades(Map.of(
					Rarity.UNCOMMON, Map.entry(ItemType.DARK_OAK_LOG, 512),
					Rarity.RARE, Map.entry(ItemType.SPRUCE_LOG, 1_064),
					Rarity.EPIC, Map.entry(ItemType.ENCHANTED_ACACIA_LOG, 100),
					Rarity.LEGENDARY, Map.entry(ItemType.ENCHANTED_JUNGLE_LOG, 1_500)))
			.unlocked(player -> player.getMissionData().isCurrentlyActive(MissionCompleteTrialOfFireOne.class)
					|| player.getMissionData().hasCompleted(MissionGiveRyanDarkOakLogs.class))
			.onComplete((player, trial) -> {
				if (trial == 1) player.getMissionData().endMission(MissionCompleteTrialOfFireOne.class);
			})
			.build();
}
