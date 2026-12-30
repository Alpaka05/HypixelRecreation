package net.swofty.type.skyblockgeneric.item.handlers.pet.abstr;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import net.minestom.server.coordinate.Point;
import net.minestom.server.entity.LivingEntity;
import net.minestom.server.entity.damage.DamageType;
import net.minestom.server.instance.Instance;
import net.minestom.server.item.Material;
import net.minestom.server.potion.Potion;
import net.minestom.server.potion.PotionEffect;
import net.minestom.server.registry.RegistryKey;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.item.Rarity;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.fishing.catches.CatchPayload;
import net.swofty.type.skyblockgeneric.fishing.catches.TrophyTier;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.handlers.ability.RegisteredAbility;
import net.swofty.type.skyblockgeneric.potion.PotionEffectType;
import net.swofty.type.skyblockgeneric.region.mining.MineableBlock;
import net.swofty.type.skyblockgeneric.skill.SkillCategories;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Getter
@Accessors(fluent = true)
public abstract sealed class PetEvent {
    private final SkyBlockPlayer player;
    private SkyBlockItem pet;

    protected PetEvent(SkyBlockPlayer player, SkyBlockItem pet) {
        this.player = player;
        this.pet = pet;
    }

    public PetEvent pet(SkyBlockItem pet) {
        this.pet = pet;
        return this;
    }

    public Rarity rarity() {
        return pet.getAttributeHandler().getRarity();
    }

    public int level() {
        return pet.getAttributeHandler().getPetData().getAsLevel(rarity());
    }

    public List<SkyBlockMob> mobsAround(Point center, double range) {
        Instance instance = player.getInstance();
        if (instance == null) return List.of();
        return instance.getNearbyEntities(center, range).stream()
                .filter(SkyBlockMob.class::isInstance)
                .map(SkyBlockMob.class::cast)
                .filter(mob -> !mob.isDead())
                .sorted(Comparator.comparingDouble(mob -> mob.getPosition().distanceSquared(center)))
                .toList();
    }

    /**
     * when the mob is killed
     */
    @Getter
    @Accessors(fluent = true)
    public static final class KilledMob extends PetEvent {
        private final SkyBlockMob mob;

        public KilledMob(SkyBlockPlayer player, SkyBlockItem pet, SkyBlockMob mob) {
            super(player, pet);
            this.mob = mob;
        }
    }

    /**
     * when the player jumps
     */
    @Getter
    @Accessors(fluent = true)
    public static final class Jump extends PetEvent {
        public Jump(SkyBlockPlayer player, SkyBlockItem pet) {
            super(player, pet);
        }
    }

    /**
     * after the ability is cast
     */
    @Getter
    @Accessors(fluent = true)
    public static final class AbilityCast extends PetEvent {
        private final RegisteredAbility ability;

        public AbilityCast(SkyBlockPlayer player, SkyBlockItem pet, RegisteredAbility ability) {
            super(player, pet);
            this.ability = ability;
        }
    }

    /**
     * when the time to mine a block is calculated
     */
    @Getter
    @Accessors(fluent = true)
    public static final class BlockMining extends PetEvent {
        private final MineableBlock block;
        @Setter
        private double miningSpeed;

        public BlockMining(SkyBlockPlayer player, SkyBlockItem pet, MineableBlock block, double miningSpeed) {
            super(player, pet);
            this.block = block;
            this.miningSpeed = miningSpeed;
        }
    }

    /**
     * before the mana is consumed
     */
    @Getter
    @Accessors(fluent = true)
    public static final class ManaCost extends PetEvent {
        private final RegisteredAbility ability;
        @Setter
        private double cost;
        @Setter
        private boolean free;

        public ManaCost(SkyBlockPlayer player, SkyBlockItem pet, RegisteredAbility ability, double cost) {
            super(player, pet);
            this.ability = ability;
            this.cost = cost;
        }
    }

    /**
     * when the player regenerates mana
     */
    @Getter
    @Accessors(fluent = true)
    public static final class ManaRegen extends PetEvent {
        @Setter
        private double amount;

