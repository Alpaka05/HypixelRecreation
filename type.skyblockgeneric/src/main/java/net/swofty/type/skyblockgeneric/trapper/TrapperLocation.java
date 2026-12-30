package net.swofty.type.skyblockgeneric.trapper;

import lombok.RequiredArgsConstructor;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.instance.Instance;
import net.swofty.commons.StringUtility;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.random.RandomGenerator;

/** Where Trevor's animals hide in the Mushroom Desert. */
@RequiredArgsConstructor
public enum TrapperLocation {
    OASIS(List.of(new Pos(141, 77, -449), new Pos(145, 78, -463), new Pos(154, 77, -440), new Pos(158, 78, -469),
            new Pos(116, 66, -447), new Pos(107, 67, -462), new Pos(126, 66, -472), new Pos(141, 68, -479))),
    MUSHROOM_GORGE(List.of(new Pos(303, 78, -511), new Pos(305, 82, -495), new Pos(313, 77, -521), new Pos(294, 74, -522),
            new Pos(287, 86, -498), new Pos(284, 88, -512), new Pos(305, 74, -533), new Pos(303, 81, -477))),
    OVERGROWN_MUSHROOM_CAVE(List.of(new Pos(240, 58, -391), new Pos(250, 56, -379), new Pos(243, 58, -409), new Pos(264, 56, -378),
            new Pos(235, 58, -421), new Pos(269, 56, -362), new Pos(279, 56, -379), new Pos(219, 50, -403))),
    DESERT_SETTLEMENT(List.of(new Pos(180, 78, -382), new Pos(186, 78, -368), new Pos(201, 78, -382), new Pos(164, 78, -382),
            new Pos(168, 78, -401), new Pos(167, 78, -367), new Pos(205, 78, -397), new Pos(177, 78, -357))),
    GLOWING_MUSHROOM_CAVE(List.of(new Pos(204, 48, -500), new Pos(196, 43, -517), new Pos(219, 54, -502), new Pos(211, 43, -523),
            new Pos(192, 44, -491), new Pos(208, 42, -541), new Pos(197, 44, -475), new Pos(180, 44, -479))),
    DESERT_MOUNTAIN(List.of(new Pos(250, 151, -504), new Pos(235, 150, -527), new Pos(237, 156, -512), new Pos(239, 143, -495),
            new Pos(260, 149, -550), new Pos(248, 145, -484), new Pos(237, 151, -549), new Pos(275, 151, -549)));

    private static final int FLOOR_SEARCH = 5;

    private final List<Pos> spots;

    public Pos randomSpot(RandomGenerator random) {
        return spots.get(random.nextInt(spots.size()));
    }

    public String getDisplayName() {
        return StringUtility.toNormalCase(name());
    }

    /** The floor at the spot, null where the map has none. The chunk has to be loaded. */
    static @Nullable Pos floorAt(Instance instance, Pos spot) {
        for (int offset = FLOOR_SEARCH; offset >= -FLOOR_SEARCH; offset--) {
            Pos feet = spot.add(0.5, offset, 0.5);
            if (instance.getBlock(feet).air() && instance.getBlock(feet.add(0, 1, 0)).air()
                    && instance.getBlock(feet.sub(0, 1, 0)).solid()) return feet;
        }
        return null;
    }
}
