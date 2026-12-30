package net.swofty.type.dungeon.run;

import net.minestom.server.coordinate.Vec;
import net.minestom.server.entity.EntityType;
import net.minestom.server.entity.damage.Damage;
import net.swofty.dungeons.catacombs.boss.state.BossFightEvent;
import net.swofty.dungeons.catacombs.mob.CatacombsMobStats;
import net.swofty.type.dungeon.entity.CatacombsHumanMob;
import net.swofty.type.dungeon.entity.CatacombsMob;
import net.swofty.type.dungeon.world.CatacombsWorld;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/** Floor I boss. Bonzo fakes his first death, returns to full health and swaps skulls for balloons. */
final class BonzoFight extends BossFight {
    private static final int LINE_TICKS = 40;
    private static final int SHOT_TICKS = 40;
    private static final int SUMMON_TICKS = 200;
    private static final int SUMMON_COUNT = 2;
    private static final int MAX_UNDEAD = 6;
    private static final int CHATTER_TICKS = 160;
    private static final int BARRAGE_TICKS = 300;
    private static final int BARRAGE_DURATION = 60;
    static final int BARRAGE_VOLLEY_TICKS = 10;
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

    private final CatacombsMobStats.BonzoStats stats;
    private final Bonzo bonzo;
    private final AtomicInteger undeadAlive = new AtomicInteger();
    private final List<CatacombsMob> undead = new ArrayList<>();
    private volatile Stage stage = Stage.INTRO;

    BonzoFight(CatacombsGame game) {
        super(game);
        this.stats = CatacombsMobStats.bonzo(game.getFloor().mode());
        bonzo = new Bonzo();
        bonzo.setInvulnerable(true);
        bonzo.setInstance(game.instance(), CatacombsWorld.ARENA_CENTER);
    }

    @Override
    protected void tickStage() {
        switch (stage) {
            case INTRO -> {
                if (speak(INTRO, LINE_TICKS)) enter(Stage.SHOWTIME);
            }
            case SHOWTIME -> {
                if (ticks == 0) bonzo.setInvulnerable(false);
                if (ticks % SUMMON_TICKS == 0) summon();
                if (ticks % SHOT_TICKS == SHOT_TICKS - 1) shootNearest(bonzo, EntityType.WITHER_SKULL, stats.projectileDamage());
                if (ticks % CHATTER_TICKS == CHATTER_TICKS - 1) say(random(SHOWTIME_CHATTER));
            }
            case FAKE_DEATH -> {
                if (speak(FAKE_DEATH, LINE_TICKS)) {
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
                if (speak(DEFEAT, LINE_TICKS)) {
                    controller.accept(BossFightEvent.FORCE_COMPLETE, 0);
                    game.onBossDefeated();
                }
            }
        }
    }

    private void tickFinale() {
        int inCycle = ticks % BARRAGE_TICKS;
        if (inCycle < BARRAGE_TICKS - BARRAGE_DURATION) {
            if (inCycle % SHOT_TICKS == SHOT_TICKS - 1) shootNearest(bonzo, EntityType.EGG, stats.projectileDamage());
            return;
        }
        if (inCycle == BARRAGE_TICKS - BARRAGE_DURATION) {
            say(random(BARRAGE_CHATTER));
            bonzo.teleport(CatacombsWorld.ARENA_CENTER);
        }
        if (inCycle % BARRAGE_VOLLEY_TICKS != 0) return;
        throwBalloons(bonzo, stats.projectileDamage());
    }

    /** One volley of the barrage, in all directions. */
    static void throwBalloons(CatacombsMob thrower, double damage) {
        double offset = thrower.getGame().random().nextDouble() * Math.PI;
        for (int index = 0; index < BARRAGE_BALLOONS; index++) {
            double angle = offset + 2 * Math.PI * index / BARRAGE_BALLOONS;
            shoot(thrower, EntityType.EGG, new Vec(Math.cos(angle), 0, Math.sin(angle)), damage);
        }
    }

    private void enter(Stage next) {
        stage = next;
        restartTicks();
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

    private final class Bonzo extends CatacombsHumanMob {
        private Bonzo() {
            super(BonzoFight.this.game, BonzoFight.this.stats.boss(), "Bonzo", Behaviour.MELEE, () -> {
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
