package net.swofty.type.skyblockgeneric.item.handlers.ability.abilities;

import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import net.minestom.server.MinecraftServer;
import net.minestom.server.timer.TaskSchedule;
import net.swofty.type.skyblockgeneric.item.handlers.ability.RegisteredAbility;
import net.swofty.type.skyblockgeneric.item.set.ArmorSetRegistry;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.concurrent.atomic.AtomicInteger;

public class HealingWandAbility extends RegisteredAbility {
    private static final String ACTIVE_WAND = "HEALING_WAND";
    private static final int VITALITY_COST = 25;
    private static final float TROLLING_THE_REAPER_MULTIPLIER = 1.5F;

    public HealingWandAbility(String id, String name, int healthPerSecond, int seconds) {
        super(id, name,
                (_, _) -> "<7>Heal <c>" + healthPerSecond + "❤ <7>per second for <a>" + seconds
                        + "s<7>. <8>Wand heals don't stack.",
                AbilityActivation.RIGHT_CLICK, 20, new AbilityVitalityCost(VITALITY_COST),
                (player, _, _, _) -> {
                    startHealing(player, healthPerSecond, seconds);
                    return true;
                });
    }

    private static void startHealing(SkyBlockPlayer player, int healthPerSecond, int seconds) {
        double cast = Math.random() + 1;
        player.getAbilityHandler().setBuff(ACTIVE_WAND, cast, (seconds + 1) * 1000L);
        player.playSound(Sound.sound(Key.key("block.lava.pop"), Sound.Source.PLAYER, 0.15f, 0.7619048f));

        ArmorSetRegistry armor = player.getArmorSet();
        float heal = armor == ArmorSetRegistry.REVENANT || armor == ArmorSetRegistry.REAPER
                ? healthPerSecond * TROLLING_THE_REAPER_MULTIPLIER : healthPerSecond;
        AtomicInteger healsLeft = new AtomicInteger(seconds);
        MinecraftServer.getSchedulerManager().submitTask(() -> {
            boolean replaced = player.getAbilityHandler().getBuff(ACTIVE_WAND) != cast;
            if (replaced || !player.isOnline() || healsLeft.getAndDecrement() <= 0) return TaskSchedule.stop();
            player.heal(heal);
            return TaskSchedule.seconds(1);
        });
    }
}
