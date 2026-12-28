package net.swofty.type.crimsonisle.kuudra;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.coordinate.Vec;
import net.minestom.server.entity.Entity;
import net.minestom.server.entity.EntityType;
import net.minestom.server.entity.damage.Damage;
import net.minestom.server.entity.damage.DamageType;
import net.minestom.server.entity.metadata.other.InteractionMeta;
import net.minestom.server.network.packet.server.play.ParticlePacket;
import net.minestom.server.particle.Particle;
import net.swofty.commons.text.Text;
import net.swofty.type.skyblockgeneric.entity.NameTagStand;

import java.util.ArrayList;
import java.util.List;

/** The cannons on the platform and the Ballista in its middle. A mounted player shoots with the left mouse button. */
@RequiredArgsConstructor
class KuudraCannons {
    private static final double MOUNT_DISTANCE = 3.5;
    private static final double BASE_SPEED = 1.5;
    private static final double BASE_RADIUS = 3;
    private static final double SPREAD_DEGREES = 3;
    /** Flat damage per level of Cannon Proficiency, which belongs to its share of the maximum health. */
    private static final double[] FLAT_DAMAGE = {100_000, 300_000, 600_000, 900_000, 1_200_000, 1_500_000, 1_800_000, 2_200_000};
    private static final double LARGE_TARGET_MULTIPLIER = 1.5;
    private static final int TOKENS_PER_TENTACLE_HIT = 2;

    private static final int BALLISTA_COOLDOWN_TICKS = 40;
    private static final double BALLISTA_AIM_DEGREES = 12;
    private static final int LAUNCH_TICKS = 30;

    private final KuudraRun run;
    @Getter
    private final List<Entity> hitboxes = new ArrayList<>();
    private final List<NameTagStand> labels = new ArrayList<>();
    @Getter
    private Entity ballista;

    void place() {
        for (Pos cannon : KuudraArena.CANNONS) hitboxes.add(hitbox(cannon, 1.6F, "<6><l>CANNON"));
    }

    void placeBallista() {
        ballista = hitbox(KuudraArena.CENTER, 3, "<c><l>BALLISTA");
    }

    private Entity hitbox(Pos position, float size, String label) {
        Entity hitbox = new Entity(EntityType.INTERACTION);
        hitbox.setNoGravity(true);
        hitbox.editEntityMeta(InteractionMeta.class, meta -> {
            meta.setWidth(size);
            meta.setHeight(size);
            meta.setResponse(true);
        });
        hitbox.setInstance(run.instance(), position);
        NameTagStand stand = new NameTagStand(Text.of(label));
        stand.setInstance(run.instance(), position.add(0, size + 0.4, 0));
        labels.add(stand);
        return hitbox;
    }

    boolean onInteract(KuudraMember member, Entity target) {
        if (target == ballista && ballista != null) {
            if (run.getSupplies().loadFuel(member)) return true;
            mount(member, KuudraMember.BALLISTA);
            return true;
        }
        int cannon = hitboxes.indexOf(target);
        if (cannon < 0) return false;
        if (member.getCannonballs() > 0) launch(member);
        else mount(member, cannon);
        return true;
    }

    private void mount(KuudraMember member, int mounted) {
        if (member.getMounted() == mounted) return;
        member.setMounted(mounted);
        member.setNextShotAtTick(run.getTick() + 5);
        member.getPlayer().sendMessage(mounted == KuudraMember.BALLISTA
                ? "<a>You mounted the Ballista! <e><l>LEFT CLICK</l> <7>to shoot."
                : "<a>You mounted a Cannon! <e><l>LEFT CLICK</l> <7>to shoot.");
    }

    /** Human Cannonball: across the arena, or into Kuudra's mouth if it is open. */
    private void launch(KuudraMember member) {
        member.setCannonballs(member.getCannonballs() - 1);
        member.setEatenAtTick(run.getTick() + LAUNCH_TICKS);
        KuudraPlayer player = member.getPlayer();
        Vec way = KuudraArena.BODY.sub(player.getPosition()).asVec().withY(0).normalize();
        player.setVelocity(way.mul(35).withY(22));
        run.playSound("entity.firework_rocket.launch", 0.8F);
    }

