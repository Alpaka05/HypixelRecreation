package net.swofty.type.skyblockgeneric.potion;

import java.util.Set;
import lombok.Getter;
import net.swofty.commons.skyblock.item.ItemType;
import org.jetbrains.annotations.Nullable;

/** Drinks brewed with in place of an Awkward Potion. Each strengthens one value of the potions it goes with. */
@Getter
public enum Brew {
    CHEAP_COFFEE(PotionEffectType.SPEED, PotionEffectType.ADRENALINE, PotionEffectType.AGILITY, PotionEffectType.RABBIT),
    DECENT_COFFEE(PotionEffectType.SPEED, PotionEffectType.ADRENALINE, PotionEffectType.AGILITY, PotionEffectType.RABBIT),
    BLACK_COFFEE(PotionEffectType.SPEED, PotionEffectType.ADRENALINE, PotionEffectType.AGILITY, PotionEffectType.RABBIT),
    TEPID_GREEN_TEA(PotionEffectType.RESISTANCE),
    PULPOUS_ORANGE_JUICE(PotionEffectType.ABSORPTION, PotionEffectType.HEALING, PotionEffectType.REGENERATION, PotionEffectType.STAMINA),
    BITTER_ICE_TEA(PotionEffectType.EXPERIENCE, PotionEffectType.MANA, PotionEffectType.STAMINA),
    KNOCKOFF_COLA(PotionEffectType.STRENGTH),
    TUTTI_FRUTTI_POISON(PotionEffectType.ARCHERY),
    DR_PAPER(PotionEffectType.ABSORPTION),
    SLAYER_ENERGY_DRINK(PotionEffectType.RESISTANCE),
    VIKING_TEAR(PotionEffectType.EXPERIENCE);

    private final Set<PotionEffectType> potions;

    Brew(PotionEffectType... potions) {
        this.potions = Set.of(potions);
    }

    public static @Nullable Brew of(@Nullable ItemType type) {
        return type == null ? null : fromName(type.name());
    }

    public static @Nullable Brew fromName(@Nullable String name) {
        for (Brew brew : values()) {
            if (brew.name().equals(name)) return brew;
        }
        return null;
    }
}
