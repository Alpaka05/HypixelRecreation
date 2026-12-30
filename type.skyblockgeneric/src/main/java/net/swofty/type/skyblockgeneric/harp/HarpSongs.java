package net.swofty.type.skyblockgeneric.harp;

import lombok.experimental.UtilityClass;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.generic.data.datapoints.DatapointMapStringLong;
import net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler;
import net.swofty.type.skyblockgeneric.levels.SkyBlockLevelTask;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** What a profile reached on Melody's Harp, the best score of every song is stored under its name. */
@UtilityClass
public class HarpSongs {
    public static final int MASTERED = 90;
    public static final int[] XP_SCORES = {50, 70, 80, MASTERED};
    public static final List<HarpSong> PLAYABLE = Arrays.stream(HarpSong.values()).filter(HarpSong::isPlayable).toList();
    private static final String HAIR_CLAIMED = ItemType.MELODY_HAIR.name();

    /**
     * @return -1 if the song was never completed
     */
    public static int getBest(SkyBlockPlayer player, HarpSong song) {
        return datapoint(player).getValue().getOrDefault(song.name(), -1L).intValue();
    }

    public static boolean isMastered(SkyBlockPlayer player, HarpSong song) {
        return getBest(player, song) >= MASTERED;
    }

    public static boolean isUnlocked(SkyBlockPlayer player, HarpSong song) {
        return song.ordinal() == 0 || isMastered(player, HarpSong.values()[song.ordinal() - 1]);
    }

    /** How many of the {@link #XP_SCORES} the player reached. */
    public static int getReachedScores(SkyBlockPlayer player, HarpSong song) {
        int best = getBest(player, song);
        return (int) Arrays.stream(XP_SCORES).filter(score -> best >= score).count();
    }

    public static void complete(SkyBlockPlayer player, HarpSong song, int score) {
        boolean mastered = isMastered(player, song);
        player.sendMessage("<d>[Harp] <a>Song Completed!");
        player.sendMessage("<d>[Harp] <e>You scored <a>{}% <e>on <a>{}<e>!", score, song.getDisplayName());
        if (score <= getBest(player, song)) return;

        write(player, song.name(), score);
        if (!mastered && isMastered(player, song)) {
            player.sendMessage("<d>[Harp] <e>Earned <b>+{}✎ Intelligence <e>from mastering a new Song!",
                    song.getDifficulty().getIntelligence());
        }
        player.getSkyBlockExperience().refresh(SkyBlockLevelTask.HARP_SONGS);
        giveHair(player);
    }

    private static void giveHair(SkyBlockPlayer player) {
        if (datapoint(player).getValue().containsKey(HAIR_CLAIMED)) return;
        if (!PLAYABLE.stream().allMatch(song -> isMastered(player, song))) return;
        write(player, HAIR_CLAIMED, 1);
        player.addAndUpdateItem(ItemType.MELODY_HAIR);
    }

    public static ItemStatistics getStatistics(SkyBlockPlayer player) {
        double intelligence = 0;
        for (HarpSong song : HarpSong.values()) {
            if (isMastered(player, song)) intelligence += song.getDifficulty().getIntelligence();
        }
        return ItemStatistics.builder().withBase(ItemStatistic.INTELLIGENCE, intelligence).build();
    }

    private static void write(SkyBlockPlayer player, String key, long value) {
        Map<String, Long> values = new HashMap<>(datapoint(player).getValue());
        values.put(key, value);
        datapoint(player).setValue(values);
    }

    private static DatapointMapStringLong datapoint(SkyBlockPlayer player) {
        return player.getSkyblockDataHandler().get(SkyBlockDataHandler.Data.HARP_SONGS, DatapointMapStringLong.class);
    }
}
