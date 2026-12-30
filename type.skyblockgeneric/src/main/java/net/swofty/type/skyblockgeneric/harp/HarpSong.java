package net.swofty.type.skyblockgeneric.harp;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.Nullable;

/**
 * The songs of Melody's Harp in the order they unlock each other. A chart has one character per step: the string that
 * has to be played, counted from 1 on the left, or a dot for a rest. The last two songs need a Personal Harp, which
 * does not exist yet, so they have no chart.
 */
@Getter
public enum HarpSong {
    HYMN_TO_THE_JOY("Hymn to the Joy", Difficulty.EASY, 6,
            "3.3.4.5.5.4.3.2.1.1.2.3.3..22..3.3.4.5.5.4.3.2.1.1.2.3.2..11",
            13, 15, 17, 18, 20, 22, 24),
    FRERE_JACQUES("Frère Jacques", Difficulty.EASY, 5,
            "2..3..4..2..2..3..4..2...4..5..6....4..5..6....6.7.6.5.4...2...6.7.6.5.4..2..2..1..2...2..1..2",
            1, 6, 8, 10, 11, 13, 15),
    AMAZING_GRACE("Amazing Grace", Difficulty.EASY, 5,
            "1..3..3...5.4.3.5...4..3...2..1...1..3..3...5.4.3.5...4..6..6....4..6..6...5.4.3.5....4..3...2.1....1..3..3...5.4.3.5...4..3",
            8, 10, 13, 15, 17, 20, 22),
    BRAHMS_LULLABY("Brahms' Lullaby", Difficulty.HARD, 5,
            "1.1.3...1.1.3...1.3.6..5..4.4..3...1.2.3..1..1.2.3...1.3.6.5.4..6..7",
            10, 10, 13, 10, 10, 13, 10, 13, 18, 17, 15, 15, 13, 8, 10, 11, 8, 8, 10, 11, 8, 11, 17, 15, 13, 17, 18),
    HAPPY_BIRTHDAY_TO_YOU("Happy Birthday to You", Difficulty.HARD, 5,
            "1.12..1..3..2....1.12..1..4..3....1..1.6..5..4..3.2....5.54..2..3..2",
            1, 1, 3, 1, 6, 5, 1, 1, 3, 1, 8, 6, 1, 1, 13, 10, 6, 5, 3, 11, 11, 10, 6, 8, 6),
    GREENSLEEVES("Greensleeves", Difficulty.HARD, 5,
            "3.4..5.6..76.5..4.3..23.4..3.3.23.4..2.1..3.4..5.6..76.5..4.2..34.5..43.2..12.3",
            8, 11, 13, 15, 16, 15, 13, 10, 6, 8, 10, 11, 8, 8, 7, 8, 10, 7, 3,
            8, 11, 13, 15, 16, 15, 13, 10, 6, 8, 10, 11, 10, 8, 7, 5, 7, 8),
    GEOTHERMY("Geothermy?", Difficulty.EXPERT, 5,
            "3.5.3.1.3.5.3...3.5.3.5.765432.2.5.3.1.3.5.3..7.65.43.2.1"),
    MINUET("Minuet", Difficulty.EXPERT, 5,
            "6.23456.2.2.7.34567.2.2.5.65434.54323.43212",
            15, 8, 10, 12, 13, 15, 8, 8, 17, 13, 15, 17, 19, 20, 8, 8,
            13, 15, 13, 12, 10, 12, 13, 12, 10, 8, 10, 12, 10, 8, 7, 8),
    JOY_TO_THE_WORLD("Joy to the World", Difficulty.EXPERT, 5,
            "7.6.54..4.3.21..45..56..67..77654.44321357",
            20, 19, 17, 15, 13, 12, 10, 8, 15, 17, 17, 19, 19, 20, 20, 20, 19, 17, 15, 15, 15, 13, 12, 8, 12, 15, 20),
    GODLY_IMAGINATION("Godly Imagination", Difficulty.VIRTUOSO, 5,
            "3.7.2.3.7.2.3.7.2.3.7.2..1.3.5..1.2.5..1.3.6.767676.5.2.3.4..6.7.5..4.3.2.323"),
    LA_VIE_EN_ROSE("La Vie en Rose", Difficulty.VIRTUOSO, 5,
            "6..54.32.65..43.21.54..32.12.54..3...7..65.43.65..43.21.54..32.12.54...3...6..54.32.65..43.21.54..32..1.55...6.6..56.6..56.6..52...6.6..56.6..56.6..57.4..6.1..5654.32.65.1..43.21.54.34.56"),
    THROUGH_THE_CAMPFIRE("Through the Campfire", Difficulty.PRODIGY, 5, null),
    PACHELBEL("Pachelbel", Difficulty.PRODIGY, 5, null);

    public static final int STRINGS = 7;
    static final char REST = '.';
    private static final int[] DEFAULT_TUNING = {6, 10, 13, 15, 17, 18, 20};

    private final String displayName;
    private final Difficulty difficulty;
    private final int ticksPerStep;
    private final @Nullable String chart;
    /** Clicks of a note block, either one per string or one per note, empty for the default tuning. */
    private final int[] clicks;

    HarpSong(String displayName, Difficulty difficulty, int ticksPerStep, @Nullable String chart, int... clicks) {
        this.displayName = displayName;
        this.difficulty = difficulty;
        this.ticksPerStep = ticksPerStep;
        this.chart = chart;
        this.clicks = clicks;
    }

    public boolean isPlayable() {
        return chart != null;
    }

    /**
     * @param note   how many notes of the song come before this one
     * @param string counted from 0
     */
    public float getPitch(int note, int string) {
        if (clicks.length == 0) return pitch(DEFAULT_TUNING[string]);
        return pitch(clicks[clicks.length == STRINGS ? string : note]);
    }

    static float pitch(int clicks) {
        return (float) Math.pow(2, (clicks - 12) / 12D);
    }

    @Getter
    @RequiredArgsConstructor
    public enum Difficulty {
        EASY("Easy", 1, 1),
        HARD("Hard", 2, 2),
        EXPERT("Expert", 3, 4),
        VIRTUOSO("Virtuoso", 4, 7),
        PRODIGY("Prodigy", 1, 12);

        private final String displayName;
        private final int intelligence;
        /** SkyBlock XP for each of the {@link HarpSongs#XP_SCORES}. */
        private final int xpPerScore;
    }
}
