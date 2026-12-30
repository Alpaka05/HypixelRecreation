package net.swofty.type.skyblockgeneric.harp;

import lombok.experimental.UtilityClass;
import net.kyori.adventure.sound.Sound;
import net.minestom.server.sound.SoundEvent;
import net.minestom.server.tag.Tag;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

@UtilityClass
public class MelodyHair {
    private static final int NOTES = 24;
    private static final Tag<Integer> TUNE = Tag.<Integer>Transient("melody_hair_tune").defaultValue(0);

    public static void tuneUp(SkyBlockPlayer player) {
        player.setTag(TUNE, (player.getTag(TUNE) + 1) % NOTES);
    }

    public static void playNote(SkyBlockPlayer player) {
        player.playSound(Sound.sound(SoundEvent.BLOCK_NOTE_BLOCK_HARP, Sound.Source.RECORD, 1, HarpSong.pitch(player.getTag(TUNE))));
    }
}
