package net.swofty.type.garden.visitor;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.garden.gui.GardenGuiSupport;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.Nullable;

import java.util.Map;

/** Different mayors whose offers a player accepted themselves earn better and better Voter's Badges. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class VoterBadges {
    private static final String MAYOR_PREFIX = "mayor_";
    private static final String COUNTER_PREFIX = "mayor_offers_";

    public static void onOfferAccepted(SkyBlockPlayer player, String visitorId) {
        if (!visitorId.toLowerCase().startsWith(MAYOR_PREFIX)) return;
        Map<String, Long> counters = GardenGuiSupport.personal(player).getVisitorRequirementCounters();
        if (counters.merge(COUNTER_PREFIX + visitorId.toLowerCase(), 1L, Long::sum) > 1) return;

        ItemType badge = badgeFor(counters.keySet().stream().filter(key -> key.startsWith(COUNTER_PREFIX)).count());
        if (badge == null) return;
        player.addAndUpdateItem(badge);
        player.sendMessage("<7>You have received a <color:{}>{}<7>!", badge.rarity.getColor(), badge.getDisplayName());
    }

    static @Nullable ItemType badgeFor(long differentMayors) {
        return switch ((int) differentMayors) {
            case 1 -> ItemType.VOTER_BADGE;
            case 3 -> ItemType.VOTER_BADGE_VIP;
            case 5 -> ItemType.VOTER_BADGE_ELITE;
            case 8 -> ItemType.VOTER_BADGE_SUPREME;
            default -> null;
        };
    }
}
