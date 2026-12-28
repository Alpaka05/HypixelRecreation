package net.swofty.type.skyblockgeneric.slayer.blaze;

import net.minestom.server.entity.Entity;
import net.minestom.server.entity.EntityType;
import net.minestom.server.tag.Tag;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.slayer.InfernoDemonMob;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.slayer.SlayerBossMob;
import net.swofty.type.skyblockgeneric.potion.ActiveEffectService;
import net.swofty.type.skyblockgeneric.potion.PotionEffectType;
import net.swofty.type.skyblockgeneric.slayer.SlayerService;
import net.swofty.type.skyblockgeneric.slayer.SlayerType;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.Nullable;

/** The Re-heated Gummy Polar Bear: ordinary Blazes keep out of the fight with the Inferno Demonlord. */
public final class SmolderingPolarization {
    public static final double COMBAT_WISDOM = 10;
    private static final long AFTER_FIGHT_MS = 10_000L;
    private static final Tag<Long> PACIFIED_UNTIL = Tag.Transient("blazes_pacified_until");

    private SmolderingPolarization() {
    }

    public static boolean isBlaze(SkyBlockMob mob) {
        return mob.getEntityType() == EntityType.BLAZE;
    }

    public static boolean pacifies(SkyBlockMob mob, @Nullable Entity target) {
        if (!isBlaze(mob) || mob instanceof SlayerBossMob || mob instanceof InfernoDemonMob) return false;
        if (!(target instanceof SkyBlockPlayer player)) return false;
        if (ActiveEffectService.level(player, PotionEffectType.SMOLDERING_POLARIZATION) == 0) return false;

        long now = System.currentTimeMillis();
        SlayerBossMob boss = SlayerService.activeBoss(player.getUuid());
        if (boss != null && boss.getProfile().type() == SlayerType.INFERNO_DEMONLORD) {
            player.setTag(PACIFIED_UNTIL, now + AFTER_FIGHT_MS);
            return true;
        }
        Long until = player.getTag(PACIFIED_UNTIL);
        return until != null && now < until;
    }
}
