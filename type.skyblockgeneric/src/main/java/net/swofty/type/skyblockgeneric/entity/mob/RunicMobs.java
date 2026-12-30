package net.swofty.type.skyblockgeneric.entity.mob;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.handlers.accessory.AccessoryGrowth;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.concurrent.ThreadLocalRandom;

/** Now and then an ordinary mob of a region spawns runic. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class RunicMobs {
    static final double HEALTH_MULTIPLIER = 4;
    static final double DAMAGE_MULTIPLIER = 2;
    private static final double SPAWN_CHANCE = 1 / 200D;
    /** Magic Find does not raise it and the drop is not announced. */
    private static final double RUNEBOOK_CHANCE = 1 / 1000D;
    /** Its share of the rune every runic mob drops. The other runes do not exist here yet. */
    private static final double BLOOD_RUNE_CHANCE = 0.14344;

    public static void onRegionSpawn(SkyBlockMob mob) {
        if (ThreadLocalRandom.current().nextDouble() < SPAWN_CHANCE) mob.makeRunic();
    }

    static void reward(SkyBlockPlayer player, SkyBlockMob mob) {
        AccessoryGrowth.count(player, AccessoryGrowth.RUNIC_COUNTERS);
        drop(player, mob, ItemType.BLOOD_RUNE, BLOOD_RUNE_CHANCE);
        drop(player, mob, ItemType.RUNEBOOK, RUNEBOOK_CHANCE);
    }

    private static void drop(SkyBlockPlayer player, SkyBlockMob mob, ItemType type, double chance) {
        if (ThreadLocalRandom.current().nextDouble() < chance) player.giveLoot(new SkyBlockItem(type), 1, mob.getPosition());
    }
}
