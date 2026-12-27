package net.swofty.type.skyblockgeneric.entity.mob.mobs.slayer.ability;

import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.coordinate.Vec;
import net.minestom.server.entity.Entity;
import net.minestom.server.entity.EntityType;
import net.minestom.server.entity.damage.Damage;
import net.minestom.server.entity.damage.DamageType;
import net.minestom.server.entity.damage.EntityDamage;
import net.minestom.server.instance.Instance;
import net.minestom.server.instance.block.Block;
import net.minestom.server.item.ItemStack;
import net.minestom.server.item.Material;
import net.minestom.server.network.packet.server.play.ParticlePacket;
import net.minestom.server.particle.Particle;
import net.minestom.server.timer.TaskSchedule;
import net.swofty.commons.text.Text;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.slayer.SlayerBossMob;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ThreadLocalRandom;

/** Atoned Horror, the tier V Zombie slayer boss: Redemption, Explosive Assault and Thermonuclear. */
final class AtonedHorrorAbility extends ZombieSlayerAbility {
    static final double TNT_RADIUS = 3.5D;
    static final double THERMONUCLEAR_RADIUS = 7D;
    private static final double REDEMPTION_PER_SECOND = 0.001D;
    private static final double TNT_HIT_HEAL = 500_000D;
    private static final double ENHANCED_AT_HEALTH = 1D / 3D;
    private static final int THERMONUCLEAR_INTERVAL_TICKS = 30 * 20;
    private static final int THERMONUCLEAR_CHARGE_TICKS = 5 * 20;
    // Hypixel does not publish the numbers below, nor TNT_RADIUS.
    private static final int TNT_THROW_DELAY_TICKS = 10;
    private static final int TNT_FLIGHT_TICKS = 15;
    private static final double TNT_ARC_HEIGHT = 3D;
    private static final double TNT_CENTER_DAMAGE = 0.6D;
    private static final double TNT_EDGE_DAMAGE = 0.15D;
    private static final int LIGHTNING_BOLTS = 14;

    private final List<Entity> flyingTnt = new CopyOnWriteArrayList<>();
    private final List<GroundCircle> circles = new CopyOnWriteArrayList<>();
    private volatile boolean enhanced;
    private boolean skipThrow;

    @Override
    public void onSpawn(SlayerBossMob boss) {
        super.onSpawn(boss);
        boss.setHelmet(revenantHead());
        boss.setChestplate(ItemStack.of(Material.DIAMOND_CHESTPLATE));
        boss.setLeggings(ItemStack.of(Material.CHAINMAIL_LEGGINGS));
        boss.setBoots(ItemStack.of(Material.IRON_BOOTS));
        boss.setItemInMainHand(glowing(Material.IRON_SWORD));

        repeating(boss, 20, 20, () ->
            healBoss(boss, boss.getProfile().tier().bossHealth() * REDEMPTION_PER_SECOND));
        repeating(boss, 10, 10, () -> {
            skipThrow = !skipThrow;
            if (!boss.isFrozen() && (enhanced || !skipThrow)) {
                explosiveAssault(boss);
            }
        });
        repeating(boss, THERMONUCLEAR_INTERVAL_TICKS, THERMONUCLEAR_INTERVAL_TICKS + THERMONUCLEAR_CHARGE_TICKS,
            () -> thermonuclear(boss));
    }

    @Override
    public float modifyIncomingDamage(SlayerBossMob boss, Damage damage, float amount) {
        return DamageType.MAGIC.equals(damage.getType()) ? 0F : amount;
    }

    @Override
    public void onDamaged(SlayerBossMob boss, Damage damage, float appliedDamage) {
        if (healthRatio(boss) <= ENHANCED_AT_HEALTH) {
            enhanced = true;
        }
    }

    @Override
    public void onDeath(SlayerBossMob boss) {
        flyingTnt.forEach(Entity::remove);
        flyingTnt.clear();
        circles.forEach(GroundCircle::clear);
        circles.clear();
    }

    private void explosiveAssault(SlayerBossMob boss) {
        SkyBlockPlayer target = target(boss);
        if (target == null) {
            return;
        }
        Pos center = target.getPosition();
        GroundCircle circle = new GroundCircle(boss.getInstance(), center);
        circles.add(circle);
        circle.show(TNT_RADIUS, AtonedHorrorAbility::tntCircleBlock);
        delayed(boss, TNT_THROW_DELAY_TICKS, () -> throwTnt(boss, circle, center));
    }

