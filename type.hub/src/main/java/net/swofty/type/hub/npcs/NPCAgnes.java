package net.swofty.type.hub.npcs;

import net.minestom.server.coordinate.Pos;
import net.minestom.server.entity.EntityType;
import net.swofty.type.generic.entity.npc.HypixelNPC;
import net.swofty.type.generic.entity.npc.configuration.AnimalConfiguration;
import net.swofty.type.generic.event.custom.NPCInteractEvent;
import net.swofty.type.generic.user.HypixelPlayer;
import net.swofty.type.hub.gui.GUIShopAgnes;
import net.swofty.type.skyblockgeneric.seasonal.ZodiacYear;

public class NPCAgnes extends HypixelNPC {
    public NPCAgnes() {
        super(new AnimalConfiguration() {
            @Override
            public EntityType entityType() {
                return EntityType.WITCH;
            }

            @Override
            public String[] holograms(HypixelPlayer player) {
                return new String[]{"Agnes", "<e><l>CLICK"};
            }

            @Override
            public Pos position(HypixelPlayer player) {
                return new Pos(11.5, 75, 2.5);
            }

            @Override
            public boolean looking(HypixelPlayer player) {
                return true;
            }

            @Override
            public boolean visible(HypixelPlayer player) {
                return ZodiacYear.WITCH.isActive();
            }
        });
    }

    @Override
    public void onClick(NPCInteractEvent event) {
        event.player().openView(new GUIShopAgnes());
    }
}
