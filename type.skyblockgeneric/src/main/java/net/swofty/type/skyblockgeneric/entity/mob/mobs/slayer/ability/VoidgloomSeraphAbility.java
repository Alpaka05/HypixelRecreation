package net.swofty.type.skyblockgeneric.entity.mob.mobs.slayer.ability;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ThreadLocalRandom;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import net.minestom.server.coordinate.Point;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.coordinate.Vec;
import net.minestom.server.entity.damage.Damage;
import net.minestom.server.entity.metadata.monster.EndermanMeta;
import net.minestom.server.instance.Instance;
import net.minestom.server.instance.block.Block;
import net.minestom.server.particle.Particle;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.commons.text.Text;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.slayer.SlayerBossMob;
import net.swofty.type.skyblockgeneric.event.value.SkyBlockValueEvent;
import net.swofty.type.skyblockgeneric.event.value.events.PlayerDamagedByMobValueUpdateEvent;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.slayer.enderman.BrokenHeartRadiation;
import net.swofty.type.skyblockgeneric.slayer.enderman.MalevolentHitshield;
import net.swofty.type.skyblockgeneric.slayer.enderman.NukekubiFixation;
import net.swofty.type.skyblockgeneric.slayer.enderman.VoidgloomTier;
import net.swofty.type.skyblockgeneric.slayer.enderman.YangGlyph;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.user.statistics.TemporaryStatistic;
import org.jetbrains.annotations.Nullable;

/**
 * The Voidgloom Seraph (Enderman slayer), after Hypixel's mechanics as of late 2026. Every tier keeps the
 * abilities of the ones before it:
 * <ul>
 *   <li><b>Dissonance</b> (I): teleports to its spawner; from II on it also damages everyone close by.</li>
 *   <li><b>Malevolent Hitshield</b> (I): see {@link MalevolentHitshield}. From III on the boss grows
 *       stronger for as long as it is up.</li>
 *   <li><b>Yang Glyphs</b> (II): see {@link YangGlyph}. Never thrown behind a Hitshield.</li>
 *   <li><b>Nukekubi Fixations</b> (III): see {@link NukekubiFixation}.</li>
 *   <li><b>Broken Heart Radiation</b> (IV): see {@link BrokenHeartRadiation}.</li>
 * </ul>
 */
final class VoidgloomSeraphAbility extends SlayerAbilitySupport {
    private static final double TOLERANCE = 1e-6;
    private static final double DISSONANCE_RANGE = 6.5D;
    /** How far a helper may be and still count as fighting the boss. Its owner always does. */
    private static final double FIGHT_RANGE = 30D;
    private static final long SHIELD_GAIN_INTERVAL_MS = 3_000L;
    private static final int GLYPH_HOLD_TICKS = 40;
    private static final int FIXATION_INTERVAL_TICKS = 120;
    private static final int MAX_FIXATIONS = 6;
    private static final double BEAM_DAMAGE = 800D;
    private static final double BEAM_VITALITY_LOSS = 12D;
    private static final long BEAM_VITALITY_LOSS_MS = 90_000L;
    private static final double OUT_OF_REACH_SHARE = 0.1D;
    private static final double GLYPH_MAX_HEALTH_FACTOR = 1_000D;
    private static final int TELEPORT_SECONDS_STANDING = 2;
    private static final int TELEPORT_SECONDS_MOVING = 5;

    private final Set<UUID> attackers = ConcurrentHashMap.newKeySet();
    private final List<YangGlyph> glyphs = new CopyOnWriteArrayList<>();
    private final List<NukekubiFixation> fixations = new CopyOnWriteArrayList<>();
    private final Deque<Double> radiationsLeft = new ArrayDeque<>();
    private VoidgloomTier tier;
    private MalevolentHitshield shield;
    private volatile @Nullable BrokenHeartRadiation radiation;
    private volatile long shieldUpSince;
    private boolean glyphsStarted;
    private boolean fixationsStarted;
    private @Nullable Pos lastOwnerPosition;
    private int secondsSinceTeleport;

    @Override
    public void onSpawn(SlayerBossMob boss) {
        tier = VoidgloomTier.of(boss.getProfile().tier().tier());
        shield = new MalevolentHitshield(tier.shieldHits());
        radiationsLeft.addAll(tier.radiationAt());
        shieldRaised(boss);

        repeating(boss, 1, 1, () -> tick(boss));
        repeating(boss, 20, 20, () -> second(boss));
    }

    @Override
    public float modifyIncomingDamage(SlayerBossMob boss, Damage damage, float amount) {
        if (shield == null) {
            return amount;
        }
        if (damage.getAttacker() instanceof SkyBlockPlayer player) {
            attackers.add(player.getUuid());
        }
        if (isImmune()) {
            return 0F;
        }
        boolean shielded = shield.isUp();
        float dealt = shield.filter(boss.getHealth(), maxHealth(boss), amount);
        if (shielded) {
            boss.updateCustomName(boss.buildNameTag());
            teleport(boss, nearby(boss));
        }
        return dealt;
    }

