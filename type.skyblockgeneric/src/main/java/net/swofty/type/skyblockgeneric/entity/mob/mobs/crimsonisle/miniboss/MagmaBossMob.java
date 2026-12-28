package net.swofty.type.skyblockgeneric.entity.mob.mobs.crimsonisle.miniboss;

import net.minestom.server.coordinate.Pos;
import net.minestom.server.coordinate.Vec;
import net.minestom.server.entity.EntityType;
import net.minestom.server.entity.ai.TargetSelector;
import net.minestom.server.entity.damage.Damage;
import net.minestom.server.entity.metadata.cube.MagmaCubeMeta;
import net.minestom.server.particle.Particle;
import net.swofty.commons.text.Text;
import net.swofty.commons.text.TextBody;
import net.swofty.type.skyblockgeneric.entity.mob.MobType;
import net.swofty.type.skyblockgeneric.loottable.OtherLoot;
import net.swofty.type.skyblockgeneric.region.RegionType;
import net.swofty.type.skyblockgeneric.region.SkyBlockRegion;
import net.swofty.type.skyblockgeneric.slayer.SlayerFormat;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicInteger;

public class MagmaBossMob extends CrimsonMinibossMob {
    static final double FLEE_HEALTH = 10_000_000;
    static final int FLEE_BONUS = 100;
    private static final String ACHIEVEMENT = "skyblock.cute_little_cube";
    private static final int FIRST_SIZE = 24;
    private static final int SIZE_LOST_PER_CYCLE = 2;
    private static final int FLEE_SIZE = 14;
    private static final int SMALLEST_SIZE = 4;
    private static final double BLOCKS_PER_SIZE = 0.52;
    private static final int JUMP_INTERVAL_TICKS = 200;
    private static final int JUMP_WARNING_TICKS = 40;
    private static final int JUMP_TICKS = 30;
    private static final double JUMP_HEIGHT = 12;
    private static final int JUMPS_BEFORE_SPLIT = 3;
    private static final int FIRE_POOLS = 3;
    private static final double FIRE_POOL_RADIUS = 4;
    private static final int UNSTABLE_MAGMAS_PER_KIND = 8;
    private static final int GLARES_PER_ATTACKER = 2;
    private static final int EXTRA_GLARES = 5;
    private static final double SHARE_TO_KILL = 0.75;
    private static final int REFORM_TICKS = 60;
    private static volatile MagmaBossMob active;

    enum State { NORMAL, CENTERING, SPLIT, REFORMING, FLEEING }

    private final List<SplitMagma> magmas = new CopyOnWriteArrayList<>();
    private final List<Pos> firePools = new CopyOnWriteArrayList<>();
    private final AtomicInteger magmasKilled = new AtomicInteger();
    private volatile State state = State.NORMAL;
    private volatile MagmaSoakMeter meter = new MagmaSoakMeter();
    private volatile int bonusPercent;
    private volatile int magmasToKill = 1;
    private double cycleStartHealth = CrimsonMiniboss.MAGMA_BOSS.getHealth();
    private int cycle;
    private int jumps;
    private int stateStart;
    private int nextJump = JUMP_INTERVAL_TICKS / 2;
    private Leap leap;
    private int leapStart;
    private Vec fleeDirection = new Vec(-1, 0, -1).normalize();

    public MagmaBossMob() {
        super(CrimsonMiniboss.MAGMA_BOSS);
    }

    @Override
    public CrimsonMiniboss kind() {
        return CrimsonMiniboss.MAGMA_BOSS;
    }

    @Override
    public void onSpawn() {
        setHasPhysics(false);
        setNoGravity(true);
        resize(FIRST_SIZE);
        active = this;
    }

    @Override
    public boolean hasCollision() {
        return false;
    }

    @Override
    public void takeKnockback(float strength, double x, double z) {
    }

    @Override
    public List<TargetSelector> getTargetSelectors() {
        return List.of();
    }

    private void resize(int size) {
        editEntityMeta(MagmaCubeMeta.class, meta -> meta.setSize(size));
        setBoundingBox(size * BLOCKS_PER_SIZE, size * BLOCKS_PER_SIZE, size * BLOCKS_PER_SIZE);
    }

    private double attackDamage() {
        return kind().getDamage() * (1 + bonusPercent / 100D);
    }

