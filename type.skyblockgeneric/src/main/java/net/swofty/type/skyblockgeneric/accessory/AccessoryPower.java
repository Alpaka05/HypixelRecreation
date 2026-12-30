package net.swofty.type.skyblockgeneric.accessory;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.item.Rarity;
import net.swofty.type.skyblockgeneric.item.ItemAttributeHandler;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.components.AccessoryComponent;
import net.swofty.type.skyblockgeneric.item.upgrade.ItemModifier;

import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Accessory Power, called Magical Power until July 2026.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class AccessoryPower {
    private static final int POWER_PER_TUNING_POINT = 10;
    private static final int CONTACTS_PER_POWER = 2;
    private static final Comparator<SkyBlockItem> BY_TIER_AND_RARITY = Comparator
            .<SkyBlockItem>comparingInt(item -> AccessoryRegistry.tierOf(typeOf(item)).tier())
            .thenComparing(AccessoryPower::rarityOf);

    /**
     * The accessories that have an effect: the highest tier of every family, and of equal ones the highest rarity.
     */
    public static List<SkyBlockItem> effective(Collection<SkyBlockItem> accessories) {
        Map<String, SkyBlockItem> best = new LinkedHashMap<>();
        for (SkyBlockItem accessory : accessories) {
            if (!isAccessory(accessory)) continue;
            best.merge(AccessoryRegistry.tierOf(typeOf(accessory)).family(), accessory,
                    (current, other) -> BY_TIER_AND_RARITY.compare(other, current) > 0 ? other : current);
        }
        return List.copyOf(best.values());
    }

    public static boolean isAccessory(SkyBlockItem item) {
        return item != null && typeOf(item) != null && item.hasComponent(AccessoryComponent.class);
    }

    /** Whether the accessory may take the place of one of the same family in the Accessory Bag. */
    public static boolean canReplace(SkyBlockItem accessory, SkyBlockItem current) {
        int difference = BY_TIER_AND_RARITY.compare(accessory, current);
        return difference > 0 || difference == 0 && typeOf(accessory) != typeOf(current);
    }

    public static Rarity rarityOf(SkyBlockItem item) {
        ItemAttributeHandler handler = item.getAttributeHandler();
        return handler.isRecombobulated() ? handler.getRarity().upgrade() : handler.getRarity();
    }

    public static int of(Rarity rarity) {
        return switch (rarity) {
            case SPECIAL, VERY_SPECIAL -> 0;
            case COMMON -> 3;
            case UNCOMMON -> 5;
            case RARE -> 8;
            case EPIC -> 12;
            case LEGENDARY -> 16;
            case MYTHIC, ADMIN -> 22;
            case DIVINE -> 28;
        };
    }

    public static int of(SkyBlockItem accessory) {
        return of(rarityOf(accessory)) * AccessoryRegistry.powerMultiplier(typeOf(accessory));
    }

    public static int of(SkyBlockItem accessory, int abiphoneContacts, boolean insideDungeon) {
        ItemType type = typeOf(accessory);
        int power = of(accessory);
        if (AccessoryRegistry.tierOf(type).family().equals(AccessoryRegistry.ABICASE_FAMILY))
            power += abiphoneContacts / CONTACTS_PER_POWER;
        return insideDungeon && AccessoryRegistry.isDungeonAccessory(type) ? power * 2 : power;
    }

    public static int total(Collection<SkyBlockItem> accessories, int abiphoneContacts, boolean insideDungeon) {
        return effective(accessories).stream()
                .mapToInt(accessory -> of(accessory, abiphoneContacts, insideDungeon)).sum();
    }

    /** One point for every 10 Accessory Power and one for every enriched accessory that counts. */
    public static int tuningPoints(Collection<SkyBlockItem> accessories, int accessoryPower) {
        int enrichments = (int) effective(accessories).stream()
                .filter(accessory -> ItemModifier.appliedOf(accessory, ItemModifier.Group.ENRICHMENT) != null).count();
        return accessoryPower / POWER_PER_TUNING_POINT + enrichments;
    }

    public static double statMultiplier(int accessoryPower) {
        return 29.97 * Math.pow(Math.log(0.0019 * accessoryPower + 1), 1.2);
    }

    private static ItemType typeOf(SkyBlockItem item) {
        return item.getAttributeHandler().getPotentialType();
    }
}
