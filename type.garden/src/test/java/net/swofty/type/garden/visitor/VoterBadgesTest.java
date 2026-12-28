package net.swofty.type.garden.visitor;

import net.swofty.commons.skyblock.item.ItemType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class VoterBadgesTest {
    @Test
    void theBadgeImprovesWithTheThirdFifthAndEighthMayor() {
        assertEquals(ItemType.VOTER_BADGE, VoterBadges.badgeFor(1));
        assertNull(VoterBadges.badgeFor(2));
        assertEquals(ItemType.VOTER_BADGE_VIP, VoterBadges.badgeFor(3));
        assertEquals(ItemType.VOTER_BADGE_ELITE, VoterBadges.badgeFor(5));
        assertEquals(ItemType.VOTER_BADGE_SUPREME, VoterBadges.badgeFor(8));
    }
}
