package net.swofty.type.skyblockgeneric.romero;

import net.swofty.type.generic.data.datapoints.DatapointInteger;
import net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.Nullable;

public final class RomeroQuest {
	private static final int PHASES = Phase.values().length;

	private RomeroQuest() {
	}

	public enum Phase {
		TALK_TO_JULIETTE,
		FIND_ROMERO,
		BRING_GIFT
	}

	/** The step the player is on, null once Romero and Juliette are married. */
	public static @Nullable RomeroStep step(SkyBlockPlayer player) {
		int step = datapoint(player).getValue() / PHASES;
		return step < RomeroStep.values().length ? RomeroStep.values()[step] : null;
	}

	public static Phase phase(SkyBlockPlayer player) {
		return Phase.values()[datapoint(player).getValue() % PHASES];
	}

	public static void advance(SkyBlockPlayer player) {
		datapoint(player).setValue(datapoint(player).getValue() + 1);
	}

	private static DatapointInteger datapoint(SkyBlockPlayer player) {
		return player.getSkyblockDataHandler().get(SkyBlockDataHandler.Data.ROMERO_QUEST, DatapointInteger.class);
	}
}
