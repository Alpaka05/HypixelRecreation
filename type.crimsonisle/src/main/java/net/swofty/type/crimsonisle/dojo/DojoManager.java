package net.swofty.type.crimsonisle.dojo;

import lombok.experimental.UtilityClass;
import net.minestom.server.MinecraftServer;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.item.ItemStack;
import net.minestom.server.item.Material;
import net.minestom.server.timer.TaskSchedule;
import net.swofty.commons.text.TextBody;
import net.swofty.type.crimsonisle.dojo.tests.ControlSession;
import net.swofty.type.crimsonisle.dojo.tests.DisciplineSession;
import net.swofty.type.crimsonisle.dojo.tests.ForceSession;
import net.swofty.type.crimsonisle.dojo.tests.MasterySession;
import net.swofty.type.crimsonisle.dojo.tests.StaminaSession;
import net.swofty.type.crimsonisle.dojo.tests.SwiftnessSession;
import net.swofty.type.crimsonisle.dojo.tests.TenacitySession;
import net.swofty.type.skyblockgeneric.crimson.CrimsonIsleService;
import net.swofty.type.skyblockgeneric.crimson.DojoRank;
import net.swofty.type.skyblockgeneric.crimson.DojoTest;
import net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointCrimsonIsle.CrimsonIsleData;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointInventory;
import net.swofty.type.skyblockgeneric.event.actions.player.ActionPlayerChangeHypixelMenuDisplay;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.user.SkyBlockInventory;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.user.SkyBlockScoreboard;
import org.jetbrains.annotations.Nullable;
import org.tinylog.Logger;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;

@UtilityClass
public class DojoManager {
    private static final Pos DOJO_ENTRANCE = new Pos(-234.5, 108, -599.5, 180, 0);
    private static final Map<UUID, DojoSession> SESSIONS = new ConcurrentHashMap<>();

    public static void initialize() {
        SkyBlockScoreboard.registerAreaSection(DojoManager::appendSidebar);
        MinecraftServer.getSchedulerManager().buildTask(DojoManager::tick)
                .repeat(TaskSchedule.tick(1))
                .schedule();
    }

    public static @Nullable DojoSession getSession(UUID player) {
        return SESSIONS.get(player);
    }

    public static boolean hasEmptyInventory(SkyBlockPlayer player) {
        for (int slot = 0; slot < 36; slot++) {
            if (slot != DojoSession.CANCEL_SLOT && !player.getInventory().getItemStack(slot).isAir()) return false;
        }
        SkyBlockInventory equipment = player.getSkyblockDataHandler()
                .get(SkyBlockDataHandler.Data.INVENTORY, DatapointInventory.class).getValue();
        boolean wearsEquipment = Stream.of(equipment.getNecklace(), equipment.getCloak(), equipment.getBelt(), equipment.getGloves())
                .anyMatch(item -> new SkyBlockItem(item).getMaterial() != Material.AIR);
        return !wearsEquipment && player.getHelmet().isAir() && player.getChestplate().isAir()
                && player.getLeggings().isAir() && player.getBoots().isAir()
                && player.getItemInOffHand().isAir();
    }

    public static void start(SkyBlockPlayer player, DojoTest test) {
        if (player.isInChallenge()) return;
        player.setInChallenge(true);

        DojoArena arena = DojoArena.acquire(player.getInstance());
        DojoSession session = create(test, player, arena);
        arena.load().thenRun(session::build)
                .thenCompose(_ -> player.teleport(session.getSpawn()))
                .whenComplete((_, error) -> {
                    if (error != null || !player.isOnline()) {
                        if (error != null) Logger.error(error, "Failed to start dojo test {}", test);
                        player.setInChallenge(false);
                        arena.release();
                        return;
                    }
                    synchronized (session) {
                        session.begin();
                    }
                    SESSIONS.put(player.getUuid(), session);
                    player.sendMessage("                <l>Test of {}</l> <e>OBJECTIVES", test.getDisplayName());
                    test.getDescription().forEach(line -> player.sendMessage("<7>{}", line));
                });
    }

