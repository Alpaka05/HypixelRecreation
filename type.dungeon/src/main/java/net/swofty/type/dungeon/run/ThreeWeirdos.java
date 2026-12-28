package net.swofty.type.dungeon.run;

import net.minestom.server.coordinate.Point;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.instance.block.Block;
import net.swofty.dungeons.catacombs.generation.CatacombsFloorPlan.Room;
import net.swofty.dungeons.catacombs.puzzle.PuzzleState;
import net.swofty.type.dungeon.npcs.NPCWeirdo;
import net.swofty.type.dungeon.user.DungeonPlayer;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Three speakers with a chest each. One line in every trio gives the right chest away. */
final class ThreeWeirdos extends PuzzleRoom {
    private static final List<String> NAMES = List.of("Ardis", "Baxter", "Benson", "Carver", "Elmo", "Eveleth", "Hope",
            "Hugo", "Lino", "Luverne", "Madelia", "Marshall", "Melrose", "Montgomery", "Morris", "Ramsey", "Rose",
            "Victoria", "Virginia", "Willmar", "Winona");
    /** Lines only the owner of the right chest says. {@code %s} is one of the other two. */
    private static final List<String> RIGHT = List.of(
            "The reward is not in my chest!",
            "At least one of them is lying, and the reward is not in %s's chest.",
            "My chest doesn't have the reward. We are all telling the truth.",
            "My chest has the reward and I'm telling the truth!",
            "The reward isn't in any of our chests.",
            "Both of them are telling the truth. Also, %s has the reward in their chest.");
    private static final List<String> WRONG = List.of(
            "One of us is telling the truth!",
            "They are both telling the truth. The reward isn't in %s's chest.",
            "We are all telling the truth!",
            "%s is telling the truth and the reward is in his chest.",
            "My chest doesn't have the reward. At least one of the others is telling the truth!",
            "One of the others is lying.",
            "They are both telling the truth, the reward is in %s's chest.",
            "They are both lying, the reward is in my chest!",
            "The reward is in my chest.",
            "The reward is not in my chest. They are both lying.",
            "%s is telling the truth.",
            "My chest has the reward.");
    private static final int[] COLUMNS = {10, 15, 20};
    private static final int NPC_Z = 15;
    private static final int CHEST_Z = 13;

    private final List<NPCWeirdo> speakers = new ArrayList<>();
    private int rightChest;

    ThreeWeirdos(CatacombsGame game, Room room) {
        super(game, room);
    }

    @Override
    void build() {
        List<String> names = new ArrayList<>(NAMES);
        List<String> wrong = new ArrayList<>(WRONG);
        Collections.shuffle(names, game.random());
        Collections.shuffle(wrong, game.random());
        rightChest = game.random().nextInt(3);
        for (int index = 0; index < 3; index++) {
            String line = index == rightChest ? RIGHT.get(game.random().nextInt(RIGHT.size())) : wrong.get(index);
            int other = (index + 1 + game.random().nextInt(2)) % 3;
            Pos position = at(COLUMNS[index], 1, NPC_Z).add(0.5, 0, 0.5).withYaw(180);
            NPCWeirdo speaker = new NPCWeirdo(game, names.get(index), line.replace("%s", names.get(other)), position);
            speaker.register();
            speakers.add(speaker);
            set(COLUMNS[index], 1, CHEST_Z, Block.CHEST);
        }
    }

    @Override
    boolean onBlockClick(DungeonPlayer player, Point position) {
        for (int index = 0; index < 3; index++) {
            if (!at(COLUMNS[index], 1, CHEST_Z).sameBlock(position)) continue;
            if (finished()) return true;
            game.openChest(at(COLUMNS[index], 1, CHEST_Z));
            String speaker = speakers.get(index).weirdoName();
            if (act("select", index == rightChest ? "correct_chest" : "wrong_chest") == PuzzleState.SOLVED) {
                game.broadcast("<a><l>PUZZLE SOLVED!</l> {} <e>wasn't fooled by <c>{}<e>! <4>G<c>o<6>o<e>d<a> <2>j<b>o<3>b<5>!",
                        player.getFullDisplayName(), speaker);
                game.completeRoom(room);
                game.grantPuzzleBlessing(player);
            } else {
                game.broadcast("<c><l>PUZZLE FAIL!</l> {} <e>was fooled by <c>{}<e>! <4>Y<c>i<6>k<e>e<a>s<2>!",
                        player.getFullDisplayName(), speaker);
                game.failPuzzle(room);
            }
            return true;
        }
        return false;
    }

    @Override
    void dispose() {
        speakers.forEach(NPCWeirdo::unregister);
    }
}
