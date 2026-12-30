package net.swofty.type.dungeon.entity;

import lombok.RequiredArgsConstructor;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.coordinate.Vec;
import net.minestom.server.entity.Entity;
import net.minestom.server.entity.EntityType;
import net.minestom.server.entity.attribute.Attribute;
import net.minestom.server.entity.damage.EntityDamage;
import net.minestom.server.network.packet.server.play.ParticlePacket;
import net.minestom.server.particle.Particle;
import net.minestom.server.timer.TaskSchedule;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.dungeons.catacombs.mob.CatacombsMobStats.Stats;
import net.swofty.type.dungeon.run.CatacombsGame;
import net.swofty.type.dungeon.user.DungeonPlayer;
import net.swofty.type.skyblockgeneric.event.actions.player.mobdamage.PlayerActionDamagedAttacked;
import net.swofty.type.skyblockgeneric.loottable.BestiaryDropRarity;
import net.swofty.type.skyblockgeneric.loottable.MobLootTable;
import net.swofty.type.skyblockgeneric.loottable.SkyBlockLootTable;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/** Fights with an Aspect of the Dragons, eats Golden Apples and wears the armor of one dragon. */
public final class LostAdventurer extends CatacombsHumanMob {
    private static final int BREATH_TICKS = 100;
    private static final double BREATH_LENGTH = 7.5;
    private static final double BREATH_ANGLE = Math.toRadians(60);
    private static final float BREATH_KNOCKBACK = 0.7F;
    private static final double SUPERIOR_BREATH_MULTIPLIER = 1.5;

    private static final int GOLDEN_APPLES = 4;
    private static final int APPLE_TICKS = 60;
    private static final double LOW_HEALTH = 0.3;
    private static final double FIRST_APPLE_HEAL = 0.2;

    private static final double YOUNG_SPEED_MULTIPLIER = 1.7;
    private static final int LIGHTNING_TICKS = 300;
    private static final double LIGHTNING_RADIUS = 8;
    private static final double LIGHTNING_DAMAGE_SHARE = 0.1;

    @RequiredArgsConstructor
    public enum Armor {
        YOUNG("a0e81ed07dfb0244d56f4d5f2b37553ec026fb4796f0fb0c57a8eb264983e1e0", ItemType.YOUNG_DRAGON_FRAGMENT, 3, 3),
        UNSTABLE("605fc4e2b68c45059afef3999e9a95aa3d8943597a7894e569397d6cf5d1672a", ItemType.UNSTABLE_DRAGON_FRAGMENT, 3, 3),
        HOLY("99cc8ba26793218f6f6491947a1837fd52878701f33f76bbe2883a45aba8ab8f", ItemType.HOLY_DRAGON_FRAGMENT, 3, 3),
        SUPERIOR("1e0329f42192ee7c1a0c704f82dbbbe7c00fbfa3f020c1067a208630b991b988", ItemType.SUPERIOR_DRAGON_FRAGMENT, 2, 1);

        private final String skin;
        private final ItemType fragment;
        private final int maximumFragments;
        private final int weight;

        static Armor random(Random random) {
            List<Armor> weighted = Arrays.stream(values())
                    .flatMap(armor -> Collections.nCopies(armor.weight, armor).stream()).toList();
            return weighted.get(random.nextInt(weighted.size()));
        }
    }

    private final Stats stats;
    private final Armor armor;
    private final double walkSpeed;
    private int ticks;
    private int applesEaten;
    private int nextAppleAt;

    public LostAdventurer(CatacombsGame game, Stats stats, Runnable onDeath) {
        this(game, stats, Armor.random(game.random()), onDeath);
    }

    public LostAdventurer(CatacombsGame game, Stats stats, Armor armor, Runnable onDeath) {
        super(game, stats, stats.displayName(), Behaviour.MELEE, onDeath, armor.skin);
        this.stats = stats;
        this.armor = armor;
        this.walkSpeed = getAttribute(Attribute.MOVEMENT_SPEED).getBaseValue();
    }

