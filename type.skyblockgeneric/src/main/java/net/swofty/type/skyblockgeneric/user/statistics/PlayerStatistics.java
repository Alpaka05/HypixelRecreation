package net.swofty.type.skyblockgeneric.user.statistics;

import net.swofty.commons.skyblock.item.Rarity;
import net.swofty.type.skyblockgeneric.harp.HarpSongs;
import net.swofty.type.skyblockgeneric.item.handlers.accessory.AccessoryGrowth;
import net.swofty.type.skyblockgeneric.item.handlers.accessory.AccessoryMovement;
import net.swofty.type.skyblockgeneric.hunting.AttributeCombat;
import net.swofty.type.skyblockgeneric.item.handlers.interactable.ReaperPepper;
import java.util.function.Predicate;
import lombok.Getter;
import lombok.NonNull;
import lombok.Setter;
import net.kyori.adventure.bossbar.BossBar;
import net.minestom.server.MinecraftServer;
import net.minestom.server.entity.LivingEntity;
import net.minestom.server.entity.Player;
import net.minestom.server.entity.attribute.Attribute;
import net.minestom.server.item.Material;
import net.minestom.server.timer.ExecutionType;
import net.minestom.server.timer.Scheduler;
import net.minestom.server.timer.TaskSchedule;
import net.swofty.commons.StringUtility;
import net.swofty.commons.skyblock.PackSprite;
import net.swofty.commons.text.Text;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.item.PotatoType;
import net.swofty.commons.skyblock.item.attribute.attributes.ItemAttributeHotPotatoBookData;
import net.swofty.commons.skyblock.item.attribute.attributes.ItemAttributeRuneInfusedWith;
import net.swofty.commons.skyblock.item.reforge.Reforge;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.generic.data.datapoints.DatapointStringList;
import net.swofty.type.generic.utility.ScheduleUtility;
import net.swofty.type.skyblockgeneric.SkyBlockGenericLoader;
import net.swofty.type.skyblockgeneric.accessory.AccessoryPower;
import net.swofty.type.skyblockgeneric.accessory.BagPower;
import net.swofty.type.skyblockgeneric.accessory.TuningStat;
import net.swofty.type.skyblockgeneric.bestiary.BestiaryData;
import net.swofty.type.skyblockgeneric.bestiary.BestiaryMilestones;
import net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointInventory;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointSkills;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointSkyBlockExperience;
import net.swofty.type.skyblockgeneric.enchantment.ArmorEnchantments;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentType;
import net.swofty.type.skyblockgeneric.enchantment.SkyBlockEnchantment;
import net.swofty.type.skyblockgeneric.enchantment.abstr.EventBasedEnchant;
import net.swofty.type.skyblockgeneric.enchantment.abstr.PlayerStatisticEnchant;
import net.swofty.type.skyblockgeneric.enchantment.debuff.LethalityDebuff;
import net.swofty.type.skyblockgeneric.entity.mob.BestiaryMob;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.event.value.SkyBlockValueEvent;
import net.swofty.type.skyblockgeneric.event.value.events.RegenerationValueUpdateEvent;
import net.swofty.type.skyblockgeneric.farming.contest.FarmingUpgrades;
import net.swofty.type.skyblockgeneric.fishing.bayou.BayouChapterService;
import net.swofty.type.skyblockgeneric.fishing.ship.FishingShipService;
import net.swofty.type.skyblockgeneric.gems.Gemstone;
import net.swofty.type.skyblockgeneric.hunting.AttributeEffectService;
import net.swofty.type.skyblockgeneric.elections.ElectionManager;
import net.swofty.type.skyblockgeneric.elections.SkyBlockMayor;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.slayer.SlayerBossMob;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.components.AccessoryComponent;
import net.swofty.type.skyblockgeneric.item.components.ConstantStatisticsComponent;
import net.swofty.type.skyblockgeneric.item.components.IslandStatisticsComponent;
import net.swofty.type.skyblockgeneric.item.components.ItemRequirementsComponent;
import net.swofty.type.skyblockgeneric.item.components.PetComponent;
import net.swofty.type.skyblockgeneric.item.components.SkullHeadComponent;
import net.swofty.type.skyblockgeneric.item.handlers.accessory.AccessoryPassives;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetAbility;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetEvent;
import net.swofty.type.skyblockgeneric.item.components.StandardItemComponent;
import net.swofty.type.skyblockgeneric.item.handlers.ability.WeaponPassives;
import net.swofty.type.skyblockgeneric.item.handlers.ability.abilities.CrimsonWeapons;
import net.swofty.type.skyblockgeneric.item.handlers.accessory.AccessoryEffects;
import net.swofty.type.skyblockgeneric.item.handlers.accessory.AccessoryToggle;
import net.swofty.type.skyblockgeneric.item.handlers.accessory.SoulflowAccessories;
import net.swofty.type.skyblockgeneric.item.handlers.equipment.CrimsonEquipment;
import net.swofty.type.skyblockgeneric.item.handlers.reforge.ReforgeBonuses;
import net.swofty.type.skyblockgeneric.item.handlers.equipment.EquipmentEffects;
import net.swofty.type.skyblockgeneric.item.set.ArmorSetEffectDispatcher;
import net.swofty.type.skyblockgeneric.item.set.ArmorSetRegistry;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSet;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetEffect;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetContext;
import net.swofty.type.skyblockgeneric.item.updater.PlayerItemOrigin;
import net.swofty.type.skyblockgeneric.item.upgrade.DungeonStatistics;
import net.swofty.type.skyblockgeneric.item.upgrade.EssencePerk;
import net.swofty.type.skyblockgeneric.item.upgrade.ItemModifier;
import net.swofty.type.skyblockgeneric.levels.unlocks.SkyBlockLevelStatisticUnlock;
import net.swofty.type.skyblockgeneric.mission.MissionData;
import net.swofty.type.skyblockgeneric.mission.SkyBlockProgressMission;
import net.swofty.type.skyblockgeneric.deployable.Deployables;
import net.swofty.type.skyblockgeneric.potion.ActiveEffectService;
import net.swofty.type.skyblockgeneric.region.RegionType;
import net.swofty.type.skyblockgeneric.skill.SkillCategories;
import net.swofty.type.skyblockgeneric.skill.SkillCategory;
import net.swofty.type.skyblockgeneric.skilltree.HotfAbilityService;
import net.swofty.type.skyblockgeneric.skilltree.HotfPerks;
import net.swofty.type.skyblockgeneric.skilltree.HotmAbilityService;
import net.swofty.type.skyblockgeneric.skilltree.HotmPerks;
import net.swofty.type.skyblockgeneric.slayer.gear.TarantulaGear;
import net.swofty.type.skyblockgeneric.user.SkyBlockActionBar;
import net.swofty.type.skyblockgeneric.slayer.SlayerRewards;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class PlayerStatistics {
    private static final Map<Player, BossBar> barCache = new ConcurrentHashMap<>();
    /** Pet Scores that grant one more Magic Find each. */
    private static final double PATHFINDER_MAGIC_FIND = 20;
    private static final int[] PET_SCORE_MAGIC_FIND = {10, 25, 50, 75, 100, 130, 175, 225, 275, 325, 375, 450, 500};

    private final SkyBlockPlayer player;
    @Setter
    @Getter
    private double healthRegenerationPercentBonus;
    @Setter
    @Getter
    private double manaRegenerationPercentBonus;
    @Getter
    private ItemStatistics accessoryStatistics = ItemStatistics.builder().build();
    /** As of the last {@link #updateAccessoryStatistics}, for what asks with every hit. */
    @Getter
    private volatile int accessoryPower;
    @Getter
    private volatile Set<ItemType> activeAccessories = Set.of();
    @Getter
    private volatile List<SkyBlockItem> activeAccessoryItems = List.of();
    private final List<TemporaryStatistic> temporaryStatistics = Collections.synchronizedList(new ArrayList<>());
    private final List<TemporaryConditionalStatistic> temporaryConditionalStatistics = Collections.synchronizedList(new ArrayList<>());

    public PlayerStatistics(SkyBlockPlayer player) {
        this.player = player;
    }

    public @Nullable SkyBlockItem getItemWithRune(ItemType runeType) {
        List<SkyBlockItem> piecesToCheck = getPossibleRuneItems();

        for (SkyBlockItem item : piecesToCheck) {
            if (item == null) continue;
            ItemAttributeRuneInfusedWith.RuneData runeData = item.getAttributeHandler().getRuneData();
            if (!runeData.hasRune()) continue;
            if (runeData.getRuneType() != runeType) continue;

            return item;
        }

        return null;
    }

    private List<SkyBlockItem> getPossibleRuneItems() {
        ArrayList<SkyBlockItem> piecesToCheck = new ArrayList<>();
        PlayerItemOrigin.OriginCache cache = PlayerItemOrigin.getFromCache(player.getUuid());

        piecesToCheck.add(getMainHandItem());
        piecesToCheck.add(cache.get(PlayerItemOrigin.HELMET));
        piecesToCheck.add(cache.get(PlayerItemOrigin.CHESTPLATE));
        piecesToCheck.add(cache.get(PlayerItemOrigin.LEGGINGS));
        piecesToCheck.add(cache.get(PlayerItemOrigin.BOOTS));

        return piecesToCheck;
    }

    public ItemStatistics allArmorStatistics(SkyBlockPlayer causer, LivingEntity enemy) {
        PlayerItemOrigin.OriginCache cache = PlayerItemOrigin.getFromCache(player.getUuid());
        ArrayList<SkyBlockItem> armorPieces = new ArrayList<>();

        armorPieces.add(cache.get(PlayerItemOrigin.HELMET));
        armorPieces.add(cache.get(PlayerItemOrigin.CHESTPLATE));
        armorPieces.add(cache.get(PlayerItemOrigin.LEGGINGS));
        armorPieces.add(cache.get(PlayerItemOrigin.BOOTS));

        ItemStatistics total = ItemStatistics.builder().build();
        for (SkyBlockItem item : armorPieces) {
            if (hasConstantStatistics(item) || !ItemRequirementsComponent.canUse(item, player))
                continue;

            total = ItemStatistics.add(total, itemStatistics(item, causer, enemy));
        }
		List<ArmorSetRegistry> wornSets = getWornArmorSets();
		for (ArmorSetRegistry armorSetRegistry : wornSets) {
			ArmorSet armorSet = armorSetRegistry.create();
			total = ItemStatistics.add(total, armorSet.getStatistics(player));
		}
        if (enemy != null) total = ItemStatistics.add(total, ArmorSetEffectDispatcher.getStatisticsAgainst(player, enemy));
        return total;
    }

    /**
     * Statistics of the worn armor pieces that match, including their reforges, gemstones and enchantments.
     */
    public ItemStatistics wornArmorStatistics(Predicate<ItemType> filter) {
        ItemStatistics total = ItemStatistics.empty();
        for (SkyBlockItem item : getPossibleRuneItems().subList(1, 5)) {
            if (item == null || item.getAttributeHandler().getPotentialType() == null) continue;
            if (!filter.test(item.getAttributeHandler().getPotentialType())) continue;
            if (!ItemRequirementsComponent.canUse(item, player)) continue;
            total = ItemStatistics.add(total, itemStatistics(item, null, null));
        }
        return total;
    }

    public ItemStatistics hotPotatoBookStatistics() {
        ItemStatistics total = ItemStatistics.empty();
        for (SkyBlockItem item : getPossibleRuneItems()) {
            if (item != null) total = getHotPotatoBookStatistics(item, total);
        }
        return total;
    }

    // Returns a map of Level : Amount of that level
    public @NonNull Map<Integer, Integer> getAllOfEnchants(EnchantmentType enchantmentType,
                                                           boolean includeAccessories) {
        List<SkyBlockItem> toCheck = new ArrayList<>();
        PlayerItemOrigin.OriginCache cache = PlayerItemOrigin.getFromCache(player.getUuid());

        toCheck.add(getMainHandItem());
        toCheck.add(cache.get(PlayerItemOrigin.HELMET));
        toCheck.add(cache.get(PlayerItemOrigin.CHESTPLATE));
        toCheck.add(cache.get(PlayerItemOrigin.LEGGINGS));
        toCheck.add(cache.get(PlayerItemOrigin.BOOTS));

        if (includeAccessories) {
            toCheck.addAll(player.getAccessoryBag().getAllAccessories());
        }

        Map<Integer, Integer> enchantLevels = new HashMap<>();

        for (SkyBlockItem item : toCheck) {
            if (item == null) continue;

            for (SkyBlockEnchantment enchantment : item.getAttributeHandler().getEnchantments().toList()) {
                if (enchantment.type() != enchantmentType || !enchantment.isUsableBy(player)) continue;

                int level = enchantment.level();
                enchantLevels.merge(level, 1, Integer::sum);
            }
        }

        return enchantLevels;
    }

    public ItemStatistics mainHandStatistics(SkyBlockPlayer causer, LivingEntity enemy) {
        SkyBlockItem item = getMainHandItem();

        if (hasConstantStatistics(item))
            return ItemStatistics.empty();
        if (item.hasComponent(StandardItemComponent.class)) {
            StandardItemComponent standardItem = item.getComponent(StandardItemComponent.class);
            if (standardItem.getType().isArmor())
                return ItemStatistics.empty();
        }

        ItemStatistics passives = ItemStatistics.add(CrimsonWeapons.getStatistics(item, enemy), WeaponPassives.statistics(player, item));
        return ItemStatistics.add(passives, itemStatistics(item, causer, enemy));
    }

    public ItemStatistics petStatistics(@Nullable LivingEntity entity) {
        ItemStatistics stats = ItemStatistics.empty();
        for (SkyBlockItem pet : player.getPetData().getActivePets()) {
            stats = ItemStatistics.add(stats, petStats(pet, entity));
        }
        return stats;
    }

    /** The statistics of the enabled pet and its pet item, without what its abilities grant. */
    public ItemStatistics enabledPetStatistics() {
        SkyBlockItem pet = player.getPetData().getEnabledPet();
        if (pet == null) return ItemStatistics.empty();
        return ItemStatistics.multiply(pet.getComponent(PetComponent.class).getStatistics(pet),
                TarantulaGear.petStatMultiplier(player, pet.getAttributeHandler().getPotentialType()));
    }

    private ItemStatistics petStats(SkyBlockItem pet, @Nullable LivingEntity entity) {
        ItemStatistics stats = player.getPetData().getEnabledPet() == pet ? enabledPetStatistics() : ItemStatistics.empty();
        for (PetAbility ability : player.getPetData().getAbilities(pet)) {
            stats = ItemStatistics.add(stats, ability.getStatistics(player, pet, entity));
        }
        return stats;
    }

    public ItemStatistics spareStatistics() {
        ItemStatistics spare = ItemStatistics.builder().build();

        spare = ItemStatistics.add(spare, bestiaryMilestoneStatistics());
        spare = ItemStatistics.add(spare, pestBestiaryStatistics());
        spare = ItemStatistics.add(spare, catacombsStatistics());
        spare = ItemStatistics.add(spare, petScoreStatistics());

        spare = ItemStatistics.add(spare, FishingShipService.getStatistics(player.getShipState()));
        spare = ItemStatistics.add(spare, BayouChapterService.getStatistics(player));

        DatapointSkills.PlayerSkills skills = player.getSkills();
        spare = ItemStatistics.add(spare, skills.getSkillStatistics());
        spare = ItemStatistics.add(spare, SlayerRewards.statistics(player.getSlayerData()));
        spare = ItemStatistics.add(spare, ReaperPepper.getStatistics(player));
        spare = ItemStatistics.add(spare, HarpSongs.getStatistics(player));
        spare = ItemStatistics.add(spare, FarmingUpgrades.getStatistics(player));

        DatapointSkyBlockExperience.PlayerSkyBlockExperience experience = player.getSkyBlockExperience();
        for (int i = 1; i <= experience.getLevel().asInt(); i++) {
            var requirement = net.swofty.type.skyblockgeneric.levels.SkyBlockLevelRequirement.getLevel(i);
            if (requirement == null) continue;
            List<SkyBlockLevelStatisticUnlock> unlocks = requirement.getStatisticUnlocks();
            for (SkyBlockLevelStatisticUnlock unlock : unlocks) {
                spare = ItemStatistics.add(spare, unlock.getStatistics());
            }
        }

        return spare;
    }

    private ItemStatistics bestiaryMilestoneStatistics() {
        return ItemStatistics.empty().addBase(ItemStatistic.HEALTH,
                (double) player.getBestiaryData().getMilestone() * BestiaryMilestones.HEALTH_PER_MILESTONE);
    }

    private ItemStatistics pestBestiaryStatistics() {
        return ItemStatistics.empty().addBase(ItemStatistic.FARMING_FORTUNE,
                BestiaryData.farmingFortune(player.getBestiaryData().getPestTiers()));
    }

    private ItemStatistics catacombsStatistics() {
        return ItemStatistics.empty().addBase(ItemStatistic.HEALTH, player.getDungeonData().catacombsLevel() * 2D);
    }

    private ItemStatistics petScoreStatistics() {
        return ItemStatistics.empty().addBase(ItemStatistic.MAGIC_FIND, petScoreMagicFind(player.getPetData().getPetScore()));
    }

    static double petScoreMagicFind(int petScore) {
        return Arrays.stream(PET_SCORE_MAGIC_FIND).filter(threshold -> petScore >= threshold).count();
    }

    public long getInvulnerabilityTime() {
        return invulnerabilityTicks(allStatistics().getOverall(ItemStatistic.BONUS_ATTACK_SPEED));
    }

    static long invulnerabilityTicks(double bonusAttackSpeed) {
        return Math.round(10 / (1 + bonusAttackSpeed / 100));
    }


    public ItemStatistics allStatistics() {
        return allStatistics(null, null);
    }

    public ItemStatistics allStatistics(SkyBlockPlayer causer, LivingEntity enemy) {
        if (player.isReducedToBaseStatistics()) return ItemStatistic.getOfAllBaseValues();
        ItemStatistics base = allNonPetStatistics(causer, enemy);
        return HotfPerks.convertStatistics(player, applyArmorConversions(ItemStatistics.add(base, petStatistics(enemy))));
    }

    private ItemStatistics applyArmorConversions(ItemStatistics total) {
        Set<ItemType> wornItems = ArmorSetContext.getWornItems(player);
        for (ArmorSetRegistry registry : ArmorSetRegistry.getWornSets(wornItems)) {
            ArmorSetContext context = new ArmorSetContext(registry, player, wornItems, registry.getWornPieceCount(wornItems));
            for (ArmorSetEffect effect : registry.getEffects()) {
                if (effect.isActive(context)) total = effect.convertStatistics(context, total);
            }
        }
        return total;
    }

    public ItemStatistics allNonPetStatistics(SkyBlockPlayer causer, LivingEntity enemy) {
        ItemStatistics base = ItemStatistics.builder().build();
        if (enemy instanceof BestiaryMob bestiaryMob) base = ItemStatistics.add(base, getBestiaryStatistics(causer, bestiaryMob));
        base = ItemStatistics.add(base, allArmorStatistics(causer, enemy));
        base = ItemStatistics.add(base, equipmentStatistics(causer, enemy));
        base = ItemStatistics.add(base, mainHandStatistics(causer, enemy));
        base = ItemStatistics.add(base, spareStatistics());
        base = ItemStatistics.add(base, getTemporaryStatistics());
        base = ItemStatistics.add(base, PlayerBuffs.statistics(player, enemy));
        base = ItemStatistics.add(base, accessoryStatistics);
        base = ItemStatistics.add(base, AccessoryEffects.statistics(player, enemy));
        base = ItemStatistics.add(base, AttributeEffectService.statistics(player, enemy));
        base = ItemStatistics.add(base, HotmPerks.statistics(player));
        base = ItemStatistics.add(base, HotfPerks.statistics(player));
        base = ItemStatistics.add(base, HotfAbilityService.statistics(player));
        base = ItemStatistics.add(base, EssencePerk.statistics(player));
        base = ItemStatistics.add(base, pickaxeAbilityStatistics());
        base = ItemStatistics.add(base, ItemStatistic.getOfAllBaseValues());
        return base;
    }

    private ItemStatistics pickaxeAbilityStatistics() {
        if (HotmAbilityService.isActive(player, HotmAbilityService.GEMSTONE_INFUSION)) {
            SkyBlockItem tool = getMainHandItem();
            return HotmAbilityService.isPickaxe(tool)
                    ? getGemstoneStatistics(tool, ItemStatistics.empty()) : ItemStatistics.empty();
        }
        return HotmAbilityService.statistics(player);
    }

    public List<StatisticSource> statisticSources() {
        Map<String, List<StatisticModifier>> grouped = new java.util.LinkedHashMap<>();
        for (StatisticModifier modifier : statisticModifiers()) {
            String key = modifier.sourceType().name() + "\0" +
                (modifier.parentName() == null ? modifier.name() : modifier.parentName());
            grouped.computeIfAbsent(key, ignored -> new ArrayList<>()).add(modifier);
        }

        List<StatisticSource> sources = new ArrayList<>();
        for (List<StatisticModifier> modifiers : grouped.values()) {
            StatisticModifier first = modifiers.getFirst();
            ItemStatistics total = ItemStatistics.empty();
            for (StatisticModifier modifier : modifiers) total = ItemStatistics.add(total, modifier.statistics());
            String name = first.parentName() == null ? first.name() : first.parentName();
            sources.add(new StatisticSource(name, first.material(), first.texture(), total,
                first.sourceType(), List.copyOf(modifiers)));
        }
        return sources;
    }

    public List<StatisticModifier> statisticModifiers() {
        List<StatisticModifier> modifiers = new ArrayList<>();
        PlayerItemOrigin.OriginCache cache = PlayerItemOrigin.getFromCache(player.getUuid());
        addItemModifiers(modifiers, cache.get(PlayerItemOrigin.HELMET), StatisticSourceType.ARMOR);
        addItemModifiers(modifiers, cache.get(PlayerItemOrigin.CHESTPLATE), StatisticSourceType.ARMOR);
        addItemModifiers(modifiers, cache.get(PlayerItemOrigin.LEGGINGS), StatisticSourceType.ARMOR);
        addItemModifiers(modifiers, cache.get(PlayerItemOrigin.BOOTS), StatisticSourceType.ARMOR);
		for (ArmorSetRegistry armorSetRegistry : getWornArmorSets()) {
			ArmorSet armorSet = armorSetRegistry.create();
			addModifier(modifiers, armorSetRegistry.getDisplayName() + " Set Bonus",
				armorSet.getStatistics(player), StatisticSourceType.ARMOR,
				StatisticModifierType.ABILITY_PASSIVE, null, Material.IRON_CHESTPLATE, null);
		}

        DatapointInventory inventory = player.getSkyblockDataHandler()
            .get(SkyBlockDataHandler.Data.INVENTORY, DatapointInventory.class);
        for (net.swofty.commons.skyblock.item.UnderstandableSkyBlockItem serialized : List.of(
            inventory.getValue().getNecklace(), inventory.getValue().getCloak(),
            inventory.getValue().getBelt(), inventory.getValue().getGloves())) {
            addItemModifiers(modifiers, new SkyBlockItem(serialized), StatisticSourceType.EQUIPMENT);
        }

        addItemModifiers(modifiers, getMainHandItem(), StatisticSourceType.HELD_ITEM);
        addProgressionModifiers(modifiers);
        addModifier(modifiers, "Attributes", AttributeEffectService.statistics(player, null),
                StatisticSourceType.ATTRIBUTE, StatisticModifierType.ATTRIBUTE, null, Material.PRISMARINE_SHARD, null);
        addModifier(modifiers, "Heart of the Mountain", HotmPerks.statistics(player),
                StatisticSourceType.HEART_OF_THE_MOUNTAIN, StatisticModifierType.PROGRESSION, null, Material.EMERALD, null);
        addModifier(modifiers, "Heart of the Forest", HotfPerks.statistics(player),
                StatisticSourceType.HEART_OF_THE_FOREST, StatisticModifierType.PROGRESSION, null, Material.JUNGLE_SAPLING, null);
        addModifier(modifiers, "Axe Ability", HotfAbilityService.statistics(player),
                StatisticSourceType.TEMPORARY_BUFF, StatisticModifierType.BUFF, null, Material.OAK_SAPLING, null);
        addModifier(modifiers, "Essence Perks", EssencePerk.statistics(player),
                StatisticSourceType.OTHER, StatisticModifierType.PROGRESSION, null, Material.NETHER_WART, null);
        addModifier(modifiers, "Pickaxe Ability", pickaxeAbilityStatistics(),
                StatisticSourceType.TEMPORARY_BUFF, StatisticModifierType.BUFF, null, Material.EMERALD_BLOCK, null);
        addTemporaryModifiers(modifiers);

        for (SkyBlockItem pet : player.getPetData().getActivePets()) {
            addModifier(modifiers, pet.getDisplayName(), petStats(pet, null),
                StatisticSourceType.PET, StatisticModifierType.BASIC, null, pet.getMaterial(), texture(pet));
        }

        for (SkyBlockItem accessory : player.getEffectiveAccessories()) {
            if (AccessoryToggle.isEnabled(accessory)) addItemModifiers(modifiers, accessory, StatisticSourceType.ACCESSORY_BAG);
        }
        addModifier(modifiers, "Accessory Abilities", AccessoryEffects.statistics(player, null),
                StatisticSourceType.ACCESSORY_BAG, StatisticModifierType.ABILITY_PASSIVE, null, Material.REDSTONE, null);
        BagPower power = player.getAccessoryPowers().getSelected();
        int accessoryPower = player.getMagicalPower();
        addModifier(modifiers, power.getDisplayName(), power.statistics(accessoryPower),
            StatisticSourceType.THAUMATURGIST_POWER, StatisticModifierType.PROGRESSION, null, Material.LAPIS_LAZULI, null);
        addModifier(modifiers, "Tuning", tuningStatistics(),
            StatisticSourceType.TUNING, StatisticModifierType.PROGRESSION, null, Material.COMPARATOR, null);
        modifiers.add(new StatisticModifier("Base Value", Material.NETHER_STAR, null,
            ItemStatistic.getOfAllBaseValues(), StatisticSourceType.INNATE, StatisticModifierType.INNATE, null));
        return modifiers;
    }

	private List<ArmorSetRegistry> getWornArmorSets() {
		return ArmorSetRegistry.getWornSets(ArmorSetContext.getWornItems(player));
	}

    /**
     * the updater skips the main hand while a menu is open, which causes
     * stat menus displaying wrong stats.
     */
    private SkyBlockItem getMainHandItem() {
        return new SkyBlockItem(player.getInventory().getItemStack(player.getHeldSlot()));
    }

    /** Accessories work from anywhere in the inventory, so they add nothing on top when held or worn. */
    private static boolean hasConstantStatistics(SkyBlockItem item) {
        return item.hasComponent(ConstantStatisticsComponent.class) || item.hasComponent(AccessoryComponent.class);
    }

    private ItemStatistics tuningStatistics() {
        return TuningStat.statistics(TuningStat.limit(player.getAccessoryPowers().getTuning(), player.getTuningPoints()));
    }

    private void addItemModifiers(List<StatisticModifier> modifiers, SkyBlockItem item, StatisticSourceType sourceType) {
        if (item == null || item.isAir()
            || (sourceType == StatisticSourceType.ARMOR && !ItemRequirementsComponent.canUse(item, player))
            || (hasConstantStatistics(item)
            && sourceType != StatisticSourceType.ACCESSORY_BAG)) return;
        String parent = item.getDisplayName();
        Material material = item.getMaterial();
        String texture = texture(item);
        addModifier(modifiers, "Base Value", item.getAttributeHandler().getBaseStatistics(),
            sourceType, StatisticModifierType.BASIC, parent, material, texture);
        addModifier(modifiers, parent + " Passive", item.getAttributeHandler().getExtraDynamicStatistics(),
            sourceType, StatisticModifierType.ABILITY_PASSIVE, parent, material, texture);
        if (sourceType == StatisticSourceType.HELD_ITEM) {
            addModifier(modifiers, parent + " Passive", WeaponPassives.statistics(player, item),
                sourceType, StatisticModifierType.ABILITY_PASSIVE, parent, material, texture);
        }

        if (item.getAttributeHandler().getReforge() != null) {
            addModifier(modifiers, item.getAttributeHandler().getReforge().getName() + " Reforge",
                getReforgeStatistics(item, ItemStatistics.empty()), sourceType,
                StatisticModifierType.REFORGE, parent, material, texture);
        }
        addModifier(modifiers, "Gemstones", getGemstoneStatistics(item, ItemStatistics.empty()),
            sourceType, StatisticModifierType.GEMSTONE, parent, material, texture);
        for (SkyBlockEnchantment enchantment : item.getAttributeHandler().getEnchantments().toList()) {
            if (!enchantment.isUsableBy(player)) continue;
            String name = enchantment.type().getName() + " " + StringUtility.getAsRomanNumeral(enchantment.level());
            ItemStatistics statistics = enchantment.type().getEnch().getStatistics(enchantment.level());
            if (enchantment.type().getEnch() instanceof PlayerStatisticEnchant playerStatistic) {
                statistics = ItemStatistics.add(statistics, playerStatistic.getStatistics(player, enchantment.level()));
            }
            addModifier(modifiers, name, statistics,
                sourceType, StatisticModifierType.ENCHANTMENT, parent, material, texture);
        }
        addModifier(modifiers, "Hot Potato Books", getHotPotatoBookStatistics(item, ItemStatistics.empty()),
            sourceType, StatisticModifierType.HOT_POTATO_BOOK, parent, material, texture);
        addModifier(modifiers, "Item Upgrades", ItemModifier.statisticsOf(item),
            sourceType, StatisticModifierType.OTHER, parent, material, texture);
        if (item.hasComponent(IslandStatisticsComponent.class)) {
            addModifier(modifiers, parent + " Island Bonus",
                item.getComponent(IslandStatisticsComponent.class).getActiveStatistics(),
                sourceType, StatisticModifierType.ABILITY_PASSIVE, parent, material, texture);
        }
        addModifier(modifiers, parent + " Effect",
            AccessoryPassives.statistics(player, item),
            sourceType, StatisticModifierType.ABILITY_PASSIVE, parent, material, texture);
    }

    private void addProgressionModifiers(List<StatisticModifier> modifiers) {
        DatapointSkills.PlayerSkills skills = player.getSkills();
        for (SkillCategories category : SkillCategories.values()) {
            SkillCategory skill = category.asCategory();
            addModifier(modifiers, category + " Skill", skill.getStatistics(skills.getCurrentLevel(category)),
                StatisticSourceType.SKILL, StatisticModifierType.SKILL, null, skill.getDisplayIcon(), null);
        }

        addModifier(modifiers, "Ship", FishingShipService.getStatistics(player.getShipState()),
            StatisticSourceType.SKILL, StatisticModifierType.ABILITY_PASSIVE, null, Material.OAK_BOAT, null);
        addModifier(modifiers, "Pearl of the Swamp", BayouChapterService.getStatistics(player),
            StatisticSourceType.SKILL, StatisticModifierType.ABILITY_PASSIVE, null, Material.ENDER_PEARL, null);

        ItemStatistics levelStatistics = ItemStatistics.empty();
        DatapointSkyBlockExperience.PlayerSkyBlockExperience experience = player.getSkyBlockExperience();
        for (int level = 1; level <= experience.getLevel().asInt(); level++) {
            var requirement = net.swofty.type.skyblockgeneric.levels.SkyBlockLevelRequirement.getLevel(level);
            if (requirement == null) continue;
            for (SkyBlockLevelStatisticUnlock unlock : requirement.getStatisticUnlocks()) {
                levelStatistics = ItemStatistics.add(levelStatistics, unlock.getStatistics());
            }
        }
        addModifier(modifiers, "SkyBlock Level", levelStatistics, StatisticSourceType.SKYBLOCK_LEVELS,
            StatisticModifierType.PROGRESSION, null, Material.NETHER_STAR, null);

        addModifier(modifiers, "Slayer LVLs", SlayerRewards.statistics(player.getSlayerData()),
            StatisticSourceType.SLAYER, StatisticModifierType.PROGRESSION, null, Material.ROTTEN_FLESH, null);

        addModifier(modifiers, "Bestiary Milestones", bestiaryMilestoneStatistics(), StatisticSourceType.BESTIARY,
            StatisticModifierType.PROGRESSION, null, Material.WRITTEN_BOOK, null);
        addModifier(modifiers, "Pest Bestiary", pestBestiaryStatistics(), StatisticSourceType.BESTIARY,
            StatisticModifierType.PROGRESSION, null, Material.WRITTEN_BOOK, null);
        addModifier(modifiers, "Catacombs", catacombsStatistics(), StatisticSourceType.SKILL,
            StatisticModifierType.PROGRESSION, null, Material.WITHER_SKELETON_SKULL, null);
        addModifier(modifiers, "Pet Score", petScoreStatistics(), StatisticSourceType.PET,
            StatisticModifierType.PROGRESSION, null, Material.BONE, null);
        addModifier(modifiers, "Reaper Pepper", ReaperPepper.getStatistics(player),
            StatisticSourceType.TEMPORARY_BUFF, StatisticModifierType.PROGRESSION, null, Material.RED_DYE, null);
        addModifier(modifiers, "Melody's Harp", HarpSongs.getStatistics(player),
            StatisticSourceType.OTHER, StatisticModifierType.PROGRESSION, null, Material.NOTE_BLOCK, null);
    }

    private void addTemporaryModifiers(List<StatisticModifier> modifiers) {
        PlayerBuffs.sources(player).forEach((name, statistics) -> addModifier(modifiers, name, statistics,
                StatisticSourceType.TEMPORARY_BUFF, StatisticModifierType.BUFF, null, Material.POTION, null));
        synchronized (temporaryStatistics) {
            temporaryStatistics.removeIf(stat -> stat.getExpiration() < System.currentTimeMillis());
            for (TemporaryStatistic temporary : temporaryStatistics) {
                String name = temporary.getDisplayName() == null ? "Temporary Buff" : temporary.getDisplayName();
                addModifier(modifiers, name, temporary.getStatistics(), StatisticSourceType.TEMPORARY_BUFF,
                    StatisticModifierType.BUFF, null, Material.POTION, null);
            }
            temporaryConditionalStatistics.removeIf(temporary -> !temporary.getExpiry().apply(player));
            for (TemporaryConditionalStatistic temporary : temporaryConditionalStatistics) {
                addModifier(modifiers, "Conditional Buff", temporary.getStatistics().apply(player),
                    StatisticSourceType.TEMPORARY_BUFF, StatisticModifierType.BUFF, null, Material.POTION, null);
            }
        }
    }

    private static void addModifier(List<StatisticModifier> modifiers, String name, ItemStatistics statistics,
                                    StatisticSourceType sourceType, StatisticModifierType modifierType,
                                    String parent, Material material, String texture) {
        if (statistics.toString().isEmpty()) return;
        modifiers.add(new StatisticModifier(name, material, texture, statistics, sourceType, modifierType, parent));
    }

    private static String texture(SkyBlockItem item) {
        return item.hasComponent(SkullHeadComponent.class)
            ? item.getComponent(SkullHeadComponent.class).getSkullTexture(item) : null;
    }

    public record StatisticSource(String name, Material material, String texture, ItemStatistics statistics,
                                  StatisticSourceType sourceType, List<StatisticModifier> modifiers) {
    }

    public ItemStatistics equipmentStatistics(SkyBlockPlayer causer, LivingEntity enemy) {
        DatapointInventory inventory = player.getSkyblockDataHandler()
            .get(SkyBlockDataHandler.Data.INVENTORY, DatapointInventory.class);
        List<net.swofty.commons.skyblock.item.UnderstandableSkyBlockItem> equipment = List.of(
            inventory.getValue().getNecklace(),
            inventory.getValue().getCloak(),
            inventory.getValue().getBelt(),
            inventory.getValue().getGloves()
        );

        ItemStatistics total = ItemStatistics.empty();
        for (net.swofty.commons.skyblock.item.UnderstandableSkyBlockItem serialized : equipment) {
            SkyBlockItem item = new SkyBlockItem(serialized);
            if (item.isAir()) continue;
            total = ItemStatistics.add(total, ItemStatistics.multiply(itemStatistics(item, causer, enemy),
                    EquipmentEffects.statisticMultiplier(item.getAttributeHandler().getPotentialType(), enemy)));
        }
        total = ItemStatistics.add(total, CrimsonEquipment.getStatistics(player));
        total = ItemStatistics.add(total, EquipmentEffects.getStatistics(player, enemy));
        if (ElectionManager.isPerkActive(SkyBlockMayor.Perk.PATHFINDER)) {
            total = total.addBase(ItemStatistic.MAGIC_FIND, enemy instanceof SlayerBossMob ? 2 * PATHFINDER_MAGIC_FIND : PATHFINDER_MAGIC_FIND);
        }
        return total;
    }

    public void updateAccessoryStatistics() {
        accessoryPower = player.getMagicalPower();
        List<SkyBlockItem> accessories = player.getEffectiveAccessories();
        ItemStatistics total = ItemStatistics.add(tuningStatistics(),
                player.getAccessoryPowers().getSelected().statistics(accessoryPower));
        for (SkyBlockItem item : accessories) {
            if (!AccessoryToggle.isEnabled(item)) continue;
            total = ItemStatistics.add(total, itemStatistics(item, null, null));
        }
        accessoryStatistics = total;
        activeAccessoryItems = accessories;
        activeAccessories = accessories.stream()
                .map(item -> item.getAttributeHandler().getPotentialType())
                .filter(Objects::nonNull)
                .collect(Collectors.toUnmodifiableSet());
    }

    /** Everything an item grants, including the boost of Dungeon items while inside The Catacombs. */
    private ItemStatistics itemStatistics(SkyBlockItem item, SkyBlockPlayer causer, LivingEntity enemy) {
        ItemStatistics statistics = ItemStatistics.add(item.getAttributeHandler().getStatistics(),
                calculateExtraItemStatisticsToAdd(item, causer, enemy));
        return DungeonStatistics.isInDungeon()
                ? DungeonStatistics.boost(item, statistics, player.getDungeonData().catacombsLevel(),
                        AccessoryGrowth.dungeonBasePercent(player), player.isInMasterMode()) : statistics;
    }

    private ItemStatistics calculateExtraItemStatisticsToAdd(SkyBlockItem item, SkyBlockPlayer causer, LivingEntity enemy) {
        ItemStatistics statistics = ItemStatistics.builder().build();
        statistics = getReforgeStatistics(item, statistics);
        statistics = getGemstoneStatistics(item, statistics);
        statistics = getEnchantStatistics(item, statistics, causer, enemy);
        statistics = getHotPotatoBookStatistics(item, statistics);
        statistics = ItemStatistics.add(statistics, ItemModifier.statisticsOf(item));
        if (item.hasComponent(IslandStatisticsComponent.class)) {
            statistics = ItemStatistics.add(statistics,
                    item.getComponent(IslandStatisticsComponent.class).getActiveStatistics());
        }

        return ItemStatistics.add(statistics,
                AccessoryPassives.statistics(player, item));
    }

    private ItemStatistics getReforgeStatistics(SkyBlockItem item, ItemStatistics statistics) {
        Reforge reforge = item.getAttributeHandler().getReforge();
        if (reforge != null) {
            statistics = ItemStatistics.add(statistics, ReforgeBonuses.getReforgeStatistics(item, reforge));
            statistics = ItemStatistics.add(statistics, ReforgeBonuses.getStatistics(player, item, reforge));
        }
        return statistics;
    }

    private ItemStatistics getHotPotatoBookStatistics(SkyBlockItem item, ItemStatistics statistics) {
        ItemAttributeHotPotatoBookData.HotPotatoBookData hotPotatoBookData = item.getAttributeHandler().getHotPotatoBookData();
        if (hotPotatoBookData.hasAppliedItem()) {
            ItemStatistics.Builder toAdd = ItemStatistics.builder();
            PotatoType potatoType = hotPotatoBookData.getPotatoType();

            int appliedBooks = hotPotatoBookData.getTotalAmount();
            potatoType.stats.forEach((statistic, amount) ->
                    toAdd.withBase(statistic, amount * appliedBooks));
            statistics = ItemStatistics.add(statistics, toAdd.build());
        }
        return statistics;
    }

    private ItemStatistics getEnchantStatistics(SkyBlockItem item, ItemStatistics statistics,
                                                SkyBlockPlayer causer, LivingEntity enemy) {
        for (SkyBlockEnchantment enchantment : item.getAttributeHandler().getEnchantments().toList()) {
            if (!enchantment.isUsableBy(player)) continue;
            ItemStatistics enchantmentStatistics = enchantment.type().getEnch().getStatistics(enchantment.level()).clone();
            statistics = ItemStatistics.add(statistics, enchantmentStatistics);
            if (enchantment.type().getEnch() instanceof PlayerStatisticEnchant playerStatistic) {
                statistics = ItemStatistics.add(statistics, playerStatistic.getStatistics(player, enchantment.level()));
            }

            if (causer != null && enemy != null) {
                if (enchantment.type().getEnch() instanceof EventBasedEnchant eventBasedStatistic) {
                    statistics = ItemStatistics.add(statistics, eventBasedStatistic.getStatisticsOnDamage(
                            causer,
                            enemy,
                            enchantment.level()
                    ));
                }
            }
        }
        return statistics;
    }

    private ItemStatistics getTemporaryStatistics() {
        ItemStatistics statistics = ItemStatistics.builder().build();

        synchronized (temporaryStatistics) {
            temporaryStatistics.removeIf(temporaryStatistic -> temporaryStatistic.getExpiration() < System.currentTimeMillis());
            for (TemporaryStatistic temporaryStatistic : temporaryStatistics) {
                statistics = ItemStatistics.add(statistics, temporaryStatistic.getStatistics());
            }

            temporaryConditionalStatistics.removeIf(temporaryStatistic -> !temporaryStatistic.getExpiry().apply(player));
            for (TemporaryConditionalStatistic temporaryStatistic : temporaryConditionalStatistics) {
                statistics = ItemStatistics.add(statistics, temporaryStatistic.getStatistics().apply(player));
            }

            return statistics;
        }
    }

    private ItemStatistics getGemstoneStatistics(SkyBlockItem item, ItemStatistics statistics) {
        return ItemStatistics.add(statistics, Gemstone.getStatistics(item));
    }

    ItemStatistics getBestiaryStatistics(SkyBlockPlayer causer, BestiaryMob enemy) {
        ItemStatistics statistics = ItemStatistics.builder().build();

        int tier = causer.getBestiaryData().getTier(enemy);
        double magicFind = BestiaryData.magicFind(tier);
        double strength = BestiaryData.strength(tier);

        return statistics.addBase(ItemStatistic.MAGIC_FIND, magicFind).addBase(ItemStatistic.STRENGTH, strength);
    }

    public Map.Entry<Double, Boolean> runPrimaryDamageFormula(ItemStatistics enemyStatistics, SkyBlockPlayer causer, LivingEntity enemy) {
        ItemStatistics all = enemy instanceof SkyBlockMob mob ? attackStatistics(mob, false) : allStatistics(causer, enemy);
        return runPrimaryDamageFormula(all, enemyStatistics, enemy);
    }

    /** The statistics against {@code mob} with every additive damage bonus on {@link ItemStatistic#DAMAGE}. */
    public ItemStatistics attackStatistics(SkyBlockMob mob, boolean ranged) {
        double percent = AttributeEffectService.additiveDamage(player.getHuntingData(), mob, ranged)
                + AttributeCombat.additiveDamage(player, mob)
                + EssencePerk.additiveDamage(player, mob)
                + ArmorSetEffectDispatcher.additiveDamage(player, mob)
                + player.getPetData().dispatch(new PetEvent.AdditiveDamage(player, null, mob, ranged)).percent();
        return allStatistics(player, mob).addAdditive(ItemStatistic.DAMAGE, percent / 100);
    }

    public static Map.Entry<Double, Boolean> runPrimaryDamageFormula(ItemStatistics originStatistics, ItemStatistics enemyStatistics) {
        return runPrimaryDamageFormula(originStatistics, enemyStatistics, null);
    }

    public static Map.Entry<Double, Boolean> runPrimaryDamageFormula(ItemStatistics originStatistics, ItemStatistics enemyStatistics, LivingEntity enemy) {
        boolean isCrit = false;
        double critChance = originStatistics.getOverall(ItemStatistic.CRITICAL_CHANCE);
        if (Math.random() < critChance / 100)
            isCrit = true;

        double baseDamage = originStatistics.getOverall(ItemStatistic.DAMAGE);
        double strength = originStatistics.getOverall(ItemStatistic.STRENGTH);
        double critDamage = originStatistics.getOverall(ItemStatistic.CRITICAL_DAMAGE);

        double strengthDamage = (1 + (strength / 100));
        double criticalDamage = isCrit ? 1 + (critDamage / 100) : 1;

        double damage = baseDamage * strengthDamage * criticalDamage;

        return new AbstractMap.SimpleEntry<>(damage * defenseMultiplier(enemyStatistics, enemy), isCrit);
    }

    public static double defenseMultiplier(ItemStatistics enemyStatistics, @Nullable LivingEntity enemy) {
        double enemyDefense = enemyStatistics.getOverall(ItemStatistic.DEFENSE);

        if (enemy instanceof SkyBlockMob mob) {
            double lethalityReduction = LethalityDebuff.getTotalDefenseReduction(enemy.getUuid());
            enemyDefense *= Math.max(0, 1 - lethalityReduction - mob.getBrokenDefense());
        }

        return enemyDefense > 0 ? 100 / (100 + enemyDefense) : 1;
    }

    /** One tick of the natural regeneration. */
    public void regenerate() {
        ItemStatistics statistics = allStatistics();
        float maxHealth = player.getMaxHealth(statistics);
        if (player.getHealth() >= maxHealth) return;
        RegenerationValueUpdateEvent event = new RegenerationValueUpdateEvent(player, (float) naturalRegeneration(maxHealth,
                statistics.getOverall(ItemStatistic.HEALTH_REGENERATION), getHealthRegenerationPercentBonus()));
        SkyBlockValueEvent.callValueUpdateEvent(event);
        player.setHealth(Math.min(maxHealth, player.getHealth()
                + (float) event.getValue() * (float) ActiveEffectService.healingMultiplier(player)));
    }

    static double naturalRegeneration(double maxHealth, double healthRegeneration, double bonus) {
        return (1.5 + maxHealth / 100) * Math.max(0, healthRegeneration) / 100 * (1 + bonus);
    }

    public void boostManaRegeneration(double percent, int ticks) {
        manaRegenerationPercentBonus += percent;

        MinecraftServer.getSchedulerManager().scheduleTask(() -> {
            manaRegenerationPercentBonus -= percent;
        }, TaskSchedule.tick(ticks), TaskSchedule.stop());
    }

    public static void clearCache(Player player) {
        barCache.remove(player);
    }

    public void clearTemporaryStatistics() {
        temporaryStatistics.clear();
    }

    public void boostStatistic(TemporaryStatistic temporaryStatistic) {
        temporaryStatistics.add(temporaryStatistic);
    }

    public boolean hasActiveStatistic(String displayName) {
        return findActiveStatistic(displayName) != null;
    }

    /**
     * Extends an active boost of the same display name instead of stacking a second one.
     */
    public void refreshStatistic(TemporaryStatistic temporaryStatistic) {
        TemporaryStatistic active = findActiveStatistic(temporaryStatistic.getDisplayName());
        if (active == null) {
            boostStatistic(temporaryStatistic);
            return;
        }
        active.setStatistics(temporaryStatistic.getStatistics());
        active.setExpiration(temporaryStatistic.getExpiration());
    }

    private @Nullable TemporaryStatistic findActiveStatistic(String displayName) {
        long now = System.currentTimeMillis();
        synchronized (temporaryStatistics) {
            return temporaryStatistics.stream()
                    .filter(statistic -> displayName.equals(statistic.getDisplayName()))
                    .filter(statistic -> statistic.getExpiration() >= now)
                    .findFirst().orElse(null);
        }
    }

    /**
     * Get all active temporary statistics that have display info (for tablist)
     */
    public List<TemporaryStatistic> getDisplayableActiveEffects() {
        synchronized (temporaryStatistics) {
            temporaryStatistics.removeIf(stat -> stat.getExpiration() < System.currentTimeMillis());
            return temporaryStatistics.stream()
                    .filter(TemporaryStatistic::hasDisplayInfo)
                    .toList();
        }
    }

    public void boostStatistic(TemporaryConditionalStatistic temporaryStatistic) {
        synchronized (temporaryStatistics) {
            temporaryConditionalStatistics.add(temporaryStatistic);
        }
    }

    public void boostHealthRegeneration(double percent, int ticks) {
        healthRegenerationPercentBonus += percent;

        MinecraftServer.getSchedulerManager().scheduleTask(() -> {
            healthRegenerationPercentBonus -= percent;
        }, TaskSchedule.tick(ticks), TaskSchedule.stop());
    }

    public static void run() {
        barLoop();
        healthLoop();
        manaLoop();
        missionLoop();
        statisticsLoop();
        experiencedStatisticsLoop();
    }

    public static void experiencedStatisticsLoop() {
        Scheduler scheduler = MinecraftServer.getSchedulerManager();
        scheduler.submitTask(() -> {
            SkyBlockGenericLoader.getLoadedPlayers().forEach(player -> {
                Thread.startVirtualThread(() -> {
                    List<String> experiencedStatistics = player.getSkyblockDataHandler().get(
                            SkyBlockDataHandler.Data.EXPERIENCED_STATISTICS, DatapointStringList.class
                    ).getValue();

                    ItemStatistics statistics = player.getStatistics().allStatistics();
                    for (ItemStatistic statistic : ItemStatistic.values()) {
                        if (experiencedStatistics.contains(statistic.name())) continue;

                        List<String> description = ItemStatistics.getDescription(statistic);

                        double experiencedValue = statistics.getOverall(statistic);
                        if (experiencedValue <= 0) continue;

                        experiencedStatistics.add(statistic.name());
                        player.getSkyblockDataHandler().get(
                                SkyBlockDataHandler.Data.EXPERIENCED_STATISTICS, DatapointStringList.class
                        ).setValue(experiencedStatistics);

                        player.sendMessage("<a><l>▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬");
                        player.sendMessage("<6><l>NEW STAT DISCOVERED! <r>{}", statistic.getCompleteDisplayName());
                        player.sendMessage(" ");
                        player.sendMessage(Text.parse(String.join(" ", description).replace("<7>", "")));
                        player.sendMessage(" ");
                        player.sendMessage("<hover:'<e>Click to view the {} Wiki page!'><click:url:'https://wiki.hypixel.net/{}'><e><l>CLICK HERE <r><e>to learn more on the Official SkyBlock Wiki!</click></hover>",
                            statistic.getDisplayName(),
                            StringUtility.toNormalCase(statistic.name()).replace(" ", "_"));
                        player.sendMessage("<a><l>▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬");
                    }
                });
            });
            return TaskSchedule.seconds(10);
        });
    }

    public static void barLoop() {
        Scheduler scheduler = MinecraftServer.getSchedulerManager();
        scheduler.submitTask(() -> {
            ScheduleUtility.forEachIsolated("action bar", SkyBlockGenericLoader.getLoadedPlayers(), player -> {
                SkyBlockActionBar actionBar = SkyBlockActionBar.getFor(player);
                ItemStatistics statistics = player.getStatistics().allStatistics();
                float maxHealth = player.getMaxHealth(statistics);
                double defense = statistics.getOverall(ItemStatistic.DEFENSE);
                float maxMana = (float) (100 + statistics.getOverall(ItemStatistic.INTELLIGENCE));

                player.refreshAbsorptionHearts(maxHealth);
                float absorption = player.getAdditionalHearts();
                int hearts = Math.round(player.getHealth() + absorption);
                int maxHearts = Math.round(maxHealth);
                Text armorStacks = ArmorSetEffectDispatcher.getActionBarDisplay(player);
                actionBar.setDefaultDisplay(SkyBlockActionBar.BarSection.HEALTH, (absorption > 0.0f
                        ? Text.of("<6>{}/{}❤", hearts, maxHearts)
                        : Text.of("<c>{}/{}❤", hearts, maxHearts))
                        .appendIf(!armorStacks.isEmpty(), "  {}", armorStacks));
                actionBar.setDefaultDisplay(SkyBlockActionBar.BarSection.DEFENSE,
                        defense == 0 ? Text.empty()
                                : Text.of("<a>{}❈ Defense", Math.round(defense)));
                actionBar.setDefaultDisplay(SkyBlockActionBar.BarSection.MANA,
                        Text.of("<b>{}/{}✎ Mana", Math.round(player.getMana()), Math.round(maxMana)));

                if (player.isVitalityDiscovered()) {
                    actionBar.setDefaultDisplay(SkyBlockActionBar.BarSection.VITALITY,
                            Text.of("<4>{}/{}{}", Math.round(player.getVitality()),
                                    Math.round(player.getMaxVitality(statistics)), PackSprite.STAT_VITALITY.getSprite()));
                }

                updateMovementSpeed(player, statistics);
                ArmorEnchantments.updateWaterAttributes(player);
                AccessoryMovement.update(player);
                player.getAttribute(Attribute.ENTITY_INTERACTION_RANGE)
                        .setBaseValue(statistics.getOverall(ItemStatistic.SWING_RANGE));

                player.sendActionBar(actionBar.render());
            });
            return TaskSchedule.tick(4);
        }, ExecutionType.TICK_END);
    }

    private static void updateMovementSpeed(SkyBlockPlayer player, ItemStatistics statistics) {
        if (player.isSpeedManaged()) return;
        double speed = Math.min(statistics.getBase(ItemStatistic.SPEED) * statistics.getAdditive(ItemStatistic.SPEED)
                * statistics.getMultiplicative(ItemStatistic.SPEED),
                speedCap(player));
        player.getAttribute(Attribute.MOVEMENT_SPEED).setBaseValue((float) (speed / 1000));
    }

    static double speedCap(SkyBlockPlayer player) {
        double cap = ItemStatistic.SPEED.getCap() + ArmorSetEffectDispatcher.getSpeedCapBonus(player);
        for (SkyBlockItem pet : player.getPetData().getActivePets()) {
            Rarity rarity = pet.getAttributeHandler().getRarity();
            int level = pet.getAttributeHandler().getPetData().getAsLevel(rarity);
            for (PetAbility ability : player.getPetData().getAbilities(pet)) cap += ability.getSpeedCapBonus(rarity, level);
        }
        return cap;
    }

    public static void speedLoop() {
        Scheduler scheduler = MinecraftServer.getSchedulerManager();
        scheduler.submitTask(() -> {
            SkyBlockGenericLoader.getLoadedPlayers().forEach(player ->
                    Thread.startVirtualThread(() -> updateMovementSpeed(player, player.getStatistics().allStatistics())));
            return TaskSchedule.tick(4);
        });
    }

    public static void statisticsLoop() {
        Scheduler scheduler = MinecraftServer.getSchedulerManager();
        scheduler.submitTask(() -> {
            ScheduleUtility.forEachIsolated("accessory statistics", SkyBlockGenericLoader.getLoadedPlayers(), player -> {
                Thread.startVirtualThread(() -> {
                    player.getStatistics().updateAccessoryStatistics();
                });
            });
            return TaskSchedule.seconds(2);
        });
    }

    public static void healthLoop() {
        Scheduler scheduler = MinecraftServer.getSchedulerManager();
        scheduler.submitTask(() -> {
            ScheduleUtility.forEachIsolated("health regeneration", SkyBlockGenericLoader.getLoadedPlayers(), player -> {
                ItemStatistics statistics = player.getStatistics().allStatistics();
                float maxHealth = player.getMaxHealth(statistics);
                if (player.getHealth() > maxHealth)
                    player.setHealth(maxHealth);

                player.getStatistics().regenerate();
            });
            return TaskSchedule.seconds(1);
        }, ExecutionType.TICK_END);
    }

    public static void missionLoop() {
        Scheduler scheduler = MinecraftServer.getSchedulerManager();
        scheduler.submitTask(() -> {
            ScheduleUtility.forEachIsolated("mission bar", SkyBlockGenericLoader.getLoadedPlayers(), player -> {
                if (player.getRegion() == null) return;
                RegionType region = player.getRegion().getType();
                List<MissionData.ActiveMission> activeMissions = player.getMissionData().getActiveMissions(region);

                if (activeMissions.isEmpty()) {
                    if (barCache.containsKey(player)) {
                        BossBar oldBar = barCache.get(player);
                        player.hideBossBar(oldBar);
                        barCache.remove(player);
                    }
                    return;
                }
                MissionData.ActiveMission activeMission = activeMissions.getFirst();
                BossBar bar;

                if (activeMission.isProgress()) {
                    int maxProgress = ((SkyBlockProgressMission) MissionData.getMissionClass(activeMission)).getMaxProgress();
                    float progress = (float) activeMission.getMissionProgress() / maxProgress;

                    bar = BossBar.bossBar(
                            Text.of("Objective: <e>{}  <7>(<e>{}<7>/<a>{}<7>)",
                                    MissionData.getMissionClass(activeMission).getName(),
                                    activeMission.getMissionProgress(), maxProgress),
                            progress,
                            BossBar.Color.YELLOW,
                            BossBar.Overlay.PROGRESS);
                } else {
                    bar = BossBar.bossBar(
                            Text.of("Objective: <e>{}", MissionData.getMissionClass(activeMission).getName()),
                            1f,
                            BossBar.Color.YELLOW,
                            BossBar.Overlay.NOTCHED_6);
                }

                if (barCache.containsKey(player)) {
                    BossBar oldBar = barCache.get(player);
                    if (oldBar.equals(bar)) return;
                    player.hideBossBar(oldBar);
                }
                player.showBossBar(bar);
                barCache.put(player, bar);
            });
            return TaskSchedule.tick(30);
        }, ExecutionType.TICK_END);
    }

    public static void manaLoop() {
        Scheduler scheduler = MinecraftServer.getSchedulerManager();
        scheduler.submitTask(() -> {
            ScheduleUtility.forEachIsolated("mana regeneration", SkyBlockGenericLoader.getLoadedPlayers(), player -> {
                if (player.isVitalityDiscovered())
                    player.regenerateVitality(player.getMaxVitality(player.getStatistics().allStatistics()));
                SoulflowAccessories.tick(player);
                AccessoryEffects.updateNightVision(player);
                player.trimMana();
                if (player.getMana() <= player.getMaxMana()) {
                    float manaPool = player.getMaxMana();
                    float manaRegeneration = (float) (manaPool / 50
                            * (1 + player.getStatistics().getManaRegenerationPercentBonus()
                            + AttributeEffectService.value(player, "E34") / 100
                            + Deployables.manaRegeneration(player)));
                    SkyBlockItem pet = player.getPetData().getEnabledPet();
                    PetEvent.ManaRegen manaRegenEvent = player.getPetData()
                            .dispatch(new PetEvent.ManaRegen(player, pet, manaRegeneration));
                    player.setMana((float) Math.min(manaPool, player.getMana() + manaRegenEvent.amount()));
                }
            });
            return TaskSchedule.seconds(1);
        }, ExecutionType.TICK_END);
    }
}
