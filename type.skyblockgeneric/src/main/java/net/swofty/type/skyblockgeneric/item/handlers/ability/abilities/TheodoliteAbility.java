package net.swofty.type.skyblockgeneric.item.handlers.ability.abilities;

import net.minestom.server.coordinate.Pos;
import net.minestom.server.coordinate.Vec;
import net.swofty.type.skyblockgeneric.item.handlers.ability.RegisteredAbility;
import net.swofty.type.skyblockgeneric.trapper.Trapper;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

public class TheodoliteAbility extends RegisteredAbility {
    private static final int ACCURACY = 5;

    public TheodoliteAbility() {
        super("THEODOLITE_TRACK", "Track",
                (_, _) -> "<7>Indicates the approximate height difference and angle between you and your tracked mob.",
                AbilityActivation.RIGHT_CLICK, 10 * 20, new AbilityManaCost(100), (player, _, _, _) -> track(player));
    }

    private static boolean track(SkyBlockPlayer player) {
        Trapper.Hunt hunt = Trapper.huntOf(player);
        if (hunt == null) {
            player.sendMessage("<c>You are not tracking any animal!");
            return false;
        }
        player.sendMessage(reading(player.getPosition(), hunt.animal().getPosition()));
        return true;
    }

    static String reading(Pos player, Pos target) {
        Vec difference = target.sub(player).asVec();
        int height = round(Math.abs(difference.y()));
        if (height == 0) return "<a>You are at the exact height!";
        int angle = round(Math.toDegrees(Math.atan2(Math.abs(difference.y()), difference.withY(0).length())));
        return "<a>The target is around <e>" + height + " <a>blocks " + (difference.y() > 0 ? "above" : "below")
                + ", at a <e>" + angle + " <a>degrees angle!";
    }

    private static int round(double value) {
        return (int) Math.round(value / ACCURACY) * ACCURACY;
    }
}
