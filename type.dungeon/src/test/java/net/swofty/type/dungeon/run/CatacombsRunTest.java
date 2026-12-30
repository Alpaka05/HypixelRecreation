package net.swofty.type.dungeon.run;

import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import net.minestom.server.MinecraftServer;
import net.minestom.server.coordinate.BlockVec;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.coordinate.Vec;
import net.minestom.server.entity.LivingEntity;
import net.minestom.server.entity.damage.Damage;
import net.minestom.server.entity.damage.DamageType;
import net.minestom.server.instance.Instance;
import net.minestom.server.instance.block.Block;
import net.minestom.server.network.packet.server.SendablePacket;
import net.minestom.server.network.player.GameProfile;
import net.minestom.server.network.player.PlayerConnection;
import net.minestom.server.world.DimensionType;
import net.swofty.commons.ServerType;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.item.attribute.ItemAttribute;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.commons.text.Text;
import net.swofty.commons.text.TextBody;
import net.swofty.dungeons.DungeonRoomType;
import net.swofty.dungeons.catacombs.CatacombsAPI;
import net.swofty.dungeons.catacombs.CatacombsFloor;
import net.swofty.dungeons.catacombs.CatacombsMode;
import net.swofty.dungeons.catacombs.loot.CatacombsLoot;
import net.swofty.dungeons.catacombs.loot.CatacombsRewardChest;
import net.swofty.type.dungeon.TypeDungeonLoader;
import net.swofty.type.dungeon.entity.CatacombsFairy;
import net.swofty.type.dungeon.entity.CatacombsMob;
import net.swofty.type.dungeon.user.DungeonPlayer;
import net.swofty.type.dungeon.world.CatacombsWorld;
import net.swofty.type.generic.HypixelConst;
import net.swofty.type.generic.data.domain.PlayerDataService;
import net.swofty.type.generic.data.datapoints.DatapointLong;
import net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler;
import net.swofty.type.skyblockgeneric.data.SkyBlockDomain;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointSkills;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.skill.SkillCategories;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.user.statistics.PlayerStatistics;
import net.swofty.type.skyblockgeneric.user.statistics.TemporaryStatistic;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.function.BooleanSupplier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Plays whole runs by driving the game tick and the player events by hand. */
class CatacombsRunTest {
    private static final double LEVEL_3_XP = 235;
    private static final double LEVEL_5_XP = 625;
    private static final double LEVEL_24_XP = 488_640;
    private static final double LEVEL_26_XP = 911_640;
    private static final double LEVEL_28_XP = 1_684_641;

    private final List<TestPlayer> players = new ArrayList<>();
    private final List<String> slain = new ArrayList<>();
    private CatacombsGame game;

    @BeforeAll
    static void initialize() {
        MinecraftServer.init();
        MinecraftServer.getDimensionTypeRegistry().register(Key.key("skyblock:island"),
                DimensionType.builder().ambientLight(1).build());
        HypixelConst.setTypeLoader(new TypeDungeonLoader());
        HypixelConst.setEventHandler(MinecraftServer.getGlobalEventHandler());
        if (ItemAttribute.getPossibleAttributes().isEmpty()) ItemAttribute.registerItemAttributes();
    }

    @AfterEach
    void unload() {
        players.forEach(player -> PlayerDataService.evict(SkyBlockDomain.KEY, player.getUuid()));
    }