    @Override
    public void aiTick(long time) {
        super.aiTick(time);
        if (isFrozen() || isDead()) return;
        ticks++;
        if (ticks % BREATH_TICKS == 0) breathe();
        double share = getHealth() / getAttributeValue(Attribute.MAX_HEALTH);
        if (share < LOW_HEALTH && applesEaten < GOLDEN_APPLES && ticks >= nextAppleAt) eatApple();
        if (armor == Armor.YOUNG && ticks % 20 == 0) {
            getAttribute(Attribute.MOVEMENT_SPEED).setBaseValue(share > 0.5 ? walkSpeed * YOUNG_SPEED_MULTIPLIER : walkSpeed);
        }
        if (armor == Armor.UNSTABLE && ticks % LIGHTNING_TICKS == 0) strikeLightning();
    }

    /** Dragon's Breath, the Dragon Rage of its sword: hits everyone in a cone towards the closest player. */
    private void breathe() {
        List<DungeonPlayer> targets = targetsWithin(BREATH_LENGTH);
        if (targets.isEmpty()) return;
        Vec direction = towards(targets.getFirst());
        double damage = stats.damage() * (armor == Armor.SUPERIOR ? SUPERIOR_BREATH_MULTIPLIER : 1);
        for (DungeonPlayer target : targets) {
            Vec way = towards(target);
            if (!way.isZero() && !direction.isZero() && way.angle(direction) > BREATH_ANGLE / 2) continue;
            PlayerActionDamagedAttacked.hit(this, target, damage);
            target.takeKnockback(BREATH_KNOCKBACK, -way.x(), -way.z());
        }
        Pos mouth = getPosition().add(0, 1.3, 0);
        for (double distance = 1; distance <= BREATH_LENGTH; distance += 0.5) {
            double spread = distance * Math.tan(BREATH_ANGLE / 2) / 2;
            getInstance().sendGroupedPacket(new ParticlePacket(Particle.FLAME, mouth.add(direction.mul(distance)),
                    new Vec(spread, spread / 2, spread), 0, 6));
        }
        getInstance().playSound(Sound.sound(Key.key("entity.ender_dragon.growl"), Sound.Source.HOSTILE, 1F, 1F), getPosition());
    }

    private Vec towards(DungeonPlayer target) {
        Vec way = target.getPosition().sub(getPosition()).asVec().withY(0);
        return way.isZero() ? way : way.normalize();
    }

    private void eatApple() {
        heal(getAttributeValue(Attribute.MAX_HEALTH) * FIRST_APPLE_HEAL / (1 << applesEaten));
        applesEaten++;
        nextAppleAt = ticks + APPLE_TICKS;
        getInstance().playSound(Sound.sound(Key.key("entity.player.burp"), Sound.Source.HOSTILE, 1F, 1F), getPosition());
    }

    private void strikeLightning() {
        for (DungeonPlayer target : targetsWithin(LIGHTNING_RADIUS)) {
            Entity lightning = new Entity(EntityType.LIGHTNING_BOLT);
            lightning.setInstance(getInstance(), target.getPosition());
            lightning.scheduler().scheduleTask(lightning::remove, TaskSchedule.tick(10), TaskSchedule.stop());
            target.damage(new EntityDamage(this,
                    (float) target.reduceTrueDamage(target.getMaxHealth() * LIGHTNING_DAMAGE_SHARE)));
        }
    }

    @Override
    public SkyBlockLootTable getLootTable() {
        return MobLootTable.withPools(getMobID(), MobLootTable.Pool.independent("fragments",
                new MobLootTable.Drop(armor.fragment, 1, armor.maximumFragments, 100, BestiaryDropRarity.RARE)),
                essence(ItemType.DRAGON_ESSENCE));
    }
}
