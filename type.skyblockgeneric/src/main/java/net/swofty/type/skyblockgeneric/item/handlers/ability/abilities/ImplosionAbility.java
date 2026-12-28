package net.swofty.type.skyblockgeneric.item.handlers.ability.abilities;

import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.coordinate.Vec;
import net.minestom.server.network.packet.server.play.ParticlePacket;
import net.minestom.server.particle.Particle;
import net.swofty.type.skyblockgeneric.item.handlers.ability.AbilityDamage;
import net.swofty.type.skyblockgeneric.item.handlers.ability.RegisteredAbility;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

public class ImplosionAbility extends RegisteredAbility {
    static final double RADIUS = 6;
    static final int MANA_COST = 300;
    static final int COOLDOWN_TICKS = 200;
    private static final double DAMAGE = 10_000;
    private static final double SCALING = 0.3;

    public ImplosionAbility() {
        super("IMPLOSION", "Implosion",
                (_, _) -> "<7>Deals <c>10,000 <7>damage to nearby enemies.",
                AbilityActivation.RIGHT_CLICK, COOLDOWN_TICKS, new AbilityManaCost(MANA_COST),
                (player, _, _, _) -> {
                    explode(player, player.getPosition(), "Implosion");
                    return true;
                });
    }

    static void explode(SkyBlockPlayer player, Pos centre, String source) {
        player.getInstance().sendGroupedPacket(new ParticlePacket(Particle.EXPLOSION, centre, new Vec(2, 1, 2), 0, 8));
        player.getInstance().playSound(Sound.sound(Key.key("entity.generic.explode"), Sound.Source.PLAYER, 1f, 1f), centre);
        AbilityDamage.hitAll(player, AbilityDamage.mobsWithin(player.getInstance(), centre, RADIUS),
                AbilityDamage.initial(player, DAMAGE, SCALING), source);
    }
}