    @RepeatedTest(5)
    void floorOneFromReadyUpToRewardChest() throws Exception {
        start(CatacombsFloor.FLOOR_ONE, 60);
        TestPlayer first = players.getFirst();

        killRoomMobs(first);
        assertEquals(2, first.count("has obtained Wither Key"));
        assertEquals(1, first.count("has obtained Blood Key"));
        clickAll(first, Block.COAL_BLOCK);
        assertEquals(2, first.count("opened a WITHER door!"));
        clickAll(first, Block.RED_TERRACOTTA);
        assertEquals(1, first.count("The BLOOD DOOR has been opened!"));

        clearBloodRoom(first);
        BlockVec portal = find(Block.CRYING_OBSIDIAN).get(4);
        first.position = portal.add(0, 1, 0).asPos().add(0.5, 0, 0.5);
        game.tick();
        assertTrue(CatacombsWorld.inArena(first.position));

        tickUntil(3_000, () -> {
            killMobs(first);
            return !game.isRunning();
        });
        assertEquals(1, first.count("[BOSS] Bonzo: Sike!"));
        assertEquals(1, first.count("Team Score:"));
        for (TestPlayer player : players) {
            assertEquals(60 + 80 * 1.4, player.getDungeonData().getCatacombsXp(), 0.001);
            assertEquals(1, player.getDungeonData().completions(CatacombsFloor.FLOOR_ONE));
        }

        DungeonMember member = game.member(first);
        assertNotNull(member);
        assertTrue(member.getChests().containsKey(CatacombsRewardChest.WOOD), "milestone " + member.milestone());
        int expected = member.getChests().get(CatacombsRewardChest.WOOD).stream()
                .filter(reward -> reward.id().equals("UNDEAD_ESSENCE")).findFirst().orElseThrow().amount();
        game.claim(member, CatacombsRewardChest.WOOD);
        game.claim(member, CatacombsRewardChest.WOOD);
        assertEquals(expected, essence(first));
        assertEquals(1, first.count("You can't open another chest!"));
    }

    @Test
    void masterModeIsHarderPaysMoreAndOnlyRevivesAtTheBoss() throws Exception {
        start(CatacombsFloor.FLOOR_ONE, CatacombsMode.MASTER, LEVEL_24_XP);
        TestPlayer first = players.getFirst();
        TestPlayer second = players.getLast();
        assertTrue(first.isInMasterMode());
        assertEquals(1_600_000F, mobs().stream().filter(mob -> mob.getDisplayName().equals("✯ Zombie Grunt"))
                .findFirst().map(CatacombsMob::getHealth).orElse(1_600_000F));

        second.kill();
        tick(1_500);
        assertTrue(second.isGhost());

        killRoomMobs(first);
        clickAll(first, Block.COAL_BLOCK);
        clickAll(first, Block.RED_TERRACOTTA);
        clearBloodRoom(first);
        first.position = find(Block.CRYING_OBSIDIAN).get(4).add(0, 1, 0).asPos().add(0.5, 0, 0.5);
        game.tick();
        assertFalse(second.isGhost());
        tickUntil(300, () -> mobs().stream().anyMatch(mob -> mob.getDisplayName().equals("Undead")));
        assertEquals(200_000_000F, mobs().stream().filter(mob -> mob.getDisplayName().equals("Bonzo")).findFirst().orElseThrow().getHealth());
        assertEquals(15_000_000F, mobs().stream().filter(mob -> mob.getDisplayName().equals("Undead")).findFirst().orElseThrow().getHealth());

        tickUntil(3_000, () -> {
            killMobs(first);
            return !game.isRunning();
        });
        assertEquals(1, first.count("Master Mode The Catacombs - Floor I"));
        assertEquals(LEVEL_24_XP + 15_200 * 1.4, first.getDungeonData().getCatacombsXp(), 0.001);
        assertEquals(1, first.getDungeonData().completions(CatacombsFloor.FLOOR_ONE, CatacombsMode.MASTER));
        assertEquals(0, first.getDungeonData().completions(CatacombsFloor.FLOOR_ONE));
        assertEquals(1, first.count("Milestone ❾: You have dealt 255,000,000 Total Damage"));
        assertTrue(game.member(first).getChests().get(CatacombsRewardChest.WOOD).stream()
                .anyMatch(reward -> reward.id().equals("WITHER_ESSENCE") && reward.amount() >= 15));
    }

