package net.swofty.type.skyblockgeneric.entity.mob.mobs.crimsonisle.miniboss;

import net.minestom.server.coordinate.Pos;
import net.minestom.server.coordinate.Vec;
import net.minestom.server.entity.Entity;
import net.minestom.server.entity.EntityType;
import net.minestom.server.entity.ai.TargetSelector;
import net.minestom.server.entity.damage.Damage;
import net.minestom.server.entity.damage.DamageType;
import net.minestom.server.entity.metadata.other.FallingBlockMeta;
import net.minestom.server.instance.block.Block;
import net.minestom.server.particle.Particle;
import net.swofty.type.skyblockgeneric.entity.mob.MobType;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.loottable.OtherLoot;
import net.swofty.type.skyblockgeneric.slayer.SlayerFormat;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ThreadLocalRandom;

public class AshfangMob extends CrimsonMinibossMob {
    static final int SUMMONS_PHASE_TICKS = 1_000;
    static final int HEALING_PHASE_TICKS = 200;
    static final float HEAL_PER_SUMMON = 250_000;
    private static final int SUMMONS_PER_KIND = 4;
    private static final double SUMMON_RADIUS = 9;
    private static final int GRAVITY_ORBS_AT = 300;
    private static final int GRAVITY_ORBS = 3;
    private static final double BARRIER_RADIUS = 4;
    private static final double BARRIER_SHARE = 0.4;
    private static final int ASH_INTERVAL_TICKS = 160;
    private static final double ASH_DAMAGE = 5_000;
    private static final double SUMMON_ASH_DAMAGE = 1_000;
    private static final int ASH_POISON_TICKS = 200;
    private static final int ABSORB_TICKS = 60;

    private final List<AshfangSummon> summons = new CopyOnWriteArrayList<>();
    private final List<GravityOrb> gravityOrbs = new CopyOnWriteArrayList<>();
    private final Map<UUID, AshPoison> poisoned = new ConcurrentHashMap<>();
    private volatile boolean fighting;
    private int phaseTick = -1;

    public AshfangMob() {
        super(CrimsonMiniboss.ASHFANG);
    }

    @Override
    public CrimsonMiniboss kind() {
        return CrimsonMiniboss.ASHFANG;
    }

    @Override
    public void onSpawn() {
        setHasPhysics(false);
        setNoGravity(true);
    }

    @Override
    public boolean hasCollision() {
        return false;
    }

    @Override
    public void takeKnockback(float strength, double x, double z) {
    }

    @Override
    public boolean isGrappleable() {
        return false;
    }

    @Override
    public List<TargetSelector> getTargetSelectors() {
        return List.of();
    }

    /** The Scorched Barrier stops everything but Blazing Souls; the first hit starts the fight. */
    @Override
    protected float acceptDamage(Damage damage) {
        if (damage.getAttacker() instanceof SkyBlockPlayer) fighting = true;
        return damage.getSource() instanceof BlazingSoul ? damage.getAmount() : 0;
    }

    @Override
    protected void fightTick(int tick) {
        if (!fighting) return;
        phaseTick = (phaseTick + 1) % (SUMMONS_PHASE_TICKS + HEALING_PHASE_TICKS);
        List<SkyBlockPlayer> players = arenaPlayers();
        if (phaseTick == 0) spawnSummons();
        if (phaseTick < SUMMONS_PHASE_TICKS) {
            int sinceOrbs = phaseTick - GRAVITY_ORBS_AT;
            if (sinceOrbs >= 0 && sinceOrbs < GRAVITY_ORBS * 20 && sinceOrbs % 20 == 0) spawnGravityOrb(sinceOrbs / 20);
            if (phaseTick % ASH_INTERVAL_TICKS == ASH_INTERVAL_TICKS - 1 && !players.isEmpty()) {
                lobAsh(this, players.get(ThreadLocalRandom.current().nextInt(players.size())), ASH_DAMAGE);
            }
        } else {
            absorbSummons(phaseTick - SUMMONS_PHASE_TICKS);
        }
        tickBarrier(tick, players);
        tickPoison(tick);
    }

