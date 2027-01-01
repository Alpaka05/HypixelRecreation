package net.swofty.type.skyblockgeneric.entity.mob.mobs.seacreature;

import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentType;
import net.swofty.type.skyblockgeneric.enchantment.SkyBlockEnchantment;
import net.swofty.type.skyblockgeneric.enchantment.impl.EnchantmentExpertise;
import net.swofty.type.skyblockgeneric.fishing.FishingMedium;
import net.minestom.server.coordinate.Vec;
import java.util.List;
import java.util.UUID;
import lombok.Getter;
import lombok.Setter;
import net.minestom.server.entity.Player;
import net.minestom.server.entity.ai.GoalSelector;
import net.minestom.server.entity.ai.TargetSelector;
import net.minestom.server.entity.attribute.Attribute;
import net.minestom.server.entity.damage.Damage;
import net.minestom.server.instance.Instance;
import net.minestom.server.item.ItemStack;
import net.minestom.server.item.Material;
import net.swofty.commons.skyblock.item.Rarity;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.commons.text.Text;
import net.swofty.type.generic.gui.inventory.ItemStacks;
import net.swofty.type.generic.gui.inventory.item.GUIMaterial;
import net.swofty.type.skyblockgeneric.entity.mob.BestiaryMob;
import net.swofty.type.skyblockgeneric.entity.mob.MobType;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.loottable.OtherLoot;
import net.swofty.type.skyblockgeneric.loottable.SkyBlockLootTable;
import net.swofty.type.skyblockgeneric.skill.SkillCategories;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.Nullable;

/**
 * A sea creature is fully described by a {@link SeaCreatureProfile} — one
 * concrete class drives every variant. The thread-local handoff
 * ({@link #IN_CONSTRUCTION}) is the standard workaround for SkyBlockMob's
 * super-constructor calling abstract accessors before subclass field
 * assignment happens; without it those accessors would NPE on the profile
 * field. Once super() returns the field is set and future calls hit the
 * fast path.
 */
public final class SeaCreatureMob extends BestiaryMob {
    public static final int DESPAWN_TICKS = 6 * 60 * 20;
    private static final int OWNER_CHECK_TICKS = 20;
    private static final int OWNER_PROTECTION_TICKS = 5 * 20;
    private static final double PROTECTED_DAMAGE_MULTIPLIER = 0.01D;
    private static final double LAVA_SWIM_SPEED = 5;
    private static final double LAVA_RISE_SPEED = 6;

    private static final ThreadLocal<SeaCreatureProfile> IN_CONSTRUCTION = new ThreadLocal<>();

    private final SeaCreatureProfile profile;
    private final SeaCreatureAbility ability;
    /** Whoever fished the creature up. */
    @Getter
    private final @Nullable UUID ownerUuid;
    /** Split-off and summoned creatures do not take up a place in the sea creature cap. */
    @Getter
    private final boolean countingTowardsCap;
    @Getter
    private int ageTicks;
    /** The owner's inventory slot with the rod that caught this creature, -1 if no rod did. */
    @Setter
    private int rodSlot = -1;

    private SeaCreatureMob(SeaCreatureProfile profile, @Nullable UUID ownerUuid, boolean countingTowardsCap) {
        super(profile.entityType());
        this.profile = profile;
        this.ability = profile.ability().get();
        this.ownerUuid = ownerUuid;
        this.countingTowardsCap = countingTowardsCap;
        profile.appearance().apply(this);
        if (profile.wearsHead() && profile.headTexture() != null) {
            setHelmet(ItemStacks.head(profile.headTexture(), Text.empty(), List.of()).build());
        }
        if (profile.heldItem() != null) {
            setItemInMainHand(ItemStack.of(profile.heldItem()));
        }
    }

    public static SeaCreatureMob create(SeaCreatureProfile profile) {
        return create(profile, null, true);
    }

    public static SeaCreatureMob create(SeaCreatureProfile profile, @Nullable UUID ownerUuid, boolean countingTowardsCap) {
        IN_CONSTRUCTION.set(profile);
        try {
            return new SeaCreatureMob(profile, ownerUuid, countingTowardsCap);
        } finally {
            IN_CONSTRUCTION.remove();
        }
    }

    public String getSeaCreatureId() {
        return live().id();
    }

    public SeaCreatureProfile getProfile() {
        return live();
    }

    @Override public String getDisplayName() { return live().displayName(); }
    @Override public Integer getLevel() { return live().level(); }
    @Override public List<MobType> getMobTypes() { return live().mobTypes(); }
    @Override public ItemStatistics getBaseStatistics() { return live().asBaseStatistics(); }
    @Override public OtherLoot getOtherLoot() { return live().asOtherLoot(); }
    @Override public long damageCooldown() { return live().damageCooldownMs(); }
    @Override public @Nullable SkyBlockLootTable getLootTable() { return ability.dropsLoot() ? live().lootTable() : null; }
    @Override public SkillCategories getSkillCategory() { return SkillCategories.FISHING; }
    @Override public String getMobID() { return live().id(); }

    public void reduceHealth(double percent) {
        double health = getAttributeValue(Attribute.MAX_HEALTH) * (1 - percent / 100);
        getAttribute(Attribute.MAX_HEALTH).setBaseValue(health);
        setHealth((float) health);
        updateCustomName(buildNameTag());
    }