    @ParameterizedTest
    @EnumSource(CatacombsMode.class)
    void floorTwoFromReadyUpToRewardChest(CatacombsMode mode) throws Exception {
        boolean master = mode == CatacombsMode.MASTER;
        double xpBefore = master ? LEVEL_26_XP : LEVEL_3_XP;
        start(CatacombsFloor.FLOOR_TWO, mode, xpBefore);
        TestPlayer first = players.getFirst();

        killRoomMobs(first);
        assertEquals(2, first.count("has obtained Wither Key"));
        assertEquals(1, first.count("has obtained Blood Key"));
        clickAll(first, Block.COAL_BLOCK);
        clickAll(first, Block.RED_TERRACOTTA);
        clearBloodRoom(first);
        assertEquals(1, first.count("[BOSS] The Watcher: Ah, we meet again..."));
        assertFalse(slain.contains("Bonzo"));
        first.position = find(Block.CRYING_OBSIDIAN).get(4).add(0, 1, 0).asPos().add(0.5, 0, 0.5);
        game.tick();
        assertTrue(CatacombsWorld.inArena(first.position));

        tickUntil(3_000, () -> {
            killMobs(first);
            return !game.isRunning();
        });
        for (String line : List.of("ARISE, MY CREATIONS!", "Those toys are not strong enough I see.",
                "Did you forget? I was taught by the best! Let's dance.", "His technique.. is too advanced..")) {
            assertEquals(1, first.count("[BOSS] Scarf: " + line));
        }
        assertEquals(1, first.count(mode.displayName() + " - Floor II"));
        assertEquals(1, first.count("Defeated Scarf in"));
        assertEquals(xpBefore + (master ? 20_000 : 160) * 1.4, first.getDungeonData().getCatacombsXp(), 0.001);
        assertEquals(1, first.getDungeonData().completions(CatacombsFloor.FLOOR_TWO, mode));
        assertEquals(1, first.count("Milestone ❶: You have dealt " + (master ? "950,000" : "100,000") + " Total Damage"));

        DungeonMember member = game.member(first);
        List<CatacombsLoot.Reward> wood = member.getChests().get(CatacombsRewardChest.WOOD);
        assertTrue(wood.stream().anyMatch(reward -> reward.id().equals("WITHER_ESSENCE") && reward.amount() >= (master ? 17 : 6)));
        game.claim(member, CatacombsRewardChest.WOOD);
        assertEquals(wood.stream().filter(reward -> reward.id().equals("UNDEAD_ESSENCE")).findFirst().orElseThrow().amount(), essence(first));
    }

    @ParameterizedTest
    @EnumSource(CatacombsMode.class)
    void floorThreeFromReadyUpToRewardChest(CatacombsMode mode) throws Exception {
        boolean master = mode == CatacombsMode.MASTER;
        double xpBefore = master ? LEVEL_28_XP : LEVEL_5_XP;
        start(CatacombsFloor.FLOOR_THREE, mode, xpBefore);
        TestPlayer first = players.getFirst();
        TestPlayer second = players.getLast();

        second.kill();
        tick(1_100);
        assertTrue(second.isGhost(), "nobody is revived automatically from Floor III on");

        killRoomMobs(first);
        assertEquals(2, first.count("has obtained Wither Key"));
        assertEquals(1, first.count("has obtained Blood Key"));
        BlockVec trapChest = trapBlocks(Block.CHEST).getFirst();
        first.position = trapChest.add(0, 1, 0).asPos();
        game.tick();
        game.onBlockClick(first, trapChest);
        assertEquals(1, first.count("DUNGEON BUFF! You found a"));

        clickAll(first, Block.COAL_BLOCK);
        clickAll(first, Block.RED_TERRACOTTA);
        clearBloodRoom(first);
        assertEquals(1, first.count("[BOSS] The Watcher: So you made it this far... interesting."));
        slain.removeAll(List.of("Lost Adventurer", "Angry Archaeologist", "Shadow Assassin"));
        assertEquals("Bonzo", slain.getFirst(), "opens the Watcher's fight");
        assertEquals(1, slain.stream().filter("Bonzo"::equals).count());
        first.position = find(Block.CRYING_OBSIDIAN).get(4).add(0, 1, 0).asPos().add(0.5, 0, 0.5);
        game.tick();
        assertTrue(CatacombsWorld.inArena(first.position));
        assertFalse(second.isGhost());

        tickUntil(3_000, () -> {
            killMobs(first);
            return !game.isRunning();
        });
        for (String line : List.of("The Professor: I was burdened with terrible news recently...",
                "The Professor: Oh? You found my Guardians' one weakness?",
                "The Professor: The process is irreversible, but I'll be stronger than a Wither now!",
                "The Professor: What?! My Guardian power is unbeatable!", "Necron: That is enough, fool!")) {
            assertEquals(1, first.count("[BOSS] " + line), line);
        }
        assertEquals(1, first.count(mode.displayName() + " - Floor III"));
        assertEquals(1, first.count("Defeated The Professor in"));
        assertEquals(1, first.count("Deaths: 1"));
        assertEquals(xpBefore + (master ? 35_000 : 400) * 1.4, first.getDungeonData().getCatacombsXp(), 0.001);
        assertEquals(1, first.getDungeonData().completions(CatacombsFloor.FLOOR_THREE, mode));
        assertEquals(1, first.count(master ? "Milestone ❾: You have dealt 315,000,000 Total Damage"
                : "Milestone ❶: You have dealt 150,000 Total Damage"));

        DungeonMember member = game.member(first);
        List<CatacombsLoot.Reward> wood = member.getChests().get(CatacombsRewardChest.WOOD);
        assertTrue(wood.stream().anyMatch(reward -> reward.id().equals("WITHER_ESSENCE") && reward.amount() >= (master ? 10 : 8)));
        game.claim(member, CatacombsRewardChest.WOOD);
        assertEquals(wood.stream().filter(reward -> reward.id().equals("UNDEAD_ESSENCE")).findFirst().orElseThrow().amount(), essence(first));
    }

