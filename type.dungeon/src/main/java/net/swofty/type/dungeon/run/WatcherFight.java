package net.swofty.type.dungeon.run;

import net.minestom.server.coordinate.Pos;
import net.minestom.server.entity.EntityCreature;
import net.minestom.server.entity.EntityType;
import net.swofty.commons.text.Text;
import net.swofty.dungeons.catacombs.CatacombsFloor;
import net.swofty.dungeons.catacombs.generation.CatacombsFloorPlan.Room;
import net.swofty.dungeons.catacombs.mob.CatacombsMobStats;
import net.swofty.type.dungeon.entity.CatacombsMob;
import net.swofty.type.dungeon.world.CatacombsWorld;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/** The blood room: the Watcher talks, raises undead one after another and lets the party pass once all are slain. */
final class WatcherFight {
    private static final int LINE_TICKS = 50;
    private static final int SPAWN_TICKS = 40;
    private static final List<String> ENTRANCE_INTRO = List.of(
            "Congratulations, you made it through the Entrance.",
            "I have been watching you closely...",
            "Unfortunately, for now, this is the end of the road.",
            "I sense many dead spirits eager to return to the living..",
            "I will bring some of them back. Watch this.");
    private static final List<String> FLOOR_ONE_INTRO = List.of(
            "Ah, you've finally arrived.",
            "I have been watching you closely since we last met.",
            "I don't know if you are ready for what's behind this door.",
            "So I will decide if you are strong enough.");
    private static final List<String> FLOOR_TWO_INTRO = List.of(
            "Ah, we meet again...",
            "I have done some experiments to develop new abilities for my Skulls.",
            "Let's see how you handle this!");
    private static final List<String> FLOOR_THREE_INTRO = List.of(
            "So you made it this far... interesting.",
            "You are much stronger than I was expecting.",
            "Not to worry, I recently added a very fine piece to my collection!");
    private static final List<String> SPAWN_LINES = List.of("This guy looks like a fighter.", "Go and live again!",
            "Not bad.", "You'll do.", "Go, fight!", "Hmmm... this one!", "Let's see how you can handle this.");
    private static final List<String> KILL_LINES = List.of("I'm impressed.", "That one was weak anyway.",
            "Aw, I liked that one.", "Very nice.", "Not bad.");
    private static final List<String> UNDEAD = List.of("Mr. Dead", "Revoker", "Tear", "Skull", "Walker", "Cannibal",
            "Frost", "Putrid", "Reaper", "Vader", "Flamer", "Freak", "Leech", "Mute", "Ooze", "Parasite", "Psycho");

    private final CatacombsGame game;
    private final Room room;
    private final CatacombsMobStats.FloorMobs stats;
    private final List<String> intro;
    private final AtomicInteger killed = new AtomicInteger();
    private int spawned;
    private int ticks;
    private boolean cleared;

    WatcherFight(CatacombsGame game, Room room) {
        this.game = game;
        this.room = room;
        CatacombsFloor floor = game.getFloor().floor();
        this.stats = CatacombsMobStats.floor(floor, game.getFloor().mode());
        this.intro = switch (floor) {
            case ENTRANCE -> ENTRANCE_INTRO;
            case FLOOR_ONE -> FLOOR_ONE_INTRO;
            case FLOOR_TWO -> FLOOR_TWO_INTRO;
            default -> FLOOR_THREE_INTRO;
        };

        EntityCreature watcher = new EntityCreature(EntityType.ZOMBIE);
        watcher.setInvulnerable(true);
        watcher.setNoGravity(true);
        watcher.setCustomName(Text.of("<c><l>The Watcher").asComponent());
        watcher.setCustomNameVisible(true);
        watcher.setInstance(game.instance(), CatacombsWorld.center(room).add(0, 4, 0));
    }

    void tick() {
        if (cleared) return;
        int introTicks = intro.size() * LINE_TICKS;
        if (ticks < introTicks) {
            if (ticks % LINE_TICKS == 0) say(intro.get(ticks / LINE_TICKS));
        } else if (spawned < stats.bloodMobCount()) {
            if ((ticks - introTicks) % SPAWN_TICKS == 0) spawn();
            if (spawned == stats.bloodMobCount()) say("That will be enough for now.");
        } else if (killed.get() >= spawned) {
            cleared = true;
            say("You have proven yourself. You may pass.");
            game.onBloodCleared(room);
        }
        ticks++;
    }

    private void spawn() {
        spawned++;
        if (game.random().nextInt(3) == 0) say(SPAWN_LINES.get(game.random().nextInt(SPAWN_LINES.size())));
        String name = UNDEAD.get(game.random().nextInt(UNDEAD.size()));
        Pos position = CatacombsWorld.randomFloor(room, game.random());
        new CatacombsMob(game, EntityType.ZOMBIE, stats.bloodMob(), name, CatacombsMob.Behaviour.MELEE, () -> {
            if (killed.incrementAndGet() < stats.bloodMobCount() && game.random().nextInt(3) == 0) {
                say(KILL_LINES.get(game.random().nextInt(KILL_LINES.size())));
            }
        }).setInstance(game.instance(), position);
    }

    private void say(String line) {
        game.broadcast("<c>[BOSS] The Watcher<f>: {}", line);
    }
}
