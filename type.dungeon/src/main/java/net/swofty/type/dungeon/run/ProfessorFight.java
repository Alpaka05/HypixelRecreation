package net.swofty.type.dungeon.run;

import lombok.RequiredArgsConstructor;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import net.minestom.server.coordinate.Point;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.coordinate.Vec;
import net.minestom.server.entity.Entity;
import net.minestom.server.entity.EntityType;
import net.minestom.server.entity.attribute.Attribute;
import net.minestom.server.entity.damage.Damage;
import net.minestom.server.entity.damage.EntityDamage;
import net.minestom.server.entity.metadata.monster.GuardianMeta;
import net.minestom.server.instance.block.Block;
import net.minestom.server.network.packet.server.play.ParticlePacket;
import net.minestom.server.particle.Particle;
import net.minestom.server.potion.Potion;
import net.minestom.server.potion.PotionEffect;
import net.minestom.server.timer.TaskSchedule;
import net.swofty.dungeons.catacombs.CatacombsMode;
import net.swofty.dungeons.catacombs.boss.state.BossFightEvent;
import net.swofty.dungeons.catacombs.mob.CatacombsMobStats;
import net.swofty.type.dungeon.entity.CatacombsHumanMob;
import net.swofty.type.dungeon.entity.CatacombsMob;
import net.swofty.type.dungeon.user.DungeonPlayer;
import net.swofty.type.dungeon.world.CatacombsWorld;
import net.swofty.type.skyblockgeneric.entity.mob.MobType;
import net.swofty.type.skyblockgeneric.event.actions.player.mobdamage.PlayerActionDamagedAttacked;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * Floor III boss. The Professor hides behind a barrier until his four Guardians are down at the same time; each
 * one is revived a few seconds after its defeat. He then fights himself and finally fuses into a giant Guardian.
 */
final class ProfessorFight extends BossFight {
    private static final int INTRO_LINE_TICKS = 102;
    private static final int DUEL_LINE_TICKS = 68;
    private static final int FUSION_LINE_TICKS = 70;
    private static final int DEFEAT_LINE_TICKS = 40;

    private static final int REVIVE_TICKS = 200;
    private static final int MASTER_REVIVE_TICKS = 140;
    private static final double REVIVE_HEALTH = 0.8;
    private static final double MASTER_REVIVE_HEALTH = 0.9;
    private static final double FUSION_HEALTH = 0.25;

    private static final double BODY_SLAM_DAMAGE = 1_500;
    private static final int BODY_SLAM_TICKS = 20;
    private static final int GIGA_HEAL_TICKS = 400;
    private static final int GIGA_HEAL_COUNTDOWN = 100;
    private static final int GIGA_HEAL_HITS = 10;
    private static final int TNT_RAIN_TICKS = 200;
    private static final int TNT_FALL_TICKS = 30;
    private static final int TNT_AMOUNT = 8;
    private static final double TNT_CIRCLE = 6;
    private static final double TNT_RADIUS = 3;
    private static final int ROGUE_TICKS = 300;
    private static final int ROGUE_AMOUNT = 2;
    private static final int MAX_ROGUES = 4;
    private static final int ROGUE_GROWTH_TICKS = 400;
    private static final double DISCHARGE_RANGE = 6;
    private static final double DISCHARGE_DAMAGE = 4_000;
    private static final double ANGRY_DISCHARGE_DAMAGE = 24_000;
    private static final int ANGER_HITS = 10;
    private static final int ANGRY_TICKS = 60;
    private static final int BEAM_CHARGE_TICKS = 240;
    private static final int BEAM_TICKS = 200;
    private static final int BEAM_COOLDOWN_TICKS = 60;
    private static final double BEAM_DAMAGE = 175;

    private static final int DUEL_CYCLE_TICKS = 200;
    private static final int VOLLEY_AT = 60;
    private static final int VOLLEY_SHOTS = 4;
    private static final int VOLLEY_SHOT_TICKS = 10;
    private static final int BLIZZARD_AT = 160;
    private static final double BLIZZARD_DAMAGE = 250;
    private static final Potion BLIZZARD_SLOWNESS = new Potion(PotionEffect.SLOWNESS, 2, 60);

    private static final int GIANT_HEAL_TICKS = 600;
    private static final int FLOOD_START = 1_200;
    private static final int FLOOD_LEVEL_TICKS = 400;
    private static final int FLOOD_LEVELS = 4;
    private static final int ARENA_REACH = 21;

