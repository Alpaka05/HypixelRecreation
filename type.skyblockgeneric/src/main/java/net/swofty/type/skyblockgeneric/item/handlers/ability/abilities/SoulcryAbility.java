package net.swofty.type.skyblockgeneric.item.handlers.ability.abilities;

import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import net.swofty.type.skyblockgeneric.item.handlers.ability.RegisteredAbility;
import net.swofty.type.skyblockgeneric.slayer.enderman.EndermanKatana;

public class SoulcryAbility extends RegisteredAbility {
    /** SkyHanni starts its Soulcry cooldown on exactly this sound. */
    private static final Sound SOUND = Sound.sound(
        Key.key("entity.ghast.ambient"), Sound.Source.PLAYER, 0.15f, 0.4920635f);

    public SoulcryAbility(EndermanKatana katana) {
        super("SOULCRY_" + katana.name(), "Soulcry",
            (_, _) -> "<7>Gain <sbstat:ferocity:+" + katana.getSoulcryFerocity() + "> <7>against Endermen for <a>4s<7>.",
            AbilityActivation.RIGHT_CLICK, EndermanKatana.SOULCRY_TICKS,
            new AbilityManaSoulflowCost(200, katana.getSoulcrySoulflow()),
            (player, _, _, _) -> {
                katana.soulcry(player);
                player.playSound(SOUND);
                return true;
            });
    }
}
