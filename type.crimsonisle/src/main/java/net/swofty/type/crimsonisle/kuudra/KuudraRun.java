package net.swofty.type.crimsonisle.kuudra;

import lombok.Getter;
import net.kyori.adventure.bossbar.BossBar;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import net.minestom.server.coordinate.Point;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.coordinate.Vec;
import net.minestom.server.entity.Entity;
import net.minestom.server.entity.damage.Damage;
import net.minestom.server.entity.damage.DamageType;
import net.minestom.server.entity.damage.EntityDamage;
import net.minestom.server.instance.Instance;
import net.minestom.server.instance.block.Block;
import net.minestom.server.registry.RegistryKey;
import net.minestom.server.timer.TaskSchedule;
import net.swofty.commons.StringUtility;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.text.Text;
import net.swofty.commons.text.TextBody;
import net.swofty.type.crimsonisle.kuudra.KuudraPerk.Route;
import net.swofty.type.crimsonisle.npcs.NPCElle;
import net.swofty.type.generic.HypixelConst;
import net.swofty.type.skyblockgeneric.crimson.CrimsonEssencePerk;
import net.swofty.type.skyblockgeneric.crimson.CrimsonIsleService;
import net.swofty.type.skyblockgeneric.crimson.KuudraProgress;
import net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointBankData;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointCrimsonIsle.CrimsonIsleData;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.event.actions.player.mobdamage.PlayerActionDamagedAttacked;
import net.swofty.type.skyblockgeneric.hunting.AttributeDefinition;
import net.swofty.type.skyblockgeneric.hunting.AttributeEffectService;
import net.swofty.type.skyblockgeneric.hunting.AttributeRegistry;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abilities.kuudra.CrimsonAbility;
import net.swofty.type.skyblockgeneric.item.set.KuudraTier;
import net.swofty.type.skyblockgeneric.item.upgrade.Essence;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;

/**
 * One fight against Kuudra, from Elle's bridge to the reward chests. Player events arrive on different threads, so
 * all state changes go through methods synchronized on the run.
 */
public class KuudraRun {
    private enum Phase {
        LOBBY, FISHING, SUPPLIES, BUILD, FIGHT, LAIR, ENDED
    }

    private static final int COUNTDOWN_SECONDS = 4;
    private static final int PARTY_WAIT_TICKS = 60 * 20;
    private static final int LINE_TICKS = 40;
    private static final int BUILD_DELAY_TICKS = 123;
    private static final int CLOSE_TICKS = 120 * 20;
    private static final int RESPAWN_TICKS = 20 * 20;
    private static final long RESPAWN_IMMUNITY_MS = 3_000;
    private static final double MAXIMUM_MASTER_DAMAGE = 10;
    private static final double LAVA_MAX_HEALTH = 0.1;
    /** Players regenerate this share of their mana per second, which the Mana Aura raises. */
    private static final double MANA_REGENERATION = 0.02;

    private static final int EMERGED_TICKS = 60 * 20;
    private static final int SUBMERGED_TICKS = 10 * 20;
    private static final int STUNNED_TICKS = 30 * 20;
    private static final float BALLISTA_POINTS = KuudraBody.POINTS / 8;
    /** Unless he is stunned, Kuudra hardly takes damage from the Burning Tier on. */
    private static final double UNSTUNNED_MULTIPLIER = 0.05;
    private static final float CHUNK_POINTS = KuudraBody.POINTS / 100;
    private static final int CHUNK_EMERGED_TICKS = 20;
    private static final int CONSUMPTION_TICKS = 3 * 20;
    private static final int LAIR_SIDE_TICKS = 15 * 20;
    private static final int FUTILE_LINE_TICKS = 10 * 20;
    private static final String EXTRA_TOOTH_ATTRIBUTE = "R22";

    @Getter
    private final KuudraTier tier;
    @Getter
    private final CompletableFuture<Void> ready;
    private final KuudraArena arena = new KuudraArena();
    private final Random random = new Random();
    private final NPCKuudraElle elle = new NPCKuudraElle(this);
    private final Map<UUID, KuudraMember> members = new LinkedHashMap<>();
    @Getter
    private final KuudraSupplies supplies = new KuudraSupplies(this);
    @Getter
    private final KuudraWaves waves = new KuudraWaves(this);
    @Getter
    private final KuudraCannons cannons = new KuudraCannons(this);
    @Getter
    private final KuudraChunks chunks = new KuudraChunks(this);
    private final KuudraTentacles tentacles = new KuudraTentacles(this);
    @Getter
    private final KuudraStomach stomach = new KuudraStomach(this);
    private final Deque<Line> lines = new ArrayDeque<>();
    private final BossBar bossBar = BossBar.bossBar(Text.of("<e><l>« <c><l>Kuudra <e><l>»").asComponent(), 1,
            BossBar.Color.RED, BossBar.Overlay.PROGRESS);

    private volatile Phase phase = Phase.LOBBY;
    private int expectedPlayers;
    @Getter
    private volatile int tick;
    private int startsAtTick = -1;
    private int startedAtTick;
    private int nextLineAtTick;
    private int closesAtTick = Integer.MAX_VALUE;
    private int elapsedTicks;
    private boolean closed;

    @Getter
    private @Nullable KuudraBody body;
    private int shotsLeft;
    private int bodyChangesAtTick;
    private boolean stunned;
    private boolean defeated;
    private int futileLineAtTick;
    private int lairSide;
    /** Where the arena of the moment has its middle: on the platform, later in the lair. */
    @Getter
    private volatile Pos middle = KuudraArena.CENTER;
    private @Nullable Pos freeChest;
    private @Nullable Pos paidChest;

