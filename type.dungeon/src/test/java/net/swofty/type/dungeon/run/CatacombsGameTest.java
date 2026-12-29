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
import net.swofty.dungeons.catacombs.loot.FloorOneLoot;
import net.swofty.commons.skyblock.item.attribute.ItemAttribute;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.dungeons.catacombs.CatacombsAPI;
import net.swofty.dungeons.catacombs.CatacombsFloor;
import net.swofty.dungeons.catacombs.CatacombsMode;
import net.swofty.type.dungeon.entity.CatacombsMob;
import net.swofty.type.dungeon.world.CatacombsWorld;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CatacombsGameTest {
    private static final Set<Block> DOORS = Set.of(Block.INFESTED_CHISELED_STONE_BRICKS, Block.COAL_BLOCK, Block.RED_TERRACOTTA);

    @BeforeAll
    static void initialize() {
        MinecraftServer.init();
        MinecraftServer.getDimensionTypeRegistry().register(Key.key("skyblock:island"),
                DimensionType.builder().ambientLight(1).build());
    }

    @ParameterizedTest
    @EnumSource(value = CatacombsFloor.class, names = {"ENTRANCE", "FLOOR_ONE"})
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
                if (mob.getDisplayName().equals("Bat")) continue;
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

    @Test
    void rewardChestsHandOutUltimateBooks() {
        if (ItemAttribute.getPossibleAttributes().isEmpty()) ItemAttribute.registerItemAttributes();
        for (EnchantmentType type : List.of(EnchantmentType.COMBO, EnchantmentType.NO_PAIN_NO_GAIN,
                EnchantmentType.BANK, EnchantmentType.ULTIMATE_JERRY)) {
            FloorOneLoot.Reward reward = new FloorOneLoot.Reward("ENCHANTMENT_" + type.name() + "_1", 1, 0);
            SkyBlockItem book = CatacombsGame.item(reward);
            assertEquals(ItemType.ENCHANTED_BOOK, book.getAttributeHandler().getPotentialType());
            assertEquals(1, book.getAttributeHandler().getEnchantment(type).level());
            assertEquals("Enchanted Book (" + type.getName() + " I)", CatacombsGame.rewardText(reward).plain());
        }
        assertNull(CatacombsGame.item(new FloorOneLoot.Reward("ENCHANTMENT_DOES_NOT_EXIST_1", 1, 0)));
    }

    private static void tick(BonzoFight fight, int ticks) {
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
