package net.swofty.type.skyblockgeneric.item.handlers.ability.abilities;

import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import net.minestom.server.MinecraftServer;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.coordinate.Vec;
import net.minestom.server.entity.LivingEntity;
import net.minestom.server.entity.damage.DamageType;
import net.minestom.server.instance.Instance;
import net.minestom.server.instance.block.Block;
import net.minestom.server.network.packet.server.play.ParticlePacket;
import net.minestom.server.particle.Particle;
import net.minestom.server.tag.Tag;
import net.minestom.server.timer.TaskSchedule;
import net.swofty.commons.StringUtility;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.handlers.ability.AbilityRegistry;
import net.swofty.type.skyblockgeneric.item.handlers.ability.RegisteredAbility;
import net.swofty.type.skyblockgeneric.item.handlers.ability.RegisteredAbility.AbilityActivation;
import net.swofty.type.skyblockgeneric.item.handlers.equipment.CrimsonEquipment;
import net.swofty.type.skyblockgeneric.item.set.effects.BerserkerBerserkEffect;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.user.statistics.TemporaryStatistic;
import net.swofty.type.skyblockgeneric.utility.AbilityDamage;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.ToDoubleFunction;

/** The abilities of the weapons found on the Crimson Isle. */
public final class CrimsonWeapons {
    private static final Tag<Long> HELLSTORM_UNTIL = Tag.Transient("hellstorm-until");
    private static final Tag<Long> ENRAGED_UNTIL = Tag.Transient("enraged-until");
    private static final Tag<Long> FIRE_VEIL_UNTIL = Tag.Transient("fire-veil-until");
    private static final Tag<Long> LAST_DAMAGED = Tag.Transient("last-damaged-by-mob");
    private static final double ALLY_RANGE = 10;

    private CrimsonWeapons() {
    }

    public static void registerAll() {
        register("EXPLODE", "Explode", "<7>Creates an explosion around you dealing <c>24,000 <7>damage and setting all mobs on fire in a 4 block radius over <a>1s<7>.",
                30 * 20, new HealthManaCost(100, _ -> 1000, "1,000"), CrimsonWeapons::explode);
        register("HELLSTORM", "Hellstorm", "<7>Gain <c>5 Ability Damage<7>, but take double damage for <e>30s<7>.",
                30 * 20, new RegisteredAbility.AbilityManaCost(100), (player, _) -> {
                    boost(player, "Hellstorm", 30, ItemStatistics.builder().withBase(ItemStatistic.ABILITY_DAMAGE, 5D).build());
                    player.setTag(HELLSTORM_UNTIL, System.currentTimeMillis() + 30_000);
                });
        register("FIRESTORM", "Firestorm", "<7>Shoots a projectile that on impact creates a firestorm, dealing up to <c>42,000 <7>damage over <a>10 seconds <7>to mobs in a <a>7 <7>block radius.",
                20 * 20, new RegisteredAbility.AbilityManaCost(1000), (player, _) -> shootFirestorm(player));
        register("FIRE_FREEZE", "Fire Freeze", "<7>Creates a circle with a radius of <a>5 blocks<7>. After <a>5s<7>, all mobs inside are frozen for <a>10s<7>.",
                10 * 20, new RegisteredAbility.AbilityManaCost(500), (player, _) -> fireFreeze(player));
        register("FIRE_VEIL", "Fire Veil", "<7>Creates a veil of fire around you for <a>5s<7>, dealing <c>15,000 <7>damage per second to mobs within.",
                20, new RegisteredAbility.AbilityManaCost(300), (player, _) -> fireVeil(player));
        register("RAGNAROCK", "Ragnarock", "<7>Begin a channel. After not taking damage for <a>3s<7>, gain <a>1.5x <7>this weapon's <c>❁ Strength <7>for <a>10s<7>.",
                20 * 20, new RegisteredAbility.AbilityManaCost(500), CrimsonWeapons::ragnarock);
        register("ENRAGE", "Enrage", "<7>Taunt enemies in a <a>10 block <7>radius and reduce their damage against you by <c>10% <7>for <a>10s<7>.",
                20 * 20, new HealthManaCost(500, player -> player.getMaxHealth() * 0.1, "10%"), (player, _) -> {
                    AbilityDamage.nearbyMobs(player.getInstance(), player.getPosition(), 10).forEach(mob -> mob.setTarget(player));
                    player.setTag(ENRAGED_UNTIL, System.currentTimeMillis() + 10_000);
                });
        register("LIFE_BLOOD", "Life Blood", "<7>Use <c>10% <7>of your max health to boost your nearby allies by <c>+30 ❁ Strength <7>for 10 seconds.",
                20, new HealthManaCost(0, player -> player.getMaxHealth() * 0.1, "10%"), (player, _) ->
                        nearbyPlayers(player, player.getPosition(), ALLY_RANGE).stream()
                                .filter(ally -> ally != player)
                                .forEach(ally -> boost(ally, "Life Blood", 10, strength(30))));
        register("BAD_HEALTH", "Bad Health", "<7>Gain <c>+5❁ Strength <7>for every <c>5% <7>of total HP you have for <a>5s<7>. Capped at <c>+100❁ Strength<7>.",
                5 * 20, new HealthManaCost(0, _ -> 100, "100"), (player, _) ->
                        boost(player, "Bad Health", 5, strength(badHealthStrength(player.getHealth() / player.getMaxHealth()))));
        HollowWand.registerAll();
    }

