package net.swofty.type.skyblockgeneric.item;

import net.swofty.dungeons.catacombs.CatacombsFloor;
import net.swofty.dungeons.catacombs.CatacombsMode;
import net.swofty.type.skyblockgeneric.dungeon.DungeonRun;
import net.minestom.server.MinecraftServer;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.coordinate.Vec;
import net.minestom.server.entity.EntityType;
import net.minestom.server.entity.LivingEntity;
import net.minestom.server.entity.ai.GoalSelector;
import net.minestom.server.entity.ai.TargetSelector;
import net.minestom.server.entity.damage.Damage;
import net.minestom.server.instance.Instance;
import net.minestom.server.item.ItemStack;
import net.minestom.server.network.packet.server.SendablePacket;
import net.minestom.server.network.player.GameProfile;
import net.minestom.server.network.player.PlayerConnection;
import net.swofty.commons.YamlFileUtils;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.item.attribute.ItemAttribute;
import net.swofty.commons.skyblock.item.attribute.attributes.ItemAttributeMinionData;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.dungeons.catacombs.CatacombsFloor;
import net.swofty.dungeons.catacombs.classes.DungeonClassType;
import net.swofty.type.generic.data.datapoints.DatapointInteger;
import net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointBankData;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentType;
import net.swofty.type.skyblockgeneric.enchantment.SkyBlockEnchantment;
import net.swofty.type.skyblockgeneric.entity.AbilityProjectile;
import net.swofty.type.skyblockgeneric.entity.mob.MobType;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.event.value.events.PlayerDamageMobValueUpdateEvent;
import net.swofty.type.skyblockgeneric.hunting.AttributeRegistry;
import net.swofty.type.skyblockgeneric.item.components.CraftableComponent;
import net.swofty.type.skyblockgeneric.item.components.ItemRequirementsComponent;
import net.swofty.type.skyblockgeneric.item.crafting.ShapedRecipe;
import net.swofty.type.skyblockgeneric.item.events.AbilityIncomingDamageEvent;
import net.swofty.type.skyblockgeneric.event.value.events.PlayerDamagedByMobValueUpdateEvent;
import net.swofty.type.skyblockgeneric.item.events.WeaponPassiveDamageEvent;
import net.swofty.type.skyblockgeneric.item.handlers.ability.AbilityDamage;
import net.swofty.type.skyblockgeneric.event.actions.custom.ActionShadowstepKill;
import net.swofty.type.skyblockgeneric.event.custom.PlayerKilledSkyBlockMobEvent;
import net.swofty.type.skyblockgeneric.item.components.NotFinishedYetComponent;
import net.swofty.type.skyblockgeneric.item.handlers.ability.AbilityRegistry;
import net.swofty.type.skyblockgeneric.item.handlers.ability.RegisteredAbility;
import net.swofty.type.skyblockgeneric.item.handlers.ability.WeaponPassives;
import net.swofty.type.skyblockgeneric.item.handlers.ability.abilities.GorillaTacticsAbility;
import net.swofty.type.skyblockgeneric.item.handlers.ability.abilities.SalvationAbility;
import net.swofty.type.skyblockgeneric.loottable.OtherLoot;
import net.swofty.type.skyblockgeneric.loottable.SkyBlockLootTable;
import net.swofty.type.skyblockgeneric.skill.SkillCategories;
import net.swofty.type.skyblockgeneric.slayer.blaze.BlazeDaggers;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.user.statistics.PlayerStatistics;
import net.swofty.type.skyblockgeneric.user.statistics.TemporaryStatistic;
import org.jetbrains.annotations.Nullable;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.*;

class WeaponBehaviourTest {
    private static final Path ITEMS = Path.of("..", "configuration", "skyblock", "items");
    private static final double MOB_HEALTH = 1_000_000_000;

    private final List<StubMob> mobs = new ArrayList<>();
    private Instance instance;
    private TestPlayer player;

