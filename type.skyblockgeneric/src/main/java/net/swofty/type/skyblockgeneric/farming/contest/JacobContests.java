package net.swofty.type.skyblockgeneric.farming.contest;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.minestom.server.MinecraftServer;
import net.minestom.server.timer.TaskSchedule;
import net.swofty.commons.ServiceType;
import net.swofty.commons.StringUtility;
import net.swofty.commons.protocol.objects.jacobscontest.GetJacobContestResultProtocol;
import net.swofty.commons.protocol.objects.jacobscontest.GetJacobContestResultProtocol.GetResultMessage;
import net.swofty.commons.protocol.objects.jacobscontest.GetJacobContestResultProtocol.GetResultResponse;
import net.swofty.commons.protocol.objects.jacobscontest.GetJacobContestScheduleProtocol;
import net.swofty.commons.protocol.objects.jacobscontest.GetJacobContestScheduleProtocol.ContestScheduleEntry;
import net.swofty.commons.protocol.objects.jacobscontest.GetJacobContestScheduleProtocol.GetJacobContestScheduleMessage;
import net.swofty.commons.protocol.objects.jacobscontest.GetJacobContestScheduleProtocol.GetJacobContestScheduleResponse;
import net.swofty.commons.protocol.objects.jacobscontest.SubmitJacobContestScoreProtocol;
import net.swofty.commons.protocol.objects.jacobscontest.SubmitJacobContestScoreProtocol.SubmitScoreMessage;
import net.swofty.commons.protocol.objects.jacobscontest.SubmitJacobContestScoreProtocol.SubmitScoreResponse;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.proxyapi.ProxyService;
import net.swofty.type.skyblockgeneric.SkyBlockGenericLoader;
import net.swofty.type.skyblockgeneric.calendar.SkyBlockCalendar;
import net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointGardenPersonal;
import net.swofty.type.skyblockgeneric.elections.ElectionManager;
import net.swofty.type.skyblockgeneric.elections.SkyBlockMayor;
import net.swofty.type.skyblockgeneric.enchantment.SkyBlockEnchantment;
import net.swofty.type.skyblockgeneric.farming.FarmingCrop;
import net.swofty.type.skyblockgeneric.garden.GardenData.ContestParticipation;
import net.swofty.type.skyblockgeneric.garden.GardenData.GardenPersonalData;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.skill.SkillCategories;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.Nullable;
import org.tinylog.Logger;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;

