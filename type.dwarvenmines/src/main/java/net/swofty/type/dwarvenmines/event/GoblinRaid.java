package net.swofty.type.dwarvenmines.event;

import net.minestom.server.coordinate.Pos;
import net.minestom.server.instance.Instance;
import net.swofty.type.generic.HypixelConst;
import net.swofty.type.skyblockgeneric.SkyBlockGenericLoader;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.dwarvenmines.goblin.MobGoblinRaider;
import net.swofty.type.skyblockgeneric.item.handlers.reforge.ReforgeBonuses;
import net.swofty.type.skyblockgeneric.region.RegionType;
import net.swofty.type.skyblockgeneric.region.SkyBlockRegion;
import net.swofty.type.skyblockgeneric.skilltree.HotmService;
import net.swofty.type.skyblockgeneric.skilltree.TreePowder;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public final class GoblinRaid {
    public static final int GOBLINS = 500;
    private static final int PERSONAL_GOAL = 25;
    private static final int BASE_WAVE_SIZE = 30;
    private static final int WAVE_SIZE_PER_PLAYER = 5;

    private static final Map<UUID, Integer> KILLS = new ConcurrentHashMap<>();
    private static final AtomicInteger TOTAL_KILLS = new AtomicInteger();

    private GoblinRaid() {
    }

    static void begin() {
        KILLS.clear();
        TOTAL_KILLS.set(0);
    }

    static boolean isWon() {
        return TOTAL_KILLS.get() >= GOBLINS;
    }

    public static void onKill(SkyBlockPlayer player) {
        KILLS.merge(player.getUuid(), 1, Integer::sum);
        TOTAL_KILLS.incrementAndGet();
    }

    static void spawnWave(int players) {
        int alive = raiders().size();
        int wanted = Math.min(BASE_WAVE_SIZE + WAVE_SIZE_PER_PLAYER * players, GOBLINS - TOTAL_KILLS.get());
        Instance instance = HypixelConst.getInstanceContainer();
        for (int i = alive; i < wanted; i++) {
            SkyBlockRegion region = SkyBlockRegion.getRandomRegionOfType(RegionType.GOBLIN_BURROWS);
            Pos position = region == null ? null : region.getRandomPositionForEntity(instance);
            if (position != null) new MobGoblinRaider().setInstance(instance, position);
        }
    }

    static void end() {
        raiders().forEach(SkyBlockMob::despawnQuietly);
        boolean won = isWon();
        for (SkyBlockPlayer player : SkyBlockGenericLoader.getLoadedPlayers()) {
            int kills = KILLS.getOrDefault(player.getUuid(), 0);
            if (kills > 0) HotmService.addPowder(player, TreePowder.MITHRIL,
                    powderReward(kills, won) * (1 + 0.15 * ReforgeBonuses.worn(player, "Royal")), false);
        }
    }

    static int powderReward(int kills, boolean won) {
        if (kills >= PERSONAL_GOAL) return won ? 20_000 + 100 * kills : 10_000 + 50 * kills;
        return won ? 2_000 + 50 * kills : 50 * kills;
    }

    private static List<SkyBlockMob> raiders() {
        return List.copyOf(SkyBlockMob.getMobs()).stream().filter(MobGoblinRaider.class::isInstance).toList();
    }
}
