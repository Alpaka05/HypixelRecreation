package net.swofty.type.skyblockgeneric.entity.mob.mobs.crimsonisle.miniboss;

import net.minestom.server.coordinate.Point;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.coordinate.Vec;
import net.minestom.server.entity.EntityType;
import net.minestom.server.entity.ai.GoalSelector;
import net.minestom.server.entity.ai.TargetSelector;
import net.minestom.server.entity.ai.target.ClosestEntityTarget;
import net.minestom.server.entity.attribute.Attribute;
import net.minestom.server.entity.damage.Damage;
import net.minestom.server.entity.damage.DamageType;
import net.minestom.server.instance.block.Block;
import net.minestom.server.item.ItemStack;
import net.minestom.server.item.Material;
import net.minestom.server.particle.Particle;
import net.minestom.server.utils.time.TimeUnit;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.skyblockgeneric.entity.mob.MobType;
import net.swofty.type.skyblockgeneric.entity.mob.ai.VanillaMeleeAttackGoal;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.loottable.OtherLoot;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;

public class BladesoulMob extends CrimsonMinibossMob {
    static final double GUARD_HEALTH_BONUS = 12_500_000;
    static final double INVINCIBLE_ABOVE = 100_000_000;
    private static final double SKULL_DAMAGE = 7_500;
    private static final int GUARD_DELAY_TICKS = 200;
    private static final int ATTACK_INTERVAL_TICKS = 100;
    private static final int RING_WARNING_TICKS = 30;
    private static final int RING_SKULLS = 20;

    private final Map<Point, Integer> coalBlocks = new ConcurrentHashMap<>();
    private volatile boolean invincible;
    private int ringAt = -1;

    public BladesoulMob() {
        super(CrimsonMiniboss.BLADESOUL);
    }

    @Override
    public CrimsonMiniboss kind() {
        return CrimsonMiniboss.BLADESOUL;
    }

    @Override
    public void onSpawn() {
        setItemInMainHand(new SkyBlockItem(ItemType.RAGNAROCK_AXE).getItemStack());
    }

    @Override
    public List<GoalSelector> getGoalSelectors() {
        return List.of(new VanillaMeleeAttackGoal(this, 2.5, 20, TimeUnit.SERVER_TICK));
    }

    @Override
    protected float acceptDamage(Damage damage) {
        return invincible ? 0 : super.acceptDamage(damage);
    }

    @Override
    protected void fightTick(int tick) {
        returnToArena();
        tickCoalBlocks(tick);
        tickRing(tick);
        if (tick % ATTACK_INTERVAL_TICKS != 0) return;
        List<SkyBlockPlayer> players = arenaPlayers();
        if (players.isEmpty()) return;
        switch (ThreadLocalRandom.current().nextInt(3)) {
            case 0 -> players.forEach(this::shootSkullAt);
            case 1 -> ringAt = tick + RING_WARNING_TICKS;
            default -> placeCoal(players.get(ThreadLocalRandom.current().nextInt(players.size())), tick);
        }
    }

    private void shootSkullAt(SkyBlockPlayer player) {
        Pos from = getPosition().add(0, getEyeHeight(), 0);
        shootSkull(from, MinibossCombat.aim(from, player));
    }

    private void shootSkull(Pos from, Vec direction) {
        MinibossProjectile.shoot(EntityType.WITHER_SKULL, this, from, direction, 0.8,
                player -> MinibossCombat.strike(this, player, SKULL_DAMAGE));
        MinibossCombat.sound(getInstance(), "entity.wither.shoot", from, 0.6f, 1f);
    }

    private void tickRing(int tick) {
        if (ringAt < 0) return;
        if (tick < ringAt) {
            if (tick % 5 == 0) {
                MinibossCombat.ring(getInstance(), Particle.SMOKE, getPosition(), 3, 24);
                MinibossCombat.sound(getInstance(), "block.note_block.pling", getPosition(), 1f, 0.5f);
            }
            return;
        }
        ringAt = -1;
        Pos from = getPosition().add(0, 0.6, 0);
        for (int i = 0; i < RING_SKULLS; i++) {
            double angle = Math.PI * 2 * i / RING_SKULLS;
            shootSkull(from, new Vec(Math.cos(angle), 0, Math.sin(angle)));
        }
    }

