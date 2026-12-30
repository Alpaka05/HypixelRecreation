package net.swofty.type.skyblockgeneric.slayer;

import net.swofty.type.skyblockgeneric.autopet.Autopet;
import net.swofty.type.skyblockgeneric.autopet.AutopetOptions;
import net.swofty.type.skyblockgeneric.autopet.AutopetTrigger;
import net.swofty.type.skyblockgeneric.community.BoosterCookies;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import net.minestom.server.MinecraftServer;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.instance.Instance;
import net.minestom.server.timer.TaskSchedule;
import net.swofty.commons.text.Text;
import net.swofty.commons.text.TextBody;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.generic.HypixelConst;
import net.swofty.type.generic.user.categories.Rank;
import net.swofty.type.generic.utility.ScheduleUtility;
import net.swofty.type.skyblockgeneric.community.project.CityProject;
import net.swofty.type.skyblockgeneric.community.project.CityProjects;
import net.swofty.type.skyblockgeneric.hunting.AttributeEffectService;
import net.swofty.type.skyblockgeneric.SkyBlockGenericLoader;
import net.swofty.type.skyblockgeneric.bank.PersonalBankService;
import net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointSlayer;
import net.swofty.type.skyblockgeneric.elections.ElectionManager;
import net.swofty.type.skyblockgeneric.elections.SkyBlockMayor;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.slayer.SlayerBossMob;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.slayer.SlayerBossProfile;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.slayer.SlayerMiniBossMob;
import net.swofty.type.skyblockgeneric.item.handlers.reforge.ReforgeBonuses;
import net.swofty.type.skyblockgeneric.rngmeter.RNGMeterService;
import net.swofty.type.skyblockgeneric.skill.SkillCategories;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.Nullable;

