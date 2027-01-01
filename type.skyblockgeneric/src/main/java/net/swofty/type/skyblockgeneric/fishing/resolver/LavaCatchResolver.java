package net.swofty.type.skyblockgeneric.fishing.resolver;

import net.swofty.type.skyblockgeneric.potion.Mixin;
import net.swofty.type.skyblockgeneric.potion.ActiveEffectService;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.seacreature.SeaCreatureSpawner;
import lombok.experimental.UtilityClass;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.instance.Instance;
import net.minestom.server.instance.block.Block;
import net.swofty.commons.ServerType;
import net.swofty.commons.loot.LootEntry;
import net.swofty.commons.loot.LootPool;
import net.swofty.commons.loot.LootRoll;
import net.swofty.commons.loot.LootTable;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.generic.HypixelConst;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentType;
import net.swofty.type.skyblockgeneric.fishing.FishingContext;
import net.swofty.type.skyblockgeneric.fishing.catches.CatchPayload;
import net.swofty.type.skyblockgeneric.fishing.item.FishingItemSupport;
import net.swofty.type.skyblockgeneric.fishing.lava.BlazingVolcano;
import net.swofty.type.skyblockgeneric.fishing.registry.FishingRegistry;
import net.swofty.type.skyblockgeneric.fishing.registry.FishingTableDefinition;
import net.swofty.type.skyblockgeneric.fishing.registry.SeaCreatureDefinition;
import net.swofty.type.skyblockgeneric.fishing.rod.FishingRodPartService;
import net.swofty.type.skyblockgeneric.fishing.tag.FishingTag;
import net.swofty.type.skyblockgeneric.fishing.trophy.TrophyConditions;
import net.swofty.type.skyblockgeneric.fishing.trophy.TrophyFishRolls;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.components.FishingRodPartComponent;
import net.swofty.type.skyblockgeneric.item.handlers.equipment.CrimsonEquipment;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abilities.slug.SlowAndSteadyAbility;
import net.swofty.type.skyblockgeneric.item.set.ArmorSetEffectDispatcher;
import net.swofty.type.skyblockgeneric.item.upgrade.EssencePerk;
import net.swofty.type.skyblockgeneric.region.RegionType;
import net.swofty.type.skyblockgeneric.skill.SkillCategories;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;

@UtilityClass
public class LavaCatchResolver {
    private static final String HOTSPOT_TAG = "HOTSPOT";
    private static final double HOTSPOT_CREATURE_CHANCE = 15;
    private static final double HOTSPOT_ITEM_BONUS = 20;
    private static final String SKELETON_FISH = "SKELETON_FISH";
    private static final String PLHLEGBLAST = "PLHLEGBLAST";
    private static final double PLHLEGBLAST_CHANCE = 0.1;
    private static final int SULPHUR_ORE_SEARCH_RADIUS = 4;

    static CatchPayload resolve(FishingContext context) {
        ItemStatistics statistics = statistics(context);
        return rollSeaCreature(context, statistics)
                .or(() -> rollTrophyFish(context, statistics))
                .orElseGet(() -> FishingLootResolver.resolveItem(context));
    }

    private static Optional<CatchPayload> rollTrophyFish(FishingContext context, ItemStatistics statistics) {
        if (HypixelConst.getTypeLoader().getType() != ServerType.SKYBLOCK_CRIMSON_ISLE) return Optional.empty();
        if (context.hook() != null && context.hook().isTreasureOnly()) return Optional.empty();

        if (CrimsonEquipment.getWorn(context.player()).contains(ItemType.TERA_SHELL_NECKLACE)) return Optional.empty();

        double trophyChance = statistics.getOverall(ItemStatistic.TROPHY_FISH_CHANCE);
        if (context.bait() != null) trophyChance += context.bait().getTrophyFishChanceBonus();
        var charm = context.rod().getAttributeHandler().getEnchantment(EnchantmentType.CHARM);

        return TrophyFishRolls.roll(FishingRegistry.getTrophyFish(), conditions(context),
                        context.player().getTrophyFishData(), trophyChance,
                        () -> TrophyFishRolls.rollTier(context.player(), charm == null ? 0 : charm.level()),
                        fish -> SKELETON_FISH.equals(fish.id()) ? EssencePerk.CHILLED_TO_THE_BONE.getMultiplier(context.player()) : 1)
                .map(caught -> new CatchPayload.TrophyFish(caught.fish(), caught.tier()));
    }

