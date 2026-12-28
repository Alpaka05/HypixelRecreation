package net.swofty.type.skyblockgeneric.item.handlers.ability.abilities;

import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import net.minestom.server.coordinate.Pos;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.item.handlers.ability.RegisteredAbility;

import java.util.Comparator;

/** The tubas. Both share one effect, so blowing either only refreshes it. */
public final class HowlAbility extends RegisteredAbility {
    private static final int OTHER_PLAYERS = 4;

    private HowlAbility(String id, int radius, int seconds, String bonuses, ItemStatistics statistics) {
        super(id, "Howl",
                (_, _) -> "<7>You and <e>4 <7>players within <a>" + radius + " <7>blocks gain the following for <a>" + seconds
                        + "s<7>:\n" + bonuses + "\n<8>Effect doesn't stack.",
                AbilityActivation.RIGHT_CLICK, 400, new AbilityManaCost(150),
                (player, _, _, _) -> {
                    Pos center = player.getPosition();
                    CrimsonWeapons.boost(player, "Howl", seconds, statistics);
                    CrimsonWeapons.nearbyPlayers(player, center, radius).stream()
                            .filter(nearby -> nearby != player)
                            .sorted(Comparator.comparingDouble(nearby -> nearby.getPosition().distanceSquared(center)))
                            .limit(OTHER_PLAYERS)
                            .forEach(nearby -> CrimsonWeapons.boost(nearby, "Howl", seconds, statistics));
                    player.getInstance().playSound(Sound.sound(Key.key("entity.wolf.howl"), Sound.Source.PLAYER, 1f, 1f), center);
                    return true;
                });
    }

    public static HowlAbility weirdTuba() {
        return new HowlAbility("HOWL", 10, 20, " <sbstat:strength:+30>\n <sbstat:speed:+30>", ItemStatistics.builder()
                .withBase(ItemStatistic.STRENGTH, 30D).withBase(ItemStatistic.SPEED, 30D).build());
    }

    public static HowlAbility weirderTuba() {
        return new HowlAbility("HOWL_WEIRDER", 16, 30,
                " <sbstat:strength:+40>\n <sbstat:bonus_attack_speed:+5>\n <sbstat:critical_damage:+10>\n <sbstat:speed:+30>",
                ItemStatistics.builder().withBase(ItemStatistic.STRENGTH, 40D).withBase(ItemStatistic.BONUS_ATTACK_SPEED, 5D)
                        .withBase(ItemStatistic.CRITICAL_DAMAGE, 10D).withBase(ItemStatistic.SPEED, 30D).build());
    }
}
