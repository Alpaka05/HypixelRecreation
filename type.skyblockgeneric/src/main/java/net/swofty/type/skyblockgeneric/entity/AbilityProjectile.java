package net.swofty.type.skyblockgeneric.entity;

import net.swofty.type.skyblockgeneric.item.handlers.accessory.SummonedBats;
import lombok.Setter;
import lombok.experimental.Accessors;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.coordinate.Vec;
import net.minestom.server.entity.Entity;
import net.minestom.server.entity.EntityType;
import net.minestom.server.entity.metadata.display.ItemDisplayMeta;
import net.minestom.server.instance.Instance;
import net.minestom.server.item.ItemStack;
import net.minestom.server.item.Material;
import net.minestom.server.network.packet.server.play.ParticlePacket;
import net.minestom.server.particle.Particle;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.item.handlers.ability.AbilityDamage;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.UnaryOperator;

/**
 * A projectile fired by an item ability. It never deals damage by itself: {@link #onMobHit} decides that
 * and returns whether the projectile keeps flying.
 */
@Setter
@Accessors(fluent = true)
public class AbilityProjectile extends Entity {
    private static final double STEP = 0.4;
    private static final double MOB_SEARCH_RADIUS = 4;

    private final SkyBlockPlayer shooter;
    private final Set<SkyBlockMob> hitMobs = new HashSet<>();

    private Vec velocityPerTick;
    private double gravityPerTick;
    private double maxDistance = 32;
    private double hitRadius = 0.3;
    private @Nullable Particle trail;
    private UnaryOperator<Vec> steering = UnaryOperator.identity();
    private Predicate<SkyBlockMob> onMobHit = _ -> false;
    private Consumer<Pos> onBlockHit = _ -> {
    };
    /** Runs once when the projectile ends, no matter whether on a mob, a block or at maximum range. */
    private Consumer<Pos> onEnd = _ -> {
    };
    private double travelled;

    public AbilityProjectile(SkyBlockPlayer shooter, EntityType type, double blocksPerTick) {
        super(type);
        this.shooter = shooter;
        this.velocityPerTick = shooter.getPosition().direction().mul(blocksPerTick);
        setNoGravity(true);
        this.hasPhysics = false;
    }

    public static AbilityProjectile ofItem(SkyBlockPlayer shooter, Material material, double blocksPerTick) {
        AbilityProjectile projectile = new AbilityProjectile(shooter, EntityType.ITEM_DISPLAY, blocksPerTick);
        projectile.editEntityMeta(ItemDisplayMeta.class, meta -> {
            meta.setItemStack(ItemStack.of(material));
            meta.setPosRotInterpolationDuration(1);
        });
        return projectile;
    }

    public void launch() {
        if (getEntityType() == EntityType.BAT) SummonedBats.add(shooter);
        setInstance(shooter.getInstance(), shooter.getPosition().add(0, shooter.getEyeHeight(), 0));
    }

    @Override
    protected void remove(boolean permanent) {
        if (!isRemoved() && getEntityType() == EntityType.BAT) SummonedBats.remove(shooter);
        super.remove(permanent);
    }

    public void forgetHitMobs() {
        hitMobs.clear();
    }

    public double travelled() {
        return travelled;
    }

    @Override
    public void update(long time) {
        Instance instance = getInstance();
        if (instance == null) return;
        if (shooter.isRemoved() || shooter.getInstance() != instance) {
            remove();
            return;
        }

        velocityPerTick = steering.apply(velocityPerTick).sub(0, gravityPerTick, 0);
        double length = velocityPerTick.length();
        int steps = Math.max(1, (int) Math.ceil(length / STEP));
        Vec step = velocityPerTick.div(steps);
        Pos position = getPosition();
        for (int i = 0; i < steps; i++) {
            Pos next = position.add(step);
            if (!instance.isChunkLoaded(next) || instance.getBlock(next).solid()) {
                onBlockHit.accept(position);
                end(position);
                return;
            }
            position = next;
            travelled += length / steps;
            for (SkyBlockMob mob : AbilityDamage.mobsWithin(instance, position, MOB_SEARCH_RADIUS)) {
                if (!touches(mob, position) || !hitMobs.add(mob)) continue;
                if (!onMobHit.test(mob)) {
                    end(position);
                    return;
                }
            }
            if (travelled >= maxDistance) {
                end(position);
                return;
            }
        }
        refreshPosition(position.withDirection(velocityPerTick));
        if (trail != null) {
            sendPacketToViewers(new ParticlePacket(trail, position, Vec.ZERO, 0, 1));
        }
    }

    private boolean touches(SkyBlockMob mob, Pos position) {
        Pos feet = mob.getPosition();
        double halfWidth = mob.getBoundingBox().width() / 2 + hitRadius;
        return Math.abs(position.x() - feet.x()) <= halfWidth
                && Math.abs(position.z() - feet.z()) <= halfWidth
                && position.y() >= feet.y() - hitRadius
                && position.y() <= feet.y() + mob.getBoundingBox().height() + hitRadius;
    }

    private void end(Pos position) {
        remove();
        onEnd.accept(position);
    }
}
