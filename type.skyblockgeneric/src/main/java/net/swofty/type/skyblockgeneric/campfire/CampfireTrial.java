package net.swofty.type.skyblockgeneric.campfire;

import lombok.Builder;
import lombok.Getter;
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
import net.swofty.commons.skyblock.item.Rarity;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.text.Text;
import net.swofty.type.generic.data.datapoints.DatapointInteger;
import net.swofty.type.skyblockgeneric.SkyBlockGenericLoader;
import net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.time.Duration;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiConsumer;
import java.util.function.Predicate;
import java.util.function.Supplier;

/** Standing in a campfire for ten seconds, thirty times with more and more damage. */
@Builder
public class CampfireTrial {
	private static final double TRUE_DAMAGE_SHARE = 0.2;
	private static final int DURATION_SECONDS = 10;
	private static final int BURN_TICKS = 40;

	@Getter
	private final String name;
	@Getter
	private final String color;
	private final int[] damagePerSecond;
	private final Block campfire;
	/** Supplied late: NPCs are created before the items the player data starts with are loaded. */
	private final Supplier<SkyBlockDataHandler.Data> level;
	@Getter
	private final String badgePrefix;
	/** The logs that take a badge to its next rarity. */
	@Getter
	private final Map<Rarity, Map.Entry<ItemType, Integer>> rarityUpgrades;
	private final Predicate<SkyBlockPlayer> unlocked;
	private final BiConsumer<SkyBlockPlayer, Integer> onComplete;

	private final Map<UUID, Integer> competingPlayers = new ConcurrentHashMap<>();

	public void init() {
		MinecraftServer.getSchedulerManager().scheduleTask(() -> {
			for (SkyBlockPlayer player : SkyBlockGenericLoader.getLoadedPlayers()) {
				if (!unlocked.test(player)) continue;
				if (completedTrials(player) < trials() && standsInCampfire(player)) start(player);
			}
		}, TaskSchedule.seconds(1), TaskSchedule.millis(200));
	}

	public void start(SkyBlockPlayer player) {
		int trial = completedTrials(player) + 1;
		if (trial > trials() || competingPlayers.putIfAbsent(player.getUuid(), 0) != null) return;

		String trialName = StringUtility.getAsRomanNumeral(trial);
		sendMessage(player, "Started " + color + name + " {}<f>!", trialName);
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
			sendMessage(player, "<a>Completed " + color + name + " {}", trialName);
			trialLevel(player).setValue(trial);
			onComplete.accept(player, trial);
			leaveCampfire(player);
			return TaskSchedule.stop();
		}, ExecutionType.TICK_END);
	}

	private void leaveCampfire(SkyBlockPlayer player) {
		player.setVelocity(new Vec(12, 18, 12));
		competingPlayers.remove(player.getUuid());
	}

	private boolean standsInCampfire(SkyBlockPlayer player) {
		return player.getInstance() != null
				&& player.getInstance().getBlock(player.getPosition().sub(0, 0.3, 0)).key().equals(campfire.key());
	}

	public static double damage(double damagePerSecond, double defense, double trueDefense) {
		return damagePerSecond * (1 - TRUE_DAMAGE_SHARE) * 100 / (100 + Math.max(0, defense))
				+ damagePerSecond * TRUE_DAMAGE_SHARE * 100 / (100 + Math.max(0, trueDefense));
	}

	public int trials() {
		return damagePerSecond.length;
	}

	public int damagePerSecond(int trial) {
		return damagePerSecond[trial - 1];
	}

	public int completedTrials(SkyBlockPlayer player) {
		return trialLevel(player).getValue();
	}

	private DatapointInteger trialLevel(SkyBlockPlayer player) {
		return player.getSkyblockDataHandler().get(level.get(), DatapointInteger.class);
	}

	/** The badge handed out after a trial; the first two trials both stand for the first badge. */
	public ItemType badgeFor(int completedTrials) {
		return ItemType.valueOf(badgePrefix + Math.max(1, completedTrials - 1));
	}

	private void sendMessage(SkyBlockPlayer player, String message, Object... args) {
		player.sendMessage(color + "<l>" + name.toUpperCase(Locale.ROOT) + "! </l><f>" + message, args);
	}
}
