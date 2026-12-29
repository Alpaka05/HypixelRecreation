package net.swofty.type.skyblockgeneric.event.custom;

import lombok.AllArgsConstructor;
import lombok.Getter;
import net.minestom.server.event.trait.PlayerInstanceEvent;
import net.swofty.type.skyblockgeneric.bestiary.BestiaryFamily;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

@Getter
@AllArgsConstructor
public class BestiaryUpdateEvent implements PlayerInstanceEvent {
    private final SkyBlockPlayer player;
    private final BestiaryFamily family;
    private final int oldKills;
    private final int newKills;
}
