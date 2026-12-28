package net.swofty.type.skyblockgeneric.slayer.gear;

import lombok.RequiredArgsConstructor;
import net.minestom.server.entity.EntityType;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.skyblockgeneric.entity.mob.MobType;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.set.ArmorSetRegistry;
import org.jetbrains.annotations.Nullable;

/** The Spider and Wolf slayer swords and what they do against their prey. */
@RequiredArgsConstructor
public enum SlayerSword {
    RECLUSE_FANG(ItemType.RECLUSE_FANG, false, 1.5, 0),
    TARANTULA_FANG(ItemType.TARANTULA_FANG, false, 2, 15),
    SCORPION_FOIL(ItemType.SCORPION_FOIL, false, 2.5, 30),
    STING(ItemType.STING, false, 3, 45),
    EDIBLE_MACE(ItemType.EDIBLE_MACE, true, 0.5, 15),
    SHAMAN_SWORD(ItemType.SHAMAN_SWORD, true, 1, 30),
    POOCH_SWORD(ItemType.POOCH_SWORD, true, 1.5, 45);

    private static final double ANIMAL_DAMAGE_TAKEN = 0.8;

    private final ItemType item;
    private final boolean wolfSlayer;
    private final double damageBonus;
    private final int combatWisdom;

    public static @Nullable SlayerSword of(SkyBlockItem held) {
        return of(held.getAttributeHandler().getPotentialType());
    }

    public static @Nullable SlayerSword of(@Nullable ItemType type) {
        for (SlayerSword sword : values()) {
            if (sword.item == type) {
                return sword;
            }
        }
        return null;
    }

    public boolean cutsWebs() {
        return !wolfSlayer;
    }

    /** Wolf swords double their bonus with Pack Mentality, in a full Pack, Mastiff or Wolfhound set. */
    public double outgoingMultiplier(SkyBlockMob mob, @Nullable ArmorSetRegistry wornSet) {
        if (!wolfSlayer) {
            return mob.getMobTypes().contains(MobType.ARTHROPOD) ? 1 + damageBonus : 1;
        }
        if (mob.getEntityType() != EntityType.WOLF) {
            return 1;
        }
        boolean packMentality = wornSet == ArmorSetRegistry.PACK || wornSet == ArmorSetRegistry.MASTIFF
                || wornSet == ArmorSetRegistry.WOLFHOUND;
        return 1 + damageBonus * (packMentality ? 2 : 1);
    }

    public double incomingMultiplier(SkyBlockMob mob) {
        return wolfSlayer && mob.getMobTypes().contains(MobType.ANIMAL) ? ANIMAL_DAMAGE_TAKEN : 1;
    }

    public int combatWisdomAgainst(SkyBlockMob mob) {
        return mob.getMobTypes().contains(wolfSlayer ? MobType.ANIMAL : MobType.ARTHROPOD) ? combatWisdom : 0;
    }
}
