package net.swofty.type.skyblockgeneric.fishing;

import net.swofty.type.skyblockgeneric.foraging.AgathaContest;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetEvent;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.kyori.adventure.key.Key;
import net.swofty.commons.loot.LootTable;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.generic.HypixelConst;
import net.swofty.type.generic.data.datapoints.DatapointToggles;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentType;
import net.swofty.type.skyblockgeneric.entity.FishingHook;
import net.swofty.type.skyblockgeneric.fishing.bait.FishingBaitService;
import net.swofty.type.skyblockgeneric.fishing.bayou.BayouChapterService;
import net.swofty.type.skyblockgeneric.fishing.catches.CatchAwardContext;
import net.swofty.type.skyblockgeneric.fishing.catches.CatchPayload;
import net.swofty.type.skyblockgeneric.fishing.hotspot.FishingHotspotService;
import net.swofty.type.skyblockgeneric.fishing.item.FishingItemSupport;
import net.swofty.type.skyblockgeneric.fishing.resolver.FishingCatchResolver;
import net.swofty.type.skyblockgeneric.fishing.rod.FishingRodPartService;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.handlers.accessory.AccessoryPassives;
import net.swofty.type.skyblockgeneric.item.components.FishingBaitComponent;
import net.swofty.type.skyblockgeneric.item.components.FishingRodPartComponent;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetEvent;
import net.swofty.type.skyblockgeneric.item.handlers.reforge.ReforgeBonuses;
import net.swofty.type.skyblockgeneric.region.SkyBlockRegion;
import net.swofty.type.skyblockgeneric.skill.SkillCategories;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.random.RandomGenerator;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class FishingService {
    private static final Map<UUID, FishingSession> SESSIONS = new ConcurrentHashMap<>();

    public static FishingSession beginCast(SkyBlockPlayer player, SkyBlockItem rod, FishingMedium medium) {
        FishingBaitComponent bait = FishingBaitService.getFirstAvailableBait(player, medium);
        FishingSession session = new FishingSession(
            player.getUuid(),
            rod.getAttributeHandler().getPotentialType().name(),
            medium,
            bait == null ? null : bait.getItemId(),
            System.currentTimeMillis(),
            0L,
            0L,
            false,
            false
        );
        SESSIONS.put(player.getUuid(), session);
        return session;
    }

    public static @Nullable FishingSession getSession(UUID playerUuid) {
        return SESSIONS.get(playerUuid);
    }

    public static void updateSession(FishingSession session) {
        SESSIONS.put(session.ownerUuid(), session);
    }

    public static void clearSession(UUID playerUuid) {
        SESSIONS.remove(playerUuid);
    }

    public static long computeWaitTicks(SkyBlockPlayer player, SkyBlockItem rod, @Nullable FishingBaitComponent bait) {
        return computeWaitTicks(player, rod, bait, ItemStatistics.empty());
    }

    public static long computeWaitTicks(SkyBlockPlayer player, SkyBlockItem rod, @Nullable FishingBaitComponent bait,
                                        ItemStatistics hotspotBuffs) {
        double fishingSpeed = FishingStatistics.uncapped(
            FishingStatistics.collect(player, rod, bait, hotspotBuffs), ItemStatistic.FISHING_SPEED);
        if (bait != null && "CORRUPTED_BAIT".equals(bait.getItemId())) {
            fishingSpeed /= 2.0D;
        }
        return FishingTiming.approachTicks(fishingSpeed,
            FishingStatistics.fishingSpeedCap(HypixelConst.getTypeLoader().getType()),
            enchantmentLevel(rod, EnchantmentType.LURE), RandomGenerator.getDefault());
    }

    public static int enchantmentLevel(SkyBlockItem rod, EnchantmentType type) {
        var enchantment = rod.getAttributeHandler().getEnchantment(type);
        return enchantment == null ? 0 : enchantment.level();
    }

    public static @Nullable CatchPayload resolveCatch(SkyBlockPlayer player, SkyBlockItem rod, FishingHook hook) {
        FishingSession session = getSession(player.getUuid());
        if (session == null || session.resolved()) {
            return null;
        }

        FishingBaitComponent bait = FishingBaitService.hasBait(player, session.baitItemId())
            ? FishingItemSupport.getBait(session.baitItemId())
            : null;
        SkyBlockRegion region = player.getRegion();
        var hotspotBuffs = FishingHotspotService.getActiveHotspotBuffs(player, session.medium(), hook.getSpawnPosition());
        boolean hotspotActive = FishingHotspotService.isBobberInHotspot(player, session.medium(), hook.getSpawnPosition());
        FishingContext context = new FishingContext(
            player,
            rod,
            session.medium(),
            bait,
            FishingRodPartService.getHook(rod),
            FishingRodPartService.getLine(rod),
            FishingRodPartService.getSinker(rod),
            region == null ? null : region.getType().name(),
            hook.getSpawnPosition(),
            hotspotActive,
            hotspotBuffs,
            System.currentTimeMillis() - session.castAt()
        );

        updateSession(session.withResolved(true));
        CatchPayload payload = FishingCatchResolver.resolve(context);
        if (payload == null) {
            return null;
        }
        payload = player.getPetData().dispatch(new PetEvent.FishCaught(player, null, payload, context.regionId())).payload();

        if (hotspotActive) {
            player.getToggles().set(DatapointToggles.Toggles.ToggleType.HAS_FISHED_IN_HOTSPOT, true);
        }
        consumeBait(player, rod, session);
        awardCatch(player, rod, hook, payload);
        return payload;
    }

    private static void consumeBait(SkyBlockPlayer player, SkyBlockItem rod, FishingSession session) {
        if (session.baitItemId() == null) {
            return;
        }
        if (Math.random() * 100 < baitPreservationChance(rod)
                + AccessoryPassives.baitPreservationChance(player.getStatistics().getActiveAccessories())) {
            return;
        }
        FishingBaitService.consumeOneBait(player, session.baitItemId());
    }

    static double baitPreservationChance(SkyBlockItem rod) {
        FishingRodPartComponent sinker = FishingRodPartService.getSinker(rod);
        return enchantmentLevel(rod, EnchantmentType.CASTER) * 5 + (sinker == null ? 0 : sinker.getBaitPreservationChance());
    }

    private static void awardCatch(SkyBlockPlayer player, SkyBlockItem rod, FishingHook hook, CatchPayload payload) {
        markFirstFishToggle(player);
        rollSinkerMaterialize(player, rod);

        payload.apply(new CatchAwardContext(player, rod, hook.getSpawnPosition()));
        BayouChapterService.onCatch(player, payload);
        AgathaContest.onCatch(player, payload);

        if (!(payload instanceof CatchPayload.SeaCreature) && payload.skillXp() > 0) {
            player.getSkills().increase(player, SkillCategories.FISHING, payload.skillXp(),
                ReforgeBonuses.has(rod, "Knowledgeable") ? 10 : 0, null);
        }
    }

    private static void markFirstFishToggle(SkyBlockPlayer player) {
        if (!player.getToggles().get(DatapointToggles.Toggles.ToggleType.HAS_CAUGHT_FIRST_FISH)) {
            player.getToggles().set(DatapointToggles.Toggles.ToggleType.HAS_CAUGHT_FIRST_FISH, true);
        }
    }

    private static void rollSinkerMaterialize(SkyBlockPlayer player, SkyBlockItem rod) {
        FishingRodPartComponent sinker = FishingRodPartService.getSinker(rod);
        if (sinker == null || sinker.getMaterializedItemId() == null) {
            return;
        }
        boolean materialized = LootTable.rollSingle(Key.key("skyblock", "fishing/sinker_materialize"),
                sinker.getMaterializedItemId(), sinker.getMaterializedChance()).isPresent();
        if (materialized) {
            player.addAndUpdateItem(ItemType.valueOf(sinker.getMaterializedItemId()));
        }
    }
}
