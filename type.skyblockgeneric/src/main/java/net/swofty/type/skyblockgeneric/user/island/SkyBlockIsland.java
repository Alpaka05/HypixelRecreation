package net.swofty.type.skyblockgeneric.user.island;

import net.swofty.type.skyblockgeneric.building.IslandPortals;
import net.swofty.type.skyblockgeneric.community.CommunityUpgrades;
import net.swofty.type.skyblockgeneric.community.CommunityUpgrade;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.minestom.server.entity.Entity;
import net.minestom.server.coordinate.Point;
import java.util.Set;
import java.util.Optional;
import lombok.Getter;
import lombok.Setter;
import net.hollowcube.polar.PolarLoader;
import net.hollowcube.polar.PolarWorld;
import net.kyori.adventure.key.Key;
import net.minestom.server.MinecraftServer;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.instance.InstanceContainer;
import net.minestom.server.instance.SharedInstance;
import net.minestom.server.registry.RegistryKey;
import net.minestom.server.timer.ExecutionType;
import net.minestom.server.timer.Scheduler;
import net.minestom.server.timer.TaskSchedule;
import net.minestom.server.world.DimensionType;
import net.swofty.commons.text.Text;
import net.swofty.type.generic.HypixelConst;
import net.swofty.type.generic.user.HypixelPlayer;
import net.swofty.type.generic.utility.MathUtility;
import net.swofty.type.skyblockgeneric.SkyBlockGenericLoader;
import net.swofty.type.skyblockgeneric.data.monogdb.CoopDatabase;
import net.swofty.type.skyblockgeneric.data.monogdb.IslandDatabase;
import net.swofty.type.skyblockgeneric.furniture.IslandFurnitureManager;
import net.swofty.type.skyblockgeneric.garden.SkyBlockEditableWorldHandle;
import net.swofty.type.skyblockgeneric.garden.WorldBuildLimits;
import net.swofty.type.skyblockgeneric.minion.IslandMinionData;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.utility.JerryInformation;
import org.jetbrains.annotations.Nullable;
import org.tinylog.Logger;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.locks.LockSupport;

@Getter
public class SkyBlockIsland implements SkyBlockEditableWorldHandle {
    private static final int BASE_RADIUS = 80;
    private static final int RADIUS_PER_UPGRADE = 4;
    private static final Map<UUID, SkyBlockIsland> loadedIslands = new ConcurrentHashMap<>();
    private static final long ENTRY_GRACE_MILLIS = 30_000L;
    private static final long SAVE_RETRY_MILLIS = 60_000L;
    private static final int WRITE_ATTEMPTS = 5;
    private static final long WRITE_RETRY_MILLIS = 5_000L;
    private static final AtomicBoolean shutdownHookRegistered = new AtomicBoolean();

    private volatile WorldBuildLimits buildLimits = new WorldBuildLimits(-BASE_RADIUS, BASE_RADIUS, -BASE_RADIUS, BASE_RADIUS);
    private final IslandDatabase database;
    private final CoopDatabase.Coop coop;
    private final UUID islandID;
    private final IslandFurnitureManager furnitureManager;
    private final IslandPortals portals = new IslandPortals(this);
    private volatile boolean created = false;
    private volatile long keepLoadedUntil;
    private volatile CompletableFuture<SharedInstance> loading;
    private volatile CompletableFuture<Void> pendingWrite = CompletableFuture.completedFuture(null);
    private volatile boolean discarded = false;
    private SharedInstance islandInstance;
    private PolarWorld world;

    @Setter
    private JerryInformation jerryInformation = null;
    @Setter
    private Pos samPosition;
    @Setter
    private IslandMinionData minionData = null;
    @Setter
    private long lastSaved = 0;
    @Setter
    private Integer islandVersion;

    /** Guests who were kicked, they may return once the island has been unloaded. */
    private final Set<UUID> kickedGuests = ConcurrentHashMap.newKeySet();
    private final SkyBlockEditableWorldHandle guestHandle = new SkyBlockEditableWorldHandle() {
        @Override
        public WorldBuildLimits getBuildLimits() {
            return buildLimits;
        }

        @Override
        public boolean canEdit(Point point) {
            return false;
        }

        @Override
        public Optional<String> getDeniedBuildMessage(Point point) {
            return Optional.empty();
        }
    };

    @Override
    public WorldBuildLimits getBuildLimits() {
        return buildLimits;
    }

    public void updateSize(SkyBlockPlayer member) {
        int radius = BASE_RADIUS + RADIUS_PER_UPGRADE * CommunityUpgrades.getLevel(member, CommunityUpgrade.ISLAND_SIZE);
        buildLimits = new WorldBuildLimits(-radius, radius, -radius, radius);
    }

