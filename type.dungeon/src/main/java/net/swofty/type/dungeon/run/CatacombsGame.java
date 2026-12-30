package net.swofty.type.dungeon.run;

import net.swofty.type.skyblockgeneric.autopet.Autopet;
import net.swofty.type.skyblockgeneric.autopet.AutopetOptions;
import net.swofty.type.skyblockgeneric.autopet.AutopetTrigger;
import net.swofty.type.skyblockgeneric.item.handlers.accessory.DungeonAccessories;
import net.swofty.type.skyblockgeneric.item.handlers.accessory.AccessoryGrowth;
import lombok.Getter;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import net.minestom.server.coordinate.Point;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.entity.Entity;
import net.minestom.server.entity.EntityType;
import net.minestom.server.entity.metadata.display.AbstractDisplayMeta;
import net.minestom.server.entity.metadata.display.ItemDisplayMeta;
import net.minestom.server.instance.Instance;
import net.minestom.server.instance.block.Block;
import net.minestom.server.item.ItemStack;
import net.minestom.server.item.Material;
import net.minestom.server.network.packet.server.play.BlockActionPacket;
import net.minestom.server.timer.TaskSchedule;
import net.swofty.commons.ServerType;
import net.swofty.commons.StringUtility;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.commons.text.Text;
import net.swofty.commons.text.TextBody;
import net.swofty.dungeons.DungeonRoomType;
import net.swofty.dungeons.catacombs.CatacombsAPI;
import net.swofty.dungeons.catacombs.CatacombsFloor;
import net.swofty.dungeons.catacombs.CatacombsFloorDefinition;
import net.swofty.dungeons.catacombs.CatacombsMode;
import net.swofty.dungeons.catacombs.blessing.BlessingEffect;
import net.swofty.dungeons.catacombs.blessing.BlessingType;
import net.swofty.dungeons.catacombs.classes.DungeonClassType;
import net.swofty.dungeons.catacombs.generation.CatacombsFloorPlan;
import net.swofty.dungeons.catacombs.generation.CatacombsFloorPlan.Door;
import net.swofty.dungeons.catacombs.generation.CatacombsFloorPlan.DoorType;
import net.swofty.dungeons.catacombs.generation.CatacombsFloorPlan.Room;
import net.swofty.dungeons.catacombs.loot.CatacombsRewardChest;
import net.swofty.dungeons.catacombs.loot.CatacombsLoot;
import net.swofty.dungeons.catacombs.mob.CatacombsMobStats;
import net.swofty.dungeons.catacombs.puzzle.CatacombsPuzzle;
import net.swofty.dungeons.catacombs.run.CatacombsRunConfig;
import net.swofty.dungeons.catacombs.run.CatacombsRunState;
import net.swofty.dungeons.catacombs.run.DungeonRoomState;
import net.swofty.dungeons.catacombs.run.DungeonScoreBreakdown;
import net.swofty.dungeons.catacombs.run.DungeonScoreRank;
import net.swofty.dungeons.catacombs.secret.CatacombsSecretType;
import net.swofty.type.dungeon.entity.AngryArchaeologist;
import net.swofty.type.dungeon.entity.CatacombsFairy;
import net.swofty.type.dungeon.entity.CatacombsHumanMob;
import net.swofty.type.dungeon.entity.CatacombsMob;
import net.swofty.type.dungeon.entity.LostAdventurer;
import net.swofty.type.dungeon.entity.ShadowAssassin;
import net.swofty.type.dungeon.gui.GUIReviveStone;
import net.swofty.type.dungeon.gui.GUIRewardChest;
import net.swofty.type.dungeon.npcs.NPCDungeonMort;
import net.swofty.type.dungeon.user.DungeonPlayer;
import net.swofty.type.dungeon.world.CatacombsWorld;
import net.swofty.type.generic.data.datapoints.DatapointLong;
import net.swofty.type.skyblockgeneric.item.handlers.accessory.AccessoryEffects;
import net.swofty.type.skyblockgeneric.dungeon.DungeonRun;
import net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointDungeons;
import net.swofty.type.skyblockgeneric.dungeon.CatacombsQueue;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentType;
import net.swofty.type.skyblockgeneric.enchantment.SkyBlockEnchantment;
import net.swofty.type.skyblockgeneric.enchantment.impl.EnchantmentHecatomb;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.updater.PlayerItemOrigin;
import net.swofty.type.skyblockgeneric.item.upgrade.EssencePerk;
import net.swofty.type.skyblockgeneric.user.statistics.TemporaryStatistic;
import org.jetbrains.annotations.Nullable;

import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * One Catacombs run, from ready-up to the reward chests. Player events arrive on different threads, so all
 * state changes go through methods synchronized on the run.
 */
public class CatacombsGame {
    private static final Pattern ENCHANTED_BOOK_ID = Pattern.compile("ENCHANTMENT_(\\w+)_(\\d+)");
    private static final List<CatacombsPuzzle> PLAYABLE_PUZZLES = List.of(CatacombsPuzzle.CREEPER_BEAMS, CatacombsPuzzle.THREE_WEIRDOS);
    private static final int REVIVE_TICKS = 50 * 20;
    private static final int REVIVE_STONE_TICKS = 5 * 20;
    private static final int FAIRIES = 4;
    private static final int COUNTDOWN_SECONDS = 4;
    private static final int PARTY_WAIT_TICKS = 60 * 20;
    private static final int CLOSE_AFTER_SUCCESS_TICKS = 120 * 20;
    private static final int CLOSE_AFTER_FAILURE_TICKS = 10 * 20;
    private static final int MOBS_PER_CELL = 3;
    private static final int REWARD_BLESSING_LEVEL = 5;

