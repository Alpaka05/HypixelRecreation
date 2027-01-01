package net.swofty.type.skyblockgeneric.entity.mob.mobs.slayer.ability;

import net.swofty.type.skyblockgeneric.item.handlers.pet.WispPets;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import net.minestom.server.coordinate.Point;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.entity.Entity;
import net.minestom.server.entity.EntityType;
import net.minestom.server.entity.damage.Damage;
import net.minestom.server.particle.Particle;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.text.Text;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.slayer.SlayerBossMob;
import net.swofty.type.skyblockgeneric.slayer.blaze.ArenaBlocks;
import net.swofty.type.skyblockgeneric.slayer.blaze.FirePillar;
import net.swofty.type.skyblockgeneric.slayer.blaze.FirePits;
import net.swofty.type.skyblockgeneric.slayer.blaze.HellionShield;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.Nullable;

/**
 * The Inferno Demonlord (Blaze slayer), after Hypixel's mechanics as of late 2026:
 * <ul>
 *   <li><b>Immolate</b>: true damage every second to everyone fighting it, rising as the boss loses health.</li>
 *   <li><b>Hellion Shield</b> (II+): only a blaze dagger on the shield's attunement gets through;
 *       8 correct strikes move it on, Ashen → Spirit → Auric → Crystal.</li>
 *   <li><b>Demonsplit</b>: at 50 % (I/II) or at 2/3 and 1/3 (III/IV) the boss leaves and {@link Demonsplit
 *       Quazii and Typhoeus} fight in its place; when both are dead it comes back.</li>
 *   <li><b>Fire Pillars</b> (II from 50 %, III/IV from 2/3): every 20 s the boss charges a fireball for
 *       3.5 s and throws it; the pillar it leaves takes 8 hits within 7 s or explodes.</li>
 *   <li><b>DDR Apocalypse</b> (III+): fire pits right before and after each split, and all the time below 1/3.</li>
 * </ul>
 */
final class InfernoDemonlordAbility extends SlayerAbilitySupport {
    /** Immolate true damage per second at more than 2/3, 1/3 to 2/3, and less than 1/3 health. */
    private static final double[][] IMMOLATE = {{45, 65, 115}, {65, 130, 190}, {80, 160, 320}, {385, 575, 955}};
    private static final double FIRE_PIT_DAMAGE_III = 950;
    private static final double FIRE_PIT_DAMAGE_IV = 2_865;
    private static final double AGGRO_RANGE = 12;
    private static final double FIGHT_RANGE = 40;

    static final int PILLAR_INTERVAL_TICKS = 400;
    static final int PILLAR_CHARGE_TICKS = 70;
    private static final int PILLAR_FLIGHT_TICKS = 10;
    static final int REFORM_TICKS = 20;
    /** A new wave of pits starts as the last one burns out, so there are never more than five. */
    private static final int PIT_WAVE_TICKS = FirePits.WARN_TICKS + FirePits.BURN_TICKS;

    private final Deque<Double> splitsAt = new ArrayDeque<>();
    private final Set<UUID> attackers = ConcurrentHashMap.newKeySet();
    private final List<FirePits> pits = new ArrayList<>();
    private final List<FirePillar> pillars = new ArrayList<>();
    private int tier;
    private ArenaBlocks arena;
    private HellionShield shield;
    private volatile boolean away;
    private @Nullable Demonsplit split;
    private int reformTicks;
    private int ticks;
    private int pillarTicks;
    private int apocalypseTicks;
    private @Nullable Entity fireball;
    private Pos throwFrom;
    private Point landing;

    @Override
    public void onSpawn(SlayerBossMob boss) {
        tier = boss.getProfile().tier().tier().number();
        arena = new ArenaBlocks(boss.getInstance());
        if (tier >= 2) {
            shield = HellionShield.boss();
        }
        if (tier >= 3) {
            splitsAt.add(2D / 3D);
            splitsAt.add(1D / 3D);
        } else {
            splitsAt.add(0.5D);
        }
        refreshShieldLine(boss);
        repeating(boss, 1, 1, () -> tick(boss));
    }

