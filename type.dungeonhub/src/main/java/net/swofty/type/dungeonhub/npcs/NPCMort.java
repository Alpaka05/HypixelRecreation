package net.swofty.type.dungeonhub.npcs;

import net.minestom.server.coordinate.Pos;
import net.swofty.type.generic.entity.npc.HypixelNPC;
import net.swofty.type.generic.entity.npc.configuration.HumanConfiguration;
import net.swofty.type.generic.event.custom.NPCInteractEvent;
import net.swofty.type.generic.user.HypixelPlayer;
import net.swofty.type.skyblockgeneric.dungeon.CatacombsQueue;
import net.swofty.type.skyblockgeneric.dungeon.GUICatacombsGate;
import net.swofty.dungeons.catacombs.CatacombsMode;
import net.swofty.type.skyblockgeneric.skill.SkillCategories;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

public class NPCMort extends HypixelNPC {
    public NPCMort() {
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
                return new Pos(-61.5, 123, 0.5, -90, 0);
            }

            @Override
            public boolean looking(HypixelPlayer player) {
                return true;
            }
        });
    }

    @Override
    public void onClick(NPCInteractEvent event) {
        SkyBlockPlayer player = (SkyBlockPlayer) event.player();
        if (player.getSkills().getCurrentLevel(SkillCategories.COMBAT) < CatacombsQueue.REQUIRED_COMBAT_LEVEL) {
            sendNPCMessage(player, "You need Combat Level XV before leading a dungeon.");
            return;
        }
        player.openView(new GUICatacombsGate(CatacombsMode.NORMAL));
    }
}
