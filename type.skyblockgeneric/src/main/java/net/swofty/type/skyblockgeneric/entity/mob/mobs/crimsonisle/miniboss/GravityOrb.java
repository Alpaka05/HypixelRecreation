package net.swofty.type.skyblockgeneric.entity.mob.mobs.crimsonisle.miniboss;

import net.minestom.server.coordinate.Vec;
import net.minestom.server.entity.EntityType;
import net.minestom.server.entity.LivingEntity;
import net.minestom.server.entity.metadata.other.ArmorStandMeta;
import net.minestom.server.item.ItemStack;
import net.minestom.server.item.Material;
import net.minestom.server.particle.Particle;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.List;

/** Pulls in players and Ashfang Followers. With a Follower inside it blows up after five seconds. */
final class GravityOrb extends LivingEntity {
    private static final double PULL_RANGE = 8;
    private static final double CAPTURE_RADIUS = 3.5;
    private static final double TOUCH_RADIUS = 1.5;
    private static final double TOUCH_DAMAGE = 5_000;
    private static final int FUSE_TICKS = 100;

    private final AshfangMob ashfang;
    private int age;
    private int fuse;

    GravityOrb(AshfangMob ashfang) {
        super(EntityType.ARMOR_STAND);
        this.ashfang = ashfang;
        setHasPhysics(false);
        setNoGravity(true);
        setInvisible(true);
        editEntityMeta(ArmorStandMeta.class, meta -> meta.setMarker(true));
        setHelmet(ItemStack.of(Material.CRYING_OBSIDIAN));
    }

    @Override
    public void update(long time) {
        super.update(time);
        if (ashfang.isDead() || ashfang.isRemoved()) {
            remove();
            return;
        }
        age++;
        if (age % 5 == 0) {
            MinibossCombat.particles(getInstance(), Particle.PORTAL, getPosition().add(0, 1.5, 0), 1.5, 15);
            pullPlayers();
        }
        pullFollowers();
    }

    private void pullPlayers() {
        for (SkyBlockPlayer player : MinibossCombat.playersNear(getInstance(), getPosition(), PULL_RANGE)) {
            Vec pull = getPosition().sub(player.getPosition()).asVec();
            if (pull.length() <= TOUCH_RADIUS) {
                if (age % 20 == 0) MinibossCombat.strike(ashfang, player, TOUCH_DAMAGE);
            } else {
                player.setVelocity(pull.normalize().mul(5));
            }
        }
    }

    private void pullFollowers() {
        List<AshfangMob.AshfangSummon> followers = ashfang.summons().stream()
                .filter(AshfangMob.AshfangFollower.class::isInstance)
                .filter(follower -> follower.getPosition().distance(getPosition()) <= PULL_RANGE)
                .toList();
        boolean captured = false;
        for (AshfangMob.AshfangSummon follower : followers) {
            Vec pull = getPosition().sub(follower.getPosition()).asVec();
            if (pull.length() <= CAPTURE_RADIUS) captured = true;
            if (pull.length() > 0.5) follower.refreshPosition(follower.getPosition().add(pull.normalize().mul(0.15)));
        }
        fuse = captured ? fuse + 1 : 0;
        if (fuse < FUSE_TICKS) return;
        MinibossCombat.particles(getInstance(), Particle.EXPLOSION, getPosition(), 1.5, 8);
        MinibossCombat.sound(getInstance(), "entity.generic.explode", getPosition(), 1f, 1f);
        followers.stream()
                .filter(follower -> follower.getPosition().distance(getPosition()) <= CAPTURE_RADIUS)
                .forEach(AshfangMob.AshfangSummon::kill);
        remove();
    }
}
