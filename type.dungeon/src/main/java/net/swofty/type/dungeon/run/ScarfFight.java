package net.swofty.type.dungeon.run;

import lombok.RequiredArgsConstructor;
import net.minestom.server.coordinate.Point;
import net.minestom.server.coordinate.Vec;
import net.minestom.server.entity.EntityPose;
import net.minestom.server.entity.EntityType;
import net.minestom.server.entity.attribute.Attribute;
import net.minestom.server.entity.damage.Damage;
import net.minestom.server.entity.damage.EntityDamage;
import net.minestom.server.instance.block.Block;
import net.swofty.dungeons.catacombs.CatacombsMode;
import net.swofty.dungeons.catacombs.boss.state.BossFightEvent;
import net.swofty.dungeons.catacombs.mob.CatacombsMobStats;
import net.swofty.type.dungeon.entity.CatacombsHumanMob;
import net.swofty.type.dungeon.entity.CatacombsMob;
import net.swofty.type.dungeon.user.DungeonPlayer;
import net.swofty.type.dungeon.world.CatacombsWorld;
import net.swofty.type.skyblockgeneric.event.actions.player.mobdamage.PlayerActionDamagedAttacked;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;

/**
 * Floor II boss. Scarf watches untouchable until his undead students are beaten, then raises them again and
 * joins in. In Master Mode there are two of each, and he stays untouchable until both Priests are dead.
 */
final class ScarfFight extends BossFight {
    private static final int LINE_TICKS = 84;
    private static final int RISE_TICKS = 70;
    private static final int DANCE_TICKS = 126;
    private static final int DEFEAT_LINE_TICKS = 40;
    private static final int CHATTER_TICKS = 160;

    private static final int HEAL_TICKS = 100;
    private static final double HEAL_SHARE = 0.05;
    private static final double HEAL_RANGE = 12;
    private static final int CHARGE_TICKS = 160;
    private static final int CHARGE_DURATION = 20;
    private static final int BOLT_TICKS = 50;
    private static final int VOLLEY_TICKS = 100;
    private static final int VOLLEY_ARROWS = 5;
    private static final int MAGE_PATCH_TICKS = 120;

    private static final int ATTACK_CYCLE_TICKS = 300;
    private static final int BLIZZARD_AT = 110;
    private static final int BARRAGE_AT = 240;
    private static final int BARRAGE_VOLLEY_TICKS = 10;
    private static final int BARRAGE_SKULLS = 3;
    private static final double BARRAGE_SPREAD = 0.35;

    private static final Block MAGE_PATCH = Block.MAGMA_BLOCK;
    private static final Block BLIZZARD_PATCH = Block.SOUL_SAND;
    private static final int PATCH_DURATION = 80;
    private static final int PATCH_DAMAGE_TICKS = 20;
    private static final double PATCH_DAMAGE_SHARE = 0.1;

    private static final List<String> INTRO = List.of("This is where the journey ends for you, Adventurers.",
            "The last few who tried fighting me are now in those Crypts.",
            "If you can beat my Undeads, I'll personally grant you the privilege to replace them.",
            "ARISE, MY CREATIONS!");
    private static final List<String> SECOND_PHASE = List.of("Those toys are not strong enough I see.",
            "Don't get too excited though.", "Did you forget? I was taught by the best! Let's dance.");
    private static final List<String> DEFEAT = List.of("Whatever...", "You'll never beat my teacher..",
            "His technique.. is too advanced..");
    private static final List<String> CHATTER = List.of("Back off!", "You'd make a great Undead minion!",
            "I can't believe Bonzo lost to someone so weak!");
    private static final List<String> BARRAGE_CHATTER = List.of("I'll send you to the Wither Realm!",
            "Just who do you think I am!", "Soon I'll be shooting your skull!", "Necro no Jutsu!", "Yare yare daze...",
            "I'm going to be the Wither King!", "Wither Ultra!");
    private static final List<String> STUDENT_DEFEATED = List.of("I'll make you take the %s's place!",
            "Oh, you killed my %s? No problem.", "Darn! My %s!", "RIP %s. F", "I expected better from you, %s.");

    private enum Stage { INTRO, STUDENTS, REVIVE, DANCE, DEFEATED }

    @RequiredArgsConstructor
    private enum Role {
        WARRIOR("Warrior", 16, 7, CatacombsMob.Behaviour.MELEE),
        PRIEST("Priest", -16, 7, CatacombsMob.Behaviour.MELEE),
        MAGE("Mage", 16, -7, CatacombsMob.Behaviour.PASSIVE),
        ARCHER("Archer", -16, -7, CatacombsMob.Behaviour.BOW);

