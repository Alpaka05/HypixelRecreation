package net.swofty.type.skyblockgeneric.harp;

import lombok.Getter;

import java.util.ArrayList;
import java.util.List;

/**
 * One play of a song, counted in ticks. A note enters at the top row and falls one row per step, in the last row it has
 * to be played.
 */
public class HarpGame {
    public static final int ROWS = 5;
    public static final int MAX_LATENCY_TICKS = 6;
    private static final int TARGET_ROW = ROWS - 1;

    public enum Cell {
        EMPTY,
        FALLING,
        READY
    }

    private record Note(int index, int step, int string) {
    }

    @Getter
    private final HarpSong song;
    private final List<Note> notes = new ArrayList<>();
    private final boolean[] played;
    private int tick;
    private int hits;
    private int misclicks;

    public HarpGame(HarpSong song) {
        this.song = song;
        String chart = song.getChart();
        for (int step = 0; step < chart.length(); step++) {
            if (chart.charAt(step) != HarpSong.REST) notes.add(new Note(notes.size(), step, chart.charAt(step) - '1'));
        }
        played = new boolean[notes.size()];
    }

    /**
     * @return whether the notes moved on
     */
    public boolean tick() {
        return ++tick % song.getTicksPerStep() == 0;
    }

    public Cell getCell(int row, int string) {
        int step = tick / song.getTicksPerStep() - row;
        if (step < 0 || step >= song.getChart().length() || song.getChart().charAt(step) - '1' != string) return Cell.EMPTY;
        if (row < TARGET_ROW) return Cell.FALLING;
        for (Note note : notes) {
            if (note.step() == step) return played[note.index()] ? Cell.EMPTY : Cell.READY;
        }
        return Cell.EMPTY;
    }

    /**
     * Plays the oldest note that waits on the string. The player sees everything late and is heard late, so a note
     * stays playable for as much longer as their connection takes.
     *
     * @return how many notes of the song come before the played one, -1 if there was nothing to play
     */
    public int play(int string, int latencyTicks) {
        for (Note note : notes) {
            int ready = readyAt(note);
            if (tick < ready) break;
            if (note.string() != string || played[note.index()]) continue;
            if (tick >= ready + song.getTicksPerStep() + Math.clamp(latencyTicks, 0, MAX_LATENCY_TICKS)) continue;
            played[note.index()] = true;
            hits++;
            return note.index();
        }
        misclicks++;
        return -1;
    }

    public boolean isFinished() {
        return hits == notes.size()
                || tick >= readyAt(notes.getLast()) + song.getTicksPerStep() + MAX_LATENCY_TICKS;
    }

    /**
     * @return how many of the clicks a perfect play needs were right, clicks without a note count against it
     */
    public int getScore() {
        return 100 * hits / (notes.size() + misclicks);
    }

    private int readyAt(Note note) {
        return (note.step() + TARGET_ROW) * song.getTicksPerStep();
    }
}
