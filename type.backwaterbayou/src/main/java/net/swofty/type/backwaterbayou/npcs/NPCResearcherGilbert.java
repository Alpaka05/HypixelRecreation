package net.swofty.type.backwaterbayou.npcs;

import net.minestom.server.coordinate.Pos;
import net.swofty.type.generic.entity.npc.HypixelNPC;
import net.swofty.type.generic.entity.npc.configuration.HumanConfiguration;
import net.swofty.type.generic.event.custom.NPCInteractEvent;
import net.swofty.type.generic.user.HypixelPlayer;
import net.swofty.type.skyblockgeneric.skill.SkillCategories;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.stream.Stream;

public class NPCResearcherGilbert extends HypixelNPC {

    public NPCResearcherGilbert() {
        super(new HumanConfiguration() {
            @Override
            public String[] holograms(HypixelPlayer player) {
                return new String[]{"<2>Researcher Gilbert", "<e><l>CLICK"};
            }

            @Override
            public String signature(HypixelPlayer player) {
                return "";
            }

            @Override
            public String texture(HypixelPlayer player) {
                return "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYTU0NzRkZTJjNjM5NDA2M2RkMmYwNTc1YjQzZDgyZmE1NTBhYjVmNzY0NGJmMTVmYTAwMWZlYzVmMzNiMmE3NSIsIm1ldGFkYXRhIjp7fX19LCJwcm9maWxlSWQiOiI1NzA5ODYxZjU5OTYyNTFmOTZhOWI3NzY1Yjg1MmJmZiIsInByb2ZpbGVOYW1lIjoibmVhODkiLCJpc1B1YmxpYyI6dHJ1ZSwidGltZXN0YW1wIjoxNzc4Nzk0MDAyNjg3fQ==";
            }

            @Override
            public Pos position(HypixelPlayer player) {
                return new Pos(27, 59, -26, 0, 0);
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
        if (isInDialogue(player)) {
            return;
        }

        boolean experienced = player.getSkills().getCurrentLevel(SkillCategories.FISHING) >= 10;
        setDialogue(player, experienced ? "first-interaction" : "before-ship-crew");
    }

    @Override
    protected DialogueSet[] dialogues(HypixelPlayer player) {
        return Stream.of(
            DialogueSet.builder()
                .key("before-ship-crew").lines(
                    "Come back and talk to me once you have unlocked the <6>Ship Crew<f>!",
                    "Reach <a>Fishing Level X <f>and talk to <6>Captain Baha <f>on your <6>Ship<f>!"
                ).build(),
            DialogueSet.builder()
                .key("first-interaction").lines(
                    "Hello!",
                    "I'm a researcher who focuses upon the study of <2>Frogs<f>!",
                    "Well, I <o>was</o> a researcher, I suppose.",
                    "Today marks the first day of my retirement!"
                ).build()
        ).toArray(DialogueSet[]::new);
    }
}
