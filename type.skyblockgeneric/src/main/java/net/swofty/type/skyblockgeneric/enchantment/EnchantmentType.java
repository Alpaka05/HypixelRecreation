package net.swofty.type.skyblockgeneric.enchantment;

import lombok.Getter;
import lombok.SneakyThrows;
import net.swofty.commons.StringUtility;
import net.swofty.type.skyblockgeneric.enchantment.abstr.Ench;
import net.swofty.type.skyblockgeneric.enchantment.abstr.EnchFromTable;
import net.swofty.type.skyblockgeneric.enchantment.abstr.UltimateEnchantment;
import net.swofty.type.skyblockgeneric.enchantment.impl.*;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.Nullable;

@Getter
public enum EnchantmentType {
    SHARPNESS(EnchantmentSharpness.class),
    EFFICIENCY(EnchantmentEfficiency.class),
    SCAVENGER(EnchantmentScavenger.class),
    PROTECTION(EnchantmentProtection.class),
    CRITICAL(EnchantmentCritical.class),
    FIRST_STRIKE(EnchantmentFirstStrike.class),
    GROWTH(EnchantmentGrowth.class),
    LUCK(EnchantmentLuck.class),
    LOOTING(EnchantmentLooting.class),
    ENDER_SLAYER(EnchantmentEnderSlayer.class),
    SMITE(EnchantmentSmite.class),
    SILK_TOUCH(EnchantmentSilkTouch.class),
    SMELTING_TOUCH(EnchantmentSmeltingTouch.class),
    GIANT_KILLER(EnchantmentGiantKiller.class),
    EXECUTE(EnchantmentExecute.class),
    IMPALING(EnchantmentImpaling.class),
    CASTER(EnchantmentCaster.class),
    CHARM(EnchantmentCharm.class),
    ANGLER(EnchantmentAngler.class),
    BLESSING(EnchantmentBlessing.class),
    CORRUPTION(EnchantmentCorruption.class),
    EXPERTISE(EnchantmentExpertise.class),
    FLASH(EnchantmentFlash.class),
    FRAIL(EnchantmentFrail.class),
    LUCK_OF_THE_SEA(EnchantmentLuckOfTheSea.class),
    LURE(EnchantmentLure.class),
    MAGNET(EnchantmentMagnet.class),
    PISCARY(EnchantmentPiscary.class),
    QUICK_BITE(EnchantmentQuickBite.class),
    SPIKED_HOOK(EnchantmentSpikedHook.class),
    TABASCO(EnchantmentTabasco.class),
    BANE_OF_ARTHROPODS(EnchantmentBaneOfArthropods.class),
    CUBISM(EnchantmentCubism.class),
    GRAVITY(EnchantmentGravity.class),
    SMOLDERING(EnchantmentSmoldering.class),
    WOODSPLITTER(EnchantmentWoodsplitter.class),
    FORTUNE(EnchantmentFortune.class),
    CLEAVE(EnchantmentCleave.class),
    EXPERIENCE(EnchantmentExperience.class),
    FIRE_ASPECT(EnchantmentFireAspect.class),
    KNOCKBACK(EnchantmentKnockback.class),
    LETHALITY(EnchantmentLethality.class),
    LIFE_STEAL(EnchantmentLifeSteal.class),
    DRAIN(EnchantmentDrain.class),
    MANA_STEAL(EnchantmentManaSteal.class),
    PROSECUTE(EnchantmentProsecute.class),
    THUNDERBOLT(EnchantmentThunderbolt.class),
    THUNDERLORD(EnchantmentThunderlord.class),
    VAMPIRISM(EnchantmentVampirism.class),
    VENOMOUS(EnchantmentVenomous.class),
    VICIOUS(EnchantmentVicious.class),
    POWER(EnchantmentPower.class),
    FIRE_PROTECTION(EnchantmentFireProtection.class),
    TITAN_KILLER(EnchantmentTitanKiller.class),
    CHANCE(EnchantmentChance.class),
    PESTERMINATOR(EnchantmentPesterminator.class),
    SCUBA(EnchantmentScuba.class),
    BLAST_PROTECTION(EnchantmentBlastProtection.class),
    PROJECTILE_PROTECTION(EnchantmentProjectileProtection.class),
    RESPITE(EnchantmentRespite.class),
    SNIPE(EnchantmentSnipe.class),
    TRIPLE_STRIKE(EnchantmentTripleStrike.class),
    CHIMERA(EnchantmentChimera.class),
    SWARM(EnchantmentSwarm.class),
    SOUL_EATER(EnchantmentSoulEater.class),
    ONE_FOR_ALL(EnchantmentOneForAll.class),
    COMBO(EnchantmentCombo.class),
    ULTIMATE_WISE(EnchantmentUltimateWise.class),
    ULTIMATE_JERRY(EnchantmentUltimateJerry.class),
    INFERNO(EnchantmentInferno.class),
    FATAL_TEMPO(EnchantmentFatalTempo.class),
    DUPLEX(EnchantmentDuplex.class),
    REND(EnchantmentRend.class),
    LEGION(EnchantmentLegion.class),
    WISDOM(EnchantmentWisdom.class),
    LAST_STAND(EnchantmentLastStand.class),
    NO_PAIN_NO_GAIN(EnchantmentNoPainNoGain.class),
    HABANERO_TACTICS(EnchantmentHabaneroTactics.class),
    BOBBIN_TIME(EnchantmentBobbinTime.class),
    BANK(EnchantmentBank.class),
    REFRIGERATE(EnchantmentRefrigerate.class),
    THE_ONE(EnchantmentTheOne.class),
    FLOWSTATE(EnchantmentFlowstate.class),
    FIRST_IMPRESSION(EnchantmentFirstImpression.class),
    SUNSET(EnchantmentSunset.class),
    CHAMPION(EnchantmentChampion.class),
    COMPACT(EnchantmentCompact.class),
    CULTIVATING(EnchantmentCultivating.class),
    DIVINE_GIFT(EnchantmentDivineGift.class),
    PYROCLASM(EnchantmentPyroclasm.class),
    REJUVENATE(EnchantmentRejuvenate.class),
    THORNS(EnchantmentThorns.class),
    REFLECTION(EnchantmentReflection.class),
    COUNTER_STRIKE(EnchantmentCounterStrike.class),
    TRUE_PROTECTION(EnchantmentTrueProtection.class),
    BIG_BRAIN(EnchantmentBigBrain.class),
    SMALL_BRAIN(EnchantmentSmallBrain.class),
    SMARTY_PANTS(EnchantmentSmartyPants.class),
    SUGAR_RUSH(EnchantmentSugarRush.class),
    ICE_COLD(EnchantmentIceCold.class),
    TIDAL(EnchantmentTidal.class),
    FEATHER_FALLING(EnchantmentFeatherFalling.class),
    DEPTH_STRIDER(EnchantmentDepthStrider.class),
    FROST_WALKER(EnchantmentFrostWalker.class),
    AQUA_AFFINITY(EnchantmentAquaAffinity.class),
    RESPIRATION(EnchantmentRespiration.class),
    TRANSYLVANIAN(EnchantmentTransylvanian.class),
    STRONG_VITALITY(EnchantmentStrongVitality.class),
    HARDENED_VITALITY(EnchantmentHardenedVitality.class),
    VIVACIOUS_VITALITY(EnchantmentVivaciousVitality.class),
    VAMPIRIC_VITALITY(EnchantmentVampiricVitality.class),
    HECATOMB(EnchantmentHecatomb.class),
    CAYENNE(EnchantmentCayenne.class),
    PROSPERITY(EnchantmentProsperity.class),
    GREEN_THUMB(EnchantmentGreenThumb.class),
    QUANTUM(EnchantmentQuantum.class),
    DRAGON_TRACER(EnchantmentDragonTracer.class),
    INFINITE_QUIVER(EnchantmentInfiniteQuiver.class),
    PIERCING(EnchantmentPiercing.class),
    FLAME(EnchantmentFlame.class),
    PUNCH(EnchantmentPunch.class),
    OVERLOAD(EnchantmentOverload.class),
    TOXOPHILITE(EnchantmentToxophilite.class),
    TURBO_WHEAT(EnchantmentTurbo.Wheat.class),
    TURBO_CARROT(EnchantmentTurbo.Carrot.class),
    TURBO_POTATO(EnchantmentTurbo.Potato.class),
    TURBO_PUMPKIN(EnchantmentTurbo.Pumpkin.class),
    TURBO_CANE(EnchantmentTurbo.Cane.class),
    TURBO_MELON(EnchantmentTurbo.Melon.class),
    TURBO_CACTUS(EnchantmentTurbo.Cactus.class),
    TURBO_COCO(EnchantmentTurbo.Coco.class),
    TURBO_MUSHROOMS(EnchantmentTurbo.Mushrooms.class),
    TURBO_WARTS(EnchantmentTurbo.Warts.class),
    TURBO_SUNFLOWER(EnchantmentTurbo.Sunflower.class),
    TURBO_MOONFLOWER(EnchantmentTurbo.Moonflower.class),
    TURBO_ROSE(EnchantmentTurbo.Rose.class),
    ;