    @Getter
    private final UUID id = UUID.randomUUID();
    @Getter
    private final CatacombsFloorDefinition floor;
    @Getter
    private final CatacombsWorld world;
    @Getter
    private final CompletableFuture<Void> ready;
    private final CatacombsFloorPlan plan;
    private final Random random = new Random();
    private final NPCDungeonMort mort;
    private final Map<UUID, DungeonMember> members = new LinkedHashMap<>();
    private final Map<Room, Set<CatacombsMob>> roomMobs = new HashMap<>();
    private final Map<Room, Integer> keyRooms = new HashMap<>();
    private final Set<Room> discovered = new HashSet<>();
    private final List<PuzzleRoom> puzzles = new ArrayList<>();
    private final List<Secret> secrets = new ArrayList<>();
    private final List<DroppedKey> droppedKeys = new ArrayList<>();
    private final Set<Door> openDoors = new HashSet<>();
    private final Map<Point, CatacombsRewardChest> rewardChests = new HashMap<>();

    private int expectedPlayers;
    private int tick;
    private int startsAtTick = -1;
    private int closesAtTick = -1;
    private int witherKeys;
    private int bloodKeys;
    private boolean portalOpen;
    private boolean closed;
    private CatacombsRunState run;
    /** Null until the run has started. */
    @Getter
    private volatile @Nullable DungeonRun dungeonRun;
    private WatcherFight watcher;
    private BossFight boss;

    public CatacombsGame(CatacombsFloorDefinition floor, int expectedPlayers) {
        this.floor = floor;
        this.expectedPlayers = expectedPlayers;
        CatacombsMobStats.floor(floor.floor(), floor.mode());
        this.plan = CatacombsFloorPlan.of(CatacombsAPI.generator(floor).generate(random), floor, PLAYABLE_PUZZLES, random);
        this.world = new CatacombsWorld(plan);
        for (int stage = 1; stage <= 3; stage++) {
            List<Room> candidates = plan.keyRooms(stage);
            keyRooms.put(candidates.get(random.nextInt(candidates.size())), stage);
        }
        this.mort = new NPCDungeonMort(this, spawnPosition().add(0, 0, -6));
        this.ready = world.load(hasBoss()).thenRun(() -> {
            populate();
            mort.register();
            world.instance().scheduler().buildTask(this::tick).repeat(TaskSchedule.tick(1)).schedule();
        });
    }

    public Instance instance() {
        return world.instance();
    }

    public Random random() {
        return random;
    }

    public Pos spawnPosition() {
        return CatacombsWorld.center(plan.room(DungeonRoomType.ENTRANCE)).withYaw(180);
    }

    public boolean hasBoss() {
        return floor.floor() != CatacombsFloor.ENTRANCE;
    }

    public synchronized boolean isRunning() {
        return run != null && closesAtTick < 0;
    }

    public synchronized boolean isAcceptingJoins() {
        return run == null && !closed;
    }

    public synchronized List<UUID> memberIds() {
        return List.copyOf(members.keySet());
    }

    public synchronized @Nullable DungeonMember member(DungeonPlayer player) {
        return members.get(player.getUuid());
    }

    public synchronized List<DungeonPlayer> livingPlayers() {
        return members.values().stream().map(DungeonMember::getPlayer).filter(player -> !player.isGhost()).toList();
    }

    public boolean sameRoom(Entity first, Entity second) {
        if (CatacombsWorld.inArena(first.getPosition())) return CatacombsWorld.inArena(second.getPosition());
        return world.roomAt(first.getPosition()) == world.roomAt(second.getPosition());
    }

    // ------------------------------------------------------------------ setup

    private void populate() {
        CatacombsMobStats.FloorMobs stats = CatacombsMobStats.floor(floor.floor(), floor.mode());
        for (Room room : plan.rooms()) {
            switch (room.type()) {
                case BASE -> {
                    for (int index = 0; index < room.cells().size() * 2; index++) secrets.add(createSecret(room));
                    for (int index = 0; index < room.cells().size() * MOBS_PER_CELL; index++) {
                        CatacombsMobStats.Stats mob = stats.roomMobs().get(random.nextInt(stats.roomMobs().size()));
                        boolean skeleton = mob.id().startsWith("SKELETON_");
                        spawnRoomMob(room, runnable -> new CatacombsMob(this, skeleton ? EntityType.SKELETON : EntityType.ZOMBIE,
                                mob, "✯ " + mob.displayName(),
                                skeleton ? CatacombsMob.Behaviour.BOW : CatacombsMob.Behaviour.MELEE, runnable));
                    }
                }
                case MINI_BOSS -> {
                    CatacombsMobStats.Stats miniboss = stats.minibosses().get(random.nextInt(stats.minibosses().size()));
                    spawnRoomMob(room, runnable -> switch (miniboss.id()) {
                        case "LOST_ADVENTURER" -> new LostAdventurer(this, miniboss, runnable);
                        case "SHADOW_ASSASSIN" -> new ShadowAssassin(this, miniboss, runnable);
                        case "ANGRY_ARCHAEOLOGIST" -> new AngryArchaeologist(this, miniboss, runnable);
                        default -> new CatacombsHumanMob(this, miniboss, miniboss.displayName(),
                                CatacombsMob.Behaviour.MELEE, runnable);
                    });
                }
                case FAIRY -> {
                    for (int index = 0; index < FAIRIES; index++) {
                        new CatacombsFairy(this, this::onFairyDeath).setInstance(instance(), freeFloor(room).add(0, 1, 0));
                    }
                }
                case PUZZLE -> puzzles.add(switch (room.puzzle()) {
                    case CREEPER_BEAMS -> new CreeperBeams(this, room);
                    case THREE_WEIRDOS -> new ThreeWeirdos(this, room);
                    default -> throw new IllegalStateException(room.puzzle() + " has no room");
                });
                case TRAP -> {
                    TrapRoom trap = new TrapRoom(this, room, plan.doorOf(room));
                    puzzles.add(trap);
                    secrets.add(new Secret(CatacombsSecretType.CHEST, trap.chest()));
                }
                default -> {
                }
            }
        }
        puzzles.forEach(PuzzleRoom::build);
    }

