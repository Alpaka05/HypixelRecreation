package net.swofty.type.skyblockgeneric.entity.mob;

import net.swofty.type.skyblockgeneric.item.handlers.pet.WispPets;
import net.swofty.type.skyblockgeneric.item.handlers.accessory.DungeonAccessories;
import net.swofty.type.skyblockgeneric.item.handlers.accessory.AccessoryGrowth;
import net.swofty.type.skyblockgeneric.item.handlers.accessory.AccessoryEffects;
import net.minestom.server.entity.attribute.AttributeOperation;
import net.minestom.server.entity.attribute.AttributeModifier;
import net.minestom.server.entity.attribute.AttributeInstance;
import java.time.Duration;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetEvent;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NonNull;
import lombok.Setter;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import net.minestom.server.component.DataComponents;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.coordinate.Vec;
import net.minestom.server.entity.*;
import net.minestom.server.entity.ai.GoalSelector;
import net.minestom.server.entity.ai.TargetSelector;
import net.minestom.server.entity.attribute.Attribute;
import net.minestom.server.entity.attribute.AttributeModifier;
import net.minestom.server.entity.attribute.AttributeOperation;
import net.minestom.server.entity.damage.Damage;
import net.minestom.server.entity.damage.DamageType;
import net.minestom.server.instance.Instance;
import net.minestom.server.network.packet.server.play.EntityHeadLookPacket;
import net.minestom.server.network.packet.server.play.EntityMetaDataPacket;
import net.minestom.server.network.packet.server.play.PlayerInfoUpdatePacket;
import net.minestom.server.network.packet.server.play.SpawnEntityPacket;
import net.minestom.server.timer.Scheduler;
import net.minestom.server.timer.TaskSchedule;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.commons.text.Text;
import net.swofty.type.generic.entity.ai.vanilla.VanillaNavigator;
import net.swofty.type.generic.event.HypixelEventHandler;
import net.swofty.type.generic.HypixelConst;
import net.swofty.type.generic.utility.MathUtility;
import net.swofty.type.generic.utility.ScheduleUtility;
import net.swofty.type.skyblockgeneric.SkyBlockGenericLoader;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentType;
import net.swofty.type.skyblockgeneric.enchantment.SkyBlockEnchantment;
import net.swofty.type.skyblockgeneric.enchantment.debuff.FireAspectDebuff;
import net.swofty.type.skyblockgeneric.enchantment.debuff.ThunderboltTracker;
import net.swofty.type.skyblockgeneric.enchantment.impl.EnchantmentChampion;
import net.swofty.type.skyblockgeneric.entity.DroppedItemEntityImpl;
import net.swofty.type.skyblockgeneric.entity.NameTagStand;
import net.swofty.type.skyblockgeneric.item.updater.PlayerItemOrigin;
import net.swofty.type.skyblockgeneric.slayer.SlayerFormat;
import net.swofty.type.skyblockgeneric.slayer.enderman.EndermanKatana;
import net.swofty.type.skyblockgeneric.entity.mob.impl.MobPlayerSkin;
import net.swofty.type.skyblockgeneric.entity.mob.impl.RegionPopulator;
import net.swofty.type.skyblockgeneric.event.custom.PlayerKilledSkyBlockMobEvent;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.handlers.equipment.EquipmentEffects;
import net.swofty.type.skyblockgeneric.item.set.ArmorSetEffectDispatcher;
import net.swofty.type.skyblockgeneric.item.set.impl.SetHitType;
import net.swofty.type.skyblockgeneric.item.components.PetComponent;
import net.swofty.type.skyblockgeneric.loottable.LootAffector;
import net.swofty.type.skyblockgeneric.loottable.OtherLoot;
import net.swofty.type.skyblockgeneric.loottable.SkyBlockLootTable;
import net.swofty.type.skyblockgeneric.region.RegionType;
import net.swofty.type.skyblockgeneric.region.SkyBlockRegion;
import net.swofty.type.skyblockgeneric.seasonal.spooky.CandyDrops;
import net.swofty.type.skyblockgeneric.skill.SkillCategories;
import net.swofty.type.skyblockgeneric.potion.ActiveEffectService;
import net.swofty.type.skyblockgeneric.slayer.blaze.BlazeDaggers;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

