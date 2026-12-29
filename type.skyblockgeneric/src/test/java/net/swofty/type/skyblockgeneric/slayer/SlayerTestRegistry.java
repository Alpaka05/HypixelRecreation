package net.swofty.type.skyblockgeneric.slayer;

import java.io.IOException;
import java.nio.file.Files;

public final class SlayerTestRegistry {
    private SlayerTestRegistry() {
    }

    /** Tests that do not load the slayers expect that no item needs a slayer level. */
    public static void unload() throws IOException {
        SlayerRegistry.loadAll(Files.writeString(Files.createTempDirectory("slayers").resolve("slayers.yml"), "slayers: []").toFile());
    }
}
