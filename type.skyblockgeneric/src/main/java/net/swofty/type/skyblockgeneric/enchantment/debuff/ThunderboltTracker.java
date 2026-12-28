package net.swofty.type.skyblockgeneric.enchantment.debuff;

import net.minestom.server.coordinate.Pos;
import net.minestom.server.entity.EntityType;
import net.minestom.server.entity.LivingEntity;
import net.minestom.server.entity.damage.Damage;
import net.minestom.server.entity.damage.DamageType;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.utility.DamageIndicator;
import net.swofty.type.skyblockgeneric.utility.HitType;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;


public class ThunderboltTracker {

    public static final double[] THUNDERBOLT_PERCENTAGES = new double[]{4, 8, 12, 16, 20, 25, 30};
    public static final double[] THUNDERLORD_PERCENTAGES = new double[]{8, 16, 24, 32, 40, 50, 60};

    private static final int HITS_PER_LIGHTNING = 3;
    private static final int THUNDERBOLT_TARGETS = 10;
    private static final double THUNDERBOLT_RADIUS = 2;

    // Map<playerId, Map<mobId, hitCount>> - tracks hits per mob per player
    private static final Map<UUID, Map<UUID, Integer>> playerMobHitCounters = new ConcurrentHashMap<>();

    public enum LightningType {
        THUNDERBOLT,
        THUNDERLORD
    }

    public static void registerHit(SkyBlockPlayer player, LivingEntity target, double damageDealt, int level, LightningType type) {
        if (level < 1 || level > 7) return;
        if (!(target instanceof SkyBlockMob)) return;

        UUID playerId = player.getUuid();
        UUID mobId = target.getUuid();

        // Get or create the player's mob hit counter map
        Map<UUID, Integer> mobCounters = playerMobHitCounters.computeIfAbsent(playerId, k -> new ConcurrentHashMap<>());

        // Increment hit counter for this specific mob
        int currentHits = mobCounters.getOrDefault(mobId, 0);
        currentHits++;

        if (currentHits >= HITS_PER_LIGHTNING) {
            triggerLightningStrike(player, target, damageDealt, level, type);
            mobCounters.remove(mobId); // Reset counter for this mob
        } else {
            mobCounters.put(mobId, currentHits);
        }
    }

    private static void triggerLightningStrike(SkyBlockPlayer player, LivingEntity originalTarget, double baseDamage, int level, LightningType type) {
        if (!(originalTarget instanceof SkyBlockMob)) return;

        double[] percentages = type == LightningType.THUNDERBOLT ? THUNDERBOLT_PERCENTAGES : THUNDERLORD_PERCENTAGES;
        float lightningDamage = (float) (baseDamage * percentages[level - 1] / 100);
        if (lightningDamage <= 0 || originalTarget.getInstance() == null) return;

        for (LivingEntity target : struckBy(type, originalTarget)) {
            Pos position = target.getPosition();
            target.damage(HitType.ENCHANTMENT.mark(new Damage(DamageType.PLAYER_ATTACK, player, player, player.getPosition(), lightningDamage)));
            new DamageIndicator().damage(lightningDamage).pos(position).critical(false).display(originalTarget.getInstance());
        }

        LivingEntity lightningBolt = new LivingEntity(EntityType.LIGHTNING_BOLT);
        lightningBolt.setInstance(originalTarget.getInstance(), originalTarget.getPosition());
        lightningBolt.scheduleRemove(java.time.Duration.ofSeconds(1));
    }

    private static List<LivingEntity> struckBy(LightningType type, LivingEntity originalTarget) {
        if (type == LightningType.THUNDERLORD) return List.of(originalTarget);
        return Stream.concat(Stream.of(originalTarget),
                originalTarget.getInstance().getNearbyEntities(originalTarget.getPosition(), THUNDERBOLT_RADIUS).stream()
                        .filter(entity -> entity != originalTarget)
                        .filter(SkyBlockMob.class::isInstance)
                        .map(LivingEntity.class::cast)
                        .filter(mob -> !mob.isDead()))
                .limit(THUNDERBOLT_TARGETS)
                .toList();
    }

    /**
     * Cleans up hit counters for a specific mob (call when mob dies or is removed)
     */
    public static void cleanupMobCounters(UUID mobId) {
        for (Map<UUID, Integer> mobCounters : playerMobHitCounters.values()) {
            mobCounters.remove(mobId);
        }
    }

}

