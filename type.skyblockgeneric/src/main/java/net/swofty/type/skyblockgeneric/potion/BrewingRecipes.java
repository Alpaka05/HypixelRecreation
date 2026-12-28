package net.swofty.type.skyblockgeneric.potion;

import java.util.ArrayList;
import java.util.List;
import net.minestom.server.item.Material;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.item.Rarity;
import net.swofty.commons.skyblock.item.attribute.attributes.ItemAttributePotionData.PotionData;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.components.BrewingIngredientComponent;
import org.jetbrains.annotations.Nullable;

/** What a bottle in the Brewing Stand turns into. */
public final class BrewingRecipes {
    private static final String AWKWARD = PotionEffectType.AWKWARD.name();
    private static final String MODIFIER = "MODIFIER";

    private BrewingRecipes() {
    }

    /** The finished item, or null if the ingredient does nothing to this bottle. */
    public static @Nullable SkyBlockItem brew(SkyBlockItem bottle, SkyBlockItem ingredient) {
        ItemType bottleType = bottle.getAttributeHandler().getPotentialType();
        ItemType ingredientType = ingredient.getAttributeHandler().getPotentialType();

        Mixin mixin = Mixin.of(ingredientType);
        if (mixin != null || bottleType == ItemType.GOD_POTION) {
            return mixin == null || bottleType != ItemType.GOD_POTION ? null : mix(bottle, mixin);
        }
        if (!ingredient.hasComponent(BrewingIngredientComponent.class)) return null;
        BrewingIngredientComponent component = ingredient.getComponent(BrewingIngredientComponent.class);

        PotionData current = bottle.getAttributeHandler().getPotionData();
        Brew brew = Brew.of(bottleType);
        PotionData result;
        PotionModifier modifier = PotionModifier.fromIngredient(ingredientType);
        if (modifier != null) {
            result = current == null || current.getEffectType().equals(AWKWARD) ? null : modify(current, modifier);
        } else if (ingredientType == ItemType.FERMENTED_SPIDER_EYE && current != null && !current.getEffectType().equals(AWKWARD)) {
            result = ferment(current);
        } else {
            result = brewEffect(component, current, brew);
        }
        if (result == null) return null;

        SkyBlockItem potion = brew == null ? bottle : new SkyBlockItem(ItemType.WATER_BOTTLE);
        potion.getAttributeHandler().setPotionData(result);
        potion.getAttributeHandler().setRarity(rarity(result.getLevel()));
        return potion;
    }

    public static Rarity rarity(int level) {
        if (level <= 2) return Rarity.COMMON;
        if (level <= 4) return Rarity.UNCOMMON;
        return level <= 6 ? Rarity.RARE : Rarity.EPIC;
    }

    private static @Nullable SkyBlockItem mix(SkyBlockItem godPotion, Mixin mixin) {
        List<String> mixins = new ArrayList<>(godPotion.getAttributeHandler().getMixins());
        if (mixins.contains(mixin.name())) return null;
        mixins.add(mixin.name());
        godPotion.getAttributeHandler().setMixins(mixins);
        return godPotion;
    }

    private static @Nullable PotionData brewEffect(BrewingIngredientComponent ingredient, @Nullable PotionData current,
                                                   @Nullable Brew brew) {
        String effectName = ingredient.getPotionEffect();
        if (effectName.equals(MODIFIER)) return null;
        PotionEffectType type = PotionEffectType.fromName(effectName);
        if (type == null) return null;

        int level = ingredient.getEffectAmplifier() + 1;
        if (type == PotionEffectType.AWKWARD) {
            return current == null && brew == null ? new PotionData(AWKWARD, 1, 0) : null;
        }
        boolean fromWater = type == PotionEffectType.WEAKNESS || type == PotionEffectType.STAMINA;
        if (brew != null) {
            if (!brew.getPotions().contains(type)) return null;
        } else if (fromWater ? current != null : current == null || !current.getEffectType().equals(AWKWARD)) {
            return null;
        }
        return new PotionData(type.name(), level, type.getBaseDuration(level), false, false,
                brew == null ? null : brew.name(), false);
    }

    private static @Nullable PotionData ferment(PotionData current) {
        PotionEffectType type = PotionEffectType.fromName(current.getEffectType());
        PotionEffectType fermented = type == null ? null : switch (type) {
            case NIGHT_VISION -> PotionEffectType.INVISIBILITY;
            case SPEED -> PotionEffectType.SLOWNESS;
            case HEALING -> PotionEffectType.DAMAGE;
            default -> null;
        };
        if (fermented == null) return null;
        int seconds = fermented == PotionEffectType.DAMAGE ? 0
                : current.isExtended() ? current.getBaseDurationSeconds() : fermented.getBaseSecondsDuration();
        return new PotionData(fermented.name(), Math.min(current.getLevel(), fermented.getMaxLevel()), seconds,
                current.isSplash(), current.isExtended(), null, current.isBoosted());
    }

    private static @Nullable PotionData modify(PotionData current, PotionModifier modifier) {
        PotionEffectType type = PotionEffectType.fromName(current.getEffectType());
        if (type == null) return null;
        int level = current.getLevel();
        int seconds = current.getBaseDurationSeconds();
        boolean splash = current.isSplash();
        boolean extended = current.isExtended();
        boolean boosted = current.isBoosted();

        if (modifier.isLevelModifier() && !boosted && level < type.getMaxBrewLevel()) {
            level = Math.min(level + modifier.getLevelIncrease(), type.getMaxBrewLevel());
            boosted = true;
        } else if (!modifier.isDurationModifier() && !modifier.makesSplash()) {
            return null;
        }
        if (modifier.isDurationModifier() && seconds > 0) {
            if (type.isSkillBoost()) {
                if (!modifier.isLevelModifier()) return null;
                seconds = type.getBaseDuration(level);
            } else {
                seconds = modifier.getDurationSeconds();
            }
            extended = true;
        }
        if (modifier.makesSplash()) {
            if (splash) return null;
            splash = true;
            extended = !modifier.halvesDuration();
        }
        return new PotionData(current.getEffectType(), level, seconds, splash, extended, current.getBrew(), boosted);
    }

    public static boolean isBottle(SkyBlockItem item) {
        Material material = item.getMaterial();
        ItemType type = item.getAttributeHandler().getPotentialType();
        return material == Material.POTION || material == Material.SPLASH_POTION
                || Brew.of(type) != null || type == ItemType.GOD_POTION;
    }
}
