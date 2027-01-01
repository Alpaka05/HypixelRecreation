package net.swofty.type.skyblockgeneric.item.handlers.bow;

import net.minestom.server.coordinate.Pos;
import net.minestom.server.coordinate.Vec;
import net.minestom.server.entity.EntityType;
import net.minestom.server.instance.Instance;
import net.minestom.server.network.packet.server.play.ParticlePacket;
import net.minestom.server.particle.Particle;
import net.minestom.server.property.ServerProperties;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentType;
import net.swofty.type.skyblockgeneric.enchantment.UltimateEnchantments;
import net.swofty.type.skyblockgeneric.enchantment.impl.EnchantmentDuplex;
import net.swofty.type.skyblockgeneric.enchantment.SkyBlockEnchantment;
import net.swofty.type.skyblockgeneric.enchantment.impl.EnchantmentDragonTracer;
import net.swofty.type.skyblockgeneric.enchantment.impl.EnchantmentInfiniteQuiver;
import net.swofty.type.skyblockgeneric.entity.ArrowEntityImpl;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.event.actions.player.mobdamage.PlayerActionArrowDamageMob;
import net.swofty.type.skyblockgeneric.item.ItemAttributeHandler;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.handlers.ability.AbilityDamage;
import net.swofty.type.skyblockgeneric.item.handlers.ability.abilities.SalvationAbility;
import net.swofty.type.skyblockgeneric.item.set.ArmorSetEffectDispatcher;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.Nullable;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.ToDoubleFunction;

public class BowRegistry {
    private static final Map<String, BowHandler> REGISTERED_HANDLERS = new HashMap<>();

    private static final double IMPACT_RADIUS = 3;
    private static final float ARMOR_ARROW_ANGLE = 5;
    private static final int JUJU_TARGETS = 3;
    private static final float TERMINATOR_ANGLE = 5;
    private static final float RUNAAN_ANGLE = 12.5F;
    private static final double RUNAAN_DAMAGE = 0.4;
    private static final double RUNAAN_HOMING_RANGE = 10;
    private static final float HURRICANE_ANGLE = 7.5F;
    private static final List<Integer> HURRICANE_KILLS_PER_ARROW = List.of(20, 50, 100, 250);
    private static final double DRAGON_STALKER_DAMAGE = 1.15;

    static {
        register("STANDARD_BOW_HANDLER", (player, _, power) -> shoot(player, power, _ -> {
        }, 0));
        register("SAVANNA_BOW_HANDLER", (player, _, power) ->
                shoot(player, power, arrow -> arrow.setDamageMultiplier(_ -> 2), 0));
        register("DRAGON_SHORTBOW_HANDLER", (player, _, power) -> shoot(player, power,
                arrow -> arrow.setDamageMultiplier(mob -> mob.getEntityType() == EntityType.ENDER_DRAGON ? DRAGON_STALKER_DAMAGE : 1), 0));
        register("JUJU_SHORTBOW_HANDLER", (player, _, power) ->
                shoot(player, power, arrow -> arrow.setOnImpact((position, direct) -> {
                    if (direct == null) return;
                    hitAround(player, arrow, position, direct, JUJU_TARGETS - 1);
                }), 0));
        register("TERMINATOR_HANDLER", (player, _, power) ->
                shoot(player, power, arrow -> arrow.setOnImpact((_, direct) -> {
                    if (direct != null) SalvationAbility.onArrowHit(player);
                }), 0, -TERMINATOR_ANGLE, TERMINATOR_ANGLE));
        register("LAST_BREATH_HANDLER", (player, _, power) ->
                shoot(player, power, arrow -> arrow.setOnImpact((_, direct) -> {
                    if (direct != null) direct.breakDefense();
                }), 0));
        register("EXPLOSIVE_BOW_HANDLER", (player, _, power) ->
                shoot(player, power, arrow -> arrow.setOnImpact((position, direct) -> {
                    hitAround(player, arrow, position, direct, Integer.MAX_VALUE);
                    player.getInstance().sendGroupedPacket(new ParticlePacket(Particle.EXPLOSION, position, new Vec(1, 1, 1), 0, 4));
                }), 0));
        register("HURRICANE_BOW_HANDLER", (player, item, power) ->
                shoot(player, power, _ -> {
                }, hurricaneAngles(item.getAttributeHandler().getBowKills())));
        register("RUNAANS_BOW_HANDLER", (player, _, power) -> {
            SkyBlockItem ammunition = takeArrow(player);
            if (ammunition == null) return;
            launch(player, ammunition, power, 0);
            for (float angle : new float[]{-RUNAAN_ANGLE, RUNAAN_ANGLE}) {
                ArrowEntityImpl side = create(player, ammunition);
                side.setDamageMultiplier(_ -> RUNAAN_DAMAGE);
                side.setHomingRange(RUNAAN_HOMING_RANGE);
                launch(player, side, power, angle);
            }
            shootDuplexArrow(player, ammunition, power, _ -> {
            });
            shootArmorArrows(player, ammunition, power, _ -> {
            });
        });
        registerInfusion("SULPHUR_BOW_HANDLER", ItemType.SULPHUR, 2, null);
        registerInfusion("MAGMA_BOW_HANDLER", ItemType.MAGMA_CREAM, 2, null);
        registerInfusion("SLIME_BOW_HANDLER", ItemType.SLIME_BALL, 5, Set.of(EntityType.SLIME, EntityType.MAGMA_CUBE));
        registerInfusion("PRISMARINE_BOW_HANDLER", ItemType.PRISMARINE_SHARD, 4,
                Set.of(EntityType.SQUID, EntityType.GUARDIAN, EntityType.ELDER_GUARDIAN));
    }

