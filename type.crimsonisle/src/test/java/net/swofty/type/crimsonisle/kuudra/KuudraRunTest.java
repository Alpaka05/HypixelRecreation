package net.swofty.type.crimsonisle.kuudra;

import net.kyori.adventure.key.Key;
import net.minestom.server.MinecraftServer;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.entity.Entity;
import net.minestom.server.entity.damage.Damage;
import net.minestom.server.entity.damage.DamageType;
import net.minestom.server.instance.block.Block;
import net.minestom.server.world.DimensionType;
import net.swofty.commons.YamlFileUtils;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.item.attribute.ItemAttribute;
import net.swofty.commons.text.TextBody;
import net.swofty.type.crimsonisle.TypeCrimsonIsleLoader;
import net.swofty.type.generic.HypixelConst;
import net.swofty.type.skyblockgeneric.crimson.CrimsonEssencePerk;
import net.swofty.type.skyblockgeneric.crimson.CrimsonFaction;
import net.swofty.type.skyblockgeneric.crimson.CrimsonIsleService;
import net.swofty.type.skyblockgeneric.crimson.KuudraProgress;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointCrimsonIsle.CrimsonIsleData;
import net.swofty.type.skyblockgeneric.item.ItemConfigParser;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.set.KuudraTier;
import net.swofty.type.skyblockgeneric.item.upgrade.Essence;
import net.swofty.type.skyblockgeneric.levels.SkyBlockLevelCause;
import net.swofty.type.skyblockgeneric.levels.SkyBlockLevelRequirement;
import net.swofty.type.skyblockgeneric.levels.causes.FixedLevelCause;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.function.BooleanSupplier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Plays whole fights by driving the tick of the run and the input of the players by hand. */
class KuudraRunTest {
    private final List<KuudraTestPlayer> players = new ArrayList<>();
    private KuudraRun run;

    @BeforeAll
    @SuppressWarnings("unchecked")
    static void initialize() throws Exception {
        MinecraftServer.init();
        MinecraftServer.getDimensionTypeRegistry().register(Key.key("skyblock:island"), DimensionType.builder().ambientLight(1).build());
        HypixelConst.setTypeLoader(new TypeCrimsonIsleLoader());
        HypixelConst.setEventHandler(MinecraftServer.getGlobalEventHandler());
        SkyBlockLevelRequirement.loadFromYaml();
        if (ItemAttribute.getPossibleAttributes().isEmpty()) ItemAttribute.registerItemAttributes();
        for (String file : List.of("kuudra.yml", "crimson_faction_shop.yml")) {
            List<Map<String, Object>> items = (List<Map<String, Object>>) YamlFileUtils
                    .loadYaml(new File("configuration/skyblock/items/" + file)).get("items");
            items.forEach(item -> assertNotNull(ItemConfigParser.parseItem(item), String.valueOf(item.get("id"))));
        }
        for (KuudraTier tier : KuudraTier.values()) {
            SkyBlockLevelCause.getCauses().put("kuudra-" + tier.name(), new FixedLevelCause(tier.getSkyBlockXp()));
        }
    }

    @AfterEach
    void unload() {
        players.forEach(KuudraTestPlayer::unload);
    }

