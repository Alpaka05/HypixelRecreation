package net.swofty.type.skyblockgeneric.item.handlers.necromancy;

import lombok.Getter;
import net.minestom.server.component.DataComponents;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.entity.EntityCreature;
import net.minestom.server.entity.EntityType;
import net.minestom.server.entity.attribute.Attribute;
import net.swofty.commons.StringUtility;
import net.swofty.commons.skyblock.item.attribute.attributes.ItemAttributeSouls.Soul;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.text.Text;
import net.swofty.type.generic.entity.ai.vanilla.VanillaNavigator;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.item.handlers.ability.AbilityDamage;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.utility.AttackService;
import org.jetbrains.annotations.Nullable;

import java.util.Comparator;

/** A summoned monster: follows its owner and trades blows with the closest enemy until one of them is dead. */
@Getter
final class RaisedSoul extends EntityCreature {
    private static final long AFK_MS = 30_000;
    // Hypixel does not publish the numbers below.
    private static final double SEARCH_RADIUS = 12;
    private static final double REACH = 2.5;
    private static final double FOLLOW_DISTANCE = 4;
    private static final double TELEPORT_DISTANCE = 24;
    private static final int ATTACK_TICKS = 20;
    private static final int THINK_TICKS = 5;
    private static final double WALKING_SPEED = 0.25;

    private final SkyBlockPlayer owner;
    private final Soul soul;
    private final VanillaNavigator vanillaNavigator = new VanillaNavigator(this);
    private double remainingHealth;
    private Pos ownerPosition;
    private long ownerMovedAt = System.currentTimeMillis();
    private int age;

    RaisedSoul(SkyBlockPlayer owner, Soul soul) {
        super(EntityType.fromKey(soul.entityType()));
        this.owner = owner;
        this.soul = soul;
        this.remainingHealth = soul.health();
        this.ownerPosition = owner.getPosition();
        getAttribute(Attribute.MOVEMENT_SPEED).setBaseValue(WALKING_SPEED);
        setCustomNameVisible(true);
        updateName();
    }

    @Override
    public void tick(long time) {
        super.tick(time);
        if (isRemoved() || getInstance() == null) return;
        if (owner.isRemoved() || owner.getInstance() != getInstance() || isOwnerAfk()) {
            remove();
            return;
        }
        vanillaNavigator.tick();
        if (++age % THINK_TICKS != 0) return;

        SkyBlockMob enemy = closestEnemy();
        if (enemy == null) {
            follow();
        } else if (getDistanceSquared(enemy) > REACH * REACH) {
            vanillaNavigator.pathTo(enemy.getPosition());
        } else {
            lookAt(enemy);
            if (age % ATTACK_TICKS == 0) fight(enemy);
        }
    }

    private boolean isOwnerAfk() {
        if (!owner.getPosition().samePoint(ownerPosition)) {
            ownerPosition = owner.getPosition();
            ownerMovedAt = System.currentTimeMillis();
        }
        return System.currentTimeMillis() - ownerMovedAt >= AFK_MS;
    }

    private @Nullable SkyBlockMob closestEnemy() {
        return AbilityDamage.mobsWithin(getInstance(), owner.getPosition(), SEARCH_RADIUS).stream()
                .min(Comparator.comparingDouble(this::getDistanceSquared)).orElse(null);
    }

    private void follow() {
        double distance = getDistanceSquared(owner);
        if (distance > TELEPORT_DISTANCE * TELEPORT_DISTANCE) {
            teleport(owner.getPosition());
        } else if (distance > FOLLOW_DISTANCE * FOLLOW_DISTANCE) {
            vanillaNavigator.pathTo(owner.getPosition());
        }
    }

    void fight(SkyBlockMob enemy) {
        swingMainHand();
        double defense = enemy.getBaseStatistics().getOverall(ItemStatistic.DEFENSE) * (1 - enemy.getBrokenDefense());
        AttackService.applyMagicHit(owner, enemy,
                (float) AbilityDamage.afterDefense(soul.damage() * Necromancy.damageMultiplier(owner), defense));
        if (!enemy.isDead()) {
            suffer(enemy.getBaseStatistics().getOverall(ItemStatistic.DAMAGE) * enemy.getDamageMultiplier());
        }
    }

    private void suffer(double damage) {
        remainingHealth -= damage;
        updateName();
        if (remainingHealth > 0) return;
        Necromancy.removeSoul(owner, soul);
        remove();
    }

    private void updateName() {
        set(DataComponents.CUSTOM_NAME, Text.of("<8>[<7>Lv{}<8>] <a>{} {}<f>/<a>{}<c>❤", soul.level(), soul.name(),
                StringUtility.commaify(Math.round(Math.max(0, remainingHealth))),
                StringUtility.commaify(Math.round(soul.health()))).asComponent());
    }

    @Override
    public void remove() {
        Necromancy.forget(owner, this);
        super.remove();
    }
}
