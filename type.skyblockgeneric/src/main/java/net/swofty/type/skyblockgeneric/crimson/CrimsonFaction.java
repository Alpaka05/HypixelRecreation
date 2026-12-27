package net.swofty.type.skyblockgeneric.crimson;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum CrimsonFaction {
    MAGE("Mage", "<5>"),
    BARBARIAN("Barbarian", "<c>");

    private final String displayName;
    private final String color;

    public CrimsonFaction opposite() {
        return this == MAGE ? BARBARIAN : MAGE;
    }
}