    @Override
    public void onDamaged(SlayerBossMob boss, Damage damage, float appliedDamage) {
        checkPhases(boss);
    }

    @Override
    public void onDeath(SlayerBossMob boss) {
        BrokenHeartRadiation active = radiation;
        radiation = null;
        if (active != null) {
            active.remove();
        }
        glyphs.forEach(YangGlyph::remove);
        glyphs.clear();
        fixations.forEach(NukekubiFixation::remove);
        fixations.clear();
    }

    @Override
    public boolean absorbsHits() {
        return shield != null && shield.isUp() && !isImmune();
    }

    /** Ferocity only works at full strength against the Hitshield. */
    @Override
    public double ferocityMultiplier() {
        return absorbsHits() ? 1D : 0.25D;
    }

    /** Like any Enderman it shrugs off arrows, other than those of these two bows. */
    @Override
    public double arrowDamageMultiplier(@Nullable SkyBlockItem bow) {
        ItemType type = bow == null ? null : bow.getAttributeHandler().getPotentialType();
        return type == ItemType.JUJU_SHORTBOW || type == ItemType.TERMINATOR ? 1D : 0D;
    }

    @Override
    public double meleeDamage(double bossDamage) {
        return tier == null ? bossDamage : tier.meleeDamage(bossDamage + shieldDamageGain(), fixations.size());
    }

    @Override
    public @Nullable Text healthTag() {
        return shield != null && shield.isUp() ? shield.line() : null;
    }

    private void tick(SlayerBossMob boss) {
        List<SkyBlockPlayer> fighters = fighters(boss);
        fixations.removeIf(fixation -> fixation.tick(fighters));

        for (YangGlyph glyph : glyphs) {
            if (boss.isRemoved()) {
                return;
            }
            YangGlyph.State state = glyph.tick(fighters);
            if (state == YangGlyph.State.ACTIVE) {
                continue;
            }
            glyphs.remove(glyph);
            if (state == YangGlyph.State.EXPLODED) {
                fighters.forEach(player ->
                    trueDamage(boss, player, player.getMaxHealth() * GLYPH_MAX_HEALTH_FACTOR));
            }
        }

        BrokenHeartRadiation active = radiation;
        if (active == null) {
            return;
        }
        boolean finished = active.tick(fighters, player -> hitByBeam(boss, player),
            player -> trueDamage(boss, player, player.getMaxHealth() * OUT_OF_REACH_SHARE));
        if (finished && radiation == active) {
            radiation = null;
            active.remove();
            boss.setFrozen(false);
            checkPhases(boss);
        }
    }

    private void second(SlayerBossMob boss) {
        checkPhases(boss);
        particles(boss, shield.isUp() ? Particle.WITCH : Particle.CRIT, 0.6f, 20);
        if (radiation != null) {
            return;
        }
        followOwner(boss);

        int heads = fixations.size();
        double damage = tier.dissonanceDamage(boss.getProfile().tier().bossDamage() + shieldDamageGain(), heads);
        if (damage <= 0) {
            return;
        }
        for (SkyBlockPlayer player : fighters(boss)) {
            if (player.getPosition().distance(boss.getPosition()) <= DISSONANCE_RANGE) {
                fixations.forEach(fixation -> fixation.drawLaser(player));
                magicDamage(boss, player, damage);
            }
        }
    }

    private synchronized void checkPhases(SlayerBossMob boss) {
        if (boss.isDead() || boss.isRemoved() || boss.getInstance() == null) {
            return;
        }
        double ratio = healthRatio(boss);
        if (radiation == null && !shield.isUp()) {
            if (!radiationsLeft.isEmpty() && ratio <= radiationsLeft.getFirst() + TOLERANCE) {
                radiationsLeft.removeFirst();
                boss.setFrozen(true);
                radiation = new BrokenHeartRadiation(boss);
            } else if (shield.raiseIfDue(boss.getHealth(), maxHealth(boss))) {
                shieldRaised(boss);
            }
        }
        if (!glyphsStarted && tier.glyphStart() > 0 && ratio <= tier.glyphStart() + TOLERANCE) {
            glyphsStarted = true;
            repeating(boss, 20, tier.glyphIntervalTicks(), () -> holdGlyph(boss));
        }
        if (!fixationsStarted && tier.fixationDamage() > 0 && ratio <= VoidgloomTier.FIXATION_START + TOLERANCE) {
            fixationsStarted = true;
            repeating(boss, 20, FIXATION_INTERVAL_TICKS, () -> spawnFixation(boss));
        }
    }

    private void shieldRaised(SlayerBossMob boss) {
        shieldUpSince = System.currentTimeMillis();
        boss.updateCustomName(boss.buildNameTag());
    }

    private double shieldDamageGain() {
        return shield.isUp()
            ? (System.currentTimeMillis() - shieldUpSince) / SHIELD_GAIN_INTERVAL_MS * tier.shieldDamageGain()
            : 0;
    }

