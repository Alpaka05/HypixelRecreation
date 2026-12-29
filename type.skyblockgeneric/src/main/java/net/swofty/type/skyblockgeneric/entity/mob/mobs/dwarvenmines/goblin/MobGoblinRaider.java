package net.swofty.type.skyblockgeneric.entity.mob.mobs.dwarvenmines.goblin;

import java.util.List;

/**
 * Spawned by the Goblin Raid event instead of a region populator.
 */
public class MobGoblinRaider extends MobGoblin {

	@Override
	public String getMobID() {
		return "GOBLIN_RAIDER";
	}

	@Override
	public String getDisplayName() {
		return "Goblin Raider";
	}

	@Override
	public List<Populator> getPopulators() {
		return List.of();
	}
}
