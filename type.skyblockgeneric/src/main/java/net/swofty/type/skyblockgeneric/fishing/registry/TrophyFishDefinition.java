package net.swofty.type.skyblockgeneric.fishing.registry;

import java.util.List;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.item.Rarity;
import net.swofty.commons.text.Text;
import net.swofty.type.skyblockgeneric.fishing.catches.TrophyTier;
import org.jetbrains.annotations.Nullable;

public record TrophyFishDefinition(
    String id,
    String displayName,
    Rarity rarity,
    @Nullable String hint,
    String description,
    List<Integer> fillet,
    double catchChance,
    List<String> regions,
    int requiredFishingLevel,
    long minimumCastTimeMs,
    @Nullable String requiredRodId,
    @Nullable String requiredBaitId,
    @Nullable Double minimumMana,
    @Nullable Double minimumBobberDepth,
    @Nullable Double maximumPlayerDistance,
    @Nullable Double sulphurOreRadius,
    @Nullable Double geyserRadius,
    boolean requiresRecentEruption,
    boolean requiresStarterRodWithoutEnchantments,
    boolean specialGoldenFish,
    String bronzeItemId,
    String silverItemId,
    String goldItemId,
    String diamondItemId
) {
    public ItemType itemType(TrophyTier tier) {
        return ItemType.valueOf(switch (tier) {
            case BRONZE -> bronzeItemId;
            case SILVER -> silverItemId;
            case GOLD -> goldItemId;
            case DIAMOND -> diamondItemId;
        });
    }

    public Text coloredName() {
        return Text.of(id.startsWith("OBFUSCATED") ? "<color:{}><k>{}</k></color>" : "<color:{}>{}</color>", rarity.getColor(), displayName);
    }

    public int filletValue(TrophyTier tier) {
        return fillet.get(tier.ordinal());
    }
}