        private final String displayName;
        private final int x;
        private final int z;
        private final CatacombsMob.Behaviour behaviour;
    }

    private record Patch(List<Point> blocks, int expiresAt) {
    }

    private final CatacombsMobStats.ScarfStats stats;
    private final boolean master;
    private final Scarf scarf;
    private final List<Student> students = new ArrayList<>();
    private final List<Patch> patches = new ArrayList<>();
    private volatile Stage stage = Stage.INTRO;
    private boolean boasted;

    ScarfFight(CatacombsGame game) {
        super(game);
        this.master = game.getFloor().mode() == CatacombsMode.MASTER;
        this.stats = CatacombsMobStats.scarf(game.getFloor().mode());
        scarf = new Scarf();
        scarf.setInvulnerable(true);
        scarf.setInstance(game.instance(), CatacombsWorld.ARENA_CENTER);
    }

    @Override
    protected void tickStage() {
        switch (stage) {
            case INTRO -> {
                speak(INTRO, LINE_TICKS);
                if (ticks == (INTRO.size() - 1) * LINE_TICKS + RISE_TICKS) {
                    for (Role role : Role.values()) raise(role);
                    enter(Stage.STUDENTS);
                }
            }
            case STUDENTS -> {
                if (ticks == 0) say("This should be interesting.");
                tickStudents();
                if (standing().findAny().isEmpty()) enter(Stage.REVIVE);
            }
            case REVIVE -> {
                if (ticks == 0) clearPatches();
                speak(SECOND_PHASE, LINE_TICKS);
                if (ticks == LINE_TICKS + DANCE_TICKS) {
                    controller.accept(BossFightEvent.FORCE_COMPLETE, 0);
                    enter(Stage.DANCE);
                    students.forEach(Student::standUp);
                }
            }
            case DANCE -> {
                tickStudents();
                tickScarf();
            }
            case DEFEATED -> {
                if (ticks == 0) clearPatches();
                if (speak(DEFEAT, DEFEAT_LINE_TICKS)) {
                    controller.accept(BossFightEvent.FORCE_COMPLETE, 0);
                    game.onBossDefeated();
                }
            }
        }
    }

    private void enter(Stage next) {
        stage = next;
        restartTicks();
    }

    private void raise(Role role) {
        for (int index = 0; index < (master ? 2 : 1); index++) {
            Student student = new Student(role);
            students.add(student);
            student.setInstance(game.instance(), CatacombsWorld.ARENA_CENTER.add(role.x, 0, role.z - 3 * index * Math.signum(role.z)));
        }
    }

    private Stream<Student> standing() {
        return students.stream().filter(Student::isStanding);
    }

    private Stream<Student> standing(Role role) {
        return standing().filter(student -> student.role == role);
    }

    // ------------------------------------------------------------------ students

    private void tickStudents() {
        if (ticks % HEAL_TICKS == HEAL_TICKS - 1) standing(Role.PRIEST).forEach(this::healAround);
        if (ticks % CHARGE_TICKS == CHARGE_TICKS - 1) callWarriors();
        standing(Role.WARRIOR).forEach(this::tickCharge);
        if (ticks % BOLT_TICKS == BOLT_TICKS - 1) {
            standing(Role.MAGE).forEach(mage -> shootNearest(mage, EntityType.SMALL_FIREBALL, stats.mage().damage()));
        }
        if (ticks % MAGE_PATCH_TICKS == PATCH_DAMAGE_TICKS / 2) {
            standing(Role.MAGE).forEach(mage -> nearest(mage).ifPresent(target -> placePatch(target.getPosition(), MAGE_PATCH)));
        }
        if (ticks % VOLLEY_TICKS == VOLLEY_TICKS - 1) standing(Role.ARCHER).forEach(this::shootVolley);
        tickPatches();
    }

    private Optional<DungeonPlayer> nearest(CatacombsMob mob) {
        return fighters().stream().min(Comparator.comparingDouble(player -> player.getDistanceSquared(mob)));
    }

    private void healAround(Student priest) {
        standing().filter(student -> student.getDistanceSquared(priest) <= HEAL_RANGE * HEAL_RANGE).forEach(ScarfFight::heal);
        if (stage == Stage.DANCE && scarf.getDistanceSquared(priest) <= HEAL_RANGE * HEAL_RANGE) heal(scarf);
    }

