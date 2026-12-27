package net.swofty.type.skyblockgeneric.item.handlers.ability.abilities;

import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import net.minestom.server.MinecraftServer;
import net.minestom.server.coordinate.Vec;
import net.minestom.server.network.packet.server.play.ParticlePacket;
import net.minestom.server.particle.Particle;
import net.minestom.server.timer.TaskSchedule;
import net.swofty.type.skyblockgeneric.item.handlers.ability.AbilityDamage;
import net.swofty.type.skyblockgeneric.item.handlers.ability.RegisteredAbility;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

public class WitherImpactAbility extends RegisteredAbility {
    public static final String SHIELD_BUFF = "WITHER_SHIELD";
    private static final int TELEPORT_DISTANCE = 10;
    private static final double DAMAGE = 10_000;
    private static final double SCALING = 0.3;
    private static final double RADIUS = 6;
    private static final int SHIELD_TICKS = 100;
    private static final int SHIELD_VITALITY = 50;
    private static final float SHIELD_ABSORPTION = 600;
    private static final double SHIELD_DAMAGE_REDUCTION = 0.1;

    public WitherImpactAbility() {
        super("WITHER_IMPACT", "Wither Impact",
                (_, _) -> "<7>Teleport <a>10 blocks <7>ahead of you. Then implode dealing <c>10,000 <7>damage to nearby enemies. Also applies the <e>Wither Shield <7>scroll ability reducing damage taken and granting an absorption shield for <e>5 <7>seconds.",
                AbilityActivation.RIGHT_CLICK, 3, new AbilityManaCost(300),
                (player, _, _, _) -> {
                    InstantTransmissionAbility.teleport(player, TELEPORT_DISTANCE);
                    player.getInstance().sendGroupedPacket(new ParticlePacket(Particle.EXPLOSION,
                            player.getPosition(), new Vec(2, 1, 2), 0, 8));
                    player.getInstance().playSound(Sound.sound(Key.key("entity.generic.explode"),
                            Sound.Source.PLAYER, 1f, 1f), player.getPosition());
                    AbilityDamage.hitAll(player,
                            AbilityDamage.mobsWithin(player.getInstance(), player.getPosition(), RADIUS),
                            AbilityDamage.initial(player, DAMAGE, SCALING), "Implosion");
                    applyShield(player);
                    return true;
                });
    }

    private static void applyShield(SkyBlockPlayer player) {
        if (player.getAbilityHandler().getBuff(SHIELD_BUFF) > 0 || player.getVitality() < SHIELD_VITALITY) return;
        player.spendVitality(SHIELD_VITALITY);
        player.getAbilityHandler().setBuff(SHIELD_BUFF, SHIELD_DAMAGE_REDUCTION, SHIELD_TICKS * 50L);
        player.setAdditionalHearts(SHIELD_ABSORPTION);
        player.playSound(Sound.sound(Key.key("entity.zombie_villager.cure"), Sound.Source.PLAYER, 1f, 0.6984127f));

        MinecraftServer.getSchedulerManager().scheduleTask(() -> {
            if (!player.isOnline()) return;
            float left = Math.min(SHIELD_ABSORPTION, player.getAdditionalHearts());
            player.setAdditionalHearts(0);
            player.refundVitality(SHIELD_VITALITY * left / SHIELD_ABSORPTION);
        }, TaskSchedule.tick(SHIELD_TICKS), TaskSchedule.stop());
    }
}
