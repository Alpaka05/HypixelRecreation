package net.swofty.type.skyblockgeneric.autopet;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.minestom.server.item.Material;
import net.swofty.commons.text.Text;
import net.swofty.type.generic.HypixelConst;
import net.swofty.type.skyblockgeneric.calendar.SkyBlockCalendar;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.slayer.SlayerService;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.Nullable;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.ZoneId;

@Getter
@RequiredArgsConstructor
public enum AutopetException {
    IN_ISLAND("in {}", Material.GRASS_BLOCK, AutopetOptions.ISLAND),
    NOT_IN_ISLAND("NOT in {}", Material.BEDROCK, AutopetOptions.ISLAND),
    PET_EQUIPPED("already has {} equipped", Material.BONE, AutopetOptions.PET),
    DURING_EVENT("during {}", Material.CLOCK, AutopetOptions.EVENT),
    SLAYER_QUEST("has active slayer quest", Material.ROTTEN_FLESH, null),
    SLAYER_BOSS("you have a slayer quest with a spawned boss", Material.ZOMBIE_HEAD, null),
    THURSDAY("it is Thursday", Material.PAPER, null);

    private static final ZoneId HYPIXEL_TIME = ZoneId.of("America/New_York");

    private final String description;
    private final Material icon;
    private final @Nullable AutopetOptions options;

    public boolean applies(SkyBlockPlayer player, @Nullable String option) {
        return switch (this) {
            case IN_ISLAND -> HypixelConst.getTypeLoader().getType().name().equals(option);
            case NOT_IN_ISLAND -> !HypixelConst.getTypeLoader().getType().name().equals(option);
            case PET_EQUIPPED -> {
                SkyBlockItem pet = player.getPetData().getEnabledPet();
                yield pet != null && pet.getAttributeHandler().getPotentialType().name().equals(option);
            }
            case DURING_EVENT -> SkyBlockCalendar.getCurrentEvents().stream().anyMatch(event -> event.id().equals(option));
            case SLAYER_QUEST -> player.getSlayerData().getActiveQuest() != null;
            case SLAYER_BOSS -> SlayerService.activeBoss(player.getUuid()) != null;
            case THURSDAY -> LocalDate.now(HYPIXEL_TIME).getDayOfWeek() == DayOfWeek.THURSDAY;
        };
    }

    public Text describe(SkyBlockPlayer player, @Nullable String option) {
        return options == null ? Text.of("<c>{}", "if " + description)
                : Text.of("<c>if " + description, option == null ? "..." : options.nameOf(player, option));
    }
}