@Setter
public abstract class SkyBlockMob extends EntityCreature {
    @Getter
    private static List<SkyBlockMob> mobs = new CopyOnWriteArrayList<>();
    @Getter
    private long lastAttack = System.currentTimeMillis();
    @Getter
    private boolean hasBeenDamaged = false;
    private final Map<UUID, Double> damageContributions = new LinkedHashMap<>();
    private final Map<UUID, Integer> directHits = new ConcurrentHashMap<>();
    private final Map<UUID, Long> invulnerableUntil = new ConcurrentHashMap<>();

    private static final Key SLOW_MODIFIER = Key.key("skyblock", "slow");
    private volatile long slowedUntil;
    private volatile double slowPercent;
    private volatile double damageReductionPercent;
    private volatile long damageReducedUntil;
    private volatile double healingReductionPercent;
    private volatile long healingReducedUntil;

    private Text customName;
    /** The name tag Hypixel-style: an armour stand with this mob's entity id + 1, see {@link NameTagStand}. */
    private NameTagStand nameDisplayEntity;
    /** Further name tag lines above the first one (slayer boss timer, owner line), ids + 2, + 3, ... */
    private final List<NameTagStand> extraNameTags = new ArrayList<>();
    private volatile @Nullable SkyBlockMob nameTagHost;

    // Fully self-contained vanilla navigator (own A* + own follow loop + vanilla physics). Every mob
    // movement goal paths through this instead of Minestom's Navigator.
    private final VanillaNavigator vanillaNavigator = new VanillaNavigator(this);

    private volatile long frozenUntil;
    private volatile long exposedUntil;
    private volatile double exposedMultiplier = 1;
    private static final int MAX_BROKEN_DEFENSE_STACKS = 5;
    private volatile int brokenDefenseStacks;
    private static final double GRAPPLED_DAMAGE_MULTIPLIER = 2;
    private volatile boolean grappled;
    @Getter
    @Setter(AccessLevel.NONE)
    private boolean runic;

    /** Stops the mob from moving and attacking. It still takes damage and knockback. */
    public void freeze(long durationMs) {
        frozenUntil = Math.max(frozenUntil, System.currentTimeMillis() + durationMs);
        vanillaNavigator.stop();
    }

    public boolean isFrozen() {
        return System.currentTimeMillis() < frozenUntil;
    }

    /** Makes the mob take more damage from every source for a while. */
    public void expose(double multiplier, long durationMs) {
        exposedMultiplier = multiplier;
        exposedUntil = System.currentTimeMillis() + durationMs;
    }

    /** Takes another 10% of the mob's full defense away, up to five times. */
    public void breakDefense() {
        brokenDefenseStacks = Math.min(MAX_BROKEN_DEFENSE_STACKS, brokenDefenseStacks + 1);
    }

    /** The share of its defense the mob has lost. */
    public double getBrokenDefense() {
        return brokenDefenseStacks * 0.1;
    }

    /** Whether a Moody Grappleshot can hook this mob. */
    public boolean isGrappleable() {
        return getEntityType() == EntityType.BLAZE;
    }

    /** Brings the mob to the ground and makes it take double damage for the rest of its life. */
    public void grapple() {
        grappled = true;
        vanillaNavigator.stop();
        setNoGravity(false);
    }

    public double getDamageTakenMultiplier() {
        double exposed = System.currentTimeMillis() < exposedUntil ? exposedMultiplier : 1;
        return grappled ? exposed * GRAPPLED_DAMAGE_MULTIPLIER : exposed;
    }

