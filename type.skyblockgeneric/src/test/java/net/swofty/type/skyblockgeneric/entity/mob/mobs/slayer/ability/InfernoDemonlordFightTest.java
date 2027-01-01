package net.swofty.type.skyblockgeneric.entity.mob.mobs.slayer.ability;

import net.swofty.type.skyblockgeneric.item.handlers.pet.WispPets;
import net.swofty.commons.skyblock.item.Rarity;
import net.swofty.type.skyblockgeneric.item.pet.PetTestPlayer;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointPetData;
import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import net.minestom.server.MinecraftServer;
import net.minestom.server.coordinate.Point;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.coordinate.Vec;
import net.minestom.server.entity.Player;
import net.minestom.server.entity.damage.Damage;
import net.minestom.server.entity.damage.DamageType;
import net.minestom.server.instance.InstanceContainer;
import net.minestom.server.instance.block.Block;
import net.minestom.server.item.ItemStack;
import net.minestom.server.network.packet.server.SendablePacket;
import net.minestom.server.network.player.GameProfile;
import net.minestom.server.network.player.PlayerConnection;
import net.minestom.server.world.DimensionType;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.item.attribute.ItemAttribute;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.entity.mob.MobType;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.slayer.InfernoDemonMob;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.slayer.SlayerBossMob;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.slayer.SlayerBossProfile;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.slayer.SlayerTier;
import net.swofty.type.skyblockgeneric.slayer.SlayerTierDefinition;
import net.swofty.type.skyblockgeneric.slayer.SlayerType;
import net.swofty.type.skyblockgeneric.slayer.blaze.Attunement;
import net.swofty.type.skyblockgeneric.slayer.blaze.FirePillar;
import net.swofty.type.skyblockgeneric.slayer.blaze.FirePits;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.user.statistics.PlayerStatistics;
import net.swofty.type.skyblockgeneric.utility.HitType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InfernoDemonlordFightTest {
    private static final int FLOOR = 39;
    private static final Pos ARENA = new Pos(0.5, FLOOR + 1, 0.5);
    private static final double[] HEALTH = {2_500_000, 10_000_000, 45_000_000, 150_000_000};
    private static final int[] LEVEL = {436, 551, 695, 825};

    private final List<SlayerBossMob> bosses = new ArrayList<>();
    private Arena arena;
    private TestPlayer owner;

    @BeforeAll
    static void initialize() {
        MinecraftServer.init();
        if (ItemAttribute.getPossibleAttributes().isEmpty()) ItemAttribute.registerItemAttributes();
    }

    @BeforeEach
    void createArena() {
        arena = new Arena();
        MinecraftServer.getInstanceManager().registerInstance(arena);
        for (int x = -4; x <= 4; x++) {
            for (int z = -4; z <= 4; z++) {
                arena.loadChunk(x, z).join();
            }
        }
        owner = new TestPlayer(arena, ARENA.add(3, 0, 0));
    }

    @AfterEach
    void cleanup() {
        bosses.forEach(SlayerBossMob::despawnBoss);
    }

    @ParameterizedTest
    @EnumSource(value = SlayerTier.class, names = "V", mode = EnumSource.Mode.EXCLUDE)
    void splitsAtEachThresholdAndCanBeKilledAfterwards(SlayerTier tier) {
        SlayerBossMob boss = spawn(tier, ARENA);
        InfernoDemonlordAbility ability = ability(boss);
        double max = HEALTH[tier.number() - 1];
        double[] thresholds = tier.number() >= 3 ? new double[]{max * 2 / 3, max / 3} : new double[]{max / 2};

        tick(boss, 1);
        assertNull(ability.split(), "a full health boss does not split");
        for (double threshold : thresholds) {
            hit(boss, max);
            assertEquals(threshold, boss.getHealth(), 1, "one huge hit stops at the threshold");
            tick(boss, 1);
            Demonsplit split = ability.split();
            assertNotNull(split);
            assertFalse(boss.isAutoViewable());
            assertFalse(hit(boss, max), "the boss is out of reach while its demons fight");

            killDemons(boss, split);
            tick(boss, 1);
            assertNull(ability.split());
            assertFalse(boss.isAutoViewable(), "it takes a moment to come back");
            tick(boss, InfernoDemonlordAbility.REFORM_TICKS);
            assertTrue(boss.isAutoViewable());
            assertFalse(boss.isFrozen());
        }
        hit(boss, max);
        assertTrue(boss.isDead());
    }

    @Test
    void tierOneTyphoeusWaitsUntilQuaziiIsDead() {
        SlayerBossMob boss = spawn(SlayerTier.I, ARENA);
        Demonsplit split = split(boss);
        assertNull(split.quazii().getShield());
        assertTrue(split.typhoeus().isImmune());
        assertFalse(hit(split.typhoeus(), 1_000_000));

        hit(split.quazii(), 1_000_000);
        assertTrue(split.quazii().isDead());
        tick(boss, 1);
        assertFalse(split.typhoeus().isImmune());
        assertTrue(hit(split.typhoeus(), 1_000));
    }

    @Test
    void attunementChangesHandTheTurnToTheOtherDemon() {
        SlayerBossMob boss = spawn(SlayerTier.II, ARENA);
        Demonsplit split = split(boss);
        InfernoDemonMob quazii = split.quazii();
        InfernoDemonMob typhoeus = split.typhoeus();

        assertEquals(Attunement.SPIRIT, quazii.getShield().current());
        strikeEightTimes(quazii, Attunement.SPIRIT);
        assertTrue(quazii.isImmune());
        assertFalse(typhoeus.isImmune());
        assertEquals(Attunement.CRYSTAL, quazii.getShield().current());

        assertEquals(Attunement.ASHEN, typhoeus.getShield().current());
        strikeEightTimes(typhoeus, Attunement.ASHEN);
        assertFalse(quazii.isImmune());
        assertTrue(typhoeus.isImmune());

        // With Quazii gone Typhoeus keeps the turn whatever his shield does.
        hit(quazii, 10_000_000);
        tick(boss, 1);
        strikeEightTimes(typhoeus, Attunement.AURIC);
        assertFalse(typhoeus.isImmune());
    }

    @Test
    void immolateRisesWithLostHealthAndSparesBystanders() {
        SlayerBossMob boss = spawn(SlayerTier.II, ARENA);
        TestPlayer bystander = new TestPlayer(arena, ARENA.add(-3, 0, 0));
        tick(boss, 20);
        assertEquals(List.of(65F), owner.damageTaken);

        hit(boss, 4_000_000);
        tick(boss, 20);
        assertEquals(List.of(65F, 130F), owner.damageTaken);
        assertTrue(bystander.damageTaken.isEmpty());

        boss.damage(HitType.ENCHANTMENT.mark(new Damage(DamageType.PLAYER_ATTACK, bystander, bystander, null, 1)));
        tick(boss, 20);
        assertEquals(List.of(130F), bystander.damageTaken);
    }

    @Test
    void ignoredPillarExplodesForFightersOnly() {
        SlayerBossMob boss = spawn(SlayerTier.II, ARENA);
        TestPlayer bystander = new TestPlayer(arena, ARENA.add(-3, 0, 0));
        FirePillar pillar = pillar(boss);
        owner.damageTaken.clear();
        tick(boss, FirePillar.SECONDS * 20 - 1);
        assertTrue(ability(boss).pillars().contains(pillar));
        assertTrue(owner.damageTaken.stream().noneMatch(damage -> damage > 1_000));
        tick(boss, 1);
        assertTrue(ability(boss).pillars().isEmpty());
        assertTrue(owner.damageTaken.contains(TestPlayer.MAX_HEALTH * 1000));
        assertTrue(bystander.damageTaken.isEmpty());
        assertTrue(blocks(Block.ORANGE_CONCRETE).isEmpty());
    }

    @Test
    void eightClicksBreakAPillarOneBlockEveryTwo() {
        SlayerBossMob boss = spawn(SlayerTier.II, ARENA);
        pillar(boss);
        for (int hits = 1; hits <= FirePillar.HITS; hits++) {
            Point lowest = blocks(Block.ORANGE_CONCRETE).stream()
                .min(java.util.Comparator.comparingDouble(Point::y)).orElseThrow();
            assertTrue(FirePillar.hit(arena, lowest));
            assertEquals(FirePillar.HEIGHT - hits / 2, blocks(Block.ORANGE_CONCRETE).size());
        }
        tick(boss, FirePillar.SECONDS * 20);
        assertTrue(owner.damageTaken.stream().noneMatch(damage -> damage > 1_000));
    }

    @Test
    void aSummonedWispSoftensImmolateAndBreaksPillarsTwiceAsFast() throws Exception {
        PetTestPlayer.loadItems();
        SkyBlockItem wisp = PetTestPlayer.pet(ItemType.SUBZERO_WISP_PET, Rarity.LEGENDARY, 100);
        wisp.getAttributeHandler().getPetData().setBlazeKills(200_000);
        owner.pets.addPet(wisp);
        SlayerBossMob boss = spawn(SlayerTier.II, ARENA);
        tick(boss, 20);
        owner.pets.setEnabled(ItemType.SUBZERO_WISP_PET, true);
        tick(boss, 20);
        assertEquals(List.of(65F, 65F / 1.6F), owner.damageTaken);

        pillar(boss);
        for (int clicks = 1; clicks <= FirePillar.HITS / 2; clicks++) {
            Point lowest = blocks(Block.ORANGE_CONCRETE).stream()
                .min(java.util.Comparator.comparingDouble(Point::y)).orElseThrow();
            for (int hits = WispPets.firePillarHits(owner); hits > 0; hits--) assertTrue(FirePillar.hit(arena, lowest));
            assertEquals(FirePillar.HEIGHT - clicks, blocks(Block.ORANGE_CONCRETE).size());
        }
    }

    @Test
    void tierOneThrowsNoPillarsAndOpensNoPits() {
        SlayerBossMob boss = spawn(SlayerTier.I, ARENA);
        Demonsplit split = split(boss);
        assertTrue(ability(boss).pits().isEmpty());
        killDemons(boss, split);
        tick(boss, 1 + InfernoDemonlordAbility.REFORM_TICKS + InfernoDemonlordAbility.PILLAR_INTERVAL_TICKS);
        assertFalse(ability(boss).charging());
        assertTrue(ability(boss).pits().isEmpty());
    }

    @Test
    void pitsWarnThenBurnThenGiveTheFloorBack() {
        SlayerBossMob boss = spawn(SlayerTier.III, ARENA);
        split(boss);
        owner.damageTaken.clear();
        assertFalse(blocks(Block.ORANGE_TERRACOTTA).isEmpty());
        assertTrue(blocks(Block.ORANGE_TERRACOTTA).size() <= 25);
        tick(boss, FirePits.WARN_TICKS - 1);
        assertTrue(blocks(Block.FIRE).isEmpty());
        assertFalse(owner.damageTaken.contains(950F));
        tick(boss, 1);
        assertFalse(blocks(Block.FIRE).isEmpty());
        assertTrue(owner.damageTaken.contains(950F), "one pit always opens under the player");
        tick(boss, FirePits.BURN_TICKS);
        assertTrue(blocks(Block.FIRE).isEmpty());
        assertTrue(blocks(Block.ORANGE_TERRACOTTA).isEmpty());
    }

    @Test
    void bossesOnlyCleanUpTheirOwnBlocks() {
        SlayerBossMob first = spawn(SlayerTier.III, ARENA);
        SlayerBossMob second = spawn(SlayerTier.III, ARENA.add(2, 0, 2));
        split(first);
        Set<Point> firstPits = blocks(Block.ORANGE_TERRACOTTA);
        split(second);

        second.despawnBoss();
        assertEquals(firstPits, blocks(Block.ORANGE_TERRACOTTA));
        first.despawnBoss();
        assertTrue(blocks(Block.ORANGE_TERRACOTTA).isEmpty());
    }

    @Test
    void despawningMidSplitTakesTheDemonsAlong() {
        SlayerBossMob boss = spawn(SlayerTier.IV, ARENA);
        Demonsplit split = split(boss);
        boss.despawnBoss();
        assertTrue(split.quazii().isRemoved());
        assertTrue(split.typhoeus().isRemoved());
        assertTrue(boss.isRemoved());
    }

    @Test
    void beamReachesBothWaysButNotPastItsLengthOrOverhead() {
        Pos centre = new Pos(0, 41.2, 0);
        assertTrue(Demonsplit.beamTouches(centre, 0, new Pos(3, 40, 0)));
        assertTrue(Demonsplit.beamTouches(centre, 0, new Pos(-3, 40, 0)));
        assertTrue(Demonsplit.beamTouches(centre, 90, new Pos(0, 40, 3)));
        assertFalse(Demonsplit.beamTouches(centre, 0, new Pos(0, 40, 3)));
        assertFalse(Demonsplit.beamTouches(centre, 0, new Pos(5, 40, 0)));
        assertFalse(Demonsplit.beamTouches(centre, 0, new Pos(3, 42, 0)));
    }

    @Test
    void beamHurtsAndHealsQuaziiFromTierThree() {
        SlayerBossMob boss = spawn(SlayerTier.III, ARENA);
        Demonsplit split = split(boss);
        InfernoDemonMob quazii = split.quazii();
        hit(quazii, 3_000_000);
        assertEquals(2_000_000, quazii.getHealth());
        owner.position = quazii.getPosition().add(2, 0, 0);
        owner.damageTaken.clear();
        // Half a turn brings the beam past every side once.
        for (int i = 0; i < 60 && !owner.damageTaken.contains(1_500F); i++) {
            tick(boss, 1);
        }
        assertTrue(owner.damageTaken.contains(1_500F));
        assertEquals(3_000_000, quazii.getHealth());
    }

    @Test
    void typhoeusLeavesABurningTrailOnTierFour() {
        SlayerBossMob boss = spawn(SlayerTier.IV, ARENA);
        // Far enough away that no fire pit opens under the demons.
        owner.position = ARENA.add(20, 0, 0);
        InfernoDemonMob typhoeus = split(boss).typhoeus();
        tick(boss, 1);
        assertEquals(Block.FIRE.id(), arena.getBlock(typhoeus.getPosition()).id());

        owner.position = typhoeus.getPosition();
        owner.damageTaken.clear();
        tick(boss, 20);
        assertEquals(1, owner.damageTaken.stream().filter(damage -> damage == 1_350F).count());
    }

    @Test
    void burningVengeanceRepeatsTheLastEightStrikes() {
        SlayerBossMob boss = spawn(SlayerTier.II, ARENA);
        strikeEightTimes(boss, Attunement.ASHEN);
        assertEquals(9_992_000, boss.getHealth());
        tick(boss, 119);
        assertEquals(9_992_000, boss.getHealth());
        tick(boss, 1);
        assertEquals(9_984_000, boss.getHealth());
    }

    private SlayerBossMob spawn(SlayerTier tier, Pos at) {
        int index = tier.number() - 1;
        SlayerBossMob boss = SlayerBossMob.create(owner.getUuid(), "Tester", new SlayerBossProfile(
            SlayerType.INFERNO_DEMONLORD,
            new SlayerTierDefinition(tier, 0, 1, 0, LEVEL[index], HEALTH[index], 100, 130, 0, Optional.empty(), 180, 0),
            List.of(MobType.INFERNAL), SlayerType.INFERNO_DEMONLORD.entityType()));
        boss.setInstance(arena, at).join();
        bosses.add(boss);
        return boss;
    }

    /** Brings the boss to its next split. */
    private Demonsplit split(SlayerBossMob boss) {
        hit(boss, 1_000_000_000);
        tick(boss, 1);
        Demonsplit split = ability(boss).split();
        assertNotNull(split);
        return split;
    }

    /** Takes a tier II boss through its split and on until its first pillar stands. */
    private FirePillar pillar(SlayerBossMob boss) {
        killDemons(boss, split(boss));
        tick(boss, 1 + InfernoDemonlordAbility.REFORM_TICKS);
        tick(boss, InfernoDemonlordAbility.PILLAR_INTERVAL_TICKS - 2);
        assertFalse(ability(boss).charging());
        tick(boss, 3);
        assertTrue(ability(boss).charging());
        for (int i = 0; i < InfernoDemonlordAbility.PILLAR_CHARGE_TICKS + 20 && ability(boss).pillars().isEmpty(); i++) {
            tick(boss, 1);
        }
        assertEquals(1, ability(boss).pillars().size());
        assertEquals(FirePillar.HEIGHT, blocks(Block.ORANGE_CONCRETE).size());
        return ability(boss).pillars().getFirst();
    }

    private static void killDemons(SlayerBossMob boss, Demonsplit split) {
        hit(split.quazii(), 100_000_000);
        tick(boss, 1);
        hit(split.typhoeus(), 100_000_000);
        assertTrue(split.quazii().isDead());
        assertTrue(split.typhoeus().isDead());
    }

    private void strikeEightTimes(SkyBlockMob demon, Attunement attunement) {
        SkyBlockItem dagger = new SkyBlockItem(attunement == Attunement.ASHEN || attunement == Attunement.AURIC
            ? ItemType.FIREDUST_DAGGER : ItemType.MAWDUST_DAGGER);
        dagger.getAttribute("blaze_attunement").setValue(attunement.name());
        owner.held = dagger.getItemStack();
        for (int i = 0; i < 8; i++) {
            float before = demon.getHealth();
            assertTrue(demon.damage(HitType.MELEE.mark(new Damage(DamageType.PLAYER_ATTACK, owner, owner, null, 1_000))));
            assertEquals(before - 1_000, demon.getHealth(), "a strike on the right attunement does full damage");
        }
    }

    private static boolean hit(SkyBlockMob mob, double amount) {
        return mob.damage(HitType.ENCHANTMENT.mark(new Damage(DamageType.PLAYER_ATTACK, null, null, null, (float) amount)));
    }

    private static void tick(SlayerBossMob boss, int ticks) {
        for (int i = 0; i < ticks; i++) {
            boss.scheduler().processTick();
        }
    }

    private static InfernoDemonlordAbility ability(SlayerBossMob boss) {
        return (InfernoDemonlordAbility) boss.getAbility();
    }

    private Set<Point> blocks(Block block) {
        Set<Point> found = new HashSet<>();
        for (int x = -20; x <= 20; x++) {
            for (int y = FLOOR; y <= FLOOR + 6; y++) {
                for (int z = -20; z <= 20; z++) {
                    if (arena.getBlock(x, y, z).compare(block)) {
                        found.add(new Vec(x, y, z));
                    }
                }
            }
        }
        return found;
    }

    private static final class Arena extends InstanceContainer {
        private final Set<Player> players = new HashSet<>();

        private Arena() {
            super(UUID.randomUUID(), DimensionType.OVERWORLD);
            setGenerator(unit -> unit.modifier().fillHeight(FLOOR - 4, FLOOR + 1, Block.NETHERRACK));
        }

        @Override
        public Set<Player> getPlayers() {
            return players == null ? Set.of() : players;
        }
    }

    private static final class TestPlayer extends SkyBlockPlayer {
        private static final float MAX_HEALTH = 2_000;
        private final List<Float> damageTaken = new ArrayList<>();
        private Pos position;
        private ItemStack held = ItemStack.AIR;
        private final DatapointPetData.UserPetData pets = new DatapointPetData.UserPetData();

        private TestPlayer(Arena arena, Pos position) {
            super(new GameProfile(UUID.randomUUID(), "BlazeFightTest"), new PlayerConnection() {
                @Override
                public void sendPacket(SendablePacket packet) {
                }

                @Override
                public SocketAddress getRemoteAddress() {
                    return new InetSocketAddress(0);
                }
            });
            this.position = position;
            arena.players.add(this);
        }

        @Override
        public Pos getPosition() {
            return position == null ? Pos.ZERO : position;
        }

        @Override
        public ItemStack getItemInMainHand() {
            return held == null ? ItemStack.AIR : held;
        }

        @Override
        public DatapointPetData.UserPetData getPetData() {
            return pets;
        }

        @Override
        public float getMaxHealth() {
            return MAX_HEALTH;
        }

        @Override
        public PlayerStatistics getStatistics() {
            return new PlayerStatistics(this) {
                @Override
                public ItemStatistics allStatistics() {
                    return ItemStatistics.empty();
                }
            };
        }

        @Override
        public boolean damage(Damage damage) {
            damageTaken.add(damage.getAmount());
            return true;
        }
    }
}