    public KuudraRun(KuudraTier tier, int expectedPlayers) {
        this.tier = tier;
        this.expectedPlayers = expectedPlayers;
        this.ready = arena.load().thenRun(() -> {
            cannons.place();
            elle.register();
            instance().scheduler().buildTask(this::tick).repeat(TaskSchedule.tick(1)).schedule();
        });
    }

    public Instance instance() {
        return arena.instance();
    }

    Random random() {
        return random;
    }

    // ------------------------------------------------------------------ state

    /** Players only take damage between the arrival of Kuudra and the end of the fight. */
    public boolean isFighting() {
        return phase == Phase.SUPPLIES || phase == Phase.BUILD || phase == Phase.FIGHT || phase == Phase.LAIR;
    }

    public boolean isEnded() {
        return phase == Phase.ENDED;
    }

    public boolean isWaiting() {
        return phase == Phase.LOBBY;
    }

    boolean isBuilding() {
        return phase == Phase.BUILD;
    }

    boolean isInLair() {
        return phase == Phase.LAIR;
    }

    private boolean needsStun() {
        return tier.compareTo(KuudraTier.BURNING) >= 0;
    }

    boolean isBallistaLoaded() {
        return shotsLeft > 0;
    }

    synchronized List<KuudraMember> members() {
        return List.copyOf(members.values());
    }

    synchronized int memberCount() {
        return members.size();
    }

    public synchronized @Nullable KuudraMember member(KuudraPlayer player) {
        return members.get(player.getUuid());
    }

    synchronized List<KuudraMember> living() {
        return members.values().stream().filter(member -> !member.getPlayer().isGhost()).toList();
    }

    /** The living players in the arena, which leaves out those in Kuudra's stomach. */
    List<KuudraMember> fighters() {
        return living().stream().filter(member -> !member.isInStomach()).toList();
    }

    /** Everything a cannonball can hit. */
    synchronized List<KuudraMob> enemies() {
        return Stream.concat(waves.alive().stream(), instance().getEntities().stream()
                .filter(entity -> entity instanceof KuudraMob mob && mob.getType() == KuudraMobType.TENTACLE)
                .map(KuudraMob.class::cast)).toList();
    }

    // ------------------------------------------------------------------ joining and starting

    /** Moves a player who is on this server already into the instance. */
    void enter(KuudraPlayer player) {
        player.setRun(this);
        player.setInstance(instance(), KuudraArena.ENTRY).thenRun(() -> join(player));
    }

    synchronized void expectOneLess() {
        expectedPlayers--;
    }

    public synchronized void join(KuudraPlayer player) {
        List<String> missing = KuudraProgress.missingRequirements(player, tier);
        if (!missing.isEmpty() || phase != Phase.LOBBY) {
            expectedPlayers--;
            if (missing.isEmpty()) player.sendMessage("<c>This fight has already started!");
            missing.forEach(line -> player.sendMessage("<c>✗ {}", line));
            sendBack(player);
            return;
        }
        KuudraMember member = new KuudraMember(player);
        member.setTokens((int) CrimsonEssencePerk.HEADSTART.getValue(player));
        member.setMasterDamage(Math.min(MAXIMUM_MASTER_DAMAGE, CrimsonEssencePerk.KUUDRA_MASTER.getValue(player)
                * CrimsonIsleService.getData(player).getHighestKuudraWave(tier)));
        members.put(player.getUuid(), member);
        player.leaveGhostState();
        elle.sendNPCMessage(player, "Talk with me to begin!");
    }

    public synchronized void toggleReady(KuudraPlayer player) {
        KuudraMember member = member(player);
        if (member == null || phase != Phase.LOBBY) return;
        member.setReady(!member.isReady());
        if (member.isReady()) {
            broadcast("{} <a>is now ready!", player.getFullDisplayName());
        } else {
            startsAtTick = -1;
        }
    }

    private void tickLobby() {
        boolean everyoneHere = members.size() >= expectedPlayers || tick > PARTY_WAIT_TICKS;
        if (!everyoneHere || members.isEmpty() || !members.values().stream().allMatch(KuudraMember::isReady)) {
            startsAtTick = -1;
            return;
        }
        if (startsAtTick < 0) startsAtTick = tick + COUNTDOWN_SECONDS * 20;
        int left = startsAtTick - tick;
        if (left <= 0) {
            goFishing();
        } else if (left % 20 == 0) {
            broadcast(left == 20 ? "<a>Starting in 1 second..." : "<a>Starting in {} seconds...", left / 20);
        }
    }

    private void goFishing() {
        phase = Phase.FISHING;
        startedAtTick = tick;
        elle("Okay adventurers, I will go and fish up Kuudra!",
                "Head over to the main platform, I will join you when I get a bite!");
        if (!members.values().stream().allMatch(member -> KuudraTier.BASIC.isCompletedBy(member.getPlayer()))) {
            elle("Nope, that's just a Magmafish!");
        }
        elle("Wait... I think I've hooked onto something!", "Whatever it is, it sure is big! This might be it!", "Uh oh.");
        lines.getLast().then = this::startSupplies;
    }

    private void startSupplies() {
        phase = Phase.SUPPLIES;
        body = new KuudraBody(this);
        body.emerge();
        for (KuudraMember member : members.values()) {
            member.getPlayer().showBossBar(bossBar);
            if (KuudraArena.onBridge(member.getPlayer().getPosition())) {
                member.getPlayer().teleport(KuudraArena.CENTER.add(0, 0, -20));
            }
        }
        arena.collapseBridge();
        playSound("entity.generic.explode", 0.5F);
        supplies.dropSupplies();
        waves.start();
        tentacles.grow();
        elle("Not again!", "Phew... that was close!",
                "ARGH! All of the <c>supplies fell into the lava<f>! You need to <c>retrieve them quickly<f>!",
                "Use your <c>Lava Fishing Rods<f> to <c>pull them closer to the platform and collect them<f>!",
                "I'll help you clear out Kuudra's minions, go fetch my supplies!");
    }

