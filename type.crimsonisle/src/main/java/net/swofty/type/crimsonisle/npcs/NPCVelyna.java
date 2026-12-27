package net.swofty.type.crimsonisle.npcs;

import net.kyori.adventure.text.format.NamedTextColor;
import net.minestom.server.coordinate.Pos;
import net.swofty.type.generic.entity.npc.NPCOption;
import net.swofty.type.skyblockgeneric.mission.missions.crimsonisle.MissionTalkToVillagers.Town;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class NPCVelyna extends CrimsonVillager {
    public NPCVelyna() {
        super("<5>Velyna", CrimsonLook.ENCHANTRESS, Town.SCARLETON, new Pos(-86.5, 104.5, -820.5), lines());
    }

    @Override
    protected void onTalk(SkyBlockPlayer player) {
        if (hasSpoken(player, "future")) {
            setRandomDialogue(player, "told-", 2);
            return;
        }
        String offer = hasSpoken(player, "offer") ? "offer-again" : "offer";
        markSpoken(player, "offer");
        setDialogue(player, offer).thenRun(() -> NPCOption.sendOption(player, "velyna", true, List.of(
                NPCOption.Option.builder()
                        .key("yes").color(NamedTextColor.GREEN).bold(true).name("YES")
                        .action(_ -> readFuture(player))
                        .build(),
                NPCOption.Option.builder()
                        .key("no").color(NamedTextColor.RED).bold(true).name("NO")
                        .action(_ -> setDialogue(player, "declined").thenRun(() -> readFuture(player)))
                        .build()
        )));
    }

    private void readFuture(SkyBlockPlayer player) {
        markSpoken(player, "future");
        setDialogue(player, "future");
    }

    @Override
    protected List<DialogueSet> extraDialogues(@Nullable SkyBlockPlayer player) {
        return List.of(
                dialogue("offer",
                        "The more I look into the fire, the more I understand.",
                        "I knew you would come, I saw it in the flames a few minutes ago.",
                        "Do you know why we can see the future inside the flames?",
                        "I know!",
                        "It's because <e>fire<f> is eternal.",
                        "I could extinguish it now and light it back up in a year. It would still be the same flames.",
                        "If you want, I can read your future. Are you interested?"),
                dialogue("offer-again",
                        "Well? Shall I read your future in the flames?"),
                dialogue("future",
                        "I see that one day you will join our faction... You shall will become a great asset..."),
                dialogue("declined",
                        "I knew you would say that.",
                        "You just wanted to see what I would say, and then ask again.",
                        "How predictable.",
                        "In any case, I'll read your future."),
                dialogue("told-0",
                        "I also saw some pretty embarrassing stuff..."),
                dialogue("told-1",
                        "Not everyone wants to see their future, but they should.")
        );
    }
}