    void tick(KuudraMember member) {
        if (member.getMounted() == KuudraMember.NOT_MOUNTED) return;
        Pos seat = member.getMounted() == KuudraMember.BALLISTA ? KuudraArena.CENTER : KuudraArena.CANNONS.get(member.getMounted());
        if (member.getPlayer().getPosition().distance(seat) > MOUNT_DISTANCE) member.setMounted(KuudraMember.NOT_MOUNTED);
    }

    void shoot(KuudraMember member) {
        if (member.getMounted() == KuudraMember.NOT_MOUNTED || run.getTick() < member.getNextShotAtTick()) return;
        if (member.getMounted() == KuudraMember.BALLISTA) shootBallista(member);
        else shootCannon(member);
    }

    private void shootCannon(KuudraMember member) {
        member.setNextShotAtTick(run.getTick() + (int) Math.round(member.perk(KuudraPerk.RAPID_FIRE) * 20));
        run.playSound("entity.generic.explode", 1.6F);
        KuudraPlayer player = member.getPlayer();
        Pos from = player.getPosition().add(0, player.getEyeHeight(), 0);
        double speed = BASE_SPEED * (1 + member.perk(KuudraPerk.ACCELERATED_SHOT) / 100);
        int balls = (int) member.perk(KuudraPerk.MULTI_SHOT);
        for (int ball = 0; ball < balls; ball++) {
            float yaw = (float) (from.yaw() + (ball - (balls - 1) / 2.0) * SPREAD_DEGREES);
            Vec perTick = from.withYaw(yaw).direction().mul(speed);
            new KuudraProjectile(EntityType.FIREBALL, perTick, (position, blocked) -> {
                if (!blocked && targetsAt(position, 1).isEmpty()) return false;
                run.explodeCannonball(member, position);
                return true;
            }).setInstance(run.instance(), from);
        }
    }

    private List<KuudraMob> targetsAt(Pos position, double radius) {
        return run.enemies().stream().filter(mob -> {
            double halfWidth = mob.getBoundingBox().width() / 2 + radius;
            double height = position.y() - mob.getPosition().y();
            double reach = mob.getType() == KuudraMobType.TENTACLE ? 18 : mob.getBoundingBox().height();
            return Math.abs(position.x() - mob.getPosition().x()) <= halfWidth
                    && Math.abs(position.z() - mob.getPosition().z()) <= halfWidth
                    && height >= -radius && height <= reach + radius;
        }).toList();
    }

    void explode(KuudraMember member, Pos position) {
        run.instance().sendGroupedPacket(new ParticlePacket(Particle.EXPLOSION, position, Vec.ZERO, 0, 1));
        double share = member.perk(KuudraPerk.CANNON_PROFICIENCY) / 100;
        double flat = FLAT_DAMAGE[member.perkLevel(KuudraPerk.CANNON_PROFICIENCY)];
        for (KuudraMob mob : targetsAt(position, BASE_RADIUS + member.perk(KuudraPerk.BLAST_RADIUS))) {
            double damage = mob.getType().health(run.getTier()) * share + flat;
            if (mob.getType() == KuudraMobType.TENTACLE || mob.getType() == KuudraMobType.DROPSHIP) damage *= LARGE_TARGET_MULTIPLIER;
            boolean hit = mob.damage(new Damage(DamageType.EXPLOSION, null, member.getPlayer(), position, (float) damage));
            if (hit && mob.getType() == KuudraMobType.TENTACLE) run.addTokens(TOKENS_PER_TENTACLE_HIT);
        }
    }

    private void shootBallista(KuudraMember member) {
        KuudraPlayer player = member.getPlayer();
        if (!run.isBallistaLoaded()) {
            player.sendMessage("<c>The Ballista has no fuel!");
            member.setNextShotAtTick(run.getTick() + BALLISTA_COOLDOWN_TICKS);
            return;
        }
        Pos eyes = player.getPosition().add(0, player.getEyeHeight(), 0);
        Vec toKuudra = KuudraArena.BODY.add(0, 10, 0).sub(eyes).asVec();
        if (run.getBody().isSubmerged() || Math.toDegrees(eyes.direction().angle(toKuudra)) > BALLISTA_AIM_DEGREES) return;
        member.setNextShotAtTick(run.getTick() + BALLISTA_COOLDOWN_TICKS);
        run.playSound("entity.generic.explode", 0.8F);
        run.onBallistaShot(member);
    }

    void remove() {
        hitboxes.forEach(Entity::remove);
        labels.forEach(Entity::remove);
        if (ballista != null) ballista.remove();
    }
}
