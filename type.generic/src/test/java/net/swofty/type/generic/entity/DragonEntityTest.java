package net.swofty.type.generic.entity;

import net.minestom.server.MinecraftServer;
import net.minestom.server.entity.attribute.Attribute;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DragonEntityTest {
    @BeforeAll
    static void initialize() {
        MinecraftServer.init();
    }

    @Test
    void dragonsKeepHealthAboveTheVanillaAttributeCap() {
        DragonEntity dragon = new DragonEntity();
        dragon.getAttribute(Attribute.MAX_HEALTH).setBaseValue(9_000_000);

        dragon.setHealth(9_000_000);

        assertEquals(9_000_000F, dragon.getHealth());
    }
}
