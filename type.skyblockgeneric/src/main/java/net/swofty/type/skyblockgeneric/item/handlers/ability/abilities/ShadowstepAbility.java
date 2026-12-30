package net.swofty.type.skyblockgeneric.item.handlers.ability.abilities;

import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.item.handlers.ability.AbilityDamage;
import net.swofty.type.skyblockgeneric.item.handlers.ability.RegisteredAbility;
import net.swofty.type.skyblockgeneric.item.handlers.ability.TeleportPath;
import net.swofty.type.skyblockgeneric.user.statistics.TemporaryStatistic;

import java.util.List;

public final class ShadowstepAbility extends RegisteredAbility {
    public static final String ID = "SHADOWSTEP";
    private static final double RANGE = 20;
    private static final double STRENGTH = 25;
    private static final long STRENGTH_MS = 10_000;

    public ShadowstepAbility() {
        super(ID, "Shadowstep",
                (_, _) -> "<7>Teleport behind the enemy you are looking at, gaining <c>+25 Strength<7> for <a>10<7> seconds. Max range of 20 blocks. Cooldown resets on kills.",
                AbilityActivation.RIGHT_CLICK, 1_200, new NoAbilityCost(),
                (player, _, _, _) -> {
                    List<SkyBlockMob> inSight = AbilityDamage.mobsInSight(player, RANGE, 0);
                    if (inSight.isEmpty()) return false;
                    player.teleport(ShadowFuryAbility.behind(inSight.getFirst(), TeleportPath.passableIn(player.getInstance())));
                    player.getInstance().playSound(Sound.sound(Key.key("entity.enderman.teleport"),
                            Sound.Source.PLAYER, 1f, 1f), player.getPosition());
                    player.getStatistics().refreshStatistic(TemporaryStatistic.builder()
                            .withStatistics(ItemStatistics.builder().withBase(ItemStatistic.STRENGTH, STRENGTH).build())
                            .withDisplayName("Shadowstep")
                            .withExpirationInMs(STRENGTH_MS)
                            .build());
                    return true;
                });
    }
}