    private void tickBarrier(int tick, List<SkyBlockPlayer> players) {
        if (tick % 10 == 0) MinibossCombat.ring(getInstance(), Particle.FLAME, getPosition(), BARRIER_RADIUS, 24);
        if (tick % 20 != 0) return;
        for (SkyBlockPlayer player : players) {
            if (player.getPosition().distance(getPosition()) <= BARRIER_RADIUS) {
                MinibossCombat.strikeTrue(this, player, (float) (player.getMaxHealth() * BARRIER_SHARE));
            }
        }
    }

    private void spawnSummons() {
        for (int i = 0; i < SUMMONS_PER_KIND * 3; i++) {
            AshfangSummon summon = switch (i % 3) {
                case 0 -> new AshfangFollower(this);
                case 1 -> new AshfangAcolyte(this);
                default -> new AshfangUnderling(this);
            };
            summons.add(summon);
            summon.setInstance(getInstance(), circleSpot(i / (SUMMONS_PER_KIND * 3D), SUMMON_RADIUS));
        }
    }

    private Pos circleSpot(double share, double radius) {
        double angle = Math.PI * 2 * share;
        Pos spot = getPosition().add(Math.cos(angle) * radius, 0, Math.sin(angle) * radius);
        return spot.withY(floorAt(spot, getPosition().y()));
    }

    private void spawnGravityOrb(int index) {
        GravityOrb orb = new GravityOrb(this);
        gravityOrbs.add(orb);
        orb.setInstance(getInstance(), circleSpot((index + 0.5) / GRAVITY_ORBS, SUMMON_RADIUS + 4));
    }

    /** Immense Healing: the summons that are left fly into Ashfang and heal it. */
    private void absorbSummons(int elapsed) {
        if (elapsed == 0) removeGravityOrbs();
        summons.removeIf(summon -> summon.isDead() || summon.isRemoved());
        for (AshfangSummon summon : summons) {
            summon.beAbsorbed();
            Vec path = getPosition().sub(summon.getPosition()).asVec();
            if (elapsed < ABSORB_TICKS && path.length() > 1) {
                summon.refreshPosition(summon.getPosition().add(path.mul(1D / (ABSORB_TICKS - elapsed))));
                continue;
            }
            summon.despawnQuietly();
            synchronized (this) {
                if (!isDead()) setHealth(getHealth() + HEAL_PER_SUMMON);
            }
            refreshNameTag();
        }
    }

    void summonKilled(AshfangSummon summon) {
        summons.remove(summon);
        if (isDead() || getInstance() == null) return;
        new BlazingSoul(this).setInstance(getInstance(), summon.getPosition());
    }

    List<AshfangSummon> summons() {
        return summons;
    }

    void lobAsh(SkyBlockMob thrower, SkyBlockPlayer target, double damage) {
        Pos landing = target.getPosition().withY(floorAt(target.getPosition(), target.getPosition().y()));
        new AshCloud(this, damage, new Leap(thrower.getPosition().add(0, 1, 0), landing, 4, 20))
                .setInstance(getInstance(), thrower.getPosition().add(0, 1, 0));
    }

    private void poison(SkyBlockPlayer player, double damage) {
        long until = getAliveTicks() + ASH_POISON_TICKS;
        poisoned.merge(player.getUuid(), new AshPoison(damage, until),
                (old, fresh) -> new AshPoison(Math.max(old.damage(), fresh.damage()), fresh.until()));
    }

    private void tickPoison(int tick) {
        if (tick % 20 != 0 || poisoned.isEmpty()) return;
        poisoned.values().removeIf(poison -> poison.until() < getAliveTicks());
        for (SkyBlockPlayer player : MinibossCombat.players(getInstance())) {
            AshPoison poison = poisoned.get(player.getUuid());
            if (poison == null) continue;
            if (kind().getArena().contains(player.getPosition(), 32)) {
                MinibossCombat.strike(this, player, poison.damage());
            } else {
                poisoned.remove(player.getUuid());
            }
        }
    }

