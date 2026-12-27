package net.swofty.type.skyblockgeneric.item.handlers.ability.abilities;

import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.entity.Entity;
import net.minestom.server.entity.EntityType;
import net.minestom.server.instance.Instance;
import net.minestom.server.timer.TaskSchedule;
import net.swofty.type.skyblockgeneric.item.handlers.ability.AbilityDamage;
import net.swofty.type.skyblockgeneric.item.handlers.ability.RegisteredAbility;
import net.swofty.type.skyblockgeneric.item.handlers.ability.TeleportPath;

import java.util.Comparator;

public class LightningStrikeAbility extends RegisteredAbility {
    private static final double RANGE = 10;
    private static final double DAMAGE = 250;
    private static final double SCALING = 0.3;
    private static final double STRIKE_RADIUS = 3;

    public LightningStrikeAbility() {
        super("LIGHTNING_STRIKE", "Lightning Strike",
                (_, _) -> "<7>Strikes lightning up to <f>10 blocks <7>away, dealing <c>250 <7>damage to the nearest monster.",
                AbilityActivation.RIGHT_CLICK, 0, new AbilityManaCost(25),
                (player, _, _, _) -> {
                    Instance instance = player.getInstance();
                    Pos target = TeleportPath.crosshair(player, RANGE);
                    Entity lightning = new Entity(EntityType.LIGHTNING_BOLT);
                    lightning.setInstance(instance, target);
                    lightning.scheduler().scheduleTask(lightning::remove, TaskSchedule.tick(10), TaskSchedule.stop());
                    instance.playSound(Sound.sound(Key.key("entity.lightning_bolt.impact"), Sound.Source.PLAYER, 0.5f, 1f), target);

                    double damage = AbilityDamage.initial(player, DAMAGE, SCALING);
                    AbilityDamage.mobsWithin(instance, target, STRIKE_RADIUS).stream()
                            .min(Comparator.comparingDouble(mob -> mob.getPosition().distanceSquared(target)))
                            .ifPresent(mob -> AbilityDamage.hit(player, mob, damage));
                    return true;
                });
    }
}
