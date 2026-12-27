package net.swofty.type.skyblockgeneric.slayer.enderman;

import java.util.Collection;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import net.minestom.server.color.Color;
import net.minestom.server.coordinate.Point;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.coordinate.Vec;
import net.minestom.server.entity.Entity;
import net.minestom.server.entity.EntityType;
import net.minestom.server.entity.LivingEntity;
import net.minestom.server.entity.metadata.other.ArmorStandMeta;
import net.minestom.server.instance.Instance;
import net.minestom.server.network.packet.server.play.ParticlePacket;
import net.minestom.server.particle.Particle;
import net.swofty.commons.text.Text;
import net.swofty.type.generic.gui.inventory.ItemStacks;

/**
 * A Nukekubi Fixation: a head that drifts to a spot around the player and hurts everyone in the fight until
 * one of them has looked straight at it for half a second, walls or not.
 */
public final class NukekubiFixation {
    /** Skyblocker and SkyHanni recognise the heads by this skin. */
    private static final String TEXTURE = "eb07594e2df273921a77c101d0bfdfa1115abed5b9b2029eb496ceba9bdbb4b3";
    private static final Particle LASER = Particle.DUST.withProperties(new Color(120, 170, 255), 0.5f);
    private static final int LOOK_TICKS = 10;
    private static final int TRAVEL_TICKS = 20;
    private static final double HEAD_HEIGHT = 1.7D;
    private static final double HEAD_RADIUS = 0.6D;
    private static final double LOOK_RANGE = 32D;

    private final Instance instance;
    private final Pos origin;
    private final Pos target;
    private final LivingEntity stand = new LivingEntity(EntityType.ARMOR_STAND);
    private int ticks;
    private int lookedAt;

    public NukekubiFixation(Instance instance, Pos origin, Pos around) {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        double angle = random.nextDouble(Math.PI * 2);
        double distance = random.nextDouble(3, 6);
        this.instance = instance;
        this.origin = origin;
        this.target = around.add(Math.cos(angle) * distance, random.nextDouble(-0.5, 2), Math.sin(angle) * distance)
            .withLookAt(around);

        stand.setInvisible(true);
        stand.setNoGravity(true);
        stand.editEntityMeta(ArmorStandMeta.class, meta -> meta.setMarker(true));
        stand.setHelmet(ItemStacks.head(TEXTURE, Text.of("Nukekubi Fixation"), List.of()).build());
        stand.setInstance(instance, origin.withView(target));
    }

    /** Moves the head on by one tick; true once it has been looked at long enough and is gone. */
    public boolean tick(Collection<? extends Entity> fighters) {
        ticks++;
        if (ticks <= TRAVEL_TICKS) {
            Vec path = target.sub(origin).asVec();
            stand.teleport(origin.add(path.mul(ticks / (double) TRAVEL_TICKS)).withView(target));
        }
        boolean seen = fighters.stream().anyMatch(fighter -> isLookingAt(
            fighter.getPosition().add(0, fighter.getEyeHeight(), 0), fighter.getPosition().direction(), head()));
        lookedAt = seen ? lookedAt + 1 : 0;
        if (lookedAt < LOOK_TICKS) {
            return false;
        }
        instance.playSound(Sound.sound(Key.key("entity.cat.hiss"), Sound.Source.HOSTILE, 1f, 1f), head());
        remove();
        return true;
    }

    public void drawLaser(Entity victim) {
        Point from = head();
        Vec path = victim.getPosition().add(0, 1, 0).sub(from).asVec();
        int points = Math.max(1, (int) (path.length() * 3));
        for (int i = 0; i <= points; i++) {
            Point at = from.add(path.mul(i / (double) points));
            instance.sendGroupedPacket(new ParticlePacket(LASER, false, false, at, Vec.ZERO, 0f, 1));
        }
    }

    public void remove() {
        stand.remove();
    }

    static boolean isLookingAt(Point eye, Vec direction, Point head) {
        Vec toHead = head.sub(eye).asVec();
        double along = toHead.dot(direction.normalize());
        return along > 0 && along <= LOOK_RANGE
            && toHead.lengthSquared() - along * along <= HEAD_RADIUS * HEAD_RADIUS;
    }

    private Point head() {
        return stand.getPosition().add(0, HEAD_HEIGHT, 0);
    }
}