    @Test
    void theTrapRoomHurtsAndItsChestCompletesIt() throws Exception {
        start(CatacombsFloor.FLOOR_THREE, LEVEL_5_XP);
        TestPlayer first = players.getFirst();
        Pos crusher = trapBlocks(Block.IRON_BLOCK).getFirst().withY(CatacombsWorld.FLOOR_Y + 1).asPos().add(0.5, 0, 0.5);
        first.position = crusher;
        tickUntil(60, () -> !first.position.equals(crusher));
        assertEquals(90F, first.getHealth());
        assertTrue(first.getAbilityHandler().areAbilitiesDisabled());
        assertEquals(DungeonRoomType.TRAP, game.getWorld().roomAt(first.position).type());

        first.position = first.position.withY(CatacombsWorld.FLOOR_Y - 2);
        game.tick();
        assertEquals(80F, first.getHealth());
        assertEquals(CatacombsWorld.FLOOR_Y + 1, first.position.y());

        String before = cleared();
        game.onBlockClick(first, trapBlocks(Block.CHEST).getFirst());
        assertNotEquals(before, cleared());
        assertEquals(1, first.count("DUNGEON BUFF! You found a"));
    }

    private String cleared() {
        TextBody body = new TextBody();
        game.appendSidebar(body.section("server"));
        return body.renderJoined(Text.of("\n")).plain();
    }

    private List<BlockVec> trapBlocks(Block block) {
        return find(block).stream().filter(position -> game.getWorld().roomAt(position).type() == DungeonRoomType.TRAP).toList();
    }

    @Test
    void theNextRunCanStartFromInsideTheLastOne() throws Exception {
        start(CatacombsFloor.ENTRANCE, 0);
        TestPlayer first = players.getFirst();
        CatacombsGame last = game;
        first.getStatistics().boostStatistic(TemporaryStatistic.builder()
                .withStatistics(ItemStatistics.builder().withBase(ItemStatistic.STRENGTH, 20D).build())
                .withExpirationInMs(60_000).withDisplayName("Blessing").build());

        CatacombsGame next = new CatacombsGame(CatacombsAPI.floor(CatacombsFloor.ENTRANCE, CatacombsMode.NORMAL), 1);
        next.getReady().get(20, TimeUnit.SECONDS);
        first.moveTo(next);
        assertEquals(List.of(first.getUuid()), next.memberIds());
        assertFalse(last.memberIds().contains(first.getUuid()));
        assertEquals(next, first.getGame());
        assertEquals(next.spawnPosition(), first.position);
        assertTrue(first.getStatistics().getDisplayableActiveEffects().isEmpty());
    }

    @Test
    void masterModeNeedsCatacombsLevel24() {
        game = new CatacombsGame(CatacombsAPI.floor(CatacombsFloor.FLOOR_ONE, CatacombsMode.MASTER), 1);
        TestPlayer player = new TestPlayer("Beginner", game);
        players.add(player);
        player.getDungeonData().complete(CatacombsFloor.FLOOR_ONE, player.getDungeonData().getSelectedClass(), (LEVEL_24_XP - 1) / 1.4, 0);
        game.join(player);
        assertEquals(1, player.count("You need Catacombs Level 24 to enter this floor!"));
        assertTrue(game.memberIds().isEmpty());
    }

