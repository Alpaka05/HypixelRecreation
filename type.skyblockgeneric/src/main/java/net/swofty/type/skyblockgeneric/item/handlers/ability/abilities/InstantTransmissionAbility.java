package net.swofty.type.skyblockgeneric.item.handlers.ability.abilities;

import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import net.minestom.server.coordinate.BlockVec;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.entity.RelativeFlags;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.handlers.ability.RegisteredAbility;
import net.swofty.type.skyblockgeneric.item.handlers.ability.TeleportPath;
import net.swofty.type.skyblockgeneric.item.handlers.reforge.ReforgeBonuses;
import net.swofty.type.skyblockgeneric.item.set.ArmorSetEffectDispatcher;
import net.swofty.type.skyblockgeneric.item.set.ArmorSetRegistry;
import net.swofty.type.skyblockgeneric.item.upgrade.ItemModifier;
import net.swofty.type.skyblockgeneric.item.handlers.equipment.EquipmentEffects;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.user.statistics.TemporaryStatistic;

public class InstantTransmissionAbility extends RegisteredAbility {
    private static final int DISTANCE = 8;
    private static final long SPEED_DURATION_MS = 3000;
    private static final int STRONG_BLOOD_DISTANCE = 2;
    private static final long STRONG_BLOOD_SPEED_MS = 3000;

    /**
     * @param stacks whether every cast adds its own speed boost (Aspect of the End) or only
     *               refreshes the running one (Aspect of the Void)
     */
    public InstantTransmissionAbility(String id, int manaCost, boolean stacks) {
        super(id, "Instant Transmission",
                (_, item) -> "<7>Teleport <a>%d blocks <7>ahead of you and gain <a>+50 <f>Speed <7>for <a>3 seconds<7>.".formatted(distance(item)),
                AbilityActivation.RIGHT_CLICK, 0, new AbilityMovementManaCost(manaCost),
                (player, item, _, _) -> {
                    boolean strongBlood = player.getArmorSet() == ArmorSetRegistry.STRONG_DRAGON;
                    if (!teleport(player, distance(item) + (strongBlood ? STRONG_BLOOD_DISTANCE : 0))) {
                        player.sendMessage("<c>There are blocks in the way!");
                        return false;
                    }

                    ReforgeBonuses.onTransmission(player);
                    ItemStatistics.Builder statistics = ItemStatistics.builder().withBase(ItemStatistic.SPEED, 50D);
                    if (strongBlood) statistics.withBase(ItemStatistic.STRENGTH, 5D);
                    TemporaryStatistic boost = TemporaryStatistic.builder()
                            .withStatistics(statistics.build())
                            .withExpirationInMs(SPEED_DURATION_MS + (strongBlood ? STRONG_BLOOD_SPEED_MS : 0))
                            .withDisplayName("Instant Transmission")
                            .build();
                    if (stacks) player.getStatistics().boostStatistic(boost);
                    else player.getStatistics().refreshStatistic(boost);
                    return true;
                });
    }

    private static int distance(SkyBlockItem item) {
        return DISTANCE + ItemModifier.TRANSMISSION_TUNER.countOn(item);
    }

    static boolean teleport(SkyBlockPlayer player, double distance) {
        BlockVec destination = TeleportPath.transmission(TeleportPath.passableIn(player.getInstance()),
                player.getPosition(), player.getEyeHeight(), distance);
        if (destination == null) return false;
        moveTo(player, destination);
        player.getInstance().playSound(Sound.sound(Key.key("entity.enderman.teleport"), Sound.Source.PLAYER, 1f, 1f),
                player.getPosition());
        return true;
    }

    /** Stops the player's momentum and keeps the direction they look in. */
    static void moveTo(SkyBlockPlayer player, BlockVec feet) {
        EquipmentEffects.onTeleport(player);
        ArmorSetEffectDispatcher.onTeleport(player);
        player.teleport(new Pos(feet.x() + 0.5, feet.y(), feet.z() + 0.5, 0, 0), null, RelativeFlags.VIEW);
    }
}
