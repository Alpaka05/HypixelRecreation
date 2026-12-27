package net.swofty.type.skyblockgeneric.entity.mob.mobs.seacreature;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;
import java.util.function.Supplier;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.coordinate.Vec;
import net.minestom.server.entity.GameMode;
import net.minestom.server.entity.Player;
import net.minestom.server.entity.attribute.Attribute;
import net.minestom.server.instance.Instance;
import net.minestom.server.item.ItemStack;
import net.minestom.server.item.Material;
import net.minestom.server.network.packet.server.play.ParticlePacket;
import net.minestom.server.particle.Particle;
import net.minestom.server.potion.Potion;
import net.minestom.server.potion.PotionEffect;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.text.Text;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.Nullable;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
final class SeaCreatureAbilities {
    private static final double RANGE = 16D;
    private static final Consumer<SkyBlockPlayer> NO_EFFECT = player -> {
    };

    static Supplier<SeaCreatureAbility> shoot(Material projectile, int intervalTicks, double minimumDistance) {
        return shoot(projectile, intervalTicks, minimumDistance, NO_EFFECT);
    }

    /** Throws {@code projectile} at the closest player who is further away than {@code minimumDistance}. */
    static Supplier<SeaCreatureAbility> shoot(Material projectile, int intervalTicks, double minimumDistance,
                                              Consumer<SkyBlockPlayer> onHit) {
        return () -> new SeaCreatureAbility() {
            @Override
            public void tick(SeaCreatureMob mob) {
                if (mob.getAgeTicks() % intervalTicks != 0) return;
                closestPlayer(mob, RANGE)
                        .filter(target -> target.getDistance(mob) > minimumDistance)
                        .ifPresent(target -> SeaCreatureProjectile.launch(mob, target, projectile, 0.9D, onHit));
            }
        };
    }

    static Supplier<SeaCreatureAbility> inkling() {
        return shoot(Material.GLOW_INK_SAC, 20, 0D,
                player -> player.addEffect(new Potion(PotionEffect.BLINDNESS, 0, 40)));
    }

    /** Stands still for three seconds, then throws snowballs at everybody within 32 blocks. */
    static Supplier<SeaCreatureAbility> frosty() {
        return () -> new SeaCreatureAbility() {
            @Override
            public void tick(SeaCreatureMob mob) {
                if (mob.getAgeTicks() < 60 || mob.getAgeTicks() % 20 != 0) return;
                playersWithin(mob, 32D).forEach(target ->
                        SeaCreatureProjectile.launch(mob, target, Material.SNOWBALL, 0.9D, NO_EFFECT));
            }
        };
    }

    /** Hurls whoever stands next to the creature into the air. */
    static Supplier<SeaCreatureAbility> toss(int intervalTicks, double range) {
        return () -> new SeaCreatureAbility() {
            @Override
            public void tick(SeaCreatureMob mob) {
                if (mob.getAgeTicks() % intervalTicks != 0) return;
                playersWithin(mob, range).forEach(target -> {
                    mob.attack(target, true);
                    target.setVelocity(new Vec(0, 16, 0));
                });
            }
        };
    }

    /** Damage grows by 20% per second alive, up to 300%. */
    static Supplier<SeaCreatureAbility> fullMoonRage() {
        return () -> new SeaCreatureAbility() {
            @Override
            public double damageMultiplier(SeaCreatureMob mob) {
                return werewolfMultiplier(mob.getAgeTicks());
            }
        };
    }

    static double werewolfMultiplier(int ageTicks) {
        return Math.min(3D, 1D + 0.2D * (ageTicks / 20));
    }

