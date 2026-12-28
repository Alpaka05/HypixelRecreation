package net.swofty.type.skyblockgeneric.item.handlers.ability.abilities;

import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import net.swofty.type.skyblockgeneric.item.handlers.ability.RegisteredAbility;

public final class SplashYoFaceAbility extends RegisteredAbility {
    public static final String REDUCTION_BUFF = "HOLY_ICE";
    private static final double REDUCTION = 0.8;
    private static final long DURATION_MS = 1_500;

    public SplashYoFaceAbility() {
        super("SPLASH_YO_FACE", "Splash Yo Face",
                (_, _) -> "<7>For the next <a>1.5s<7>, reduce <c>❤ <7>damage taken by <a>80%<7>.",
                AbilityActivation.RIGHT_CLICK, 80, new AbilityManaCost(20),
                (player, _, _, _) -> {
                    player.getAbilityHandler().setBuff(REDUCTION_BUFF, REDUCTION, DURATION_MS);
                    player.playSound(Sound.sound(Key.key("entity.generic.splash"), Sound.Source.PLAYER, 1f, 1f));
                    return true;
                });
    }
}