    private void throwTnt(SlayerBossMob boss, GroundCircle circle, Pos center) {
        Pos start = boss.getPosition().add(0, boss.getEyeHeight(), 0);
        Entity tnt = new Entity(EntityType.TNT);
        tnt.setNoGravity(true);
        flyingTnt.add(tnt);
        tnt.setInstance(boss.getInstance(), start);

        int[] flown = {0};
        tnt.scheduler().submitTask(() -> {
            if (tnt.isRemoved()) {
                return TaskSchedule.stop();
            }
            double progress = ++flown[0] / (double) TNT_FLIGHT_TICKS;
            if (progress < 1D) {
                tnt.teleport(flightPosition(start, center, progress));
                return TaskSchedule.nextTick();
            }
            tnt.remove();
            flyingTnt.remove(tnt);
            circle.clear();
            circles.remove(circle);
            if (!boss.isRemoved() && !boss.isDead()) {
                explode(boss, center);
            }
            return TaskSchedule.stop();
        });
    }

    private void explode(SlayerBossMob boss, Pos center) {
        boss.getInstance().sendGroupedPacket(new ParticlePacket(Particle.EXPLOSION, true, false,
            center.x(), center.y() + 0.5, center.z(), 1f, 0.3f, 1f, 0f, 6));
        boss.getInstance().playSound(Sound.sound(Key.key("entity.generic.explode"), Sound.Source.HOSTILE, 1f, 1f),
            center.x(), center.y(), center.z());

        for (SkyBlockPlayer player : nearbyPlayers(boss, TARGET_RANGE * 2)) {
            Pos position = player.getPosition();
            double share = tntDamageShare(Math.hypot(position.x() - center.x(), position.z() - center.z()));
            if (share > 0 && Math.abs(position.y() - center.y()) <= TNT_RADIUS) {
                hurt(boss, player, player.getMaxHealth() * share);
                healBoss(boss, TNT_HIT_HEAL);
            }
        }
    }

    private void thermonuclear(SlayerBossMob boss) {
        boss.setFrozen(true);
        boss.setStatusLine(Text.of("<c><l>Boom!"));
        GroundCircle circle = new GroundCircle(boss.getInstance(), boss.getPosition());
        circles.add(circle);
        circle.show(1, _ -> Block.BEDROCK);
        for (int radius = 2; radius <= THERMONUCLEAR_RADIUS; radius++) {
            int ring = radius;
            delayed(boss, (radius - 1) * THERMONUCLEAR_CHARGE_TICKS / (int) THERMONUCLEAR_RADIUS,
                () -> circle.show(ring, _ -> Block.BEDROCK));
        }
        delayed(boss, THERMONUCLEAR_CHARGE_TICKS, () -> detonate(boss, circle));
    }

    private void detonate(SlayerBossMob boss, GroundCircle circle) {
        // Killing the owner fails the quest, which removes the boss before this method is done.
        Instance instance = boss.getInstance();
        Pos center = boss.getPosition();
        circle.clear();
        circles.remove(circle);
        boss.setStatusLine(Text.literal(""));
        boss.setFrozen(false);

        for (int bolt = 0; bolt < LIGHTNING_BOLTS; bolt++) {
            double angle = ThreadLocalRandom.current().nextDouble(Math.TAU);
            double distance = Math.sqrt(ThreadLocalRandom.current().nextDouble()) * THERMONUCLEAR_RADIUS;
            lightning(center.add(new Vec(Math.cos(angle) * distance, 0, Math.sin(angle) * distance)), instance);
        }
        nearbyPlayers(boss, THERMONUCLEAR_RADIUS).forEach(player -> execute(boss, player));
        for (Entity entity : instance.getNearbyEntities(center, THERMONUCLEAR_RADIUS)) {
            if (entity instanceof SkyBlockMob mob && !(mob instanceof SlayerBossMob)) {
                mob.damage(new EntityDamage(boss, mob.getHealth() + 1F));
            }
        }
    }

    static Pos flightPosition(Pos start, Pos end, double progress) {
        double arc = 4D * TNT_ARC_HEIGHT * progress * (1D - progress);
        return start.add(end.sub(start).mul(progress)).add(0, arc, 0);
    }

    /** Share of maximum health lost to a TNT, falling off from the center to the edge of its circle. */
    static double tntDamageShare(double distance) {
        if (distance > TNT_RADIUS) {
            return 0D;
        }
        return TNT_CENTER_DAMAGE + (TNT_EDGE_DAMAGE - TNT_CENTER_DAMAGE) * distance / TNT_RADIUS;
    }

    private static Block tntCircleBlock(double distance) {
        if (distance <= 1D) {
            return Block.RED_WOOL;
        }
        return distance <= 2.3D ? Block.PINK_WOOL : Block.WHITE_WOOL;
    }
}
