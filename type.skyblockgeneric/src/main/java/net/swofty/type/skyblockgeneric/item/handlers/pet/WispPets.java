package net.swofty.type.skyblockgeneric.item.handlers.pet;

import lombok.experimental.UtilityClass;
import net.minestom.server.tag.Tag;
import net.minestom.server.timer.Task;
import net.swofty.commons.skyblock.item.Rarity;
import net.swofty.commons.skyblock.item.attribute.attributes.ItemAttributePetData.PetData;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.slayer.InfernoDemonMob;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.components.PetComponent;
import net.swofty.type.skyblockgeneric.slayer.blaze.SmolderingPolarization;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.utility.HealOverTime;
import net.swofty.type.skyblockgeneric.utility.RarityValue;
import org.jetbrains.annotations.Nullable;

/** What a summoned Wisp does in the fight against Blazes and the demons of the Inferno Demonlord. */
@UtilityClass
public class WispPets {
    public static final int PILLAR_SPEED = 2;
    public static final int PILLAR_HEAL_SECONDS = 3;
    /** In percent of the maximum health. */
    public static final RarityValue<Integer> PILLAR_HEAL = new RarityValue<>(0, 15, 25, 40, 50, 0, 0);
    public static final RarityValue<Double> WISDOM_PER_LEVEL = new RarityValue<>(0D, 0.3, 0.4, 0.45, 0.5, 0D, 0D);

    private static final int[][] BULWARK = {{100, 30, 3}, {200, 60, 6}, {300, 90, 9}, {500, 135, 14}, {800, 180, 18},
            {1_200, 225, 23}, {1_750, 270, 27}, {2_500, 315, 32}, {3_500, 360, 36}, {5_000, 405, 41}, {10_000, 465, 47},
            {25_000, 500, 50}, {75_000, 535, 53}, {100_000, 570, 57}, {125_000, 585, 58}, {150_000, 595, 59},
            {200_000, 600, 60}};
    private static final Tag<Task> PILLAR_HEALING = Tag.Transient("wisp_pillar_healing");

    public static boolean isWisp(SkyBlockItem pet) {
        return pet.getComponent(PetComponent.class).getHandlerId().equals(PetHandler.WISP.name());
    }

    public static boolean isBlazeOrDemon(SkyBlockMob mob) {
        return SmolderingPolarization.isBlaze(mob) || mob instanceof InfernoDemonMob;
    }

    public static double combatWisdom(SkyBlockPlayer player, SkyBlockMob mob) {
        SkyBlockItem wisp = SmolderingPolarization.isBlaze(mob) ? summoned(player) : null;
        if (wisp == null) return 0;
        Rarity rarity = wisp.getAttributeHandler().getRarity();
        return WISDOM_PER_LEVEL.getForRarity(rarity) * wisp.getAttributeHandler().getPetData().getAsLevel(rarity);
    }

    public static double defenseAgainst(SkyBlockPlayer player, SkyBlockMob mob) {
        SkyBlockItem wisp = isBlazeOrDemon(mob) ? summoned(player) : null;
        return wisp == null ? 0 : bulwark(wisp.getAttributeHandler().getPetData()).defense();
    }

    public static double trueDefenseAgainst(SkyBlockPlayer player, SkyBlockMob mob) {
        SkyBlockItem wisp = isBlazeOrDemon(mob) ? summoned(player) : null;
        return wisp == null ? 0 : bulwark(wisp.getAttributeHandler().getPetData()).trueDefense();
    }

    public static int firePillarHits(SkyBlockPlayer player) {
        return summoned(player) == null ? 1 : PILLAR_SPEED;
    }

    public static void onFirePillarBroken(SkyBlockPlayer player) {
        SkyBlockItem wisp = summoned(player);
        if (wisp == null) return;
        double percent = PILLAR_HEAL.getForRarity(wisp.getAttributeHandler().getRarity());
        HealOverTime.start(player, PILLAR_HEALING,
                player.getMaxHealth() * percent / 100 / PILLAR_HEAL_SECONDS, PILLAR_HEAL_SECONDS);
    }

    public static Bulwark bulwark(PetData data) {
        Bulwark reached = new Bulwark(0, 0, 0);
        for (int[] step : BULWARK) {
            if (data.getBlazeKills() < step[0]) break;
            reached = new Bulwark(step[0], step[1], step[2]);
        }
        return reached;
    }

    public static @Nullable Bulwark nextBulwark(PetData data) {
        for (int[] step : BULWARK) {
            if (data.getBlazeKills() < step[0]) return new Bulwark(step[0], step[1], step[2]);
        }
        return null;
    }

    private static @Nullable SkyBlockItem summoned(SkyBlockPlayer player) {
        SkyBlockItem pet = player.getPetData().getEnabledPet();
        return pet != null && isWisp(pet) ? pet : null;
    }

    public record Bulwark(int kills, int defense, int trueDefense) {
    }
}
