package net.swofty.type.skyblockgeneric.entity.mob.mobs.crimsonisle.miniboss;

import net.kyori.adventure.util.RGBLike;
import net.minestom.server.color.Color;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.coordinate.Vec;
import net.minestom.server.entity.EntityType;
import net.minestom.server.entity.ai.GoalSelector;
import net.minestom.server.entity.damage.Damage;
import net.minestom.server.particle.Particle;
import net.minestom.server.utils.time.TimeUnit;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentType;
import net.swofty.type.skyblockgeneric.enchantment.SkyBlockEnchantment;
import net.swofty.type.skyblockgeneric.entity.mob.ai.VanillaMeleeAttackGoal;
import net.swofty.type.skyblockgeneric.entity.mob.impl.MobPlayerSkin;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.loottable.SkyBlockLootTable;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class BarbarianDukeMob extends CrimsonMinibossMob implements MobPlayerSkin {
    private static final RGBLike PURPLE = new Color(170, 0, 170);
    private static final double FLAME_DOMAIN_RADIUS = 9;
    private static final double LEAP_RADIUS = 4;
    private static final double LEAP_RADIUS_OUTSIDE_DOMAIN = 13;
    private static final int LEAP_WARNING_TICKS = 20;
    private static final int STUN_TICKS = 60;
    private static final double FIST_RANGE = 5;
    private static final int FIST_INTERVAL_TICKS = 160;
    private static final int FISTS = 12;

    private int nextLeap = leapInterval(1);
    private int nextFists = FIST_INTERVAL_TICKS;
    private volatile Leap leap;
    private double leapRadius;
    private int leapStart;

    public BarbarianDukeMob() {
        super(CrimsonMiniboss.BARBARIAN_DUKE_X);
    }

    @Override
    public CrimsonMiniboss kind() {
        return CrimsonMiniboss.BARBARIAN_DUKE_X;
    }

    @Override
    public List<GoalSelector> getGoalSelectors() {
        return List.of(new VanillaMeleeAttackGoal(this, 2.5, 20, TimeUnit.SERVER_TICK));
    }

    @Override
    protected float acceptDamage(Damage damage) {
        return isInFlameDomain() ? damage.getAmount() : 0;
    }

    private boolean isInFlameDomain() {
        return MinibossCombat.horizontalDistance(getPosition(), kind().getSpawn()) <= FLAME_DOMAIN_RADIUS;
    }

    @Override
    public void aiTick(long time) {
        if (leap == null) super.aiTick(time);
    }

    @Override
    protected void fightTick(int tick) {
        List<SkyBlockPlayer> players = arenaPlayers();
        if (tick % 10 == 0 && !players.isEmpty()) {
            MinibossCombat.ring(getInstance(), Particle.FLAME, kind().getSpawn(), FLAME_DOMAIN_RADIUS, 48);
        }
        if (leap != null) {
            tickLeap(tick);
            return;
        }
        returnToArena();
        if (players.isEmpty()) return;
        if (tick >= nextLeap) {
            startLeap(players.get(ThreadLocalRandom.current().nextInt(players.size())), tick);
        } else if (tick >= nextFists
                && !MinibossCombat.playersNear(getInstance(), getPosition(), FIST_RANGE).isEmpty()) {
            nextFists = tick + FIST_INTERVAL_TICKS;
            shootFists();
        }
    }

    private void startLeap(SkyBlockPlayer target, int tick) {
        getVanillaNavigator().stop();
        setVelocity(Vec.ZERO);
        Pos spot = kind().getArena().clamp(target.getPosition(), 1);
        Pos landing = spot.withY(floorAt(spot, kind().getSpawn().y()));
        leapRadius = isInFlameDomain() ? LEAP_RADIUS : LEAP_RADIUS_OUTSIDE_DOMAIN;
        leapStart = tick + LEAP_WARNING_TICKS;
        setHasPhysics(false);
        setNoGravity(true);
        leap = new Leap(getPosition(), landing, 8, leapDuration(healthRatio()));
    }

    private void tickLeap(int tick) {
        Leap current = leap;
        if (tick % 4 == 0) {
            MinibossCombat.ring(getInstance(), Particle.DUST.withProperties(PURPLE, 1.5f), current.to(), leapRadius, 40);
        }
        int airborne = tick - leapStart;
        if (airborne < 0) return;
        refreshPosition(current.at(airborne));
        if (airborne < current.duration()) return;

        setHasPhysics(true);
        setNoGravity(false);
        leap = null;
        nextLeap = tick + leapInterval(healthRatio());
        MinibossCombat.particles(getInstance(), Particle.EXPLOSION, getPosition(), leapRadius / 2, 10);
        MinibossCombat.sound(getInstance(), "entity.generic.explode", getPosition(), 1f, 0.8f);
        for (SkyBlockPlayer player : arenaPlayers()) {
            if (MinibossCombat.horizontalDistance(player.getPosition(), current.to()) > leapRadius) continue;
            MinibossCombat.slow(player, 1_000, STUN_TICKS);
            MinibossCombat.strikeTrue(this, player, player.getMaxHealth() / 2);
        }
    }

    /** Leaps come more often and fly faster the less health the Duke has left. */
    static int leapInterval(double healthRatio) {
        return (int) Math.round(80 + 120 * healthRatio);
    }

    static int leapDuration(double healthRatio) {
        return (int) Math.round(10 + 10 * healthRatio);
    }

    private void shootFists() {
        Pos from = getPosition().add(0, 1, 0);
        for (int i = 0; i < FISTS; i++) {
            double angle = Math.PI * 2 * i / FISTS;
            MinibossProjectile.shoot(EntityType.SMALL_FIREBALL, this, from,
                    new Vec(Math.cos(angle), 0, Math.sin(angle)), 0.7,
                    player -> MinibossCombat.strike(this, player, kind().getDamage()));
        }
        MinibossCombat.sound(getInstance(), "entity.blaze.shoot", from, 1f, 0.7f);
    }

    @Override
    protected SkyBlockItem createLoot(SkyBlockLootTable.LootRecord drop) {
        SkyBlockItem item = super.createLoot(drop);
        if (drop.getItemType() == ItemType.ENCHANTED_BOOK) {
            item.getAttributeHandler().addEnchantment(new SkyBlockEnchantment(EnchantmentType.VICIOUS, 3));
        }
        return item;
    }

    @Override public String getSkinTexture() { return null; }
    @Override public String getSkinSignature() { return null; }
}