    // ------------------------------------------------------------------ progress of the fight

    void onSuppliesRecovered() {
        phase = Phase.BUILD;
        lines.clear();
        supplies.startBuilding(tick + BUILD_DELAY_TICKS);
        waves.startSpecials();
        body.submerge();
        elle("OMG! Great work collecting my supplies!",
                "Now... please just cover me for a few minutes, I'll put together our special weapon!",
                "What the hell is that noise?! I think we've made him mad!", "Looks like the horde is coming! <c>Cover me<f>!");
    }

    void onBallistaBuilt() {
        phase = Phase.FIGHT;
        lines.clear();
        cannons.placeBallista();
        supplies.dropFuel();
        body.emerge();
        bodyChangesAtTick = tick + EMERGED_TICKS;
        elle("Phew! The Ballista is finally ready! It should be strong enough to tank Kuudra's blows now!",
                "We need to find the fuel for the Ballista, it <c>must have fallen in the lava<f> with the rest of my supplies!");
        if (!needsStun()) {
            elle("Looks like Kuudra has re-emerged! It's time to <c>shoot him with the Ballista<f>!");
            return;
        }
        elle("Huh, what is that noise?", "Whow.. WHOW! What's happening!!");
        lines.add(new Line(Text.of("<c>Elle has been eaten by Kuudra!")));
        elle("<8>*muffled*<f> Help! <c>I'm still alive in here<f>! It stinks!",
                "<8>*muffled*<f>I think I'm in <c>Kuudra's Belly<f>! I was standing too close!",
                "<8>*muffled*<f> See if you can find a way to <c>get in here too<f>! I see something which may <c>help us kill Kuudra<f>!",
                "<8>*muffled*<f> Hurry!");
    }

    private void tickFight() {
        if (defeated) {
            onBodyDefeated();
            return;
        }
        if (shotsLeft == 0 && supplies.getFuel() == KuudraSupplies.FUEL_CELLS) shotsLeft = KuudraSupplies.FUEL_CELLS;
        if (tick >= bodyChangesAtTick) {
            if (body.isSubmerged()) emerge();
            else submerge();
        }
        chunks.tick();
        for (KuudraMember member : living()) tickEating(member);
    }

    private void emerge() {
        body.emerge();
        bodyChangesAtTick = tick + EMERGED_TICKS;
    }

    private void submerge() {
        body.submerge();
        stunned = false;
        bodyChangesAtTick = tick + SUBMERGED_TICKS;
        if (living().stream().anyMatch(KuudraMember::isInStomach)) {
            elle("The <c>lava level is rising<f> inside Kuudra! He <c>must have submerged<f> under the lava!",
                    "Kuudra submerged and I was <c>flushed out of his stomach<f>! We need to <c>get back inside<f> but be careful when he submerges!");
        }
        stomach.flush();
    }

    private void tickEating(KuudraMember member) {
        boolean open = needsStun() && !stunned && !body.isSubmerged() && !member.isInStomach();
        if (member.getEatenAtTick() > 0 && tick >= member.getEatenAtTick()) {
            member.setEatenAtTick(0);
            if (open) stomach.swallow(member);
            return;
        }
        boolean inZone = KuudraArena.CONSUMPTION_ZONE.distance(member.getPlayer().getPosition()) <= KuudraArena.CONSUMPTION_RADIUS;
        member.setConsumedTicks(open && inZone ? member.getConsumedTicks() + 1 : 0);
        if (member.getConsumedTicks() >= CONSUMPTION_TICKS) stomach.swallow(member);
    }

    void onKuudraStunned() {
        stunned = true;
        bodyChangesAtTick = tick + STUNNED_TICKS;
        lines.clear();
        stomach.flush();
        members.values().forEach(member -> member.getPlayer().showTitle("<a>Kuudra is stunned!", ""));
        elle("That looks like it hurt! Quickly, while <c>Kuudra is distracted, shoot him with the Ballista<f>!");
    }

    /** Points of Kuudra's health below which nothing but the end of the phase follows. */
    private float bodyGoal() {
        return tier == KuudraTier.INFERNAL && phase != Phase.LAIR ? KuudraBody.LAIR_POINTS : 0;
    }

    private boolean isVulnerable() {
        return !body.isSubmerged() && (phase == Phase.LAIR || phase == Phase.FIGHT && (stunned || !needsStun()));
    }

    /** Points which a weapon takes from Kuudra. From the Hot Tier on, the final blow is left to the Ballista. */
    synchronized float weaponDamageToKuudra(KuudraPlayer player, double damage) {
        if (body == null || defeated || body.isSubmerged() || phase == Phase.ENDED) return 0;
        if (phase != Phase.FIGHT && phase != Phase.LAIR) {
            if (tick >= futileLineAtTick) {
                futileLineAtTick = tick + FUTILE_LINE_TICKS;
                elle.sendNPCMessage(player, "Damaging Kuudra directly is futile. <c>His thick skin is impenetrable<f> with conventional weapons!");
            }
            return 0;
        }
        double points = damage / body.healthPerPoint() * (isVulnerable() ? 1 : UNSTUNNED_MULTIPLIER);
        double left = body.getHealth() - bodyGoal();
        if (points < left) return (float) points;
        if (phase == Phase.FIGHT && tier != KuudraTier.BASIC) return (float) Math.max(0, left - 1);
        defeated = true;
        return (float) left;
    }

