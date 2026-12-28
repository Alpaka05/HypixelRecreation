package net.swofty.type.crimsonisle.faction;

import lombok.Getter;
import net.minestom.server.MinecraftServer;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.timer.TaskSchedule;
import net.swofty.type.skyblockgeneric.SkyBlockGenericLoader;
import net.swofty.type.skyblockgeneric.crimson.CrimsonFaction;
import net.swofty.type.skyblockgeneric.crimson.CrimsonIsleService;
import net.swofty.type.skyblockgeneric.crimson.FactionQuest;
import net.swofty.type.skyblockgeneric.crimson.FactionQuestRank;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Getter
public class RescueMission {
    public static final Pos BASTION_AGENT = new Pos(-624.5, 120, -961.5);
    public static final Pos CATHEDRAL_AGENT = new Pos(-15, 93, -845);
    public static final List<Pos> CATHEDRAL_GUARDS = List.of(
            new Pos(-94.5, 130, -912), new Pos(-91.5, 130, -911.5), new Pos(-44.5, 114, -877.5),
            new Pos(-37.5, 114, -879.5), new Pos(-30.5, 114, -878.5), new Pos(-8.5, 114, -896.5),
            new Pos(2.5, 114, -929.5), new Pos(-12.5, 114, -931.5), new Pos(-70.5, 114, -949.5),
            new Pos(-67.5, 114, -894.5));
    public static final List<Pos> BASTION_GUARDS = List.of(
            new Pos(-676.5, 126, -985.5), new Pos(-652.5, 124, -1053.5));

    private static final Map<FactionQuestRank, Pos> CATHEDRAL_HOSTAGES = Map.of(
            FactionQuestRank.D, new Pos(-6.5, 156, -881.5),
            FactionQuestRank.C, new Pos(-29.5, 137, -887.5),
            FactionQuestRank.B, new Pos(-37.5, 122, -1020.5),
            FactionQuestRank.A, new Pos(16.5, 148, -929.5),
            FactionQuestRank.S, new Pos(-15.5, 123, -885.5));
    private static final Map<FactionQuestRank, Pos> BASTION_HOSTAGES = Map.of(
            FactionQuestRank.D, new Pos(-684.5, 124, -1048.5),
            FactionQuestRank.C, new Pos(-727.5, 123, -997.5),
            FactionQuestRank.B, new Pos(-637.5, 160, -1053.5),
            FactionQuestRank.A, new Pos(-664.5, 124, -979.5),
            FactionQuestRank.S, new Pos(-637.5, 160, -1053.5));

    private static final long TIME_LIMIT_MILLIS = 10 * 60 * 1_000;
    private static final double AREA_RADIUS = 220;
    private static final double SPRINTING_HEARING_RANGE = 8;
    private static final double WALKING_HEARING_RANGE = 5;
    private static final double SNEAKING_HEARING_RANGE = 2;
    private static final double GUARD_VERTICAL_RANGE = 3;

    private static final Map<UUID, RescueMission> MISSIONS = new ConcurrentHashMap<>();

    private final CrimsonFaction faction;
    private final FactionQuestRank rank;
    private volatile long startedAt;

    private RescueMission(FactionQuest quest) {
        this.faction = quest.getFaction();
        this.rank = quest.getRank();
    }

    public static void initialize() {
        MinecraftServer.getSchedulerManager().buildTask(RescueMission::tick)
                .repeat(TaskSchedule.tick(5))
                .schedule();
    }

    public static @Nullable RescueMission of(SkyBlockPlayer player) {
        return MISSIONS.get(player.getUuid());
    }

    public static void brief(SkyBlockPlayer player, FactionQuest quest) {
        MISSIONS.put(player.getUuid(), new RescueMission(quest));
    }

    public static void abandon(SkyBlockPlayer player) {
        MISSIONS.remove(player.getUuid());
    }

    public void begin() {
        startedAt = System.currentTimeMillis();
    }

    public boolean isActive() {
        return startedAt > 0;
    }

    public Pos getAgentPosition() {
        return faction == CrimsonFaction.BARBARIAN ? CATHEDRAL_AGENT : BASTION_AGENT;
    }

    public Pos getHostagePosition() {
        return (faction == CrimsonFaction.BARBARIAN ? CATHEDRAL_HOSTAGES : BASTION_HOSTAGES).get(rank);
    }

    public List<Pos> getGuards() {
        return faction == CrimsonFaction.BARBARIAN ? CATHEDRAL_GUARDS : BASTION_GUARDS;
    }

    public static void rescue(SkyBlockPlayer player) {
        RescueMission mission = of(player);
        if (mission == null || !mission.isActive()) return;
        abandon(player);
        CrimsonIsleService.onHostageRescued(player);
    }

    private static void tick() {
        long now = System.currentTimeMillis();
        MISSIONS.forEach((uuid, mission) -> {
            SkyBlockPlayer player = SkyBlockGenericLoader.getFromUUID(uuid);
            if (player == null) {
                MISSIONS.remove(uuid);
                return;
            }
            if (mission.isActive()) mission.tick(player, now);
        });
    }

    private void tick(SkyBlockPlayer player, long now) {
        if (now - startedAt > TIME_LIMIT_MILLIS) {
            abandon(player);
            player.sendMessage("<c>You took too long and the agents found someone else.");
            return;
        }
        if (player.getPosition().distance(getAgentPosition()) > AREA_RADIUS) {
            abandon(player);
            player.sendMessage("<c>You left the area and failed your rescue mission.");
            return;
        }
        double range = hearingRange(player.isSneaking(), player.isSprinting());
        if (getGuards().stream().anyMatch(guard -> isNoticed(guard, player.getPosition(), range))) {
            player.teleport(getAgentPosition());
            player.sendMessage("<c>The guards captured you and threw you out.");
        }
    }

    static double hearingRange(boolean sneaking, boolean sprinting) {
        if (sneaking) return SNEAKING_HEARING_RANGE;
        return sprinting ? SPRINTING_HEARING_RANGE : WALKING_HEARING_RANGE;
    }

    static boolean isNoticed(Pos guard, Pos player, double range) {
        return Math.abs(guard.y() - player.y()) <= GUARD_VERTICAL_RANGE && guard.distance(player) <= range;
    }
}
