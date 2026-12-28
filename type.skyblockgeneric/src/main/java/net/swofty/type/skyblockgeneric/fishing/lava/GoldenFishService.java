package net.swofty.type.skyblockgeneric.fishing.lava;

import lombok.experimental.UtilityClass;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.entity.EntityType;
import net.minestom.server.entity.LivingEntity;
import net.minestom.server.instance.Instance;
import net.minestom.server.instance.block.Block;
import net.minestom.server.timer.TaskSchedule;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentType;
import net.swofty.type.skyblockgeneric.fishing.catches.CatchAwardContext;
import net.swofty.type.skyblockgeneric.fishing.catches.CatchPayload;
import net.swofty.type.skyblockgeneric.fishing.registry.FishingRegistry;
import net.swofty.type.skyblockgeneric.fishing.registry.TrophyFishDefinition;
import net.swofty.type.skyblockgeneric.fishing.trophy.TrophyFishRolls;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.skill.SkillCategories;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@UtilityClass
public class GoldenFishService {
    private static final long FIRST_SPAWN = Duration.ofMinutes(8).toMillis();
    private static final long GUARANTEED_SPAWN = Duration.ofMinutes(12).toMillis();
    private static final long MAX_CAST_GAP = Duration.ofMinutes(3).toMillis();
    private static final long DESPAWN_TIME = Duration.ofMinutes(1).toMillis();
    private static final int HOOKS_TO_WEAKEN = 3;
    private static final double HOOK_RADIUS = 3;
    private static final double HEAD_HEIGHT = 1.4;

    private static final Map<UUID, FishingStreak> STREAKS = new ConcurrentHashMap<>();

    private static final class FishingStreak {
        private long startedAt;
        private long lastCastAt;
        private long despawnsAt;
        private int hooks;
        private LivingEntity fish;
    }

    public static double spawnChance(long continuousFishingMs) {
        return Math.clamp((double) (continuousFishingMs - FIRST_SPAWN) / (GUARANTEED_SPAWN - FIRST_SPAWN), 0, 1);
    }

    public static void onCast(SkyBlockPlayer player, Pos bobber) {
        long now = System.currentTimeMillis();
        STREAKS.values().removeIf(streak -> streak.fish == null && now - streak.lastCastAt > MAX_CAST_GAP);
        FishingStreak streak = STREAKS.computeIfAbsent(player.getUuid(), _ -> new FishingStreak());
        synchronized (streak) {
            if (streak.startedAt == 0) streak.startedAt = now;
            streak.lastCastAt = now;
            if (streak.fish == null && Math.random() < spawnChance(now - streak.startedAt) && isDeepLava(player.getInstance(), bobber)) {
                surface(player, streak, bobber);
            }
        }
    }

    /** @return whether the rod hooked the player's Golden Fish, which replaces the normal catch */
    public static boolean tryHook(SkyBlockPlayer player, SkyBlockItem rod, Pos bobber) {
        FishingStreak streak = STREAKS.get(player.getUuid());
        if (streak == null) return false;
        synchronized (streak) {
            if (streak.fish == null
                    || Math.hypot(streak.fish.getPosition().x() - bobber.x(), streak.fish.getPosition().z() - bobber.z()) > HOOK_RADIUS) {
                return false;
            }
            if (streak.hooks < HOOKS_TO_WEAKEN) {
                streak.hooks++;
                streak.despawnsAt = System.currentTimeMillis() + DESPAWN_TIME;
                player.sendMessage("<9>The <6>Golden Fish <9>escapes your hook but looks weakened.");
                if (streak.hooks == HOOKS_TO_WEAKEN) player.sendMessage("<9>The <6>Golden Fish <9>is weak!");
                return true;
            }
            end(streak);
        }
        award(player, rod, bobber);
        return true;
    }

    private static void award(SkyBlockPlayer player, SkyBlockItem rod, Pos bobber) {
        TrophyFishDefinition definition = FishingRegistry.getTrophyFish("GOLDEN_FISH");
        if (definition == null) return;
        var charm = rod.getAttributeHandler().getEnchantment(EnchantmentType.CHARM);
        var tier = TrophyFishRolls.pity(List.of(definition), player.getTrophyFishData())
                .map(TrophyFishRolls.TrophyCatch::tier)
                .orElseGet(() -> TrophyFishRolls.rollTier(player, charm == null ? 0 : charm.level()));
        CatchPayload.TrophyFish payload = new CatchPayload.TrophyFish(definition, tier);
        payload.apply(new CatchAwardContext(player, rod, bobber));
        player.getSkills().increase(player, SkillCategories.FISHING, payload.skillXp());
    }

    private static void surface(SkyBlockPlayer player, FishingStreak streak, Pos bobber) {
        LivingEntity fish = new LivingEntity(EntityType.ARMOR_STAND);
        fish.setNoGravity(true);
        fish.setInvisible(true);
        fish.setHelmet(new SkyBlockItem(ItemType.SHARD_GOLDFIN).getItemStack());
        Instance instance = player.getInstance();
        fish.setInstance(instance, bobber.sub(0, HEAD_HEIGHT, 0));
        streak.fish = fish;
        streak.hooks = 0;
        streak.despawnsAt = System.currentTimeMillis() + DESPAWN_TIME;
        player.sendMessage("<9>You spot a <6>Golden Fish <9>surface from beneath the lava!");

        fish.scheduler().buildTask(() -> {
            synchronized (streak) {
                if (streak.fish != fish) return;
                if (!player.isOnline() || player.getInstance() != instance) {
                    end(streak);
                    STREAKS.remove(player.getUuid(), streak);
                } else if (System.currentTimeMillis() >= streak.despawnsAt) {
                    end(streak);
                    player.sendMessage("<9>The <6>Golden Fish <9>swims back beneath the lava...");
                }
            }
        }).repeat(TaskSchedule.seconds(1)).schedule();
    }

    private static void end(FishingStreak streak) {
        streak.fish.remove();
        streak.fish = null;
        streak.startedAt = System.currentTimeMillis();
    }

    private static boolean isDeepLava(Instance instance, Pos bobber) {
        Pos surface = instance.getBlock(bobber).compare(Block.LAVA) ? bobber : bobber.sub(0, 1, 0);
        return instance.getBlock(surface).compare(Block.LAVA) && instance.getBlock(surface.sub(0, 1, 0)).compare(Block.LAVA);
    }
}