    private static void heal(CatacombsMob mob) {
        if (mob.isDead()) return;
        double maximum = mob.getAttributeValue(Attribute.MAX_HEALTH);
        mob.setHealth((float) Math.min(maximum, mob.getHealth() + maximum * HEAL_SHARE));
        mob.updateCustomName(mob.buildNameTag());
    }

    /** The Warrior goes for whoever hurt the Priest the most, or else the other students. */
    private void callWarriors() {
        Stream.of(Role.PRIEST, Role.MAGE, Role.ARCHER)
                .flatMap(this::standing)
                .flatMap(student -> student.worstAttacker().stream())
                .findFirst()
                .ifPresent(target -> {
                    List<Student> warriors = standing(Role.WARRIOR).toList();
                    if (warriors.isEmpty()) return;
                    if (stage == Stage.DANCE) say("Warrior! Charge this fool!");
                    warriors.forEach(warrior -> warrior.charge(target));
                });
    }

    private void tickCharge(Student warrior) {
        DungeonPlayer target = warrior.chargeTarget;
        if (target == null) return;
        if (warrior.chargeTicks++ >= CHARGE_DURATION || !fighters().contains(target)) {
            warrior.chargeTarget = null;
        } else if (warrior.getDistanceSquared(target) < 4) {
            warrior.chargeTarget = null;
            PlayerActionDamagedAttacked.hit(warrior, target, stats.warrior().damage());
        }
    }

    private void shootVolley(Student archer) {
        nearest(archer).ifPresent(target -> {
            Vec direction = aim(archer, target);
            for (int arrow = 0; arrow < VOLLEY_ARROWS; arrow++) {
                shoot(archer, EntityType.ARROW, direction.rotateAroundY(Math.toRadians(8) * (arrow - VOLLEY_ARROWS / 2)),
                        stats.archer().damage());
            }
        });
    }

    private void onStudentBeaten(Student student) {
        say(random(STUDENT_DEFEATED).formatted(student.role.displayName));
        if (stage != Stage.DANCE) return;
        if (standing().findAny().isEmpty()) {
            say("Fine then! I'll take you myself!");
        } else if (student.role == Role.PRIEST && standing(Role.PRIEST).findAny().isEmpty()) {
            say("Where is my Priest!");
        }
    }

    // ------------------------------------------------------------------ Scarf

    private void tickScarf() {
        boolean priestAlive = standing(Role.PRIEST).findAny().isPresent();
        scarf.setInvulnerable(master && priestAlive);
        if (!boasted && priestAlive && scarf.getHealth() < stats.boss().health() / 2F) {
            boasted = true;
            say("That was nothing my Priest can't heal!");
        }
        if (ticks % CHATTER_TICKS == CHATTER_TICKS - 1) say(random(CHATTER));

        int inCycle = ticks % ATTACK_CYCLE_TICKS;
        if (inCycle == 0 && scarf.floating) scarf.land();
        if (inCycle == BLIZZARD_AT) fighters().forEach(player -> placePatch(player.getPosition(), BLIZZARD_PATCH));
        if (inCycle < BARRAGE_AT) return;
        if (inCycle == BARRAGE_AT) {
            say(random(BARRAGE_CHATTER));
            scarf.takeOff();
        }
        if (inCycle % BARRAGE_VOLLEY_TICKS != 0) return;
        for (DungeonPlayer player : fighters()) {
            Vec direction = aim(scarf, player);
            if (direction.isZero()) continue;
            for (int skull = 0; skull < BARRAGE_SKULLS; skull++) {
                shoot(scarf, EntityType.WITHER_SKULL, direction.normalize().add(spread(), spread(), spread()), stats.boss().damage());
            }
        }
    }

    private double spread() {
        return (game.random().nextDouble() - 0.5) * BARRAGE_SPREAD;
    }

    // ------------------------------------------------------------------ ground that deals True Damage