    @Test
    void basicTierAloneFromElleToThePaidChest() throws Exception {
        start(KuudraTier.BASIC, 1);
        KuudraTestPlayer player = players.getFirst();
        assertTrue(KuudraArena.fromCenter(player.position) < KuudraArena.PLATFORM_RADIUS, "saved from the collapsing bridge");
        assertTrue(run.instance().getBlock(-102, 78, -160).air());

        assertTrue(run.getBody().getBoundingBox().width() > 15, "big enough to be hit from the platform");
        hitKuudra(player, 1e9);
        assertEquals(KuudraBody.POINTS, run.getBody().getHealth());
        assertEquals(1, player.count("Damaging Kuudra directly is futile."));

        recoverSupplies(player);
        assertEquals(1, player.count("(6/6)"));
        buildBallista(player);
        tick(41);
        assertEquals(1, player.count("The Ballista is finally ready!"));

        int fuelings = 0;
        while (run.isFighting()) {
            loadFuel(player);
            fuelings++;
            emptyBallista(player);
        }
        assertEquals(2, fuelings);
        assertEquals(1, player.count("KUUDRA DOWN!"));
        assertEquals(1, KuudraTier.BASIC.countCompletions(player));
        assertTrue(crimson(player).getHighestKuudraWave(KuudraTier.BASIC) > 0);

        KuudraMember member = run.member(player);
        run.claim(member, true);
        assertEquals(1, player.count("You need a Kuudra Key to open this chest!"));
        player.items.put(ItemType.KUUDRA_TIER_KEY, 1);
        run.claim(member, true);
        run.claim(member, false);
        assertEquals(0, player.items.get(ItemType.KUUDRA_TIER_KEY));
        assertTrue(player.items.get(ItemType.KUUDRA_TEETH) >= 1);
        assertEquals(80, Essence.CRIMSON.get(player));
        assertTrue(player.getHuntingData().getShards().values().stream().mapToInt(Integer::intValue).sum() >= 1);
        assertEquals(1, player.count("You can't open another chest!"));

        run.sendBack(player);
        assertTrue(player.broughtBack);
        assertTrue(run.disposeIfEmpty());
    }

    @Test
    void burningTierNeedsAStunFromInside() throws Exception {
        start(KuudraTier.BURNING, 2);
        KuudraTestPlayer player = players.getFirst();
        recoverSupplies(player);
        buildBallista(player);
        loadFuel(player);

        float before = run.getBody().getHealth();
        shootBallista(player);
        assertTrue(before - run.getBody().getHealth() < 1_000, "a Kuudra who is not stunned hardly takes damage");
        assertTrue(run.getBody().isSubmerged());
        tickUntil(300, () -> !run.getBody().isSubmerged());

        player.position = KuudraArena.CONSUMPTION_ZONE;
        tick(61);
        KuudraMember member = run.member(player);
        assertTrue(member.isInStomach());
        assertEquals(1, players.getLast().count("First has been eaten by Kuudra!"));
        minePod(player);
        assertEquals(1, players.getLast().count("First destroyed one of Kuudra's pods!"));
        assertFalse(member.isInStomach());

        before = run.getBody().getHealth();
        shootBallista(player);
        assertEquals(KuudraBody.POINTS / 8, before - run.getBody().getHealth(), 1);
    }

    @Test
    void infernalTierEndsInTheLair() throws Exception {
        start(KuudraTier.INFERNAL, 2);
        KuudraTestPlayer player = players.getFirst();
        recoverSupplies(player);
        buildBallista(player);
        run.onKuudraStunned();
        hitKuudra(player, 1e12);
        assertEquals(KuudraBody.LAIR_POINTS + 1, run.getBody().getHealth(), 0.01, "the final blow is left to the Ballista");
        loadFuel(player);
        run.onKuudraStunned();
        shootBallista(player);
        tickUntil(400, () -> player.position.y() < 10);
        assertTrue(run.isInLair());
        tickUntil(100, () -> !run.getBody().isSubmerged());

        KuudraTestPlayer second = players.getLast();
        second.kill();
        assertEquals(1, player.count("Second was FINAL KILLED by Kuudra!"));
        tick(500);
        assertTrue(second.isGhost(), "a final kill is not undone by waiting");
        KuudraMember support = run.member(player);
        support.setTokens(800);
        run.chooseRoute(support, KuudraPerk.Route.SUPPORT);
        run.buyItem(support, KuudraItem.REVIVE_FINAL_KILLED);
        assertFalse(second.isGhost());
        assertEquals(0, support.getTokens());

        hitKuudra(player, 120_000_000);
        assertEquals(KuudraBody.LAIR_POINTS / 2, run.getBody().getHealth(), 1);
        second.kill();
        assertTrue(second.isGhost());
        hitKuudra(player, 121_000_000);
        tick(1);
        assertEquals(1, player.count("KUUDRA DOWN!"));
        assertFalse(second.isGhost());
        assertTrue(second.position.distance(KuudraArena.LAIR) < 10, "the chests stand in the lair");
        assertEquals(1 + 2 + 3 + 4 + 5, KuudraProgress.collection(player));
    }

