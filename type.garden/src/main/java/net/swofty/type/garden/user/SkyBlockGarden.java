package net.swofty.type.garden.user;

import lombok.Getter;
import lombok.Setter;
import net.hollowcube.polar.PolarLoader;
import net.hollowcube.polar.PolarReader;
import net.hollowcube.polar.PolarWorld;
import net.hollowcube.polar.PolarWriter;
import net.kyori.adventure.key.Key;
import net.minestom.server.MinecraftServer;
import net.minestom.server.coordinate.Point;
import net.minestom.server.instance.InstanceContainer;
import net.minestom.server.instance.InstanceManager;
import net.minestom.server.instance.SharedInstance;
import net.minestom.server.instance.block.Block;
import net.minestom.server.registry.RegistryKey;
import net.minestom.server.timer.ExecutionType;
import net.minestom.server.timer.Scheduler;
import net.minestom.server.timer.TaskSchedule;
import net.minestom.server.world.DimensionType;
import net.swofty.type.garden.farming.GardenFarming;
import net.swofty.type.garden.greenhouse.GreenhouseRuntime;
import net.swofty.type.garden.gui.GardenGuiSupport;
import net.swofty.type.garden.plot.GardenPlotService;
import net.swofty.type.garden.world.GardenAssetRegistry;
import net.swofty.type.garden.world.GardenPlaceholderWorld;
import net.swofty.type.skyblockgeneric.SkyBlockGenericLoader;
import net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointGardenCore;
import net.swofty.type.skyblockgeneric.data.monogdb.CoopDatabase;
import net.swofty.type.skyblockgeneric.data.monogdb.GardenDatabase;
import net.swofty.type.skyblockgeneric.garden.GardenData;
import net.swofty.type.skyblockgeneric.garden.SkyBlockGardenHandle;
import net.swofty.type.skyblockgeneric.garden.WorldBuildLimits;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.bson.types.Binary;
import org.jetbrains.annotations.Nullable;
import org.tinylog.Logger;

import java.nio.file.Files;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.LockSupport;

@Getter
public class SkyBlockGarden implements SkyBlockGardenHandle {
    public static final int CURRENT_GARDEN_VERSION = 1;
    private static final long ENTRY_GRACE_MILLIS = 30_000;
    private static final int WRITE_ATTEMPTS = 5;
    private static final long WRITE_RETRY_MILLIS = 1_000;
    private static final WorldBuildLimits BUILD_LIMITS = new WorldBuildLimits(-240, 239, -240, 239);
    private static final Map<UUID, SkyBlockGarden> LOADED_GARDENS = new ConcurrentHashMap<>();

    private final GardenDatabase database;
    private final CoopDatabase.Coop coop;
    private final UUID profileId;
    private final GardenPlotService plotService;

    private volatile boolean created = false;
    private volatile SharedInstance gardenInstance;
    private PolarWorld world;
    private boolean placeholder = false;
    /** How many Greenhouses have been drawn since the world was loaded. */
    @Setter
    private int shownGreenhouses = 0;
    private long keepLoadedUntil = 0;
    private CompletableFuture<SharedInstance> loading;
    private CompletableFuture<Void> pendingWrite = CompletableFuture.completedFuture(null);
    @Setter
    private boolean barnSwapInProgress = false;
    @Setter
    private long lastSaved = 0;
    @Setter
    private int gardenVersion = CURRENT_GARDEN_VERSION;

    public SkyBlockGarden(UUID profileId) {
        this.profileId = profileId;
        this.database = new GardenDatabase(profileId.toString());
        this.coop = CoopDatabase.getFromMemberProfile(profileId);
        this.plotService = new GardenPlotService(this);
        LOADED_GARDENS.put(profileId, this);
    }

