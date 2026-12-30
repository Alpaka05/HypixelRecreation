package net.swofty.type.dungeon.run;

import net.kyori.adventure.key.Key;
import net.minestom.server.MinecraftServer;
import net.minestom.server.coordinate.BlockVec;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.entity.damage.Damage;
import net.minestom.server.entity.damage.DamageType;
import net.minestom.server.instance.Instance;
import net.minestom.server.instance.block.Block;
import net.minestom.server.world.DimensionType;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentType;
import net.swofty.dungeons.catacombs.loot.CatacombsLoot;
import net.swofty.commons.skyblock.item.attribute.ItemAttribute;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.dungeons.catacombs.CatacombsAPI;
import net.swofty.dungeons.catacombs.CatacombsFloor;
import net.swofty.dungeons.catacombs.CatacombsMode;
import net.swofty.type.dungeon.entity.CatacombsFairy;
import net.swofty.type.dungeon.entity.CatacombsMob;
import net.swofty.type.dungeon.world.CatacombsWorld;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CatacombsGameTest {
    private static final Set<Block> DOORS = Set.of(Block.INFESTED_CHISELED_STONE_BRICKS, Block.COAL_BLOCK, Block.RED_TERRACOTTA);

    @BeforeAll
    static void initialize() {
        MinecraftServer.init();
        MinecraftServer.getDimensionTypeRegistry().register(Key.key("skyblock:island"),
                DimensionType.builder().ambientLight(1).build());
        if (ItemAttribute.getPossibleAttributes().isEmpty()) ItemAttribute.registerItemAttributes();
    }

    @ParameterizedTest
    @EnumSource(value = CatacombsFloor.class, names = {"ENTRANCE", "FLOOR_ONE", "FLOOR_TWO", "FLOOR_THREE"})
    void theBuiltFloorIsPopulatedAndWalkable(CatacombsFloor floor) throws Exception {
        for (int run = 0; run < 5; run++) {
            CatacombsGame game = new CatacombsGame(CatacombsAPI.floor(floor, CatacombsMode.NORMAL), 2);
            game.getReady().get(20, TimeUnit.SECONDS);
            List<CatacombsMob> mobs = mobs(game.instance());
            assertTrue(mobs.size() > 20);

            Set<BlockVec> closed = walk(game.instance(), game.spawnPosition(), false);
            assertTrue(closed.size() < 31 * 31, "the start room has to be shut before the run");
            Set<BlockVec> open = walk(game.instance(), game.spawnPosition(), true);
            for (CatacombsMob mob : mobs) {
                if (mob.getDisplayName().equals("Bat") || mob instanceof CatacombsFairy) continue;
                assertTrue(open.contains(mob.getPosition().asBlockVec()), mob.getDisplayName()
                        + " is out of reach at " + mob.getPosition() + " in " + game.instance().getBlock(mob.getPosition()));
                assertFalse(closed.contains(mob.getPosition().asBlockVec()));
            }
        }
    }

    @Test
    void bonzoReturnsToFullHealthOnceAndOnlyThenDies() throws Exception {
        CatacombsGame game = new CatacombsGame(CatacombsAPI.floor(CatacombsFloor.FLOOR_ONE, CatacombsMode.NORMAL), 2);
        game.getReady().get(20, TimeUnit.SECONDS);
        BonzoFight fight = new BonzoFight(game);
        CatacombsMob bonzo = mobs(game.instance()).stream().filter(mob -> mob.getDisplayName().equals("Bonzo")).findFirst().orElseThrow();

        assertFalse(bonzo.damage(hit(1_000_000)), "invulnerable while he talks");
        tick(fight, 200);
        assertTrue(bonzo.damage(hit(100_000)));
        assertEquals(150_000F, bonzo.getHealth());
        assertFalse(bonzo.damage(hit(1_000_000)));
        assertFalse(bonzo.isDead());
        tick(fight, 120);
        assertEquals(250_000F, bonzo.getHealth());
        bonzo.damage(hit(1_000_000));
        assertTrue(bonzo.isDead());
    }

    @ParameterizedTest
    @EnumSource(CatacombsMode.class)
    void scarfRevivesHisStudentsAndOnlyThenFights(CatacombsMode mode) throws Exception {
        boolean master = mode == CatacombsMode.MASTER;
        CatacombsGame game = new CatacombsGame(CatacombsAPI.floor(CatacombsFloor.FLOOR_TWO, mode), 2);
        game.getReady().get(20, TimeUnit.SECONDS);
        ScarfFight fight = new ScarfFight(game);
        CatacombsMob scarf = named(game, "Scarf").getFirst();
        tick(fight, 400);
        List<CatacombsMob> students = mobs(game.instance()).stream()
                .filter(mob -> mob.getDisplayName().startsWith("Undead ")).toList();
        assertEquals(master ? 8 : 4, students.size());
        assertEquals(master ? 2 : 1, named(game, "Undead Priest").size());

        assertFalse(scarf.damage(hit(1_000)), "invulnerable while his students fight");
        students.forEach(student -> assertTrue(student.damage(hit(Float.MAX_VALUE))));
        students.forEach(student -> assertFalse(student.isDead()));
        CatacombsMob warrior = named(game, "Undead Warrior").getFirst();
        assertFalse(warrior.damage(hit(1)), "lies on the ground");
        tick(fight, 200);
        assertEquals(1F, warrior.getHealth());
        tick(fight, 20);
        assertEquals(master ? 75_000_000F : 500_000F, warrior.getHealth());

        assertEquals(!master, scarf.damage(hit(1_000)), "two Priests protect him in Master Mode");
        named(game, "Undead Priest").forEach(priest -> {
            priest.damage(hit(Float.MAX_VALUE));
            assertTrue(priest.isDead());
        });
        tick(fight, 1);
        assertTrue(scarf.damage(hit(1_000)));
        scarf.damage(hit(Float.MAX_VALUE));
        assertTrue(scarf.isDead());
        assertTrue(named(game, "Undead Mage").isEmpty());
    }

    @Test
    void thePriestHealsTheStudentsAroundHim() throws Exception {
        CatacombsGame game = new CatacombsGame(CatacombsAPI.floor(CatacombsFloor.FLOOR_TWO, CatacombsMode.NORMAL), 2);
        game.getReady().get(20, TimeUnit.SECONDS);
        ScarfFight fight = new ScarfFight(game);
        tick(fight, 323);
        CatacombsMob priest = named(game, "Undead Priest").getFirst();
        CatacombsMob mage = named(game, "Undead Mage").getFirst();
        priest.damage(hit(300_000));
        mage.damage(hit(300_000));
        tick(fight, 100);
        assertEquals(330_000F, priest.getHealth());
        assertEquals(100_000F, mage.getHealth(), "too far away");
    }

    @ParameterizedTest
    @EnumSource(CatacombsMode.class)
    void theProfessorFallsAfterHisGuardiansWentDownTogether(CatacombsMode mode) throws Exception {
        boolean master = mode == CatacombsMode.MASTER;
        CatacombsGame game = new CatacombsGame(CatacombsAPI.floor(CatacombsFloor.FLOOR_THREE, mode), 2);
        game.getReady().get(20, TimeUnit.SECONDS);
        ProfessorFight fight = new ProfessorFight(game);
        CatacombsMob professor = named(game, "The Professor").getFirst();
        CatacombsMob chaos = named(game, "Chaos Guardian").getFirst();
        assertFalse(chaos.damage(hit(1)), "invulnerable while he talks");
        tick(fight, 307);

        chaos.damage(hit(Float.MAX_VALUE));
        assertFalse(chaos.isDead());
        assertFalse(chaos.damage(hit(1)));
        tick(fight, master ? 140 : 200);
        assertFalse(chaos.damage(hit(1)), "still down");
        tick(fight, 1);
        assertEquals(master ? 108_000_000F : 800_000F, chaos.getHealth());
        assertFalse(professor.damage(hit(1)), "behind his barrier");

        for (String kind : List.of("Healthy", "Reinforced", "Chaos", "Laser")) {
            named(game, kind + " Guardian").getFirst().damage(hit(Float.MAX_VALUE));
        }
        tick(fight, 2);
        assertTrue(named(game, "Laser Guardian").isEmpty());
        assertFalse(professor.damage(hit(1)), "invulnerable while he talks");
        tick(fight, 210);
        float full = master ? 600_000_000F : 3_000_000F;
        assertTrue(professor.damage(hit(Float.MAX_VALUE)));
        assertEquals(full / 4, professor.getHealth());
        assertFalse(professor.damage(hit(Float.MAX_VALUE)));

        tick(fight, 212);
        CatacombsMob giant = named(game, "The Professor").getFirst();
        assertTrue(professor.isRemoved());
        assertEquals(full, giant.getHealth());
        Pos corner = CatacombsWorld.ARENA_CENTER.add(21, 0, 21);
        assertTrue(game.instance().getBlock(corner).air());
        tick(fight, 1_250);
        assertEquals(Block.WATER, game.instance().getBlock(corner));
        giant.damage(hit(Float.MAX_VALUE));
        assertTrue(giant.isDead());
        tick(fight, 45);
        assertTrue(game.instance().getBlock(corner).air());
        assertTrue(named(game, "Rogue Guardian").isEmpty());
    }

    @ParameterizedTest
    @EnumSource(CatacombsMode.class)
    void tenHitsStopTheGigaHeal(CatacombsMode mode) throws Exception {
        CatacombsGame game = new CatacombsGame(CatacombsAPI.floor(CatacombsFloor.FLOOR_THREE, mode), 2);
        game.getReady().get(20, TimeUnit.SECONDS);
        ProfessorFight fight = new ProfessorFight(game);
        tick(fight, 307);
        CatacombsMob healthy = named(game, "Healthy Guardian").getFirst();
        CatacombsMob laser = named(game, "Laser Guardian").getFirst();
        float full = laser.getHealth();
        laser.damage(hit(full / 2));

        tick(fight, 400);
        float before = healthy.getHealth();
        for (int index = 0; index < 10; index++) healthy.damage(hit(1_000));
        assertEquals(mode == CatacombsMode.MASTER ? before : before - 10_000, healthy.getHealth());
        tick(fight, 100);
        assertEquals(full / 2, laser.getHealth());

        tick(fight, 300);
        for (int index = 0; index < 9; index++) healthy.damage(hit(1_000));
        tick(fight, 100);
        assertEquals(full, laser.getHealth());
    }

    @Test
    void theTrapRoomCanBeEnteredUpToItsPit() throws Exception {
        CatacombsGame game = new CatacombsGame(CatacombsAPI.floor(CatacombsFloor.FLOOR_THREE, CatacombsMode.NORMAL), 2);
        game.getReady().get(20, TimeUnit.SECONDS);
        Set<BlockVec> open = walk(game.instance(), game.spawnPosition(), true);
        int crushers = 0;
        for (int x = CatacombsWorld.ORIGIN; x < -40; x++) {
            for (int z = CatacombsWorld.ORIGIN; z < -40; z++) {
                if (!game.instance().getBlock(x, CatacombsWorld.FLOOR_Y + 4, z).compare(Block.IRON_BLOCK)) continue;
                crushers++;
                assertTrue(open.contains(new BlockVec(x, CatacombsWorld.FLOOR_Y + 1, z)));
            }
        }
        assertEquals(2 * 2 * 5, crushers);
    }

    private static List<CatacombsMob> named(CatacombsGame game, String name) {
        return mobs(game.instance()).stream().filter(mob -> !mob.isDead() && mob.getDisplayName().equals(name)).toList();
    }

    @Test
    void rewardChestsHandOutUltimateBooks() {
        for (EnchantmentType type : List.of(EnchantmentType.COMBO, EnchantmentType.NO_PAIN_NO_GAIN,
                EnchantmentType.BANK, EnchantmentType.ULTIMATE_JERRY, EnchantmentType.ULTIMATE_WISE)) {
            CatacombsLoot.Reward reward = new CatacombsLoot.Reward("ENCHANTMENT_" + type.name() + "_1", 1, 0);
            SkyBlockItem book = CatacombsGame.item(reward);
            assertEquals(ItemType.ENCHANTED_BOOK, book.getAttributeHandler().getPotentialType());
            assertEquals(1, book.getAttributeHandler().getEnchantment(type).level());
            assertEquals("Enchanted Book (" + type.getName() + " I)", CatacombsGame.rewardText(reward).plain());
        }
        assertNull(CatacombsGame.item(new CatacombsLoot.Reward("ENCHANTMENT_DOES_NOT_EXIST_1", 1, 0)));
    }

    @ParameterizedTest
    @ValueSource(strings = {"MASTER_SKULL_TIER_2", "SCARFS_STUDIES", "ADAPTIVE_BELT", "STONE_BLADE", "RED_SCARF",
            "MASTER_SKULL_TIER_3", "FIRST_MASTER_STAR", "ADAPTIVE_HELMET", "ADAPTIVE_CHESTPLATE", "ADAPTIVE_LEGGINGS", "ADAPTIVE_BOOTS",
            "SUSPICIOUS_VIAL", "ENCHANTMENT_BANK_2", "ENCHANTMENT_REJUVENATE_2", "ENCHANTMENT_ULTIMATE_JERRY_2",
            "ENCHANTMENT_WISDOM_1", "ENCHANTMENT_LAST_STAND_1"})
    void theDropsOfFloorTwoAndThreeExist(String id) {
        assertNotNull(CatacombsGame.item(new CatacombsLoot.Reward(id, 1, 0)));
    }

    private static void tick(BossFight fight, int ticks) {
        for (int index = 0; index < ticks; index++) fight.tick();
    }

    private static Damage hit(float amount) {
        return new Damage(DamageType.PLAYER_ATTACK, null, null, null, amount);
    }

    private static List<CatacombsMob> mobs(Instance instance) {
        return instance.getEntities().stream().filter(CatacombsMob.class::isInstance).map(CatacombsMob.class::cast).toList();
    }

    /** Columns a player can stand in at floor level, starting from {@code start}. */
    private static Set<BlockVec> walk(Instance instance, Pos start, boolean throughDoors) {
        Set<BlockVec> visited = new HashSet<>();
        Deque<BlockVec> queue = new ArrayDeque<>(List.of(start.asBlockVec()));
        while (!queue.isEmpty()) {
            BlockVec position = queue.poll();
            Block feet = instance.getBlock(position);
            boolean door = DOORS.contains(feet);
            if (!feet.air() && !(door && throughDoors) || !instance.getBlock(position.sub(0, 1, 0)).solid()
                    || position.blockY() != CatacombsWorld.FLOOR_Y + 1 || !visited.add(position)) continue;
            queue.add(position.add(1, 0, 0));
            queue.add(position.add(-1, 0, 0));
            queue.add(position.add(0, 0, 1));
            queue.add(position.add(0, 0, -1));
        }
        return visited;
    }
}