        public ManaRegen(SkyBlockPlayer player, SkyBlockItem pet, double amount) {
            super(player, pet);
            this.amount = amount;
        }
    }

    /**
     * when the ability is on cooldown
     */
    @Getter
    @Accessors(fluent = true)
    public static final class AbilityCooldown extends PetEvent {
        private final SkyBlockItem item;
        @Setter
        private double cooldown;  // millis, modified by handlers

        public AbilityCooldown(SkyBlockPlayer player, SkyBlockItem pet, SkyBlockItem item, double cooldown) {
            super(player, pet);
            this.item = item;
            this.cooldown = cooldown;
        }
    }

    /**
     * when the player is taking damage (any source: mob, fall)
     */
    @Getter
    @Accessors(fluent = true)
    public static non-sealed abstract class Damaged extends PetEvent {
        @Nullable
        private final RegistryKey<@NotNull DamageType> type;
        @Setter
        private double damage;

        public Damaged(SkyBlockPlayer player, SkyBlockItem pet, @Nullable RegistryKey<@NotNull DamageType> type, double damage) {
            super(player, pet);
            this.type = type;
            this.damage = damage;
        }
    }

    @Getter
    @Accessors(fluent = true)
    public static final class DamagedByMob extends Damaged {
        private final SkyBlockMob mob;

        public DamagedByMob(SkyBlockPlayer player, SkyBlockItem pet, SkyBlockMob mob, double damage) {
            super(player, pet, DamageType.MOB_ATTACK, damage);
            this.mob = mob;
        }
    }

    /**
     * when the player is taking falling damage
     */
    @Getter
    @Accessors(fluent = true)
    public static final class FallDamage extends Damaged {
        private final int fallHeight;

        public FallDamage(SkyBlockPlayer player, SkyBlockItem pet, double damage, int fallHeight) {
            super(player, pet, DamageType.FALL, damage);
            this.fallHeight = fallHeight;
        }
    }

    /**
     * when the player deals damage (any source: melee, ranged, magic)
     */
    @Getter
    @Accessors(fluent = true)
    public static non-sealed abstract class DamageDealt extends PetEvent {
        private final SkyBlockMob mob;
        @Nullable
        private final SkyBlockItem weapon;
        private final double damage;

        public DamageDealt(SkyBlockPlayer player, SkyBlockItem pet, SkyBlockMob mob,
                           @Nullable SkyBlockItem weapon, double damage) {
            super(player, pet);
            this.mob = mob;
            this.weapon = weapon;
            this.damage = damage;
        }
    }

    /**
     * when the player deals melee damage
     */
    @Getter
    @Accessors(fluent = true)
    public static final class MeleeDamageDealt extends DamageDealt {
        public MeleeDamageDealt(SkyBlockPlayer player, SkyBlockItem pet, SkyBlockMob mob,
                                @Nullable SkyBlockItem weapon, double damage) {
            super(player, pet, mob, weapon, damage);
        }
    }

    /**
     * when the player deals ranged (arrow) damage
     */
    @Getter
    @Accessors(fluent = true)
    public static final class RangedDamageDealt extends DamageDealt {
        public RangedDamageDealt(SkyBlockPlayer player, SkyBlockItem pet, SkyBlockMob mob,
                                 @Nullable SkyBlockItem weapon, double damage) {
            super(player, pet, mob, weapon, damage);
        }
    }

    @Getter
    @Accessors(fluent = true)
    public static final class FishCaught extends PetEvent {
        @Setter
        private CatchPayload payload;
        @Nullable
        private final String regionId;

        public FishCaught(SkyBlockPlayer player, SkyBlockItem pet, CatchPayload payload, @Nullable String regionId) {
            super(player, pet);
            this.payload = payload;
            this.regionId = regionId;
        }
    }

    /**
     * after a block is broken; drop amounts may be changed, extra items go into bonusDrops
     */
    @Getter
    @Accessors(fluent = true)
    public static non-sealed abstract class BlockBroken extends PetEvent {
        private final Material material;
        private final List<SkyBlockItem> drops;
        private final List<SkyBlockItem> bonusDrops = new ArrayList<>();

        protected BlockBroken(SkyBlockPlayer player, SkyBlockItem pet, Material material, List<SkyBlockItem> drops) {
            super(player, pet);
            this.material = material;
            this.drops = drops;
        }

        public void doubleDrops() {
            drops.forEach(drop -> drop.setAmount(drop.getAmount() * 2));
        }
    }