    @Override
    public void aiTick(long time) {
        if (!isFrozen()) super.aiTick(time);
    }

    public VanillaNavigator getVanillaNavigator() {
        return vanillaNavigator;
    }

    public SkyBlockMob(EntityType entityType) {
        this(entityType, true);
    }

    protected SkyBlockMob(EntityType entityType, boolean initialize) {
        super(entityType);
        if (initialize) {
            init();
        }
    }

    protected final void initializeMob() {
        init();
    }

    private void init() {

        this.getAttribute(Attribute.MAX_HEALTH)
                .setBaseValue(getBaseStatistics().getOverall(ItemStatistic.HEALTH).floatValue());
        this.getAttribute(Attribute.MOVEMENT_SPEED)
                .setBaseValue((float) ((getBaseStatistics().getOverall(ItemStatistic.SPEED).floatValue() / 1000) * 2.5));
        this.setHealth(getBaseStatistics().getOverall(ItemStatistic.HEALTH).floatValue());

        this.customName = buildNameTag();
        // Hypixel mobs carry no name of their own; the tag is the armour stand. Constructed here,
        // straight after the mob, so it gets the next entity id.
        this.setCustomNameVisible(false);
        nameDisplayEntity = new NameTagStand(customName);
        for (Text line : getExtraNameTagLines()) {
            extraNameTags.add(new NameTagStand(line));
        }

        setAutoViewable(true);
        setAutoViewEntities(true);
        this.addAIGroup(getGoalSelectors(), getTargetSelectors());

        onInit();
    }

    @Override
    public void updateNewViewer(@NotNull Player player) {
        super.updateNewViewer(player);
        if (this instanceof MobPlayerSkin skin) {
            List<PlayerInfoUpdatePacket.Property> properties = new ArrayList<>();
            if (skin.getSkinTexture() != null && skin.getSkinSignature() != null) {
                properties.add(new PlayerInfoUpdatePacket.Property("textures", skin.getSkinTexture(), skin.getSkinSignature()));
            }
            player.sendPackets(
                    new PlayerInfoUpdatePacket(PlayerInfoUpdatePacket.Action.ADD_PLAYER,
                            new PlayerInfoUpdatePacket.Entry(
                                    getUuid(),
                                    "SB_MOB_" + getEntityId(),
                                    properties,
                                    false,
                                    0,
                                    GameMode.SURVIVAL,
                                    customName.asComponent(), // ARI - this is only used in tab for some reason
                                    null,
                                    1, true)),
                    new SpawnEntityPacket(this.getEntityId(), this.getUuid(), EntityType.PLAYER,
                            getPosition(),
                            (float) 0,
                            0,
                            Vec.ZERO),
                    new EntityHeadLookPacket(getEntityId(), 0),
                    new EntityMetaDataPacket(getEntityId(), Map.of(
                            MetadataDef.Avatar.DISPLAYED_MODEL_PARTS_FLAGS.index(),
                            Metadata.Byte((byte) 127) // 127 is all parts
                    ))
            );
        }
    }

    @Override
    public void spawn() {
        super.spawn();
        mobs.add(this);
        addPassenger(nameDisplayEntity);
        for (NameTagStand stand : extraNameTags) {
            stand.setInstance(getInstance(), extraNameTagPosition(extraNameTags.indexOf(stand)));
        }
        updateCustomName(buildNameTag());
        onSpawn();
    }

    public void onInit() {
        // override this
    }

    public void onSpawn() {
        // override this
    }

    public float getNameDisplayHeightOffset() {
        return 0.2f;
    }

    public abstract String getDisplayName();
    public abstract Integer getLevel();
    public abstract List<GoalSelector> getGoalSelectors();
    public abstract List<TargetSelector> getTargetSelectors();
    public abstract ItemStatistics getBaseStatistics();
    public abstract @Nullable SkyBlockLootTable getLootTable();