    private static TrophyConditions conditions(FishingContext context) {
        SkyBlockPlayer player = context.player();
        Pos position = player.getPosition();
        return new TrophyConditions(
                context.regionId(),
                player.getSkills().getCurrentLevel(SkillCategories.FISHING),
                context.castDurationMs(),
                SlowAndSteadyAbility.catchTimeReduction(player),
                context.rod().getAttributeHandler().getPotentialType().name(),
                context.rod().getAttributeHandler().getEnchantments().findAny().isPresent(),
                context.bait() == null ? null : context.bait().getItemId(),
                player.getMaxMana(),
                position.y() - context.hookPosition().y(),
                position.distance(context.hookPosition()),
                sulphurOreDistance(player.getInstance(), position),
                BlazingVolcano.geyserDistance(context.hookPosition()),
                BlazingVolcano.hasRecentlyErupted());
    }

    private static double sulphurOreDistance(Instance instance, Pos position) {
        int closest = Integer.MAX_VALUE;
        for (int x = -SULPHUR_ORE_SEARCH_RADIUS; x <= SULPHUR_ORE_SEARCH_RADIUS; x++) {
            for (int y = -SULPHUR_ORE_SEARCH_RADIUS; y <= SULPHUR_ORE_SEARCH_RADIUS; y++) {
                for (int z = -SULPHUR_ORE_SEARCH_RADIUS; z <= SULPHUR_ORE_SEARCH_RADIUS; z++) {
                    Pos block = position.add(x, y, z);
                    if (instance.isChunkLoaded(block) && instance.getBlock(block).compare(Block.SPONGE)) {
                        closest = Math.min(closest, Math.max(Math.abs(x), Math.max(Math.abs(y), Math.abs(z))));
                    }
                }
            }
        }
        return closest;
    }

    private static Optional<CatchPayload> rollSeaCreature(FishingContext context, ItemStatistics statistics) {
        if (context.hook() != null && context.hook().isTreasureOnly()) return Optional.empty();
        if (ArmorSetEffectDispatcher.preventsSeaCreatures(context.player())) return Optional.empty();

        Map<Boolean, List<WeightedCreature>> pools = availableCreatures(context);
        if (pools.values().stream().allMatch(List::isEmpty)) return Optional.empty();
        if (!FishingLootResolver.rollChance("sea_creature", statistics.getOverall(ItemStatistic.SEA_CREATURE_CHANCE))) {
            return Optional.empty();
        }
        if (!SeaCreatureSpawner.hasRoomFor(context.player())) {
            context.player().sendMessage("<c>There is not enough space for another Sea Creature! Kill some to make space for new ones!");
            return Optional.empty();
        }

        double doubleHook = statistics.getOverall(ItemStatistic.DOUBLE_HOOK_CHANCE)
                + (context.bait() == null ? 0 : context.bait().getDoubleHookChanceBonus());
        return pickPool(context, pools).map(creature -> {
            CatchPayload.SeaCreature payload = new CatchPayload.SeaCreature(creature.id(), creature.skillXp());
            return FishingLootResolver.rollChance("double_hook", doubleHook) ? payload.withDoubleHook() : payload;
        });
    }

    private static Optional<SeaCreatureDefinition> pickPool(FishingContext context, Map<Boolean, List<WeightedCreature>> pools) {
        SeaCreatureDefinition plhlegblast = FishingRegistry.getSeaCreature(PLHLEGBLAST);
        if (RegionType.PLHLEGBLAST_POOL.name().equals(context.regionId()) && plhlegblast != null
                && isUnlocked(context, plhlegblast) && FishingLootResolver.rollChance("plhlegblast", PLHLEGBLAST_CHANCE)) {
            return Optional.of(plhlegblast);
        }
        List<WeightedCreature> hotspot = pools.get(true);
        boolean useHotspot = context.hotspotActive() && !hotspot.isEmpty()
                && FishingLootResolver.rollChance("hotspot_creature", hotspotCreatureChance(context));
        return pick(useHotspot ? hotspot : pools.get(false));
    }