    public static final class CropHarvested extends BlockBroken {
        public CropHarvested(SkyBlockPlayer player, SkyBlockItem pet, Material material, List<SkyBlockItem> drops) {
            super(player, pet, material, drops);
        }
    }

    @Getter
    @Accessors(fluent = true)
    public static final class BlockMined extends BlockBroken {
        private final Point point;
        @Nullable
        private final SkillCategories skill;

        public BlockMined(SkyBlockPlayer player, SkyBlockItem pet, Material material, Point point,
                          @Nullable SkillCategories skill, List<SkyBlockItem> drops) {
            super(player, pet, material, drops);
            this.point = point;
            this.skill = skill;
        }
    }

    /**
     * before the player hits a mob
     */
    @Getter
    @Accessors(fluent = true)
    public static final class OutgoingDamage extends PetEvent {
        private final SkyBlockMob mob;
        private final boolean ranged;
        @Setter
        private double damage;

        public OutgoingDamage(SkyBlockPlayer player, SkyBlockItem pet, SkyBlockMob mob, boolean ranged, double damage) {
            super(player, pet);
            this.mob = mob;
            this.ranged = ranged;
            this.damage = damage;
        }
    }

    /**
     * collects what is added to the additive damage multiplier of a hit
     */
    @Getter
    @Accessors(fluent = true)
    public static final class AdditiveDamage extends PetEvent {
        private final SkyBlockMob mob;
        private final boolean ranged;
        private double percent;

        public AdditiveDamage(SkyBlockPlayer player, SkyBlockItem pet, SkyBlockMob mob, boolean ranged) {
            super(player, pet);
            this.mob = mob;
            this.ranged = ranged;
        }

        public void add(double percent) {
            this.percent += percent;
        }
    }

    /**
     * before Skill XP is added; source is the mob that was killed for it
     */
    @Getter
    @Accessors(fluent = true)
    public static final class SkillExperience extends PetEvent {
        private final SkillCategories skill;
        @Nullable
        private final SkyBlockMob source;
        @Setter
        private double amount;

        public SkillExperience(SkyBlockPlayer player, SkyBlockItem pet, SkillCategories skill, @Nullable SkyBlockMob source, double amount) {
            super(player, pet);
            this.skill = skill;
            this.source = source;
            this.amount = amount;
        }
    }

    /**
     * before the pet gains experience
     */
    @Getter
    @Accessors(fluent = true)
    public static final class PetExperience extends PetEvent {
        @Setter
        private double amount;

        public PetExperience(SkyBlockPlayer player, SkyBlockItem pet, double amount) {
            super(player, pet);
            this.amount = amount;
        }
    }

    /**
     * when the chance of a mob drop is rolled
     */
    @Getter
    @Accessors(fluent = true)
    public static final class LootChance extends PetEvent {
        @Nullable
        private final LivingEntity mob;
        private final ItemType item;
        @Setter
        private double chance;

        public LootChance(SkyBlockPlayer player, SkyBlockItem pet, @Nullable LivingEntity mob, ItemType item, double chance) {
            super(player, pet);
            this.mob = mob;
            this.item = item;
            this.chance = chance;
        }
    }

    /**
     * when a mob drop is handed out
     */
    @Getter
    @Accessors(fluent = true)
    public static final class MobDrop extends PetEvent {
        private final SkyBlockMob mob;
        private final ItemType item;
        @Setter
        private int amount;

        public MobDrop(SkyBlockPlayer player, SkyBlockItem pet, SkyBlockMob mob, ItemType item, int amount) {
            super(player, pet);
            this.mob = mob;
            this.item = item;
            this.amount = amount;
        }
    }

    /**
     * when a minion on the island of the player calculates its speed
     */
    @Getter
    @Accessors(fluent = true)
    public static final class MinionSpeed extends PetEvent {
        private final ItemType minion;
        @Setter
        private double percentage;

