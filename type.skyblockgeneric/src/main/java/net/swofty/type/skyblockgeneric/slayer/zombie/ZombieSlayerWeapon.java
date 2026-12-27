package net.swofty.type.skyblockgeneric.slayer.zombie;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.skyblockgeneric.entity.mob.MobType;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.utility.HealOverTime;
import org.jetbrains.annotations.Nullable;

/** The sword line from the Undead Sword to the Halberd of the Shredded: extra damage and Combat Wisdom against Undead, health per hit. */
@Getter
@RequiredArgsConstructor
public enum ZombieSlayerWeapon {
    UNDEAD_SWORD(ItemType.UNDEAD_SWORD, 100, 0, 0),
    REVENANT_FALCHION(ItemType.REVENANT_FALCHION, 150, 0, 0),
    REVENANT_SWORD(ItemType.REVENANT_SWORD, 150, 0, 0),
    REAPER_FALCHION(ItemType.REAPER_FALCHION, 200, 10, 45),
    REAPER_SWORD(ItemType.REAPER_SWORD, 200, 10, 45),
    HALBERD_OF_THE_SHREDDED(ItemType.AXE_OF_THE_SHREDDED, 250, 25, 45);

    private final ItemType itemType;
    private final int undeadDamagePercent;
    private final int healthPerHit;
    private final int undeadCombatWisdom;

    public static @Nullable ZombieSlayerWeapon of(@Nullable SkyBlockItem item) {
        return item == null ? null : of(item.getAttributeHandler().getPotentialType());
    }

    public static @Nullable ZombieSlayerWeapon of(@Nullable ItemType itemType) {
        for (ZombieSlayerWeapon weapon : values()) {
            if (weapon.itemType == itemType) {
                return weapon;
            }
        }
        return null;
    }

    public static void onHit(SkyBlockPlayer player, @Nullable SkyBlockItem item) {
        ZombieSlayerWeapon weapon = of(item);
        if (weapon != null && weapon.healthPerHit > 0) {
            HealOverTime.heal(player, weapon.healthPerHit);
        }
    }

    public float modifyDamage(SkyBlockMob target, float damage) {
        return isUndead(target) ? damage * (1F + undeadDamagePercent / 100F) : damage;
    }

    public double bonusCombatXp(SkyBlockMob killed, double combatXp) {
        return isUndead(killed) ? combatXp * undeadCombatWisdom / 100D : 0D;
    }

    private static boolean isUndead(SkyBlockMob mob) {
        return mob.getMobTypes().contains(MobType.UNDEAD);
    }
}
