package net.swofty.type.skyblockgeneric.item.handlers.ability.abilities;

import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import net.minestom.server.coordinate.BlockVec;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.handlers.ability.RegisteredAbility;
import net.swofty.type.skyblockgeneric.item.handlers.ability.TeleportPath;
import net.swofty.type.skyblockgeneric.item.upgrade.ItemModifier;
import net.swofty.type.skyblockgeneric.item.handlers.reforge.ReforgeBonuses;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

public class EtherTransmissionAbility extends RegisteredAbility {
    private static final int DISTANCE = 57;

    public EtherTransmissionAbility(String id, AbilityActivation activation) {
        super(id, "Ether Transmission",
                (_, item) -> "<7>Teleport to your targeted block up to <a>%d blocks <7>away.".formatted(distance(item)),
                activation, 0, new AbilityManaSoulflowCost(180, 1) {
                    @Override
                    protected int baseCost(SkyBlockPlayer player) {
                        return movementManaCost(player, super.baseCost(player));
                    }
                },
                (player, item, _, _) -> {
                    BlockVec destination = TeleportPath.etherwarp(TeleportPath.passableIn(player.getInstance()),
                            player.getPosition(), player.getEyeHeight(), distance(item));
                    if (destination == null) return false;
                    InstantTransmissionAbility.moveTo(player, destination);
                    ReforgeBonuses.onTransmission(player);
                    player.getInstance().playSound(Sound.sound(Key.key("entity.ender_dragon.hurt"),
                            Sound.Source.PLAYER, 1f, 0.53968257f), player.getPosition());
                    return true;
                });
    }

    private static int distance(SkyBlockItem item) {
        return DISTANCE + ItemModifier.TRANSMISSION_TUNER.countOn(item);
    }
}
