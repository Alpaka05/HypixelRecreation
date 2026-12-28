package net.swofty.type.skyblockgeneric.item.handlers.ability.abilities;

import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import net.minestom.server.coordinate.BlockVec;
import net.swofty.type.skyblockgeneric.item.handlers.ability.RegisteredAbility;
import net.swofty.type.skyblockgeneric.item.handlers.ability.TeleportPath;
import net.swofty.type.skyblockgeneric.item.handlers.reforge.ReforgeBonuses;

public class EtherTransmissionAbility extends RegisteredAbility {
    private static final int DISTANCE = 57;

    public EtherTransmissionAbility() {
        super("ETHER_TRANSMISSION", "Ether Transmission",
                (_, _) -> "<7>Teleport to your targeted block up to <a>57 blocks <7>away.",
                AbilityActivation.SNEAK_RIGHT_CLICK, 0, new AbilityManaSoulflowCost(180, 1),
                (player, _, _, _) -> {
                    BlockVec destination = TeleportPath.etherwarp(TeleportPath.passableIn(player.getInstance()),
                            player.getPosition(), player.getEyeHeight(), DISTANCE);
                    if (destination == null) return false;
                    InstantTransmissionAbility.moveTo(player, destination);
                    ReforgeBonuses.onTransmission(player);
                    player.getInstance().playSound(Sound.sound(Key.key("entity.ender_dragon.hurt"),
                            Sound.Source.PLAYER, 1f, 0.53968257f), player.getPosition());
                    return true;
                });
    }
}
