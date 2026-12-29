package net.swofty.dungeons.catacombs;

public enum CatacombsMode {
    NORMAL("The Catacombs"),
    MASTER("Master Mode The Catacombs");

    private final String displayName;

    CatacombsMode(String displayName) {
        this.displayName = displayName;
    }

    public String displayName() {
        return displayName;
    }
}