    @BeforeAll
    static void parseItems() throws IOException {
        MinecraftServer.init();
        if (ItemAttribute.getPossibleAttributes().isEmpty()) ItemAttribute.registerItemAttributes();
        loadAttributes();
        for (String file : List.of("weapons.yml", "darkauction.yml", "arrows.yml", "minions.yml", "compactedItems.yml", "crimson.yml",
                "combat/craftable.yml", "combat/blaze_slayer.yml", "combat/drops.yml", "miscellaneous/dungeon.yml")) {
            for (Map<String, Object> config : items(ITEMS.resolve(file).toFile())) {
                assertNotNull(ItemConfigParser.parseItem(config), String.valueOf(config.get("id")));
            }
        }
    }

    /** The registry reads its file relative to the server's folder, not to the module the tests run in. */
    private static void loadAttributes() throws IOException {
        Path shards = Path.of("configuration", "skyblock", "shards.yml");
        if (Files.exists(Path.of("configuration"))) return;
        Files.createDirectories(shards.getParent());
        Files.createSymbolicLink(shards, Path.of("..", "configuration", "skyblock", "shards.yml").toAbsolutePath());
        try {
            assertFalse(AttributeRegistry.values().isEmpty());
        } finally {
            for (Path created = shards; created != null; created = created.getParent()) Files.delete(created);
        }
    }

    @BeforeEach
    void setUp() {
        instance = MinecraftServer.getInstanceManager().createInstanceContainer();
        for (int x = -2; x <= 2; x++) {
            for (int z = -2; z <= 2; z++) instance.loadChunk(x, z).join();
        }
        player = new TestPlayer(instance);
    }

    @AfterEach
    void cleanUp() {
        mobs.forEach(StubMob::remove);
        player.remove();
    }

    @Test
    void emeraldBladeScalesWithTheBankUpToOneBillion() {
        hold(ItemType.EMERALD_BLADE);
        double empty = damageStatistic();
        bank(100_000_000);
        assertEquals(250, damageStatistic() - empty, 0.01);
        bank(50_000_000_000D);
        assertEquals(444.57, damageStatistic() - empty, 0.01);
    }

    @Test
    void necronBladesGrowWithTheCatacombsLevel() {
        SkyBlockItem hyperion = hold(ItemType.HYPERION);
        assertEquals(0, WeaponPassives.statistics(player, hyperion).getOverall(ItemStatistic.INTELLIGENCE));
        while (player.getDungeonData().catacombsLevel() < 5) {
            player.getDungeonData().complete(CatacombsFloor.FLOOR_ONE,
                    DungeonClassType.MAGE, 100, 0);
        }
        int level = player.getDungeonData().catacombsLevel();
        ItemStatistics bonus = WeaponPassives.statistics(player, hyperion);
        assertEquals(level, bonus.getOverall(ItemStatistic.DAMAGE));
        assertEquals(2 * level, bonus.getOverall(ItemStatistic.INTELLIGENCE));
        assertEquals(level, WeaponPassives.statistics(player, new SkyBlockItem(ItemType.SCYLLA)).getOverall(ItemStatistic.CRITICAL_DAMAGE));
        assertEquals(2 * level, WeaponPassives.statistics(player, new SkyBlockItem(ItemType.ASTRAEA)).getOverall(ItemStatistic.DEFENSE));
    }

    @Test
    void necronBladesOnlyHitWithersHarder() {
        hold(ItemType.VALKYRIE);
        assertEquals(150, afterPassives(100, spawn(5, MobType.WITHER)));
        assertEquals(100, afterPassives(100, spawn(5, MobType.UNDEAD)));
    }

    @Test
    void terminatorQuartersTheCritChanceOfEverySource() {
        hold(ItemType.JUJU_SHORTBOW);
        double base = statistic(ItemStatistic.CRITICAL_CHANCE) - 10;
        hold(ItemType.TERMINATOR);
        assertEquals(base / 4, statistic(ItemStatistic.CRITICAL_CHANCE), 1e-6);
    }

