package net.swofty.type.dungeon.npcs;

import net.minestom.server.coordinate.Pos;
import net.minestom.server.instance.Instance;
import net.swofty.type.dungeon.gui.GUIReadyUp;
import net.swofty.type.dungeon.run.CatacombsGame;
import net.swofty.type.generic.entity.npc.HypixelNPC;
import net.swofty.type.generic.entity.npc.configuration.HumanConfiguration;
import net.swofty.type.generic.event.custom.NPCInteractEvent;
import net.swofty.type.generic.user.HypixelPlayer;

/** Mort in the starting room of a run. */
public class NPCDungeonMort extends HypixelNPC {
    private final CatacombsGame game;

    public NPCDungeonMort(CatacombsGame game, Pos position) {
        super(new HumanConfiguration() {
            @Override
            public String[] holograms(HypixelPlayer player) {
                return new String[]{"Mort", "<e><l>CLICK"};
            }

            @Override
            public String texture(HypixelPlayer player) {
                return "";
            }

            @Override
            public String signature(HypixelPlayer player) {
                return "";
            }

            @Override
            public Pos position(HypixelPlayer player) {
                return position;
            }

            @Override
            public boolean looking(HypixelPlayer player) {
                return true;
            }

            @Override
            public Instance instance() {
                return game.instance();
            }
        });
        this.game = game;
    }

    @Override
    public void onClick(NPCInteractEvent event) {
        if (game.isAcceptingJoins()) event.player().openView(new GUIReadyUp(game));
    }
}