    @Test
    void entranceEndsWithTheWatcherAndUnlocksFloorOne() throws Exception {
        start(CatacombsFloor.ENTRANCE, 0);
        TestPlayer first = players.getFirst();
        killRoomMobs(first);
        clickAll(first, Block.COAL_BLOCK);
        clickAll(first, Block.RED_TERRACOTTA);
        clearBloodRoom(first);
        assertFalse(game.isRunning());
        assertEquals(1, first.getDungeonData().catacombsLevel());
    }

    @Test
    void doorsStayShutWithoutKeys() throws Exception {
        start(CatacombsFloor.ENTRANCE, 0);
        int before = find(Block.COAL_BLOCK).size();
        game.onBlockClick(players.getFirst(), find(Block.COAL_BLOCK).getFirst());
        assertEquals(before, find(Block.COAL_BLOCK).size());
    }

    @Test
    void ghostsReviveAloneButAWipeEndsTheRun() throws Exception {
        start(CatacombsFloor.ENTRANCE, 0);
        TestPlayer first = players.getFirst();
        first.kill();
        assertTrue(first.isGhost());
        assertTrue(game.isRunning());
        tickUntil(1_001, () -> !first.isGhost());

        players.forEach(TestPlayer::kill);
        assertFalse(game.isRunning());
        assertEquals(0, first.getDungeonData().getCatacombsXp());
        assertEquals(1, first.count("Your party failed the dungeon!"));
    }

    @Test
    void fairiesReviveGhostsAndLeaveAReviveStoneOtherwise() throws Exception {
        start(CatacombsFloor.FLOOR_ONE, CatacombsMode.MASTER, LEVEL_24_XP);
        TestPlayer first = players.getFirst();
        TestPlayer second = players.getLast();
        assertEquals(4, fairies().size());

        CatacombsMob fairy = fairies().getFirst();
        for (int hit = 0; hit < 3; hit++) kill(fairy, first);
        assertFalse(fairy.isDead(), "every hit takes one of four hearts");
        kill(fairy, first);
        assertEquals(3, fairies().size());
        assertEquals(1, first.count("Genevieve the Fairy: You killed me! Take this Revive Stone so that my death is not in vain!"));
        assertEquals(1, first.reviveStones());

        second.kill();
        killFairy(first);
        assertFalse(second.isGhost());
        assertEquals(1, first.count("I'll revive your friend Second so that my death is not in vain!"));
        assertEquals(1, first.reviveStones());

        second.kill();
        killFairy(second);
        assertFalse(second.isGhost());
        assertEquals(1, second.count("I'll revive you so that my death is not in vain!"));
        assertEquals(2, first.count("Second was revived by Genevieve the Fairy!"));
    }

    @Test
    void reviveStonesWorkOnceForTheirOwnerOrATeammate() throws Exception {
        start(CatacombsFloor.FLOOR_ONE, CatacombsMode.MASTER, LEVEL_24_XP);
        TestPlayer first = players.getFirst();
        TestPlayer second = players.getLast();
        second.addAndUpdateItem(ItemType.REVIVE_STONE);
        second.kill();
        assertTrue(second.isGhost());
        assertEquals(0, second.reviveStones());
        tick(99);
        assertTrue(second.isGhost());
        tick(1);
        assertFalse(second.isGhost());

        first.useReviveStone();
        assertEquals(1, first.count("There are no players available to revive right now!"));
        second.kill();
        game.reviveWithStone(first, second);
        tick(200);
        assertTrue(second.isGhost(), "nobody has a stone");
        first.addAndUpdateItem(ItemType.REVIVE_STONE);
        game.reviveWithStone(first, second);
        assertTrue(game.revivablePlayers().isEmpty());
        tick(100);
        assertFalse(second.isGhost());
        assertEquals(0, first.reviveStones());

        first.addAndUpdateItem(ItemType.REVIVE_STONE);
        second.addAndUpdateItem(ItemType.REVIVE_STONE);
        second.kill();
        first.kill();
        assertFalse(game.isRunning(), "a stone does not save the last living player");
        assertEquals(0, first.reviveStones() + second.reviveStones());
    }