    @Test
    void salvationNeedsThreeHitsAndAlwaysCrits() {
        SkyBlockItem terminator = hold(ItemType.TERMINATOR);
        List<StubMob> line = List.of(spawn(4), spawn(8), spawn(12), spawn(16), spawn(20), spawn(24));
        player.soulflow(10);
        var salvation = AbilityRegistry.getAbility("SALVATION");

        SalvationAbility.onArrowHit(player);
        SalvationAbility.onArrowHit(player);
        assertFalse(salvation.execute(player, terminator));
        SalvationAbility.onArrowHit(player);
        assertTrue(salvation.execute(player, terminator));
        assertEquals(9, player.soulflow());
        assertFalse(salvation.execute(player, terminator));

        double critical = statistic(ItemStatistic.DAMAGE) * (1 + statistic(ItemStatistic.STRENGTH) / 100)
                * (1 + statistic(ItemStatistic.CRITICAL_DAMAGE) / 100);
        for (StubMob mob : line.subList(0, 5)) assertEquals(critical, mob.firstHit(), critical * 0.001);
        assertEquals(0, line.get(5).hits.size());
    }

    @Test
    void lastBreathTakesHalfTheDefenseAtMost() {
        StubMob mob = spawn(5);
        mob.defense = 100;
        ItemStatistics attacker = ItemStatistics.builder().withBase(ItemStatistic.DAMAGE, 300D).build();
        assertEquals(150, PlayerStatistics.runPrimaryDamageFormula(attacker, mob.getStatistics(), mob).getKey(), 1e-6);
        for (int hit = 0; hit < 8; hit++) mob.breakDefense();
        assertEquals(200, PlayerStatistics.runPrimaryDamageFormula(attacker, mob.getStatistics(), mob).getKey(), 1e-6);
        AbilityDamage.hit(player, mob, 300);
        assertEquals(200, mob.hits.getLast(), 0.01);
    }

    @Test
    void lividDaggerDoublesCriticalHitsFromBehind() {
        SkyBlockItem dagger = hold(ItemType.LIVID_DAGGER);
        StubMob mob = spawn(5);
        mob.teleport(mob.getPosition().withView(0, 0)).join();
        assertEquals(2, WeaponPassives.criticalMultiplier(dagger, player, mob, true));
        assertEquals(1, WeaponPassives.criticalMultiplier(dagger, player, mob, false));
        mob.teleport(mob.getPosition().withView(180, 0)).join();
        assertEquals(1, WeaponPassives.criticalMultiplier(dagger, player, mob, true));
        assertEquals(1, WeaponPassives.criticalMultiplier(new SkyBlockItem(ItemType.SHADOW_FURY), player, mob, true));
    }

    @Test
    void flowerOfTruthBouncesToThreeEnemiesWithGrowingDamage() {
        SkyBlockItem flower = hold(ItemType.FLOWER_OF_TRUTH);
        player.alwaysCrit();
        player.setHealth(1_000);
        List<StubMob> targets = List.of(spawn(4), spawn(7), spawn(10), spawn(13));
        assertTrue(AbilityRegistry.getAbility("HEAT_SEEKING_ROSE").execute(player, flower));
        assertEquals(900, player.getHealth());
        flyProjectiles();
        double first = targets.getFirst().firstHit();
        assertTrue(first > 0);
        assertEquals(2 * first, targets.get(1).firstHit(), first * 0.001);
        assertEquals(3 * first, targets.get(2).firstHit(), first * 0.001);
        assertEquals(0, targets.get(3).hits.size());

        player.setHealth(100);
        assertFalse(AbilityRegistry.getAbility("HEAT_SEEKING_ROSE").execute(player, flower));
    }

    @Test
    void soulWhipHalvesTheDamageAfterTheThirdEnemy() {
        SkyBlockItem whip = hold(ItemType.SOUL_WHIP);
        player.alwaysCrit();
        List<StubMob> targets = List.of(spawn(2), spawn(4), spawn(9), spawn(11.5), spawn(12.8));
        assertTrue(AbilityRegistry.getAbility("FLAY").execute(player, whip));
        double full = targets.getFirst().firstHit();
        assertEquals(full, targets.get(1).firstHit(), full * 0.001);
        assertEquals(full, targets.get(2).firstHit(), full * 0.001);
        assertEquals(full / 2, targets.get(3).firstHit(), full * 0.001);
        assertEquals(full / 4, targets.get(4).firstHit(), full * 0.001);
    }