    /** Until it flees, hits fill the Damage Soaked meter; the health follows it down to the next split. */
    @Override
    public synchronized boolean damage(Damage damage) {
        if (state == State.FLEEING) return super.damage(damage);
        if (state != State.NORMAL || isDead() || !(damage.getAttacker() instanceof SkyBlockPlayer player)
                || !kind().getArena().contains(getPosition())) return false;
        double soaked = meter.absorb(damage.getAmount());
        if (soaked <= 0) return false;
        getDamageTally().add(player.getUuid(), soaked);
        setHealth((float) Math.max(1, cycleStartHealth - Math.min(meter.soaked(), MagmaSoakMeter.FILL_DAMAGE)));
        setHasBeenDamaged(true);
        refreshNameTag();
        return true;
    }

    @Override
    protected void fightTick(int tick) {
        switch (state) {
            case NORMAL -> tickNormal(tick);
            case CENTERING -> tickCentering(tick);
            case SPLIT -> tickSplit(tick);
            case REFORMING -> tickReforming(tick);
            case FLEEING -> tickFleeing(tick);
        }
    }

    State state() {
        return state;
    }

    private void enter(State next, int tick) {
        state = next;
        stateStart = tick;
    }

    private void tickNormal(int tick) {
        List<SkyBlockPlayer> players = arenaPlayers();
        tickFirePools(tick);
        if (leap != null) {
            tickJump(tick, players);
            return;
        }
        if (players.isEmpty()) {
            nextJump = Math.max(nextJump, tick + JUMP_WARNING_TICKS);
            return;
        }
        shootFireballs(tick, players);
        if (tick < nextJump) return;
        firePools.clear();
        if (jumps >= JUMPS_BEFORE_SPLIT && meter.fills() > 0) {
            leap = new Leap(getPosition(), getHome(), JUMP_HEIGHT, JUMP_TICKS);
            leapStart = tick;
            enter(State.CENTERING, tick);
            return;
        }
        Pos spot = kind().getArena().clamp(players.get(ThreadLocalRandom.current().nextInt(players.size()))
                .getPosition(), 4);
        leap = new Leap(getPosition(), spot.withY(floorAt(spot, getHome().y())), JUMP_HEIGHT, JUMP_TICKS);
        leapStart = tick + JUMP_WARNING_TICKS;
    }

    private void shootFireballs(int tick, List<SkyBlockPlayer> players) {
        if (tick % 20 != 0 || players.isEmpty()) return;
        SkyBlockPlayer target = players.get(ThreadLocalRandom.current().nextInt(players.size()));
        lookAt(target);
        Pos from = getPosition().add(0, getBoundingBox().height() / 2, 0);
        MinibossProjectile.shoot(EntityType.FIREBALL, this, from, MinibossCombat.aim(from, target), 1.2,
                player -> MinibossCombat.strike(this, player, attackDamage()));
    }

    private void tickJump(int tick, List<SkyBlockPlayer> players) {
        double radius = getBoundingBox().width() / 2 + 1;
        if (tick % 4 == 0) MinibossCombat.ring(getInstance(), Particle.FLAME, leap.to(), radius, 40);
        int airborne = tick - leapStart;
        if (airborne < 0) return;
        refreshPosition(leap.at(airborne));
        if (airborne == leap.duration() / 2) launchFirePools(leap.to());
        if (airborne < leap.duration()) return;

        MinibossCombat.particles(getInstance(), Particle.EXPLOSION, leap.to(), radius / 2, 12);
        MinibossCombat.sound(getInstance(), "entity.generic.explode", leap.to(), 2f, 0.6f);
        for (SkyBlockPlayer player : players) {
            boolean beneath = player.getPosition().y() <= leap.to().y() + getBoundingBox().height();
            if (beneath && MinibossCombat.horizontalDistance(player.getPosition(), leap.to()) <= radius) {
                MinibossCombat.strikeTrue(this, player, player.getMaxHealth() + 1);
            }
        }
        leap = null;
        jumps++;
        nextJump = tick + JUMP_INTERVAL_TICKS;
    }

    /** Three pools of fire on the side of the arena opposite to where the boss lands. */
    private void launchFirePools(Pos landing) {
        Pos center = getHome();
        Vec away = center.sub(landing).asVec().withY(0);
        double base = away.lengthSquared() < 1 ? ThreadLocalRandom.current().nextDouble(Math.PI * 2)
                : Math.atan2(away.z(), away.x());
        double distance = Math.max(12, away.length());
        for (int i = 0; i < FIRE_POOLS; i++) {
            double angle = base + (i - 1) * 0.6;
            Pos spot = kind().getArena().clamp(
                    center.add(Math.cos(angle) * distance, 0, Math.sin(angle) * distance), FIRE_POOL_RADIUS);
            Pos pool = spot.withY(floorAt(spot, center.y()));
            Pos from = getPosition().add(0, getBoundingBox().height() / 2, 0);
            MinibossCombat.beam(getInstance(), Particle.FLAME, from, pool);
            firePools.add(pool);
        }
    }

