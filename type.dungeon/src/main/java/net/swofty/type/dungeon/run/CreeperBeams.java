package net.swofty.type.dungeon.run;

import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import net.minestom.server.color.Color;
import net.minestom.server.coordinate.Point;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.coordinate.Vec;
import net.minestom.server.entity.EntityCreature;
import net.minestom.server.entity.EntityType;
import net.minestom.server.instance.block.Block;
import net.minestom.server.network.packet.server.play.ParticlePacket;
import net.minestom.server.particle.Particle;
import net.swofty.dungeons.catacombs.generation.CatacombsFloorPlan.Room;
import net.swofty.dungeons.catacombs.puzzle.PuzzleState;
import net.swofty.type.dungeon.user.DungeonPlayer;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Four pairs of sea lanterns face each other through the creeper; shooting both ends of a pair lights its beam. */
final class CreeperBeams extends PuzzleRoom {
    private static final int MIDDLE = 15;
    private static final int CREEPER_Y = 7;
    private static final List<int[]> LANTERNS = List.of(
            new int[]{0, CREEPER_Y, 15}, new int[]{15, CREEPER_Y, 0},
            new int[]{0, CREEPER_Y + 3, 6}, new int[]{6, CREEPER_Y - 2, 0});

    private final Set<Integer> hitEnds = new HashSet<>();
    private final Set<Integer> beams = new HashSet<>();
    private EntityCreature creeper;
    private boolean rewarded;
    private int ticks;

    CreeperBeams(CatacombsGame game, Room room) {
        super(game, room);
    }

    @Override
    void build() {
        for (int[] lantern : LANTERNS) {
            set(lantern[0], lantern[1], lantern[2], Block.SEA_LANTERN);
            int[] opposite = opposite(lantern);
            set(opposite[0], opposite[1], opposite[2], Block.SEA_LANTERN);
        }
        for (int y = 1; y < CREEPER_Y; y++) set(MIDDLE, y, MIDDLE, Block.IRON_BARS);
        creeper = new EntityCreature(EntityType.CREEPER);
        creeper.setInvulnerable(true);
        creeper.setNoGravity(true);
        creeper.setInstance(game.instance(), at(MIDDLE, CREEPER_Y, MIDDLE).add(0.5, 0, 0.5));
    }

    private static int[] opposite(int[] lantern) {
        return new int[]{2 * MIDDLE - lantern[0], 2 * CREEPER_Y - lantern[1], 2 * MIDDLE - lantern[2]};
    }

    @Override
    void onArrowHit(DungeonPlayer player, Point position) {
        if (finished()) return;
        for (int pair = 0; pair < LANTERNS.size(); pair++) {
            int[] lantern = LANTERNS.get(pair);
            int[] opposite = opposite(lantern);
            if (at(lantern[0], lantern[1], lantern[2]).sameBlock(position)) hitEnds.add(pair * 2);
            else if (at(opposite[0], opposite[1], opposite[2]).sameBlock(position)) hitEnds.add(pair * 2 + 1);
            else continue;

            if (!hitEnds.contains(pair * 2) || !hitEnds.contains(pair * 2 + 1) || !beams.add(pair)) return;
            game.instance().playSound(Sound.sound(Key.key("entity.experience_orb.pickup"), Sound.Source.MASTER, 1F, 1F), creeper.getPosition());
            if (act("beam", String.valueOf(pair)) == PuzzleState.SOLVED) explode();
            return;
        }
    }

    private void explode() {
        game.instance().playSound(Sound.sound(Key.key("entity.generic.explode"), Sound.Source.MASTER, 1F, 1F), creeper.getPosition());
        creeper.remove();
        for (int y = 1; y < CREEPER_Y; y++) set(MIDDLE, y, MIDDLE, Block.AIR);
        set(MIDDLE, 1, MIDDLE, Block.CHEST);
        game.completeRoom(room);
    }

    @Override
    boolean onBlockClick(DungeonPlayer player, Point position) {
        if (rewarded || !finished() || !at(MIDDLE, 1, MIDDLE).sameBlock(position)) return false;
        rewarded = true;
        game.openChest(at(MIDDLE, 1, MIDDLE));
        game.grantPuzzleBlessing(player);
        return true;
    }

    @Override
    void tick() {
        if (finished() || ++ticks % 5 != 0) return;
        for (int pair : beams) {
            int[] lantern = LANTERNS.get(pair);
            Pos from = at(lantern[0], lantern[1], lantern[2]).add(0.5, 0.5, 0.5);
            int[] end = opposite(lantern);
            Vec path = at(end[0], end[1], end[2]).add(0.5, 0.5, 0.5).sub(from).asVec();
            for (double step = 0; step <= 1; step += 0.04) {
                game.instance().sendGroupedPacket(new ParticlePacket(
                        Particle.DUST.withColor(new Color(85, 255, 255)), from.add(path.mul(step)), Vec.ZERO, 0, 1));
            }
        }
    }
}