    @Test
    void giantsSlamHitsInFrontOfThePlayer() {
        SkyBlockItem sword = hold(ItemType.GIANTS_SWORD);
        StubMob inFront = spawn(12);
        StubMob behind = spawn(-6);
        double expected = 100_000 * (1 + statistic(ItemStatistic.INTELLIGENCE) / 100 * 0.05);
        assertTrue(AbilityRegistry.getAbility("GIANTS_SLAM").execute(player, sword));
        assertEquals(expected, inFront.firstHit(), 1);
        assertEquals(0, behind.hits.size());
        assertEquals(4, statistic(ItemStatistic.SWING_RANGE));
    }

    @Test
    void tacticalInsertionBringsThePlayerBackAndBurnsTenPercent() {
        SkyBlockItem insertion = hold(ItemType.TACTICAL_INSERTION);
        player.setHealth(80);
        StubMob near = spawn(2);
        StubMob far = spawn(9);
        assertTrue(AbilityRegistry.getAbility("GORILLA_TACTICS").execute(player, insertion));
        GorillaTacticsAbility.onDamageDealt(player, 6_000);
        for (int tick = 0; tick <= 60; tick++) player.scheduler().processTick();
        assertEquals(player.getPosition(), player.teleportedTo);
        assertEquals(40, player.getHealth());
        GorillaTacticsAbility.onDamageDealt(player, 6_000);
        for (int tick = 0; tick < 200; tick++) near.scheduler().processTick();
        assertEquals(600, near.hits.stream().mapToDouble(Double::doubleValue).sum(), 0.1);
        assertEquals(6, near.hits.size());
        assertEquals(0, far.hits.size());
    }

    @Test
    void shadowFuryStrikesTheFiveNearestEnemiesAndStaysOutOfWalls() {
        SkyBlockItem fury = hold(ItemType.SHADOW_FURY);
        List<StubMob> targets = List.of(spawn(2), spawn(4), spawn(6), spawn(8), spawn(10), spawn(11.5));
        assertTrue(AbilityRegistry.getAbility("SHADOW_FURY").execute(player, fury));
        for (int tick = 0; tick < 60; tick++) player.scheduler().processTick();
        for (StubMob mob : targets.subList(0, 5)) {
            assertEquals(1, mob.hits.size());
            assertTrue(mob.isFrozen());
        }
        assertEquals(0, targets.get(5).hits.size());
        assertEquals(targets.get(4).getPosition().z() + 1, player.teleportedTo.z(), 1e-6);
    }

    @Test
    void acupunctureDealsItsDamageEverySecond() {
        StubMob mob = spawn(5);
        assertTrue(AbilityRegistry.getAbility("ACUPUNCTURE").execute(player, hold(ItemType.VOODOO_DOLL)));
        for (int tick = 0; tick < 400; tick++) mob.scheduler().processTick();
        assertEquals(11, mob.hits.size());
        assertEquals(1_500, mob.firstHit(), 0.01);
    }

    @Test
    void holyIceBlocksEightyPercentOfTheDamage() {
        assertTrue(AbilityRegistry.getAbility("SPLASH_YO_FACE").execute(player, hold(ItemType.HOLY_ICE)));
        var event = new PlayerDamagedByMobValueUpdateEvent(player, 100F, spawn(3));
        new AbilityIncomingDamageEvent().run(event);
        assertEquals(20, ((Number) event.getValue()).floatValue(), 0.001);
    }

    @Test
    void tubasRefreshOneSharedEffect() {
        double strength = statistic(ItemStatistic.STRENGTH);
        AbilityRegistry.getAbility("HOWL").execute(player, new SkyBlockItem(ItemType.WEIRD_TUBA));
        AbilityRegistry.getAbility("HOWL").execute(player, new SkyBlockItem(ItemType.WEIRD_TUBA));
        assertEquals(strength + 30, statistic(ItemStatistic.STRENGTH));
        AbilityRegistry.getAbility("HOWL_WEIRDER").execute(player, new SkyBlockItem(ItemType.WEIRDER_TUBA));
        assertEquals(strength + 40, statistic(ItemStatistic.STRENGTH));
    }