    private void tickFirePools(int tick) {
        if (tick % 10 != 0) return;
        for (Pos pool : firePools) {
            MinibossCombat.particles(getInstance(), Particle.FLAME, pool.add(0, 0.2, 0), FIRE_POOL_RADIUS / 2, 40);
            for (SkyBlockPlayer player : MinibossCombat.playersNear(getInstance(), pool, FIRE_POOL_RADIUS)) {
                MinibossCombat.strike(this, player, attackDamage());
            }
        }
    }

    private void tickCentering(int tick) {
        refreshPosition(leap.at(tick - leapStart));
        if (tick - leapStart < leap.duration()) return;
        leap = null;
        split(tick);
    }

    private void split(int tick) {
        magmasKilled.set(0);
        List<SkyBlockPlayer> attackers = arenaPlayers().stream()
                .filter(player -> getDamageTally().of(player.getUuid()) > 0).toList();
        double total = getDamageTally().total();
        for (SkyBlockPlayer attacker : attackers) {
            int glares = glaresFor(getDamageTally().of(attacker.getUuid()) / total);
            for (int i = 0; i < glares; i++) magmas.add(new SplitMagma(this, SplitMagma.GLARE, attacker.getUuid()));
        }
        for (MinibossSummonMob.Stats kind : SplitMagma.UNSTABLE) {
            for (int i = 0; i < UNSTABLE_MAGMAS_PER_KIND; i++) magmas.add(new SplitMagma(this, kind, null));
        }
        magmasToKill = (int) Math.ceil(magmas.size() * SHARE_TO_KILL);
        enter(State.SPLIT, tick);
        setInvisible(true);
        resize(1);
        updateCustomName(Text.empty());

        int index = 0;
        for (SplitMagma magma : magmas) {
            double angle = Math.PI * 2 * index++ / magmas.size();
            Pos spot = kind().getArena().clamp(getHome().add(Math.cos(angle) * 18, 0, Math.sin(angle) * 18), 2);
            magma.setInstance(getInstance(), spot.withY(floorAt(spot, getHome().y())));
        }
        MinibossCombat.particles(getInstance(), Particle.EXPLOSION, getHome(), 4, 20);
    }

    /** Two Magma Glares for everyone who hit the boss, and up to five more for those who did the most damage. */
    static int glaresFor(double damageShare) {
        return GLARES_PER_ATTACKER + (int) Math.round(Math.clamp(damageShare, 0, 1) * EXTRA_GLARES);
    }

    private void magmaKilled(SplitMagma magma) {
        magmas.remove(magma);
        if (state == State.SPLIT) magmasKilled.incrementAndGet();
    }

    private void tickSplit(int tick) {
        if (magmasKilled.get() >= magmasToKill) enter(State.REFORMING, tick);
    }

    private void tickReforming(int tick) {
        int left = REFORM_TICKS - (tick - stateStart);
        for (SplitMagma magma : magmas) {
            if (left <= 1) {
                magma.despawnQuietly();
            } else {
                magma.driftTo(getHome(), left);
            }
        }
        if (left <= 1) reform(tick);
    }

    private synchronized void reform(int tick) {
        magmas.clear();
        int gained = meter.bonusPercent();
        bonusPercent += gained;
        cycleStartHealth = Math.max(MagmaSoakMeter.FILL_DAMAGE, cycleStartHealth - MagmaSoakMeter.FILL_DAMAGE);
        meter = new MagmaSoakMeter();
        cycle++;
        jumps = 0;
        nextJump = tick + JUMP_INTERVAL_TICKS / 2;
        setInvisible(false);
        for (SkyBlockPlayer player : arenaPlayers()) {
            player.sendMessage("<c>The Magma Boss reformed and now deals <l>+{}%</l> damage!", bonusPercent);
        }
        if (bonusPercent >= FLEE_BONUS) {
            setMaxHealth(FLEE_HEALTH);
            setHealth((float) FLEE_HEALTH);
            resize(FLEE_SIZE);
            enter(State.FLEEING, tick);
        } else {
            setHealth((float) cycleStartHealth);
            resize(FIRST_SIZE - SIZE_LOST_PER_CYCLE * cycle);
            enter(State.NORMAL, tick);
        }
        refreshNameTag();
    }