    /** A chunk hurts Kuudra, the less the higher the tier, and keeps him above the lava for longer. */
    synchronized void onChunkExploded(KuudraMember member) {
        if (phase != Phase.FIGHT || defeated || body.isSubmerged()) return;
        double strength = 1 + member.perk(KuudraPerk.BOMBERMAN) / 100;
        bodyChangesAtTick += (int) (CHUNK_EMERGED_TICKS * strength);
        KuudraPlayer player = member.getPlayer();
        float points = weaponDamageToKuudra(player, CHUNK_POINTS * strength / tier.number() * body.healthPerPoint());
        if (points > 0) body.hit(player, new Damage(DamageType.EXPLOSION, null, player, player.getPosition(), points), points);
    }

    void onBallistaShot(KuudraMember member) {
        shotsLeft--;
        boolean vulnerable = isVulnerable();
        float points = (float) (BALLISTA_POINTS * (1 + member.perk(KuudraPerk.STEADY_AIM) / 100) * (vulnerable ? 1 : UNSTUNNED_MULTIPLIER));
        float left = body.getHealth() - bodyGoal();
        if (points >= left) {
            defeated = true;
            points = left;
        }
        KuudraPlayer player = member.getPlayer();
        body.hit(player, new Damage(DamageType.EXPLOSION, null, player, player.getPosition(), points), points);
        if (defeated) return;
        if (!vulnerable) submerge();
        if (shotsLeft == 0) supplies.dropFuel();
    }

    private void onBodyDefeated() {
        defeated = false;
        lines.clear();
        stomach.flush();
        elle("POW! SURELY THAT'S IT! I don't think he has any more in him!", "I knew you could do it!",
                "One last flail before admitting defeat, huh?");
        if (tier != KuudraTier.INFERNAL) {
            finish(true);
            return;
        }
        phase = Phase.LAIR;
        body.submerge();
        bodyChangesAtTick = Integer.MAX_VALUE;
        waves.removeAll();
        tentacles.remove();
        supplies.remove();
        chunks.remove();
        elle("What's happening? Why isn't he dying?");
        lines.getLast().then = this::fallIntoLair;
        elle("What just happened!? Is this Kuudra's real lair?", "....", "I'm not going down there... that's all you.");
    }

    private void fallIntoLair() {
        middle = KuudraArena.LAIR;
        for (KuudraMember member : members.values()) {
            if (member.getPlayer().isGhost()) revive(member);
            member.setMounted(KuudraMember.NOT_MOUNTED);
            member.getPlayer().teleport(KuudraArena.LAIR.add(random.nextInt(-5, 6), 0, random.nextInt(-5, 6)));
        }
        playSound("entity.generic.explode", 0.5F);
        tentacles.grow();
        for (int index = 0; index < 8; index++) {
            double angle = 2 * Math.PI * index / 8;
            waves.spawn(KuudraMobType.WANDERING_BLAZE, KuudraArena.LAIR.add(Math.cos(angle) * 18, KuudraArena.LAIR_CEILING, Math.sin(angle) * 18))
                    .setNoGravity(true);
        }
        bodyChangesAtTick = tick;
    }

    private void tickLair() {
        if (defeated) {
            finish(true);
            return;
        }
        if (bodyChangesAtTick == Integer.MAX_VALUE) return;
        if (tick >= bodyChangesAtTick) {
            lairSide = (lairSide + random.nextInt(1, KuudraArena.LAIR_SIDES.size())) % KuudraArena.LAIR_SIDES.size();
            body.moveTo(KuudraArena.LAIR_SIDES.get(lairSide));
            body.emerge();
            bodyChangesAtTick = tick + LAIR_SIDE_TICKS;
        }
        for (KuudraMember member : living()) {
            if (member.getPlayer().getPosition().y() > KuudraArena.LAIR_CEILING - 2) member.getPlayer().kill();
        }
    }

    // ------------------------------------------------------------------ tick

    synchronized void tick() {
        if (closed) return;
        tick++;
        tickLines();
        if (phase == Phase.LOBBY) {
            tickLobby();
            return;
        }
        for (KuudraMember member : members()) {
            if (!member.getPlayer().isGhost()) tickPosition(member);
        }
        if (phase == Phase.ENDED) {
            if (tick >= closesAtTick) close();
            return;
        }
        if (phase == Phase.FISHING) return;

        if (tick % 20 == 0) tickAuras();
        for (KuudraMember member : members()) {
            if (member.getPlayer().isGhost()) {
                if (!member.isFinalKilled() && tick >= member.getRespawnAtTick()) revive(member);
                continue;
            }
            supplies.tick(member);
            cannons.tick(member);
            stomach.tick(member);
        }
        waves.tick();
        tentacles.tick();
        body.tickMovement();
        if (phase == Phase.FIGHT) tickFight();
        else if (phase == Phase.LAIR) tickLair();
        if (tick % 5 == 0) updateBossBar();
    }

    private void updateBossBar() {
        float goal = bodyGoal();
        float maximum = phase == Phase.LAIR ? KuudraBody.LAIR_POINTS : KuudraBody.POINTS;
        bossBar.progress(Math.clamp((body.getHealth() - goal) / (maximum - goal), 0, 1));
    }

    private void tickPosition(KuudraMember member) {
        KuudraPlayer player = member.getPlayer();
        Pos position = player.getPosition();
        boolean below = position.y() < KuudraArena.LAIR.y() - 5;
        if (!below && instance().isChunkLoaded(position) && !instance().getBlock(position).compare(Block.LAVA)) return;
        Pos safe = member.isInStomach() ? KuudraArena.STOMACH : middle;
        if (below) {
            player.teleport(safe);
            return;
        }
        Vec inwards = safe.sub(position).asVec().withY(0);
        if (!inwards.isZero()) player.setVelocity(inwards.normalize().mul(12).withY(20));
        if (isFighting() && tick % 10 == 0) player.damage(new Damage(DamageType.LAVA, null, null, position, (float) (player.getMaxHealth() * LAVA_MAX_HEALTH)));
    }