    @Test
    void fraggedMidasSwordRaisesTheCap() {
        SkyBlockItem sword = new SkyBlockItem(ItemType.MIDAS_SWORD);
        sword.getAttributeHandler().setDarkAuctionPrice(250_000_000);
        sword.getAttributeHandler().setExtraDynamicStatistics(ItemStatistics.builder()
                .withBase(ItemStatistic.DAMAGE, 120D).withBase(ItemStatistic.STRENGTH, 120D).build());
        SkyBlockItem fragged = craft(ItemType.STARRED_MIDAS_SWORD, ItemType.GOLDEN_FRAGMENT, sword);
        double unarmed = damageStatistic();
        hold(fragged);
        assertEquals(170 + 225, damageStatistic() - unarmed, 0.001);
        assertEquals(225, fragged.getAttributeHandler().getExtraDynamicStatistics().getOverall(ItemStatistic.STRENGTH)
                + WeaponPassives.statistics(player, fragged).getOverall(ItemStatistic.STRENGTH));
    }

    @Test
    void shadowstepGoesBehindTheEnemyInSightAndIsReadyAgainAfterAKill() {
        SkyBlockItem dagger = hold(ItemType.SILENT_DEATH);
        assertFalse(dagger.hasComponent(NotFinishedYetComponent.class));
        while (player.getDungeonData().catacombsLevel() < 20) {
            player.getDungeonData().complete(CatacombsFloor.FLOOR_ONE, DungeonClassType.MAGE, 100_000, 0);
        }
        RegisteredAbility shadowstep = AbilityRegistry.getAbility("SHADOWSTEP");
        double strength = statistic(ItemStatistic.STRENGTH);
        spawn(21);
        assertFalse(shadowstep.execute(player, dagger), "out of range");

        StubMob mob = spawn(10);
        player.getAbilityHandler().cast(dagger, shadowstep, null, null);
        assertEquals(mob.getPosition().z() + 1, player.teleportedTo.z(), 0.001);
        assertEquals(strength + 25, statistic(ItemStatistic.STRENGTH));
        assertEquals(60_000, player.getAbilityHandler().getRemainingCooldown(dagger, shadowstep), 5_000);

        new ActionShadowstepKill().run(new PlayerKilledSkyBlockMobEvent(player, mob));
        assertEquals(0, player.getAbilityHandler().getRemainingCooldown(dagger, shadowstep));
        player.getAbilityHandler().cast(dagger, shadowstep, null, null);
        assertEquals(strength + 25, statistic(ItemStatistic.STRENGTH), "the boost does not stack");
    }

    @Test
    void theZombieSoldierCutlassOnlyHealsInDungeons() {
        SkyBlockItem cutlass = hold(ItemType.ZOMBIE_SOLDIER_CUTLASS);
        StubMob mob = spawn(1);
        player.setHealth(50);
        WeaponPassives.afterMeleeHit(player, cutlass, mob, 1, false);
        assertEquals(50, player.getHealth());
        player.dungeonRun = new DungeonRun(UUID.randomUUID(), CatacombsFloor.FLOOR_THREE, CatacombsMode.NORMAL, 0);
        WeaponPassives.afterMeleeHit(player, cutlass, mob, 1, false);
        assertEquals(60, player.getHealth());
    }

    @Test
    void anUpgradedDaggerKeepsItsEnchantments() {
        SkyBlockItem firedust = new SkyBlockItem(ItemType.FIREDUST_DAGGER);
        firedust.getAttributeHandler().addEnchantment(new SkyBlockEnchantment(EnchantmentType.SHARPNESS, 5));
        firedust.getAttributeHandler().setRecombobulated(true);
        ItemStack[] grid = grid();
        grid[4] = stack(ItemType.MOLTEN_POWDER, 8);
        grid[7] = firedust.getItemStack();
        SkyBlockItem kindlebane = recipe(ItemType.BURSTFIRE_DAGGER).getResultOf(grid);
        assertEquals(ItemType.BURSTFIRE_DAGGER, kindlebane.getAttributeHandler().getPotentialType());
        assertEquals(5, kindlebane.getAttributeHandler().getEnchantment(EnchantmentType.SHARPNESS).level());
        assertTrue(kindlebane.getAttributeHandler().isRecombobulated());
        assertEquals(130, kindlebane.getAttributeHandler().getStatistics().getOverall(ItemStatistic.DAMAGE));
        assertNull(recipe(ItemType.BURSTFIRE_DAGGER).getResult().getAttributeHandler().getEnchantment(EnchantmentType.SHARPNESS));
    }

