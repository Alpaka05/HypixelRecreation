package net.swofty.type.skyblockgeneric.item.handlers.ability.abilities;

import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import net.kyori.adventure.util.RGBLike;
import net.minestom.server.color.Color;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.coordinate.Vec;
import net.minestom.server.instance.Instance;
import net.minestom.server.network.packet.server.play.ParticlePacket;
import net.minestom.server.particle.Particle;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.handlers.ability.AbilityDamage;
import net.swofty.type.skyblockgeneric.item.handlers.ability.RegisteredAbility;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.LinkedHashSet;
import java.util.Set;

public final class FlayAbility extends RegisteredAbility {
    private static final double RANGE = 13;
    private static final double RISE = 2;
    private static final int FULL_DAMAGE_HITS = 3;
    private static final double STEP = 0.5;
    /* Hypixel does not publish the width of the whip. */
    private static final double HIT_MARGIN = 1;
    private static final double HAND_BELOW_EYES = 0.5;
    private static final RGBLike BROWN = new Color(92, 51, 23);

    public FlayAbility() {
        super("FLAY", "Flay",
                (_, _) -> "<7>Flay your whip in an arc, dealing your melee damage to all enemies in its path.",
                AbilityActivation.RIGHT_CLICK, 10, new NoAbilityCost(),
                (player, item, _, _) -> flay(player, item));
    }

    private static boolean flay(SkyBlockPlayer player, SkyBlockItem whip) {
        Instance instance = player.getInstance();
        Pos hand = player.getPosition().add(0, player.getEyeHeight() - HAND_BELOW_EYES, 0);
        Vec direction = hand.direction();
        Set<SkyBlockMob> struck = new LinkedHashSet<>();
        for (double distance = STEP; distance <= RANGE; distance += STEP) {
            Pos point = hand.add(direction.mul(distance)).add(0, height(distance), 0);
            if (!instance.isChunkLoaded(point) || instance.getBlock(point).solid()) break;
            instance.sendGroupedPacket(new ParticlePacket(Particle.DUST.withProperties(BROWN, 1), point, Vec.ZERO, 0, 2));
            struck.addAll(AbilityDamage.mobsTouching(instance, point, HIT_MARGIN));
        }

        int hit = 0;
        for (SkyBlockMob mob : struck) AbilityDamage.meleeHit(player, mob, whip, damageShare(hit++));
        instance.playSound(Sound.sound(Key.key("entity.fishing_bobber.throw"), Sound.Source.PLAYER, 0.5f, 0.5f), hand);
        return true;
    }

    /** The whip rises and falls in a parabola that peaks halfway. */
    static double height(double distance) {
        double fromPeak = distance / (RANGE / 2) - 1;
        return RISE * (1 - fromPeak * fromPeak);
    }

    static double damageShare(int mobsHitBefore) {
        return Math.pow(0.5, Math.max(0, mobsHitBefore - FULL_DAMAGE_HITS + 1));
    }
}