    @Test
    void reviveStonesAreLeftBehindWhenLeaving() throws Exception {
        start(CatacombsFloor.ENTRANCE, 0);
        TestPlayer second = players.getLast();
        second.addAndUpdateItem(ItemType.REVIVE_STONE);
        second.addToStash(new SkyBlockItem(ItemType.REVIVE_STONE));
        second.getStash().addToItemStash(new SkyBlockItem(ItemType.REVIVE_STONE));
        second.getStash().addToItemStash(new SkyBlockItem(ItemType.SILENT_DEATH));
        game.leave(second);
        assertEquals(0, second.reviveStones());
        assertEquals(0, second.getStash().getMaterialStashCount());
        assertEquals(1, second.getStash().getItemStashCount());
    }

    private List<CatacombsMob> fairies() {
        return mobs().stream().filter(CatacombsFairy.class::isInstance).toList();
    }

    private void killFairy(TestPlayer player) {
        CatacombsMob fairy = fairies().getFirst();
        while (!fairy.isDead()) kill(fairy, player);
    }

    private void start(CatacombsFloor floor, double catacombsXp) throws Exception {
        start(floor, CatacombsMode.NORMAL, catacombsXp);
    }

    private void start(CatacombsFloor floor, CatacombsMode mode, double catacombsXp) throws Exception {
        game = new CatacombsGame(CatacombsAPI.floor(floor, mode), 2);
        game.getReady().get(20, TimeUnit.SECONDS);
        for (String name : List.of("First", "Second")) {
            TestPlayer player = new TestPlayer(name, game);
            if (catacombsXp > 0) player.getDungeonData().complete(CatacombsFloor.ENTRANCE, player.getDungeonData().getSelectedClass(), catacombsXp / 1.4, 0);
            players.add(player);
            game.join(player);
            assertNotNull(game.member(player), player.messages.toString());
        }
        game.toggleReady(players.getFirst());
        tick(200);
        assertFalse(game.isRunning(), "waits for everyone");
        game.toggleReady(players.getLast());
        tick(100);
        assertTrue(game.isRunning());
        assertTrue(find(Block.INFESTED_CHISELED_STONE_BRICKS).isEmpty());
        game.appendSidebar(new TextBody().section("server"));
    }

    private void killRoomMobs(TestPlayer player) {
        for (CatacombsMob mob : mobs()) {
            if (!mob.getDisplayName().startsWith("✯")) continue;
            Pos position = mob.getPosition();
            kill(mob, player);
            player.position = position;
            game.tick();
        }
    }

    private void clearBloodRoom(TestPlayer player) {
        BlockVec floor = find(Block.RED_NETHER_BRICKS).get(100);
        player.position = floor.add(0, 1, 0).asPos();
        tickUntil(2_000, () -> {
            killMobs(player);
            return player.count("You have proven yourself. You may pass.") == 1;
        });
        assertEquals(1, player.count("That will be enough for now."));
    }

    private void killMobs(TestPlayer player) {
        mobs().stream().filter(mob -> !mob.getDisplayName().equals("Bat") && !(mob instanceof CatacombsFairy)).forEach(mob -> {
            slain.add(mob.getDisplayName());
            kill(mob, player);
        });
    }

    private static void kill(CatacombsMob mob, TestPlayer player) {
        mob.damage(new Damage(DamageType.PLAYER_ATTACK, player, player, player.position, mob.getHealth()));
    }

    private void clickAll(TestPlayer player, Block block) {
        for (BlockVec position : find(block)) {
            if (game.instance().getBlock(position).compare(block)) game.onBlockClick(player, position);
        }
        assertTrue(find(block).isEmpty(), block + " doors are still shut");
    }

    private void tick(int ticks) {
        for (int index = 0; index < ticks; index++) game.tick();
    }

    private void tickUntil(int limit, BooleanSupplier done) {
        for (int index = 0; index < limit; index++) {
            game.tick();
            if (done.getAsBoolean()) return;
        }
        throw new AssertionError("not reached, last messages: " + players.getFirst().messages.reversed().stream().limit(8).toList());
    }

    private List<CatacombsMob> mobs() {
        return game.instance().getEntities().stream().filter(CatacombsMob.class::isInstance).map(CatacombsMob.class::cast)
                .filter(mob -> !mob.isDead()).toList();
    }