    @Test
    void aFraggedDaggerKeepsItsAttunementAndEnchantments() {
        SkyBlockItem pyrochaos = new SkyBlockItem(ItemType.HEARTFIRE_DAGGER);
        pyrochaos.getAttributeHandler().addEnchantment(new SkyBlockEnchantment(EnchantmentType.SHARPNESS, 7));
        pyrochaos.getAttribute("blaze_attunement").setValue("AURIC");
        ItemStack[] grid = grid();
        grid[1] = grid[4] = stack(ItemType.INFERNO_FRAGMENT, 9);
        grid[6] = grid[8] = stack(ItemType.MOLTEN_POWDER, 64);
        grid[7] = pyrochaos.getItemStack();

        SkyBlockItem fragged = recipe(ItemType.STARRED_HEARTFIRE_DAGGER).getResultOf(grid);

        assertEquals(ItemType.STARRED_HEARTFIRE_DAGGER, fragged.getAttributeHandler().getPotentialType());
        assertTrue(BlazeDaggers.onSecondMode(fragged));
        assertEquals(7, fragged.getAttributeHandler().getEnchantment(EnchantmentType.SHARPNESS).level());
        assertEquals(170, fragged.getAttributeHandler().getStatistics().getOverall(ItemStatistic.DAMAGE));
        assertEquals(85, fragged.getAttributeHandler().getStatistics().getOverall(ItemStatistic.STRENGTH));
    }

    @Test
    void theMagmafishOfTheFiredustLineAreCompactedStepByStep() {
        Map<ItemType, ItemType> compacted = Map.of(ItemType.SILVER_MAGMAFISH, ItemType.MAGMAFISH,
                ItemType.GOLD_MAGMAFISH, ItemType.SILVER_MAGMAFISH);
        compacted.forEach((result, ingredient) -> {
            SkyBlockItem center = recipe(result).getRecipeDisplay()[4];
            assertEquals(ingredient, center.getAttributeHandler().getPotentialType());
            assertEquals(16, center.getAmount());
        });
    }

    @Test
    void voodooDollNeedsAPumpkinMinionOfTierNine() {
        ShapedRecipe recipe = recipe(ItemType.VOODOO_DOLL);
        recipe.init();
        try {
            assertNull(ShapedRecipe.parseShapedRecipe(voodooGrid(8)));
            assertSame(recipe, ShapedRecipe.parseShapedRecipe(voodooGrid(9)));
        } finally {
            ShapedRecipe.CACHED_RECIPES.remove(recipe);
        }
    }

    @Test
    void theWeaponsOfThisPathAreDefinedOnce() throws IOException {
        Set<String> watched = Set.of("DIAMOND_SWORD", "IRON_SWORD", "STONE_SWORD", "MIDAS_SWORD", "REAPER_SCYTHE",
                "SILVER_FANG", "WEIRD_TUBA", "GIANTS_SWORD", "DARK_CLAYMORE", "VOODOO_DOLL", "TACTICAL_INSERTION", "HOLY_ICE");
        Set<String> seen = new HashSet<>();
        for (File file : YamlFileUtils.getYamlFiles(ITEMS.toFile())) {
            for (Map<String, Object> config : items(file)) {
                String id = String.valueOf(config.get("id"));
                if (watched.contains(id)) assertTrue(seen.add(id), id + " again in " + file);
            }
        }
        assertEquals(watched, seen);
    }