    private static DojoSession create(DojoTest test, SkyBlockPlayer player, DojoArena arena) {
        return switch (test) {
            case FORCE -> new ForceSession(player, arena);
            case STAMINA -> new StaminaSession(player, arena);
            case MASTERY -> new MasterySession(player, arena);
            case DISCIPLINE -> new DisciplineSession(player, arena);
            case SWIFTNESS -> new SwiftnessSession(player, arena);
            case CONTROL -> new ControlSession(player, arena);
            case TENACITY -> new TenacitySession(player, arena);
        };
    }

    private static void tick() {
        for (DojoSession session : SESSIONS.values()) {
            try {
                synchronized (session) {
                    session.tick();
                }
                if (session.isFinished()) complete(session);
            } catch (Exception exception) {
                Logger.error(exception, "Dojo test {} failed", session.getTest());
                cancel(session.getPlayer());
            }
        }
    }

    private static void complete(DojoSession session) {
        if (!close(session)) return;
        SkyBlockPlayer player = session.getPlayer();
        DojoTest test = session.getTest();
        int points = session.getPoints();
        DojoRank rank = DojoRank.of(points);

        CrimsonIsleData data = CrimsonIsleService.getData(player);
        boolean newBest = data.recordDojoScore(test, points);
        if (newBest) CrimsonIsleService.save(player, data);

        player.sendMessage(rank == DojoRank.F
                ? "                <c><l>CHALLENGE FAILED"
                : "                <a><l>CHALLENGE COMPLETED");
        player.sendMessage("<7>Your Rank: " + rank.getColor() + "{} <8>({:,})", rank.name(), points);
        if (newBest) player.sendMessage("<6><l>NEW PERSONAL BEST!");
        player.sendMessage("<e>[NPC] <6>Master Tao<f>: {}", rank.getComment());
        CrimsonIsleService.onDojoCompleted(player, test, points);
    }

    public static void cancel(SkyBlockPlayer player) {
        DojoSession session = SESSIONS.get(player.getUuid());
        if (session == null || !close(session)) return;
        player.sendMessage("                <c><l>CHALLENGE FAILED");
    }

    /** Clears the arena items before the inventory is saved, without moving the leaving player. */
    public static void handleDisconnect(SkyBlockPlayer player) {
        DojoSession session = SESSIONS.remove(player.getUuid());
        if (session != null) cleanUp(session);
    }

    private static boolean close(DojoSession session) {
        SkyBlockPlayer player = session.getPlayer();
        if (!SESSIONS.remove(player.getUuid(), session)) return false;
        cleanUp(session);
        player.teleport(DOJO_ENTRANCE);
        return true;
    }

    private static void cleanUp(DojoSession session) {
        SkyBlockPlayer player = session.getPlayer();
        synchronized (session) {
            session.finish();
            session.removeEntities();
        }
        for (int slot = 0; slot < player.getInventory().getSize(); slot++) {
            if (DojoSession.isChallengeItem(player.getInventory().getItemStack(slot))) {
                player.getInventory().setItemStack(slot, ItemStack.AIR);
            }
        }
        player.setInChallenge(false);
        ActionPlayerChangeHypixelMenuDisplay.setMainMenu(player);
        session.getArena().release();
    }

    private static boolean appendSidebar(SkyBlockPlayer player, TextBody.Section section) {
        DojoSession session = SESSIONS.get(player.getUuid());
        if (session == null) return false;
        section.line(" ");
        section.line("Challenge: <6>{}", session.getTest().getDisplayName());
        String difficulty = session.getDifficulty();
        if (difficulty != null) section.line("Difficulty: <a>{}", difficulty);
        if (session.isShowingGain()) {
            section.line("Points: <a>{} <7>(" + (session.getLastGain() > 0 ? "<a>+" : "<c>-") + "{}<7>)",
                    session.getPoints(), Math.abs(session.getLastGain()));
        } else {
            section.line("Points: <a>{}", session.getPoints());
        }
        section.line("Time: <a>{}s", session.getSecondsLeft());
        return true;
    }
}
