package net.swofty.type.garden.config;

public record GardenPlotDefinition(
    String id,
    String displayName,
    String group,
    int gardenLevel,
    boolean defaultUnlocked,
    GardenRegion region
) {
    private static final int PLOTS_PER_ROW = 5;
    private static final int GARDEN_EDGE = 240;
    /** The numbers of the plots from north-west to south-east, 0 is the Barn. */
    private static final int[] NUMBERS = {
        21, 13, 9, 14, 22,
        15, 5, 1, 6, 16,
        10, 2, 0, 3, 11,
        17, 7, 4, 8, 18,
        23, 19, 12, 20, 24
    };

    public int gridIndex() {
        return (region.minZ() + GARDEN_EDGE) / region.width() * PLOTS_PER_ROW + (region.minX() + GARDEN_EDGE) / region.width();
    }

    public int number() {
        return NUMBERS[gridIndex()];
    }
}