    private void tickAuras() {
        for (KuudraMember support : living()) {
            double healing = support.perk(KuudraPerk.HEALING_AURA) / 100;
            double mana = support.perk(KuudraPerk.MANA_AURA) / 100;
            if (healing == 0 && mana == 0) continue;
            for (KuudraMember member : living()) {
                KuudraPlayer player = member.getPlayer();
                double distance = player.getPosition().distance(support.getPlayer().getPosition());
                if (distance <= 8 && healing > 0) player.heal((float) (player.getMaxHealth() * healing));
                if (distance <= 35 && mana > 0) {
                    player.setMana((float) Math.min(player.getMaxMana(), player.getMana() + player.getMaxMana() * MANA_REGENERATION * mana));
                }
            }
        }
    }

    // ------------------------------------------------------------------ input

    /** @return whether the entity belongs to the fight and the click is used up */
    public synchronized boolean onInteract(KuudraPlayer player, Entity target) {
        KuudraMember member = member(player);
        if (member == null || player.isGhost() || !isFighting()) return false;
        return supplies.onInteract(member, target) || cannons.onInteract(member, target);
    }

    public synchronized void onPunch(KuudraPlayer player, Entity target) {
        KuudraMember member = member(player);
        if (member == null || player.isGhost() || !isFighting()) return;
        if (!supplies.onPunch(member, target)) chunks.onPunch(member, target);
    }

    public synchronized void onSwing(KuudraPlayer player) {
        KuudraMember member = member(player);
        if (member != null && !player.isGhost() && isFighting()) cannons.shoot(member);
    }

    public synchronized void onStartDigging(KuudraPlayer player, Point block) {
        KuudraMember member = member(player);
        if (member != null && phase == Phase.FIGHT) stomach.startDigging(member, block);
    }

    public synchronized void onStopDigging(KuudraPlayer player) {
        KuudraMember member = member(player);
        if (member != null) member.setDiggingPod(-1);
    }

    synchronized void onReelIn(KuudraPlayer player, Pos hook) {
        if (member(player) != null && !player.isGhost() && isFighting()) supplies.onReelIn(player, hook);
    }

    /** @return whether the clicked block belonged to the run */
    public synchronized boolean onBlockClick(KuudraPlayer player, Point block) {
        KuudraMember member = member(player);
        if (member == null) return false;
        if (block.sameBlock(KuudraArena.PERK_SHOP)) {
            openPerks(player);
            return true;
        }
        if (freeChest != null && block.sameBlock(freeChest)) {
            player.openView(new GUIKuudraChest(this, member, false));
            return true;
        }
        if (paidChest != null && block.sameBlock(paidChest)) {
            player.openView(new GUIKuudraChest(this, member, true));
            return true;
        }
        return false;
    }

    /** @return whether the item does something in the fight */
    public synchronized boolean onUseItem(KuudraPlayer player, @Nullable ItemType item) {
        KuudraMember member = member(player);
        if (member == null) return false;
        if (item == ItemType.KUUDRA_SHOP_ITEM) {
            openPerks(player);
            return true;
        }
        if (item != ItemType.MINIATURE_NUKE) return false;
        if (isFighting() && !player.isGhost() && player.takeItem(ItemType.MINIATURE_NUKE, 1) != null) waves.detonateNuke(member);
        return true;
    }

    private void openPerks(KuudraPlayer player) {
        KuudraMember member = member(player);
        player.openView(new GUIKuudraPerks(this, member, member.getRoute()));
    }

    // ------------------------------------------------------------------ damage and deaths

    /** What a hit of a player on a minion is multiplied with, 0 if it does nothing. */
    synchronized double damageMultiplier(KuudraPlayer player, KuudraMob mob, RegistryKey<DamageType> type) {
        KuudraMember member = member(player);
        if (member == null || player.isGhost() || !isFighting()) return 0;
        if (mob.getType() == KuudraMobType.TENTACLE) return 1;
        if (mob.getType() == KuudraMobType.WITHER_SENTRY && !type.equals(DamageType.PLAYER_ATTACK)) return 0;
        double multiplier = (1 + member.perk(KuudraPerk.BONUS_DAMAGE) / 100) * (1 + member.getMasterDamage() / 100);
        return KuudraWaves.isImmune(mob) ? multiplier * member.perk(KuudraPerk.BLIGHT_SLAYER) / 100 : multiplier;
    }

    synchronized void sweep(KuudraPlayer player, KuudraMob mob, double damage) {
        KuudraMember member = member(player);
        if (member != null && mob.getType() != KuudraMobType.TENTACLE) waves.sweep(member, mob, damage);
    }

    synchronized void explodeCannonball(KuudraMember member, Pos position) {
        if (isFighting()) cannons.explode(member, position);
    }

    synchronized double damageTakenMultiplier(KuudraPlayer player) {
        return 1 - members.values().stream()
                .filter(member -> member.getPlayer() != player && !member.getPlayer().isGhost())
                .filter(member -> member.getPlayer().getPosition().distance(player.getPosition()) <= 20)
                .mapToDouble(member -> member.perk(KuudraPerk.PROTECTIVE_AURA)).max().orElse(0) / 100;
    }

    synchronized void onHurt(KuudraPlayer player, Damage damage) {
        KuudraMember member = member(player);
        if (member == null) return;
        supplies.onHurt(member, damage.getAmount());
        if (!(damage.getAttacker() instanceof KuudraMob mob)) return;
        mob.onHitLanded();
        if (mob.getType() == KuudraMobType.KNOCKER) {
            member.setMounted(KuudraMember.NOT_MOUNTED);
            Vec away = player.getPosition().sub(mob.getPosition()).asVec().withY(0);
            if (!away.isZero()) player.setVelocity(away.normalize().mul(14).withY(8));
        }
    }

