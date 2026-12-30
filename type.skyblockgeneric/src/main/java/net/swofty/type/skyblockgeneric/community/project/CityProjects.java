package net.swofty.type.skyblockgeneric.community.project;

import lombok.experimental.UtilityClass;
import net.minestom.server.timer.Scheduler;
import net.minestom.server.timer.TaskSchedule;
import net.swofty.type.generic.data.datapoints.DatapointMapStringLong;
import net.swofty.type.skyblockgeneric.community.CommunityShop;
import net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.Nullable;
import org.tinylog.Logger;

import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * The projects the whole server contributes to. Which one is underway follows from what the database holds, so every
 * server comes to the same answer. A player's contributions are stored on their account under the id of the project,
 * the time of the last one under the id and the index of the component.
 */
@UtilityClass
public class CityProjects {
    private static final int SYNC_SECONDS = 15;
    private static final long COOLDOWN = Duration.ofDays(1).toMillis();

    private static final Map<Contribution, Long> unsaved = new ConcurrentHashMap<>();
    private static final Object syncLock = new Object();
    private static volatile @Nullable Map<String, CityProjectProgress> progress;

    private record Contribution(String project, int component) {
    }

    public static void start(Scheduler scheduler) {
        scheduler.submitTask(() -> {
            Thread.startVirtualThread(CityProjects::sync);
            return TaskSchedule.seconds(SYNC_SECONDS);
        });
    }

    private static void sync() {
        synchronized (syncLock) {
            try {
                for (Contribution contribution : unsaved.keySet()) save(contribution);
                Map<String, CityProjectProgress> loaded = CityProjectDatabase.load();
                long now = System.currentTimeMillis();
                CityProject current = current(loaded, now);
                if (current != null && reachedGoal(current, loaded)) {
                    CityProjectDatabase.complete(current.id(), current.goal(), now);
                    loaded = CityProjectDatabase.load();
                }
                setProgress(loaded);
            } catch (RuntimeException exception) {
                Logger.error(exception, "Failed to synchronize the city projects");
            }
        }
    }

    private static void save(Contribution contribution) {
        Long amount = unsaved.remove(contribution);
        if (amount == null) return;
        try {
            CityProjectDatabase.add(contribution.project(), contribution.component(), amount);
        } catch (RuntimeException exception) {
            unsaved.merge(contribution, amount, Long::sum);
            throw exception;
        }
    }

    private static boolean reachedGoal(CityProject project, Map<String, CityProjectProgress> progress) {
        CityProjectProgress reached = progress.getOrDefault(project.id(), CityProjectProgress.NONE);
        return reached.completedAt() == 0 && reached.contributions() >= project.goal();
    }

    static synchronized void setProgress(@Nullable Map<String, CityProjectProgress> loaded) {
        progress = loaded;
    }

    /**
     * @return the project that is contributed to or being built, null if all are released or nothing was loaded yet
     */
    public static @Nullable CityProject getCurrent(long now) {
        Map<String, CityProjectProgress> loaded = progress;
        return loaded == null ? null : current(loaded, now);
    }

    static @Nullable CityProject current(Map<String, CityProjectProgress> progress, long now) {
        for (CityProject project : CityProjectRegistry.getProjects()) {
            if (progress.getOrDefault(project.id(), CityProjectProgress.NONE).stage(now) != CityProjectProgress.Stage.RELEASED) {
                return project;
            }
        }
        return null;
    }

    public static CityProjectProgress getProgress(CityProject project) {
        Map<String, CityProjectProgress> loaded = progress;
        return loaded == null ? CityProjectProgress.NONE : loaded.getOrDefault(project.id(), CityProjectProgress.NONE);
    }

    public static List<CityProject> getReleased(long now) {
        return CityProjectRegistry.getProjects().stream().filter(project -> isReleased(project, now)).toList();
    }

