package net.swofty.type.skyblockgeneric.event.actions.custom.bestiary;

import net.minestom.server.MinecraftServer;
import net.swofty.commons.text.Text;
import net.swofty.type.skyblockgeneric.bestiary.BestiaryRegistry;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ActionBestiaryLevelUpTest {
    @BeforeAll
    static void load() {
        MinecraftServer.init();
        BestiaryRegistry.loadAll();
    }

    @Test
    void severalTiersAtOnceAreAnnouncedTogether() {
        String lines = lines("CRYPT_GHOUL", 1, 3, 12);

        assertTrue(lines.contains("Crypt Ghoul I ➡ III"), lines);
        assertTrue(lines.contains("+6 Crypt Ghoul"), lines);
        assertTrue(lines.contains("+4% Crypt Ghoul coins"), lines);
        assertTrue(lines.contains("+100% chance for extra XP orbs"), lines);
        assertTrue(lines.contains("+2 SkyBlock XP"), lines);
        assertFalse(lines("CRYPT_GHOUL", 1, 3, 19).contains("MILESTONE"));
        assertTrue(lines("CRYPT_GHOUL", 1, 3, 21).contains("BESTIARY MILESTONE 1➡2"));
    }

    @Test
    void pestsGiveFarmingFortune() {
        String lines = lines("PEST_FLY", 0, 1, 1);

        assertTrue(lines.contains("Farming Fortune"), lines);
        assertTrue(lines.contains("+0.4"), lines);
        assertFalse(lines.contains("Magic Find"), lines);
    }

    @Test
    void theTitleOpensAFamilyWithAnApostropheInItsName() {
        assertTrue(ActionBestiaryLevelUp.levelUpLines(BestiaryRegistry.family("ARACHNE_KEEPER"), 0, 1, 1).get(1)
                .asComponent().toString().contains("/bestiary Arachne's Keeper"));
    }

    private static String lines(String mobId, int oldTier, int newTier, int totalTiers) {
        List<Text> lines = ActionBestiaryLevelUp.levelUpLines(BestiaryRegistry.family(mobId), oldTier, newTier, totalTiers);
        return String.join("\n", lines.stream().map(Text::plain).toList());
    }
}
