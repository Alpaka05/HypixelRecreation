package net.swofty.type.crimsonisle.npcs;

import net.kyori.adventure.text.format.NamedTextColor;
import net.minestom.server.coordinate.Pos;
import net.swofty.type.generic.data.datapoints.DatapointToggles;
import net.swofty.type.generic.entity.npc.NPCOption;
import net.swofty.type.skyblockgeneric.mission.missions.crimsonisle.MissionTalkToVillagers.Town;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class NPCBruuh extends CrimsonVillager {
    private static final int ENTRY_FEE = 1_000_000;

    public NPCBruuh() {
        super("<d>Bruuh", CrimsonLook.PIGLIN, Town.DRAGONTAIL, new Pos(-635.5, 124, -688.5), lines());
    }

    @Override
    protected void onTalk(SkyBlockPlayer player) {
        if (hasPaid(player)) {
            setRandomDialogue(player, "paid-", 2);
            return;
        }
        setDialogue(player, "offer").thenRun(() -> NPCOption.sendOption(player, "bruuh", true, List.of(
                NPCOption.Option.builder()
                        .key("yes").color(NamedTextColor.GREEN).bold(true).name("YES")
                        .action(_ -> pay(player))
                        .build(),
                NPCOption.Option.builder()
                        .key("no").color(NamedTextColor.RED).bold(true).name("NO")
                        .action(_ -> setDialogue(player, "declined"))
                        .build()
        )));
    }

    private void pay(SkyBlockPlayer player) {
        if (hasPaid(player)) return;
        if (player.getCoins() < ENTRY_FEE) {
            setDialogue(player, "too-poor");
            return;
        }
        player.removeCoins(ENTRY_FEE);
        player.getToggles().set(DatapointToggles.Toggles.ToggleType.HAS_PAID_BRUUH, true);
        setDialogue(player, "accepted");
    }

    private static boolean hasPaid(SkyBlockPlayer player) {
        return player.getToggles().get(DatapointToggles.Toggles.ToggleType.HAS_PAID_BRUUH);
    }

    @Override
    protected List<DialogueSet> extraDialogues(@Nullable SkyBlockPlayer player) {
        return List.of(
                dialogue("offer",
                        "Hold it right there!",
                        "I have a <d>Fairy Soul <f>inside my property. If you want it you will have to pay!",
                        "You can get access to my house for <6>1,000,000 coins!",
                        "Do you want access?"),
                dialogue("accepted",
                        "Congratulations! You can now come and go as you please!"),
                dialogue("declined",
                        "In that case you better get off my property before I call the guards!"),
                dialogue("too-poor",
                        "Are you trying to scam me, bruh? Get off my property!"),
                dialogue("paid-0",
                        "Once I found this Fairy Soul I decided to build my house around it."),
                dialogue("paid-1",
                        "I actually use the Fairy Soul as a lamp. They kinda glow in the dark a bit.")
        );
    }
}
