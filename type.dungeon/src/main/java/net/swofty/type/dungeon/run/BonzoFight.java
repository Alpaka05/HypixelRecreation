package net.swofty.type.dungeon.run;

import net.minestom.server.coordinate.Pos;
import net.minestom.server.coordinate.Vec;
import net.minestom.server.entity.EntityType;
import net.minestom.server.entity.damage.Damage;
import net.swofty.dungeons.catacombs.boss.state.BossFightController;
import net.swofty.dungeons.catacombs.boss.state.BossFightEvent;
import net.swofty.dungeons.catacombs.mob.CatacombsMobStats;
import net.swofty.type.dungeon.entity.CatacombsHumanMob;
import net.swofty.type.dungeon.entity.CatacombsMob;
import net.swofty.type.dungeon.entity.DungeonProjectile;
import net.swofty.type.dungeon.user.DungeonPlayer;
import net.swofty.type.dungeon.world.CatacombsWorld;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/** Floor I boss. Bonzo fakes his first death, returns to full health and swaps skulls for balloons. */
final class BonzoFight {
    private static final int LINE_TICKS = 40;
    private static final int SHOT_TICKS = 40;
    private static final int SUMMON_TICKS = 200;
    private static final int SUMMON_COUNT = 2;
    private static final int MAX_UNDEAD = 6;
    private static final int CHATTER_TICKS = 160;
    private static final int BARRAGE_TICKS = 300;
    private static final int BARRAGE_DURATION = 60;
    private static final int BARRAGE_VOLLEY_TICKS = 10;
    private static final int BARRAGE_BALLOONS = 16;

    private static final List<String> INTRO = List.of("Gratz for making it this far, but I'm basically unbeatable.",
            "I don't even need to fight, this is the life!", "I can summon lots of undead! Check this out.");
    private static final List<String> FAKE_DEATH = List.of("Oh I'm dead!", "Sike!");
    private static final List<String> DEFEAT = List.of("Alright, maybe I'm just weak after all..",
            "But my masters are a lot stronger..", "Just you wait...");
    private static final List<String> SHOWTIME_CHATTER = List.of("Stop.", "You're not funny.", "Wait..", "Cringe.",
            "Give me 1 sec..", "Lame.", "Leave me alone!", "Fight my Undeads instead.", "Why are you running?",
            "Cheater!", "Hacker!", "Not fair!", "OUCH!");
    private static final List<String> BARRAGE_CHATTER = List.of("All I have are positive thoughts.",
            "Do you want a balloon?", "Run, run, run, RUN!", "Weeeeeeeee");
    private static final List<String> SECOND_PHASE = List.of("Hoho, looks like you killed me!", "You fools!",
            "You fell victim to one of the classic blunders!", "Check mate.",
            "I can revive myself and become much stronger!");

    private enum Stage { INTRO, SHOWTIME, FAKE_DEATH, FINALE, DEFEATED }

    private final CatacombsGame game;
    private final CatacombsMobStats.BonzoStats stats;
    private final BossFightController controller;
    private final Bonzo bonzo;
    private final AtomicInteger undeadAlive = new AtomicInteger();
    private final List<CatacombsMob> undead = new ArrayList<>();
    private volatile Stage stage = Stage.INTRO;
    private int ticks;
    private volatile boolean stageChanged;

    BonzoFight(CatacombsGame game) {
        this.game = game;
        this.stats = CatacombsMobStats.bonzo(game.getFloor().mode());
        this.controller = new BossFightController(game.getFloor().boss());
        controller.start();
        bonzo = new Bonzo();
        bonzo.setInvulnerable(true);
        bonzo.setInstance(game.instance(), CatacombsWorld.ARENA_CENTER);
    }

    void tick() {
        if (stageChanged) {
            stageChanged = false;
            ticks = 0;
        }
        switch (stage) {
            case INTRO -> {
                if (speak(INTRO)) enter(Stage.SHOWTIME);
            }
            case SHOWTIME -> {
                if (ticks == 0) bonzo.setInvulnerable(false);
                if (ticks % SUMMON_TICKS == 0) summon();
                if (ticks % SHOT_TICKS == SHOT_TICKS - 1) shootNearest(EntityType.WITHER_SKULL);
                if (ticks % CHATTER_TICKS == CHATTER_TICKS - 1) say(random(SHOWTIME_CHATTER));
            }
            case FAKE_DEATH -> {
                if (speak(FAKE_DEATH)) {
                    controller.accept(BossFightEvent.FORCE_COMPLETE, 0);
                    bonzo.setHealth((float) stats.boss().health());
                    bonzo.updateCustomName(bonzo.buildNameTag());
                    bonzo.setInvulnerable(false);
                    say(random(SECOND_PHASE));
                    enter(Stage.FINALE);
                }
            }
            case FINALE -> tickFinale();
            case DEFEATED -> {
                if (speak(DEFEAT)) {
                    controller.accept(BossFightEvent.FORCE_COMPLETE, 0);
                    game.onBossDefeated();
                    return;
                }
            }
        }
        if (!stageChanged) ticks++;
    }

