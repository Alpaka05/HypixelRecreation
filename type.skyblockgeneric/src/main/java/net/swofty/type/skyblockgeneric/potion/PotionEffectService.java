package net.swofty.type.skyblockgeneric.potion;

import net.swofty.type.skyblockgeneric.item.handlers.accessory.AccessoryEffects;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetEvent;
import net.swofty.commons.skyblock.item.attribute.attributes.ItemAttributePotionData.PotionData;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.skill.SkillCategories;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.Nullable;

/** Applies the potions that are drunk or splashed. What they do is up to the handler of their effect. */
public class PotionEffectService {

    public static void applyToPlayer(SkyBlockPlayer player, PotionData potionData) {
        ActiveEffect effect = effect(potionData, player.getSkills().getCurrentLevel(SkillCategories.ALCHEMY));
        if (effect == null) return;

        effect = effect.withRemaining(player.getPetData().dispatch(
                new PetEvent.PotionDuration(player, null, effect.type(), effect.remainingMs())).durationMs());
        effect = effect.withRemaining((long) (effect.remainingMs() * AccessoryEffects.potionDurationMultiplier(player)));
        effect.type().getHandler().applyToPlayer(player, effect);
        sendPotionMessage(player, effect);
    }

    public static void applySplashToPlayer(SkyBlockPlayer player, PotionData potionData, int alchemyLevel, double distance) {
        ActiveEffect effect = effect(potionData, alchemyLevel);
        if (effect == null || !effect.type().getHandler().affectsOtherPlayers()) return;
        effect.type().getHandler().applySplashToPlayer(player, effect, distance);
    }

    public static void applySplashToMob(SkyBlockMob mob, PotionData potionData, int alchemyLevel, double distance) {
        ActiveEffect effect = effect(potionData, alchemyLevel);
        if (mob == null || effect == null || !effect.type().getHandler().affectsMobs()) return;
        effect.type().getHandler().applyToMob(mob, effect, distance);
    }

    private static @Nullable ActiveEffect effect(@Nullable PotionData potionData, int alchemyLevel) {
        if (potionData == null) return null;
        PotionEffectType type = PotionEffectType.fromName(potionData.getEffectType());
        return type == null ? null : new ActiveEffect(type, potionData.getLevel(),
                Brew.fromName(potionData.getBrew()), potionData.getFinalDurationMs(alchemyLevel));
    }

    private static void sendPotionMessage(SkyBlockPlayer player, ActiveEffect effect) {
        String name = effect.type().getLevelDisplay(effect.level());
        String colorToken = effect.type().getCategory().getColorToken();
        if (effect.type().getCategory() == PotionEffectCategory.INSTANT) {
            player.sendMessage("<color:'{}'>You drank a {} Potion!", colorToken, name);
        } else {
            player.sendMessage("<color:'{}'>You drank a {} Potion! <7>({})", colorToken, name,
                    formatClock(effect.remainingMs()));
        }
    }

    /** 5:00, or 1:00:00 from an hour on. */
    public static String formatClock(long milliseconds) {
        long seconds = milliseconds / 1000;
        return seconds >= 3600 ? "%d:%02d:%02d".formatted(seconds / 3600, seconds / 60 % 60, seconds % 60)
                : "%d:%02d".formatted(seconds / 60, seconds % 60);
    }
}
