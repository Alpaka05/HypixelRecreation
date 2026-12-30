package net.swofty.type.skyblockgeneric.harp;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HarpGameTest {
    private static final HarpSong SONG = HarpSong.HYMN_TO_THE_JOY;
    private static final int STEP = SONG.getTicksPerStep();
    private static final int FIRST_NOTE = 4 * STEP;

    private static HarpGame after(int ticks) {
        HarpGame game = new HarpGame(SONG);
        advance(game, ticks);
        return game;
    }

    private static void advance(HarpGame game, int ticks) {
        for (int tick = 0; tick < ticks; tick++) game.tick();
    }

    @Test
    void everyChartMatchesItsPitches() {
        for (HarpSong song : HarpSongs.PLAYABLE) {
            assertTrue(song.getChart().matches("[1-7.]+"), song.name());
            long notes = song.getChart().chars().filter(step -> step != HarpSong.REST).count();
            int clicksGiven = song.getClicks().length;
            assertTrue(clicksGiven == 0 || clicksGiven == HarpSong.STRINGS || clicksGiven == notes, song.name());
            for (int clicks : song.getClicks()) assertTrue(clicks >= 0 && clicks <= 24, song.name());
        }
        assertEquals(11, HarpSongs.PLAYABLE.size());
        assertEquals(26, HarpSongs.PLAYABLE.stream().mapToInt(song -> song.getDifficulty().getIntelligence()).sum());
    }

    @Test
    void notesFallOneRowPerStepUntilTheyAreReady() {
        HarpGame game = after(0);
        for (int row = 0; row < HarpGame.ROWS - 1; row++) {
            assertEquals(HarpGame.Cell.FALLING, game.getCell(row, 2));
            assertEquals(HarpGame.Cell.EMPTY, game.getCell(row + 1, 2));
            advance(game, STEP);
        }
        assertEquals(HarpGame.Cell.READY, game.getCell(HarpGame.ROWS - 1, 2));
        game.play(2, 0);
        assertEquals(HarpGame.Cell.EMPTY, game.getCell(HarpGame.ROWS - 1, 2));
    }

    @Test
    void aSlowConnectionGetsTheTimeItCosts() {
        assertEquals(0, after(FIRST_NOTE).play(2, 0));
        assertEquals(0, after(FIRST_NOTE + STEP - 1).play(2, 0));
        assertEquals(-1, after(FIRST_NOTE + STEP).play(2, 0));
        assertEquals(0, after(FIRST_NOTE + STEP + 2).play(2, 3));
        assertEquals(0, after(FIRST_NOTE + STEP + HarpGame.MAX_LATENCY_TICKS - 1).play(2, 1_000));
        // The first note is gone by now, the second one waits on the same string
        assertEquals(1, after(FIRST_NOTE + STEP + HarpGame.MAX_LATENCY_TICKS).play(2, 1_000));
        assertEquals(-1, after(FIRST_NOTE - 1).play(2, 1_000));
        assertEquals(-1, after(FIRST_NOTE).play(3, 0));
    }

    @Test
    void repeatedNotesArePlayedInOrder() {
        int first = SONG.getChart().indexOf("22");
        int note = (int) SONG.getChart().chars().limit(first).filter(step -> step != HarpSong.REST).count();
        HarpGame game = after(FIRST_NOTE + (first + 1) * STEP);
        assertEquals(note, game.play(1, 2));
        assertEquals(note + 1, game.play(1, 2));
        assertEquals(-1, game.play(1, 2));
    }

    @Test
    void everySongCanBePlayedPerfectly() {
        for (HarpSong song : HarpSongs.PLAYABLE) {
            HarpGame game = new HarpGame(song);
            for (int tick = 0; !game.isFinished(); tick++) {
                assertTrue(tick < 10_000, song.name());
                game.tick();
                for (int string = 0; string < HarpSong.STRINGS; string++) {
                    if (game.getCell(HarpGame.ROWS - 1, string) == HarpGame.Cell.READY) game.play(string, 0);
                }
            }
            assertEquals(100, game.getScore(), song.name());
        }
    }

    @Test
    void missesAndMisclicksLowerTheScore() {
        HarpGame untouched = new HarpGame(SONG);
        for (int tick = 0; tick < 10_000 && !untouched.isFinished(); tick++) untouched.tick();
        assertTrue(untouched.isFinished());
        assertEquals(0, untouched.getScore());

        HarpGame game = after(FIRST_NOTE);
        game.play(2, 0);
        assertEquals(3, game.getScore());
        for (int click = 0; click < 30; click++) game.play(6, 0);
        assertEquals(1, game.getScore());
        assertFalse(game.isFinished());
    }
}