    private void tickFinale() {
        int inCycle = ticks % BARRAGE_TICKS;
        if (inCycle < BARRAGE_TICKS - BARRAGE_DURATION) {
            if (inCycle % SHOT_TICKS == SHOT_TICKS - 1) shootNearest(EntityType.EGG);
            return;
        }
        if (inCycle == BARRAGE_TICKS - BARRAGE_DURATION) {
            say(random(BARRAGE_CHATTER));
            bonzo.teleport(CatacombsWorld.ARENA_CENTER);
        }
        if (inCycle % BARRAGE_VOLLEY_TICKS != 0) return;
        double offset = game.random().nextDouble() * Math.PI;
        for (int index = 0; index < BARRAGE_BALLOONS; index++) {
            double angle = offset + 2 * Math.PI * index / BARRAGE_BALLOONS;
            shoot(EntityType.EGG, new Vec(Math.cos(angle), 0, Math.sin(angle)));
        }
    }

    /** Says one line per interval; true once the last one had its time. */
    private boolean speak(List<String> lines) {
        if (ticks % LINE_TICKS == 0 && ticks / LINE_TICKS < lines.size()) say(lines.get(ticks / LINE_TICKS));
        return ticks >= lines.size() * LINE_TICKS;
    }

    private void enter(Stage next) {
        stage = next;
        stageChanged = true;
    }

    private void summon() {
        for (int index = 0; index < SUMMON_COUNT && undeadAlive.get() < MAX_UNDEAD; index++) {
            undeadAlive.incrementAndGet();
            CatacombsMob mob = new CatacombsMob(game, EntityType.ZOMBIE, stats.undead(), "Undead",
                    CatacombsMob.Behaviour.MELEE, undeadAlive::decrementAndGet);
            undead.add(mob);
            double angle = game.random().nextDouble() * 2 * Math.PI;
            mob.setInstance(game.instance(), CatacombsWorld.ARENA_CENTER.add(Math.cos(angle) * 6, 0, Math.sin(angle) * 6));
        }
    }

    private void shootNearest(EntityType projectile) {
        Pos from = bonzo.getPosition().add(0, 1.6, 0);
        game.livingPlayers().stream()
                .filter(player -> CatacombsWorld.inArena(player.getPosition()))
                .min(java.util.Comparator.comparingDouble(player -> player.getDistanceSquared(bonzo)))
                .map(DungeonPlayer::getPosition)
                .ifPresent(target -> shoot(projectile, target.add(0, 1, 0).sub(from).asVec()));
    }

    private void shoot(EntityType projectile, Vec direction) {
        if (direction.isZero()) return;
        Vec perTick = direction.normalize().mul(0.6);
        new DungeonProjectile(bonzo, projectile, perTick, stats.projectileDamage())
                .setInstance(game.instance(), bonzo.getPosition().add(0, 1.6, 0).add(perTick));
    }

    private String random(List<String> lines) {
        return lines.get(game.random().nextInt(lines.size()));
    }

    private void say(String line) {
        game.broadcast("<c>[BOSS] Bonzo<f>: {}", line);
    }

    private final class Bonzo extends CatacombsHumanMob {
        private Bonzo() {
            super(BonzoFight.this.game, BonzoFight.this.stats.boss(), "Bonzo", () -> {
                undead.forEach(CatacombsMob::despawnQuietly);
                enter(Stage.DEFEATED);
            });
        }

        @Override
        public synchronized boolean damage(@NotNull Damage damage) {
            if (stage == Stage.SHOWTIME && damage.getAmount() >= getHealth()) {
                setInvulnerable(true);
                enter(Stage.FAKE_DEATH);
                return false;
            }
            return super.damage(damage);
        }
    }
}
