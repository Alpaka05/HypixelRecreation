package net.swofty.type.dungeon.entity;

import lombok.RequiredArgsConstructor;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import net.kyori.adventure.sound.SoundStop;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.coordinate.Vec;
import net.minestom.server.entity.Entity;
import net.minestom.server.entity.EntityType;
import net.minestom.server.entity.ai.TargetSelector;
import net.minestom.server.entity.ai.target.ClosestEntityTarget;
import net.minestom.server.entity.attribute.Attribute;
import net.minestom.server.entity.damage.Damage;
import net.minestom.server.entity.damage.EntityDamage;
import net.minestom.server.network.packet.server.play.ParticlePacket;
import net.minestom.server.particle.Particle;
import net.minestom.server.timer.TaskSchedule;
import net.swofty.dungeons.catacombs.CatacombsFloor;
import net.swofty.dungeons.catacombs.CatacombsMode;
import net.swofty.dungeons.catacombs.classes.DungeonClassType;
import net.swofty.dungeons.catacombs.mob.CatacombsMobStats.Stats;
import net.swofty.type.dungeon.run.CatacombsGame;
import net.swofty.type.dungeon.run.DungeonMember;
import net.swofty.type.dungeon.user.DungeonPlayer;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/** One of the undead the Watcher raises. From Floor II on, most of them have an ability of their own. */
public final class WatcherUndead extends CatacombsMob {
    private static final double OOZE_HEALTH_MULTIPLIER = 1.25;
    private static final double FREAK_DAMAGE_MULTIPLIER = 1.2;
    private static final double LEECH_REGENERATION_SHARE = 0.02;
    private static final int PSYCHO_TELEPORT_ODDS = 3;
    private static final double PSYCHO_TELEPORT_DISTANCE = 1.5;
    private static final double FLAMER_RADIUS = 5;
    private static final double FLAMER_DAMAGE_SHARE = 0.01;
    private static final int MUTE_TICKS = 100;
    private static final int PARASITE_SILVERFISH = 3;
    private static final Stats SILVERFISH =
            new Stats("WATCHER_SILVERFISH", "Silverfish", 1, 33_333, 800, 0, 0, 0, 0);
    private static final Stats MASTER_SILVERFISH =
            new Stats("WATCHER_SILVERFISH", "Silverfish", 1, 999_999, 30_000, 0, 0, 0, 0);

    @RequiredArgsConstructor
    public enum Kind {
        MR_DEAD("Mr. Dead", null),
        REVOKER("Revoker", null),
        TEAR("Tear", null),
        SKULL("Skull", null),
        WALKER("Walker", null),
        CANNIBAL("Cannibal", DungeonClassType.BERSERK),
        FROST("Frost", DungeonClassType.MAGE),
        PUTRID("Putrid", DungeonClassType.HEALER),
        REAPER("Reaper", DungeonClassType.ARCHER),
        VADER("Vader", DungeonClassType.TANK),
        FLAMER("Flamer", null),
        FREAK("Freak", null),
        LEECH("Leech", null),
        MUTE("Mute", null),
        OOZE("Ooze", null),
        PARASITE("Parasite", null),
        PSYCHO("Psycho", null);

        private final String displayName;
        /** The class this undead goes for first. */
        private final @Nullable DungeonClassType prey;
    }

    private final Kind kind;
    private final boolean hasAbility;

    public WatcherUndead(CatacombsGame game, Kind kind, Stats stats, Runnable onDeath) {
        this.kind = kind;
        boolean hasAbility = game.getFloor().floor().compareTo(CatacombsFloor.FLOOR_TWO) >= 0;
        this.hasAbility = hasAbility;
        WatcherUndead[] self = new WatcherUndead[1];
        super(game, EntityType.ZOMBIE, hasAbility ? adjusted(kind, stats) : stats, kind.displayName, Behaviour.MELEE, () -> {
            onDeath.run();
            self[0].lastBreath();
        });
        self[0] = this;
    }