    @Test
    void ghostsRespawnButAWipeOnlyLeavesTheFreeChest() throws Exception {
        start(KuudraTier.BASIC, 2);
        KuudraTestPlayer first = players.getFirst();
        KuudraTestPlayer second = players.getLast();
        first.kill();
        assertTrue(first.isGhost());
        assertTrue(run.isFighting());
        tickUntil(401, () -> !first.isGhost());

        run.member(first).setAutoRevives(1);
        first.kill();
        assertFalse(first.isGhost());
        first.kill();
        second.kill();
        assertFalse(run.isFighting());
        assertEquals(1, first.count("DEFEAT"));
        assertEquals(0, KuudraTier.BASIC.countCompletions(first));
        KuudraMember member = run.member(first);
        first.items.put(ItemType.KUUDRA_TIER_KEY, 1);
        run.claim(member, true);
        assertEquals(1, first.items.get(ItemType.KUUDRA_TIER_KEY));
        run.claim(member, false);
        assertTrue(Essence.CRIMSON.get(first) >= 1);
    }

    @Test
    void cratesSlipAwayFromMovingAndWoundedPlayers() throws Exception {
        start(KuudraTier.BASIC, 1);
        KuudraTestPlayer player = players.getFirst();
        KuudraCrate crate = pullIn(player);
        run.onInteract(player, crate.getHitbox());
        tick(10);
        player.position = player.position.add(1, 0, 0);
        tick(1);
        assertEquals(1, player.count("You moved and the Chest slipped out of your hands!"));

        pickUp(player, crate);
        KuudraMember member = run.member(player);
        assertEquals(crate, member.getCarrying());
        run.getSupplies().onHurt(member, 80);
        assertEquals(1, player.count("dropped Elle's supplies back into the lava! Oops!"));
        assertFalse(crate.isWithinReach());

        assertEquals(60, run.getSupplies().pickupTicks(member));
        player.items.put(ItemType.KUUDRAS_HEART, 1);
        assertEquals(45, run.getSupplies().pickupTicks(member));
    }

    @Test
    void cannonsHurtTentaclesAndEarnTokensForEveryone() throws Exception {
        start(KuudraTier.BASIC, 2);
        KuudraTestPlayer player = players.getFirst();
        KuudraMob tentacle = run.enemies().stream().filter(mob -> mob.getType() == KuudraMobType.TENTACLE).findFirst().orElseThrow();
        float health = tentacle.getHealth();
        run.explodeCannonball(run.member(player), tentacle.getPosition().add(0, 5, 0));
        assertEquals((400_000 + 100_000) * 1.5, health - tentacle.getHealth(), 100);
        assertEquals(2, run.member(players.getLast()).getTokens());

        player.position = KuudraArena.CANNONS.getFirst().add(0, 0, 1);
        run.onInteract(player, run.getCannons().getHitboxes().getFirst());
        tick(6);
        player.lookAtPoint(tentacle.getPosition().add(0, 14, 0));
        run.onSwing(player);
        health = tentacle.getHealth();
        KuudraMob target = tentacle;
        float expected = health;
        tickUntil(120, () -> target.getHealth() < expected);
    }

    @Test
    void minionsFollowTheirRules() throws Exception {
        start(KuudraTier.BASIC, 1);
        KuudraTestPlayer player = players.getFirst();
        KuudraMember member = run.member(player);
        KuudraMob sentry = run.getWaves().spawn(KuudraMobType.WITHER_SENTRY, KuudraArena.ISLANDS.getFirst());
        assertFalse(sentry.damage(new Damage(DamageType.ARROW, null, player, player.position, 1_000)));
        assertTrue(sentry.damage(new Damage(DamageType.PLAYER_ATTACK, null, player, player.position, 1_000)));

        KuudraMob blight = run.getWaves().spawn(KuudraMobType.BLIGHT, KuudraArena.CENTER);
        for (int age = 0; age < 100; age++) blight.age();
        assertFalse(blight.damage(new Damage(DamageType.PLAYER_ATTACK, null, player, player.position, 1_000)));
        member.getPerks().put(KuudraPerk.BLIGHT_SLAYER, 1);
        float before = blight.getHealth();
        assertTrue(blight.damage(new Damage(DamageType.PLAYER_ATTACK, null, player, player.position, 10_000)));
        assertEquals(3_000, before - blight.getHealth(), 1);

        KuudraMob follower = run.getWaves().spawn(KuudraMobType.FOLLOWER, KuudraArena.CENTER);
        int tokens = member.getTokens();
        follower.damage(new Damage(DamageType.PLAYER_ATTACK, null, player, player.position, 5_000_000));
        assertEquals(tokens + 4, member.getTokens());

        run.getWaves().removeAll();
        for (int index = 0; index < 4; index++) run.getWaves().spawn(KuudraMobType.MAGMA_FOLLOWER, KuudraArena.CENTER.add(index * 0.3, 0, 0));
        tick(2);
        assertEquals(List.of(KuudraMobType.OMEGAGMA), run.getWaves().alive().stream().map(KuudraMob::getType).toList());
    }