    public @Nullable SkyBlockLootTable getLootShareTable() {
        return null;
    }
    public abstract SkillCategories getSkillCategory();
    public abstract long damageCooldown();
    public abstract OtherLoot getOtherLoot();
    public abstract List<MobType> getMobTypes();

    /**
     * Whether this mob should collide with other mobs.
     * Override and return false to disable collision for specific mob types.
     */
    public boolean hasCollision() {
        return true;
    }

    /** Turns the mob into its runic form, which has more health, hits harder and drops runes. Called once, on spawn. */
    public void makeRunic() {
        runic = true;
        double health = getAttributeValue(Attribute.MAX_HEALTH) * RunicMobs.HEALTH_MULTIPLIER;
        getAttribute(Attribute.MAX_HEALTH).setBaseValue(health);
        setHealth((float) health);
    }

    public ItemStatistics getStatistics() {
        ItemStatistics statistics = getBaseStatistics().clone();
        if (runic) {
            statistics = statistics
                    .addBase(ItemStatistic.HEALTH, statistics.getOverall(ItemStatistic.HEALTH) * (RunicMobs.HEALTH_MULTIPLIER - 1))
                    .addBase(ItemStatistic.DAMAGE, statistics.getOverall(ItemStatistic.DAMAGE) * (RunicMobs.DAMAGE_MULTIPLIER - 1));
        }
        ItemStatistics toSubtract = ItemStatistics.builder()
            .withBase(ItemStatistic.HEALTH, (double) getHealth())
            .build();

        return statistics.sub(toSubtract);
    }

    /**
     * Minecraft caps the max health attribute at 1024 and Minestom clamps health to it, which would leave
     * every stronger mob with 1024 health. The base value keeps the real figure.
     */
    @Override
    public double getAttributeValue(@NotNull Attribute attribute) {
        return attribute == Attribute.MAX_HEALTH
                ? getAttribute(attribute).getBaseValue()
                : super.getAttributeValue(attribute);
    }

    /** How often the player hit this mob with a swing or an arrow, without Ferocity and damage over time. */
    public int getHitsBy(UUID player) {
        return directHits.getOrDefault(player, 0);
    }

    public void recordHit(UUID player) {
        directHits.merge(player, 1, Integer::sum);
    }

    /** Whether the player's last melee hit on this mob is too recent for another one, which Attack Speed shortens. */
    public boolean isInvulnerableTo(UUID player) {
        return System.currentTimeMillis() < invulnerableUntil.getOrDefault(player, 0L);
    }

    public void startInvulnerability(UUID player, long durationMs) {
        invulnerableUntil.put(player, System.currentTimeMillis() + durationMs);
    }

    @Override
    public boolean damage(@NotNull Damage damage) {
        float healthBefore = getHealth();
        boolean toReturn = super.damage(damage);

        if (toReturn && damage.getAttacker() instanceof SkyBlockPlayer player) {
            player.enterCombat();
            double dealt = Math.max(0, healthBefore - getHealth());
            if (dealt > 0) damageContributions.merge(player.getUuid(), dealt, Double::sum);
            if (damage.getType().equals(DamageType.MAGIC)) {
                ArmorSetEffectDispatcher.onMobHit(player, this, damage.getAmount(), SetHitType.MAGIC);
            }
        }

        setHasBeenDamaged(true);

        Entity sourcePoint = damage.getSource();
        if (sourcePoint != null) {
            takeKnockback(sourcePoint instanceof SkyBlockPlayer player
                            ? (float) (0.4 * ActiveEffectService.knockbackMultiplier(player)) : 0.4f,
                    Math.sin(sourcePoint.getPosition().yaw() * Math.PI / 180),
                    -Math.cos(sourcePoint.getPosition().yaw() * Math.PI / 180));
        }

        updateCustomName(buildNameTag());

        return toReturn;
    }