    @Test
    void unmetRequirementsAreShownInTheLore() {
        List<String> lines = new SkyBlockItem(ItemType.TERMINATOR).getComponent(ItemRequirementsComponent.class)
                .getRequirements().stream().map(requirement -> requirement.lore().plain()).toList();
        assertEquals(List.of("☠ Requires Enderman Slayer 7."), lines);
        assertEquals("❣ Requires Combat Skill 20.", new SkyBlockItem(ItemType.MIDAS_SWORD)
                .getComponent(ItemRequirementsComponent.class).getRequirements().getFirst().lore().plain());
    }

    private SkyBlockItem craft(ItemType result, ItemType around, SkyBlockItem center) {
        ItemStack[] grid = grid();
        Arrays.fill(grid, new SkyBlockItem(around).getItemStack());
        grid[4] = center.getItemStack();
        return recipe(result).getResultOf(grid);
    }

    private static ItemStack[] voodooGrid(int minionTier) {
        ItemStack[] grid = grid();
        for (int corner : new int[]{0, 2, 6, 8}) grid[corner] = stack(ItemType.FLINT_ARROW, 64);
        grid[1] = stack(ItemType.ENCHANTED_GHAST_TEAR, 32);
        grid[3] = grid[5] = stack(ItemType.ENCHANTED_PUFFERFISH, 1);
        SkyBlockItem minion = new SkyBlockItem(ItemType.PUMPKIN_MINION);
        minion.getAttributeHandler().setMinionData(new ItemAttributeMinionData.MinionData(minionTier, 0));
        grid[4] = minion.getItemStack();
        grid[7] = stack(ItemType.CRYSTALLIZED_HEART, 1);
        return grid;
    }

    private static ItemStack stack(ItemType type, int amount) {
        return new SkyBlockItem(type, amount).getItemStack();
    }

    private static ItemStack[] grid() {
        ItemStack[] grid = new ItemStack[9];
        Arrays.fill(grid, ItemStack.AIR);
        return grid;
    }

    private static ShapedRecipe recipe(ItemType type) {
        return (ShapedRecipe) new SkyBlockItem(type).getComponent(CraftableComponent.class).getRecipes().getFirst();
    }

    private double afterPassives(float damage, SkyBlockMob mob) {
        var event = new PlayerDamageMobValueUpdateEvent(player, damage, mob);
        new WeaponPassiveDamageEvent().run(event);
        return ((Number) event.getValue()).doubleValue();
    }

    private void flyProjectiles() {
        for (int tick = 0; tick < 100; tick++) {
            for (var entity : Set.copyOf(instance.getEntities())) {
                if (entity instanceof AbilityProjectile projectile) projectile.update(tick);
            }
        }
    }

    private SkyBlockItem hold(ItemType type) {
        return hold(new SkyBlockItem(type));
    }

    private SkyBlockItem hold(SkyBlockItem item) {
        player.getInventory().setItemStack(player.getHeldSlot(),
                item.getItemStack());
        return item;
    }

    private void bank(double coins) {
        player.getSkyblockDataHandler().get(SkyBlockDataHandler.Data.BANK_DATA, DatapointBankData.class).getValue().setAmount(coins);
    }

    private double damageStatistic() {
        return statistic(ItemStatistic.DAMAGE);
    }

    private double statistic(ItemStatistic statistic) {
        return player.getStatistics().allStatistics().getOverall(statistic);
    }

    private StubMob spawn(double z, MobType... types) {
        StubMob mob = new StubMob(List.of(types));
        mob.setInstance(instance, new Pos(0.5, 0, 0.5 + z, 180, 0)).join();
        mobs.add(mob);
        return mob;
    }

    @SuppressWarnings("unchecked")
    private static List<Map<String, Object>> items(File file) throws IOException {
        Map<String, Object> root = YamlFileUtils.loadYaml(file);
        Object items = root == null ? null : root.get("items");
        return items == null ? List.of() : (List<Map<String, Object>>) items;
    }

    private static final class StubMob extends SkyBlockMob {
        private final List<MobType> types;
        private final List<Double> hits = new ArrayList<>();
        private double defense;

        private StubMob(List<MobType> types) {
            super(EntityType.ZOMBIE);
            this.types = types;
        }