    public boolean isShark() {
        return getMobID().endsWith("_SHARK");
    }

    @Override
    protected SkyBlockItem createLoot(SkyBlockLootTable.LootRecord drop) {
        return live() == LavaSeaCreatureProfiles.THUNDER && drop.getItemType() == ItemType.ENCHANTED_BOOK
                ? new SkyBlockEnchantment(EnchantmentType.FLASH, 1).asBook() : super.createLoot(drop);
    }

    @Override
    public GUIMaterial getGuiMaterial() {
        return live().headTexture() == null ? new GUIMaterial(Material.FISHING_ROD) : new GUIMaterial(live().headTexture());
    }

    @Override
    public ItemStatistics getStatistics() {
        ItemStatistics statistics = super.getStatistics();
        double multiplier = ability.damageMultiplier(this);
        if (multiplier == 1D) return statistics;
        return ItemStatistics.add(statistics, ItemStatistics.builder()
                .withBase(ItemStatistic.DAMAGE, live().damage() * (multiplier - 1D))
                .build());
    }

    @Override
    public List<GoalSelector> getGoalSelectors() {
        return live().behaviour().goals(this);
    }

    @Override
    public List<TargetSelector> getTargetSelectors() {
        return live().behaviour().targets(this);
    }

    /** What an attack on this creature really does, given who throws it and with what. */
    public double modifyIncomingDamage(UUID attacker, boolean withFishingRod, double damage) {
        if (getMobTypes().contains(MobType.SHIELDED)) return 1D;
        if (withFishingRod) damage *= 2D;
        if (live().rarity() == Rarity.LEGENDARY && ageTicks < OWNER_PROTECTION_TICKS
                && ownerUuid != null && !ownerUuid.equals(attacker)) {
            damage *= PROTECTED_DAMAGE_MULTIPLIER;
        }
        return damage;
    }

    @Override
    public boolean damage(Damage damage) {
        if (ability.blocksDamage(this, damage.getAttacker() instanceof Player player ? player : null)) return false;
        if (getMobTypes().contains(MobType.SHIELDED)) damage.setAmount(Math.min(1F, damage.getAmount()));
        boolean applied = super.damage(damage);
        if (applied && !isDead()) ability.onDamaged(this);
        return applied;
    }

    @Override
    public void kill() {
        ability.onKilled(this);
        boolean firstKill = !isDead();
        SkyBlockPlayer owner = getOwner();
        super.kill();
        if (firstKill && owner != null && getExpertiseLevel(owner) > 0) {
            owner.updateItemInSlot(rodSlot, rod -> rod.getAttributeHandler().addStackingProgress(EnchantmentType.EXPERTISE, 1));
        }
    }

    @Override
    protected double bonusWisdom(SkyBlockPlayer player) {
        int expertise = player.getUuid().equals(ownerUuid) ? getExpertiseLevel(player) : 0;
        return super.bonusWisdom(player) + EnchantmentExpertise.fishingWisdom(expertise);
    }

    private @Nullable SkyBlockPlayer getOwner() {
        return ownerUuid != null && getInstance() != null
                && getInstance().getPlayerByUuid(ownerUuid) instanceof SkyBlockPlayer owner ? owner : null;
    }

    private int getExpertiseLevel(SkyBlockPlayer owner) {
        if (rodSlot < 0) return 0;
        SkyBlockEnchantment expertise = new SkyBlockItem(owner.getInventory().getItemStack(rodSlot))
                .getAttributeHandler().getEnchantment(EnchantmentType.EXPERTISE);
        return expertise == null ? 0 : expertise.level();
    }

    @Override
    public void tick(long time) {
        super.tick(time);
        Instance instance = getInstance();
        if (instance == null || isDead() || isRemoved()) return;

        ageTicks++;
        if (ageTicks >= DESPAWN_TICKS || (ageTicks % OWNER_CHECK_TICKS == 0 && !isOwnerPresent(instance))) {
            despawnQuietly();
            return;
        }
        swimInLava();
        ability.tick(this);
    }

    /** Lava is impassable for the navigator and has no buoyancy, so creatures reeled out of it would sink out of reach. */
    private void swimInLava() {
        if (!FishingMedium.LAVA.matches(getInstance().getBlock(getPosition()))) return;
        Vec towardsTarget = getTarget() == null ? Vec.ZERO
                : getTarget().getPosition().sub(getPosition()).asVec().withY(0);
        if (!towardsTarget.isZero()) towardsTarget = towardsTarget.normalize().mul(LAVA_SWIM_SPEED);
        setVelocity(towardsTarget.withY(LAVA_RISE_SPEED));
    }

    @Override
    public void remove() {
        SeaCreatureSpawner.forget(this);
        super.remove();
    }

    private boolean isOwnerPresent(Instance instance) {
        if (ownerUuid == null) return true;
        Player owner = instance.getPlayerByUuid(ownerUuid);
        return owner != null && owner.isOnline();
    }

    private SeaCreatureProfile live() {
        return profile != null ? profile : IN_CONSTRUCTION.get();
    }
}
