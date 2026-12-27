package net.swofty.type.skyblockgeneric.slayer.gear;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.minestom.server.item.ItemStack;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

/** Single-piece bonuses of the Tarantula set and its Primordial upgrade that act outside of a hit. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class TarantulaGear {
    /** Anti-Toxin: the chestplate weakens the Vitality loss from Noxious Paralysis. */
    public static double vitalityLossMultiplier(SkyBlockPlayer player) {
        return switch (typeOf(player.getChestplate())) {
            case TARANTULA_CHESTPLATE -> 0.75;
            case PRIMORDIAL_CHESTPLATE -> 0.5;
            case null, default -> 1;
        };
    }

    /** Brood: the leggings raise the base stats of a Tarantula pet. */
    public static double petStatMultiplier(SkyBlockPlayer player, ItemType pet) {
        if (pet != ItemType.TARANTULA_PET) {
            return 1;
        }
        return switch (typeOf(player.getLeggings())) {
            case TARANTULA_LEGGINGS -> 1.5;
            case PRIMORDIAL_LEGGINGS -> 2;
            case null, default -> 1;
        };
    }

    private static ItemType typeOf(ItemStack piece) {
        return new SkyBlockItem(piece).getAttributeHandler().getPotentialType();
    }
}