    private static final List<String> INTRO = List.of("I was burdened with terrible news recently...",
            "My most talented student...", "I'll show you real power!");
    private static final List<List<String>> GUARDIANS_DOWN = List.of(
            List.of("You took one of them down, but that won't be enough!", "I'm afraid I can quickly revive any one of my Guardians!"),
            List.of("My barrier is weakening, but it still holds strong!", "Two Guardians, impressive..."),
            List.of("What?! Nobody has managed to take three of my Guardians down before!", "My Guardians!"));
    private static final List<String> REVIVE = List.of("Revive, %s!", "My technique is much more advanced than Scarf's..",
            "My barrier will hold as long as my Guardians are alive.",
            "Give up Adventurers, it only takes me a few seconds to revive my guardians.", "I can do this all day.",
            "Perfect offense and defense, I am INVINCIBLE!");
    private static final List<String> DUEL = List.of("Oh? You found my Guardians' one weakness?",
            "Even if you took my barrier down, I can still fight.", "This time I'll be your opponent!");
    private static final List<String> VOLLEY = List.of("No more hiding!", "Dodge this!", "Here! Catch!", "Here's a curveball for you!");
    private static final List<String> FUSION = List.of("I see. You have forced me to use my ultimate technique.",
            "These Guardians aren't just for show I'm afraid!", "The process is irreversible, but I'll be stronger than a Wither now!");
    private static final List<String> DEFEAT = List.of("What?! My Guardian power is unbeatable!",
            "How could you... I needed more power...", "I can't let my Master hear about this.. he'll kill m-");
    private static final List<String> NECRON = List.of("That is enough, fool!",
            "Adventurers! Be careful of who you are messing with...", "Before I have to deal with you myself.");
    private static final List<String> VICTORY = List.of("Now that you have fallen, my student has been avenged.",
            "Picking a fight with me and my experiments will only lead to your demise!", "I give you an F-!");

    private enum Stage { INTRO, GUARDIANS, BARRIER_DOWN, DUEL, FUSION, GIANT, DEFEATED }

    @RequiredArgsConstructor
    private enum Kind {
        HEALTHY(16, 7),
        REINFORCED(-16, 7),
        CHAOS(16, -7),
        LASER(-16, -7);

        private final int x;
        private final int z;
    }

    private record Tnt(Entity entity, CatacombsMob owner, double damage, Pos target, int explodesAt) {
    }

    private final CatacombsMobStats.ProfessorStats stats;
    private final boolean master;
    private final Professor professor;
    private final List<Guardian> guardians;
    private final List<Rogue> rogues = new ArrayList<>();
    private final List<Tnt> tnt = new ArrayList<>();
    private volatile Stage stage = Stage.INTRO;
    /** Unlike the ticks of a stage, this never starts over. */
    private int clock;
    private Giant giant;

    ProfessorFight(CatacombsGame game) {
        super(game);
        this.master = game.getFloor().mode() == CatacombsMode.MASTER;
        this.stats = CatacombsMobStats.professor(game.getFloor().mode());
        professor = new Professor();
        professor.setInvulnerable(true);
        professor.setInstance(game.instance(), CatacombsWorld.ARENA_CENTER);
        guardians = Arrays.stream(Kind.values()).map(Guardian::new).toList();
        for (Guardian guardian : guardians) {
            for (int x = -1; x <= 1; x++) {
                for (int z = -1; z <= 1; z++) {
                    game.instance().setBlock(CatacombsWorld.ARENA_CENTER.add(guardian.kind.x + x, 0, guardian.kind.z + z), Block.PRISMARINE_BRICKS);
                }
            }
            guardian.setInvulnerable(true);
            guardian.setInstance(game.instance(), CatacombsWorld.ARENA_CENTER.add(guardian.kind.x, 1, guardian.kind.z));
        }
    }