    @Override
    public void kill() {
        if (isDead()) return;
        super.kill();
        mobs.remove(this);
        removeNameTags();

        SkyBlockPlayer killer = getLastDamageSource() != null
                && getLastDamageSource().getAttacker() instanceof SkyBlockPlayer player ? player : null;
        if (killer != null) rewardKill(killer);

        SkyBlockPlayer looter = lootRecipient(killer);
        if (looter == null) return;
        awardDrops(looter, getLootTable(), false);
        awardLootShares(looter);
        if (runic) RunicMobs.reward(looter, this);
    }

    /** What the kill itself is worth, apart from the drops of {@link #lootRecipient}. */
    protected void rewardKill(SkyBlockPlayer player) {
        HypixelEventHandler.callCustomEvent(new PlayerKilledSkyBlockMobEvent(player, this));
        AccessoryGrowth.count(player, AccessoryGrowth.KILL_COUNTERS);

        awardSkillExperience(player);
        player.playSound(Sound.sound(Key.key("entity." + getEntityType().name().toLowerCase().replace("minecraft:", "") + ".death"), Sound.Source.PLAYER, 1f, 1f), Sound.Emitter.self());
    }

    protected void awardSkillExperience(SkyBlockPlayer player) {
        SkillCategories skill = getSkillCategory();
        double experienceBefore = player.getSkills().getRaw(skill);
        player.getSkills().increase(player, skill, (double) getOtherLoot().getSkillXPAmount(), bonusWisdom(player), this);
        if (skill == SkillCategories.COMBAT && new SkyBlockItem(player.getItemInMainHand())
                .getAttributeHandler().hasEnchantment(EnchantmentType.CHAMPION)) {
            long gained = Math.round(player.getSkills().getRaw(skill) - experienceBefore);
            player.updateItem(PlayerItemOrigin.MAIN_HAND,
                    item -> item.getAttributeHandler().addStackingProgress(EnchantmentType.CHAMPION, gained));
        }
    }

    /** Skill wisdom that only counts for killing this mob. */
    protected double bonusWisdom(SkyBlockPlayer player) {
        if (getSkillCategory() != SkillCategories.COMBAT) return 0;
        SkyBlockItem weapon = new SkyBlockItem(player.getItemInMainHand());
        SkyBlockEnchantment champion = weapon.getAttributeHandler().getEnchantment(EnchantmentType.CHAMPION);
        return BlazeDaggers.combatWisdom(weapon, getMobTypes()) + EndermanKatana.combatWisdom(player, this)
                + EquipmentEffects.combatWisdom(player, this) + WispPets.combatWisdom(player, this)
                + (champion == null ? 0 : EnchantmentChampion.combatWisdom(champion.level()));
    }

    /** Who gets the main drops: the killer, unless the mob belongs to someone. */
    protected @Nullable SkyBlockPlayer lootRecipient(@Nullable SkyBlockPlayer killer) {
        return killer;
    }

    protected Map<UUID, Double> getDamageContributions() {
        return damageContributions;
    }

    private void awardLootShares(SkyBlockPlayer killer) {
        if (net.swofty.type.generic.HypixelConst.isIslandServer()) return;
        String serverType = net.swofty.type.generic.HypixelConst.getTypeLoader().getType().name();
        if (serverType.contains("DUNGEON")) return;

        double requiredDamage = getAttributeValue(Attribute.MAX_HEALTH)
                * (this instanceof net.swofty.type.skyblockgeneric.entity.mob.mobs.slayer.SlayerBossMob ? 0.10 : 0.01);
        damageContributions.entrySet().stream()
                .filter(entry -> !entry.getKey().equals(killer.getUuid()))
                .filter(entry -> entry.getValue() >= requiredDamage)
                .map(entry -> getInstance() == null ? null : getInstance().getPlayerByUuid(entry.getKey()))
                .filter(SkyBlockPlayer.class::isInstance)
                .map(SkyBlockPlayer.class::cast)
                .filter(assistant -> assistant.getPosition().distance(getPosition()) <= 30)
                .sorted(Comparator.comparingDouble((SkyBlockPlayer assistant) ->
                        damageContributions.getOrDefault(assistant.getUuid(), 0D)).reversed())
                .limit(5)
                .forEach(assistant -> {
                    SkyBlockLootTable table = getLootShareTable() == null ? getLootTable() : getLootShareTable();
                    awardDrops(assistant, table, true);
                    assistant.sendMessage("<6><l>LOOT SHARE <e>You received loot for assisting "
                            + killer.getUsername() + "!");
                });
    }

