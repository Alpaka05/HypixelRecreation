package net.swofty.type.skyblockgeneric.crimson;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.minestom.server.item.Material;

import java.util.List;

@Getter
@RequiredArgsConstructor
public enum DojoTest {
    FORCE("Force", "<6>", Material.STICK, 120, List.of(
            "Knock the zombies off the platform",
            "and into the lava! Beware of zombies",
            "with negative points.")),
    STAMINA("Stamina", "<a>", Material.RABBIT_FOOT, 225, List.of(
            "Pass through the holes in the moving",
            "walls and stay on the platform for as",
            "long as possible!")),
    MASTERY("Mastery", "<e>", Material.BOW, 120, List.of(
            "Shoot the wool targets with your bow.",
            "The longer you wait, the more points",
            "they are worth!")),
    DISCIPLINE("Discipline", "<b>", Material.DIAMOND_SWORD, 120, List.of(
            "Hit the zombies with the sword that",
            "matches the helmet they are wearing!")),
    SWIFTNESS("Swiftness", "<9>", Material.LEAD, 80, List.of(
            "Keep moving onto the green blocks",
            "before they disappear!")),
    CONTROL("Control", "<5>", Material.ENDER_EYE, 120, List.of(
            "Look directly at the skeleton while it",
            "moves. The more accurate you are, the",
            "more points you get!")),
    TENACITY("Tenacity", "<c>", Material.FIRE_CHARGE, 200, List.of(
            "Dodge the fireballs of the ghasts and",
            "do not fall into the lava!"));

    private final String displayName;
    private final String color;
    private final Material icon;
    private final int durationSeconds;
    private final List<String> description;
}