    private void placePatch(Point center, Block block) {
        List<Point> blocks = new ArrayList<>();
        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
                Point position = center.add(x, 0, z).withY(CatacombsWorld.FLOOR_Y);
                if (!game.instance().getBlock(position).compare(original(position))) continue;
                game.instance().setBlock(position, block);
                blocks.add(position);
            }
        }
        patches.add(new Patch(blocks, ticks + PATCH_DURATION));
    }

    private void tickPatches() {
        patches.removeIf(patch -> {
            if (ticks < patch.expiresAt()) return false;
            restore(patch);
            return true;
        });
        if (ticks % PATCH_DAMAGE_TICKS != 0) return;
        for (DungeonPlayer player : fighters()) {
            if (player.getPosition().y() >= CatacombsWorld.FLOOR_Y + 1.5) continue;
            Block ground = game.instance().getBlock(player.getPosition().withY(CatacombsWorld.FLOOR_Y));
            if (!ground.compare(MAGE_PATCH) && !ground.compare(BLIZZARD_PATCH)) continue;
            player.damage(new EntityDamage(scarf, (float) player.reduceTrueDamage(player.getMaxHealth() * PATCH_DAMAGE_SHARE)));
        }
    }

    private void clearPatches() {
        patches.forEach(this::restore);
        patches.clear();
    }

    private void restore(Patch patch) {
        patch.blocks().forEach(position -> game.instance().setBlock(position, original(position)));
    }

    private Block original(Point position) {
        return game.getWorld().blockAt(position.blockX(), position.blockY(), position.blockZ());
    }

    private final class Scarf extends CatacombsHumanMob {
        private boolean floating;

        private Scarf() {
            super(ScarfFight.this.game, ScarfFight.this.stats.boss(), "Scarf", Behaviour.MELEE, () -> {
                enter(Stage.DEFEATED);
                students.forEach(CatacombsMob::despawnQuietly);
            });
        }

        private void takeOff() {
            floating = true;
            getVanillaNavigator().stop();
            setNoGravity(true);
            teleport(getPosition().add(0, 1.5, 0));
        }

        private void land() {
            floating = false;
            setNoGravity(false);
        }

        @Override
        public void aiTick(long time) {
            if (stage == Stage.DANCE && !floating) super.aiTick(time);
        }
    }

    private final class Student extends CatacombsHumanMob {
        private final Role role;
        private final Map<DungeonPlayer, Double> attackers = new ConcurrentHashMap<>();
        private volatile boolean down;
        private DungeonPlayer chargeTarget;
        private int chargeTicks;

        private Student(Role role) {
            Student[] self = new Student[1];
            CatacombsMobStats.ScarfStats all = ScarfFight.this.stats;
            CatacombsMobStats.Stats own = switch (role) {
                case WARRIOR -> all.warrior();
                case PRIEST -> all.priest();
                case MAGE -> all.mage();
                case ARCHER -> all.archer();
            };
            super(ScarfFight.this.game, own, own.displayName(), role.behaviour, () -> onStudentBeaten(self[0]));
            self[0] = this;
            this.role = role;
        }

        private boolean isStanding() {
            return !down && !isDead();
        }

        private Optional<DungeonPlayer> worstAttacker() {
            return attackers.entrySet().stream().filter(entry -> fighters().contains(entry.getKey()))
                    .max(Map.Entry.comparingByValue()).map(Map.Entry::getKey);
        }

        private void charge(DungeonPlayer target) {
            chargeTarget = target;
            chargeTicks = 0;
            Vec way = target.getPosition().sub(getPosition()).asVec().withY(0);
            if (!way.isZero()) setVelocity(way.normalize().mul(24).withY(6));
        }

        /** A student beaten for the first time stays on the ground until Scarf raises them again. */
        @Override
        public synchronized boolean damage(@NotNull Damage damage) {
            boolean beaten = stage != Stage.DANCE && damage.getAmount() >= getHealth();
            if (beaten) damage.setAmount(getHealth() * 0.99F);
            float before = getHealth();
            boolean applied = super.damage(damage);
            if (applied && damage.getAttacker() instanceof DungeonPlayer player) {
                attackers.merge(player, (double) (before - getHealth()), Double::sum);
            }
            if (applied && beaten) lieDown();
            return applied;
        }

        private void lieDown() {
            down = true;
            setInvulnerable(true);
            setHealth(1);
            updateCustomName(buildNameTag());
            getVanillaNavigator().stop();
            setPose(EntityPose.SLEEPING);
            onStudentBeaten(this);
        }

        private void standUp() {
            attackers.clear();
            setHealth((float) getAttributeValue(Attribute.MAX_HEALTH));
            updateCustomName(buildNameTag());
            setPose(EntityPose.STANDING);
            setInvulnerable(false);
            down = false;
        }

        @Override
        public void aiTick(long time) {
            if (!down) super.aiTick(time);
        }
    }
}