    /** A shot of {@code mob} arrived at {@code position}; true if it hit somebody. */
    synchronized boolean hitBy(KuudraMob mob, Pos position) {
        if (!isFighting()) return true;
        for (KuudraMember member : living()) {
            KuudraPlayer player = member.getPlayer();
            if (player.getPosition().add(0, 1, 0).distance(position) > 1.2) continue;
            double damage = mob.getType().damage(tier);
            if (mob.getType() == KuudraMobType.MAGMA_BACTERIA) {
                double suffered = 1 - member.perk(KuudraPerk.ANTIBIOTIC) / 100;
                damage *= suffered;
                Vec away = player.getPosition().sub(mob.getPosition()).asVec().withY(0);
                if (!away.isZero()) player.setVelocity(away.normalize().mul(12 * suffered).withY(6 * suffered));
            }
            hurt(mob, member, damage);
            return true;
        }
        return false;
    }

    void hurt(SkyBlockMob source, KuudraMember member, double damage) {
        PlayerActionDamagedAttacked.hit(source, member.getPlayer(), damage);
    }

    /** True damage, given as a share of the maximum health. */
    void hurtByMaxHealth(SkyBlockMob source, KuudraMember member, double share) {
        KuudraPlayer player = member.getPlayer();
        player.damage(new EntityDamage(source, (float) player.reduceTrueDamage(player.getMaxHealth() * share)));
    }

    synchronized void onMobDeath(KuudraMob mob, @Nullable KuudraPlayer killer) {
        if (mob.getType() == KuudraMobType.TENTACLE) {
            tentacles.onDeath(mob);
            return;
        }
        if (!isFighting()) return;
        addTokens(mob.getType().getTokens());
        waves.onDeath(mob, killer == null ? null : member(killer));
    }

    /** Tokens go to every player equally. */
    synchronized void addTokens(int amount) {
        members.values().forEach(member -> member.setTokens(member.getTokens() + amount));
    }

    synchronized void onDeath(KuudraPlayer player) {
        KuudraMember member = member(player);
        if (member == null || player.isGhost() || !isFighting()) return;
        if (member.getAutoRevives() > 0) {
            member.setAutoRevives(member.getAutoRevives() - 1);
            player.setHealth(player.getMaxHealth() / 2);
            player.setImmuneUntil(System.currentTimeMillis() + RESPAWN_IMMUNITY_MS);
            player.sendMessage("<a>Your Auto Revive saved your life!");
            return;
        }
        supplies.stopPicking(member);
        supplies.drop(member);
        member.setMounted(KuudraMember.NOT_MOUNTED);
        member.setInStomach(false);
        member.setDiggingPod(-1);
        member.setFinalKilled(isInLair());
        double faster = members.values().stream().mapToDouble(other -> other.perk(KuudraPerk.FASTER_RESPAWN)).max().orElse(0);
        member.setRespawnAtTick(tick + (int) (RESPAWN_TICKS * (1 - faster / 100)));
        player.becomeGhost();
        if (member.isFinalKilled()) {
            broadcast("{} <c>was FINAL KILLED by Kuudra!", player.getUsername());
        } else {
            for (KuudraMember viewer : members.values()) {
                viewer.getPlayer().sendMessage(" <c>☠ <7>{} <7>{} and became a ghost.",
                        viewer == member ? Text.of("You") : player.getFullDisplayName(), viewer == member ? "died" : "was killed");
            }
        }
        if (living().isEmpty()) finish(false);
    }

    private void revive(KuudraMember member) {
        KuudraPlayer player = member.getPlayer();
        member.setFinalKilled(false);
        player.leaveGhostState();
        player.setImmuneUntil(System.currentTimeMillis() + RESPAWN_IMMUNITY_MS);
        player.teleport(middle.add(0, 0, -8));
        broadcast(" <a>❣ {} <a>was revived!", player.getFullDisplayName());
    }

    // ------------------------------------------------------------------ perk menu

    public synchronized void chooseRoute(KuudraMember member, Route route) {
        if (member.getRoute() != null || !pay(member, Route.COST)) return;
        member.setRoute(route);
        member.getPlayer().sendMessage("<a>You selected the {}{} <a>Route!", Text.parse(route.getColor()), route.getDisplayName());
        member.getPlayer().playSuccessSound();
    }

    public synchronized void buyPerk(KuudraMember member, KuudraPerk perk) {
        int level = member.perkLevel(perk);
        if (member.getRoute() != perk.getRoute() || level >= perk.maxLevel() || !pay(member, perk.cost(level))) return;
        member.getPerks().put(perk, level + 1);
        member.getPlayer().sendMessage("<a>You purchased {} {}!", perk.getDisplayName(), StringUtility.getAsRomanNumeral(level + 1));
        member.getPlayer().playSuccessSound();
    }