    /** Bursts into pumpkin particles as soon as it reaches a player. */
    static Supplier<SeaCreatureAbility> explodeOnContact(double range) {
        return () -> new SeaCreatureAbility() {
            @Override
            public void tick(SeaCreatureMob mob) {
                List<SkyBlockPlayer> targets = playersWithin(mob, range);
                if (targets.isEmpty()) return;
                targets.forEach(target -> mob.attack(target, true));
                mob.getInstance().sendGroupedPacket(new ParticlePacket(
                        Particle.ITEM.withItem(ItemStack.of(Material.CARVED_PUMPKIN)),
                        mob.getPosition().add(0, 0.5D, 0), new Vec(0.5D, 0.5D, 0.5D), 0.1F, 40));
                mob.despawnQuietly();
            }
        };
    }

    /** At half health a second creature with half the original health joins the fight. */
    static Supplier<SeaCreatureAbility> splitInTwo(Supplier<SeaCreatureProfile> half, String message) {
        return () -> new SeaCreatureAbility() {
            private boolean split;

            @Override
            public void onDamaged(SeaCreatureMob mob) {
                if (split || mob.getHealth() > mob.getAttributeValue(Attribute.MAX_HEALTH) / 2) return;
                split = true;
                SeaCreatureSpawner.summon(mob, half.get(), mob.getPosition());
                owner(mob).ifPresent(owner -> owner.sendMessage(message));
            }
        };
    }

    static Supplier<SeaCreatureAbility> summon(int intervalTicks, Supplier<SeaCreatureProfile> minion, String message) {
        return () -> new SeaCreatureAbility() {
            @Override
            public void tick(SeaCreatureMob mob) {
                if (mob.getAgeTicks() % intervalTicks != 0) return;
                SeaCreatureSpawner.summon(mob, minion.get(), mob.getPosition());
                owner(mob).ifPresent(owner -> owner.sendMessage(message));
            }
        };
    }

    /** Runs from players and loses a gift with every hit. */
    static Supplier<SeaCreatureAbility> stealGifts() {
        return () -> new SeaCreatureAbility() {
            @Override
            public void tick(SeaCreatureMob mob) {
                if (mob.getAgeTicks() % 10 != 0) return;
                closestPlayer(mob, RANGE).ifPresent(player -> {
                    Vec away = mob.getPosition().sub(player.getPosition()).asVec().withY(0);
                    if (away.isZero()) return;
                    mob.getVanillaNavigator().pathTo(mob.getPosition().add(away.normalize().mul(8D)));
                });
            }

            @Override
            public void onDamaged(SeaCreatureMob mob) {
                if (mob.getLastDamageSource() != null
                        && mob.getLastDamageSource().getAttacker() instanceof SkyBlockPlayer player) {
                    player.giveLoot(new SkyBlockItem(ItemType.WHITE_GIFT), 1, mob.getPosition());
                }
            }
        };
    }

    /** A gang of tadpoles. The last one to die turns into the frog that carries the loot. */
    static Supplier<SeaCreatureAbility> turnIntoWhenLastOfGang(AtomicInteger gang, Supplier<SeaCreatureProfile> leader) {
        return () -> new SeaCreatureAbility() {
            @Override
            public void onKilled(SeaCreatureMob mob) {
                if (gang.decrementAndGet() == 0) SeaCreatureSpawner.summon(mob, leader.get(), mob.getPosition());
            }
        };
    }

    /** Circles over the pond and climbs whenever somebody gets close. */
    static Supplier<SeaCreatureAbility> flyInCircles() {
        return () -> new SeaCreatureAbility() {
            private Pos centre;
            private double height = 12D;

            @Override
            public void tick(SeaCreatureMob mob) {
                if (centre == null) {
                    centre = mob.getPosition();
                    mob.setNoGravity(true);
                }
                boolean approached = closestPlayer(mob, 8D).isPresent();
                height = Math.clamp(height + (approached ? 0.3D : -0.05D), 12D, 30D);

                double angle = mob.getAgeTicks() * 0.03D;
                Pos next = centre.add(Math.cos(angle) * 14D, height, Math.sin(angle) * 14D);
                Vec heading = next.sub(mob.getPosition()).asVec();
                // The dragon model faces backwards.
                mob.refreshPosition(heading.isZero() ? next : next.withDirection(heading.neg()));
            }

            @Override
            public void onKilled(SeaCreatureMob mob) {
                if (mob.getInstance() == null) return;
                Text defeated = Text.of("<c><l>DEFEATED! </l><c>A <4>Reindrake <c>was slain and dropped all its loot!");
                mob.getInstance().getPlayers().forEach(player -> player.sendMessage(defeated.asComponent()));
            }
        };
    }