    protected SkyBlockItem createLoot(SkyBlockLootTable.LootRecord drop) {
        return drop.createItem(drop.getAmount());
    }

    protected void awardDrops(SkyBlockPlayer player, @Nullable SkyBlockLootTable table, boolean shared) {
        if (table == null) return;
        List<SkyBlockLootTable.LootRecord> drops = table.roll(player, this, record -> {
            SkyBlockItem item = new SkyBlockItem(record.getItemType());
            List<LootAffector> affectors = new ArrayList<>();
            affectors.add(LootAffector.MAGIC_FIND);
            if (CandyDrops.isCandy(record.getItemType())) affectors.add(LootAffector.CANDY);
            if (item.hasComponent(PetComponent.class)) {
                affectors.add(LootAffector.PET_LUCK);
            }
            return affectors;
        });

        for (SkyBlockLootTable.LootRecord record : drops) {
            if (SkyBlockLootTable.LootRecord.isNone(record)) continue;

            int amount = player.getPetData().dispatch(new PetEvent.MobDrop(
                    player, null, this, record.getItemType(), record.getAmount())).amount();
            SkyBlockItem loot = createLoot(record);
            loot.setAmount(amount);
            AccessoryEffects.recombobulateDrop(player, loot);
            if (player.isInsideDungeon() && DungeonAccessories.gobble(player, loot)) continue;
            player.giveLoot(loot, amount, getPosition());
            record.getRarity().announcement().announce(player, record.getDisplayName());
        }
    }

    /**
     * Slows this mob down for a while. A stronger slow that is still running is kept.
     */
    public void slow(double percent, long durationMs) {
        AttributeInstance speed = getAttribute(Attribute.MOVEMENT_SPEED);
        if (System.currentTimeMillis() < slowedUntil && slowPercent > percent) return;
        slowPercent = percent;
        slowedUntil = System.currentTimeMillis() + durationMs;
        speed.removeModifier(SLOW_MODIFIER);
        speed.addModifier(new AttributeModifier(SLOW_MODIFIER, -Math.clamp(percent / 100, 0, 1),
                AttributeOperation.ADD_MULTIPLIED_TOTAL));
        scheduler().buildTask(() -> {
            if (System.currentTimeMillis() + 50 >= slowedUntil) speed.removeModifier(SLOW_MODIFIER);
        }).delay(Duration.ofMillis(durationMs)).schedule();
    }

    /**
     * Neither moves nor attacks until the stun is over.
     */
    public void stun(long durationMs) {
        slow(100, durationMs);
        setLastAttack(System.currentTimeMillis() + durationMs - damageCooldown());
    }

    public void reduceDamage(double percent, long durationMs) {
        damageReductionPercent = percent;
        damageReducedUntil = System.currentTimeMillis() + durationMs;
    }

    public double getDamageMultiplier() {
        return System.currentTimeMillis() < damageReducedUntil ? 1 - damageReductionPercent / 100 : 1;
    }

    public void reduceHealing(double percent, long durationMs) {
        healingReductionPercent = percent;
        healingReducedUntil = System.currentTimeMillis() + durationMs;
    }

    public double getHealingMultiplier() {
        return System.currentTimeMillis() < healingReducedUntil ? 1 - healingReductionPercent / 100 : 1;
    }

    public void updateCustomName(Text newName) {
        this.customName = newName;
        if (nameDisplayEntity != null) {
            nameDisplayEntity.setText(newName);
        }
    }

