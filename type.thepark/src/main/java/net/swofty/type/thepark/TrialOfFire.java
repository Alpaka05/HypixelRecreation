package net.swofty.type.thepark;

import net.kyori.adventure.title.Title;
import net.minestom.server.MinecraftServer;
import net.minestom.server.coordinate.Vec;
import net.minestom.server.entity.damage.Damage;
import net.minestom.server.entity.damage.DamageType;
import net.minestom.server.instance.block.Block;
import net.minestom.server.timer.ExecutionType;
import net.minestom.server.timer.TaskSchedule;
import net.swofty.commons.StringUtility;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.text.Text;
import net.swofty.type.generic.data.datapoints.DatapointInteger;
import net.swofty.type.skyblockgeneric.SkyBlockGenericLoader;
import net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler;
import net.swofty.type.skyblockgeneric.mission.missions.thepark.darkthicket.MissionCompleteTrialOfFireOne;
import net.swofty.type.skyblockgeneric.mission.missions.thepark.darkthicket.MissionGiveRyanDarkOakLogs;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.time.Duration;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class TrialOfFire {
	/** Damage per second of the trials I to XXX, of which a fifth is True Damage. */
	private static final int[] DAMAGE_PER_SECOND = {
			1, 6, 11, 21, 31, 46, 61, 81, 101, 126, 151, 201, 251, 326, 401, 501, 651, 851, 1_101, 1_401, 1_751,
			2_151, 2_601, 3_101, 3_651, 4_251, 4_901, 5_601, 6_351, 7_151
	};
	public static final int TRIALS = DAMAGE_PER_SECOND.length;
	private static final double TRUE_DAMAGE_SHARE = 0.2;
	private static final int DURATION_SECONDS = 10;
	private static final int BURN_TICKS = 40;

	private static final Map<UUID, Integer> competingPlayers = new ConcurrentHashMap<>();

	public static void init() {
		MinecraftServer.getSchedulerManager().scheduleTask(() -> {
			for (SkyBlockPlayer player : SkyBlockGenericLoader.getLoadedPlayers()) {
				if (!player.getMissionData().isCurrentlyActive(MissionCompleteTrialOfFireOne.class)
						&& !player.getMissionData().hasCompleted(MissionGiveRyanDarkOakLogs.class)) continue;
				if (completedTrials(player) < TRIALS && standsInCampfire(player)) start(player);
			}
		}, TaskSchedule.seconds(1), TaskSchedule.millis(200));
	}

	public static void start(SkyBlockPlayer player) {
		int trial = completedTrials(player) + 1;
		if (trial > TRIALS || competingPlayers.putIfAbsent(player.getUuid(), 0) != null) return;

		String trialName = StringUtility.getAsRomanNumeral(trial);
		sendMessage(player, "Started <6>Trial of Fire {}<f>!", trialName);
		MinecraftServer.getSchedulerManager().submitTask(() -> {
			if (!player.isOnline()) {
				competingPlayers.remove(player.getUuid());
				return TaskSchedule.stop();
			}
			if (!standsInCampfire(player)) {
				sendMessage(player, "<c>Trial cancelled: <f>You stepped out of the campfire!");
				competingPlayers.remove(player.getUuid());
				return TaskSchedule.stop();
			}

			float damage = (float) damage(damagePerSecond(trial),
					player.getStatistics().allStatistics().getOverall(ItemStatistic.DEFENSE),
					player.getStatistics().allStatistics().getOverall(ItemStatistic.TRUE_DEFENSE));
			if (damage >= player.getHealth()) {
				sendMessage(player, "<c>Trial failed: <f>The campfire was too hot for you!");
				leaveCampfire(player);
				return TaskSchedule.stop();
			}
			player.setFireTicks(BURN_TICKS);
			player.damage(new Damage(DamageType.CAMPFIRE, null, null, player.getPosition(), damage));

			if (competingPlayers.merge(player.getUuid(), 1, Integer::sum) < DURATION_SECONDS) return TaskSchedule.seconds(1);

			player.showTitle(
					Text.of("<a>Complete!"),
					Text.literal(" "),
					Title.Times.times(Duration.ofSeconds(1), Duration.ZERO, Duration.ofSeconds(1))
			);
			sendMessage(player, "<a>Completed <6>Trial of Fire {}", trialName);
			trialLevel(player).setValue(trial);
			if (trial == 1) player.getMissionData().endMission(MissionCompleteTrialOfFireOne.class);
			leaveCampfire(player);
			return TaskSchedule.stop();
		}, ExecutionType.TICK_END);
	}

	private static void leaveCampfire(SkyBlockPlayer player) {
		player.setVelocity(new Vec(12, 18, 12));
		competingPlayers.remove(player.getUuid());
	}

	private static boolean standsInCampfire(SkyBlockPlayer player) {
		return player.getInstance() != null
				&& player.getInstance().getBlock(player.getPosition().sub(0, 0.3, 0)).key().equals(Block.CAMPFIRE.key());
	}

	static double damage(double damagePerSecond, double defense, double trueDefense) {
		return damagePerSecond * (1 - TRUE_DAMAGE_SHARE) * 100 / (100 + Math.max(0, defense))
				+ damagePerSecond * TRUE_DAMAGE_SHARE * 100 / (100 + Math.max(0, trueDefense));
	}

	public static int damagePerSecond(int trial) {
		return DAMAGE_PER_SECOND[trial - 1];
	}

	public static int completedTrials(SkyBlockPlayer player) {
		return trialLevel(player).getValue();
	}

	private static DatapointInteger trialLevel(SkyBlockPlayer player) {
		return player.getSkyblockDataHandler().get(SkyBlockDataHandler.Data.TRIAL_OF_FIRE_LEVEL, DatapointInteger.class);
	}

	/** The badge Ryan hands out after a trial; the first trial only starts the quest for the first badge. */
	public static ItemType badgeFor(int completedTrials) {
		return ItemType.valueOf("CAMPFIRE_TALISMAN_" + Math.max(1, completedTrials - 1));
	}

	private static void sendMessage(SkyBlockPlayer player, String message, Object... args) {
		player.sendMessage("<6><l>TRIAL OF FIRE! </l><f>" + message, args);
	}
}
