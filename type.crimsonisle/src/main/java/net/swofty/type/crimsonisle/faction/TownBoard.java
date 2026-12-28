package net.swofty.type.crimsonisle.faction;

import lombok.RequiredArgsConstructor;
import net.kyori.adventure.text.format.NamedTextColor;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.instance.Instance;
import net.swofty.type.crimsonisle.gui.GUITownBoard;
import net.swofty.type.generic.entity.InteractionEntity;
import net.swofty.type.generic.entity.hologram.ServerHolograms;
import net.swofty.type.generic.entity.npc.NPCOption;
import net.swofty.type.skyblockgeneric.crimson.CrimsonFaction;
import net.swofty.type.skyblockgeneric.crimson.CrimsonIsleService;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointCrimsonIsle.CrimsonIsleData;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.List;

@RequiredArgsConstructor
public enum TownBoard {
    MAGE(CrimsonFaction.MAGE, new Pos(-122.5, 92, -755.5)),
    BARBARIAN(CrimsonFaction.BARBARIAN, new Pos(-582.5, 100, -688.5));

    private static final float SIZE = 2.5f;

    private final CrimsonFaction faction;
    private final Pos position;

    public static void spawnAll(Instance instance) {
        for (TownBoard board : values()) {
            new InteractionEntity(SIZE, SIZE, (player, _) -> board.open((SkyBlockPlayer) player))
                    .setInstance(instance, board.position);
            ServerHolograms.addExternalHologram(ServerHolograms.ExternalHologram.builder()
                    .instance(instance)
                    .pos(board.position.add(0, SIZE, 0))
                    .text(new String[]{board.faction.getColor() + "Town Board", "<e><l>CLICK"})
                    .build());
        }
    }

    private void open(SkyBlockPlayer player) {
        CrimsonIsleData data = CrimsonIsleService.getData(player);
        if (data.getFaction() == faction) {
            player.openView(new GUITownBoard());
            return;
        }
        if (!data.getJoinedFactions().contains(faction)) {
            player.sendMessage("<c>You are not a member of the {} Faction!", faction.getDisplayName());
            return;
        }
        NPCOption.sendOption(player, "town_board_" + faction.name().toLowerCase(),
                "Sign up to the " + faction.getDisplayName() + " Faction again?", List.of(
                        new NPCOption.Option("yes", NamedTextColor.GREEN, true, "YES", _ -> {
                            if (CrimsonIsleService.getData(player).getFaction() == faction.opposite()) {
                                CrimsonIsleService.joinFaction(player, faction);
                            }
                        }),
                        new NPCOption.Option("no", NamedTextColor.RED, true, "NO", _ -> {
                        })));
    }
}