/**
 * Jacob's Farming Contests, one every three SkyBlock days. What a player collects is kept in the profile; the contest
 * service compares everyone, and the bracket it answers with waits at Jacob until the rewards are claimed.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class JacobContests {
    public static final long INTERVAL = 3L * SkyBlockCalendar.DAY;
    public static final int MINIMUM_COLLECTION = 100;
    public static final int REQUIRED_FARMING_LEVEL = 10;
    private static final long CONTESTS_PER_YEAR = SkyBlockCalendar.YEAR / INTERVAL;
    private static final int UPCOMING_CONTESTS = 4;
    private static final int CONSOLATION_TICKETS = 1;
    private static final int SECONDS_BETWEEN_SUBMISSIONS = 15;
    private static final TaskSchedule RESULT_DELAY = TaskSchedule.seconds(10);
    private static final String JACOB = "<e>[NPC] Jacob<f>: ";
    private static final ProxyService SERVICE = new ProxyService(ServiceType.JACOBS_CONTEST);

    private static volatile List<Contest> schedule = List.of();
    private static long runningContest = -1;
    private static int seconds;

    public record Contest(long number, List<FarmingCrop> crops) {
        public long start() {
            return number * INTERVAL;
        }

        public boolean isRunning() {
            return isContestRunning(SkyBlockCalendar.getElapsed()) && contestAt(SkyBlockCalendar.getElapsed()) == number;
        }
    }

    public static void start() {
        MinecraftServer.getSchedulerManager().buildTask(JacobContests::tick).repeat(TaskSchedule.seconds(1)).schedule();
    }

    private static void tick() {
        seconds++;
        long elapsed = SkyBlockCalendar.getElapsed();
        long contest = contestAt(elapsed);
        boolean known = !schedule.isEmpty() && schedule.getFirst().number() == contest;
        if (!known && seconds % 5 == 0) refreshSchedule(elapsed);

        long running = isContestRunning(elapsed) ? contest : -1;
        boolean ended = runningContest != -1 && running != runningContest;
        if (ended || running != -1 && seconds % SECONDS_BETWEEN_SUBMISSIONS == 0) {
            SkyBlockGenericLoader.getLoadedPlayers().forEach(player -> submit(player, ended ? runningContest : running));
        }
        if (ended) {
            MinecraftServer.getSchedulerManager().buildTask(() ->
                    SkyBlockGenericLoader.getLoadedPlayers().forEach(JacobContests::settle)).delay(RESULT_DELAY).schedule();
        }
        runningContest = running;
    }

    private static void refreshSchedule(long elapsed) {
        SERVICE.isOnline().thenAccept(online -> {
            if (!online) return;
            SERVICE.<GetJacobContestScheduleMessage, GetJacobContestScheduleResponse>handleRequest(
                            new GetJacobContestScheduleProtocol(), new GetJacobContestScheduleMessage(elapsed - elapsed % INTERVAL, UPCOMING_CONTESTS))
                    .thenAccept(response -> schedule = schedule(response))
                    .exceptionally(JacobContests::logUnavailable);
        });
    }

    static List<Contest> schedule(GetJacobContestScheduleResponse response) {
        List<Contest> contests = new ArrayList<>();
        int year = response.year();
        int previousIndex = -1;
        for (ContestScheduleEntry entry : response.entries()) {
            if (entry.index() < previousIndex) year++;
            previousIndex = entry.index();
            contests.add(new Contest((year - 1) * CONTESTS_PER_YEAR + entry.index(),
                    entry.crops().stream().map(FarmingCrop::byId).filter(Objects::nonNull).toList()));
        }
        return List.copyOf(contests);
    }

    /** The running contest, if there is one, and the ones after it. Empty while the contest service cannot be reached. */
    public static List<Contest> upcoming() {
        long elapsed = SkyBlockCalendar.getElapsed();
        return schedule.stream().filter(contest -> contest.start() + SkyBlockCalendar.DAY > elapsed).toList();
    }

    public static List<FarmingCrop> cropsAt(long elapsed) {
        return isContestRunning(elapsed) ? cropsOf(contestAt(elapsed)) : List.of();
    }

    private static List<FarmingCrop> cropsOf(long contest) {
        return schedule.stream().filter(entry -> entry.number() == contest).map(Contest::crops).findFirst().orElse(List.of());
    }

    static long contestAt(long elapsed) {
        return elapsed / INTERVAL;
    }

    static boolean isContestRunning(long elapsed) {
        return elapsed % INTERVAL < SkyBlockCalendar.DAY;
    }

    public static boolean mayParticipate(SkyBlockPlayer player) {
        return personal(player).getSpokenNpcFlags().contains("jacob")
                && player.getSkills().getCurrentLevel(SkillCategories.FARMING) >= REQUIRED_FARMING_LEVEL;
    }

    public static void onHarvest(SkyBlockPlayer player, List<SkyBlockItem> drops) {
        long elapsed = SkyBlockCalendar.getElapsed();
        List<FarmingCrop> crops = cropsAt(elapsed);
        if (crops.isEmpty() || !mayParticipate(player)) return;
        for (SkyBlockItem drop : drops) {
            FarmingCrop crop = FarmingCrop.of(drop.getAttributeHandler().getPotentialType());
            if (crop == null || !crops.contains(crop)) continue;
            personal(player).getFarmingContests().computeIfAbsent(contestAt(elapsed), _ -> new ContestParticipation())
                    .getCollected().merge(crop.name(), (long) drop.getAmount(), Long::sum);
        }
    }

    /** Everyone competes in the crop they collected the most of. */
    static @Nullable FarmingCrop bestCrop(ContestParticipation participation) {
        return participation.getCollected().entrySet().stream()
                .filter(entry -> entry.getValue() >= MINIMUM_COLLECTION && FarmingCrop.byId(entry.getKey()) != null)
                .max(Map.Entry.comparingByValue())
                .map(entry -> FarmingCrop.byId(entry.getKey())).orElse(null);
    }

    public static void submitRunning(SkyBlockPlayer player) {
        long elapsed = SkyBlockCalendar.getElapsed();
        if (isContestRunning(elapsed)) submit(player, contestAt(elapsed));
    }

    private static CompletableFuture<Boolean> submit(SkyBlockPlayer player, long contest) {
        if (player.getSkyblockDataHandler() == null) return CompletableFuture.completedFuture(false);
        ContestParticipation participation = personal(player).getFarmingContests().get(contest);
        FarmingCrop crop = participation == null ? null : bestCrop(participation);
        if (crop == null) return CompletableFuture.completedFuture(false);
        return SERVICE.<SubmitScoreMessage, SubmitScoreResponse>handleRequest(new SubmitJacobContestScoreProtocol(),
                        new SubmitScoreMessage(contest, player.getSkyblockDataHandler().getCurrentProfileId(), crop.name(),
                                participation.getCollected().get(crop.name()), ElectionManager.isPerkActive(SkyBlockMayor.Perk.GOATED)))
                .thenApply(SubmitScoreResponse::success)
                .exceptionally(throwable -> {
                    logUnavailable(throwable);
                    return false;
                });
    }

    /** Asks for the results of every contest that is over. Contests without enough crops are forgotten. */
    public static void settle(SkyBlockPlayer player) {
        if (player.getSkyblockDataHandler() == null) return;
        long elapsed = SkyBlockCalendar.getElapsed();
        long running = isContestRunning(elapsed) ? contestAt(elapsed) : -1;
        Map<Long, ContestParticipation> contests = personal(player).getFarmingContests();
        contests.entrySet().removeIf(entry -> entry.getKey() != running && !entry.getValue().isSettled() && bestCrop(entry.getValue()) == null);
        for (Map.Entry<Long, ContestParticipation> entry : List.copyOf(contests.entrySet())) {
            if (entry.getKey() == running || entry.getValue().isSettled()) continue;
            FarmingCrop crop = bestCrop(entry.getValue());
            submit(player, entry.getKey()).thenCompose(submitted -> {
                if (!submitted) return CompletableFuture.completedFuture(new GetResultResponse(false, 0, 0, ""));
                return SERVICE.<GetResultMessage, GetResultResponse>handleRequest(new GetJacobContestResultProtocol(), new GetResultMessage(
                        entry.getKey(), player.getSkyblockDataHandler().getCurrentProfileId(), crop.name()));
            }).thenAccept(result -> {
                if (result.success()) player.scheduleNextTick(_ -> applyResult(player, entry.getValue(), crop, result));
            }).exceptionally(JacobContests::logUnavailable);
        }
    }

    static void applyResult(SkyBlockPlayer player, ContestParticipation participation, FarmingCrop crop, GetResultResponse result) {
        if (participation.isSettled()) return;
        GardenPersonalData personal = personal(player);
        long collected = participation.getCollected().get(crop.name());
        participation.setCrop(crop.name());
        participation.setBracket(result.bracket());
        participation.setPosition(result.position());
        participation.setParticipants(result.participants());
        participation.setSettled(true);

        ContestBracket reached = ContestBracket.byId(result.bracket());
        ContestBracket best = bestBracket(player, crop.name());
        if (reached != null && (best == null || reached.compareTo(best) > 0)) {
            personal.getContestBrackets().put(crop.name(), reached.name());
        }

        long previousBest = personal.getContestPersonalBests().getOrDefault(crop.name(), 0L);
        boolean personalBest = collected > previousBest;
        player.sendMessage(JACOB + "You collected <e>{} <f>items!{}", StringUtility.commaify(collected), personalBest ? " PERSONAL BEST!" : "");
        if (personalBest) {
            personal.getContestPersonalBests().put(crop.name(), collected);
            if (previousBest > 0) {
                player.sendMessage(JACOB + "Your previous Personal Best was <e>{}<f>.", StringUtility.commaify(previousBest));
            }
            if (personal.isPersonalBestsPerk()) {
                player.sendMessage(JACOB + "Your <6>Personal Bests <f>perk is now granting you <6>+{} {} Fortune<f>!",
                        StringUtility.decimalify(FarmingUpgrades.personalBestFortune(crop, collected), 2), crop.getDisplayName());
            }
        }
        player.sendMessage(JACOB + "Come see me to claim your rewards!");
    }

    public static @Nullable ContestBracket bestBracket(SkyBlockPlayer player, String cropId) {
        return ContestBracket.byId(personal(player).getContestBrackets().get(cropId));
    }

    public static boolean hasReached(SkyBlockPlayer player, String cropId, ContestBracket bracket) {
        ContestBracket best = bestBracket(player, cropId);
        return best != null && best.compareTo(bracket) >= 0;
    }

    public static List<Map.Entry<Long, ContestParticipation>> claimable(SkyBlockPlayer player) {
        return personal(player).getFarmingContests().entrySet().stream()
                .filter(entry -> entry.getValue().isSettled()).sorted(Map.Entry.comparingByKey()).toList();
    }

    public static boolean claim(SkyBlockPlayer player) {
        List<Map.Entry<Long, ContestParticipation>> contests = claimable(player);
        if (contests.isEmpty()) return false;

        int tickets = 0;
        int carnivalTickets = 0;
        int bits = 0;
        Map<ContestBracket.Medal, Integer> medals = new EnumMap<>(ContestBracket.Medal.class);
        Map<FarmingCrop, Integer> books = new EnumMap<>(FarmingCrop.class);
        player.sendMessage("  <6><l>FARMING CONTEST REWARDS CLAIMED");
        for (Map.Entry<Long, ContestParticipation> entry : contests) {
            personal(player).getFarmingContests().remove(entry.getKey());
            FarmingCrop crop = FarmingCrop.byId(entry.getValue().getCrop());
            ContestBracket bracket = ContestBracket.byId(entry.getValue().getBracket());
            player.sendMessage("   <7>» <e>{} Contest <7>on {}", crop.getDisplayName(), date(entry.getKey()));
            if (bracket == null) {
                tickets += CONSOLATION_TICKETS;
                continue;
            }
            tickets += bracket.getTickets();
            carnivalTickets += bracket.getCarnivalTickets();
            bits += bracket.getBits();
            bracket.getMedals().forEach((medal, amount) -> medals.merge(medal, amount, Integer::sum));
            books.merge(crop, 1, Integer::sum);
        }

        player.sendMessage("");
        player.sendMessage("  <a><l>REWARDS");
        player.addAndUpdateItem(ItemType.JACOBS_TICKET, tickets);
        player.sendMessage("    <a>Jacob's Ticket <8>x{}", tickets);
        if (carnivalTickets > 0) {
            player.addAndUpdateItem(ItemType.CARNIVAL_TICKET, carnivalTickets);
            player.sendMessage("    <a>Carnival Ticket <8>x{}", carnivalTickets);
        }
        books.forEach((crop, amount) -> {
            for (int i = 0; i < amount; i++) player.addAndUpdateItem(turboBook(crop));
            player.sendMessage("    <8>{}x <9>{} I Book", amount, crop.getTurboEnchantment().getName());
        });
        medals.forEach((medal, amount) -> {
            personal(player).getMedals().merge(medal.name(), amount, Integer::sum);
            player.sendMessage("    <8>+{} {}", amount, medal.name().toLowerCase() + (amount == 1 ? " medal" : " medals"));
        });
        if (bits > 0) {
            player.addBits(bits);
            player.sendMessage("    <8>+<b>{} Bits", StringUtility.commaify(bits));
        }
        player.playSuccessSound();
        return true;
    }

    private static SkyBlockItem turboBook(FarmingCrop crop) {
        SkyBlockItem book = new SkyBlockItem(ItemType.ENCHANTED_BOOK);
        book.getAttributeHandler().addEnchantment(new SkyBlockEnchantment(crop.getTurboEnchantment(), 1));
        return book;
    }

    public static String date(long contest) {
        long start = contest * INTERVAL;
        return SkyBlockCalendar.getMonthName(SkyBlockCalendar.getMonth(start)) + " "
                + StringUtility.ntify((int) (start / SkyBlockCalendar.DAY % 31) + 1) + ", Year " + (start / SkyBlockCalendar.YEAR + 1);
    }

    public static GardenPersonalData personal(SkyBlockPlayer player) {
        return player.getSkyblockDataHandler().get(SkyBlockDataHandler.Data.GARDEN_PERSONAL, DatapointGardenPersonal.class).getValue();
    }

    private static <T> @Nullable T logUnavailable(Throwable throwable) {
        Logger.debug("The farming contest service is unavailable: {}", throwable.getMessage());
        return null;
    }
}
