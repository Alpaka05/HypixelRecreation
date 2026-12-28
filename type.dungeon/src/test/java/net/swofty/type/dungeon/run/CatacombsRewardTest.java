package net.swofty.type.dungeon.run;

import net.minestom.server.MinecraftServer;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.item.attribute.ItemAttribute;
import net.swofty.dungeons.catacombs.loot.FloorOneLoot;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentType;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class CatacombsRewardTest {
    @BeforeAll
    static void initialize() {
        MinecraftServer.init();
        if (ItemAttribute.getPossibleAttributes().isEmpty()) ItemAttribute.registerItemAttributes();
    }

    @Test
    void bookRewardsCarryTheirEnchantment() {
        SkyBlockItem book = CatacombsGame.createReward(new FloorOneLoot.Reward("ENCHANTMENT_FEATHER_FALLING_6", 1, 0));

        assertEquals(ItemType.ENCHANTED_BOOK, book.getAttributeHandler().getPotentialType());
        assertEquals(6, book.getAttributeHandler().getEnchantment(EnchantmentType.FEATHER_FALLING).level());
        assertEquals("Enchanted Book (Feather Falling VI)",
                CatacombsGame.rewardText(new FloorOneLoot.Reward("ENCHANTMENT_FEATHER_FALLING_6", 1, 0)).plain());
    }

    @Test
    void booksOfMissingEnchantmentsAreLeftOut() {
        assertNull(CatacombsGame.createReward(new FloorOneLoot.Reward("ENCHANTMENT_DOES_NOT_EXIST_1", 1, 0)));
    }
}