    @Override
    public float modifyIncomingDamage(SlayerBossMob boss, Damage damage, float amount) {
        if (damage.getAttacker() instanceof SkyBlockPlayer player) {
            attackers.add(player.getUuid());
        }
        // On the threshold the boss waits for the split to begin.
        if (away || splitDue(boss)) {
            return 0F;
        }
        float result = shield == null ? amount : shield.apply(boss, damage, amount, null);
        refreshShieldLine(boss);
        // Never skip past a split: a single huge hit stops at the threshold.
        return splitsAt.isEmpty() ? result : Math.min(result, boss.getHealth() - nextSplitHealth(boss));
    }

    @Override
    public void onDeath(SlayerBossMob boss) {
        if (split != null) {
            split.end();
            split = null;
        }
        dropFireball();
        pillars.forEach(FirePillar::remove);
        pillars.clear();
        pits.clear();
        if (arena != null) {
            arena.restoreAll();
        }
    }

    @Nullable Demonsplit split() {
        return split;
    }

    @Nullable HellionShield shield() {
        return shield;
    }

    boolean charging() {
        return fireball != null;
    }

    List<FirePillar> pillars() {
        return pillars;
    }

    List<FirePits> pits() {
        return pits;
    }

    private void tick(SlayerBossMob boss) {
        ticks++;
        tickPits(boss);
        tickPillars(boss);
        if (away) {
            tickSplit(boss);
            return;
        }
        double ratio = healthRatio(boss);
        if (splitDue(boss)) {
            splitsAt.removeFirst();
            beginSplit(boss);
            return;
        }
        if (ticks % 20 == 0) {
            double damage = IMMOLATE[tier - 1][ratio > 2D / 3D ? 0 : ratio > 1D / 3D ? 1 : 2];
            fighters(boss, AGGRO_RANGE).forEach(player -> burn(boss, player, damage));
            particles(boss, Particle.FLAME, 1.1f, 20);
        }
        if (tier == 2 && ratio <= 0.5 || tier >= 3 && ratio <= 2D / 3D) {
            prepareFireball(boss);
        }
        if (tier >= 3 && splitsAt.isEmpty() && apocalypseTicks++ % PIT_WAVE_TICKS == 0) {
            openPits(boss);
        }
    }

    private void beginSplit(SlayerBossMob boss) {
        away = true;
        dropFireball();
        if (tier >= 3) {
            openPits(boss);
        }
        boss.getInstance().playSound(Sound.sound(Key.key("entity.blaze.death"), Sound.Source.HOSTILE, 2f, 0.5f), boss.getPosition());
        split = new Demonsplit(boss, tier, arena, () -> fighters(boss, FIGHT_RANGE));
        boss.setHidden(true);
    }

    private void tickSplit(SlayerBossMob boss) {
        if (split != null) {
            if (split.tick()) {
                return;
            }
            boss.teleport(split.lastDeath());
            split.end();
            split = null;
            reformTicks = REFORM_TICKS;
        }
        if (--reformTicks > 0) {
            return;
        }
        away = false;
        boss.setHidden(false);
        refreshShieldLine(boss);
        // Below the last threshold DDR Apocalypse opens its own first wave.
        if (tier >= 3 && !splitsAt.isEmpty()) {
            openPits(boss);
        }
    }