    private void removeGravityOrbs() {
        gravityOrbs.forEach(Entity::remove);
        gravityOrbs.clear();
    }

    @Override
    protected void cleanup() {
        super.cleanup();
        removeGravityOrbs();
        poisoned.clear();
    }

    private record AshPoison(double damage, long until) {
    }

    abstract static class AshfangSummon extends MinibossSummonMob {
        protected final AshfangMob ashfang;
        private volatile boolean absorbed;

        protected AshfangSummon(AshfangMob ashfang, String name, String mobId) {
            super(ashfang, new Stats("Ashfang " + name, mobId, EntityType.BLAZE, 175, 2_000_000, 1_000, 120,
                    new OtherLoot(262, 58, 192), true, List.of(MobType.INFERNAL)));
            this.ashfang = ashfang;
        }

        protected abstract boolean isVulnerableTo(Damage damage);

        @Override
        public boolean isGrappleable() {
            return false;
        }

        private void beAbsorbed() {
            if (absorbed) return;
            absorbed = true;
            getVanillaNavigator().stop();
            setHasPhysics(false);
            setNoGravity(true);
        }

        protected SkyBlockPlayer target() {
            return absorbed ? null : MinibossCombat.nearest(ashfang.arenaPlayers(), getPosition());
        }

        @Override
        public boolean damage(Damage damage) {
            return !absorbed && isVulnerableTo(damage) && super.damage(damage);
        }

        @Override
        public void kill() {
            super.kill();
            ashfang.summonKilled(this);
        }

        protected void shootFireball(SkyBlockPlayer target, double damage) {
            Pos from = getPosition().add(0, getEyeHeight(), 0);
            MinibossProjectile.shoot(EntityType.SMALL_FIREBALL, this, from, MinibossCombat.aim(from, target), 0.8,
                    player -> MinibossCombat.strike(this, player, damage));
        }
    }

    /** Chases players and can only be killed by dragging it into a Gravity Orb. */
    static final class AshfangFollower extends AshfangSummon {
        private static final double FIREBALL_DAMAGE = 2_000;
        private static final double BLAST_DAMAGE = 2_000;
        private static final int BLAST_INTERVAL_TICKS = 160;
        private static final int BLAST_EFFECT_TICKS = 100;
        private static final double BLAST_SLOW = 50;

        AshfangFollower(AshfangMob ashfang) {
            super(ashfang, "Follower", "ASHFANG_GRAY_BLAZE_150");
        }

        @Override
        protected boolean isVulnerableTo(Damage damage) {
            if (damage.getAttacker() instanceof SkyBlockPlayer player) {
                player.sendMessage("<8>Ashfang Follower <c>can only be damaged by Gravity.");
            }
            return false;
        }

        @Override
        protected void summonTick(int tick) {
            SkyBlockPlayer target = target();
            if (target == null) return;
            if (tick % 10 == 0) getVanillaNavigator().pathTo(target.getPosition());
            if (tick % 40 == 0) shootFireball(target, FIREBALL_DAMAGE);
            if (tick % BLAST_INTERVAL_TICKS == 0) shootCryogenicBlast(target);
        }

        private void shootCryogenicBlast(SkyBlockPlayer target) {
            Pos from = getPosition().add(0, getEyeHeight(), 0);
            MinibossProjectile.shoot(EntityType.SNOWBALL, this, from, MinibossCombat.aim(from, target), 0.8, player -> {
                float dealt = MinibossCombat.strike(this, player, BLAST_DAMAGE);
                player.getAbilityHandler().disableAbilities(BLAST_EFFECT_TICKS * 50L);
                MinibossCombat.slow(player, BLAST_SLOW, BLAST_EFFECT_TICKS);
                player.sendMessage("<c>Ashfang Follower's Cryogenic Blast hit you for {} damage!",
                        SlayerFormat.commas(Math.round(dealt)));
            });
        }
    }

