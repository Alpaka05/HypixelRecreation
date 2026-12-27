package net.swofty.type.dwarvenmines.event;

import net.kyori.adventure.bossbar.BossBar;
import net.minestom.server.MinecraftServer;
import net.minestom.server.timer.TaskSchedule;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.commons.text.Text;
import net.swofty.type.skyblockgeneric.SkyBlockGenericLoader;
import net.swofty.type.skyblockgeneric.region.RegionType;
import net.swofty.type.skyblockgeneric.region.SkyBlockRegion;
import net.swofty.type.skyblockgeneric.skilltree.HotmService;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.user.statistics.TemporaryConditionalStatistic;
import org.jetbrains.annotations.Nullable;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Runs one mining event every twenty minutes. Ticked once per second by the server scheduler.
 */
public final class MiningEventManager {
    private static final int INTERVAL_SECONDS = 20 * 60;
    private static final int WARNING_SECONDS = 20;
    private static final int MAX_NEARBY_PLAYERS = 5;
    private static final String SEPARATOR = "<e><l>▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬";

    private static volatile @Nullable MiningEvent active;
    private static @Nullable MiningEvent upcoming;
    private static int secondsUntilNext = INTERVAL_SECONDS;
    private static int secondsLeft;
    private static @Nullable BossBar bossBar;
    // By identity, because a player who reconnects gets a new object without the buff.
    private static final Set<SkyBlockPlayer> BETTER_TOGETHER_PLAYERS = Collections.newSetFromMap(new IdentityHashMap<>());

    private MiningEventManager() {
    }

    public static void start() {
        MinecraftServer.getSchedulerManager().buildTask(MiningEventManager::tick)
                .repeat(TaskSchedule.seconds(1)).schedule();
    }

    public static boolean isActive(MiningEvent event) {
        return active == event;
    }

    private static void tick() {
        if (active != null) tickActive(active);

        secondsUntilNext--;
        if (secondsUntilNext == WARNING_SECONDS) announce();
        if (secondsUntilNext > 0) return;
        secondsUntilNext = INTERVAL_SECONDS;
        if (active != null) end(active);
        if (upcoming != null) begin(upcoming);
    }

    private static void announce() {
        MiningEvent[] events = MiningEvent.values();
        upcoming = events[ThreadLocalRandom.current().nextInt(events.length)];
        broadcast(Text.of("<e>⚑ The " + upcoming.getColor() + "{} <e>event starts in <a>{} seconds<e>!",
                upcoming.getDisplayName(), WARNING_SECONDS));
        if (upcoming.isPassive()) {
            broadcast(Text.of("<7>This is a passive event! It's happening everywhere in the <2>Dwarven Mines<7>!"));
        }
    }

    private static void begin(MiningEvent event) {
        active = event;
        upcoming = null;
        secondsLeft = (int) event.getDuration().toSeconds();
        bossBar = BossBar.bossBar(bossBarText(event), 1, BossBar.Color.YELLOW, BossBar.Overlay.PROGRESS);

        broadcast(Text.of(SEPARATOR));
        broadcast(Text.of(event.getColor() + "<l>{} STARTED!", event.getDisplayName().toUpperCase()));
        broadcast(Text.of("<7>{}", event.isPassive() ? "Passive Active Event" : "Mining Event"));
        switch (event) {
            case DOUBLE_POWDER -> {
                HotmService.setEventPowderMultiplier(2);
                broadcast(Text.of("<f>Everybody gets twice as much powder of all types!"));
            }
            case BETTER_TOGETHER -> {
                broadcast(Text.of("<f>Gain <6>+250⸕ Mining Speed <f>and <6>+20☘ Mining Fortune"));
                broadcast(Text.of("<f>for each player in the same zone as you! (Max 5 players)"));
            }
            case GOBLIN_RAID -> {
                GoblinRaid.begin();
                broadcast(Text.of("<f>Kill all <c>{} goblins <f>to win!", GoblinRaid.GOBLINS));
                broadcast(Text.of("<f>Earn extra rewards by slaying at least <a>25 <f>yourself!"));
            }
        }
        broadcast(Text.of(SEPARATOR));
    }

