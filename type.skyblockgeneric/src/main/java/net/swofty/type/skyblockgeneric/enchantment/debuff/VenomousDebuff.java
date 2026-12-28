package net.swofty.type.skyblockgeneric.enchantment.debuff;

import net.minestom.server.MinecraftServer;
import net.minestom.server.entity.attribute.Attribute;
import net.minestom.server.timer.TaskSchedule;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.utility.DamageIndicator;
import net.minestom.server.entity.damage.Damage;
import net.minestom.server.entity.damage.DamageType;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class VenomousDebuff {
    public static final double[] SPEED_REDUCTIONS = new double[]{2, 4, 6, 8, 12, 15, 20};
    public static final double[] DAMAGE_PERCENTAGES = new double[]{0.2, 0.4, 0.6, 0.8, 1.2, 1.6, 2};
    private static final int MAX_STACKS = 40;
    private static final int DURATION_SECONDS = 5;
    private static final Map<UUID, VenomousEffect> activeEffects = new ConcurrentHashMap<>();

    public static void applyVenomous(SkyBlockPlayer player, SkyBlockMob mob, double damageDealt, int level) {
        if (level < 1 || level > 7) return;

        UUID mobId = mob.getUuid();

        VenomousEffect effect = activeEffects.computeIfAbsent(mobId, k -> new VenomousEffect(player, mob));

        int oldHighestLevel = effect.getHighestLevel();

        effect.addStack(damageDealt, level);

        int newHighestLevel = effect.getHighestLevel();
        if (oldHighestLevel != newHighestLevel) {
            applySpeedReduction(mob, newHighestLevel);
        }
    }

    private static void applySpeedReduction(SkyBlockMob mob, int level) {
        double speedReduction = SPEED_REDUCTIONS[level - 1] / 100;

        // Apply Catacombs nerf (-80% effect in Catacombs)
        // TODO: Check if in Catacombs and apply speedReduction *= 0.2;

        double originalSpeed = mobOriginalSpeeds.computeIfAbsent(mob.getUuid(),
                _ -> mob.getAttribute(Attribute.MOVEMENT_SPEED).getBaseValue());
        double reducedSpeed = originalSpeed * (1.0 - speedReduction);

        mob.getAttribute(Attribute.MOVEMENT_SPEED).setBaseValue(reducedSpeed);
    }

    private static final Map<UUID, Double> mobOriginalSpeeds = new ConcurrentHashMap<>();

    public static void resetMobSpeed(SkyBlockMob mob) {
        Double originalSpeed = mobOriginalSpeeds.remove(mob.getUuid());
        if (originalSpeed != null) {
            mob.getAttribute(Attribute.MOVEMENT_SPEED).setBaseValue(originalSpeed);
        }
    }

    private static class VenomousEffect {
        private final SkyBlockPlayer player;
        private final SkyBlockMob mob;
        private final List<VenomStack> stacks = new ArrayList<>();
        private boolean ticking = false;

        public VenomousEffect(SkyBlockPlayer player, SkyBlockMob mob) {
            this.player = player;
            this.mob = mob;
        }

        public void addStack(double damageDealt, int level) {
            if (stacks.size() < MAX_STACKS) {
                VenomStack stack = new VenomStack(damageDealt, level, System.currentTimeMillis());
                stacks.add(stack);

                if (!ticking) {
                    ticking = true;
                    startDamageTicks();
                }
            }
        }

        public int getHighestLevel() {
            return stacks.stream().mapToInt(s -> s.level).max().orElse(0);
        }

        private void startDamageTicks() {
            MinecraftServer.getSchedulerManager().scheduleTask(() -> {
                if (mob.isRemoved() || mob.isDead()) {
                    end();
                    return;
                }

                double totalDamage = 0;
                Iterator<VenomStack> iterator = stacks.iterator();
                while (iterator.hasNext()) {
                    VenomStack stack = iterator.next();
                    long age = (System.currentTimeMillis() - stack.timestamp) / 1000;

                    if (age >= DURATION_SECONDS) {
                        iterator.remove();
                    } else {
                        double damagePercent = stack.damageDealt * DAMAGE_PERCENTAGES[stack.level - 1] / 100;
                        totalDamage += damagePercent;
                    }
                }

                if (totalDamage > 0) {
                    mob.damage(new Damage(DamageType.PLAYER_ATTACK, null, player, player.getPosition(), (float) totalDamage));

                    new DamageIndicator()
                            .damage((float) totalDamage)
                            .pos(mob.getPosition())
                            .critical(false)
                            .display(mob.getInstance());
                }

                if (!stacks.isEmpty()) {
                    startDamageTicks();
                } else {
                    end();
                }
            }, TaskSchedule.seconds(1), TaskSchedule.stop());
        }

        private void end() {
            activeEffects.remove(mob.getUuid(), this);
            resetMobSpeed(mob);
        }
    }

    private static class VenomStack {
        public final double damageDealt;
        public final int level;
        public final long timestamp;

        public VenomStack(double damageDealt, int level, long timestamp) {
            this.damageDealt = damageDealt;
            this.level = level;
            this.timestamp = timestamp;
        }
    }
}
