package net.swofty.type.skyblockgeneric.bazaar;

import net.swofty.type.skyblockgeneric.enchantment.EnchantmentType;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class BazaarProductTest {
    @Test
    void renamedEnchantmentsKeepTheirHypixelId() {
        Map.of("HARDENED_MANA", EnchantmentType.HARDENED_VITALITY, "STRONG_MANA", EnchantmentType.STRONG_VITALITY,
                "FEROCIOUS_MANA", EnchantmentType.VIVACIOUS_VITALITY, "MANA_VAMPIRE", EnchantmentType.VAMPIRIC_VITALITY,
                "SYPHON", EnchantmentType.DRAIN, "MAGMARIZER", EnchantmentType.PYROCLASM,
                "DRAGON_HUNTER", EnchantmentType.GRAVITY, "ULTIMATE_REITERATE", EnchantmentType.DUPLEX).forEach((id, type) -> {
            BazaarProduct product = BazaarProduct.byId("ENCHANTMENT_" + id + "_5");
            assertEquals("ENCHANTMENT_" + id + "_5", product.id());
            assertEquals(type, product.enchantment().type());
            assertEquals(5, product.enchantment().level());
        });
        assertNull(BazaarProduct.byId("ENCHANTMENT_SUNDER_1"));
    }
}