    private static void tickActive(MiningEvent event) {
        secondsLeft--;
        if (secondsLeft <= 0 || event == MiningEvent.GOBLIN_RAID && GoblinRaid.isWon()) {
            end(event);
            return;
        }

        bossBar.name(bossBarText(event));
        bossBar.progress(Math.clamp(secondsLeft / (float) event.getDuration().toSeconds(), 0, 1));
        List<SkyBlockPlayer> players = SkyBlockGenericLoader.getLoadedPlayers();
        players.forEach(player -> player.showBossBar(bossBar));
        if (event == MiningEvent.GOBLIN_RAID) GoblinRaid.spawnWave(players.size());
        if (event == MiningEvent.BETTER_TOGETHER) players.forEach(MiningEventManager::applyBetterTogether);
    }

    private static void end(MiningEvent event) {
        active = null;
        BossBar finished = bossBar;
        SkyBlockGenericLoader.getLoadedPlayers().forEach(player -> player.hideBossBar(finished));
        HotmService.setEventPowderMultiplier(1);
        BETTER_TOGETHER_PLAYERS.clear();

        broadcast(Text.of(SEPARATOR));
        broadcast(Text.of(event.getColor() + "<l>{} ENDED!", event.getDisplayName().toUpperCase()));
        broadcast(Text.of("<7>{}", event.isPassive() ? "Passive Active Event" : "Mining Event"));
        switch (event) {
            case DOUBLE_POWDER -> broadcast(Text.of("<f>Powder amount is back to normal, but there will be another event soon!"));
            case BETTER_TOGETHER -> broadcast(Text.of("<f>The festival has ended, but the Dwarven cooperative spirit never dies."));
            case GOBLIN_RAID -> GoblinRaid.end();
        }
        broadcast(Text.of(SEPARATOR));
    }

    private static void applyBetterTogether(SkyBlockPlayer player) {
        if (!BETTER_TOGETHER_PLAYERS.add(player)) return;
        player.getStatistics().boostStatistic(TemporaryConditionalStatistic.builder()
                .withStatistics(MiningEventManager::betterTogetherStatistics)
                .withExpiry(_ -> isActive(MiningEvent.BETTER_TOGETHER))
                .build());
    }

    private static ItemStatistics betterTogetherStatistics(SkyBlockPlayer player) {
        SkyBlockRegion region = player.getRegion();
        if (region == null) return ItemStatistics.empty();
        RegionType zone = region.getType();
        long others = SkyBlockGenericLoader.getLoadedPlayers().stream()
                .filter(other -> other != player && other.getRegion() != null && other.getRegion().getType() == zone)
                .limit(MAX_NEARBY_PLAYERS)
                .count();
        return ItemStatistics.builder()
                .withBase(ItemStatistic.MINING_SPEED, others * 250D)
                .withBase(ItemStatistic.MINING_FORTUNE, others * 20D)
                .build();
    }

    private static Text bossBarText(MiningEvent event) {
        String time = String.format("%02d:%02d", secondsLeft / 60, secondsLeft % 60);
        String name = event.getDisplayName().toUpperCase();
        return event.isPassive()
                ? Text.of("<e><l>PASSIVE EVENT " + event.getColor() + "<l>{} <e><l>RUNNING FOR <a><l>{}", name, time)
                : Text.of("<e><l>EVENT " + event.getColor() + "<l>{} <e><l>ACTIVE IN <b><l>{} <e><l>for <a><l>{}",
                name, RegionType.GOBLIN_BURROWS.getName().toUpperCase(), time);
    }

    private static void broadcast(Text message) {
        SkyBlockGenericLoader.getLoadedPlayers().forEach(player -> player.sendMessage(message));
    }
}