    public List<SkyBlockPlayer> getGuests() {
        return SkyBlockGenericLoader.getLoadedPlayers().stream()
                .filter(player -> player.getVisitedIsland() == this).toList();
    }

    /** Stops announcing an island whose owner went visiting instead, so it can be hosted elsewhere. */
    public synchronized void releaseUnloaded() {
        if (!created && loading == null && pendingWrite.isDone()) loadedIslands.remove(islandID, this);
    }

    public SkyBlockIsland(UUID islandID, UUID profileID) {
        this.islandID = islandID;
        this.database = new IslandDatabase(islandID.toString());
        this.coop = CoopDatabase.getFromMemberProfile(profileID);
        this.furnitureManager = new IslandFurnitureManager(this);

        loadedIslands.put(islandID, this);
    }

    public synchronized CompletableFuture<SharedInstance> getSharedInstance() {
        keepLoadedUntil = System.currentTimeMillis() + ENTRY_GRACE_MILLIS;

        if (created) {
            SharedInstance loaded = islandInstance;
            return CompletableFuture.supplyAsync(() -> {
                lifecycleContext().onlineMembers().forEach(HypixelPlayer::setReadyForEvents);
                return loaded;
            }, Thread::startVirtualThread);
        }
        if (loading != null) return loading;

        CompletableFuture<SharedInstance> future = new CompletableFuture<>();
        loading = future;
        loadedIslands.putIfAbsent(islandID, this);
        Thread.startVirtualThread(() -> load(future));
        return future;
    }

    private void load(CompletableFuture<SharedInstance> future) {
        try {
            pendingWrite.join();

            Logger.info("[{}] Starting island instance load", islandID);
            InstanceContainer temporaryInstance = createInstanceContainer();
            islandInstance = MinecraftServer.getInstanceManager().createSharedInstance(temporaryInstance);

            IslandWorldStorage.LoadedIslandWorld loadedWorld = IslandWorldStorage.load(database);
            world = loadedWorld.world();
            islandVersion = loadedWorld.version();
            lastSaved = loadedWorld.lastSaved();
            IslandLifecycleContext context = lifecycleContext();

            if (loadedWorld.firstCreated()) {
                IslandLifecycle.run(IslandLifecyclePhase.CREATE, context);
            }

            migrateIfNeeded();
            temporaryInstance.setChunkLoader(new PolarLoader(world));

            keepLoadedUntil = System.currentTimeMillis() + ENTRY_GRACE_MILLIS;
            this.created = true;
            IslandLifecycle.run(IslandLifecyclePhase.LOAD, context);
            furnitureManager.restore(islandInstance);

            keepLoadedUntil = System.currentTimeMillis() + ENTRY_GRACE_MILLIS;
            loading = null;
            future.complete(islandInstance);
            context.onlineMembers().forEach(HypixelPlayer::setReadyForEvents);
            Logger.info("[{}] Completed island instance load", islandID);
        } catch (Throwable throwable) {
            Logger.error(throwable, "[{}] Failed island instance load", islandID);
            // A partly loaded island must never be saved over the stored one.
            this.created = false;
            SharedInstance failedInstance = islandInstance;
            islandInstance = null;
            loading = null;
            loadedIslands.remove(islandID, this);
            if (failedInstance != null) unregister(failedInstance);
            future.completeExceptionally(throwable);
        }
    }

    public synchronized void runVacantCheck() {
        if (loading != null) return;
        if (!created || islandInstance == null) {
            if (discarded) loadedIslands.remove(islandID, this);
            return;
        }
        if (!islandInstance.getPlayers().isEmpty()) return;
        if (!discarded && System.currentTimeMillis() < keepLoadedUntil) return;

        if (!discarded) {
            IslandLifecycle.run(IslandLifecyclePhase.SAVE, lifecycleContext());
            new PolarLoader(world).saveInstance(islandInstance);
        }
        furnitureManager.clearRuntime();
        islandInstance.getEntities().stream().filter(SkyBlockMob.class::isInstance).toList().forEach(Entity::remove);
        kickedGuests.clear();

        SharedInstance vacatedInstance = islandInstance;
        PolarWorld vacatedWorld = world;
        this.created = false;
        this.islandInstance = null;
        this.world = null;
        unregister(vacatedInstance);

        if (discarded) {
            loadedIslands.remove(islandID, this);
            return;
        }

        // The island stays registered as hosted here until its world is stored, so nobody loads the old one.
        int version = islandVersion;
        pendingWrite = CompletableFuture.runAsync(() -> writeWorld(vacatedWorld, version), Thread::startVirtualThread);
    }