    private void tickFleeing(int tick) {
        List<SkyBlockPlayer> players = arenaPlayers();
        shootFireballs(tick, players);
        if (tick % 10 == 0) resize(fleeSize(healthRatio()));
        if (players.isEmpty()) return;

        SkyBlockPlayer nearest = MinibossCombat.nearest(players, getPosition());
        if (tick - stateStart > 60 && tick % 20 == 0) {
            Vec away = getPosition().sub(nearest.getPosition()).asVec().withY(0);
            if (away.lengthSquared() > 0.01) fleeDirection = away.normalize();
        }
        double speed = fleeSpeed(healthRatio());
        for (int turn = 0; turn < 8; turn++) {
            // Straight on first, then ever wider to both sides, so it slides along walls instead of getting stuck.
            double angle = Math.PI / 4 * ((turn + 1) / 2) * (turn % 2 == 0 ? 1 : -1);
            Vec direction = fleeDirection.rotateAroundY(angle);
            Pos next = getPosition().add(direction.mul(speed));
            Double floor = kind().getArena().contains(next, -3)
                    ? kind().getArena().floorBelow(getInstance(), next.x(), next.z(), next.y() + 3) : null;
            if (floor == null || Math.abs(floor - getPosition().y()) > 3) continue;
            fleeDirection = direction;
            refreshPosition(next.withY(floor).withDirection(direction));
            return;
        }
    }

    static int fleeSize(double healthRatio) {
        return SMALLEST_SIZE + (int) Math.round((FLEE_SIZE - SMALLEST_SIZE) * Math.clamp(healthRatio, 0, 1));
    }

    static double fleeSpeed(double healthRatio) {
        return 0.25 + 0.3 * (1 - Math.clamp(healthRatio, 0, 1));
    }

    @Override
    protected void reward(SkyBlockPlayer player) {
        super.reward(player);
        player.getAchievementHandler().completeAchievement(ACHIEVEMENT);
    }

    @Override
    protected void cleanup() {
        super.cleanup();
        firePools.clear();
        if (active == this) active = null;
    }

    @Override
    protected Text healthDisplay() {
        if (state == State.FLEEING) return super.healthDisplay();
        int filled = (int) Math.ceil(healthRatio() * MagmaSoakMeter.BAR_LENGTH);
        return Text.of(MagmaSoakMeter.bar("<c>", "<7>", filled, "█"));
    }

    /** The boss' lines on the sidebar of players in the Magma Chamber. Returns whether there are any. */
    public static boolean appendSidebar(SkyBlockPlayer player, TextBody.Section section) {
        MagmaBossMob boss = active;
        SkyBlockRegion region = player.getRegion();
        if (boss == null || region == null || region.getType() != RegionType.MAGMA_CHAMBER) return false;
        section.line(Text.literal(" "));
        switch (boss.state) {
            case NORMAL, CENTERING -> {
                section.line(boss.bonusLine());
                section.line(Text.of("<7>Damage Soaked:"));
                section.line(Text.of(boss.meter.bar()));
            }
            case SPLIT -> {
                section.line(boss.bonusLine());
                section.line(Text.of("<6>Kill the Magmas:"));
                section.line(Text.of(MagmaSoakMeter.bar("<a>", "<7>",
                        boss.magmasKilled.get() * MagmaSoakMeter.BAR_LENGTH / boss.magmasToKill, "▎")));
            }
            case REFORMING -> section.line(Text.of("<c>The boss is reforming!"));
            case FLEEING -> {
                section.line(Text.of("<7>Boss Health:"));
                section.line(Text.of("<e>{}<f>/<a>{}<c>❤", SlayerFormat.health(boss.getHealth()),
                        SlayerFormat.health(FLEE_HEALTH)));
            }
        }
        return true;
    }

    private Text bonusLine() {
        String colour = bonusPercent < 50 ? "<c>" : bonusPercent < 80 ? "<6>" : "<e>";
        return Text.of("<7>Boss: " + colour + "{}%", bonusPercent);
    }

    /** What the boss splits into. Glares shoot at one player each, Unstable Magmas leap at whoever is closest. */
    static final class SplitMagma extends MinibossSummonMob {
        static final Stats GLARE = magma("Magma Glare", "MAGMA_GLARE_100", 195, 2_000_000, 2_000,
                new OtherLoot(292, 65, 214));
        static final List<Stats> UNSTABLE = List.of(
                magma("Unstable Magma", "UNSTABLE_MAGMA_40", 109, 240_000, 500, new OtherLoot(163, 36, 119)),
                magma("Unstable Magma", "UNSTABLE_MAGMA_60", 127, 400_000, 700, new OtherLoot(190, 42, 139)),
                magma("Unstable Magma", "UNSTABLE_MAGMA_80", 144, 600_000, 1_000, new OtherLoot(216, 48, 158)));
        private static final int MAX_MULTIPLIER = 14;
        private static final int HOP_TICKS = 12;
        private static final int GLARE_HOP_INTERVAL = 40;
        private static final int UNSTABLE_HOP_INTERVAL = 25;
        private static final double GLARE_HOP = 3;
        private static final double UNSTABLE_HOP = 6;
        private static final int GLARE_SHOT_INTERVAL = 60;
        private static final double CONTACT_RANGE = 1.8;

