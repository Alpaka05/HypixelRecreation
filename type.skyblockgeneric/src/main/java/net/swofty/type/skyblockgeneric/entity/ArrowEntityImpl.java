package net.swofty.type.skyblockgeneric.entity;

import lombok.Getter;
import lombok.Setter;
import net.minestom.server.MinecraftServer;
import net.minestom.server.collision.CollisionUtils;
import net.minestom.server.collision.EntityCollisionResult;
import net.minestom.server.collision.PhysicsResult;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.coordinate.Vec;
import net.minestom.server.entity.Entity;
import net.minestom.server.entity.EntityType;
import net.minestom.server.entity.Player;
import net.minestom.server.entity.LivingEntity;
import net.minestom.server.entity.metadata.projectile.ArrowMeta;
import net.minestom.server.event.entity.projectile.ProjectileCollideWithEntityEvent;
import net.minestom.server.instance.block.Block;
import net.minestom.server.network.packet.server.play.ParticlePacket;
import net.minestom.server.particle.Particle;
import net.minestom.server.timer.TaskSchedule;
import net.swofty.type.generic.event.HypixelEventHandler;
import net.swofty.type.generic.utility.ScheduleUtility;
import net.swofty.type.skyblockgeneric.enchantment.impl.EnchantmentPiercing;
import net.swofty.type.skyblockgeneric.entity.mob.MobPart;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.slayer.SlayerBossRider;
import net.swofty.type.skyblockgeneric.event.custom.ArrowHitBlockEvent;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.handlers.ability.AbilityDamage;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.Predicate;
import java.util.function.ToDoubleFunction;

public class ArrowEntityImpl extends LivingEntity {
    private long cooldown = 0;
    @Getter
    private final Entity shooter;
    @Getter
    private final SkyBlockItem arrowItem;
    private boolean hasHit = false;
    @Setter
    @Getter
    private ToDoubleFunction<SkyBlockMob> damageMultiplier = _ -> 1;
    /** Called with the mob that was hit, or null when the arrow lands in a block. */
    @Setter
    @Getter
    private BiConsumer<Pos, @Nullable SkyBlockMob> onImpact = (_, _) -> {
    };
    @Setter
    private double homingRange;
    @Setter
    private double dragonHomingRange;
    @Setter
    private boolean piercing;
    /** The level of the Lavatears Rune on the bow, 0 without one. */
    @Setter
    private int lavatearsLevel;
    private final Set<Entity> piercedTargets = new HashSet<>();

    public ArrowEntityImpl(Entity player, SkyBlockItem arrowItem) {
        super(EntityType.ARROW);

        this.collidesWithEntities = false;
        this.hasPhysics = false;

        this.shooter = player;
        this.arrowItem = arrowItem;

        ArrowMeta arrowMeta = (ArrowMeta) getEntityMeta();
        arrowMeta.setShooter(player);
        arrowMeta.setPiercingLevel((byte) 5);
    }

    @Override
    public void spawn() {
        super.spawn();
        cooldown = System.currentTimeMillis();

        MinecraftServer.getSchedulerManager().scheduleTask(() -> {
            if (!isRemoved()) {
                kill();
                remove();
            }
        }, TaskSchedule.tick(30), TaskSchedule.stop());
    }

    private void steerTowardsNearestMob(double range, Predicate<SkyBlockMob> filter) {
        if (instance == null || hasHit) return;
        AbilityDamage.mobsWithin(instance, getPosition(), range).stream()
                .filter(filter)
                .min(Comparator.comparingDouble(mob -> mob.getPosition().distanceSquared(getPosition())))
                .ifPresent(mob -> {
                    Vec toMob = mob.getPosition().add(0, mob.getBoundingBox().height() / 2, 0).sub(getPosition()).asVec();
                    if (!toMob.isZero()) setVelocity(toMob.normalize().mul(getVelocity().length()));
                });
    }

    private void pierce(Entity target) {
        if (piercedTargets.isEmpty()) {
            ToDoubleFunction<SkyBlockMob> firstHit = damageMultiplier;
            damageMultiplier = mob -> firstHit.applyAsDouble(mob) * EnchantmentPiercing.EXTRA_TARGET_DAMAGE;
        }
        piercedTargets.add(target);
    }

    @Override
    public void tick(long time) {
        final Pos posBefore = getPosition();
        if (homingRange > 0) steerTowardsNearestMob(homingRange, _ -> true);
        if (dragonHomingRange > 0) {
            steerTowardsNearestMob(dragonHomingRange, mob -> mob.getEntityType() == EntityType.ENDER_DRAGON);
        }
        super.tick(time);
        final Pos posNow = getPosition();

        if (lavatearsLevel > 0 && !hasHit) {
            instance.sendGroupedPacket(new ParticlePacket(Particle.DRIPPING_LAVA, posNow, Vec.ZERO, 0, lavatearsLevel));
        }

        Vec diff = posNow.sub(posBefore).asVec();
        PhysicsResult result = CollisionUtils.handlePhysics(
                instance, this.getChunk(),
                this.getBoundingBox(),
                posBefore, diff,
                null, true
        );

        if (cooldown + 200 < System.currentTimeMillis()) {
            float yaw = (float) Math.toDegrees(Math.atan2(diff.x(), diff.z()));
            float pitch = (float) Math.toDegrees(Math.atan2(diff.y(), Math.sqrt(diff.x() * diff.x() + diff.z() * diff.z())));
            super.refreshPosition(new Pos(posNow.x(), posNow.y(), posNow.z(), yaw, pitch));
            cooldown = System.currentTimeMillis();
        }

        @NotNull Collection<EntityCollisionResult> collided = CollisionUtils.checkEntityCollisions(instance, this.getBoundingBox(), posBefore, diff, 3,
                (e) -> e != this && e.getEntityType() != EntityType.ARMOR_STAND, result);
        for (EntityCollisionResult collisionResult : collided) {
            if (collisionResult != null && collisionResult.entity() != shooter) {
                Entity entity = collisionResult.entity();
                EntityType entityType = entity.getEntityType();
                if (entity instanceof Player ||
                        entityType == EntityType.ARMOR_STAND) {
                    continue;
                }
                Entity target = SlayerBossRider.resolve(MobPart.resolve(entity));
                if (piercedTargets.contains(target)) continue;

                var e = new ProjectileCollideWithEntityEvent(
                        this,
                    collisionResult.collisionPoint().asPos(),
                        entity
                );
                MinecraftServer.getGlobalEventHandler().call(e);
                if (piercing && target instanceof SkyBlockMob) {
                    pierce(target);
                    continue;
                }
                if (!e.isCancelled()) {
                    remove();
                    kill();
                }
                return;
            }
        }

        if (result.hasCollision()) {
            if (hasHit) return;

            // Use the collision shape positions directly from physics result
            var shapePositions = result.collisionShapePositions();

            if (shapePositions.length > 0 && shapePositions[0] != null) {
                var hitPosition = shapePositions[0];
                Block hitBlock = getInstance().getBlock(hitPosition);

                if (!hitBlock.air()) {
                    // Fire arrow hit block event
                    ArrowHitBlockEvent arrowHitBlockEvent = new ArrowHitBlockEvent(shooter, arrowItem, hitBlock, hitPosition);
                    HypixelEventHandler.callCustomEvent(arrowHitBlockEvent);
                    hasHit = true;
                    onImpact.accept(hitPosition.asPos(), null);
                }
            }

            // We've hit a block
            ScheduleUtility.delay(() -> {
                if (isDead() || isRemoved()) return;
                remove();
                kill();
            }, 20);
        }
    }
}