    /** Stands still, throws fireballs and ash, and teleports off when it is attacked for a few seconds. */
    abstract static class StationarySummon extends AshfangSummon {
        private static final int BURST_INTERVAL_TICKS = 40;
        private static final int SHOTS_PER_BURST = 6;
        private static final int TELEPORT_AFTER_TICKS = 60;
        private static final int ATTACK_PAUSE_TICKS = 20;

        private final int ashOffset = ThreadLocalRandom.current().nextInt(300);
        private volatile long attackedSince = -1;
        private volatile long lastAttacked;

        protected StationarySummon(AshfangMob ashfang, String name, String mobId) {
            super(ashfang, name, mobId);
        }

        @Override
        public void takeKnockback(float strength, double x, double z) {
        }

        @Override
        public boolean damage(Damage damage) {
            boolean result = super.damage(damage);
            if (result) {
                long now = getAliveTicks();
                if (attackedSince < 0 || now - lastAttacked > ATTACK_PAUSE_TICKS) attackedSince = now;
                lastAttacked = now;
            }
            return result;
        }

        @Override
        protected void summonTick(int tick) {
            SkyBlockPlayer target = target();
            if (target == null) return;
            lookAt(target);
            int inBurst = tick % BURST_INTERVAL_TICKS;
            if (inBurst % 2 == 0 && inBurst < SHOTS_PER_BURST * 2) shootFireball(target, stats().damage());
            if ((tick + ashOffset) % 300 == 0) ashfang.lobAsh(this, target, SUMMON_ASH_DAMAGE);
            if (attackedSince >= 0 && lastAttacked - attackedSince >= TELEPORT_AFTER_TICKS) {
                attackedSince = -1;
                teleport(ashfang.circleSpot(ThreadLocalRandom.current().nextDouble(), SUMMON_RADIUS));
            }
        }
    }

    static final class AshfangAcolyte extends StationarySummon {
        AshfangAcolyte(AshfangMob ashfang) {
            super(ashfang, "Acolyte", "ASHFANG_BLUE_BLAZE_150");
        }

        @Override
        protected boolean isVulnerableTo(Damage damage) {
            return damage.getType() == DamageType.PLAYER_ATTACK;
        }
    }

    static final class AshfangUnderling extends StationarySummon {
        AshfangUnderling(AshfangMob ashfang) {
            super(ashfang, "Underling", "ASHFANG_RED_BLAZE_150");
        }

        @Override
        protected boolean isVulnerableTo(Damage damage) {
            return damage.getType() != DamageType.PLAYER_ATTACK;
        }
    }

    /** An obsidian block that lands as a cloud of ash; whoever enters keeps taking damage for a while. */
    private static final class AshCloud extends Entity {
        private static final double RADIUS = 2.5;
        private static final int LINGER_TICKS = 100;

        private final AshfangMob ashfang;
        private final double damage;
        private final Leap flight;
        private int age;

        private AshCloud(AshfangMob ashfang, double damage, Leap flight) {
            super(EntityType.FALLING_BLOCK);
            this.ashfang = ashfang;
            this.damage = damage;
            this.flight = flight;
            this.hasPhysics = false;
            setNoGravity(true);
            editEntityMeta(FallingBlockMeta.class, meta -> meta.setBlock(Block.OBSIDIAN));
        }

        @Override
        public void update(long time) {
            if (ashfang.isDead() || ashfang.isRemoved() || ++age > flight.duration() + LINGER_TICKS) {
                remove();
                return;
            }
            refreshPosition(flight.at(age));
            if (age < flight.duration() || age % 5 != 0) return;
            MinibossCombat.particles(getInstance(), Particle.LARGE_SMOKE, getPosition().add(0, 0.5, 0), RADIUS / 2, 20);
            for (SkyBlockPlayer player : MinibossCombat.playersNear(getInstance(), getPosition(), RADIUS)) {
                ashfang.poison(player, damage);
            }
        }
    }
}
