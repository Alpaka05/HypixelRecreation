package net.swofty.type.skyblockgeneric.autopet;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.minestom.server.item.Material;
import net.swofty.commons.text.Text;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.Nullable;

@Getter
@RequiredArgsConstructor
public enum AutopetTrigger {
    LOGIN("You log into SkyBlock", Material.OAK_DOOR, null),
    GAIN_SKILL_XP("You gain {} XP", Material.EXPERIENCE_BOTTLE, AutopetOptions.SKILL),
    ENTER_ISLAND("You enter {}", Material.GRASS_BLOCK, AutopetOptions.ISLAND),
    ENTER_COMBAT("You enter combat", Material.IRON_SWORD, null),
    GAIN_COLLECTION("You gain {} Collection", Material.PAINTING, AutopetOptions.COLLECTION),
    KILL_MOB("You kill a {}", Material.ZOMBIE_HEAD, AutopetOptions.MOB),
    SELECT_CLASS("You select the {} class", Material.LEATHER_HELMET, AutopetOptions.DUNGEON_CLASS),
    ENTER_FLOOR("You enter Catacombs {}", Material.WITHER_SKELETON_SKULL, AutopetOptions.CATACOMBS_FLOOR),
    EVENT_START("{} starts", Material.CLOCK, AutopetOptions.EVENT),
    EQUIP_WARDROBE("You equip wardrobe slot {}", Material.LEATHER_CHESTPLATE, AutopetOptions.WARDROBE_SLOT),
    BOSS_SPAWN("{} spawns", Material.DRAGON_HEAD, AutopetOptions.BOSS),
    START_SLAYER("You start a slayer quest", Material.ROTTEN_FLESH, null),
    THROW_HOOK("You throw a fishing hook", Material.FISHING_ROD, null),
    OPEN_GIFT("You open a winter gift", Material.CHEST, null),
    EXPERIMENTATION_TABLE("You click the Experimentation Table", Material.ENCHANTING_TABLE, null),
    GLACITE_TUNNELS("You enter the Glacite Tunnels", Material.PACKED_ICE, null),
    GARDEN_VISITOR("You talk to a visitor in The Garden", Material.EMERALD, null);

    private final String description;
    private final Material icon;
    private final @Nullable AutopetOptions options;

    public Text describe(SkyBlockPlayer player, @Nullable String option) {
        return options == null ? Text.of("<a>{}", description)
                : Text.of("<a>" + description, option == null ? "..." : options.nameOf(player, option));
    }
}