    private final Class<? extends Ench> clazz;
    private final Ench ench;

    @SneakyThrows
    EnchantmentType(Class<? extends Ench> ench) {
        this.clazz = ench;

        this.ench = ench.getConstructor().newInstance();
    }

    public int getApplyCost(int level, SkyBlockPlayer player) {
        if (level < 1 || level > ench.getLevelsToApply(player).maximumLevel())
            throw new IllegalArgumentException("level cannot be less than 1 and more than " +
                    ench.getLevelsToApply(player).maximumLevel() + " for " + name());
        return ench.getLevelsToApply(player).get(level);
    }

    public String getDescription(int level, SkyBlockPlayer player) {
        if (level < 1 || level > ench.getLevelsToApply(player).maximumLevel())
            return ("level cannot be less than 1 and more than " +
                    ench.getLevelsToApply(player).maximumLevel() + " for " + name());
        return ench.getDescription(level);
    }

    public @Nullable EnchFromTable getEnchFromTable() {
        if (ench instanceof EnchFromTable)
            return (EnchFromTable) ench;
        return null;
    }

    public boolean isUltimate() {
        return ench instanceof UltimateEnchantment;
    }

    public String getName() {
        return switch (this) {
            case BOBBIN_TIME -> "Bobbin' Time";
            case BANE_OF_ARTHROPODS -> "Bane of Arthropods";
            case LUCK_OF_THE_SEA -> "Luck of the Sea";
            case TRIPLE_STRIKE -> "Triple-Strike";
            case TURBO_CACTUS -> "Turbo-Cacti";
            case TURBO_COCO -> "Turbo-Cocoa";
            default -> name().startsWith("TURBO_")
                    ? "Turbo-" + StringUtility.toNormalCase(name().substring("TURBO_".length()))
                    : StringUtility.toNormalCase(this.name());
        };
    }
}