        private double firstHit() {
            assertFalse(hits.isEmpty(), "mob at " + getPosition() + " was not hit");
            return hits.getFirst();
        }

        @Override
        public boolean damage(Damage damage) {
            hits.add((double) damage.getAmount());
            return true;
        }

        @Override public String getDisplayName() { return "Stub"; }
        @Override public Integer getLevel() { return 1; }
        @Override public List<GoalSelector> getGoalSelectors() { return List.of(); }
        @Override public List<TargetSelector> getTargetSelectors() { return List.of(); }
        @Override public ItemStatistics getBaseStatistics() {
            return ItemStatistics.builder().withBase(ItemStatistic.HEALTH, MOB_HEALTH)
                    .withBase(ItemStatistic.DEFENSE, defense).build();
        }
        @Override public SkyBlockLootTable getLootTable() { return null; }
        @Override public SkillCategories getSkillCategory() { return SkillCategories.COMBAT; }
        @Override public long damageCooldown() { return 500; }
        @Override public OtherLoot getOtherLoot() { return null; }
        @Override public List<MobType> getMobTypes() { return types == null ? List.of() : types; }
    }

    private static final class TestPlayer extends SkyBlockPlayer {
        private final Instance testInstance;
        private SkyBlockDataHandler dataHandler;
        private float health = 100;
        private Pos teleportedTo;
        private DungeonRun dungeonRun;

        /** Everything but the sources that read their configuration relative to the server's folder. */
        private final PlayerStatistics statistics = new PlayerStatistics(this) {
            @Override
            public ItemStatistics allStatistics(SkyBlockPlayer causer, LivingEntity enemy) {
                ItemStatistics worn = ItemStatistics.add(mainHandStatistics(causer, enemy), ItemStatistic.getOfAllBaseValues());
                return ItemStatistics.add(worn, getDisplayableActiveEffects().stream()
                        .map(TemporaryStatistic::getStatistics).reduce(ItemStatistics.empty(), ItemStatistics::add));
            }
        };

        private TestPlayer(Instance instance) {
            super(new GameProfile(UUID.randomUUID(), "WeaponTest"), new PlayerConnection() {
                @Override
                public void sendPacket(SendablePacket packet) {
                }

                @Override
                public SocketAddress getRemoteAddress() {
                    return new InetSocketAddress(0);
                }
            });
            this.testInstance = instance;
        }

        @Override
        public DungeonRun getDungeonRun() {
            return dungeonRun;
        }

        private void alwaysCrit() {
            getStatistics().boostStatistic(TemporaryStatistic.builder()
                    .withStatistics(ItemStatistics.builder().withBase(ItemStatistic.CRITICAL_CHANCE, 1000D).build())
                    .withExpirationInMs(60_000).withDisplayName("Test").build());
        }

        /** Detached from its owner, or spending it would be written to the database. */
        private void soulflow(int amount) {
            getSkyblockDataHandler().get(SkyBlockDataHandler.Data.SOULFLOW, DatapointInteger.class)
                    .setUser(null).setValue(amount);
        }

        private int soulflow() {
            return getSkyblockDataHandler().get(SkyBlockDataHandler.Data.SOULFLOW,
                    DatapointInteger.class).getValue();
        }

        @Override
        public SkyBlockDataHandler getSkyblockDataHandler() {
            if (dataHandler == null) dataHandler = SkyBlockDataHandler.initUserWithDefaultData(getUuid(), UUID.randomUUID());
            return dataHandler;
        }

        @Override
        public Instance getInstance() {
            return testInstance;
        }

        @Override
        public CompletableFuture<Void> teleport(Pos position, Vec velocity, long @Nullable [] chunks, int flags, boolean confirm) {
            teleportedTo = position;
            return CompletableFuture.completedFuture(null);
        }

        @Override
        public Pos getPosition() {
            return new Pos(0.5, 0, 0.5, 0, 0);
        }

        @Override
        public PlayerStatistics getStatistics() {
            return statistics;
        }

        @Override
        public float getHealth() {
            return health;
        }

        @Override
        public void setHealth(float health) {
            this.health = health;
        }

        @Override
        public float getMana() {
            return 10_000;
        }
    }
}
