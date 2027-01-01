package net.swofty.type.skyblockgeneric.slayer;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import net.minestom.server.MinecraftServer;
import net.minestom.server.timer.TaskSchedule;
import net.swofty.type.generic.HypixelConst;
import net.swofty.type.skyblockgeneric.gui.inventories.slayer.GUISlayer;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

/**
 * Calling Maddox (Maddox Batphone, {@code /call slayer}): three rings, an answer, then his Slayer
 * menu, with Hypixel's lines ({@code §e✆ Ring...}, {@code §a✆ Hello?}).
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class MaddoxPhone {
    private static final String[] ANSWERS = {
        "Hello?", "Someone answers!", "How does a lobster answer? Shello!", "Hey what do you need?",
        "You hear the line pick up...", "You again? What do you want this time?"
    };
    private static final String[] BUSY = {
        "Please leave your message after the beep.",
        "How can you tell if a bee is on the phone? You get a buzzy signal!",
        "The phone keeps ringing, is it broken?",
        "The phone picks up but it immediately hangs up!",
        "What did the cat say on the phone? Can you hear meow?",
        "No answer.",
        "Seems like it's not picking up!",
        "\"Your call is important to us, please stay on the line\", so you hang up."
    };
    private static final long COOLDOWN_MS = 20_000L;

    private record Call(long at, int retries) {
    }

    private static final Map<UUID, Call> LAST_CALL = new ConcurrentHashMap<>();

    static void hangUp(UUID player) {
        LAST_CALL.remove(player);
    }

    public static void call(SkyBlockPlayer player) {
        long now = System.currentTimeMillis();
        if (HypixelConst.getTypeLoader().getType().name().contains("DUNGEON")) {
            player.sendMessage("<c>There is no reception in here!");
            return;
        }
        Call last = LAST_CALL.get(player.getUuid());
        if (last != null && now - last.at() < COOLDOWN_MS) {
            int retries = last.retries() + 1;
            LAST_CALL.put(player.getUuid(), new Call(last.at(), retries));
            player.sendMessage("<c>✆ {}", retries % 3 == 0
                ? "HEY IT'S NOT PICKING UP STOP TRYING!"
                : BUSY[(int) (Math.random() * BUSY.length)]);
            return;
        }
        LAST_CALL.put(player.getUuid(), new Call(now, 0));
        String[] rings = {"Ring...", "Ring... Ring...", "Ring... Ring... Ring..."};
        for (int i = 0; i < rings.length; i++) {
            String ring = rings[i];
            MinecraftServer.getSchedulerManager().scheduleTask(() -> {
                if (player.isOnline()) {
                    player.sendMessage("<e>✆ {}", ring);
                    player.playSound(Sound.sound(Key.key("block.note_block.pling"), Sound.Source.PLAYER, 0.6f, 1.6f));
                }
            }, i == 0 ? TaskSchedule.immediate() : TaskSchedule.tick(i * 10), TaskSchedule.stop());
        }
        MinecraftServer.getSchedulerManager().scheduleTask(() -> {
            if (!player.isOnline()) {
                return;
            }
            player.sendMessage("<a>✆ {} <2><l>[OPEN MENU]", ANSWERS[(int) (Math.random() * ANSWERS.length)]);
            player.openView(new GUISlayer());
        }, TaskSchedule.tick(30), TaskSchedule.stop());
    }
}
