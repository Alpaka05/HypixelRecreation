package net.swofty.type.skyblockgeneric.seasonal;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.skyblockgeneric.entity.mob.MobType;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.concurrent.ThreadLocalRandom;

/** What every type of mob drops during the Year of the Witch. */
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public enum WitchIngredients {
    FESTERING_FLY(ItemType.FESTERING_FLY, MobType.UNDEAD, 0.05),
    FROG_LEGS(ItemType.FROG_LEGS, MobType.ANIMAL, 0.05),
    VOID_OOZE(ItemType.VOID_OOZE, MobType.ENDER, 0.05),
    SMOLDERING_EMBERS(ItemType.SMOLDERING_EMBERS, MobType.INFERNAL, 0.05),
    SPELL_SOOT(ItemType.SPELL_SOOT, MobType.ARCANE, 0.05),
    GELATINOUS_GLOOP(ItemType.GELATINOUS_GLOOP, MobType.CUBIC, 0.05);

    final ItemType item;
    final MobType mobType;
    final double chance;

    public static void roll(SkyBlockPlayer player, SkyBlockMob mob) {
        for (WitchIngredients ingredient : values()) {
            if (mob.getMobTypes().contains(ingredient.mobType)
                    && ThreadLocalRandom.current().nextDouble() < ingredient.chance) {
                player.giveLoot(new SkyBlockItem(ingredient.item), 1, mob.getPosition());
            }
        }
    }
}