    @Override
    protected void tickStage() {
        clock++;
        tickTnt();
        switch (stage) {
            case INTRO -> {
                if (speak(INTRO, INTRO_LINE_TICKS)) {
                    guardians.forEach(guardian -> guardian.setInvulnerable(false));
                    enter(Stage.GUARDIANS);
                }
            }
            case GUARDIANS -> tickGuardians();
            case BARRIER_DOWN -> {
                if (ticks == 0) removeAdds();
                if (speak(DUEL, DUEL_LINE_TICKS)) {
                    controller.accept(BossFightEvent.FORCE_COMPLETE, 0);
                    professor.setInvulnerable(false);
                    enter(Stage.DUEL);
                }
            }
            case DUEL -> tickDuel();
            case FUSION -> {
                if (speak(FUSION, FUSION_LINE_TICKS)) {
                    controller.accept(BossFightEvent.FORCE_COMPLETE, 0);
                    professor.despawnQuietly();
                    giant = new Giant();
                    giant.setInstance(game.instance(), CatacombsWorld.ARENA_CENTER.add(0, 1, 0));
                    enter(Stage.GIANT);
                }
            }
            case GIANT -> tickGiant();
            case DEFEATED -> tickDefeat();
        }
    }

    private void enter(Stage next) {
        stage = next;
        restartTicks();
    }

    @Override
    void onPartyWiped() {
        VICTORY.forEach(this::say);
    }

    private void removeAdds() {
        guardians.forEach(CatacombsMob::despawnQuietly);
        rogues.forEach(CatacombsMob::despawnQuietly);
        rogues.clear();
        tnt.forEach(falling -> falling.entity().remove());
        tnt.clear();
    }

    private Optional<DungeonPlayer> nearest(CatacombsMob mob) {
        return fighters().stream().min(Comparator.comparingDouble(player -> player.getDistanceSquared(mob)));
    }

    private static void trueDamage(CatacombsMob source, DungeonPlayer player, double damage) {
        player.damage(new EntityDamage(source, (float) player.reduceTrueDamage(damage)));
    }

    private void sound(String key, Point position) {
        game.instance().playSound(Sound.sound(Key.key(key), Sound.Source.HOSTILE, 1F, 1F), position);
    }

    private void particles(Particle particle, Point position, double spread, int amount) {
        game.instance().sendGroupedPacket(new ParticlePacket(particle, position, new Vec(spread), 0, amount));
    }

    // ------------------------------------------------------------------ Guardians

    private void tickGuardians() {
        boolean defeated = false;
        for (Guardian guardian : guardians) {
            if (!guardian.down || guardian.revivesAt >= 0) continue;
            guardian.revivesAt = clock + (master ? MASTER_REVIVE_TICKS : REVIVE_TICKS);
            guardian.aimBeam(null);
            defeated = true;
        }
        int down = (int) guardians.stream().filter(guardian -> guardian.down).count();
        if (down == guardians.size()) {
            enter(Stage.BARRIER_DOWN);
            return;
        }
        if (defeated) GUARDIANS_DOWN.get(down - 1).forEach(this::say);

        tickRogues();
        for (Guardian guardian : guardians) {
            if (!guardian.down) {
                guardian.act();
            } else if (clock >= guardian.revivesAt) {
                guardian.revive();
                say(random(REVIVE).formatted(guardian.getDisplayName()));
            }
        }
    }

    private void bodySlam(Guardian guardian) {
        for (DungeonPlayer player : fighters()) {
            Vec away = player.getPosition().sub(guardian.getPosition()).asVec();
            if (Math.abs(away.x()) > 1.5 || Math.abs(away.z()) > 1.5 || away.y() > 3) continue;
            PlayerActionDamagedAttacked.hit(guardian, player, BODY_SLAM_DAMAGE);
            Vec push = away.withY(0).isZero() ? new Vec(1, 0, 0) : away.withY(0).normalize();
            player.setVelocity(push.mul(20).withY(8));
        }
    }

    private void tickHealthy(Guardian healthy) {
        if (healthy.age % GIGA_HEAL_TICKS == GIGA_HEAL_TICKS - 1) healthy.startGigaHeal();
        if (healthy.tickGigaHeal()) {
            guardians.stream().filter(guardian -> !guardian.down).forEach(GuardianMob::restore);
        }
    }

    private void tickReinforced(Guardian reinforced) {
        if (reinforced.age % TNT_RAIN_TICKS == TNT_RAIN_TICKS - 1) rainTnt(reinforced, stats.reinforced().damage());
        if (reinforced.age % ROGUE_TICKS == ROGUE_TICKS - 1) summonRogues(reinforced);
    }