    public synchronized void buyItem(KuudraMember member, KuudraItem item) {
        KuudraPlayer player = member.getPlayer();
        if (item.getRoute() != null && item.getRoute() != member.getRoute()) return;
        KuudraMember dead = null;
        if (item == KuudraItem.REVIVE_DEAD || item == KuudraItem.REVIVE_FINAL_KILLED) {
            boolean finalKilled = item == KuudraItem.REVIVE_FINAL_KILLED;
            dead = members.values().stream()
                    .filter(other -> other.getPlayer().isGhost() && other.isFinalKilled() == finalKilled).findFirst().orElse(null);
            if (dead == null) {
                player.sendMessage("<c>There is nobody to revive!");
                return;
            }
        }
        if (item == KuudraItem.REMOTE_PERK_SHOP ? !payFromBank(player) : !pay(member, item.cost(member.getRoute()))) return;
        player.sendMessage("<a>You purchased {}!", item.getDisplayName());
        player.playSuccessSound();
        switch (item) {
            case AUTO_REVIVE -> member.setAutoRevives(member.getAutoRevives() + 1);
            case HUMAN_CANNONBALL -> member.setCannonballs(member.getCannonballs() + 1);
            case REMOTE_PERK_SHOP -> player.addAndUpdateItem(ItemType.KUUDRA_SHOP_ITEM);
            case LAVA_ROD -> player.addAndUpdateItem(ItemType.ELLES_LAVA_ROD);
            case PICKAXE -> player.addAndUpdateItem(ItemType.ELLES_PICKAXE);
            case MINIATURE_NUKE -> player.addAndUpdateItem(ItemType.MINIATURE_NUKE);
            case REVIVE_DEAD, REVIVE_FINAL_KILLED -> revive(dead);
        }
    }

    private static boolean pay(KuudraMember member, int tokens) {
        if (member.getTokens() < tokens) {
            member.getPlayer().sendMessage("<c>You don't have enough Tokens!");
            return false;
        }
        member.setTokens(member.getTokens() - tokens);
        return true;
    }

    private static boolean payFromBank(KuudraPlayer player) {
        DatapointBankData datapoint = player.getSkyblockDataHandler().get(SkyBlockDataHandler.Data.BANK_DATA, DatapointBankData.class);
        DatapointBankData.BankData bank = datapoint.getValue();
        if (bank.getAmount() < KuudraItem.REMOTE_SHOP_COINS) {
            player.sendMessage("<c>You don't have enough coins in your bank!");
            return false;
        }
        bank.removeAmount(KuudraItem.REMOTE_SHOP_COINS);
        datapoint.setValue(bank);
        return true;
    }

    // ------------------------------------------------------------------ end of the run

    private void finish(boolean success) {
        phase = Phase.ENDED;
        elapsedTicks = tick - startedAtTick;
        closesAtTick = tick + CLOSE_TICKS;
        waves.removeAll();
        tentacles.remove();
        supplies.remove();
        chunks.remove();
        cannons.remove();
        body.submerge();
        body.despawnQuietly();
        elle("Good job everyone. A hard fought battle come to an end. Let's get out of here before we run into any more trouble!");
        if (!success) lines.clear();

        freeChest = middle.add(-2, 0, 6);
        instance().setBlock(freeChest, Block.CHEST);
        if (success) {
            paidChest = middle.add(2, 0, 6);
            instance().setBlock(paidChest, Block.CHEST);
        }
        for (KuudraMember member : members()) {
            KuudraPlayer player = member.getPlayer();
            player.hideBossBar(bossBar);
            if (player.isGhost()) revive(member);
            member.setPicking(null);
            member.setCarrying(null);
            member.setMounted(KuudraMember.NOT_MOUNTED);
            member.setFreeChest(KuudraLoot.rollFree(tier, random));
            if (success) member.setPaidChest(rollPaid(player));
            player.sendMessage("<sep>");
            player.sendMessage(success ? "                               <6><l>KUUDRA DOWN!" : "                                   <c><l>DEFEAT");
            player.sendMessage(" ");
            player.sendMessage("                    <7>{} Tier <8>- <a>{}", tier.getDisplayName(), time());
            player.sendMessage("<sep>");
            CrimsonIsleData data = CrimsonIsleService.getData(player);
            data.recordKuudraWave(tier, waves.defeatedWaves());
            CrimsonIsleService.save(player, data);
            if (success) KuudraProgress.complete(player, tier);
        }
        broadcast("<e>This instance closes in {} seconds! Talk to <c>Elle <e>or open a chest to leave earlier.", CLOSE_TICKS / 20);
    }

    private List<KuudraLoot.Reward> rollPaid(KuudraPlayer player) {
        AttributeDefinition box = AttributeRegistry.get(EXTRA_TOOTH_ATTRIBUTE);
        return KuudraLoot.rollPaid(tier, AttributeEffectService.value(player.getHuntingData(), box.id()), random);
    }

    /** Opens one of the two chests, of which every player gets one. */
    public synchronized void claim(KuudraMember member, boolean paid) {
        KuudraPlayer player = member.getPlayer();
        List<KuudraLoot.Reward> rewards = paid ? member.getPaidChest() : member.getFreeChest();
        if (rewards.isEmpty() || phase != Phase.ENDED) return;
        if (member.isChestClaimed()) {
            player.sendMessage("<c>You can't open another chest!");
            return;
        }
        if (paid && player.takeItem(tier.getKey(), 1) == null) {
            player.sendMessage("<c>You need a {} <c>to open this chest!", KuudraLoot.itemName(tier.getKey()));
            return;
        }
        member.setChestClaimed(true);
        for (KuudraLoot.Reward reward : rewards) {
            switch (reward.kind()) {
                case ESSENCE -> Essence.CRIMSON.add(player, Math.round(reward.amount() * (1 + CrimsonAbility.essenceBonus(player) / 100)));
                case SHARD -> player.getHuntingData().addShards(reward.shard().id(), reward.amount());
                default -> player.addAndUpdateItem(reward.item());
            }
        }
        player.sendMessage("<sep>");
        player.sendMessage("  <6><l>{} CHEST REWARDS", paid ? "PAID" : "FREE");
        rewards.forEach(reward -> player.sendMessage(Text.of("    {}", reward.text())));
        player.sendMessage("<sep>");
    }

