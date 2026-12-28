package net.swofty.type.skyblockgeneric.romero;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.minestom.server.coordinate.Pos;
import net.swofty.commons.ServerType;
import net.swofty.commons.skyblock.item.ItemType;

/** Where Romero waits, in the order Juliette sends the player to find him. */
@Getter
@RequiredArgsConstructor
public enum RomeroStep {
	SAVANNA_WOODLAND(ServerType.SKYBLOCK_THE_PARK, new Pos(-456.5, 100, 30.5, 65, 0)),
	VILLAGE(ServerType.SKYBLOCK_HUB, new Pos(89.5, 75, 15.5, 0, 0)),
	GRAVEYARD(ServerType.SKYBLOCK_HUB, new Pos(-117.5, 74, -170.5, 0, 0)),
	CRIMSON_ISLE(ServerType.SKYBLOCK_CRIMSON_ISLE, new Pos(-388.5, 95, -478.5, 0, 0)),
	MOUNTAIN(ServerType.SKYBLOCK_HUB, new Pos(-53.5, 169, 73.5, 0, 0)),
	GOLD_MINE(ServerType.SKYBLOCK_GOLD_MINE, new Pos(-21.5, 36, -338.5, 0, 0)),
	WILDERNESS(ServerType.SKYBLOCK_HUB, new Pos(145.5, 112, 113.5, 0, 0)),
	COLOSSEUM(ServerType.SKYBLOCK_HUB, new Pos(129.5, 68, 36.5, 0, 0)),
	MUSHROOM_DESERT(ServerType.SKYBLOCK_THE_FARMING_ISLANDS, new Pos(297.5, 87, -561.5, 0, 0)),
	WEDDING(ServerType.SKYBLOCK_THE_PARK, new Pos(-416.5, 130, -121.5, 14, 0));

	private final ServerType server;
	private final Pos position;

	public int number() {
		return ordinal() + 1;
	}

	public ItemType ring() {
		return ItemType.valueOf("WEDDING_RING_" + ordinal());
	}
}