    /** Close players are shocked every second, and twice a second for far more once enough hits made it angry. */
    private void tickChaos(Guardian chaos) {
        if (chaos.anger >= ANGER_HITS) {
            chaos.anger = 0;
            chaos.angryUntil = clock + ANGRY_TICKS;
        }
        boolean angry = clock < chaos.angryUntil;
        if (chaos.age % (angry ? 10 : 20) != 0) return;
        for (DungeonPlayer player : fighters()) {
            if (player.getDistanceSquared(chaos) > DISCHARGE_RANGE * DISCHARGE_RANGE) continue;
            particles(Particle.ELECTRIC_SPARK, player.getPosition().add(0, 1, 0), 0.5, 20);
            PlayerActionDamagedAttacked.hit(chaos, player, angry ? ANGRY_DISCHARGE_DAMAGE : DISCHARGE_DAMAGE);
        }
    }

    /** Charges, burns one player and overheats. */
    private void tickBeam(GuardianMob shooter, int age) {
        int inCycle = age % (BEAM_CHARGE_TICKS + BEAM_TICKS + BEAM_COOLDOWN_TICKS);
        if (inCycle == BEAM_CHARGE_TICKS) nearest(shooter).ifPresent(shooter::aimBeam);
        DungeonPlayer target = shooter.beamTarget;
        if (target == null) return;
        if (inCycle >= BEAM_CHARGE_TICKS + BEAM_TICKS || !fighters().contains(target)) {
            shooter.aimBeam(null);
        } else if (inCycle % 20 == 0) {
            trueDamage(shooter, target, BEAM_DAMAGE);
        }
    }

    private void rainTnt(CatacombsMob owner, double damage) {
        double offset = game.random().nextDouble() * Math.PI;
        for (int index = 0; index < TNT_AMOUNT; index++) {
            double angle = offset + 2 * Math.PI * index / TNT_AMOUNT;
            Pos target = owner.getPosition().add(Math.cos(angle) * TNT_CIRCLE, 0, Math.sin(angle) * TNT_CIRCLE)
                    .withY(CatacombsWorld.FLOOR_Y + 1);
            Entity entity = new Entity(EntityType.TNT);
            entity.setInstance(game.instance(), target.add(0, 10, 0));
            tnt.add(new Tnt(entity, owner, damage, target, clock + TNT_FALL_TICKS));
        }
    }

    private void tickTnt() {
        tnt.removeIf(falling -> {
            if (clock < falling.explodesAt()) return false;
            falling.entity().remove();
            particles(Particle.EXPLOSION, falling.target(), 0, 1);
            sound("entity.generic.explode", falling.target());
            for (DungeonPlayer player : fighters()) {
                if (player.getPosition().distanceSquared(falling.target()) > TNT_RADIUS * TNT_RADIUS) continue;
                PlayerActionDamagedAttacked.hit(falling.owner(), player, falling.damage());
            }
            return true;
        });
    }

    private void summonRogues(CatacombsMob summoner) {
        for (int index = 0; index < ROGUE_AMOUNT && rogues.size() < MAX_ROGUES; index++) {
            double angle = game.random().nextDouble() * 2 * Math.PI;
            spawnRogue(master, summoner.getPosition().add(Math.cos(angle) * 3, 0, Math.sin(angle) * 3).withY(CatacombsWorld.FLOOR_Y + 1));
        }
    }

    private void spawnRogue(boolean elder, Pos position) {
        Rogue rogue = new Rogue(elder);
        rogues.add(rogue);
        rogue.setInstance(game.instance(), position);
    }

    private void tickRogues() {
        rogues.removeIf(rogue -> rogue.isDead() || rogue.isRemoved());
        for (Rogue rogue : List.copyOf(rogues)) {
            if (rogue.elder || clock < rogue.growsAt) continue;
            rogues.remove(rogue);
            rogue.despawnQuietly();
            spawnRogue(true, rogue.getPosition());
        }
    }

    // ------------------------------------------------------------------ the Professor himself

    private void tickDuel() {
        int inCycle = ticks % DUEL_CYCLE_TICKS;
        if (inCycle == VOLLEY_AT) say(random(VOLLEY));
        int sinceVolley = inCycle - VOLLEY_AT;
        if (sinceVolley >= 0 && sinceVolley < VOLLEY_SHOTS * VOLLEY_SHOT_TICKS && sinceVolley % VOLLEY_SHOT_TICKS == 0) {
            shootNearest(professor, EntityType.SNOWBALL, stats.boss().damage());
        }
        if (inCycle == BLIZZARD_AT) {
            for (DungeonPlayer player : fighters()) {
                particles(Particle.SNOWFLAKE, player.getPosition().add(0, 1, 0), 1, 40);
                player.addEffect(BLIZZARD_SLOWNESS);
                trueDamage(professor, player, BLIZZARD_DAMAGE);
            }
        }
    }