    @Test
    void chunksExplodeOnKuudra() throws Exception {
        start(KuudraTier.HOT, 1);
        KuudraTestPlayer player = players.getFirst();
        recoverSupplies(player);
        buildBallista(player);
        tickUntil(400, () -> !run.getChunks().getChunks().isEmpty());
        run.member(player).getPerks().put(KuudraPerk.BOMBERMAN, 5);
        Entity chunk = run.getChunks().getChunks().getFirst().getHitbox();
        player.position = chunk.getPosition().sub(0, 0, 1);
        player.lookAtPoint(KuudraArena.BODY.add(0, 14, 0));
        float before = run.getBody().getHealth();
        run.onPunch(player, chunk);
        assertTrue(run.getChunks().getChunks().isEmpty());
        tickUntil(60, () -> run.getBody().getHealth() < before);
        assertEquals(1_000 * 1.5 / 2, before - run.getBody().getHealth(), 1);
    }

    @Test
    void essencePerksHelpInTheFight() throws Exception {
        run = new KuudraRun(KuudraTier.BASIC, 1);
        run.getReady().get(20, TimeUnit.SECONDS);
        KuudraTestPlayer player = new KuudraTestPlayer("First", run);
        players.add(player);
        crimson(player).join(CrimsonFaction.MAGE);
        crimson(player).recordKuudraWave(KuudraTier.HOT, 50);
        Essence.CRIMSON.add(player, 6_100);
        assertTrue(CrimsonEssencePerk.HEADSTART.upgrade(player));
        assertTrue(CrimsonEssencePerk.KUUDRA_MASTER.upgrade(player));
        Essence.CRIMSON.add(player, 1_000);
        assertTrue(CrimsonEssencePerk.STRONGARM.upgrade(player));
        run.join(player);
        assertEquals(10, run.member(player).getTokens());
        run.toggleReady(player);
        tickUntil(600, run::isFighting);

        KuudraMob follower = run.getWaves().spawn(KuudraMobType.FOLLOWER, KuudraArena.CENTER);
        assertEquals(1.05, run.damageMultiplier(player, follower, DamageType.PLAYER_ATTACK), 1e-9);
        KuudraCrate crate = run.getSupplies().getCrates().getFirst();
        double before = KuudraArena.fromCenter(crate.position());
        player.onReelIn(crate.position());
        assertEquals(7 * 1.1, before - KuudraArena.fromCenter(crate.position()), 1e-6);
    }

    // ------------------------------------------------------------------ steps of a fight

    private void start(KuudraTier tier, int size) throws Exception {
        run = new KuudraRun(tier, size);
        run.getReady().get(20, TimeUnit.SECONDS);
        for (String name : List.of("First", "Second").subList(0, size)) {
            KuudraTestPlayer player = new KuudraTestPlayer(name, run);
            players.add(player);
            CrimsonIsleData data = crimson(player);
            data.join(CrimsonFaction.MAGE);
            data.changeReputation(CrimsonFaction.MAGE, 12_000);
            for (KuudraTier lower : KuudraTier.values()) {
                if (lower.compareTo(tier) < 0) lower.addCompletion(player);
            }
            run.join(player);
            assertNotNull(run.member(player), player.messages.toString());
        }
        tick(100);
        assertFalse(run.isFighting(), "waits for everyone to be ready");
        players.forEach(run::toggleReady);
        tickUntil(600, run::isFighting);
        run.appendSidebar(new TextBody().section("server"));
    }