    public synchronized CompletableFuture<SharedInstance> getSharedInstance() {
        keepLoadedUntil = System.currentTimeMillis() + ENTRY_GRACE_MILLIS;
        if (created) return CompletableFuture.completedFuture(gardenInstance);
        if (loading != null) return loading;

        CompletableFuture<SharedInstance> future = new CompletableFuture<>();
        loading = future;
        Thread.startVirtualThread(() -> load(future));
        return future;
    }

    private void load(CompletableFuture<SharedInstance> future) {
        try {
            pendingWrite.join();
            InstanceManager manager = MinecraftServer.getInstanceManager();
            RegistryKey<DimensionType> dimensionTypeKey = MinecraftServer.getDimensionTypeRegistry().getKey(
                Key.key("skyblock:island")
            );
            InstanceContainer temporaryInstance = manager.createInstanceContainer(dimensionTypeKey);

            if (!database.exists() || !database.has("polar_blob")) {
                gardenVersion = CURRENT_GARDEN_VERSION;
                placeholder = Files.notExists(GardenAssetRegistry.getGardenSeed());
                world = placeholder ? new PolarWorld() : PolarReader.read(Files.readAllBytes(GardenAssetRegistry.getGardenSeed()));
                lastSaved = System.currentTimeMillis();
            } else {
                if (database.has("version")) {
                    gardenVersion = (int) database.get("version", Integer.class);
                }
                placeholder = database.has("placeholder") && (boolean) database.get("placeholder", Boolean.class);
                world = PolarReader.read(((Binary) database.get("polar_blob", Binary.class)).getData());
                lastSaved = (long) database.get("last_saved", Long.class);
                if (gardenVersion < CURRENT_GARDEN_VERSION) {
                    gardenVersion = CURRENT_GARDEN_VERSION;
                }
            }

            temporaryInstance.setChunkLoader(new PolarLoader(world));
            if (placeholder) {
                Logger.warn("The Garden {} uses plain ground, its world file {} was missing when it was created",
                    profileId, GardenAssetRegistry.getGardenSeed());
                temporaryInstance.setGenerator(unit -> GardenPlaceholderWorld.generate(unit, BUILD_LIMITS));
            }
            synchronized (this) {
                gardenInstance = manager.createSharedInstance(temporaryInstance);
                shownGreenhouses = 0;
                keepLoadedUntil = System.currentTimeMillis() + ENTRY_GRACE_MILLIS;
                created = true;
                loading = null;
            }
            future.complete(gardenInstance);
            onlineMembers().forEach(SkyBlockPlayer::setReadyForEvents);
        } catch (Throwable throwable) {
            Logger.error(throwable, "Failed to load the Garden {}", profileId);
            synchronized (this) {
                loading = null;
            }
            future.completeExceptionally(throwable);
        }
    }

    private List<SkyBlockPlayer> onlineMembers() {
        List<SkyBlockPlayer> players = coop != null ? coop.getOnlineMembers() : SkyBlockGenericLoader.getLoadedPlayers();
        return players.stream()
            .filter(player -> player.getSkyblockDataHandler() != null)
            .filter(player -> profileId.equals(player.getSkyblockDataHandler().getCurrentProfileId()))
            .toList();
    }

    public synchronized void runVacantCheck() {
        if (!created || !gardenInstance.getPlayers().isEmpty() || System.currentTimeMillis() < keepLoadedUntil) {
            return;
        }

        new PolarLoader(world).saveInstance(gardenInstance);
        SharedInstance vacated = gardenInstance;
        PolarWorld vacatedWorld = world;
        created = false;
        gardenInstance = null;
        world = null;
        vacated.getChunks().forEach(vacated::unloadChunk);
        MinecraftServer.getInstanceManager().unregisterInstance(vacated);
        MinecraftServer.getInstanceManager().unregisterInstance(vacated.getInstanceContainer());
        pendingWrite = CompletableFuture.runAsync(() -> store(vacatedWorld), Thread::startVirtualThread);
    }