    public synchronized void rerollShards(KuudraMember member) {
        KuudraPlayer player = member.getPlayer();
        if (member.isShardRerolled() || member.isChestClaimed()) return;
        List<KuudraLoot.Reward> rewards = new ArrayList<>(member.getPaidChest());
        for (int index = 0; index < 2 && index < rewards.size(); index++) {
            KuudraLoot.Reward better = KuudraLoot.rerollShard(rewards.get(index), tier, random);
            if (better == null) continue;
            if (player.takeItem(ItemType.WHEEL_OF_FATE, 1) == null) {
                player.sendMessage("<c>You need a Wheel of Fate to reroll this shard!");
                return;
            }
            rewards.set(index, better);
            member.setPaidChest(List.copyOf(rewards));
            member.setShardRerolled(true);
            return;
        }
        player.sendMessage("<c>This chest has no Shard that can be rerolled!");
    }

    public synchronized void rerollChest(KuudraMember member) {
        KuudraPlayer player = member.getPlayer();
        if (member.isChestRerolled() || member.isChestClaimed()) return;
        if (player.takeItem(ItemType.KISMET_FEATHER, 1) == null) {
            player.sendMessage("<c>Bring a Kismet Feather to reroll this chest!");
            return;
        }
        member.setPaidChest(rollPaid(player));
        member.setChestRerolled(true);
    }

    public synchronized void leave(KuudraPlayer player) {
        KuudraMember member = members.remove(player.getUuid());
        player.setRun(null);
        if (member == null) return;
        player.hideBossBar(bossBar);
        for (ItemType borrowed : List.of(ItemType.ELLES_LAVA_ROD, ItemType.ELLES_PICKAXE, ItemType.MINIATURE_NUKE)) {
            int amount = player.getAmountInInventory(borrowed);
            if (amount > 0) player.takeItem(borrowed, amount);
        }
        if (phase == Phase.LOBBY) {
            expectedPlayers--;
            return;
        }
        if (!isFighting()) return;
        supplies.stopPicking(member);
        supplies.drop(member);
        broadcast(" <c>☠ <7>{} <7>disconnected and became a ghost.", player.getFullDisplayName());
        if (!members.isEmpty() && living().isEmpty()) finish(false);
    }

    /** Ends the run for one player and brings them back to the Forgotten Skull. */
    public synchronized void sendBack(KuudraPlayer player) {
        leave(player);
        if (player.isGhost()) player.leaveGhostState();
        player.setInstance(HypixelConst.getInstanceContainer(), NPCElle.SKULL_ARRIVAL);
    }

    private void close() {
        closed = true;
        members().forEach(member -> sendBack(member.getPlayer()));
    }

    /** Frees the world once nobody is left in it. */
    synchronized boolean disposeIfEmpty() {
        if (!ready.isDone()) return false;
        if (ready.isCompletedExceptionally()) {
            arena.unregister();
            return true;
        }
        boolean abandoned = members.isEmpty() && (phase != Phase.LOBBY || tick > PARTY_WAIT_TICKS);
        if (!closed && !abandoned) return false;
        closed = true;
        if (!instance().getPlayers().isEmpty()) return false;
        elle.unregister();
        for (Entity entity : List.copyOf(instance().getEntities())) entity.remove();
        arena.unregister();
        return true;
    }

    // ------------------------------------------------------------------ presentation

    void elle(String... markup) {
        for (String line : markup) lines.add(new Line(Text.of("<e>[NPC] <c>Elle<f>: " + line)));
    }

    private void tickLines() {
        if (lines.isEmpty() || tick < nextLineAtTick) return;
        Line line = lines.poll();
        broadcast("{}", line.text);
        nextLineAtTick = tick + LINE_TICKS;
        if (line.then != null) line.then.run();
    }

    synchronized void appendSidebar(TextBody.Section section) {
        section.line(" ");
        switch (phase) {
            case LOBBY -> section.line("<f>Ready: <a>{}<7>/<a>{}",
                    members.values().stream().filter(KuudraMember::isReady).count(), Math.max(expectedPlayers, members.size()));
            case FISHING -> section.line("<f>Fish up Kuudra");
            case SUPPLIES -> section.line("<f>Rescue supplies <7>(<a>{}<7>/<a>{}<7>)", supplies.recovered(), supplies.getPiles().size());
            case BUILD -> section.line("<f>Protect Elle <7>(<a>{}%<7>)", (int) supplies.progress());
            case FIGHT -> section.line(shotsLeft > 0 ? "<f>Ballista: <a>{} Shots" : "<f>Fuel Cells: <a>{}<7>/<a>4",
                    shotsLeft > 0 ? shotsLeft : supplies.getFuel());
            case LAIR -> section.line("<f>Defeat <c>Kuudra");
            case ENDED -> section.line("<f>Closing in: <a>{}s", Math.max(0, (closesAtTick - tick) / 20));
        }
        if (isFighting()) section.line("<f>Time Elapsed: <a>{}", time());
        for (KuudraMember member : members.values()) {
            KuudraPlayer player = member.getPlayer();
            section.line("<b>{} {} <5>{}", player.getUsername(), player.isGhost() ? Text.of("<c>DEAD")
                    : Text.of("<a>{}<c>❤", StringUtility.commaify((long) player.getHealth())), member.getTokens());
        }
    }

    private String time() {
        int seconds = (isFighting() ? tick - startedAtTick : elapsedTicks) / 20;
        return seconds < 60 ? String.format("%02ds", seconds) : String.format("%02dm %02ds", seconds / 60, seconds % 60);
    }

    public void broadcast(String markup, Object... arguments) {
        members().forEach(member -> member.getPlayer().sendMessage(markup, arguments));
    }

    void playSound(String key, float pitch) {
        members().forEach(member -> member.getPlayer().playSound(
                Sound.sound(Key.key(key), Sound.Source.MASTER, 1F, pitch), Sound.Emitter.self()));
    }

    private static final class Line {
        private final Text text;
        private Runnable then;

        private Line(Text text) {
            this.text = text;
        }
    }
}