    private KuudraCrate pullIn(KuudraTestPlayer player) {
        KuudraCrate crate = run.getSupplies().getCrates().getFirst();
        player.position = KuudraArena.towards(crate.getSpot(), KuudraArena.PLATFORM_RADIUS - 2).withY(77);
        for (int casts = 0; !crate.isWithinReach(); casts++) {
            assertTrue(casts < 5);
            assertTrue(player.onReelIn(crate.position()));
        }
        return crate;
    }

    private void pickUp(KuudraTestPlayer player, KuudraCrate crate) {
        run.onInteract(player, crate.getHitbox());
        tickUntil(200, () -> run.member(player).getCarrying() != null);
    }

    private void recoverSupplies(KuudraTestPlayer player) {
        for (KuudraSupplies.Pile pile : run.getSupplies().getPiles()) {
            pickUp(player, pullIn(player));
            run.onInteract(player, pile.getHitbox());
        }
        assertEquals(6, player.count("recovered one of Elle's supplies!"));
    }

    private void buildBallista(KuudraTestPlayer player) {
        run.onPunch(player, run.getSupplies().getPiles().getFirst().getHitbox());
        assertEquals(0, run.getSupplies().progress(), "only a sneaking player builds");
        player.position = KuudraArena.CENTER;
        player.sneaking = true;
        tickUntil(6_000, () -> {
            run.getSupplies().getPiles().forEach(pile -> run.onPunch(player, pile.getHitbox()));
            return !run.isBuilding();
        });
        player.sneaking = false;
    }

    private void loadFuel(KuudraTestPlayer player) {
        for (int cell = 0; cell < KuudraSupplies.FUEL_CELLS; cell++) {
            pickUp(player, pullIn(player));
            run.onInteract(player, run.getCannons().getBallista());
        }
        tick(1);
        assertTrue(run.isBallistaLoaded());
    }

    private void emptyBallista(KuudraTestPlayer player) {
        while (run.isFighting() && run.isBallistaLoaded()) shootBallista(player);
        tick(1);
    }

    private void shootBallista(KuudraTestPlayer player) {
        tickUntil(300, () -> !run.getBody().isSubmerged());
        player.position = KuudraArena.CENTER;
        run.onInteract(player, run.getCannons().getBallista());
        tick(41);
        player.lookAtPoint(KuudraArena.BODY.add(0, 10, 0));
        run.onSwing(player);
    }

    private void minePod(KuudraTestPlayer player) {
        player.held = new SkyBlockItem(ItemType.ELLES_PICKAXE).getItemStack();
        run.onStartDigging(player, KuudraArena.PODS.getFirst());
        tick(9);
        assertEquals(100, run.getStomach().podHealth(0));
        tick(2);
        assertEquals(95, run.getStomach().podHealth(0));
        tickUntil(250, () -> !run.member(player).isInStomach());
        assertEquals(Block.PURPLE_STAINED_GLASS, run.instance().getBlock(KuudraArena.PODS.getFirst()));
    }

    private void hitKuudra(KuudraTestPlayer player, double damage) {
        run.getBody().damage(new Damage(DamageType.PLAYER_ATTACK, player, player, player.position, (float) damage));
    }

    private void tick(int ticks) {
        for (int index = 0; index < ticks; index++) {
            run.tick();
            for (Entity entity : run.instance().getEntities()) {
                if (entity instanceof KuudraProjectile projectile) projectile.update(run.getTick());
            }
        }
    }

    private void tickUntil(int limit, BooleanSupplier done) {
        for (int index = 0; index < limit; index++) {
            if (done.getAsBoolean()) return;
            tick(1);
        }
        assertTrue(done.getAsBoolean(), "not reached, last messages: " + players.getFirst().messages.reversed().stream().limit(8).toList());
    }

    private static CrimsonIsleData crimson(KuudraTestPlayer player) {
        return CrimsonIsleService.getData(player);
    }
}
