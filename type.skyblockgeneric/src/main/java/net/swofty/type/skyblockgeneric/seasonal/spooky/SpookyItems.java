package net.swofty.type.skyblockgeneric.seasonal.spooky;

import lombok.experimental.UtilityClass;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import net.minestom.server.coordinate.Pos;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.spooky.MobBatPinata;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.spooky.MobHeadlessHorseman;
import net.swofty.type.skyblockgeneric.region.RegionType;
import net.swofty.type.skyblockgeneric.region.SkyBlockRegion;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

@UtilityClass
public class SpookyItems {
    private static final String FIREWORK_COOLDOWN = "BAT_FIREWORK";
    private static final long FIREWORK_COOLDOWN_MS = 30_000;
    /** Hypixel only speaks of "several" Bat Piñatas. */
    private static final int PINATAS_PER_FIREWORK = 5;
    private static final int FIREWORK_HEIGHT = 5;

    public static void lightHorsemanCandle(SkyBlockPlayer player) {
        if (!isIn(player, RegionType.GRAVEYARD) && !isIn(player, RegionType.WILDERNESS)) {
            player.sendMessage("<7>Can be spawned in: <c>Graveyard<7>, <2>Wilderness");
            return;
        }
        if (!SpookyFestival.isNight()) {
            player.sendMessage("<c>This item can only be used at night!");
            return;
        }
        if (player.takeItem(ItemType.HORSEMAN_CANDLE, 1) == null) return;
        new MobHeadlessHorseman().setInstance(player.getInstance(), player.getPosition());
    }

    public static void launchBatFirework(SkyBlockPlayer player) {
        if (!isIn(player, RegionType.VILLAGE)) {
            player.sendMessage("<7>Only usable in the <b>Village<7>.");
            return;
        }
        if (player.getAbilityHandler().getBuff(FIREWORK_COOLDOWN) > 0) {
            player.sendMessage("<c>Whoa! Slow down there!");
            return;
        }
        if (player.takeItem(ItemType.BAT_FIREWORK, 1) == null) return;
        player.getAbilityHandler().setBuff(FIREWORK_COOLDOWN, 1, FIREWORK_COOLDOWN_MS);
        player.playSound(Sound.sound(Key.key("entity.firework_rocket.launch"), Sound.Source.PLAYER, 1f, 1f));
        Pos explosion = player.getPosition().add(0, FIREWORK_HEIGHT, 0);
        for (int i = 0; i < PINATAS_PER_FIREWORK; i++) {
            new MobBatPinata().setInstance(player.getInstance(), explosion);
        }
    }

    private static boolean isIn(SkyBlockPlayer player, RegionType type) {
        SkyBlockRegion region = player.getRegion();
        return region != null && region.getType() == type;
    }
}
