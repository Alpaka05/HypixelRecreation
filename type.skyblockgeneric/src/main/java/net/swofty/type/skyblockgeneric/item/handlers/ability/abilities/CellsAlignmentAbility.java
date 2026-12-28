package net.swofty.type.skyblockgeneric.item.handlers.ability.abilities;

import java.util.Comparator;
import java.util.List;
import net.swofty.type.generic.HypixelConst;
import net.swofty.type.skyblockgeneric.item.handlers.ability.RegisteredAbility;
import net.swofty.type.skyblockgeneric.slayer.enderman.CellsAlignment;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

public class CellsAlignmentAbility extends RegisteredAbility {
    private static final int MAX_OTHERS = 4;
    private static final double RANGE = 8D;

    public CellsAlignmentAbility() {
        super("CELLS_ALIGNMENT", "Cells Alignment",
            (_, _) -> "<7>Apply <a>Aligned <7>to yourself for <a>6s<7>, plus 4 nearby players on grouped islands. "
                + "<8>(Catacombs, etc.) <a>||| Aligned<7>: Splits incoming damage and apply it over <a>3s<7>.",
            AbilityActivation.RIGHT_CLICK, 200, new AbilityManaSoulflowCost(220, 2),
            (player, _, _, _) -> cast(player));
    }

    private static boolean cast(SkyBlockPlayer player) {
        CellsAlignment.apply(player);
        List<SkyBlockPlayer> others = isGroupedIsland() ? nearestOthers(player) : List.of();
        others.forEach(CellsAlignment::apply);
        if (others.isEmpty()) {
            player.sendMessage("<e>You <a>aligned <e>yourself!");
        } else {
            player.sendMessage("<e>You aligned <a>{} <e>other player{}!", others.size(), others.size() == 1 ? "" : "s");
        }
        return true;
    }

    private static List<SkyBlockPlayer> nearestOthers(SkyBlockPlayer player) {
        return player.getInstance().getPlayers().stream()
            .filter(other -> other != player && other instanceof SkyBlockPlayer)
            .map(SkyBlockPlayer.class::cast)
            .filter(other -> other.getPosition().distance(player.getPosition()) <= RANGE)
            .sorted(Comparator.comparingDouble(other -> other.getPosition().distance(player.getPosition())))
            .limit(MAX_OTHERS)
            .toList();
    }

    private static boolean isGroupedIsland() {
        return HypixelConst.getTypeLoader().getType().name().contains("DUNGEON");
    }
}