    private void tickGiant() {
        tickRogues();
        tickBeam(giant, ticks);
        if (ticks % TNT_RAIN_TICKS == TNT_RAIN_TICKS - 1) {
            say("How do you like the taste of Gunpowder?");
            rainTnt(giant, stats.boss().damage());
        }
        if (ticks % ROGUE_TICKS == ROGUE_TICKS - 1) summonRogues(giant);
        if (clock >= giant.healsAt && giant.getHealth() < stats.boss().health() / 2F) {
            giant.healsAt = clock + GIANT_HEAL_TICKS;
            say("These wounds are nothing for my Giga Heal!");
            giant.startGigaHeal();
        }
        if (giant.tickGigaHeal()) {
            giant.restore();
            rogues.forEach(GuardianMob::restore);
            say("Another flawless Giga Heal. You are making this too easy for me!");
        }
        tickFlood();
    }

    /** The water rises by one block at a time, row after row so that no tick has to place a whole layer. */
    private void tickFlood() {
        int since = ticks - FLOOD_START;
        if (since < 0 || since >= FLOOD_LEVEL_TICKS * FLOOD_LEVELS) return;
        int row = since % FLOOD_LEVEL_TICKS - ARENA_REACH;
        if (row <= ARENA_REACH) replaceRow(row, since / FLOOD_LEVEL_TICKS, Block.AIR, Block.WATER);
    }

    private void replaceRow(int row, int level, Block from, Block to) {
        for (int x = -ARENA_REACH; x <= ARENA_REACH; x++) {
            Pos position = CatacombsWorld.ARENA_CENTER.add(x, level, row);
            if (game.instance().getBlock(position).compare(from)) game.instance().setBlock(position, to);
        }
    }

    private void tickDefeat() {
        if (ticks == 0) removeAdds();
        int row = ticks - ARENA_REACH;
        if (row <= ARENA_REACH) {
            for (int level = 0; level < FLOOD_LEVELS; level++) replaceRow(row, level, Block.WATER, Block.AIR);
        }
        if (!speak(DEFEAT, DEFEAT_LINE_TICKS)) return;
        int since = ticks - DEFEAT.size() * DEFEAT_LINE_TICKS;
        if (since % DEFEAT_LINE_TICKS != 0) return;
        if (since == 0) strikeLightning();
        int line = since / DEFEAT_LINE_TICKS;
        if (line < NECRON.size()) {
            game.broadcast("<4>[BOSS] Necron<c>: {}", NECRON.get(line));
        } else {
            controller.accept(BossFightEvent.FORCE_COMPLETE, 0);
            game.onBossDefeated();
        }
    }

    private void strikeLightning() {
        Entity lightning = new Entity(EntityType.LIGHTNING_BOLT);
        lightning.setInstance(game.instance(), CatacombsWorld.ARENA_CENTER);
        lightning.scheduler().scheduleTask(lightning::remove, TaskSchedule.tick(10), TaskSchedule.stop());
        sound("entity.lightning_bolt.thunder", CatacombsWorld.ARENA_CENTER);
    }

    private final class Professor extends CatacombsHumanMob {
        private Professor() {
            super(ProfessorFight.this.game, ProfessorFight.this.stats.boss(), "The Professor", Behaviour.MELEE, () -> {
            });
        }

        @Override
        public synchronized boolean damage(@NotNull Damage damage) {
            float left = (float) (stats.boss().health() * FUSION_HEALTH);
            if (stage != Stage.DUEL || getHealth() - damage.getAmount() > left) return super.damage(damage);
            damage.setAmount(getHealth() - left);
            boolean applied = super.damage(damage);
            if (applied) {
                setInvulnerable(true);
                getVanillaNavigator().stop();
                enter(Stage.FUSION);
            }
            return applied;
        }

        @Override
        public void aiTick(long time) {
            if (stage == Stage.DUEL) super.aiTick(time);
        }
    }

    private abstract class GuardianMob extends CatacombsMob {
        /** Only used on the tick thread; a Giga Heal is running while hits are left to stop it. */
        private int countdown;
        private volatile int hitsLeft;
        private DungeonPlayer beamTarget;

        private GuardianMob(EntityType type, CatacombsMobStats.Stats stats, Behaviour behaviour, Runnable onDeath) {
            super(ProfessorFight.this.game, type, stats, stats.displayName(), behaviour, onDeath);
        }