    private void spawnRoomMob(Room room, java.util.function.Function<Runnable, CatacombsMob> factory) {
        CatacombsMob[] mob = new CatacombsMob[1];
        mob[0] = factory.apply(() -> onRoomMobDeath(room, mob[0]));
        roomMobs.computeIfAbsent(room, _ -> new HashSet<>()).add(mob[0]);
        mob[0].setInstance(instance(), freeFloor(room));
    }

    private Pos freeFloor(Room room) {
        Pos position;
        do {
            position = CatacombsWorld.randomFloor(room, random);
        } while (!instance().getBlock(position).air());
        return position;
    }

    private Secret createSecret(Room room) {
        CatacombsSecretType[] types = {CatacombsSecretType.CHEST, CatacombsSecretType.CHEST,
                CatacombsSecretType.GROUND_ITEM, CatacombsSecretType.WITHER_ESSENCE, CatacombsSecretType.BAT};
        CatacombsSecretType type = types[random.nextInt(types.length)];
        Pos position = freeFloor(room);
        Secret secret = new Secret(type, position);
        switch (type) {
            case CHEST -> instance().setBlock(position, Block.CHEST);
            case WITHER_ESSENCE -> instance().setBlock(position, Block.WITHER_SKELETON_SKULL);
            case GROUND_ITEM -> secret.entity = displayItem(ItemStack.of(Material.TNT), position);
            case BAT -> {
                CatacombsMobStats.Stats bat = new CatacombsMobStats.Stats("BAT", "Bat", 1, 100, 0, 0, 0, 0, 0);
                secret.entity = new CatacombsMob(this, EntityType.BAT, bat, "Bat", CatacombsMob.Behaviour.PASSIVE,
                        () -> findSecret(secret, null));
                secret.entity.setInstance(instance(), position.add(0, 3, 0));
            }
            default -> throw new IllegalStateException("Unsupported secret " + type);
        }
        return secret;
    }

    private Entity displayItem(ItemStack item, Pos position) {
        Entity display = new Entity(EntityType.ITEM_DISPLAY);
        display.editEntityMeta(ItemDisplayMeta.class, meta -> {
            meta.setItemStack(item);
            meta.setHasNoGravity(true);
            meta.setBillboardRenderConstraints(AbstractDisplayMeta.BillboardConstraints.VERTICAL);
        });
        display.setInstance(instance(), position.add(0, 0.7, 0));
        return display;
    }

    // ------------------------------------------------------------------ joining and starting

    public synchronized void join(DungeonPlayer player) {
        String missing = CatacombsQueue.missingRequirement(player, floor);
        if (missing != null || !isAcceptingJoins()) {
            expectedPlayers--;
            player.sendMessage(missing == null ? "<c>This dungeon has already started!"
                    : "<c>You need " + missing + " to enter this floor!");
            player.setGame(null);
            player.sendTo(ServerType.SKYBLOCK_DUNGEON_HUB);
            return;
        }
        DungeonMember member = new DungeonMember(player, floor);
        member.setDungeonClass(player.getDungeonData().getSelectedClass());
        members.put(player.getUuid(), member);
        Autopet.fire(player, AutopetTrigger.ENTER_FLOOR, floor.floor().name());
        player.leaveGhostState();
        removeReviveStones(player);
        mort.sendNPCMessage(player, "Talk to me to change your class and ready up.");
    }

    public synchronized void toggleReady(DungeonPlayer player) {
        DungeonMember member = member(player);
        if (member == null || run != null) return;
        member.setReady(!member.isReady());
        if (member.isReady()) {
            broadcast("{}<a> is now ready!", player.getFullDisplayName());
        } else {
            startsAtTick = -1;
        }
    }

    private void tickStart() {
        boolean everyoneHere = members.size() >= expectedPlayers || tick > PARTY_WAIT_TICKS;
        boolean allReady = !members.isEmpty() && members.values().stream().allMatch(DungeonMember::isReady);
        if (!everyoneHere || !allReady) {
            startsAtTick = -1;
            return;
        }
        if (startsAtTick < 0) startsAtTick = tick + COUNTDOWN_SECONDS * 20;
        int left = startsAtTick - tick;
        if (left <= 0) {
            start();
        } else if (left % 20 == 0) {
            broadcast(left == 20 ? "<a>Starting in 1 second." : "<a>Starting in {} seconds.", left / 20);
        }
    }

    private void start() {
        members.values().forEach(member -> member.setDungeonClass(member.getPlayer().getDungeonData().getSelectedClass()));
        run = CatacombsAPI.startRun(new CatacombsRunConfig(floor,
                members.values().stream().collect(Collectors.toMap(member -> member.getPlayer().getUuid(), DungeonMember::getDungeonClass)),
                plan.rooms().size() + (hasBoss() ? 1 : 0), secrets.size())).enterClearing();
        dungeonRun = new DungeonRun(id, floor.floor(), floor.mode(), System.currentTimeMillis());
        plan.doors().stream().filter(door -> door.type() == DoorType.ENTRANCE).forEach(this::open);
        for (DungeonMember member : members.values()) {
            mort.sendNPCMessage(member.getPlayer(), "Here, I found this map when I first entered the dungeon.");
            mort.sendNPCMessage(member.getPlayer(), "You should find it useful if you get lost.");
            mort.sendNPCMessage(member.getPlayer(), "Good luck.");
            DungeonAccessories.drinkSelectedPotion(member.getPlayer());
        }
    }

    // ------------------------------------------------------------------ tick

    synchronized void tick() {
        if (closed) return;
        tick++;
        if (run == null) {
            tickStart();
            return;
        }
        if (closesAtTick >= 0) {
            if (tick >= closesAtTick) close();
            return;
        }
        if (run.elapsed().toSeconds() >= floor.rules().maximumDurationSeconds()) {
            finish(false);
            return;
        }
        for (DungeonMember member : List.copyOf(members.values())) {
            DungeonPlayer player = member.getPlayer();
            if (player.isGhost() && (floor.rules().automaticGhostRevive() || member.isReviving())
                    && tick >= member.getReviveAtTick()) {
                revive(member);
            }
            if (!player.isGhost()) tickPosition(player);
        }
        puzzles.forEach(PuzzleRoom::tick);
        if (watcher != null) watcher.tick();
        if (boss != null && closesAtTick < 0) boss.tick();
    }

