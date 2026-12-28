package net.swofty.type.skyblockgeneric.item.set;

import lombok.RequiredArgsConstructor;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.skyblockgeneric.entity.mob.MobType;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.components.ItemRequirementsComponent;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.Nullable;

/** Lava fishing armor, every piece of which fights Magmatic mobs better on its own. */
@RequiredArgsConstructor
public enum MagmaticArmor {
    TROPHY_HUNTER(1.1, 0.95),
    THUNDER(1.2, 0.9),
    MAGMA_LORD(1.3, 0.85);

    private final double damageDealt;
    private final double damageTaken;

    public static double damageDealtMultiplier(SkyBlockPlayer player, SkyBlockMob mob) {
        double multiplier = 1;
        for (SkyBlockItem item : player.getArmor()) {
            MagmaticArmor armor = effective(player, item, mob);
            if (armor != null) multiplier *= armor.damageDealt;
        }
        return multiplier;
    }

    public static double damageTakenMultiplier(SkyBlockPlayer player, SkyBlockMob mob) {
        double multiplier = 1;
        for (SkyBlockItem item : player.getArmor()) {
            MagmaticArmor armor = effective(player, item, mob);
            if (armor != null) multiplier *= armor.damageTaken;
        }
        return multiplier;
    }

    private static @Nullable MagmaticArmor effective(SkyBlockPlayer player, @Nullable SkyBlockItem item, SkyBlockMob mob) {
        if (item == null || !mob.getMobTypes().contains(MobType.MAGMATIC)) return null;
        MagmaticArmor armor = of(item.getAttributeHandler().getPotentialType());
        return armor != null && ItemRequirementsComponent.canUse(item, player) ? armor : null;
    }

    private static @Nullable MagmaticArmor of(@Nullable ItemType type) {
        return switch (type) {
            case TAURUS_HELMET, FLAMING_CHESTPLATE, MOOGMA_LEGGINGS -> TROPHY_HUNTER;
            case THUNDER_HELMET, THUNDER_CHESTPLATE, THUNDER_LEGGINGS, THUNDER_BOOTS -> THUNDER;
            case MAGMA_LORD_HELMET, MAGMA_LORD_CHESTPLATE, MAGMA_LORD_LEGGINGS, MAGMA_LORD_BOOTS -> MAGMA_LORD;
            case null, default -> null;
        };
    }
}
