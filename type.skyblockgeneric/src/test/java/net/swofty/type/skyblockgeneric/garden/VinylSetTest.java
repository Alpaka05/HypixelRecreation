package net.swofty.type.skyblockgeneric.garden;

import net.minestom.server.MinecraftServer;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.item.attribute.ItemAttribute;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class VinylSetTest {
    @BeforeAll
    static void initialize() {
        MinecraftServer.init();
        if (ItemAttribute.getPossibleAttributes().isEmpty()) ItemAttribute.registerItemAttributes();
    }

    @Test
    void theItemRemembersItsVinyls() {
        SkyBlockItem set = new SkyBlockItem(ItemType.CARROT_COLORED_VINYL_SET);
        assertFalse(VinylSet.isFull(set));
        set.getAttribute("vinyls").setValue(5);
        assertTrue(VinylSet.isFull(new SkyBlockItem(set.getItemStack())));
        assertFalse(VinylSet.isFull(new SkyBlockItem(ItemType.VINYL_PRETTY_FLY)));
    }
}