/**
 * The slayer quest flow: start, grind, boss, and how it ends.
 *
 * <p>Everything a player reads here is written the way Hypixel writes it, because client mods
 * (SkyHanni, Skyblocker, AlpakaAddons) recognise slayers by these exact sidebar and chat lines:
 * <ul>
 *   <li>sidebar: {@code Slayer Quest}, {@code Inferno Demonlord I}, {@code (1.2k/4.8k) Combat XP},
 *       {@code Slay the boss!}, {@code Boss slain!}</li>
 *   <li>chat: {@code SLAYER QUEST STARTED!}, {@code » Slay 2,400 Combat XP worth of Blazes.},
 *       {@code NICE! SLAYER BOSS SLAIN!}, {@code » Talk to Maddox to claim your Blaze Slayer XP!},
 *       {@code SLAYER QUEST COMPLETE!}, {@code SLAYER QUEST FAILED!}</li>
 * </ul>
 * Grinding progress goes to the sidebar only; Hypixel sends no chat line per kill.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class SlayerService {
    /** Grace after joining before a quest whose boss is not on this server counts as lost. */
    private static final long JOIN_GRACE_MS = 5_000L;
    /** Quest progress needed since the last mini-boss before another one can come. */
    private static final double MINI_BOSS_PROGRESS = 0.19D;
    private static final double MINI_BOSS_CHANCE = 0.20D;
    /** Wolf Slayer LVL 8. */
    private static final double RAISED_MINI_BOSS_CHANCE = 0.30D;
    private static final long MINI_BOSS_COOLDOWN_MS = 1_000L;

    /** Bosses alive on this server, by owner. */
    private static final Map<UUID, ActiveBoss> ACTIVE_BOSSES = new ConcurrentHashMap<>();
    private static final Map<UUID, Long> LAST_MINI_BOSS = new ConcurrentHashMap<>();
    private static final Map<UUID, Long> SEEN_SINCE = new ConcurrentHashMap<>();

    private static final double SLAYENT_CHANCE = 0.25;
    private static final double SLAYENT_PROGRESS = 0.99;

    private static boolean started;

    public static synchronized void start() {
        if (started) {
            return;
        }
        started = true;
        MinecraftServer.getSchedulerManager().submitTask(() -> {
            ScheduleUtility.runIsolated("slayer quests", SlayerService::tick);
            return TaskSchedule.tick(10);
        });
    }

    public static StartResult startQuest(SkyBlockPlayer player, SlayerType type, SlayerTier tier) {
        synchronized (player) {
            DatapointSlayer.SlayerData data = player.getSlayerData();
            if (data.getActiveQuest() != null) {
                return StartResult.alreadyActive(data.getActiveQuest());
            }

            SlayerDefinition definition = SlayerRegistry.get(type);
            if (definition == null || !definition.enabled()) {
                return StartResult.unavailable(type);
            }

            SlayerTierDefinition tierDefinition = definition.tiers().get(tier);
            if (tierDefinition == null) {
                return StartResult.missingTier(type, tier);
            }

            String missing = missingRequirement(player, definition, tier);
            if (missing != null) {
                return StartResult.locked(missing);
            }

            int cost = questCost(player, tierDefinition);
            if (player.getCoins() < cost) {
                return StartResult.notEnoughCoins(cost);
            }
            player.removeCoins(cost);

            SlayerQuest quest = SlayerQuest.start(type, tier);
            if (quickBoss(type, tier).equals(data.getQuickBoss())) {
                int required = tierDefinition.requiredCombatXp();
                quest = quest.addCombatXp((int) (required * SLAYENT_PROGRESS), required).markMiniBossSpawned();
                data.setQuickBoss(null);
            }
            data.setActiveQuest(quest);
            save(player, data);

            player.sendMessage("  <5><l>SLAYER QUEST STARTED!");
            player.sendMessage("   <5><l>»</l> <7>Slay <c>{} Combat XP <7>worth of {}<7>.",
                SlayerFormat.commas(tierDefinition.requiredCombatXp()), type.pluralMobName());
            player.playSound(Sound.sound(Key.key("entity.wither.spawn"), Sound.Source.PLAYER, 0.5f, 1.5f));
            Autopet.fire(player, AutopetTrigger.START_SLAYER);
            return StartResult.started(quest);
        }
    }

    public static int questCost(SkyBlockPlayer player, SlayerTierDefinition tier) {
        int cost = SlayerRewards.questCost(player.getSlayerData(), tier,
            ElectionManager.isPerkActive(SkyBlockMayor.Perk.SLASHED_PRICING));
        return (int) Math.round(cost * (1 - AttributeEffectService.value(player, "L54") / 100)
            * CityProjects.getPriceMultiplier(player, CityProject.Shop.MADDOX, System.currentTimeMillis()));
    }

    /** What the player still needs for this boss and tier, or null. */
    public static @Nullable String missingRequirement(SkyBlockPlayer player, SlayerDefinition definition, SlayerTier tier) {
        // Staff skip the unlock chain so a single slayer can be tested on a fresh profile.
        if (player.getRank().isEqualOrHigherThan(Rank.STAFF)) {
            return null;
        }
        return SlayerRewards.missingRequirement(player.getSlayerData(),
            player.getSkills().getCurrentLevel(SkillCategories.COMBAT), definition, tier);
    }

    /** Someone else's boss or mini-boss can only be hurt by players who could start that quest themselves. */
    public static boolean canFight(SkyBlockPlayer attacker, UUID owner, SlayerType type, SlayerTier tier) {
        SlayerDefinition definition = SlayerRegistry.get(type);
        return attacker.getUuid().equals(owner) || definition == null
            || missingRequirement(attacker, definition, tier) == null;
    }

    /** Starts the same quest again; what the purse is short of comes from the bank. */
    private static void restartQuest(SkyBlockPlayer player, SlayerType type, SlayerTier tier) {
        SlayerTierDefinition definition = SlayerRegistry.get(type).tiers().get(tier);
        double missing = questCost(player, definition) - player.getCoins();
        if (missing <= 0) {
            startOrExplain(player, type, tier);
            return;
        }
        // A co-op bank is locked across servers, which must not hold up the tick a boss dies in.
        Thread.startVirtualThread(() -> {
            if (PersonalBankService.withdraw(player, missing)) {
                player.addCoins(missing);
                player.sendMessage("<7>Took <6>{} coins <7>from your bank for auto-slayer...",
                    SlayerFormat.sidebar(Math.round(missing)));
            }
            startOrExplain(player, type, tier);
        });
    }

    private static void startOrExplain(SkyBlockPlayer player, SlayerType type, SlayerTier tier) {
        StartResult result = startQuest(player, type, tier);
        if (!result.success()) {
            player.sendMessage("<c>{}", result.message());
        }
    }

    public static void cancelQuest(SkyBlockPlayer player) {
        synchronized (player) {
            DatapointSlayer.SlayerData data = player.getSlayerData();
            SlayerQuest quest = data.getActiveQuest();
            if (quest == null) {
                player.sendMessage("<c>You do not have an active Slayer quest.");
                return;
            }
            if (quest.slain()) {
                sendClaimReminder(player, quest);
                return;
            }
            despawnBoss(player.getUuid());
            data.setActiveQuest(null);
            save(player, data);
            player.sendMessage("<c>Your Slayer Quest has been cancelled!");
        }
    }

    public static void setAutoSlayer(SkyBlockPlayer player, boolean enabled) {
        DatapointSlayer.SlayerData data = player.getSlayerData();
        data.setAutoSlayer(enabled);
        save(player, data);
    }

    public static void handleMobKill(SkyBlockPlayer player, SkyBlockMob mob) {
        if (mob == null || mob instanceof SlayerBossMob || HypixelConst.isIslandServer()
            || ReforgeBonuses.blocksSlayerProgress(player)) {
            return;
        }
        synchronized (player) {
            DatapointSlayer.SlayerData data = player.getSlayerData();
            SlayerQuest quest = data.getActiveQuest();
            if (quest == null || quest.bossSpawned()) {
                return;
            }

            SlayerDefinition definition = SlayerRegistry.get(quest.type());
            SlayerTierDefinition tierDefinition = definition == null ? null : definition.tiers().get(quest.tier());
            if (tierDefinition == null) {
                return;
            }
            boolean counts = mob instanceof SlayerMiniBossMob miniBoss
                ? miniBoss.kind().slayer() == quest.type()
                : definition.accepts(mob);
            int gainedXp = questXp(mob.getOtherLoot().getSkillXPAmount(), tierDefinition);
            if (!counts || gainedXp <= 0) {
                return;
            }

            SlayerQuest progressedQuest = quest.addCombatXp(gainedXp, tierDefinition.requiredCombatXp());
            if (progressedQuest.combatXp() >= tierDefinition.requiredCombatXp()) {
                SlayerBossMob boss = spawnBoss(player, definition, tierDefinition, mob.getPosition());
                if (boss != null) {
                    progressedQuest = progressedQuest.markBossSpawned(boss.getUuid());
                }
            } else if (trySpawnMiniBoss(player, data, progressedQuest, tierDefinition, mob.getPosition())) {
                progressedQuest = progressedQuest.markMiniBossSpawned();
            }

            data.setActiveQuest(progressedQuest);
            save(player, data);
        }
    }

    /** One kill never fills more than 75 % of a quest (Hypixel, patch 0.20.9). */
    static int questXp(long mobXp, SlayerTierDefinition tier) {
        return (int) Math.min(mobXp, tier.requiredCombatXp() * 0.75D);
    }

    static boolean miniBossDue(SlayerQuest quest, int requiredCombatXp) {
        return quest.tier().number() >= 3
            && quest.combatXp() - quest.miniBossXp() >= requiredCombatXp * MINI_BOSS_PROGRESS;
    }

    private static boolean trySpawnMiniBoss(SkyBlockPlayer player, DatapointSlayer.SlayerData data, SlayerQuest quest,
                                            SlayerTierDefinition tier, Pos at) {
        long now = System.currentTimeMillis();
        if (player.getInstance() == null || !miniBossDue(quest, tier.requiredCombatXp())
            || now - LAST_MINI_BOSS.getOrDefault(player.getUuid(), 0L) < MINI_BOSS_COOLDOWN_MS) {
            return false;
        }
        double chance = SlayerRewards.level(data, SlayerType.SVEN_PACKMASTER) >= 8
            ? RAISED_MINI_BOSS_CHANCE : MINI_BOSS_CHANCE;
        boolean strong = Math.random() < SlayerMiniBossMob.Kind.strongChance(quest.type(), quest.tier());
        SlayerMiniBossMob.Kind kind = SlayerMiniBossMob.Kind.of(quest.type(), quest.tier(), strong);
        if (kind == null || Math.random() >= chance) {
            return false;
        }
        LAST_MINI_BOSS.put(player.getUuid(), now);
        SlayerMiniBossMob.create(player.getUuid(), kind).setInstance(player.getInstance(), at);
        player.sendMessage("<c><l>SLAYER MINI-BOSS </l><c>{} <c>has spawned!", kind.displayName());
        player.playSound(Sound.sound(Key.key("entity.wither.ambient"), Sound.Source.HOSTILE, 1f, 1.2f));
        return true;
    }

    /** Called from {@link SkyBlockPlayer#kill()}: dying with a boss up fails the quest, as on Hypixel. */
    public static void handlePlayerDeath(SkyBlockPlayer player) {
        if (player.getSkyblockDataHandler() == null) {
            return;
        }
        SlayerQuest quest = player.getSlayerData().getActiveQuest();
        if (quest == null || !quest.fightingBoss()) {
            return;
        }
        failQuest(player, "You died! What a noob!");
    }

    /** The boss went where it may not go, e.g. into the Village. */
    public static void handleBossLost(UUID owner) {
        SkyBlockPlayer player = loadedPlayer(owner);
        if (player != null) {
            failQuest(player, "Your Slayer boss despawned!");
        } else {
            despawnBoss(owner);
        }
    }

    /** The owner left this server: their boss cannot follow them, so it goes. */
    public static void handleDisconnect(SkyBlockPlayer player) {
        despawnBoss(player.getUuid());
        LAST_MINI_BOSS.remove(player.getUuid());
        MaddoxPhone.hangUp(player.getUuid());
        SEEN_SINCE.remove(player.getUuid());
    }

    public static @Nullable SlayerBossMob activeBoss(UUID owner) {
        ActiveBoss active = ACTIVE_BOSSES.get(owner);
        return active == null ? null : active.boss();
    }

    /** Milliseconds the owner has left to kill their boss, or -1 without one. */
    public static long bossTimeLeft(UUID owner) {
        ActiveBoss active = ACTIVE_BOSSES.get(owner);
        if (active == null) {
            return -1;
        }
        return Math.max(0, active.deadline() - System.currentTimeMillis());
    }

    public static int slayerLevel(SkyBlockPlayer player, SlayerType type) {
        return SlayerRewards.level(player.getSlayerData(), type);
    }

    public static QuestStatus status(SkyBlockPlayer player) {
        SlayerQuest quest = player.getSlayerData().getActiveQuest();
        if (quest == null) {
            return QuestStatus.none();
        }

        SlayerDefinition definition = SlayerRegistry.get(quest.type());
        SlayerTierDefinition tier = definition == null ? null : definition.tiers().get(quest.tier());
        return new QuestStatus(quest, definition, tier);
    }

    /**
     * Adds the sidebar block in Hypixel's layout, and says whether there was one:
     * <pre>
     * Slayer Quest
     * Inferno Demonlord I
     * (1.2k/4.8k) Combat XP     or  Slay the boss!   or  Boss slain!
     * </pre>
     */
    public static boolean appendSidebar(SkyBlockPlayer player, TextBody.Section section) {
        QuestStatus status = status(player);
        if (!status.active() || status.tier() == null) {
            return false;
        }
        SlayerQuest quest = status.quest();
        SlayerType type = quest.type();
        SlayerTier tier = quest.tier();
        Text progress;
        if (quest.slain()) {
            progress = Text.of("<a>Boss slain!");
        } else if (quest.bossSpawned()) {
            progress = Text.of("<e>Slay the boss!");
        } else {
            progress = Text.of("<7>(<e>{}<7>/<c>{}<7>) Combat XP",
                SlayerFormat.sidebar(quest.combatXp()),
                SlayerFormat.sidebar(status.tier().requiredCombatXp()));
        }

        section.line(Text.literal(" "));
        section.line(Text.of("Slayer Quest"));
        section.line(Text.of("<c>{} " + tier.colourTag() + "{}", type.displayName(), tier.numeral()));
        section.line(progress);
        return true;
    }

    /** The boss died, by whoever's hand: its owner gets the credit. */
    public static void handleBossDeath(SlayerBossMob boss) {
        UUID owner = boss.getOwnerUuid();
        ACTIVE_BOSSES.computeIfPresent(owner, (_, active) -> active.boss() == boss ? null : active);
        SkyBlockPlayer player = loadedPlayer(owner);
        if (player == null) {
            return;
        }
        synchronized (player) {
            DatapointSlayer.SlayerData data = player.getSlayerData();
            SlayerQuest quest = data.getActiveQuest();
            if (quest == null || !quest.fightingBoss() || !boss.getUuid().equals(quest.bossUuid())) {
                return;
            }
            data.setActiveQuest(quest.markSlain());
            save(player, data);

            player.sendMessage("  <6><l>NICE! SLAYER BOSS SLAIN!");
            BoosterCookies.earn(player, quest.tier().bits());
            heal(player, quest.tier(), SlayerRewards.level(data, quest.type()));

            if (!data.isAutoSlayer() || SlayerRewards.bonusLevel(data) < SlayerRewards.AUTO_SLAYER_LEVEL) {
                sendClaimReminder(player, quest);
                return;
            }
            claim(player);
            restartQuest(player, quest.type(), quest.tier());
        }
    }

    /** Turns a slain boss into Slayer XP, levels and RNG Meter progress. */
    public static void claim(SkyBlockPlayer player) {
        synchronized (player) {
            DatapointSlayer.SlayerData data = player.getSlayerData();
            SlayerQuest quest = data.getActiveQuest();
            SlayerDefinition definition = quest == null ? null : SlayerRegistry.get(quest.type());
            SlayerTierDefinition tier = definition == null ? null : definition.tiers().get(quest.tier());
            if (tier == null || !quest.slain()) {
                return;
            }

            DatapointSlayer.SlayerProgress progress = data.progress(quest.type());
            int slayerXp = slayerXpReward(tier);
            progress.addXp(slayerXp);
            progress.addCompletion(quest.tier());
            data.setActiveQuest(null);

            player.sendMessage("  <a><l>SLAYER QUEST COMPLETE!");
            SlayerRewards.grantLevels(player, definition, progress);
            save(player, data);
            sendLevelProgress(player, definition, progress);
            if (SlayerRNGMeter.fills(quest.tier())) {
                RNGMeterService.ProgressResult meter = RNGMeterService.addProgress(player,
                    SlayerRNGMeter.of(definition, data),
                    slayerXp * (1 + AttributeEffectService.value(player, "L18") / 100));
                player.sendMessage("   <d>RNG Meter <f>- <d>{} Stored XP", SlayerFormat.commas(Math.round(meter.storedXp())));
            }
            player.playSound(Sound.sound(Key.key("entity.player.levelup"), Sound.Source.PLAYER, 1f, 1f));
        }
    }

    private static void sendLevelProgress(SkyBlockPlayer player, SlayerDefinition definition,
                                          DatapointSlayer.SlayerProgress progress) {
        int level = definition.levelForXp(progress.getXp());
        Integer nextLevelXp = definition.xpForLevel(level + 1);
        String category = definition.type().categoryName();
        if (nextLevelXp == null) {
            player.sendMessage("   <e>{} Slayer LVL {} <5>- <a><l>LVL MAXED OUT!", category, level);
        } else {
            player.sendMessage("   <e>{} Slayer LVL {} <5>- <7>Next LVL in <d>{} XP<7>!",
                category, level, SlayerFormat.commas(nextLevelXp - progress.getXp()));
        }
    }

    private static void sendClaimReminder(SkyBlockPlayer player, SlayerQuest quest) {
        player.sendMessage("   <5><l>»</l> <7>Talk to Maddox to claim your {} Slayer XP!", quest.type().categoryName());
    }

    /** A slain boss heals its owner every second, longer with each second slayer level. */
    private static void heal(SkyBlockPlayer player, SlayerTier tier, int level) {
        AtomicInteger secondsLeft = new AtomicInteger(healSeconds(level));
        player.scheduler().submitTask(() -> {
            if (secondsLeft.getAndDecrement() <= 0) {
                return TaskSchedule.stop();
            }
            player.setHealth(Math.min(player.getMaxHealth(), player.getHealth() + tier.healPerSecond()));
            return TaskSchedule.seconds(1);
        });
    }

    static int healSeconds(int level) {
        return 6 + Math.min(level, 9) / 2;
    }

    private static String quickBoss(SlayerType type, SlayerTier tier) {
        return type.name() + ":" + tier.name();
    }

    private static void failQuest(SkyBlockPlayer player, String reason) {
        synchronized (player) {
            DatapointSlayer.SlayerData data = player.getSlayerData();
            if (data.getActiveQuest() == null || !data.getActiveQuest().fightingBoss()) {
                return;
            }
            SlayerQuest failed = data.getActiveQuest();
            boolean quickBoss = player.getStatistics().getActiveAccessories().contains(ItemType.SLAYENT_RING)
                && Math.random() < SLAYENT_CHANCE;
            if (quickBoss) data.setQuickBoss(quickBoss(failed.type(), failed.tier()));
            despawnBoss(player.getUuid());
            data.setActiveQuest(null);
            save(player, data);
            player.sendMessage("  <c><l>SLAYER QUEST FAILED!");
            player.sendMessage("   <5><l>»</l> <7>{}", reason);
            if (quickBoss) {
                player.sendMessage("<5><l>SLAYEN'T! </l><7>Start your next <c>{} {} <7>Slayer Quest at <a>99% Completion!",
                    failed.type().displayName(), failed.tier().numeral());
            }
        }
    }

    private static void tick() {
        long now = System.currentTimeMillis();
        ACTIVE_BOSSES.forEach((owner, active) -> {
            if (active.boss().isDead()) {
                return; // handleBossDeath takes over
            }
            if (active.boss().isRemoved()) {
                ACTIVE_BOSSES.remove(owner, active);
                return;
            }
            if (now >= active.deadline()) {
                SkyBlockPlayer player = loadedPlayer(owner);
                if (player != null) {
                    failQuest(player, "Your Slayer boss ran out of time!");
                } else {
                    despawnBoss(owner);
                }
            }
        });

        for (SkyBlockPlayer player : SkyBlockGenericLoader.getLoadedPlayers()) {
            if (player.getSkyblockDataHandler() == null) {
                continue;
            }
            long seen = SEEN_SINCE.computeIfAbsent(player.getUuid(), uuid -> now);
            SlayerQuest quest = player.getSlayerData().getActiveQuest();
            // A boss lives on the server it was spawned on. A quest that arrives here with its boss
            // already up (server change, crash) has lost it.
            if (quest != null && quest.fightingBoss() && !ACTIVE_BOSSES.containsKey(player.getUuid())
                && now - seen > JOIN_GRACE_MS) {
                failQuest(player, "Your Slayer boss despawned!");
            }
        }
    }

    public static @Nullable SkyBlockPlayer loadedPlayer(UUID uuid) {
        for (SkyBlockPlayer player : SkyBlockGenericLoader.getLoadedPlayers()) {
            if (player.getUuid().equals(uuid)) {
                return player;
            }
        }
        return null;
    }

    private static void despawnBoss(UUID owner) {
        ActiveBoss active = ACTIVE_BOSSES.remove(owner);
        if (active != null && !active.boss().isRemoved()) {
            active.boss().despawnBoss();
        }
    }

    public static int slayerXpReward(SlayerTierDefinition tierDefinition) {
        if (ElectionManager.isPerkActive(SkyBlockMayor.Perk.SLAYER_XP_BUFF)) {
            return (int) Math.round(tierDefinition.slayerXp() * 1.25D);
        }
        return tierDefinition.slayerXp();
    }

    private static @Nullable SlayerBossMob spawnBoss(SkyBlockPlayer player, SlayerDefinition definition, SlayerTierDefinition tierDefinition, Pos position) {
        Instance instance = player.getInstance();
        if (instance == null) {
            return null;
        }

        SlayerBossProfile profile = new SlayerBossProfile(
            definition.type(),
            tierDefinition,
            definition.bossMobTypes(),
            definition.type().entityType()
        );
        SlayerBossMob mob = SlayerBossMob.create(player.getUuid(), player.getUsername(), profile);
        long deadline = System.currentTimeMillis() + tierDefinition.timeLimitSeconds() * 1000L;
        ACTIVE_BOSSES.put(player.getUuid(), new ActiveBoss(mob, deadline));
        mob.setInstance(instance, position);
        player.playSound(Sound.sound(Key.key("entity.wither.spawn"), Sound.Source.HOSTILE, 1f, 1f));
        Autopet.fire(player, AutopetTrigger.BOSS_SPAWN, AutopetOptions.ANY_BOSS, AutopetOptions.ANY_SLAYER_BOSS,
            definition.type().name());
        return mob;
    }

    private static void save(SkyBlockPlayer player, DatapointSlayer.SlayerData data) {
        player.getSkyblockDataHandler().get(SkyBlockDataHandler.Data.SLAYER, DatapointSlayer.class).setValue(data);
    }

    private record ActiveBoss(SlayerBossMob boss, long deadline) {
    }

    public record QuestStatus(
        @Nullable SlayerQuest quest,
        @Nullable SlayerDefinition definition,
        @Nullable SlayerTierDefinition tier
    ) {
        public static QuestStatus none() {
            return new QuestStatus(null, null, null);
        }

        public boolean active() {
            return quest != null;
        }
    }

    public record StartResult(boolean success, String message, Optional<SlayerQuest> quest) {
        public static StartResult started(SlayerQuest quest) {
            return new StartResult(true, "Started", Optional.of(quest));
        }

        public static StartResult alreadyActive(SlayerQuest quest) {
            return new StartResult(false, "You already have an active Slayer quest.", Optional.of(quest));
        }

        public static StartResult unavailable(SlayerType type) {
            return new StartResult(false, type.displayName() + " is not available here.", Optional.empty());
        }

        public static StartResult missingTier(SlayerType type, SlayerTier tier) {
            return new StartResult(false, type.displayName() + " " + tier.numeral() + " is not configured.", Optional.empty());
        }

        public static StartResult notEnoughCoins(int cost) {
            return new StartResult(false, "You need " + cost + " coins to start this quest.", Optional.empty());
        }

        public static StartResult locked(String requirement) {
            return new StartResult(false, requirement, Optional.empty());
        }
    }
}