    private static Stats adjusted(Kind kind, Stats stats) {
        double health = stats.health() * (kind == Kind.OOZE ? OOZE_HEALTH_MULTIPLIER : 1);
        double damage = stats.damage() * (kind == Kind.FREAK ? FREAK_DAMAGE_MULTIPLIER : 1);
        return new Stats(stats.id(), stats.displayName(), stats.level(), Math.round(health), Math.round(damage),
                stats.defense(), stats.combatXp(), stats.coins(), stats.xpOrbs());
    }

    private boolean is(Kind ability) {
        return hasAbility && kind == ability;
    }

    @Override
    public List<TargetSelector> getTargetSelectors() {
        List<TargetSelector> selectors = new ArrayList<>(super.getTargetSelectors());
        if (hasAbility && kind.prey != null) selectors.addFirst(new ClosestEntityTarget(this, 16D, this::isPrey));
        return selectors;
    }

    private boolean isPrey(Entity entity) {
        if (!canTarget(entity)) return false;
        DungeonMember member = getGame().member((DungeonPlayer) entity);
        return member != null && member.getDungeonClass() == kind.prey;
    }

    @Override
    public boolean damage(@NotNull Damage damage) {
        boolean applied = super.damage(damage);
        if (applied && is(Kind.PSYCHO) && !isDead() && damage.getAttacker() instanceof DungeonPlayer player
                && getGame().random().nextInt(PSYCHO_TELEPORT_ODDS) == 0) {
            teleportBehind(player);
        }
        return applied;
    }

    private void teleportBehind(DungeonPlayer player) {
        Pos position = player.getPosition();
        Pos behind = position.sub(position.withPitch(0).direction().mul(PSYCHO_TELEPORT_DISTANCE));
        if (getInstance().getBlock(behind).solid() || getInstance().getBlock(behind.add(0, 1, 0)).solid()) return;
        getVanillaNavigator().stop();
        teleport(behind);
    }

    @Override
    public void aiTick(long time) {
        super.aiTick(time);
        if (is(Kind.LEECH) && !isDead() && getAliveTicks() % 20 == 0) {
            heal(getAttributeValue(Attribute.MAX_HEALTH) * LEECH_REGENERATION_SHARE);
        }
    }

    /** Called when this undead has hurt a player. */
    public void onHit(DungeonPlayer player) {
        if (!is(Kind.MUTE)) return;
        AtomicInteger left = new AtomicInteger(MUTE_TICKS);
        player.scheduler().submitTask(() -> {
            player.stopSound(SoundStop.all());
            return left.decrementAndGet() > 0 ? TaskSchedule.tick(1) : TaskSchedule.stop();
        });
    }

    private void lastBreath() {
        if (is(Kind.FLAMER)) {
            explode();
        } else if (is(Kind.PARASITE)) {
            Stats silverfish = getGame().getFloor().mode() == CatacombsMode.MASTER ? MASTER_SILVERFISH : SILVERFISH;
            for (int index = 0; index < PARASITE_SILVERFISH; index++) {
                new CatacombsMob(getGame(), EntityType.SILVERFISH, silverfish, silverfish.displayName(), Behaviour.MELEE, () -> {
                }).setInstance(getInstance(), getPosition());
            }
        }
    }

    private void explode() {
        for (DungeonPlayer player : targetsWithin(FLAMER_RADIUS)) {
            player.damage(new EntityDamage(this, (float) (player.getMaxHealth() * FLAMER_DAMAGE_SHARE)));
        }
        getInstance().sendGroupedPacket(new ParticlePacket(Particle.EXPLOSION, getPosition().add(0, 1, 0), Vec.ZERO, 0, 1));
        getInstance().playSound(Sound.sound(Key.key("entity.generic.explode"), Sound.Source.HOSTILE, 1F, 1F), getPosition());
    }
}
