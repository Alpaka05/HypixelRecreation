package net.swofty.type.dungeon.npcs;

import net.minestom.server.coordinate.Pos;
import net.minestom.server.instance.Instance;
import net.swofty.type.dungeon.run.CatacombsGame;
import net.swofty.type.generic.entity.npc.HypixelNPC;
import net.swofty.type.generic.entity.npc.configuration.HumanConfiguration;
import net.swofty.type.generic.event.custom.NPCInteractEvent;
import net.swofty.type.generic.user.HypixelPlayer;

/** One of the three speakers of the Three Weirdos puzzle. */
public class NPCWeirdo extends HypixelNPC {
    private final String name;
    private final String line;

    public NPCWeirdo(CatacombsGame game, String name, String line, Pos position) {
        super(new HumanConfiguration() {
            @Override
            public String[] holograms(HypixelPlayer player) {
                return new String[]{name, "<e><l>CLICK"};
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
            public Instance instance() {
                return game.instance();
            }
        });
        this.name = name;
        this.line = line;
    }

    public String weirdoName() {
        return name;
    }

    @Override
    public void onClick(NPCInteractEvent event) {
        sendNPCMessage(event.player(), line);
    }
}
