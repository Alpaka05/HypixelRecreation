package net.swofty.type.skyblockgeneric.item.handlers.ability.abilities;

import lombok.NonNull;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.coordinate.Vec;
import net.minestom.server.item.Material;
import net.minestom.server.particle.Particle;
import net.swofty.type.skyblockgeneric.entity.AbilityProjectile;
import net.swofty.type.skyblockgeneric.item.handlers.ability.AbilityDamage;
import net.swofty.type.skyblockgeneric.item.handlers.ability.RegisteredAbility;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.concurrent.ThreadLocalRandom;

public class RapidFireAbility extends RegisteredAbility {
    private static final double DAMAGE = 500;
    private static final double SCALING = 0.2;
    private static final int COOLDOWN_TICKS = 4;
    private static final double SPREAD_DEGREES = 3;
    private static final double BLOCKS_PER_TICK = 1.5;
    private static final double RECOIL_RADIUS = 2.5;

    public RapidFireAbility() {
        super("RAPID_FIRE", "Rapid-fire",
                (_, _) -> "<7>Shoots a Jerry bullet, dealing <c>500 <7>damage on impact and knocking you back.\n\n<7>Each shot costs <3>+30 mana <7>more than the previous, resetting after <a>4s <7>of not firing.",
                AbilityActivation.RIGHT_CLICK, COOLDOWN_TICKS, new RampingManaCost(),
                (player, _, _, _) -> {
                    double damage = AbilityDamage.initial(player, DAMAGE, SCALING);
                    ThreadLocalRandom random = ThreadLocalRandom.current();
                    Pos aim = player.getPosition();
                    Vec direction = aim.withView(
                            aim.yaw() + (float) random.nextDouble(-SPREAD_DEGREES / 2, SPREAD_DEGREES / 2),
                            aim.pitch() + (float) random.nextDouble(-SPREAD_DEGREES / 2, SPREAD_DEGREES / 2)).direction();
                    AbilityProjectile.ofItem(player, Material.VILLAGER_SPAWN_EGG, BLOCKS_PER_TICK)
                            .velocityPerTick(direction.mul(BLOCKS_PER_TICK))
                            .trail(Particle.CRIT)
                            .onMobHit(mob -> {
                                AbilityDamage.hit(player, mob, damage);
                                return false;
                            })
                            .onEnd(position -> recoil(player, position))
                            .launch();
                    return true;
                });
    }

    private static void recoil(SkyBlockPlayer player, Pos impact) {
        Vec away = player.getPosition().sub(impact).asVec();
        if (away.length() > RECOIL_RADIUS) return;
        Vec flat = away.withY(0);
        player.setVelocity((flat.isZero() ? Vec.ZERO : flat.normalize().mul(8)).withY(10));
    }

    private static final class RampingManaCost extends AbilityManaCost {
        private static final int COST_PER_SHOT = 30;
        private static final long RESET_MS = 4000;
        private static final String SHOTS = "RAPID_FIRE_SHOTS";

        private RampingManaCost() {
            super(COST_PER_SHOT);
        }

        @Override
        protected int baseCost(SkyBlockPlayer player) {
            return COST_PER_SHOT * ((int) player.getAbilityHandler().getBuff(SHOTS) + 1);
        }

        @Override
        public void onUse(@NonNull SkyBlockPlayer player, @NonNull RegisteredAbility ability) {
            super.onUse(player, ability);
            player.getAbilityHandler().setBuff(SHOTS, player.getAbilityHandler().getBuff(SHOTS) + 1, RESET_MS);
        }
    }
}
