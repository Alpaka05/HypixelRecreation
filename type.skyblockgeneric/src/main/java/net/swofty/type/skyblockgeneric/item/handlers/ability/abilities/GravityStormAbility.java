package net.swofty.type.skyblockgeneric.item.handlers.ability.abilities;

import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import net.minestom.server.coordinate.Point;
import net.minestom.server.coordinate.Pos;
import net.swofty.type.skyblockgeneric.item.handlers.ability.RegisteredAbility;
import net.swofty.type.skyblockgeneric.slayer.enderman.GravityStorm;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

public class GravityStormAbility extends RegisteredAbility {
    private static final int RANGE = 24;
    private static final int SLOW_MANA_TICKS = 60;
    /** SkyHanni starts its Gravity Storm cooldown on exactly this sound. */
    private static final Sound SOUND = Sound.sound(
        Key.key("entity.enderman.teleport"), Sound.Source.PLAYER, 1f, 0.61904764f);

    public GravityStormAbility() {
        super("GRAVITY_STORM", "Gravity Storm",
            (_, _) -> "<7>Create a large <5>rift <7>at the aimed location, pulling all mobs together. "
                + "<8>Regen mana 10x slower for 3s after cast.",
            AbilityActivation.LEFT_CLICK, 600, new AbilityManaSoulflowCost(1_200, 10),
            (player, _, _, _) -> cast(player));
    }

    private static boolean cast(SkyBlockPlayer player) {
        Point target = player.getTargetBlockPosition(RANGE);
        if (target == null) {
            return false;
        }
        GravityStorm.open(player.getInstance(), new Pos(target.blockX() + 0.5, target.blockY() + 1, target.blockZ() + 0.5));
        player.playSound(SOUND);
        double regeneration = 1 + player.getStatistics().getManaRegenerationPercentBonus();
        player.getStatistics().boostManaRegeneration(-0.9D * regeneration, SLOW_MANA_TICKS);
        return true;
    }
}