    private static double hotspotCreatureChance(FishingContext context) {
        double chance = HOTSPOT_CREATURE_CHANCE;
        if (context.hook() != null && "HOTSPOT_HOOK".equals(context.hook().getItemId())) chance += HOTSPOT_ITEM_BONUS;
        if (context.bait() != null && "HOTSPOT_BAIT".equals(context.bait().getItemId())) chance += HOTSPOT_ITEM_BONUS;
        if (ActiveEffectService.hasMixin(context.player(), Mixin.HOTSPOT_TONIC)) chance += Mixin.HOTSPOT_CREATURE_CHANCE;
        return chance;
    }

    private static Map<Boolean, List<WeightedCreature>> availableCreatures(FishingContext context) {
        List<WeightedCreature> regular = new ArrayList<>();
        List<WeightedCreature> hotspot = new ArrayList<>();
        FishingLootResolver.findTable(context).map(FishingTableDefinition::seaCreatures).orElse(List.of()).forEach(roll -> {
            SeaCreatureDefinition creature = FishingRegistry.getSeaCreature(roll.seaCreatureId());
            if (creature == null || roll.chance() <= 0 || !isUnlocked(context, creature)) return;
            boolean isHotspot = creature.tags().stream().anyMatch(tag -> tag.id().equals(HOTSPOT_TAG));
            (isHotspot ? hotspot : regular).add(new WeightedCreature(creature, roll.chance() * weightMultiplier(context, creature)));
        });
        return Map.of(true, hotspot, false, regular);
    }

    private static boolean isUnlocked(FishingContext context, SeaCreatureDefinition creature) {
        return context.player().getSkills().getCurrentLevel(SkillCategories.FISHING) >= creature.requiredFishingLevel()
                && (creature.requiredTrophyRank() == null
                || context.player().getTrophyFishData().hasClaimed(creature.requiredTrophyRank()))
                && creature.isAvailable(context);
    }

    private static double weightMultiplier(FishingContext context, SeaCreatureDefinition creature) {
        List<Map<String, Double>> bonuses = new ArrayList<>();
        Stream.of(Optional.ofNullable(context.hook()), Optional.ofNullable(context.line()), Optional.ofNullable(context.sinker()))
                .flatMap(Optional::stream).map(FishingRodPartComponent::getTagBonuses).forEach(bonuses::add);
        if (context.bait() != null) bonuses.add(context.bait().getTagBonuses());

        double multiplier = 1;
        for (Map<String, Double> bonus : bonuses) {
            for (FishingTag tag : creature.tags()) {
                multiplier *= 1 + bonus.getOrDefault(tag.id(), 0D) / 100;
            }
        }
        return multiplier;
    }

    private static Optional<SeaCreatureDefinition> pick(List<WeightedCreature> creatures) {
        if (creatures.isEmpty()) return Optional.empty();
        List<LootEntry<Void, SeaCreatureDefinition>> entries = creatures.stream()
                .map(entry -> new LootEntry<Void, SeaCreatureDefinition>(
                        FishingLootResolver.key("sea_creature/" + entry.creature().id()), entry.creature(), entry.weight()))
                .toList();
        return new LootTable<Void, SeaCreatureDefinition>(FishingLootResolver.key("lava_sea_creatures"), List.of(
                new LootPool<>(FishingLootResolver.key("creatures"), LootPool.Mode.WEIGHTED, entries)))
                .roll(null).stream().map(LootRoll::value).findFirst();
    }

    private static ItemStatistics statistics(FishingContext context) {
        ItemStatistics statistics = context.player().getStatistics().allStatistics();
        statistics = ItemStatistics.add(statistics, FishingRodPartService.getStatistics(context.rod()));
        statistics = ItemStatistics.add(statistics, context.hotspotBuffs());
        SkyBlockItem bait = context.bait() == null ? null : FishingItemSupport.getItem(context.bait().getItemId());
        return bait == null ? statistics : ItemStatistics.add(statistics, bait.getAttributeHandler().getStatistics());
    }

    private record WeightedCreature(SeaCreatureDefinition creature, double weight) {
    }
}