    public static void register(String id, BowHandler handler) {
        REGISTERED_HANDLERS.put(id, handler);
    }

    public static BowHandler getHandler(String id) {
        return REGISTERED_HANDLERS.get(id);
    }

    /** Arrows of the Hurricane Bow, as yaw offsets from the aim: 1 arrow at first, 5 with 250 kills. */
    public static float[] hurricaneAngles(int kills) {
        int arrows = 1 + (int) HURRICANE_KILLS_PER_ARROW.stream().filter(required -> kills >= required).count();
        float[] angles = new float[arrows];
        for (int index = 1; index < arrows; index++) {
            int ring = (index + 1) / 2;
            angles[index] = ring * HURRICANE_ANGLE * (index % 2 == 1 ? 1 : -1);
        }
        return angles;
    }

    /** @return the kills needed for the next arrow, or null once the bow is maxed */
    public static @Nullable Integer nextHurricaneUpgrade(int kills) {
        return HURRICANE_KILLS_PER_ARROW.stream().filter(required -> kills < required).findFirst().orElse(null);
    }

    private static void registerInfusion(String id, ItemType consumed, double multiplier, @Nullable Set<EntityType> targets) {
        register(id, (player, _, power) -> {
            if (player.getArrow() == null) return;
            boolean infused = player.getAmountInInventory(consumed) > 0;
            if (infused) player.takeItem(consumed, 1);
            shoot(player, power, arrow -> {
                if (infused) arrow.setDamageMultiplier(mob ->
                        targets == null || targets.contains(mob.getEntityType()) ? multiplier : 1);
            }, 0);
        });
    }

    private static void hitAround(SkyBlockPlayer player, ArrowEntityImpl arrow, Pos position,
                                  @Nullable SkyBlockMob alreadyHit, int limit) {
        Instance instance = player.getInstance();
        if (instance == null) return;
        AbilityDamage.mobsWithin(instance, position, IMPACT_RADIUS).stream()
                .filter(mob -> mob != alreadyHit)
                .sorted(Comparator.comparingDouble(mob -> mob.getPosition().distanceSquared(position)))
                .limit(limit)
                .forEach(mob -> PlayerActionArrowDamageMob.hit(player, mob, arrow));
    }

    /** Uses up one arrow item and fires one arrow per yaw offset. */
    private static void shoot(SkyBlockPlayer player, double power, Consumer<ArrowEntityImpl> setup, float... yawOffsets) {
        SkyBlockItem ammunition = takeArrow(player);
        if (ammunition == null) return;
        for (float yawOffset : yawOffsets) {
            ArrowEntityImpl arrow = create(player, ammunition);
            setup.accept(arrow);
            launch(player, arrow, power, yawOffset);
        }
        shootDuplexArrow(player, ammunition, power, setup);
        shootArmorArrows(player, ammunition, power, setup);
    }

    private static void shootDuplexArrow(SkyBlockPlayer player, SkyBlockItem ammunition, double power, Consumer<ArrowEntityImpl> setup) {
        int level = UltimateEnchantments.heldLevel(player, EnchantmentType.DUPLEX);
        if (level == 0) return;
        ArrowEntityImpl arrow = create(player, ammunition);
        setup.accept(arrow);
        ToDoubleFunction<SkyBlockMob> bowMultiplier = arrow.getDamageMultiplier();
        arrow.setDamageMultiplier(mob -> bowMultiplier.applyAsDouble(mob) * EnchantmentDuplex.secondArrowDamage(level));
        launch(player, arrow, power, 0);
    }