    /**
     * The name tag, in Hypixel's form {@code [Lv70] ♨ Mutated Blaze 2,000/2,000❤}. Mods match it
     * with patterns like {@code \[Lv\d+] (?<mobType>[symbols]+)? Mutated Blaze (?<min>.+)/(?<max>.+)❤}.
     */
    public Text buildNameTag() {
        double max = getBaseStatistics().getOverall(ItemStatistic.HEALTH);
        if (getAttribute(Attribute.MAX_HEALTH) != null) {
            max = getAttributeValue(Attribute.MAX_HEALTH);
        }
        StringBuilder symbols = new StringBuilder();
        for (MobType type : getMobTypes()) {
            symbols.append(type.getColor()).append(type.getNameTagSymbol());
        }
        return Text.of("<8>[<7>Lv{}<8>] {} <c>{} <a>{}<f>/<a>{}<c>❤",
                getLevel(),
                Text.parse(symbols.toString()),
                runic ? Text.of("<5>{}", getDisplayName()) : getDisplayName(),
                healthText(getHealth()),
                healthText(max));
    }

    private static String healthText(double health) {
        // Hypixel writes small health figures in full with commas ("4,250/5,000") and big ones
        // abbreviated ("250k/250k", "2M/2M").
        return health >= 100_000 ? SlayerFormat.health(health) : SlayerFormat.commas(Math.max(0, Math.round(health)));
    }

    /** Lines stacked above the name tag, bottom to top. Called during construction; see {@link NameTagStand}. */
    protected List<Text> getExtraNameTagLines() {
        return List.of();
    }

    protected void setExtraNameTagLine(int index, Text text) {
        if (index < extraNameTags.size()) {
            extraNameTags.get(index).setText(text);
        }
    }

    private Pos extraNameTagPosition(int index) {
        SkyBlockMob host = nameTagHost;
        if (host != null) {
            return host.extraNameTagPosition(host.extraNameTags.size() + 1 + index);
        }
        return getPosition().add(0, getBoundingBox().height() + 0.3 + index * 0.3, 0);
    }

    private void moveNameTag(NameTagStand stand, Pos target) {
        if (stand.getInstance() == getInstance() && stand.getPosition().distanceSquared(target) > 0.0025) {
            stand.teleport(target);
        }
    }

    /** Lets this mob's name tags float above those of {@code host} instead of over itself; null brings them back. */
    public void floatNameTagsOver(@Nullable SkyBlockMob host) {
        nameTagHost = host;
        if (host == null) {
            addPassenger(nameDisplayEntity);
        } else {
            removePassenger(nameDisplayEntity);
        }
    }

    private void removeNameTags() {
        if (nameDisplayEntity != null) {
            nameDisplayEntity.remove();
        }
        extraNameTags.forEach(NameTagStand::remove);
    }

    /** Shows or hides the mob together with its name tags. It keeps its entity ids. */
    protected void setVisibleToPlayers(boolean visible) {
        setAutoViewable(visible);
        nameDisplayEntity.setAutoViewable(visible);
        extraNameTags.forEach(stand -> stand.setAutoViewable(visible));
    }

    public boolean wasDamagedBy(UUID player) {
        return damageContributions.containsKey(player);
    }

    /** Removes the mob without a kill: no drops, no XP, no kill events. */
    public void despawnQuietly() {
        remove();
    }

    @Override
    public void remove() {
        mobs.remove(this);
        removeNameTags();
        ThunderboltTracker.cleanupMobCounters(getUuid());
        FireAspectDebuff.extinguish(getUuid());
        super.remove();
    }

    public void updateCustomName(String markup, Object... arguments) {
        updateCustomName(Text.of(markup, arguments));
    }

