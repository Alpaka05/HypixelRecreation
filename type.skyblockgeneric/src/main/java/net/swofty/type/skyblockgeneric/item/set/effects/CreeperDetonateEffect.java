package net.swofty.type.skyblockgeneric.item.set.effects;

import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.coordinate.Vec;
import net.minestom.server.network.packet.server.play.ParticlePacket;
import net.minestom.server.particle.Particle;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.item.handlers.ability.AbilityDamage;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetBonusType;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetContext;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetCooldown;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetEffect;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.List;

import static net.swofty.commons.skyblock.statistics.ItemStatistic.DAMAGE;

public final class CreeperDetonateEffect extends ArmorSetEffect {
    private static final double RADIUS = 8;
    private static final double DAMAGE = 3_000;

    private final ArmorSetCooldown cooldown = new ArmorSetCooldown(60_000);

    @Override
    public String getName() { return "Detonate"; }

    @Override
    public ArmorSetBonusType getType() { return ArmorSetBonusType.ABILITY; }

    @Override
    public List<String> getDescription(ArmorSetContext context) {
        return List.of("Causes an explosion when dropping",
                "below <c>20% <7>HP, damaging and knocking",
                "back all monsters around you.",
                "<8>Cooldown: <a>60s");
    }

    @Override
    public int getRequiredPieces(ArmorSetContext context) { return 1; }

    @Override
    public float modifyIncomingDamage(ArmorSetContext context, SkyBlockMob mob, float damage) {
        SkyBlockPlayer player = context.player();
        if (player.getHealth() - damage < player.getMaxHealth() * 0.2 && cooldown.use(player)) explode(player);
        return damage;
    }

    private static void explode(SkyBlockPlayer player) {
        Pos center = player.getPosition();
        for (SkyBlockMob mob : AbilityDamage.mobsWithin(player.getInstance(), center, RADIUS)) {
            AbilityDamage.hit(player, mob, DAMAGE);
            Vec away = mob.getPosition().sub(center).asVec().withY(0);
            if (!away.isZero()) mob.setVelocity(away.normalize().mul(14).withY(7));
        }
        player.getInstance().sendGroupedPacket(new ParticlePacket(Particle.EXPLOSION, center, Vec.ZERO, 0, 1));
        player.getInstance().playSound(Sound.sound(Key.key("entity.generic.explode"), Sound.Source.PLAYER, 1f, 1f), center);
    }
}