    private void store(PolarWorld stored) {
        for (int attempt = 1; attempt <= WRITE_ATTEMPTS; attempt++) {
            try {
                write(stored);
                return;
            } catch (Exception exception) {
                Logger.error(exception, "Failed to store the Garden {} (attempt {}/{})", profileId, attempt, WRITE_ATTEMPTS);
                LockSupport.parkNanos(TimeUnit.MILLISECONDS.toNanos(WRITE_RETRY_MILLIS));
            }
        }
    }

    private void write(PolarWorld stored) {
        database.insertOrUpdate("polar_blob", new Binary(PolarWriter.write(stored)));
        database.insertOrUpdate("last_saved", System.currentTimeMillis());
        database.insertOrUpdate("version", gardenVersion);
        database.insertOrUpdate("placeholder", placeholder);
        lastSaved = System.currentTimeMillis();
    }

    private void flush() {
        pendingWrite.join();
        synchronized (this) {
            if (!created) return;
            new PolarLoader(world).saveInstance(gardenInstance);
            write(world);
        }
    }

    public CompletableFuture<Void> changeBarnSkin(String skinId) {
        return plotService.applyBarnSkin(skinId);
    }

    @Override
    public WorldBuildLimits getBuildLimits() {
        return BUILD_LIMITS;
    }

    @Override
    public boolean canEdit(net.minestom.server.coordinate.Point point) {
        SkyBlockPlayer viewer = getOnlineViewer();
        if (viewer != null && GreenhouseRuntime.at(this, GardenGuiSupport.greenhouse(viewer), point) != null) return false;
        GardenData.GardenCoreData coreData = resolveCoreData();
        return plotService.canEdit(point, coreData, barnSwapInProgress);
    }

    @Override
    public boolean breakBlock(SkyBlockPlayer player, SkyBlockItem tool, Point point, Block block) {
        return GreenhouseRuntime.breakBlock(player, this, point) || canEdit(point) && GardenFarming.harvest(player, tool, point, block);
    }

    @Override
    public Optional<String> getDeniedBuildMessage(Point point) {
        if (!isWithinBounds(point)) {
            return SkyBlockGardenHandle.super.getDeniedBuildMessage(point);
        }
        if (plotService.isInBarnSwapRegion(point)) {
            return Optional.empty();
        }
        if (!plotService.isUnlocked(point, resolveCoreData())) {
            return Optional.of("§cYou haven't unlocked this area yet!");
        }
        return Optional.of("§cYou can't edit that part of your Garden yet!");
    }

    private GardenData.GardenCoreData resolveCoreData() {
        SkyBlockPlayer viewer = getOnlineViewer();
        if (viewer == null) {
            return new GardenData.GardenCoreData();
        }
        return viewer.getSkyblockDataHandler()
            .get(SkyBlockDataHandler.Data.GARDEN_CORE, DatapointGardenCore.class)
            .getValue();
    }

    private @Nullable SkyBlockPlayer getOnlineViewer() {
        return SkyBlockGenericLoader.getLoadedPlayers().stream()
            .filter(player -> player.getSkyblockDataHandler() != null)
            .filter(player -> profileId.equals(player.getSkyblockDataHandler().getCurrentProfileId()))
            .findFirst()
            .orElse(null);
    }

    public static @Nullable SkyBlockGarden getGarden(UUID profileId) {
        return LOADED_GARDENS.get(profileId);
    }

    public static Collection<SkyBlockGarden> getLoadedGardens() {
        return LOADED_GARDENS.values();
    }

    public static void runVacantLoop(Scheduler scheduler) {
        Runtime.getRuntime().addShutdownHook(new Thread(() -> LOADED_GARDENS.values().forEach(garden -> {
            try {
                garden.flush();
            } catch (Throwable throwable) {
                Logger.error(throwable, "Failed to store the Garden {} during shutdown", garden.profileId);
            }
        }), "garden-shutdown-save"));
        scheduler.submitTask(() -> {
            LOADED_GARDENS.values().forEach(SkyBlockGarden::runVacantCheck);
            return TaskSchedule.tick(4);
        }, ExecutionType.TICK_END);
    }
}
