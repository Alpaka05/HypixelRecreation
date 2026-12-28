package net.swofty.type.skyblockgeneric.data;

import net.minestom.server.MinecraftServer;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.item.attribute.ItemAttribute;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointPetData;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointSkills;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointSkyBlockExperience;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.levels.abstr.SkyBlockLevelCauseAbstr;
import net.swofty.type.skyblockgeneric.skill.SkillCategories;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NewProfileTest {
    @BeforeAll
    static void initialize() {
        MinecraftServer.init();
        if (ItemAttribute.getPossibleAttributes().isEmpty()) ItemAttribute.registerItemAttributes();
    }

    private static SkyBlockDataHandler newProfile() {
        return SkyBlockDataHandler.initUserWithDefaultData(UUID.randomUUID(), UUID.randomUUID());
    }

    @Test
    void progressStaysWithTheProfileThatMadeIt() {
        SkyBlockDataHandler first = newProfile();
        first.get(SkyBlockDataHandler.Data.SKILLS, DatapointSkills.class).getValue()
                .getSkills().put(SkillCategories.COMBAT, 1_000D);
        first.get(SkyBlockDataHandler.Data.PET_DATA, DatapointPetData.class).getValue()
                .addPet(new SkyBlockItem(ItemType.TIGER_PET));
        first.get(SkyBlockDataHandler.Data.SKYBLOCK_EXPERIENCE, DatapointSkyBlockExperience.class).getValue()
                .getCompletedExperienceCauses().add(new SkyBlockLevelCauseAbstr() {
                    @Override
                    public double xpReward() {
                        return 100;
                    }

                    @Override
                    public boolean shouldDisplayMessage(SkyBlockPlayer player) {
                        return false;
                    }
                });

        SkyBlockDataHandler second = newProfile();

        assertEquals(0, second.get(SkyBlockDataHandler.Data.SKILLS, DatapointSkills.class).getValue()
                .getRaw(SkillCategories.COMBAT));
        assertTrue(second.get(SkyBlockDataHandler.Data.PET_DATA, DatapointPetData.class).getValue().getPetsMap().isEmpty());
        assertEquals(0, second.get(SkyBlockDataHandler.Data.SKYBLOCK_EXPERIENCE, DatapointSkyBlockExperience.class)
                .getValue().getTotalXP());
    }
}
