package net.swofty.type.hub.npcs;

import net.minestom.server.coordinate.Pos;
import net.minestom.server.entity.EntityType;
import net.swofty.type.generic.entity.npc.HypixelNPC;
import net.swofty.type.generic.entity.npc.configuration.AnimalConfiguration;
import net.swofty.type.generic.event.custom.NPCInteractEvent;
import net.swofty.type.generic.user.HypixelPlayer;
import net.swofty.type.hub.gui.GUIPigShop;
import net.swofty.type.skyblockgeneric.seasonal.ZodiacYear;

public class NPCPigShop extends HypixelNPC {
    public NPCPigShop() {
        super(new AnimalConfiguration() {
            @Override
            public EntityType entityType() {
                return EntityType.PIG;
            }

            @Override
            public String[] holograms(HypixelPlayer player) {
                return new String[]{"Pig Shop", "<e><l>CLICK"};
            }

            @Override
            public Pos position(HypixelPlayer player) {
                return new Pos(15.5, 71, -8.5);
            }

            @Override
            public boolean looking(HypixelPlayer player) {
                return true;
            }

            @Override
            public boolean visible(HypixelPlayer player) {
                return ZodiacYear.PIG.isActive();
            }
        });
    }

    @Override
    public void onClick(NPCInteractEvent event) {
        event.player().openView(new GUIPigShop());
    }
}
