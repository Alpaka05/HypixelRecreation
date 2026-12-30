package net.swofty.type.skyblockgeneric.trapper;

import lombok.Getter;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.coordinate.Vec;
import net.minestom.server.entity.EntityType;
import net.minestom.server.entity.ai.GoalSelector;
import net.minestom.server.entity.ai.TargetSelector;
import net.minestom.server.network.packet.server.play.ParticlePacket;
import net.minestom.server.particle.Particle;
import net.minestom.server.potion.Potion;
import net.minestom.server.potion.PotionEffect;
import net.swofty.commons.StringUtility;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.entity.mob.MobType;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.entity.mob.ai.VanillaRandomStrollGoal;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abilities.hound.FreeFoodAbility;
import net.swofty.type.skyblockgeneric.loottable.BestiaryDropRarity;
import net.swofty.type.skyblockgeneric.loottable.MobLootTable;
import net.swofty.type.skyblockgeneric.loottable.OtherLoot;
import net.swofty.type.skyblockgeneric.loottable.SkyBlockLootTable;
import net.swofty.type.skyblockgeneric.skill.SkillCategories;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/** An animal Trevor sent {@link #owner} to hunt. */
@Getter
public final class TrapperAnimal extends SkyBlockMob {
    static final List<EntityType> SPECIES = List.of(EntityType.COW, EntityType.SHEEP, EntityType.PIG,
            EntityType.CHICKEN, EntityType.RABBIT, EntityType.HORSE);
    private static final int CHECK_TICKS = 5;
    private static final double FLEE_DISTANCE = 8;
    private static final double BLIND_DISTANCE = 6;
    private static final int BLIND_TICKS = 40;
    private static final int TELEPORT_COOLDOWN_TICKS = 6 * 20;
    private static final int MIN_TELEPORT = 10;
    private static final int MAX_TELEPORT = 15;

    private final SkyBlockPlayer owner;
    private final AnimalRarity rarity;
    private final TrapperLocation location;
    private long teleportReadyAt;

    TrapperAnimal(SkyBlockPlayer owner, EntityType species, AnimalRarity rarity, TrapperLocation location) {
        super(species, false);
        this.owner = owner;
        this.rarity = rarity;
        this.location = location;
        initializeMob();
    }

    @Override
    public void tick(long time) {
        super.tick(time);
        if (isRemoved() || isDead() || getAliveTicks() % CHECK_TICKS != 0) return;
        if (!Trapper.isStillHunted(this)) {
            despawnQuietly();
            return;
        }
        double distance = owner.getPosition().distance(getPosition());
        setGlowing(distance <= FreeFoodAbility.radius(owner));
        setInvisible(distance <= FLEE_DISTANCE && (rarity == AnimalRarity.ELUSIVE || getEntityType() == EntityType.COW));
        if (rarity.blinds() && distance <= BLIND_DISTANCE) {
            owner.addEffect(new Potion(PotionEffect.BLINDNESS, 0, BLIND_TICKS));
        }
        if (distance > FLEE_DISTANCE) return;
        if (getEntityType() == EntityType.HORSE && getAliveTicks() >= teleportReadyAt) teleportAway();
        else if (rarity.flees()) flee();
    }

    private void flee() {
        Vec away = getPosition().sub(owner.getPosition()).asVec().withY(0);
        if (away.isZero()) return;
        getVanillaNavigator().pathTo(getPosition().add(away.normalize().mul(FLEE_DISTANCE)));
    }

    private void teleportAway() {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        Vec direction = new Vec(random.nextInt(MIN_TELEPORT, MAX_TELEPORT + 1), 0, 0).rotateAroundY(random.nextDouble(2 * Math.PI));
        Pos target = getPosition().add(direction);
        Pos floor = instance.isChunkLoaded(target) ? TrapperLocation.floorAt(instance, target.sub(0.5, 0, 0.5)) : null;
        if (floor == null) return;
        teleportReadyAt = getAliveTicks() + TELEPORT_COOLDOWN_TICKS;
        for (Pos point : List.of(getPosition(), floor)) {
            instance.sendGroupedPacket(new ParticlePacket(Particle.PORTAL, point.add(0, 1, 0), new Vec(0.5, 0.8, 0.5), 0.2f, 40));
        }
        teleport(floor);
    }

    @Override
    public void kill() {
        if (isDead()) return;
        super.kill();
        Trapper.onDeath(this, getLastDamageSource() != null && getLastDamageSource().getAttacker() == owner);
    }

    @Override
    protected @Nullable SkyBlockPlayer lootRecipient(@Nullable SkyBlockPlayer killer) {
        return owner;
    }

    @Override
    public String getDisplayName() {
        return rarity.getDisplayName() + " " + StringUtility.toNormalCase(getEntityType().key().value());
    }

    @Override
    public Integer getLevel() {
        return rarity.getLevel();
    }

    @Override
    public ItemStatistics getBaseStatistics() {
        return ItemStatistics.builder().withBase(ItemStatistic.HEALTH, rarity.getHealth())
                .withBase(ItemStatistic.SPEED, rarity.getSpeed()).build();
    }

    @Override
    public List<GoalSelector> getGoalSelectors() {
        return List.of(new VanillaRandomStrollGoal(this, 15));
    }

    @Override
    public List<TargetSelector> getTargetSelectors() {
        return List.of();
    }

    @Override
    public SkyBlockLootTable getLootTable() {
        return new MobLootTable("trapper_" + rarity.name().toLowerCase(),
                new MobLootTable.Drop(ItemType.PELT_DYE, 1, rarity.getPeltDyeChance() * 100, BestiaryDropRarity.RNGESUS));
    }

    @Override
    public SkillCategories getSkillCategory() {
        return SkillCategories.HUNTING;
    }

    @Override
    public long damageCooldown() {
        return 500;
    }

    @Override
    public OtherLoot getOtherLoot() {
        return new OtherLoot(rarity.getHuntingExperience(), rarity.getCoins(), 0);
    }

    @Override
    public List<MobType> getMobTypes() {
        return List.of(MobType.ANIMAL);
    }
}