    private static boolean isReleased(CityProject project, long now) {
        return getProgress(project).stage(now) == CityProjectProgress.Stage.RELEASED;
    }

    public static int getContributions(SkyBlockPlayer player, CityProject project) {
        return (int) read(player, project.id());
    }

    /**
     * @return how long until the player may contribute the component again, 0 if they can now
     */
    public static long getCooldown(SkyBlockPlayer player, CityProject project, int component, long now) {
        return Math.max(0, read(player, key(project, component)) + COOLDOWN - now);
    }

    public static boolean canAfford(SkyBlockPlayer player, CityProject.Component component) {
        return player.getBits() >= component.bits() && component.items().entrySet().stream().allMatch(item ->
                player.getAmountInInventory(item.getKey()) + player.getSackItems().getAmount(item.getKey()) >= item.getValue());
    }

    public static boolean contribute(SkyBlockPlayer player, CityProject project, int index, long now) {
        CityProject.Component component = project.components().get(index);
        if (project != getCurrent(now) || getProgress(project).stage(now) != CityProjectProgress.Stage.CONTRIBUTING) return false;
        if (getCooldown(player, project, index, now) > 0 || !canAfford(player, component)) return false;
        if (!player.removeItemsFromPlayer(component.items())) return false;

        int contributions = getContributions(player, project) + 1;
        write(player, Map.of(project.id(), (long) contributions, key(project, index), now));
        CommunityShop.spendBits(player, component.bits());
        CommunityShop.addFame(player, component.fame());
        project.bonuses().stream().filter(bonus -> bonus.memento() != null && bonus.contributions() == contributions)
                .forEach(bonus -> giveMemento(player, bonus, now));

        unsaved.merge(new Contribution(project.id(), index), 1L, Long::sum);
        count(project, index);
        Thread.startVirtualThread(CityProjects::sync);
        return true;
    }

    /** Shows the contribution right away, the next synchronization replaces the estimate. */
    private static synchronized void count(CityProject project, int component) {
        Map<String, CityProjectProgress> counted = new HashMap<>(progress);
        CityProjectProgress before = getProgress(project);
        Map<Integer, Long> components = new HashMap<>(before.components());
        components.merge(component, 1L, Long::sum);
        counted.put(project.id(), new CityProjectProgress(before.contributions() + 1, components, before.completedAt()));
        progress = counted;
    }

    private static void giveMemento(SkyBlockPlayer player, CityProject.Bonus bonus, long now) {
        SkyBlockItem memento = new SkyBlockItem(bonus.memento());
        Memento.earnedBy(player, bonus.contributions(), now).engrave(memento);
        player.addAndUpdateItem(memento);
    }

    /**
     * @return the part of a price the player still pays, from 0 to 1
     */
    public static double getPriceMultiplier(SkyBlockPlayer player, CityProject.Shop shop, long now) {
        int discount = 0;
        for (CityProject project : CityProjectRegistry.getProjects()) {
            for (CityProject.Bonus bonus : project.bonuses()) {
                if (bonus.shop() != shop || bonus.discount() <= discount) continue;
                if (getContributions(player, project) >= bonus.contributions() && isReleased(project, now)) discount = bonus.discount();
            }
        }
        return 1 - discount / 100D;
    }

    private static String key(CityProject project, int component) {
        return project.id() + "." + component;
    }

    private static long read(SkyBlockPlayer player, String key) {
        return datapoint(player).getValue().getOrDefault(key, 0L);
    }

    private static void write(SkyBlockPlayer player, Map<String, Long> changes) {
        Map<String, Long> values = new HashMap<>(datapoint(player).getValue());
        values.putAll(changes);
        datapoint(player).setValue(values);
    }

    private static DatapointMapStringLong datapoint(SkyBlockPlayer player) {
        return player.getSkyblockDataHandler().get(SkyBlockDataHandler.Data.CITY_PROJECTS, DatapointMapStringLong.class);
    }
}