    private void writeWorld(PolarWorld vacatedWorld, int version) {
        for (int attempt = 1; attempt <= WRITE_ATTEMPTS; attempt++) {
            try {
                IslandWorldStorage.save(database, vacatedWorld, version);
                break;
            } catch (Exception exception) {
                Logger.error(exception, "[{}] Failed to store island world (attempt {}/{})", islandID, attempt, WRITE_ATTEMPTS);
                LockSupport.parkNanos(TimeUnit.MILLISECONDS.toNanos(WRITE_RETRY_MILLIS));
            }
        }
        synchronized (this) {
            if (!created && loading == null) loadedIslands.remove(islandID, this);
        }
    }

    private static void unregister(SharedInstance instance) {
        InstanceContainer container = instance.getInstanceContainer();
        instance.getChunks().forEach(instance::unloadChunk);
        MinecraftServer.getInstanceManager().unregisterInstance(instance);
        MinecraftServer.getInstanceManager().unregisterInstance(container);
    }

    private void flush() {
        pendingWrite.join();
        synchronized (this) {
            if (discarded || !created || loading != null || islandInstance == null || world == null) return;

            IslandLifecycle.run(IslandLifecyclePhase.SAVE, lifecycleContext());
            new PolarLoader(world).saveInstance(islandInstance);
            IslandWorldStorage.save(database, world, islandVersion);
        }
    }

    private InstanceContainer createInstanceContainer() {
        RegistryKey<DimensionType> dimensionTypeKey = MinecraftServer.getDimensionTypeRegistry().getKey(
                Key.key("skyblock:island")
        );
        return MinecraftServer.getInstanceManager().createInstanceContainer(dimensionTypeKey);
    }

    private IslandLifecycleContext lifecycleContext() {
        List<SkyBlockPlayer> onlineMembers = IslandMembers.onlineMembers(islandID, coop);
        List<UUID> memberProfiles = IslandMembers.memberProfiles(islandID, coop);
        return new IslandLifecycleContext(this, coop != null, onlineMembers, memberProfiles);
    }

    private void migrateIfNeeded() {
        int oldVersion = islandVersion;
        if (islandVersion >= HypixelConst.getCurrentIslandVersion()) return;

        MathUtility.delay(() -> SkyBlockGenericLoader.getLoadedPlayers().stream()
                .filter(player -> player.getSkyBlockIsland().getIslandID() == islandID)
                .forEach(player -> player.getLogHandler().debug(Text.of("Your island was migrated from version <c>{} <f>to <a>{}<f>!",
                        oldVersion, HypixelConst.getCurrentIslandVersion()))), 20);

        islandVersion = HypixelConst.getCurrentIslandVersion();
    }

    public static boolean hasIsland(UUID islandID) {
        return loadedIslands.containsKey(islandID);
    }

    public static SkyBlockIsland getOrCreate(UUID islandID, UUID profileID) {
        SkyBlockIsland existing = loadedIslands.get(islandID);
        if (existing != null) return existing;

        return new SkyBlockIsland(islandID, profileID);
    }

    public static @Nullable SkyBlockIsland getIsland(UUID islandID) {
        if (!loadedIslands.containsKey(islandID)) return null;
        return loadedIslands.get(islandID);
    }

    public static boolean discard(UUID islandID) {
        SkyBlockIsland island = loadedIslands.get(islandID);
        if (island == null) return false;
        island.discarded = true;
        return true;
    }

    public static void runVacantLoop(Scheduler scheduler) {
        registerShutdownHook();

        scheduler.submitTask(() -> {
            loadedIslands.values().forEach(SkyBlockIsland::runVacantCheckSafely);
            return TaskSchedule.tick(4);
        }, ExecutionType.TICK_END);
    }

    private void runVacantCheckSafely() {
        try {
            runVacantCheck();
        } catch (Exception exception) {
            keepLoadedUntil = System.currentTimeMillis() + SAVE_RETRY_MILLIS;
            Logger.error(exception, "[{}] Failed to save the vacant island, retrying later", islandID);
        }
    }

    private static void registerShutdownHook() {
        if (!shutdownHookRegistered.compareAndSet(false, true)) return;

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            Logger.info("Saving {} loaded SkyBlock island(s) before shutdown", loadedIslands.size());
            loadedIslands.values().forEach(island -> {
                try {
                    island.flush();
                } catch (Throwable throwable) {
                    Logger.error(throwable, "[{}] Failed to save island during shutdown", island.islandID);
                }
            });
        }, "skyblock-island-shutdown-save"));
    }
}
