package net.swofty.type.dungeon.run;

import net.minestom.server.coordinate.Pos;
import net.minestom.server.coordinate.Vec;
import net.minestom.server.entity.EntityType;
import net.swofty.dungeons.catacombs.boss.state.BossFightController;
import net.swofty.type.dungeon.entity.CatacombsMob;
import net.swofty.type.dungeon.entity.DungeonProjectile;
import net.swofty.type.dungeon.user.DungeonPlayer;
import net.swofty.type.dungeon.world.CatacombsWorld;

import java.util.Comparator;
import java.util.List;

/** The boss of a floor, ticked by the run. Its mobs can be beaten on other threads, between two ticks. */
abstract class BossFight {
    protected final CatacombsGame game;
    protected final BossFightController controller;
    /** Ticks since the current stage began. */
    protected int ticks;
    private volatile boolean stageChanged;

    protected BossFight(CatacombsGame game) {
        this.game = game;
        this.controller = new BossFightController(game.getFloor().boss());
        controller.start();
    }

    static BossFight of(CatacombsGame game) {
        return switch (game.getFloor().floor()) {
            case FLOOR_ONE -> new BonzoFight(game);
            case FLOOR_TWO -> new ScarfFight(game);
            case FLOOR_THREE -> new ProfessorFight(game);
            default -> throw new IllegalStateException(game.getFloor().floor() + " has no boss fight");
        };
    }

    final void tick() {
        if (stageChanged) {
            stageChanged = false;
            ticks = 0;
        }
        tickStage();
        if (!stageChanged) ticks++;
    }

    protected abstract void tickStage();

    void onPartyWiped() {
    }

    protected final void restartTicks() {
        stageChanged = true;
    }

    /** Says one line per interval; true once the last one had its time. */
    protected final boolean speak(List<String> lines, int lineTicks) {
        if (ticks % lineTicks == 0 && ticks / lineTicks < lines.size()) say(lines.get(ticks / lineTicks));
        return ticks >= lines.size() * lineTicks;
    }

    protected final void say(String line) {
        game.broadcast("<c>[BOSS] {}<f>: {}", controller.encounter().displayName(), line);
    }

    protected final String random(List<String> lines) {
        return lines.get(game.random().nextInt(lines.size()));
    }

    protected final List<DungeonPlayer> fighters() {
        return game.livingPlayers().stream().filter(player -> CatacombsWorld.inArena(player.getPosition())).toList();
    }

    protected final void shootNearest(CatacombsMob shooter, EntityType projectile, double damage) {
        fighters().stream()
                .min(Comparator.comparingDouble(player -> player.getDistanceSquared(shooter)))
                .ifPresent(target -> shoot(shooter, projectile, aim(shooter, target), damage));
    }

    protected static Vec aim(CatacombsMob shooter, DungeonPlayer target) {
        return target.getPosition().add(0, 1, 0).sub(muzzle(shooter)).asVec();
    }

    protected static void shoot(CatacombsMob shooter, EntityType projectile, Vec direction, double damage) {
        if (direction.isZero()) return;
        Vec perTick = direction.normalize().mul(0.6);
        new DungeonProjectile(shooter, projectile, perTick, damage)
                .setInstance(shooter.getGame().instance(), muzzle(shooter).add(perTick));
    }

    private static Pos muzzle(CatacombsMob shooter) {
        return shooter.getPosition().add(0, 1.6, 0);
    }
}
