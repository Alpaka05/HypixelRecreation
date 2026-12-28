package net.swofty.type.skyblockgeneric.slayer.zombie;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import net.minestom.server.tag.Tag;
import net.minestom.server.timer.Task;
import net.swofty.type.skyblockgeneric.enchantment.impl.EnchantmentHabaneroTactics;
import net.swofty.type.skyblockgeneric.item.handlers.ability.RegisteredAbility;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.utility.HealOverTime;

@Getter
@RequiredArgsConstructor
public enum HealingWand {
    HEALING("SMALL_HEAL", "Small Heal", 60, 5),
    MENDING("MEDIUM_HEAL", "Medium Heal", 80, 5),
    RESTORATION("BIG_HEAL", "Big Heal", 100, 6),
    ATONEMENT("HUGE_HEAL", "Huge Heal", 120, 6);

    private static final Tag<Task> ACTIVE_HEAL = Tag.Transient("healing_wand");
    private static final Tag<Long> REAPER_SET_SINCE = Tag.Transient("trolling_the_reaper_since");
    private static final int VITALITY_COST = 25;
    private static final int COOLDOWN_TICKS = 20;
    private static final long SET_WARM_UP_MS = 3_000L;
    private static final double SET_MULTIPLIER = 1.5D;

    private final String abilityId;
    private final String abilityName;
    private final int healthPerSecond;
    private final int seconds;

    public RegisteredAbility ability() {
        return new RegisteredAbility(abilityId, abilityName,
            (_, _) -> "Heal <sbstat:health:" + healthPerSecond + ">/s for <a>" + seconds + "s<7>. <8>Wand heals don't stack.",
            RegisteredAbility.AbilityActivation.RIGHT_CLICK,
            COOLDOWN_TICKS,
            new RegisteredAbility.AbilityVitalityCost(VITALITY_COST),
            (player, _, _, _) -> {
                double multiplier = setMultiplier(player.getTag(REAPER_SET_SINCE), System.currentTimeMillis())
                    * EnchantmentHabaneroTactics.wandMultiplier(player);
                HealOverTime.start(player, ACTIVE_HEAL, healthPerSecond * multiplier, seconds);
                player.playSound(Sound.sound(Key.key("entity.generic.drink"), Sound.Source.PLAYER, 1f, 1.5f));
                return true;
            });
    }

    /** Trolling the Reaper makes wands 50% stronger once the set has been worn for three seconds. */
    static double setMultiplier(Long wornSince, long now) {
        return wornSince != null && now - wornSince >= SET_WARM_UP_MS ? SET_MULTIPLIER : 1D;
    }

    public static void setReaperSetWorn(SkyBlockPlayer player, boolean worn) {
        player.setTag(REAPER_SET_SINCE, worn ? System.currentTimeMillis() : null);
    }
}
