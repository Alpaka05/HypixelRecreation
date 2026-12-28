package net.swofty.type.skyblockgeneric.slayer.enderman;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import lombok.AllArgsConstructor;
import lombok.Getter;
import net.minestom.server.entity.EntityType;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.Nullable;

/** The Enderman slayer swords. All of their bonuses only work against Endermen. */
@Getter
@AllArgsConstructor
public enum EndermanKatana {
    VOIDWALKER(ItemType.VOIDWALKER_KATANA, 150, 3, 0, 0, 0),
    VOIDEDGE(ItemType.VOIDEDGE_KATANA, 200, 6, 15, 200, 1),
    VORPAL(ItemType.VORPAL_KATANA, 250, 9, 30, 300, 1),
    ATOMSPLIT(ItemType.ATOMSPLIT_KATANA, 300, 12, 45, 400, 2);

    public static final int SOULCRY_TICKS = 80;
    private static final Map<UUID, Soulcry> SOULCRIES = new ConcurrentHashMap<>();

    private final ItemType itemType;
    private final int damageBonusPercent;
    private final int damageReductionPercent;
    private final int combatWisdom;
    private final int soulcryFerocity;
    private final int soulcrySoulflow;

    public static @Nullable EndermanKatana of(ItemType type) {
        for (EndermanKatana katana : values()) {
            if (katana.itemType == type) {
                return katana;
            }
        }
        return null;
    }

    /** The katana the player is holding, if {@code mob} is one it works against. */
    public static @Nullable EndermanKatana against(SkyBlockPlayer player, SkyBlockMob mob) {
        return mob.getEntityType() == EntityType.ENDERMAN
            ? of(new SkyBlockItem(player.getItemInMainHand()).getAttributeHandler().getPotentialType())
            : null;
    }

    public static double combatWisdom(SkyBlockPlayer player, SkyBlockMob mob) {
        EndermanKatana katana = against(player, mob);
        return katana == null ? 0 : katana.combatWisdom;
    }

    public void soulcry(SkyBlockPlayer player) {
        SOULCRIES.put(player.getUuid(), new Soulcry(soulcryFerocity, System.currentTimeMillis() + SOULCRY_TICKS * 50L));
    }

    /** Ferocity from an active Soulcry, which outlasts switching to another weapon. */
    public static double soulcryFerocity(SkyBlockPlayer player, SkyBlockMob mob) {
        Soulcry soulcry = SOULCRIES.get(player.getUuid());
        if (soulcry == null) {
            return 0;
        }
        if (System.currentTimeMillis() >= soulcry.until()) {
            SOULCRIES.remove(player.getUuid(), soulcry);
            return 0;
        }
        return mob.getEntityType() == EntityType.ENDERMAN ? soulcry.ferocity() : 0;
    }

    private record Soulcry(int ferocity, long until) {
    }
}
