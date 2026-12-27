package net.swofty.type.skyblockgeneric.event.custom;

import net.minestom.server.event.trait.PlayerInstanceEvent;
import net.swofty.type.skyblockgeneric.skilltree.TreePowder;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

public record PowderGainEvent(SkyBlockPlayer player, TreePowder powder, long amount) implements PlayerInstanceEvent {
    @Override
    public SkyBlockPlayer getPlayer() {
        return player;
    }
}