    /** The two extra arrows of Terror Armor, which carry the bow's own effects as well. */
    private static void shootArmorArrows(SkyBlockPlayer player, SkyBlockItem ammunition, double power, Consumer<ArrowEntityImpl> setup) {
        double extraArrowDamage = ArmorSetEffectDispatcher.getExtraArrowDamage(player);
        if (extraArrowDamage <= 0) return;
        for (float yawOffset : new float[]{-ARMOR_ARROW_ANGLE, ARMOR_ARROW_ANGLE}) {
            ArrowEntityImpl arrow = create(player, ammunition);
            setup.accept(arrow);
            ToDoubleFunction<SkyBlockMob> bowMultiplier = arrow.getDamageMultiplier();
            arrow.setDamageMultiplier(mob -> bowMultiplier.applyAsDouble(mob) * extraArrowDamage);
            launch(player, arrow, power, yawOffset);
        }
    }

    /** Infinite Quiver shoots the arrow without using it up. */
    private static @Nullable SkyBlockItem takeArrow(SkyBlockPlayer player) {
        SkyBlockEnchantment infiniteQuiver = new SkyBlockItem(player.getItemInMainHand())
                .getAttributeHandler().getEnchantment(EnchantmentType.INFINITE_QUIVER);
        boolean saved = infiniteQuiver != null && EnchantmentInfiniteQuiver.savesArrow(infiniteQuiver.level());
        return saved ? player.getArrow() : player.getAndConsumeArrow();
    }

    private static ArrowEntityImpl create(SkyBlockPlayer player, SkyBlockItem ammunition) {
        ArrowEntityImpl arrow = new ArrowEntityImpl(player, ammunition);
        ItemAttributeHandler bow = new SkyBlockItem(player.getItemInMainHand()).getAttributeHandler();
        arrow.setPiercing(bow.hasEnchantment(EnchantmentType.PIERCING));
        if (bow.getRuneData().getRuneType() == ItemType.LAVATEARS_RUNE) arrow.setLavatearsLevel(bow.getRuneData().getLevel());
        SkyBlockEnchantment dragonTracer = bow.getEnchantment(EnchantmentType.DRAGON_TRACER);
        if (dragonTracer != null) arrow.setDragonHomingRange(EnchantmentDragonTracer.range(dragonTracer.level()));
        return arrow;
    }

    private static void launch(SkyBlockPlayer player, SkyBlockItem ammunition, double power, float yawOffset) {
        launch(player, create(player, ammunition), power, yawOffset);
    }

    private static void launch(SkyBlockPlayer player, ArrowEntityImpl arrow, double power, float yawOffset) {
        Vec playerVelocity = player.getVelocity();
        arrow.setVelocity(calculateArrowVelocity(player.getPosition().pitch(), player.getPosition().yaw() + yawOffset, power)
                .mul(ArmorSetEffectDispatcher.getArrowSpeedMultiplier(player))
                .add(playerVelocity.x(), player.isOnGround() ? 0.0 : playerVelocity.y(), playerVelocity.z()));
        arrow.setInstance(player.getInstance(), calculateArrowSpawnPosition(player));
    }

    /**
     * Calculates arrow velocity based on player view angles and bow power
     * @param playerPitch Player's pitch (up/down angle)
     * @param playerYaw Player's yaw (left/right angle)
     * @param power Bow power from 0.0 to 1.0
     * @return Velocity vector for the arrow
     */
    public static Vec calculateArrowVelocity(float playerPitch, float playerYaw, double power) {
        // Arrow speed scales with power (vanilla uses power * 3)
        double arrowSpeed = 3.0 * power;

        // Convert player's pitch and yaw to radians
        double pitchRadians = Math.toRadians(playerPitch);
        double yawRadians = Math.toRadians(playerYaw);

        // Calculate the arrow's velocity components
        double velocityX = -Math.sin(yawRadians) * Math.cos(pitchRadians) * arrowSpeed;
        double velocityY = -Math.sin(pitchRadians) * arrowSpeed;
        double velocityZ = Math.cos(yawRadians) * Math.cos(pitchRadians) * arrowSpeed;

        // Multiply by ticks per second to convert to Minestom velocity
        return new Vec(velocityX, velocityY, velocityZ).mul(ServerProperties.SERVER_TICKS_PER_SECOND.get());
    }

    private static Pos calculateArrowSpawnPosition(SkyBlockPlayer player) {
        // Get the player's eye position (slightly lower like vanilla)
        return player.getPosition().add(0, player.getEyeHeight() - 0.1, 0);
    }
}