    private static void register(String id, String name, String description, int cooldownTicks,
                                 RegisteredAbility.AbilityCost cost, Ability ability) {
        AbilityRegistry.register(new RegisteredAbility(id, name, (_, _) -> description, AbilityActivation.RIGHT_CLICK,
                cooldownTicks, cost, (player, item, _, _) -> {
            ability.cast(player, item);
            return true;
        }));
    }

    @FunctionalInterface
    private interface Ability {
        void cast(SkyBlockPlayer player, SkyBlockItem item);
    }

    /** Statistics a held weapon only grants against certain enemies. */
    public static ItemStatistics getStatistics(SkyBlockItem weapon, @Nullable LivingEntity enemy) {
        if (enemy == null || enemy.getInstance() == null
                || weapon.getAttributeHandler().getPotentialType() != ItemType.BLADE_OF_THE_VOLCANO
                || !enemy.getInstance().getBlock(enemy.getPosition()).compare(Block.LAVA)) return ItemStatistics.empty();
        return strength(100);
    }

    public static float modifyIncomingDamage(SkyBlockPlayer player, float damage) {
        player.setTag(LAST_DAMAGED, System.currentTimeMillis());
        if (isActive(player, HELLSTORM_UNTIL)) damage *= 2;
        if (isActive(player, ENRAGED_UNTIL)) damage *= 0.9f;
        return damage;
    }

    static double badHealthStrength(double healthShare) {
        return Math.min(100, 5 * Math.floor(healthShare * 20 + 1e-6));
    }

    private static boolean isActive(SkyBlockPlayer player, Tag<Long> until) {
        Long expiration = player.getTag(until);
        return expiration != null && expiration > System.currentTimeMillis();
    }

    private static ItemStatistics strength(double amount) {
        return ItemStatistics.builder().withBase(ItemStatistic.STRENGTH, amount).build();
    }

    static void boost(SkyBlockPlayer player, String name, int seconds, ItemStatistics statistics) {
        player.getStatistics().boostStatistic(TemporaryStatistic.builder().withStatistics(statistics)
                .withExpirationInMs(seconds * 1000L).withDisplayName(name).build());
    }

    static List<SkyBlockPlayer> nearbyPlayers(SkyBlockPlayer player, Pos center, double range) {
        return player.getInstance().getPlayers().stream()
                .filter(SkyBlockPlayer.class::isInstance)
                .map(SkyBlockPlayer.class::cast)
                .filter(nearby -> nearby.getPosition().distanceSquared(center) <= range * range)
                .toList();
    }

    static void particles(Instance instance, Particle particle, Pos center, double radius, int count) {
        instance.sendGroupedPacket(new ParticlePacket(particle, center.add(0, 0.5, 0),
                new Vec(radius / 2, 0.3, radius / 2), 0, count));
    }

    /** Runs {@code action} the given number of times, once per interval, starting after the first interval. */
    static void repeat(int times, int intervalTicks, Consumer<Integer> action) {
        for (int i = 1; i <= times; i++) {
            int run = i;
            MinecraftServer.getSchedulerManager().scheduleTask(() -> action.accept(run),
                    TaskSchedule.tick(intervalTicks * i), TaskSchedule.stop());
        }
    }

    private static void explode(SkyBlockPlayer player, SkyBlockItem item) {
        particles(player.getInstance(), Particle.EXPLOSION, player.getPosition(), 4, 8);
        player.getInstance().playSound(
                Sound.sound(Key.key("entity.generic.explode"), Sound.Source.PLAYER, 1f, 1f), player.getPosition());
        for (SkyBlockMob mob : AbilityDamage.nearbyMobs(player.getInstance(), player.getPosition(), 4)) {
            mob.getEntityMeta().setOnFire(true);
            MinecraftServer.getSchedulerManager().scheduleTask(() -> mob.getEntityMeta().setOnFire(false),
                    TaskSchedule.seconds(1), TaskSchedule.stop());
            AbilityDamage.deal(player, mob, CrimsonEquipment.modifyExplosionDamage(player, 24_000), 1);
        }
    }