    private List<BlockVec> find(Block block) {
        List<BlockVec> found = new ArrayList<>();
        for (int x = CatacombsWorld.ORIGIN; x < -40; x++) {
            for (int z = CatacombsWorld.ORIGIN; z < -40; z++) {
                for (int y = CatacombsWorld.FLOOR_Y; y <= CatacombsWorld.FLOOR_Y + 4; y++) {
                    if (game.instance().isChunkLoaded(new Pos(x, y, z))
                            && game.instance().getBlock(x, y, z).compare(block)) found.add(new BlockVec(x, y, z));
                }
            }
        }
        return found;
    }

    private static long essence(SkyBlockPlayer player) {
        return player.getSkyblockDataHandler().get(SkyBlockDataHandler.Data.UNDEAD_ESSENCE, DatapointLong.class).getValue();
    }

    static final class TestPlayer extends DungeonPlayer {
        private final List<String> messages = new ArrayList<>();
        private Instance world;
        private final PlayerStatistics statistics = new PlayerStatistics(this) {
            @Override
            public ItemStatistics allNonPetStatistics(SkyBlockPlayer causer, LivingEntity enemy) {
                return ItemStatistic.getOfAllBaseValues();
            }
        };
        Pos position;

        TestPlayer(String name, CatacombsGame game) {
            super(new GameProfile(UUID.randomUUID(), name), new PlayerConnection() {
                @Override
                public void sendPacket(SendablePacket packet) {
                }

                @Override
                public SocketAddress getRemoteAddress() {
                    return new InetSocketAddress(0);
                }
            });
            PlayerDataService.store(SkyBlockDomain.KEY, getUuid(),
                    SkyBlockDataHandler.initUserWithDefaultData(getUuid(), UUID.randomUUID()));
            world = game.instance();
            position = game.spawnPosition();
            joined = 0;
            setGame(game);
        }

        private int reviveStones() {
            return getAmountInInventory(ItemType.REVIVE_STONE);
        }

        long count(String text) {
            return messages.stream().filter(message -> message.contains(text)).count();
        }

        @Override
        public void sendMessage(Component message) {
            messages.add(PlainTextComponentSerializer.plainText().serialize(message));
        }

        @Override
        public void giveLoot(SkyBlockItem item, int amount, Pos source) {
        }

        @Override
        public PlayerStatistics getStatistics() {
            return statistics;
        }

        @Override
        public Instance getInstance() {
            return world;
        }

        @Override
        public CompletableFuture<Void> setInstance(Instance instance, Pos spawnPosition) {
            world = instance;
            position = spawnPosition;
            return CompletableFuture.completedFuture(null);
        }

        @Override
        public Pos getPosition() {
            return position == null ? Pos.ZERO : position;
        }

        @Override
        public CompletableFuture<Void> teleport(Pos target, Vec velocity, long[] chunks, int flags, boolean confirm) {
            position = target;
            return CompletableFuture.completedFuture(null);
        }

        @Override
        public DatapointSkills.PlayerSkills getSkills() {
            return new DatapointSkills.PlayerSkills(new HashMap<>(), ItemStatistics.empty()) {
                @Override
                public Double getRaw(SkillCategories category) {
                    return 0D;
                }

                @Override
                public Integer getCurrentLevel(SkillCategories category) {
                    return 15;
                }

                @Override
                public void increase(SkyBlockPlayer player, SkillCategories category, Double value, double bonusWisdom,
                                     SkyBlockMob source) {
                }
            };
        }

        @Override
        public Text getFullDisplayName() {
            return Text.of("{}", getUsername());
        }

        @Override
        public float getMaxHealth() {
            return 100;
        }

        @Override
        public SkyBlockItem[] getArmor() {
            return new SkyBlockItem[0];
        }

        @Override
        public void addAndUpdateItem(SkyBlockItem item) {
            if (item.getAttributeHandler().getPotentialType() == ItemType.REVIVE_STONE) getInventory().addItemStack(item.getItemStack());
        }

        @Override
        public void playSound(Sound sound, Sound.Emitter emitter) {
        }

        @Override
        public void playSound(Sound sound) {
        }

        @Override
        public void sendTo(ServerType type) {
        }
    }
}
