package net.swofty.type.dungeon.run;

import net.minestom.server.entity.EntityType;
import net.minestom.server.entity.attribute.Attribute;
import net.swofty.dungeons.catacombs.mob.CatacombsMobStats;
import net.swofty.dungeons.catacombs.mob.CatacombsMobStats.Stats;
import net.swofty.type.dungeon.entity.CatacombsHumanMob;
import net.swofty.type.dungeon.user.DungeonPlayer;

import java.util.List;

/** The Bonzo in the Watcher's collection: hits, throws a balloon now and then, and nothing but balloons below half health. */
final class WatcherBonzo extends CatacombsHumanMob {
    private static final double BALLOON_RANGE = 16;
    private static final int BALLOON_TICKS = 100;

    private final Stats stats;
    private int ticks;

    WatcherBonzo(CatacombsGame game, Runnable onDeath) {
        Stats stats = CatacombsMobStats.watcherBonzo(game.getFloor().mode());
        this.stats = stats;
        super(game, stats, stats.displayName(), Behaviour.MELEE, onDeath);
    }

    @Override
    public void aiTick(long time) {
        super.aiTick(time);
        if (isFrozen() || isDead()) return;
        ticks++;
        if (getHealth() < getAttributeValue(Attribute.MAX_HEALTH) / 2) {
            if (ticks % BonzoFight.BARRAGE_VOLLEY_TICKS == 0) BonzoFight.throwBalloons(this, stats.damage());
        } else if (ticks % BALLOON_TICKS == 0) {
            List<DungeonPlayer> targets = targetsWithin(BALLOON_RANGE);
            if (!targets.isEmpty()) BossFight.shoot(this, EntityType.EGG, BossFight.aim(this, targets.getFirst()), stats.damage());
        }
    }
}