        private final MagmaBossMob magmaBoss;
        private final UUID assigned;
        private final int offset = ThreadLocalRandom.current().nextInt(40);
        private Leap hop;
        private int hopStart;
        private int nextContact;

        SplitMagma(MagmaBossMob magmaBoss, Stats stats, UUID assigned) {
            super(magmaBoss, stats);
            this.magmaBoss = magmaBoss;
            this.assigned = assigned;
        }

        private static Stats magma(String name, String mobId, int level, double health, double damage, OtherLoot loot) {
            return new Stats(name, mobId, EntityType.MAGMA_CUBE, level, health, damage, 0, loot, true,
                    List.of(MobType.CUBIC, MobType.INFERNAL));
        }

        @Override
        public void onSpawn() {
            setHasPhysics(false);
            setNoGravity(true);
            int size = stats() == GLARE ? 4 : 2 + UNSTABLE.indexOf(stats());
            editEntityMeta(MagmaCubeMeta.class, meta -> meta.setSize(size));
            setBoundingBox(size * BLOCKS_PER_SIZE, size * BLOCKS_PER_SIZE, size * BLOCKS_PER_SIZE);
        }

        @Override
        public boolean hasCollision() {
            return false;
        }

        @Override
        public void takeKnockback(float strength, double x, double z) {
        }

        /** Every Glare aiming at a player raises the damage they take from all of the magmas. */
        static int damageMultiplier(int glaresOnPlayer) {
            return Math.clamp(2L * glaresOnPlayer, 1, MAX_MULTIPLIER);
        }

        private double damageAgainst(SkyBlockPlayer player) {
            int glares = (int) magmaBoss.magmas.stream()
                    .filter(magma -> player.getUuid().equals(magma.assigned)).count();
            // A Glare's 2,000 already contains the factor for the Glare itself: (2 * n) * 1,000.
            double base = stats() == GLARE ? stats().damage() / 2 : stats().damage();
            return base * damageMultiplier(glares);
        }

        private SkyBlockPlayer target() {
            List<SkyBlockPlayer> players = magmaBoss.arenaPlayers();
            return players.stream().filter(player -> player.getUuid().equals(assigned)).findFirst()
                    .orElseGet(() -> MinibossCombat.nearest(players, getPosition()));
        }

        @Override
        protected void summonTick(int tick) {
            if (magmaBoss.state != State.SPLIT) return;
            if (hop != null) {
                refreshPosition(hop.at(tick - hopStart));
                if (tick - hopStart >= hop.duration()) hop = null;
            }
            SkyBlockPlayer target = target();
            if (target == null) return;
            if (tick >= nextContact && target.getPosition().distance(getPosition()) <= CONTACT_RANGE) {
                nextContact = tick + 20;
                MinibossCombat.strike(this, target, damageAgainst(target));
            }
            boolean glare = stats() == GLARE;
            if (glare && (tick + offset) % GLARE_SHOT_INTERVAL == 0) {
                Pos from = getPosition().add(0, 1, 0);
                MinibossProjectile.shoot(EntityType.SMALL_FIREBALL, this, from, MinibossCombat.aim(from, target), 0.8,
                        player -> MinibossCombat.strike(this, player, damageAgainst(player)));
            }
            if (hop == null && (tick + offset) % (glare ? GLARE_HOP_INTERVAL : UNSTABLE_HOP_INTERVAL) == 0) {
                hopTowards(target, glare ? GLARE_HOP : UNSTABLE_HOP, tick);
            }
        }

        private void hopTowards(SkyBlockPlayer target, double reach, int tick) {
            Vec path = target.getPosition().sub(getPosition()).asVec().withY(0);
            double length = path.length();
            if (length < 0.5) return;
            Pos landing = getPosition().add(path.mul(Math.min(1, reach / length)));
            hop = new Leap(getPosition(), landing.withY(magmaBoss.floorAt(landing, getPosition().y())), 2, HOP_TICKS);
            hopStart = tick;
            lookAt(target);
        }

        private void driftTo(Pos center, int ticksLeft) {
            hop = null;
            refreshPosition(getPosition().add(center.sub(getPosition()).asVec().mul(1D / ticksLeft)));
        }

        @Override
        public void kill() {
            super.kill();
            magmaBoss.magmaKilled(this);
        }
    }
}