        final void startGigaHeal() {
            countdown = GIGA_HEAL_COUNTDOWN;
            hitsLeft = GIGA_HEAL_HITS;
            sound("block.beacon.activate", getPosition());
        }

        /** @return whether nobody stopped the heal in time */
        final boolean tickGigaHeal() {
            if (hitsLeft <= 0) return false;
            if (countdown % 10 == 0) particles(Particle.HEART, getPosition().add(0, 1.5, 0), 0.5, 5);
            if (--countdown > 0) return false;
            hitsLeft = 0;
            return true;
        }

        final void restore() {
            setHealthShare(1);
        }

        final void setHealthShare(double share) {
            if (isDead()) return;
            setHealth((float) (getAttributeValue(Attribute.MAX_HEALTH) * share));
            updateCustomName(buildNameTag());
        }

        final void aimBeam(DungeonPlayer target) {
            beamTarget = target;
            editEntityMeta(GuardianMeta.class, meta -> meta.setTarget(target));
        }

        /** In Master Mode hits during a Giga Heal only count towards stopping it. */
        @Override
        public synchronized boolean damage(@NotNull Damage damage) {
            boolean healing = hitsLeft > 0;
            if (healing && master) damage.setAmount(0);
            boolean applied = super.damage(damage);
            if (applied && healing) hitsLeft--;
            return applied;
        }

        @Override
        public List<MobType> getMobTypes() {
            return List.of(MobType.AQUATIC, MobType.ARCANE);
        }
    }

    private final class Guardian extends GuardianMob {
        private final Kind kind;
        private volatile boolean down;
        private int revivesAt = -1;
        private int age;
        private volatile int anger;
        private int angryUntil;

        private Guardian(Kind kind) {
            CatacombsMobStats.ProfessorStats all = ProfessorFight.this.stats;
            super(EntityType.GUARDIAN, switch (kind) {
                case HEALTHY -> all.healthy();
                case REINFORCED -> all.reinforced();
                case CHAOS -> all.chaos();
                case LASER -> all.laser();
            }, Behaviour.PASSIVE, () -> {
            });
            this.kind = kind;
            setNoGravity(true);
        }

        private void act() {
            if (age % BODY_SLAM_TICKS == 0) bodySlam(this);
            switch (kind) {
                case HEALTHY -> tickHealthy(this);
                case REINFORCED -> tickReinforced(this);
                case CHAOS -> tickChaos(this);
                case LASER -> tickBeam(this, age);
            }
            age++;
        }

        /** A beaten Guardian is only gone for good once all four are down. */
        @Override
        public synchronized boolean damage(@NotNull Damage damage) {
            boolean beaten = damage.getAmount() >= getHealth() && !(master && super.hitsLeft > 0);
            if (beaten) damage.setAmount(getHealth() * 0.99F);
            boolean applied = super.damage(damage);
            if (applied && kind == Kind.CHAOS) anger++;
            if (applied && beaten) {
                super.hitsLeft = 0;
                setInvulnerable(true);
                setInvisible(true);
                down = true;
            }
            return applied;
        }

        private void revive() {
            age = 0;
            anger = 0;
            angryUntil = 0;
            revivesAt = -1;
            setHealthShare(master ? MASTER_REVIVE_HEALTH : REVIVE_HEALTH);
            setInvisible(false);
            setInvulnerable(false);
            down = false;
        }

        @Override
        public void takeKnockback(float strength, double x, double z) {
        }
    }

    private final class Rogue extends GuardianMob {
        private final boolean elder;
        private final int growsAt = clock + ROGUE_GROWTH_TICKS;

        private Rogue(boolean elder) {
            super(elder ? EntityType.ELDER_GUARDIAN : EntityType.GUARDIAN,
                    elder ? ProfessorFight.this.stats.elderRogue() : ProfessorFight.this.stats.rogue(), Behaviour.MELEE, () -> {
            });
            this.elder = elder;
        }
    }

    private final class Giant extends GuardianMob {
        private int healsAt;

        private Giant() {
            super(EntityType.ELDER_GUARDIAN, ProfessorFight.this.stats.boss(), Behaviour.PASSIVE, () -> enter(Stage.DEFEATED));
            setNoGravity(true);
        }

        @Override
        public void takeKnockback(float strength, double x, double z) {
        }
    }
}