    private void holdGlyph(SlayerBossMob boss) {
        if (shield.isUp()) {
            return;
        }
        boss.editEntityMeta(EndermanMeta.class, meta -> meta.setCarriedBlock(Block.BEACON));
        delayed(boss, GLYPH_HOLD_TICKS, () -> {
            boss.editEntityMeta(EndermanMeta.class, meta -> meta.setCarriedBlock(null));
            if (shield.isUp()) {
                return;
            }
            YangGlyph glyph = YangGlyph.launch(boss.getInstance(), boss.getPosition().add(0, 1.5, 0));
            if (glyph != null) {
                glyphs.add(glyph);
            }
        });
    }

    private void spawnFixation(SlayerBossMob boss) {
        SkyBlockPlayer victim = boss.getTarget() instanceof SkyBlockPlayer target ? target : owner(boss);
        if (victim != null && fixations.size() < MAX_FIXATIONS) {
            fixations.add(new NukekubiFixation(boss.getInstance(), boss.getPosition(), victim.getPosition()));
        }
    }

    /** Dissonance: every so often to the owner's back or side, sooner if they stand still. */
    private void followOwner(SlayerBossMob boss) {
        SkyBlockPlayer owner = owner(boss);
        if (owner == null) {
            return;
        }
        Pos position = owner.getPosition();
        boolean standing = lastOwnerPosition != null && lastOwnerPosition.distance(position) < 0.5D;
        lastOwnerPosition = position;
        if (++secondsSinceTeleport < (standing ? TELEPORT_SECONDS_STANDING : TELEPORT_SECONDS_MOVING)) {
            return;
        }
        List<Float> turns = new ArrayList<>(List.of(180F, 90F, -90F));
        Collections.shuffle(turns);
        for (float turn : turns) {
            Vec side = position.withPitch(0).withYaw(position.yaw() + turn).direction().mul(1.5D);
            if (teleport(boss, position.add(side).withLookAt(position))) {
                secondsSinceTeleport = 0;
                return;
            }
        }
    }

    private Pos nearby(SlayerBossMob boss) {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        return boss.getPosition().add(random.nextDouble(-1, 1), 0, random.nextDouble(-1, 1));
    }

    private boolean teleport(SlayerBossMob boss, Pos to) {
        Instance instance = boss.getInstance();
        if (instance == null || radiation != null || !fits(instance, to)) {
            return false;
        }
        boss.teleport(to);
        instance.playSound(Sound.sound(Key.key("entity.enderman.teleport"), Sound.Source.HOSTILE, 0.5f, 1f), to);
        return true;
    }

    private static boolean fits(Instance instance, Point feet) {
        if (!instance.isChunkLoaded(feet) || !instance.getBlock(feet.sub(0, 0.5, 0)).solid()) {
            return false;
        }
        for (int height = 0; height < 3; height++) {
            if (instance.getBlock(feet.add(0, height, 0)).solid()) {
                return false;
            }
        }
        return true;
    }

    private void hitByBeam(SlayerBossMob boss, SkyBlockPlayer player) {
        player.getStatistics().boostStatistic(TemporaryStatistic.builder()
            .withStatistics(ItemStatistics.builder().withBase(ItemStatistic.VITALITY, -BEAM_VITALITY_LOSS).build())
            .withExpirationInMs(BEAM_VITALITY_LOSS_MS)
            .build());
        trueDamage(boss, player, BEAM_DAMAGE);
    }

    private void trueDamage(SlayerBossMob boss, SkyBlockPlayer player, double amount) {
        damage(boss, player, reduced(player, ItemStatistic.TRUE_DEFENSE, amount));
    }

    private void magicDamage(SlayerBossMob boss, SkyBlockPlayer player, double amount) {
        PlayerDamagedByMobValueUpdateEvent event = new PlayerDamagedByMobValueUpdateEvent(
            player, (float) reduced(player, ItemStatistic.DEFENSE, amount), boss);
        SkyBlockValueEvent.callValueUpdateEvent(event);
        damage(boss, player, ((Number) event.getValue()).doubleValue());
    }

    private static double reduced(SkyBlockPlayer player, ItemStatistic defense, double amount) {
        double value = Math.max(0, player.getStatistics().allStatistics().getOverall(defense));
        return amount * 100D / (100D + value);
    }

    private List<SkyBlockPlayer> fighters(SlayerBossMob boss) {
        List<SkyBlockPlayer> fighters = new ArrayList<>(nearbyPlayers(boss, FIGHT_RANGE).stream()
            .filter(player -> attackers.contains(player.getUuid()))
            .toList());
        SkyBlockPlayer owner = owner(boss);
        if (owner != null && !fighters.contains(owner)) {
            fighters.add(owner);
        }
        return fighters;
    }

    private boolean isImmune() {
        BrokenHeartRadiation active = radiation;
        return active != null && active.isFiring();
    }

    private static double maxHealth(SlayerBossMob boss) {
        return boss.getProfile().tier().bossHealth();
    }
}