    // ------------------------------------------------------------------ reviving

    private void revive(DungeonMember member) {
        member.getPlayer().leaveGhostState();
        broadcast(" <a>❣ {} <a>was revived!", member.getPlayer().getFullDisplayName());
    }

    /** Ghosts who are not on their way back yet, the longest dead one first. */
    private List<DungeonMember> revivableMembers() {
        return members.values().stream()
                .filter(member -> member.getPlayer().isGhost() && !member.isReviving())
                .sorted(Comparator.comparingInt(DungeonMember::getReviveAtTick))
                .toList();
    }

    public synchronized List<DungeonPlayer> revivablePlayers() {
        return revivableMembers().stream().map(DungeonMember::getPlayer).toList();
    }

    /** A fairy revives the ghost who killed it or a dead teammate, and leaves a Revive Stone if nobody is dead. */
    private synchronized void onFairyDeath(CatacombsFairy fairy, DungeonPlayer killer) {
        DungeonMember member = member(killer);
        if (member == null || !isRunning()) return;
        if (killer.isGhost()) {
            fairy.say(killer, "You killed me! I'll revive you so that my death is not in vain!");
        } else {
            List<DungeonMember> dead = revivableMembers();
            if (dead.isEmpty()) {
                fairy.say(killer, "You killed me! Take this <6>Revive Stone <f>so that my death is not in vain!");
                killer.addAndUpdateItem(ItemType.REVIVE_STONE);
                broadcast("{} <e>has obtained <6>Revive Stone<e>!", killer.getFullDisplayName());
                return;
            }
            member = dead.getFirst();
            fairy.say(killer, "You killed me! I'll revive your friend {} <f>so that my death is not in vain!",
                    member.getPlayer().getFullDisplayName());
        }
        fairy.say(killer, "Have a great life!");
        member.getPlayer().leaveGhostState();
        broadcast(" <a>❣ {} <a>was revived by <d>{} the Fairy<a>!", member.getPlayer().getFullDisplayName(), fairy.getDisplayName());
    }

    public synchronized void openReviveMenu(DungeonPlayer player) {
        if (player.isGhost() || !isRunning()) return;
        if (revivableMembers().isEmpty()) {
            player.sendMessage("<c>There are no players available to revive right now!");
            return;
        }
        player.openView(new GUIReviveStone(this));
    }

    public synchronized void reviveWithStone(DungeonPlayer player, DungeonPlayer target) {
        DungeonMember member = member(target);
        if (player.isGhost() || !isRunning() || member == null || !revivableMembers().contains(member)) return;
        useReviveStone(player, member);
    }

    private void useReviveStone(DungeonPlayer owner, DungeonMember ghost) {
        if (owner.takeItem(ItemType.REVIVE_STONE, 1) == null) return;
        ghost.setReviving(true);
        int revivedAt = tick + REVIVE_STONE_TICKS;
        ghost.setReviveAtTick(floor.rules().automaticGhostRevive() ? Math.min(ghost.getReviveAtTick(), revivedAt) : revivedAt);
    }

    private static void removeReviveStones(DungeonPlayer player) {
        player.takeItem(ItemType.REVIVE_STONE, player.getAmountInInventory(ItemType.REVIVE_STONE));
        player.getStash().getMaterialStash().remove(ItemType.REVIVE_STONE);
        player.getStash().getItemStash().removeIf(item -> item.getAttributeHandler().getPotentialType() == ItemType.REVIVE_STONE);
    }

    // ------------------------------------------------------------------ rooms

    private void tickPosition(DungeonPlayer player) {
        Pos position = player.getPosition();
        if (CatacombsWorld.inArena(position)) return;
        if (position.y() < CatacombsWorld.FLOOR_Y - 5) {
            player.teleport(spawnPosition());
            return;
        }
        Room room = world.roomAt(position);
        if (room != null && discovered.add(room)) onDiscover(room);

        droppedKeys.removeIf(key -> {
            if (key.position.distanceSquared(position) > 2.25) return false;
            pickUp(player, key);
            return true;
        });
        for (Secret secret : secrets) {
            if (secret.type == CatacombsSecretType.GROUND_ITEM && !secret.found
                    && secret.position.distanceSquared(position) < 2.25) findSecret(secret, player);
        }
        if (portalOpen && room != null && room.type() == DungeonRoomType.BLOOD
                && CatacombsWorld.center(room).distanceSquared(position) < 4) enterBoss(player);
    }

    private void onDiscover(Room room) {
        if (room.type() == DungeonRoomType.BLOOD) {
            watcher = new WatcherFight(this, room);
        } else if (room.type() == DungeonRoomType.ENTRANCE || room.type() == DungeonRoomType.FAIRY) {
            completeRoom(room);
        } else {
            run.markRoom(room.id(), DungeonRoomState.DISCOVERED);
        }
    }

    void completeRoom(Room room) {
        run.markRoom(room.id(), DungeonRoomState.COMPLETED);
    }

    void failPuzzle(Room room) {
        run.failPuzzle(room.id());
    }

    // ------------------------------------------------------------------ keys and doors

    private synchronized void onRoomMobDeath(Room room, CatacombsMob mob) {
        Set<CatacombsMob> alive = roomMobs.get(room);
        alive.remove(mob);
        if (!alive.isEmpty() || run == null) return;
        completeRoom(room);
        Integer stage = keyRooms.get(room);
        if (stage == null) return;
        boolean blood = stage == 3;
        Pos position = mob.getPosition().withY(CatacombsWorld.FLOOR_Y + 1);
        droppedKeys.add(new DroppedKey(blood, position,
                displayItem(ItemStack.of(blood ? Material.REDSTONE_BLOCK : Material.COAL_BLOCK), position)));
    }