    public static void runRegionPopulators(Scheduler scheduler) {
        scheduler.submitTask(() -> {
            if (SkyBlockGenericLoader.getLoadedPlayers().isEmpty()) return TaskSchedule.seconds(10);

            ScheduleUtility.forEachIsolated("region populators", MobRegistry.getMobsToRegionPopulate(), mobRegistry -> {
                RegionPopulator regionPopulator = (RegionPopulator) mobRegistry.getMobCache();
                if (!regionPopulator.canPopulate(HypixelConst.getInstanceContainer())) return;

                regionPopulator.getPopulators().forEach(populator -> {
                    RegionType regionType = populator.regionType();
                    int minimumAmountToPopulate = populator.minimumAmountToPopulate();

                    int amountInRegion = 0;

                    for (SkyBlockMob mob : SkyBlockRegion.getMobsInRegion(regionType)) {
                        if (!mobRegistry.equals(MobRegistry.getFromMob(mob))) {
                            continue;
                        }

                        amountInRegion++;
                    }

                    if (amountInRegion < minimumAmountToPopulate) {
                        for (int i = 0; i < minimumAmountToPopulate - amountInRegion; i++)
                            RegionPopulator.populateRegion(mobRegistry, populator);
                    }
                });
            });

            return TaskSchedule.seconds(5);
        });
    }

    @Override
    public void tick(long time) {
        Instance instance = getInstance();
        Pos position = getPosition();

        if (instance == null) {
            return;
        }

        if (!instance.isChunkLoaded(position)) {
            instance.loadChunk(position);
            return;
        }

        // Entity collision handling
        if (hasCollision()) {
            applyEntityCollision();
        }

        // Drive our own vanilla navigator's path-follow loop.
        if (!isFrozen()) this.vanillaNavigator.tick();

        if (nameTagHost != null) {
            moveNameTag(nameDisplayEntity, extraNameTagPosition(-1));
        }
        for (int i = 0; i < extraNameTags.size(); i++) {
            moveNameTag(extraNameTags.get(i), extraNameTagPosition(i));
        }

        try {
            super.tick(time);
        } catch (Exception e) {
            // Suppress odd warnings
        }
    }

    private void applyEntityCollision() {
        for (SkyBlockMob other : mobs) {
            if (other == this || !other.hasCollision()) continue;
            if (other.getInstance() != getInstance()) continue;

            double dx = getPosition().x() - other.getPosition().x();
            double dz = getPosition().z() - other.getPosition().z();
            double distanceSquared = dx * dx + dz * dz;

            // Check if within collision range - using larger hitbox multiplier
            double combinedWidth = (getBoundingBox().width() + other.getBoundingBox().width()) / 2;
            double minDistance = combinedWidth * 1.5;

            if (distanceSquared < minDistance * minDistance && distanceSquared > 0.0001) {
                double distance = Math.sqrt(distanceSquared);
                double overlap = minDistance - distance;

                // Normalize direction
                double nx = dx / distance;
                double nz = dz / distance;

                // Aggressive push to prevent overlap while in motion
                double baseStrength = overlap * 1.2;

                // Extra push if either entity is moving (prevents clipping during movement)
                double thisSpeed = getVelocity().length();
                double otherSpeed = other.getVelocity().length();
                double motionMultiplier = 1.0 + Math.max(thisSpeed, otherSpeed) * 2.0;

                double pushStrength = Math.min(baseStrength * motionMultiplier, 0.8);

                // Apply velocity to both entities (equal and opposite)
                setVelocity(getVelocity().add(nx * pushStrength, 0, nz * pushStrength));
                other.setVelocity(other.getVelocity().add(-nx * pushStrength, 0, -nz * pushStrength));
            }
        }
    }

    public static @NonNull List<SkyBlockMob> getMobFromFuzzyPosition(Pos position) {
        List<SkyBlockMob> mobs = new ArrayList<>();
        for (SkyBlockMob mob : getMobs()) {
            if (MathUtility.isWithinSameBlock(mob.getPosition(), position)) {
                mobs.add(mob);
            }
        }
        return mobs;
    }
}
