package net.swofty.type.skyblockgeneric.entity.mob.mobs.slayer.ability;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.coordinate.Vec;
import net.minestom.server.entity.EntityType;
import net.minestom.server.entity.damage.Damage;
import net.minestom.server.entity.damage.DamageType;
import net.minestom.server.particle.Particle;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.slayer.SlayerBossMob;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.slayer.SlayerBossRider;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.slayer.gear.TarantulaGear;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.user.statistics.TemporaryConditionalStatistic;
import org.jetbrains.annotations.Nullable;

/**
 * The Tarantula Broodfather (Spider slayer), after Hypixel's mechanics as of late 2026:
 * <ul>
 *   <li><b>Backstab</b>: leaps behind its target for a stronger hit.</li>
 *   <li><b>Noxious Paralysis</b> (II+): lowers the owner's Vitality and Speed while the boss lives;
 *       V also takes away Absorption.</li>
 *   <li><b>Web of Lies</b> (III+): at 66 % and 33 %, see {@link WebOfLies}.</li>
 *   <li><b>Bat Barrage</b> (IV+): hordes of bats that each eat away at the owner's health.</li>
 *   <li><b>Till Death Do Us Part</b> (V): instead of dying it becomes the Conjoined Brood with twice
 *       the stats, which keeps only Backstab and Noxious Paralysis.</li>
 * </ul>
 */
final class TarantulaBroodfatherAbility extends LeapingSlayerAbility {
    static final double[] BACKSTAB_BONUS = {0.2, 0.3, 0.4, 0.6, 0.8};
    static final int[] VITALITY_LOSS = {0, 15, 30, 50, 75};
    static final int[] SPEED_LOSS = {0, 10, 25, 50, 75};
    static final SlayerBossMob.Form CONJOINED_BROOD =
        new SlayerBossMob.Form("Conjoined Brood", 446, 20_000_000, 4_400);

    private static final double BACKSTAB_REACH = 3.5;
    /* Hypixel does not publish these. */
    private static final int BACKSTAB_INTERVAL_TICKS = 100;
    private static final int BARRAGE_INTERVAL_TICKS = 400;
    private static final int BATS_PER_BARRAGE = 5;
    private static final int MAX_BATS = 10;
    private static final double NATURAL_HEAL_PER_SECOND = 0.005;

    private final SlayerBossRider rider = new SlayerBossRider(EntityType.CAVE_SPIDER);
    private final Deque<Double> websAt = new ArrayDeque<>();
    private final List<PrimordialBatMob> bats = new CopyOnWriteArrayList<>();
    private volatile boolean webbing;
    private volatile boolean conjoined;
    private @Nullable WebOfLies web;

    @Override
    public void onSpawn(SlayerBossMob boss) {
        rider.setBoss(boss);
        boss.addPassenger(rider);

        int tier = tier(boss);
        if (tier >= 3) {
            websAt.add(0.66);
            websAt.add(0.33);
        }
        SkyBlockPlayer owner = owner(boss);
        if (tier >= 2 && owner != null) {
            paralyse(boss, owner, tier);
        }

        repeating(boss, 20, 20, () -> everySecond(boss, tier));
        repeating(boss, BACKSTAB_INTERVAL_TICKS, BACKSTAB_INTERVAL_TICKS, () -> backstab(boss, tier));
        if (tier >= 4) {
            repeating(boss, BARRAGE_INTERVAL_TICKS / 2, BARRAGE_INTERVAL_TICKS, () -> batBarrage(boss, tier));
        }
    }

    @Override
    public float modifyIncomingDamage(SlayerBossMob boss, Damage damage, float amount) {
        if (damage.getType().equals(DamageType.MAGIC) && resistsMagic(boss, damage)) {
            return 0F;
        }
        if (webbing) {
            if (damage.getAttacker() instanceof SkyBlockPlayer attacker) {
                attacker.sendMessage("<c>You need to kill the Broodfather's hatchlings before it can be damaged again!");
            }
            return 0F;
        }
        Double nextWeb = websAt.peek();
        if (nextWeb != null) {
            double floor = nextWeb * maxHealth(boss);
            if (boss.getHealth() - amount <= floor) {
                websAt.poll();
                webbing = true;
                delayed(boss, 1, () -> webOfLies(boss));
                return stopAt(boss, amount, floor);
            }
        }
        if (tier(boss) >= 5 && !conjoined && amount >= boss.getHealth()) {
            conjoin(boss);
            return 0F;
        }
        return amount;
    }

    @Override
    public void onDeath(SlayerBossMob boss) {
        rider.remove();
        endWeb();
        bats.forEach(PrimordialBatMob::despawnQuietly);
        bats.clear();
    }