    private void pickUp(DungeonPlayer player, DroppedKey key) {
        key.display.remove();
        if (key.blood) {
            bloodKeys++;
            broadcast("{} <e>has obtained <c>Blood Key<e>!", player.getFullDisplayName());
            broadcast("<e><l>RIGHT CLICK</l> <7>on the <c>BLOOD DOOR<7> to open it. This key can only be used to open <a>1<7> door!");
        } else {
            witherKeys++;
            broadcast("{} <e>has obtained <8>Wither Key<e>!", player.getFullDisplayName());
            broadcast("<e><l>RIGHT CLICK</l> <7>on a <8>WITHER <7>door to open it. This key can only be used to open <a>1<7> door!");
        }
        playSound("block.note_block.pling", 2F);
    }

    /** @return whether the clicked block belonged to the run */
    public synchronized boolean onBlockClick(DungeonPlayer player, Point position) {
        if (player.isGhost() || run == null) return false;
        CatacombsRewardChest rewardChest = rewardChests.get(position);
        if (rewardChest != null) {
            DungeonMember member = member(player);
            if (member != null && member.getChests().containsKey(rewardChest)) {
                player.openView(new GUIRewardChest(this, member, rewardChest));
            }
            return true;
        }
        if (closesAtTick >= 0) return false;

        for (Door door : plan.doors()) {
            if (openDoors.contains(door) || !CatacombsWorld.isDoorBlock(door, position)) continue;
            if (door.type() == DoorType.WITHER) {
                if (witherKeys <= 0) {
                    player.sendMessage("<c>You do not have the key for this door!");
                    return true;
                }
                witherKeys--;
                open(door);
                broadcast("{} <a>opened a <8><l>WITHER</l> <a>door!", player.getFullDisplayName());
                return true;
            }
            if (door.type() == DoorType.BLOOD) {
                if (bloodKeys <= 0) {
                    player.sendMessage("<c>You do not have the key for this door!");
                    return true;
                }
                bloodKeys--;
                open(door);
                run.enterBloodRoom();
                broadcast("<c>The <l>BLOOD DOOR</l> has been opened!");
                return true;
            }
        }
        for (Secret secret : secrets) {
            if (!secret.found && (secret.type == CatacombsSecretType.CHEST || secret.type == CatacombsSecretType.WITHER_ESSENCE)
                    && secret.position.sameBlock(position)) {
                findSecret(secret, player);
                return true;
            }
        }
        for (PuzzleRoom puzzle : puzzles) {
            if (puzzle.onBlockClick(player, position)) return true;
        }
        return false;
    }

    public synchronized void onArrowHit(DungeonPlayer player, Point position) {
        if (player.isGhost() || !isRunning()) return;
        puzzles.forEach(puzzle -> puzzle.onArrowHit(player, position));
    }

    private void open(Door door) {
        openDoors.add(door);
        world.open(door);
        playSound("block.wooden_door.open", 0.5F);
    }

    // ------------------------------------------------------------------ secrets and blessings

    private synchronized void findSecret(Secret secret, @Nullable DungeonPlayer finder) {
        if (secret.found || !isRunning()) return;
        secret.found = true;
        run.recordSecret();
        if (finder != null) AccessoryGrowth.count(finder, AccessoryGrowth.SECRET_COUNTERS);
        switch (secret.type) {
            case CHEST -> {
                openChest(secret.position);
                Room room = world.roomAt(secret.position);
                if (room.type() == DungeonRoomType.TRAP) completeRoom(room);
                grantBlessing(randomBlessing(), random.nextInt(1, 3), finder);
            }
            case WITHER_ESSENCE -> {
                instance().setBlock(secret.position, Block.AIR);
                members.values().forEach(member -> addEssence(member.getPlayer(), SkyBlockDataHandler.Data.WITHER_ESSENCE, 1));
                broadcast("<d>Wither Essence <8>x1<f> was found!");
            }
            case GROUND_ITEM -> {
                secret.entity.remove();
                finder.addAndUpdateItem(ItemType.SUPERBOOM_TNT);
                broadcast("{} <e>has obtained <9>Superboom TNT<e>!", finder.getFullDisplayName());
            }
            case BAT -> grantBlessing(randomBlessing(), random.nextInt(1, 3), null);
            default -> {
            }
        }
    }

    void openChest(Point position) {
        instance().sendGroupedPacket(new BlockActionPacket(position, (byte) 1, (byte) 1, Block.CHEST));
        instance().playSound(Sound.sound(Key.key("block.chest.open"), Sound.Source.BLOCK, 1F, 1F), position);
    }

    private BlessingType randomBlessing() {
        // Blessings of Time only come from the Watcher.
        BlessingType[] types = {BlessingType.LIFE, BlessingType.POWER, BlessingType.STONE, BlessingType.WISDOM};
        return types[random.nextInt(types.length)];
    }

    void grantPuzzleBlessing(DungeonPlayer finder) {
        grantBlessing(randomBlessing(), REWARD_BLESSING_LEVEL, finder);
    }

    void grantBlessing(BlessingType type, int level, @Nullable DungeonPlayer finder) {
        run.addBlessing(type, level);
        String name = type.displayName() + " " + StringUtility.getAsRomanNumeral(level);
        ItemStatistics statistics = statistics(type, level, floor.floor().blessingMultiplier());
        for (DungeonMember member : members.values()) {
            DungeonPlayer player = member.getPlayer();
            if (finder == null) {
                player.sendMessage("<6><l>DUNGEON BUFF!</l> <f>A <d>{}<f> was found!", name);
            } else if (finder == player) {
                player.sendMessage("<6><l>DUNGEON BUFF!</l> <f>You found a <d>{}<f>!", name);
            } else {
                player.sendMessage("<6><l>DUNGEON BUFF!</l> {} <f>found a <d>{}<f>!", finder.getFullDisplayName(), name);
            }
            player.getStatistics().boostStatistic(TemporaryStatistic.builder()
                    .withStatistics(ItemStatistics.multiply(statistics, EssencePerk.FORBIDDEN_BLESSING.getMultiplier(player)))
                    .withExpirationInMs(floor.rules().maximumDurationSeconds() * 1000L)
                    .withDisplayName(name)
                    .withDisplayColor("<d>")
                    .build());
        }
    }

