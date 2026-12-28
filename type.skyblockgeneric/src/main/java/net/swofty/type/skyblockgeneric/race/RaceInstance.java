package net.swofty.type.skyblockgeneric.race;

import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.Nullable;

public interface RaceInstance {
	/** The race this player runs, null while they have not picked one. */
	@Nullable RaceManager getRace(SkyBlockPlayer player);
}