    private void placeCoal(SkyBlockPlayer target, int tick) {
        Point block = target.getPosition().sub(0, 1, 0).asBlockVec();
        if (replaceBlock(block, Block.COAL_BLOCK)) coalBlocks.put(block, tick + GUARD_DELAY_TICKS);
    }

    private void tickCoalBlocks(int tick) {
        coalBlocks.forEach((block, guardAt) -> {
            if (tick >= guardAt) {
                coalBlocks.remove(block);
                restoreBlock(block);
                spawnGuard(new Pos(block.x() + 0.5, block.y() + 1, block.z() + 0.5));
                return;
            }
            if (tick % 20 != 0) return;
            for (SkyBlockPlayer player : arenaPlayers()) {
                if (player.getPosition().sub(0, 0.5, 0).asBlockVec().samePoint(block)) {
                    MinibossCombat.strike(this, player, kind().getDamage());
                }
            }
        });
    }

    private void spawnGuard(Pos position) {
        new WitherGuard(this).setInstance(getInstance(), position);
        synchronized (this) {
            setMaxHealth(getAttributeValue(Attribute.MAX_HEALTH) + GUARD_HEALTH_BONUS);
            setHealth(getHealth() + (float) GUARD_HEALTH_BONUS);
            invincible = isInvincible(invincible, getHealth(), getAttributeValue(Attribute.MAX_HEALTH));
        }
        refreshNameTag();
    }

    private synchronized void guardDied(Damage killingBlow) {
        if (isDead() || isRemoved()) return;
        double maxHealth = getAttributeValue(Attribute.MAX_HEALTH) - GUARD_HEALTH_BONUS;
        double health = getHealth() - GUARD_HEALTH_BONUS;
        invincible = isInvincible(invincible, health, maxHealth);
        if (health <= 0 && killingBlow != null && killingBlow.getAttacker() instanceof SkyBlockPlayer player
                && damage(new Damage(DamageType.MAGIC, null, player, null, getHealth()))) {
            return;
        }
        setHealth((float) Math.max(1, health));
        setMaxHealth(maxHealth);
        refreshNameTag();
    }

    /** Over 100M health Bladesoul turns invincible, and stays so until its maximum health is below 100M. */
    static boolean isInvincible(boolean invincible, double health, double maxHealth) {
        return invincible ? maxHealth >= INVINCIBLE_ABOVE : health > INVINCIBLE_ABOVE;
    }

    static final class WitherGuard extends MinibossSummonMob {
        private static final Stats STATS = new Stats("Wither Guard", "WITHER_DEFENDER_GUARD_200",
                EntityType.WITHER_SKELETON, 245, 5_000_000, 4_000, 180, new OtherLoot(367, 81, 269), true,
                List.of(MobType.SKELETAL, MobType.ARCANE));

        private final BladesoulMob bladesoul;

        WitherGuard(BladesoulMob bladesoul) {
            super(bladesoul, STATS);
            this.bladesoul = bladesoul;
        }

        @Override
        public void onSpawn() {
            setItemInMainHand(ItemStack.of(Material.STONE_SWORD));
        }

        @Override
        public List<GoalSelector> getGoalSelectors() {
            return List.of(new VanillaMeleeAttackGoal(this, 2, 20, TimeUnit.SERVER_TICK));
        }

        @Override
        public List<TargetSelector> getTargetSelectors() {
            return List.of(new ClosestEntityTarget(this, 24,
                    entity -> entity instanceof SkyBlockPlayer player && !player.isDead()
                            && CrimsonMiniboss.BLADESOUL.getArena().contains(player.getPosition())));
        }

        @Override
        protected void summonTick(int tick) {
        }

        @Override
        public void kill() {
            super.kill();
            bladesoul.guardDied(getLastDamageSource());
        }
    }
}