    /**
     * The Wiki Tiki: sprays rings of fire and calls laser totems, and cannot be hurt while one stands.
     */
    static Supplier<SeaCreatureAbility> laserTotems(Supplier<SeaCreatureProfile> totem) {
        return () -> new SeaCreatureAbility() {
            private static final int RING_INTERVAL_TICKS = 40;
            private static final int TOTEM_INTERVAL_TICKS = 400;
            private static final int TOTEMS = 2;
            private static final double RING_RADIUS = 5D;

            @Override
            public void tick(SeaCreatureMob mob) {
                if (mob.getAgeTicks() % RING_INTERVAL_TICKS == 0) {
                    for (int step = 0; step < 24; step++) {
                        double angle = Math.PI * 2 * step / 24;
                        mob.getInstance().sendGroupedPacket(new ParticlePacket(Particle.FLAME,
                                mob.getPosition().add(Math.cos(angle) * RING_RADIUS, 0.5D, Math.sin(angle) * RING_RADIUS),
                                Vec.ZERO, 0F, 1));
                    }
                    playersWithin(mob, RING_RADIUS).forEach(target -> mob.attack(target, false));
                }
                if (mob.getAgeTicks() % TOTEM_INTERVAL_TICKS == 0 && !totemStands(mob)) {
                    for (int i = 0; i < TOTEMS; i++) {
                        SeaCreatureSpawner.summon(mob, totem.get(), mob.getPosition().add(i == 0 ? 4D : -4D, 0, 0));
                    }
                }
            }

            @Override
            public boolean blocksDamage(SeaCreatureMob mob, @Nullable Player attacker) {
                if (!totemStands(mob)) return false;
                if (attacker != null) {
                    attacker.sendMessage(Text.of("<a>The Wiki Tiki is <c><l>IMMUNE! </l><a>Attack its <e>laser totems<a>!").asComponent());
                }
                return true;
            }

            private boolean totemStands(SeaCreatureMob mob) {
                return SeaCreatureSpawner.aliveOf(mob.getOwnerUuid()).stream()
                        .anyMatch(other -> other.getSeaCreatureId().equals(totem.get().id()));
            }
        };
    }

    static int gangSize() {
        return ThreadLocalRandom.current().nextBoolean() ? 3 : 5;
    }

    private static Optional<SkyBlockPlayer> owner(SeaCreatureMob mob) {
        return mob.getOwnerUuid() == null || mob.getInstance() == null
                ? Optional.empty()
                : Optional.ofNullable((SkyBlockPlayer) mob.getInstance().getPlayerByUuid(mob.getOwnerUuid()));
    }

    private static Optional<SkyBlockPlayer> closestPlayer(SeaCreatureMob mob, double range) {
        return playersWithin(mob, range).stream().min(Comparator.comparingDouble(mob::getDistanceSquared));
    }

    private static List<SkyBlockPlayer> playersWithin(SeaCreatureMob mob, double range) {
        Instance instance = mob.getInstance();
        if (instance == null) return List.of();
        return instance.getPlayers().stream()
                .filter(SkyBlockPlayer.class::isInstance)
                .map(SkyBlockPlayer.class::cast)
                .filter(player -> !player.isDead()
                        && player.getGameMode() != GameMode.CREATIVE && player.getGameMode() != GameMode.SPECTATOR)
                .filter(player -> player.getDistanceSquared(mob) <= range * range)
                .toList();
    }
}