    boolean isWebbing() {
        return webbing;
    }

    private boolean resistsMagic(SlayerBossMob boss, Damage damage) {
        if (tier(boss) >= 5 || !livingBats().isEmpty()) {
            return true;
        }
        if (!(damage.getAttacker() instanceof SkyBlockPlayer attacker)) {
            return false;
        }
        ItemType held = new SkyBlockItem(attacker.getItemInMainHand()).getAttributeHandler().getPotentialType();
        return held == ItemType.ASPECT_OF_THE_DRAGON || held == ItemType.ICE_SPRAY_WAND;
    }

    private void everySecond(SlayerBossMob boss, int tier) {
        SkyBlockPlayer owner = owner(boss);
        if (web != null) {
            if (web.tick()) {
                endWeb();
            }
        } else if (!webbing) {
            keepPressure(boss);
        }
        if (tier >= 5 && !conjoined) {
            heal(boss, maxHealth(boss) * NATURAL_HEAL_PER_SECOND);
        }
        if (owner == null) {
            return;
        }
        if (tier >= 5) {
            owner.setAdditionalHearts(0F);
        }
        int alive = livingBats().size();
        if (alive > 0) {
            hit(boss, owner, owner.getMaxHealth() * batShare(tier) * alive);
        }
    }

    /** The share of the owner's max health each living bat takes per second. */
    static double batShare(int tier) {
        return tier >= 5 ? 0.002 : 0.001;
    }

    private void paralyse(SlayerBossMob boss, SkyBlockPlayer owner, int tier) {
        owner.getStatistics().boostStatistic(TemporaryConditionalStatistic.builder()
            .withStatistics(player -> ItemStatistics.builder()
                .withBase(ItemStatistic.VITALITY, -VITALITY_LOSS[tier - 1] * TarantulaGear.vitalityLossMultiplier(player))
                .withBase(ItemStatistic.SPEED, (double) -SPEED_LOSS[tier - 1])
                .build())
            .withExpiry(player -> !boss.isRemoved() && !boss.isDead() && player.getInstance() == boss.getInstance())
            .build());
    }

    private void backstab(SlayerBossMob boss, int tier) {
        SkyBlockPlayer owner = owner(boss);
        if (owner == null || webbing) {
            return;
        }
        Vec facing = owner.getPosition().direction().withY(0);
        Pos behind = owner.getPosition().sub(facing.isZero() ? Vec.ZERO : facing.normalize().mul(1.5));
        boss.setFrozen(true);
        leap(boss, behind);
        delayed(boss, LEAP_TICKS, () -> {
            if (webbing) {
                return;
            }
            boss.setFrozen(false);
            double damage = boss.getBaseStatistics().getOverall(ItemStatistic.DAMAGE) * (1 + BACKSTAB_BONUS[tier - 1]);
            nearbyPlayers(boss, BACKSTAB_REACH).forEach(player -> hit(boss, player, damage));
        });
    }

    private void webOfLies(SlayerBossMob boss) {
        double angle = Math.random() * 2 * Math.PI;
        boss.setFrozen(true);
        leap(boss, boss.getPosition().add(Math.cos(angle) * 4, 0, Math.sin(angle) * 4));
        delayed(boss, LEAP_TICKS, () -> {
            web = new WebOfLies(boss, tier(boss));
            web.start();
            particles(boss, Particle.ITEM_COBWEB, 1.5f, 40);
        });
    }

    private void endWeb() {
        WebOfLies ending = web;
        web = null;
        webbing = false;
        if (ending != null) {
            ending.end();
        }
    }

    private void batBarrage(SlayerBossMob boss, int tier) {
        if (conjoined || boss.getInstance() == null) {
            return;
        }
        int spawning = Math.min(BATS_PER_BARRAGE, MAX_BATS - livingBats().size());
        for (int i = 0; i < spawning; i++) {
            PrimordialBatMob bat = new PrimordialBatMob(boss.getOwnerUuid(), tier >= 5);
            bats.add(bat);
            bat.setInstance(boss.getInstance(), boss.getPosition().add(Math.random() * 4 - 2, 2, Math.random() * 4 - 2));
        }
    }

    private List<PrimordialBatMob> livingBats() {
        bats.removeIf(bat -> bat.isDead() || bat.isRemoved());
        return bats;
    }

    private void conjoin(SlayerBossMob boss) {
        conjoined = true;
        websAt.clear();
        bats.forEach(PrimordialBatMob::despawnQuietly);
        bats.clear();
        boss.transform(CONJOINED_BROOD);
        particles(boss, Particle.EXPLOSION, 1.2f, 6);
    }
}