        public MinionSpeed(SkyBlockPlayer player, SkyBlockItem pet, ItemType minion, double percentage) {
            super(player, pet);
            this.minion = minion;
            this.percentage = percentage;
        }
    }

    /**
     * when the player drinks a potion
     */
    @Getter
    @Accessors(fluent = true)
    public static final class PotionDuration extends PetEvent {
        private final PotionEffectType effect;
        @Setter
        private long durationMs;

        public PotionDuration(SkyBlockPlayer player, SkyBlockItem pet, PotionEffectType effect, long durationMs) {
            super(player, pet);
            this.effect = effect;
            this.durationMs = durationMs;
        }
    }

    /** When the player drinks a God Potion, which no other duration boost applies to. */
    @Getter
    @Accessors(fluent = true)
    public static final class GodPotionDuration extends PetEvent {
        @Setter
        private long durationMs;

        public GodPotionDuration(SkyBlockPlayer player, SkyBlockItem pet, long durationMs) {
            super(player, pet);
            this.durationMs = durationMs;
        }
    }

    /**
     * when the player starts to brew potions
     */
    @Getter
    @Accessors(fluent = true)
    public static final class BrewingTime extends PetEvent {
        @Setter
        private double seconds;

        public BrewingTime(SkyBlockPlayer player, SkyBlockItem pet, double seconds) {
            super(player, pet);
            this.seconds = seconds;
        }
    }

    /**
     * when the player gains a currency that is not an item
     */
    @Getter
    @Accessors(fluent = true)
    public static final class ResourceGain extends PetEvent {
        private final Resource resource;
        @Setter
        private double amount;

        public ResourceGain(SkyBlockPlayer player, SkyBlockItem pet, Resource resource, double amount) {
            super(player, pet);
            this.resource = resource;
            this.amount = amount;
        }
    }

    /**
     * when a thrown axe hits a tree
     */
    @Getter
    @Setter
    @Accessors(fluent = true)
    public static final class AxeThrow extends PetEvent {
        private double sweep;
        private double foragingFortune;

        public AxeThrow(SkyBlockPlayer player, SkyBlockItem pet) {
            super(player, pet);
        }
    }

    /**
     * when the chance of a Trophy Fish tier is calculated
     */
    @Getter
    @Accessors(fluent = true)
    public static final class TrophyTierChance extends PetEvent {
        private final TrophyTier tier;
        @Setter
        private double chance;

        public TrophyTierChance(SkyBlockPlayer player, SkyBlockItem pet, TrophyTier tier, double chance) {
            super(player, pet);
            this.tier = tier;
            this.chance = chance;
        }
    }

    /**
     * after the player fished up a Sea Creature
     */
    @Getter
    @Accessors(fluent = true)
    public static final class SeaCreatureSpawned extends PetEvent {
        private final SkyBlockMob mob;

        public SeaCreatureSpawned(SkyBlockPlayer player, SkyBlockItem pet, SkyBlockMob mob) {
            super(player, pet);
            this.mob = mob;
        }
    }

    /**
     * when a killed Zealot may turn into a special one
     */
    @Getter
    @Accessors(fluent = true)
    public static final class SpecialZealotChance extends PetEvent {
        @Setter
        private double chance;

        public SpecialZealotChance(SkyBlockPlayer player, SkyBlockItem pet, double chance) {
            super(player, pet);
            this.chance = chance;
        }
    }

    /**
     * once per second while the pet is active
     */
    @Getter
    @Accessors(fluent = true)
    public static final class Pulse extends PetEvent {
        public Pulse(SkyBlockPlayer player, SkyBlockItem pet) {
            super(player, pet);
        }

        /**
         * Keeps a vanilla effect running without weakening one that comes from somewhere else.
         */
        public void keepEffect(PotionEffect effect, int level) {
            int amplifier = level - 1;
            if (player().hasEffect(effect) && player().getEffectLevel(effect) > amplifier) return;
            player().addEffect(new Potion(effect, amplifier, 220, Potion.ICON_FLAG));
        }
    }

    public enum Resource {
        SOWDUST,
        COPPER,
        MITHRIL_POWDER
    }
}
