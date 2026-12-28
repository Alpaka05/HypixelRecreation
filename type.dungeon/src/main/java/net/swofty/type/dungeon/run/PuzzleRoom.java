package net.swofty.type.dungeon.run;

import lombok.RequiredArgsConstructor;
import net.minestom.server.coordinate.Point;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.instance.block.Block;
import net.swofty.dungeons.catacombs.CatacombsAPI;
import net.swofty.dungeons.catacombs.generation.CatacombsFloorPlan.Room;
import net.swofty.dungeons.catacombs.puzzle.PuzzleAction;
import net.swofty.dungeons.catacombs.puzzle.PuzzleController;
import net.swofty.dungeons.catacombs.puzzle.PuzzleState;
import net.swofty.type.dungeon.user.DungeonPlayer;
import net.swofty.type.dungeon.world.CatacombsWorld;

/** Puts a {@link PuzzleController} into the world. All calls come from the run and hold its lock. */
@RequiredArgsConstructor
abstract class PuzzleRoom {
    protected final CatacombsGame game;
    protected final Room room;
    private PuzzleController controller;

    protected final PuzzleController controller() {
        if (controller == null) controller = CatacombsAPI.puzzle(room.puzzle());
        return controller;
    }

    abstract void build();

    void tick() {
    }

    boolean onBlockClick(DungeonPlayer player, Point position) {
        return false;
    }

    void onArrowHit(DungeonPlayer player, Point position) {
    }

    void dispose() {
    }

    protected final Pos at(int x, int y, int z) {
        return CatacombsWorld.inCell(room.cells().getFirst(), x, CatacombsWorld.FLOOR_Y + y, z);
    }

    protected final void set(int x, int y, int z, Block block) {
        game.instance().setBlock(at(x, y, z), block);
    }

    /** Reports a player action to the puzzle and returns the state it led to. */
    protected final PuzzleState act(String type, String value) {
        controller().accept(PuzzleAction.of(type, value));
        return controller().state();
    }

    protected final boolean finished() {
        PuzzleState state = controller().state();
        return state == PuzzleState.SOLVED || state == PuzzleState.FAILED;
    }
}