    private static ItemStatistics statistics(BlessingType type, int level, double multiplier) {
        ItemStatistics.Builder builder = ItemStatistics.builder();
        for (BlessingEffect effect : type.effects()) {
            ItemStatistic statistic = switch (effect.stat()) {
                case HEALTH -> ItemStatistic.HEALTH;
                case HEALTH_REGEN -> ItemStatistic.HEALTH_REGENERATION;
                case STRENGTH -> ItemStatistic.STRENGTH;
                case CRIT_DAMAGE -> ItemStatistic.CRITICAL_DAMAGE;
                case DEFENSE -> ItemStatistic.DEFENSE;
                case DAMAGE -> ItemStatistic.DAMAGE;
                case INTELLIGENCE -> ItemStatistic.INTELLIGENCE;
                case SPEED -> ItemStatistic.SPEED;
            };
            if (effect.flat(level) != 0) builder.withBase(statistic, effect.flat(level) * multiplier);
            if (effect.percent(level) != 0) builder.withAdditivePercentage(statistic, effect.percent(level) * multiplier);
        }
        return builder.build();
    }

    // ------------------------------------------------------------------ blood room and boss

    void onBloodCleared(Room room) {
        completeRoom(room);
        if (!hasBoss()) {
            finish(true);
            return;
        }
        grantBlessing(BlessingType.TIME, REWARD_BLESSING_LEVEL, null);
        grantBlessing(BlessingType.POWER, REWARD_BLESSING_LEVEL, null);
        Pos center = CatacombsWorld.center(room);
        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
                instance().setBlock(center.add(x, -1, z), Block.CRYING_OBSIDIAN);
            }
        }
        portalOpen = true;
    }

    private void enterBoss(DungeonPlayer player) {
        player.teleport(CatacombsWorld.ARENA_ENTRY);
        if (boss != null) return;
        run.enterBoss();
        members.values().stream().filter(member -> member.getPlayer().isGhost()).forEach(this::revive);
        boss = BossFight.of(this);
        members.values().forEach(member -> Autopet.fire(member.getPlayer(), AutopetTrigger.BOSS_SPAWN,
                AutopetOptions.ANY_BOSS, AutopetOptions.ANY_DUNGEON_BOSS, AutopetOptions.dungeonBoss(floor.floor())));
    }

    void onBossDefeated() {
        // The boss room counts as one more room behind the generated ones.
        run.markRoom(plan.rooms().size(), DungeonRoomState.COMPLETED);
        finish(true);
    }

    // ------------------------------------------------------------------ damage, deaths and leaving

    public void recordDamage(DungeonPlayer player, double amount) {
        int milestone;
        DungeonMember member;
        synchronized (this) {
            member = member(player);
            if (member == null || run == null) return;
            int before = member.milestone();
            member.setDamage(member.getDamage() + amount);
            milestone = member.milestone();
            if (milestone == before) return;
        }
        player.sendMessage("<e><l>{} Milestone <e>{}</l><7>: You have dealt <c>{}<7> Total Damage so far! <a>{}",
                member.getDungeonClass().displayName(), Character.toString('❶' + milestone - 1),
                StringUtility.commaify(member.milestoneDamage(milestone)), time());
    }

    public synchronized void onDeath(DungeonPlayer player) {
        DungeonMember member = member(player);
        if (member == null || player.isGhost() || !isRunning()) return;
        run.recordDeath(false);
        becomeGhost(member, "died");
        if (isRunning()) useReviveStone(player, member);
    }

    private void becomeGhost(DungeonMember member, String reason) {
        member.setReviving(false);
        member.setReviveAtTick(tick + REVIVE_TICKS);
        member.getPlayer().becomeGhost();
        for (DungeonMember viewer : members.values()) {
            viewer.getPlayer().sendMessage(" <c>☠ <7>{} <7>{} and became a ghost.",
                    viewer == member ? Text.of("You") : member.getPlayer().getFullDisplayName(), reason);
        }
        if (livingPlayers().isEmpty()) finish(false);
    }

    public synchronized void leave(DungeonPlayer player) {
        DungeonMember member = members.remove(player.getUuid());
        player.setGame(null);
        if (member == null) return;
        removeReviveStones(player);
        if (run == null) {
            expectedPlayers--;
            return;
        }
        if (!isRunning()) return;
        if (!player.isGhost()) {
            run.recordDeath(false);
            broadcast(" <c>☠ <7>{} <7>disconnected from the Dungeon and became a ghost.", player.getFullDisplayName());
        }
        if (livingPlayers().isEmpty()) finish(false);
    }

    // ------------------------------------------------------------------ end of the run

    private void finish(boolean success) {
        if (closesAtTick >= 0) return;
        if (success) run.complete();
        else run.fail();
        if (!success && boss != null) boss.onPartyWiped();
        closesAtTick = tick + (success ? CLOSE_AFTER_SUCCESS_TICKS : CLOSE_AFTER_FAILURE_TICKS);

        DungeonScoreBreakdown score = run.score();
        for (DungeonMember member : members.values()) {
            DungeonPlayer player = member.getPlayer();
            if (player.isGhost()) player.leaveGhostState();
            removeReviveStones(player);
            player.sendMessage("<sep>");
            player.sendMessage("                <c>{} <8>- <e>{}", floor.mode().displayName(), floor.floor().displayName());
            player.sendMessage(" ");
            if (!success) {
                player.sendMessage("                <c>Your party failed the dungeon!");
                player.sendMessage("<sep>");
                continue;
            }
            player.sendMessage("                <f>Team Score: <a>{} <f>({}<f>)", score.total(), rankText(score.rank()));
            player.sendMessage("                <c>☠ <e>Defeated <c>{} <e>in <a>{}", floor.floor().bossName(), time());
            player.sendMessage("                <f>Deaths: <c>{}", run.deaths());
            player.sendMessage("                <f>Secrets Found: <b>{}", run.secretsFound());
            awardExperience(member, score.rank());
            player.sendMessage("<sep>");
        }
        if (success && hasBoss()) placeRewardChests(score);
        broadcast("<c>This dungeon closes in {} seconds!", (closesAtTick - tick) / 20);
    }

    private void awardExperience(DungeonMember member, DungeonScoreRank rank) {
        DungeonPlayer player = member.getPlayer();
        double base = baseExperience();
        DungeonClassType dungeonClass = member.getDungeonClass();
        DatapointDungeons.DungeonData data = player.getDungeonData();
        int levelBefore = data.catacombsLevel();
        int classBefore = data.classLevel(dungeonClass);
        double hecatomb = hecatombBoost(player, rank);
        double classXp = base * (1 + hecatomb * 2) * AccessoryEffects.classExperienceMultiplier(player)
                * EssencePerk.classExperienceMultiplier(player, dungeonClass);
        double earned = data.complete(floor.floor(), floor.mode(), dungeonClass,
                base * (1 + hecatomb) * AccessoryEffects.catacombsExperienceMultiplier(player), classXp,
                LocalDate.now(ZoneOffset.UTC).toEpochDay());
        player.setDungeonData(data);

        player.sendMessage("                <3>+{} Catacombs Experience", StringUtility.commaify(earned));
        player.sendMessage("                <3>+{} {} Experience", StringUtility.commaify(classXp), dungeonClass.displayName());
        if (data.catacombsLevel() > levelBefore) {
            player.sendMessage("                <a><l>LEVEL UP!</l> <e>Catacombs {}", data.catacombsLevel());
        }
        if (data.classLevel(dungeonClass) > classBefore) {
            player.sendMessage("                <a><l>LEVEL UP!</l> <e>{} {}", dungeonClass.displayName(), data.classLevel(dungeonClass));
        }
    }

    private double baseExperience() {
        boolean master = floor.mode() == CatacombsMode.MASTER;
        return switch (floor.floor()) {
            case ENTRANCE -> 50;
            case FLOOR_ONE -> master ? 15_200 : 80;
            case FLOOR_TWO -> master ? 20_000 : 160;
            case FLOOR_THREE -> master ? 35_000 : 400;
            default -> throw new IllegalStateException(floor.floor() + " has no base experience");
        };
    }

    /** The share of extra Catacombs XP from Hecatomb, which also grows by finishing runs with an S rank. */
    private static double hecatombBoost(DungeonPlayer player, DungeonScoreRank rank) {
        List<Integer> levels = player.getEnchantmentHandler().getArmorLevels(EnchantmentType.HECATOMB);
        if (levels.isEmpty()) return 0;
        boolean sPlus = rank == DungeonScoreRank.S_PLUS;
        if (sPlus || rank == DungeonScoreRank.S) {
            player.updateItem(PlayerItemOrigin.HELMET,
                    helmet -> helmet.getAttributeHandler().addStackingProgress(EnchantmentType.HECATOMB, 1));
        }
        return EnchantmentHecatomb.catacombsBoost(levels.getFirst()) / 100 * (sPlus ? 2 : 1);
    }

    private void placeRewardChests(DungeonScoreBreakdown score) {
        boolean sPlus = score.rank() == DungeonScoreRank.S_PLUS;
        for (DungeonMember member : members.values()) {
            List<CatacombsRewardChest> available = CatacombsRewardChest.availableChests(floor.floor(), score.total(), member.milestone());
            if (available.isEmpty()) member.getPlayer().sendMessage("<c>You need Class Milestone 2 to open reward chests!");
            available.forEach(chest -> member.getChests().put(chest, CatacombsLoot.roll(floor.floor(), floor.mode(), chest, sPlus,
                    AccessoryEffects.chestQualityMultiplier(member.getPlayer())
                            * EssencePerk.BOSS_LUCK.getMultiplier(member.getPlayer()), random)));
        }
        int offset = -4;
        for (CatacombsRewardChest chest : CatacombsRewardChest.availableChests(floor.floor(), score.total(), 2)) {
            Pos position = CatacombsWorld.ARENA_CENTER.add(offset, 0, 0);
            instance().setBlock(position, Block.CHEST.withProperty("facing", "south"));
            rewardChests.put(position.asBlockVec(), chest);
            offset += 2;
        }
    }

    /** Pays for a chest and hands out its contents. */
    public synchronized void claim(DungeonMember member, CatacombsRewardChest chest) {
        DungeonPlayer player = member.getPlayer();
        List<CatacombsLoot.Reward> rewards = member.getChests().get(chest);
        if (rewards == null) return;
        if (member.isChestClaimed()) {
            player.sendMessage("<c>You can't open another chest!");
            return;
        }
        int cost = cost(chest, rewards);
        if (player.getCoins() < cost) {
            player.sendMessage("<c>You don't have enough coins!");
            return;
        }
        member.setChestClaimed(true);
        player.removeCoins(cost);
        for (CatacombsLoot.Reward reward : rewards) {
            switch (reward.id()) {
                case CatacombsLoot.UNDEAD_ESSENCE -> addEssence(player, SkyBlockDataHandler.Data.UNDEAD_ESSENCE, reward.amount());
                case CatacombsLoot.WITHER_ESSENCE -> addEssence(player, SkyBlockDataHandler.Data.WITHER_ESSENCE, reward.amount());
                default -> {
                    SkyBlockItem item = item(reward);
                    if (item != null) player.addAndUpdateItem(item);
                }
            }
        }
        player.sendMessage("<sep>");
        player.sendMessage("  <6><l>{} CHEST REWARDS", chest.name());
        rewards.stream().map(CatacombsGame::rewardText).filter(java.util.Objects::nonNull)
                .forEach(text -> player.sendMessage(Text.of("    {}", text)));
        player.sendMessage("<sep>");
    }

    public int cost(CatacombsRewardChest chest, List<CatacombsLoot.Reward> rewards) {
        return chest.baseCost(floor.floor()) + rewards.stream()
                .filter(reward -> item(reward) != null).mapToInt(CatacombsLoot.Reward::addedCost).sum();
    }

    /** Rewards that do not exist yet, such as the books of missing enchantments, resolve to null. */
    public static @Nullable SkyBlockItem item(CatacombsLoot.Reward reward) {
        SkyBlockEnchantment enchantment = enchantment(reward);
        if (enchantment != null) {
            SkyBlockItem book = new SkyBlockItem(ItemType.ENCHANTED_BOOK, reward.amount());
            book.getAttributeHandler().addEnchantment(enchantment);
            return book;
        }
        ItemType type = ItemType.get(reward.id());
        return type == null ? null : new SkyBlockItem(type, reward.amount());
    }

    /** Books are listed under their Hypixel id, for example {@code ENCHANTMENT_FEATHER_FALLING_6}. */
    private static @Nullable SkyBlockEnchantment enchantment(CatacombsLoot.Reward reward) {
        Matcher book = ENCHANTED_BOOK_ID.matcher(reward.id());
        if (!book.matches()) return null;
        return Arrays.stream(EnchantmentType.values())
                .filter(type -> type.name().equals(book.group(1)))
                .findFirst()
                .map(type -> new SkyBlockEnchantment(type, Integer.parseInt(book.group(2))))
                .orElse(null);
    }

    public static @Nullable Text rewardText(CatacombsLoot.Reward reward) {
        return switch (reward.id()) {
            case CatacombsLoot.UNDEAD_ESSENCE -> Text.of("<d>Undead Essence <8>x{}", reward.amount());
            case CatacombsLoot.WITHER_ESSENCE -> Text.of("<d>Wither Essence <8>x{}", reward.amount());
            default -> {
                SkyBlockEnchantment enchantment = enchantment(reward);
                if (enchantment != null) {
                    yield Text.of(enchantment.type().isUltimate() ? "<f>Enchanted Book (<d><l>{} {:roman}</l><f>)"
                            : "<f>Enchanted Book (<9>{} {:roman}<f>)", enchantment.type().getName(), enchantment.level());
                }
                ItemType type = ItemType.get(reward.id());
                yield type == null ? null : Text.of("<color:{}>{}", type.rarity.getColor(), type.getDisplayName());
            }
        };
    }

    private static void addEssence(DungeonPlayer player, SkyBlockDataHandler.Data essence, int amount) {
        DatapointLong datapoint = player.getSkyblockDataHandler().get(essence, DatapointLong.class);
        datapoint.setValue(datapoint.getValue() + amount);
    }

    private void close() {
        closed = true;
        members.values().forEach(member -> member.getPlayer().sendTo(ServerType.SKYBLOCK_DUNGEON_HUB));
    }

    /** Frees the world once nobody is left in it. */
    public synchronized boolean disposeIfEmpty() {
        boolean abandoned = members.isEmpty() && (run != null || tick > PARTY_WAIT_TICKS);
        if (!closed && !abandoned) return false;
        closed = true;
        if (!instance().getPlayers().isEmpty()) return false;
        mort.unregister();
        puzzles.forEach(PuzzleRoom::dispose);
        for (Entity entity : List.copyOf(instance().getEntities())) entity.remove();
        world.unregister();
        return true;
    }

    // ------------------------------------------------------------------ presentation

    public synchronized void appendSidebar(TextBody.Section section) {
        section.line(" ");
        if (run == null) {
            long readyPlayers = members.values().stream().filter(DungeonMember::isReady).count();
            section.line("<f>Ready: <a>{}<7>/<a>{}", readyPlayers, Math.max(expectedPlayers, members.size()));
            return;
        }
        section.line("<f>Keys: <8>Wither <a>{} <c>Blood <a>{}", witherKeys, bloodKeys);
        section.line("<f>Time Elapsed: <a>{}", time());
        section.line("<f>Cleared: <a>{}% <8>(<a>{}<8>)",
                100 * run.completedRooms() / run.config().totalRooms(), run.score().total());
        for (DungeonMember member : members.values()) {
            DungeonPlayer player = member.getPlayer();
            section.line("<e>[{}] <b>{} {}", member.getDungeonClass().displayName().charAt(0), player.getUsername(),
                    player.isGhost() ? Text.of("<c>DEAD") : Text.of("<a>{}<c>❤", StringUtility.commaify((long) player.getHealth())));
        }
    }

    private String time() {
        long seconds = run.elapsed().toSeconds();
        return seconds < 60 ? String.format("%02ds", seconds) : String.format("%02dm %02ds", seconds / 60, seconds % 60);
    }

    private static Text rankText(DungeonScoreRank rank) {
        String color = switch (rank) {
            case S_PLUS, S -> "<6>";
            case A -> "<5>";
            case B -> "<a>";
            case C -> "<9>";
            case D -> "<c>";
        };
        return Text.of(color + "{}", rank.displayName());
    }

    public void broadcast(String markup, Object... arguments) {
        Collection<DungeonMember> viewers;
        synchronized (this) {
            viewers = List.copyOf(members.values());
        }
        viewers.forEach(member -> member.getPlayer().sendMessage(markup, arguments));
    }

    void playSound(String key, float pitch) {
        members.values().forEach(member -> member.getPlayer().playSound(
                Sound.sound(Key.key(key), Sound.Source.MASTER, 1F, pitch), Sound.Emitter.self()));
    }

    private static final class Secret {
        private final CatacombsSecretType type;
        private final Pos position;
        private volatile boolean found;
        private Entity entity;

        private Secret(CatacombsSecretType type, Pos position) {
            this.type = type;
            this.position = position;
        }
    }

    private record DroppedKey(boolean blood, Pos position, Entity display) {
    }
}