    private static void shootFirestorm(SkyBlockPlayer player) {
        Instance instance = player.getInstance();
        Vec step = player.getPosition().direction();
        Pos start = player.getPosition().add(0, player.getEyeHeight(), 0);
        MinecraftServer.getSchedulerManager().submitTask(new java.util.function.Supplier<>() {
            private Pos position = start;
            private int age = 0;

            @Override
            public TaskSchedule get() {
                Pos next = position.add(step);
                if (!instance.isChunkLoaded(next)) return TaskSchedule.stop();
                boolean impact = instance.getBlock(next).solid() || !AbilityDamage.nearbyMobs(instance, next, 1.5).isEmpty();
                if (impact || ++age > 40) {
                    firestorm(player, instance, position);
                    return TaskSchedule.stop();
                }
                position = next;
                particles(instance, Particle.FLAME, position, 0.2, 4);
                return TaskSchedule.nextTick();
            }
        });
    }

    private static void firestorm(SkyBlockPlayer player, Instance instance, Pos center) {
        repeat(10, 20, _ -> {
            particles(instance, Particle.FLAME, center, 7, 60);
            AbilityDamage.nearbyMobs(instance, center, 7).forEach(mob -> AbilityDamage.deal(player, mob, 4_200, 0));
        });
    }

    private static void fireFreeze(SkyBlockPlayer player) {
        Instance instance = player.getInstance();
        Pos center = player.getPosition();
        repeat(5, 20, second -> {
            for (int degrees = 0; degrees < 360; degrees += 12) {
                Vec edge = new Vec(5, 0, 0).rotateAroundY(Math.toRadians(degrees));
                particles(instance, Particle.FLAME, center.add(edge), 0, 1);
            }
            if (second == 5) AbilityDamage.nearbyMobs(instance, center, 5).forEach(mob -> mob.freeze(10_000));
        });
    }

    private static void fireVeil(SkyBlockPlayer player) {
        boolean alreadyActive = isActive(player, FIRE_VEIL_UNTIL);
        player.setTag(FIRE_VEIL_UNTIL, System.currentTimeMillis() + 5_000);
        if (alreadyActive) return;

        MinecraftServer.getSchedulerManager().submitTask(() -> {
            if (!player.isOnline() || player.getInstance() == null || !isActive(player, FIRE_VEIL_UNTIL)) return TaskSchedule.stop();
            particles(player.getInstance(), Particle.FLAME, player.getPosition(), 5, 60);
            AbilityDamage.nearbyMobs(player.getInstance(), player.getPosition(), 5)
                    .forEach(mob -> AbilityDamage.deal(player, mob, 15_000, 0.3));
            return TaskSchedule.seconds(1);
        });
    }

    private static void ragnarock(SkyBlockPlayer player, SkyBlockItem item) {
        long start = System.currentTimeMillis();
        int slot = player.getHeldSlot();
        MinecraftServer.getSchedulerManager().submitTask(() -> {
            Long lastDamaged = player.getTag(LAST_DAMAGED);
            boolean interrupted = lastDamaged != null && lastDamaged > start;
            if (!player.isOnline() || interrupted || player.getHeldSlot() != slot) return TaskSchedule.stop();
            if (System.currentTimeMillis() - start < 3_000) return TaskSchedule.nextTick();

            double weaponStrength = item.getAttributeHandler().getStatistics().getOverall(ItemStatistic.STRENGTH);
            boost(player, "Ragnarock", 10, strength(weaponStrength * 1.5));
            player.playSuccessSound();
            return TaskSchedule.stop();
        });
    }

    private static final class HealthManaCost extends RegisteredAbility.AbilityManaCost {
        private final int mana;
        private final ToDoubleFunction<SkyBlockPlayer> health;
        private final String healthDisplay;

        private HealthManaCost(int mana, ToDoubleFunction<SkyBlockPlayer> health, String healthDisplay) {
            super(mana);
            this.mana = mana;
            this.health = player -> health.applyAsDouble(player) * BerserkerBerserkEffect.healthCostMultiplier(player);
            this.healthDisplay = healthDisplay;
        }

        @Override
        public boolean canUse(SkyBlockPlayer player) {
            return super.canUse(player) && player.getHealth() > health.applyAsDouble(player);
        }

        @Override
        public void onUse(SkyBlockPlayer player, RegisteredAbility ability) {
            if (mana > 0) super.onUse(player, ability);
            player.setHealth((float) (player.getHealth() - health.applyAsDouble(player)));
        }

        @Override
        public void onFail(SkyBlockPlayer player) {
            if (!super.canUse(player)) super.onFail(player);
            else player.sendMessage("<c>You don't have enough health to use this ability!");
        }

        @Override
        public String getLoreDisplay() {
            String healthLine = "<8>Health Cost: <c>" + healthDisplay;
            return mana > 0 ? "<8>Mana Cost: <3>" + StringUtility.commaify(mana) + "\n" + healthLine : healthLine;
        }
    }
}