    /** Every 20 s: a fireball grows above the boss's head for 3.5 s and is thrown. */
    private void prepareFireball(SlayerBossMob boss) {
        pillarTicks++;
        int charge = pillarTicks - PILLAR_INTERVAL_TICKS;
        if (charge < 0) {
            return;
        }
        Pos aboveHead = boss.getPosition().add(0, boss.getBoundingBox().height() + 1.2, 0);
        if (charge == 0) {
            fireball = new Entity(EntityType.FIREBALL);
            fireball.setNoGravity(true);
            fireball.setInstance(boss.getInstance(), aboveHead);
            boss.getInstance().playSound(Sound.sound(Key.key("entity.ghast.warn"), Sound.Source.HOSTILE, 1.5f, 0.6f), aboveHead);
        } else if (charge < PILLAR_CHARGE_TICKS) {
            fireball.teleport(aboveHead);
        } else if (charge == PILLAR_CHARGE_TICKS) {
            throwFrom = aboveHead;
            landing = FirePillar.findLanding(arena, boss.getPosition());
            if (landing == null) {
                dropFireball();
                return;
            }
            boss.getInstance().playSound(Sound.sound(Key.key("entity.ghast.shoot"), Sound.Source.HOSTILE, 1.5f, 0.8f), aboveHead);
        } else if (charge < PILLAR_CHARGE_TICKS + PILLAR_FLIGHT_TICKS) {
            double flown = (charge - PILLAR_CHARGE_TICKS) / (double) PILLAR_FLIGHT_TICKS;
            fireball.teleport(throwFrom.add(new Pos(landing).add(0.5, 0, 0.5).sub(throwFrom).mul(flown)));
        } else {
            dropFireball();
            FirePillar pillar = FirePillar.raise(arena, landing);
            if (pillar != null) {
                pillars.add(pillar);
            }
        }
    }

    /** Takes the charging or flying fireball away and starts the next 20 s. */
    private void dropFireball() {
        if (fireball != null) {
            fireball.remove();
            fireball = null;
            pillarTicks = 0;
        }
    }

    private void tickPillars(SlayerBossMob boss) {
        for (FirePillar pillar : List.copyOf(pillars)) {
            FirePillar.State state = pillar.tick();
            if (state == FirePillar.State.STANDING) {
                continue;
            }
            pillars.remove(pillar);
            if (state == FirePillar.State.EXPLODED) {
                fighters(boss, FIGHT_RANGE).forEach(player -> burn(boss, player, player.getMaxHealth() * 1000D));
            }
        }
    }

    private void openPits(SlayerBossMob boss) {
        SkyBlockPlayer owner = owner(boss);
        pits.add(FirePits.open(arena, owner == null ? boss.getPosition() : owner.getPosition()));
    }

    private void tickPits(SlayerBossMob boss) {
        pits.removeIf(wave -> !wave.tick());
        if (pits.stream().noneMatch(FirePits::burnsNow)) {
            return;
        }
        double damage = tier >= 4 ? FIRE_PIT_DAMAGE_IV : FIRE_PIT_DAMAGE_III;
        for (SkyBlockPlayer player : fighters(boss, FIGHT_RANGE)) {
            if (pits.stream().anyMatch(wave -> wave.burnsNow() && wave.covers(player.getPosition()))) {
                burn(boss, player, damage);
            }
        }
    }

    private void refreshShieldLine(SlayerBossMob boss) {
        boss.setShieldLine(shield == null ? Text.literal("") : shield.line());
    }

    /** The quest's owner and whoever has hit the boss or its demons, as far as they are in range. */
    private List<SkyBlockPlayer> fighters(SlayerBossMob boss, double range) {
        Demonsplit current = split;
        Pos centre = current == null ? boss.getPosition() : current.lastDeath();
        return boss.getInstance() == null ? List.of() : boss.getInstance().getPlayers().stream()
            .filter(SkyBlockPlayer.class::isInstance)
            .map(SkyBlockPlayer.class::cast)
            .filter(player -> player.getUuid().equals(boss.getOwnerUuid()) || attackers.contains(player.getUuid())
                || current != null && (current.quazii().wasDamagedBy(player.getUuid()) || current.typhoeus().wasDamagedBy(player.getUuid())))
            .filter(player -> player.getPosition().distance(centre) <= range)
            .toList();
    }

    /** True damage that True Defense softens, unlike the demons' beam and trail. */
    private static void burn(SlayerBossMob boss, SkyBlockPlayer player, double damage) {
        trueDamage(boss, player, player.reduceTrueDamage(damage, WispPets.trueDefenseAgainst(player, boss)));
    }

    private boolean splitDue(SlayerBossMob boss) {
        return !splitsAt.isEmpty() && boss.getHealth() <= nextSplitHealth(boss);
    }

    /** A float like the health it is compared with: 2/3 of 45M comes out just below 30M as a double. */
    private float nextSplitHealth(SlayerBossMob boss) {
        return (float) (splitsAt.getFirst() * boss.getProfile().tier().bossHealth());
    }
}
