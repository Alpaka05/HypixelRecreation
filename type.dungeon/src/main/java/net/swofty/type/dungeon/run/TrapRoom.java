package net.swofty.type.dungeon.run;

import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import net.minestom.server.coordinate.Point;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.coordinate.Vec;
import net.minestom.server.entity.damage.Damage;
import net.minestom.server.entity.damage.DamageType;
import net.minestom.server.instance.block.Block;
import net.minestom.server.network.packet.server.play.ParticlePacket;
import net.minestom.server.particle.Particle;
import net.swofty.dungeons.catacombs.generation.CatacombsFloorPlan.Door;
import net.swofty.dungeons.catacombs.generation.CatacombsFloorPlan.Room;
import net.swofty.type.dungeon.user.DungeonPlayer;
import net.swofty.type.dungeon.world.CatacombsWorld;

import java.util.List;

/**
 * A corridor of arrows, crushers and a pit from the door to a chest at the far end. The chest is one of the
 * secrets of the run, and opening it completes the room. Positions count blocks along and across the corridor.
 */
final class TrapRoom extends PuzzleRoom {
    private static final int LENGTH = 30;
    private static final int MIDDLE = 15;
    private static final int HALF_WIDTH = 2;
    private static final int WALL_HEIGHT = 15;
    private static final int CHEST = 28;

    private static final int[] ARROW_ROWS = {5, 7, 9};
    private static final int ARROW_TICKS = 40;
    private static final int[] CRUSHERS = {13, 17};
    private static final int CRUSHER_HEIGHT = 4;
    private static final int CRUSHER_TICKS = 60;
    private static final int CRUSHER_DOWN_TICKS = 20;
    private static final int PIT_START = 21;
    private static final int PIT_STONE = 23;
    private static final int PIT_END = 25;

    private static final double DAMAGE_SHARE = 0.1;
    private static final long ABILITY_LOCK_MS = 250;

    private final int doorX;
    private final int doorZ;
    private int ticks;

    /** @param door the only door, leading out of this room */
    TrapRoom(CatacombsGame game, Room room, Door door) {
        super(game, room);
        doorX = door.to().x() - door.from().x();
        doorZ = door.to().y() - door.from().y();
    }

    Pos chest() {
        return along(CHEST, 1, MIDDLE);
    }

    Pos start() {
        return along(2, 1, MIDDLE).add(0.5, 0, 0.5);
    }

    Pos along(int along, int y, int across) {
        if (doorX != 0) return at(doorX > 0 ? LENGTH - along : along, y, across);
        return at(across, y, doorZ > 0 ? LENGTH - along : along);
    }

    private int distanceFromDoor(Point position) {
        Pos corner = at(0, 0, 0);
        int local = doorX != 0 ? position.blockX() - corner.blockX() : position.blockZ() - corner.blockZ();
        return doorX > 0 || doorZ > 0 ? LENGTH - local : local;
    }

    @Override
    void build() {
        for (int along = 1; along < LENGTH; along++) {
            for (int y = 1; y <= WALL_HEIGHT; y++) {
                game.instance().setBlock(along(along, y, MIDDLE - HALF_WIDTH - 1), Block.STONE_BRICKS);
                game.instance().setBlock(along(along, y, MIDDLE + HALF_WIDTH + 1), Block.STONE_BRICKS);
            }
        }
        for (int row : ARROW_ROWS) {
            game.instance().setBlock(along(row, 2, MIDDLE - HALF_WIDTH - 1), Block.DISPENSER);
            game.instance().setBlock(along(row, 2, MIDDLE + HALF_WIDTH + 1), Block.DISPENSER);
        }
        for (int crusher : CRUSHERS) fill(crusher, crusher + 1, CRUSHER_HEIGHT, Block.IRON_BLOCK);
        fill(PIT_START, PIT_END, 0, Block.AIR);
        for (int across = MIDDLE - 1; across <= MIDDLE + 1; across++) {
            game.instance().setBlock(along(PIT_STONE, 0, across), Block.STONE_BRICKS);
        }
        game.instance().setBlock(chest(), Block.CHEST);
    }

    private void fill(int from, int to, int y, Block block) {
        for (int along = from; along <= to; along++) {
            for (int across = MIDDLE - HALF_WIDTH; across <= MIDDLE + HALF_WIDTH; across++) {
                game.instance().setBlock(along(along, y, across), block);
            }
        }
    }

    /** The traps rest while nobody is inside. */
    @Override
    void tick() {
        List<DungeonPlayer> inside = game.livingPlayers().stream()
                .filter(player -> game.getWorld().roomAt(player.getPosition()) == room).toList();
        if (inside.isEmpty()) return;
        inside.forEach(player -> player.getAbilityHandler().disableAbilities(ABILITY_LOCK_MS));

        for (int index = 0; index < ARROW_ROWS.length; index++) {
            if ((ticks + index * ARROW_TICKS / ARROW_ROWS.length) % ARROW_TICKS == ARROW_TICKS - 1) fireArrows(ARROW_ROWS[index], inside);
        }
        for (int index = 0; index < CRUSHERS.length; index++) {
            int inCycle = (ticks + index * CRUSHER_TICKS / CRUSHERS.length) % CRUSHER_TICKS;
            if (inCycle == CRUSHER_TICKS - CRUSHER_DOWN_TICKS) crush(CRUSHERS[index], inside);
            else if (inCycle == 0) moveCrusher(CRUSHERS[index], Block.AIR);
        }
        for (DungeonPlayer player : inside) {
            if (player.getPosition().y() < CatacombsWorld.FLOOR_Y - 1) sendBack(player);
        }
        ticks++;
    }

    private void fireArrows(int row, List<DungeonPlayer> inside) {
        Pos from = along(row, 2, MIDDLE - HALF_WIDTH).add(0.5, 0.5, 0.5);
        Vec path = along(row, 2, MIDDLE + HALF_WIDTH).add(0.5, 0.5, 0.5).sub(from).asVec();
        for (double step = 0; step <= 1; step += 0.1) {
            game.instance().sendGroupedPacket(new ParticlePacket(Particle.CRIT, from.add(path.mul(step)), Vec.ZERO, 0, 1));
        }
        game.instance().playSound(Sound.sound(Key.key("entity.arrow.shoot"), Sound.Source.BLOCK, 1F, 1F), from);
        inside.stream().filter(player -> distanceFromDoor(player.getPosition()) == row).forEach(TrapRoom::hurt);
    }

    private void crush(int crusher, List<DungeonPlayer> inside) {
        for (DungeonPlayer player : inside) {
            int distance = distanceFromDoor(player.getPosition());
            if (distance == crusher || distance == crusher + 1) sendBack(player);
        }
        moveCrusher(crusher, Block.IRON_BLOCK);
        game.instance().playSound(Sound.sound(Key.key("block.anvil.land"), Sound.Source.BLOCK, 0.5F, 0.6F), along(crusher, 1, MIDDLE));
    }

    private void moveCrusher(int crusher, Block block) {
        for (int y = 1; y < CRUSHER_HEIGHT; y++) fill(crusher, crusher + 1, y, block);
    }

    private void sendBack(DungeonPlayer player) {
        player.teleport(start());
        hurt(player);
    }

    private static void hurt(DungeonPlayer player) {
        player.damage(new Damage(DamageType.GENERIC, null, null, null,
                (float) player.reduceTrueDamage(player.getMaxHealth() * DAMAGE_SHARE)));
    }
}
