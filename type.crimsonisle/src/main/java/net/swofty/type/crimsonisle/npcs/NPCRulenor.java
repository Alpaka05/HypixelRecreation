package net.swofty.type.crimsonisle.npcs;

import net.kyori.adventure.text.format.NamedTextColor;
import net.minestom.server.coordinate.Pos;
import net.swofty.type.generic.data.datapoints.DatapointToggles;
import net.swofty.type.generic.entity.npc.NPCOption;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class NPCRulenor extends CrimsonVillager {
    private static final int PICTURE_FEE = 10_000;

    public NPCRulenor() {
        super("<5>Rulenor", CrimsonLook.WIZARD, null, new Pos(-26.5, 122, -769.5), lines());
    }

    @Override
    protected void onTalk(SkyBlockPlayer player) {
        if (hasPaid(player)) {
            setRandomDialogue(player, "paid-", 3);
            return;
        }
        String request = hasSpoken(player, "request") ? "reminder-" + (int) (Math.random() * 3) : "request";
        markSpoken(player, "request");
        setDialogue(player, request).thenRun(() -> NPCOption.sendOption(player, "rulenor", false, List.of(
                NPCOption.Option.builder()
                        .key("pay").color(NamedTextColor.GOLD).bold(false).name("PAY 10,000 Coins")
                        .action(_ -> pay(player))
                        .build()
        )));
    }

    private void pay(SkyBlockPlayer player) {
        if (hasPaid(player)) return;
        if (player.getCoins() < PICTURE_FEE) {
            setDialogue(player, "too-poor");
            return;
        }
        player.removeCoins(PICTURE_FEE);
        player.getToggles().set(DatapointToggles.Toggles.ToggleType.HAS_PAID_RULENOR, true);
        setDialogue(player, "accepted");
    }

    private static boolean hasPaid(SkyBlockPlayer player) {
        return player.getToggles().get(DatapointToggles.Toggles.ToggleType.HAS_PAID_RULENOR);
    }

    @Override
    protected List<DialogueSet> extraDialogues(@Nullable SkyBlockPlayer player) {
        return List.of(
                dialogue("request",
                        "How did you find me?",
                        "I don't even have an entrance to my house.",
                        "You are paparazzi, right?",
                        "I am very, very famous. I can't blame you.",
                        "If you want to take a picture of me, you'll have to pay <6>10,000 Coins<f>."),
                dialogue("too-poor",
                        "You don't have enough scratch, pal. Get outta here!"),
                dialogue("accepted",
                        "Fine, you can take a picture of me now."),
                dialogue("reminder-0",
                        "So you gonna pay me, or?"),
                dialogue("reminder-1",
                        "Pay me, please. I need this."),
                dialogue("reminder-2",
                        "How 'bout that payment?"),
                dialogue("paid-0",
                        "People have told me I'm very photogenic."),
                dialogue("paid-1",
                        "Take all of the pictures you want of me!"),
                dialogue("paid-2",
                        "Get your photos in while you can!")
        );
    }
}
